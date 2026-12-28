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
package com.b3dgs.swellwindow.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Utility;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.others.OtherEvent;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenPlaces;

/**
 * Test {@link HudOthers}, and that the bubbles of the surfers leave the panels of the interface alone.
 */
final class HudOthersTest
{
    /** A work day of good waves, with many surfers at the town in the afternoon. */
    private static final int CROWDED = 104;
    /** Time played, in seconds. */
    private static final double PLAYED = 420.0;
    /** Steps between two frames looked at. */
    private static final int LOOK = 12;
    /** Height of the image of the bubbles, and size of one of its cells, in pixels. */
    private static final int BUBBLES = 576;
    /** The layer of the marks. */
    private static final int LAYER = 1;
    /** Size of a cell of it, in pixels. */
    private static final int CELL = 96;
    /** Pixels of a cell under the end of the tail of the bubble, that are empty. */
    private static final int EMPTY = 48;

    /**
     * Create a crowded session.
     * 
     * @param view The view of the rides.
     * @return The player.
     */
    private static PaddleRobot create(FrontOption view)
    {
        final CareerSession session = CareerSession.plain(CROWDED, Slot.AFTERNOON).with(Grudges.NONE);
        final PaddleRobot robot = new PaddleRobot(session, Strings.REFERENCE, () -> false);
        robot.getScene().getPlayer().getFront().setOption(view);
        return robot;
    }

    /**
     * Get the bubbles and the arrows of a frame.
     * 
     * @param robot The player.
     * @return What is drawn.
     */
    private static List<RecordedCommand> getBubbles(PaddleRobot robot)
    {
        return robot.draw()
                    .stream()
                    .filter(each -> PackedSprites.isFrom(robot.getBackend(), each, "ride/bubble.png"))
                    .filter(each -> each.getLayer() == LAYER)
                    .toList();
    }

    /**
     * Test the constructor of what only has functions.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(HudOthers.class);
    }

    /**
     * Test that what happens with the other surfers is told, and that a bubble is always drawn whole, under the panel of
     * both times and under the compass.
     * 
     * @param view The view of the rides.
     */
    @ParameterizedTest
    @EnumSource
    void testBubbles(FrontOption view)
    {
        final Set<HudHint> told = EnumSet.noneOf(HudHint.class);
        int drawn = 0;
        int front = 0;
        try (PaddleRobot robot = create(view); SurfRobot surfer = new SurfRobot(robot))
        {
            final Others others = robot.getScene().getPlayer().getOthers();
            for (int step = 0; robot.getScene().getTime() < PLAYED; step++)
            {
                surfer.play();
                HudOthers.getHint(robot.getScene()).ifPresent(told::add);
                assertCoherent(robot);
                final boolean crying = others.getAll()
                                             .stream()
                                             .anyMatch(other -> other.getBubble().getCry().isPresent());
                if (crying && step % LOOK == 0)
                {
                    final List<RecordedCommand> bubbles = getBubbles(robot);
                    bubbles.forEach(bubble -> assertPlaced(robot.getBackend(), bubble));
                    drawn += bubbles.size();
                    front += robot.getScene().isFront() ? bubbles.size() : 0;
                }
            }
        }
        assertEquals(EnumSet.of(HudHint.STOLEN, HudHint.ROBBED, HudHint.GIVEN, HudHint.PRIORITY), told);
        assertTrue(drawn > 20, "drawn " + drawn);
        assertEquals(view == FrontOption.FRONT, front > 0);
    }

    /**
     * Check that the interface never invites the player to take the wave of another surfer.
     * 
     * @param robot The player.
     */
    private static void assertCoherent(PaddleRobot robot)
    {
        if (robot.getScene().getPlayer().getOthers().getFirst().isPresent())
        {
            final HudHint shown = robot.getHud().getCorner().map(HudCorner::note).map(HudCorner.Note::hint).orElse(null);
            assertTrue(shown != HudHint.CATCH && shown != HudHint.TAP, "shown " + shown);
        }
    }

    /**
     * Check the place of a bubble. The arrow over the surfer that has the wave stays on it, and may leave the frame.
     * 
     * @param backend The renderer.
     * @param bubble The bubble.
     */
    private static void assertPlaced(RecordingBackend backend, RecordedCommand bubble)
    {
        final int row = PackedSprites.getSourceY(backend, bubble) / CELL;
        if (row < BUBBLES / CELL - 1)
        {
            final double scale = bubble.getScaleX();
            final double top = bubble.getY() - EMPTY * scale;
            assertTrue(top >= getBottom(HudClock.PANEL) - EMPTY / 2.0, "top " + top);
            // the compass goes lower than the times
            final boolean beside = bubble.getX() + EMPTY * scale < ScreenPlaces.COMPASS.x();
            assertTrue(beside || top >= getBottom(ScreenPlaces.COMPASS) - EMPTY / 4.0, "top " + top);
            assertTrue(bubble.getX() - EMPTY * scale > -EMPTY / 4.0, "left " + bubble.getX());
            assertTrue(bubble.getX() + EMPTY * scale < Tuning.VIEW_WIDTH + EMPTY / 4.0, "right " + bubble.getX());
        }
    }

    /**
     * Get the bottom of a panel.
     * 
     * @param panel The panel.
     * @return The bottom, in pixels.
     */
    private static double getBottom(ScreenArea panel)
    {
        return (double) panel.y() + panel.height();
    }

    /**
     * Test that a beach without anybody tells nothing.
     */
    @Test
    void testAlone()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            robot.step(0.0, false, false);
            assertEquals(Optional.empty(), HudOthers.getHint(robot.getScene()));
            assertFalse(HudOthers.isTaken(robot.getScene()));
            assertEquals(List.of(), getBubbles(robot));
            assertEquals(3, OtherEvent.values().length);
        }
    }
}
