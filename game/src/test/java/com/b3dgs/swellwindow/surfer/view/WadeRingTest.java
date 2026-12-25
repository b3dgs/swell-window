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
package com.b3dgs.swellwindow.surfer.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Test {@link WadeRing}.
 */
final class WadeRingTest
{
    /** Width of the sheet of the rings, in pixels. */
    private static final int SHEET = 8 * 48;

    /**
     * Test that the rings show from the depth that slows the walk, on the feet only, and that they go out.
     */
    @Test
    void testShown()
    {
        final RecordingBackend backend = new RecordingBackend();
        final Surfer surfer = new Surfer(1000.0, 500.0, 20.0);
        try (WadeRing ring = new WadeRing(Game.createResources(), new ImageCache(Game.createResources(), backend)))
        {
            ring.update(PaddleRobot.STEP, surfer, Tuning.PLAYER_WADE_DEPTH / 2.0);
            assertFalse(ring.isShown());
            final Set<Integer> cells = new HashSet<>();
            for (int step = 0; step < 5 * Game.RATE; step++)
            {
                ring.update(PaddleRobot.STEP, surfer, Tuning.PLAYER_WADE_DEPTH);
                assertTrue(ring.isShown());
                final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 8);
                ring.render(frame, 100.0, 100.0);
                backend.present(frame);
                final RecordedCommand drawn = backend.getLastFrame().get(0);
                cells.add(Integer.valueOf(drawn.getSourceX()));
            }
            assertEquals(8, cells.size());
        }
    }

    /**
     * Test the way to the sea: no ring on the sand, one under the surfer in the shallows, none once on the board.
     */
    @Test
    void testWay()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final FirstScene scene = robot.getScene();
            final Surfer surfer = robot.getSurfer();
            int rings = 0;
            while (surfer.getState() != SurferState.PADDLING)
            {
                robot.step(1.0, false, false);
                final double depth = scene.getBeach().depth(surfer.getX(), surfer.getY()) + scene.getTide();
                final boolean wading = surfer.getState().isOnFeet() && depth >= Tuning.PLAYER_WADE_DEPTH;
                final long drawn = robot.draw()
                                        .stream()
                                        .filter(piece -> robot.getBackend()
                                                              .getTextureWidth(piece.getTexture()) == SHEET)
                                        .count();
                assertEquals(wading ? 1L : 0L, drawn);
                rings += wading ? 1 : 0;
            }
            assertTrue(rings > 0);
        }
    }
}
