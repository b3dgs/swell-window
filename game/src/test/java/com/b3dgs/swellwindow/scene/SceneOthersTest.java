/*
 * Copyright (C) 2013-2026 Byron 3D Games Studio (www.b3dgs.com) Pierre-Alexandre (contact@b3dgs.com)
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.b3dgs.swellwindow.scene;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * Test {@link OtherStage}: the other surfers as they are drawn, from above and from the front.
 */
final class SceneOthersTest
{
    /** A work day of good waves, with many surfers at the town in the afternoon. */
    private static final int CROWDED = 104;
    /** Time played, in seconds. */
    private static final double PLAYED = 300.0;
    /** Steps between two frames looked at. */
    private static final int LOOK = 10;
    /** Way from the player in which a surfer is always in view from above, in meters. */
    private static final double NEAR = 60.0;
    /** Width of the image of the surfer seen from the front, in pixels. */
    private static final int FRONT = 17 * 96;
    /** Widths of the images of the surfer seen from above, in pixels. */
    private static final Set<Integer> SHEETS = Set.of(Integer.valueOf(24 * 48), Integer.valueOf(23 * 48));

    /**
     * Count the pictures of surfers of a sheet.
     * 
     * @param robot The player.
     * @param frame The commands of the frame.
     * @param widths The widths of its images, in pixels.
     * @return The number.
     */
    private static long count(PaddleRobot robot, List<RecordedCommand> frame, Set<Integer> widths)
    {
        return frame.stream()
                    .filter(each -> widths.contains(Integer.valueOf(robot.getBackend()
                                                                         .getTextureWidth(each.getTexture()))))
                    .count();
    }

    /**
     * Test that those near the player are drawn from above, that the one that shares its wave is from the front, and
     * that nothing is kept of any at the end.
     */
    @Test
    void testDrawn()
    {
        final CareerSession session = CareerSession.plain(CROWDED, Slot.AFTERNOON).with(Grudges.NONE);
        final Set<Integer> textures = new HashSet<>();
        int beside = 0;
        long shared = 0L;
        final PaddleRobot robot = new PaddleRobot(session, Strings.REFERENCE, () -> false);
        try (SurfRobot surfer = new SurfRobot(robot))
        {
            final FirstScene scene = robot.getScene();
            scene.getPlayer().getFront().setOption(FrontOption.FRONT);
            for (int step = 0; scene.getTime() < PLAYED; step++)
            {
                surfer.play();
                if (step % LOOK == 0)
                {
                    final List<RecordedCommand> frame = robot.draw();
                    frame.forEach(each -> textures.add(Integer.valueOf(each.getTexture())));
                    if (scene.isFront())
                    {
                        shared = Math.max(shared, count(robot, frame, Set.of(Integer.valueOf(FRONT))) - 1L);
                    }
                    else
                    {
                        final int near = (int) scene.getPlayer()
                                                    .getOthers()
                                                    .getAll()
                                                    .stream()
                                                    .filter(other -> isNear(other, scene))
                                                    .count();
                        beside = Math.max(beside, near);
                        final long drawn = count(robot, frame, SHEETS);
                        assertTrue(drawn > near, "drawn " + drawn + " of " + near);
                    }
                }
            }
        }
        assertTrue(beside > 2, "beside " + beside);
        assertTrue(shared > 0L, "shared " + shared);
        assertFalse(textures.isEmpty());
        assertEquals(List.of(), textures.stream().filter(robot.getBackend()::isAlive).toList());
    }

    /**
     * Check if a surfer is close to the player.
     * 
     * @param other The surfer.
     * @param scene The scene.
     * @return <code>true</code> if so.
     */
    private static boolean isNear(Other other, FirstScene scene)
    {
        return Math.abs(other.getX() - scene.getSurfer().getX()) < NEAR;
    }
}
