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
package com.b3dgs.swellwindow.front;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.FrontView;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test when {@link FrontPieces} loads the images of the ride seen from the front: never for a scene that does not show
 * it, before the first ride for a player who chose it, behind the mist of a switch in a ride, and the picture is the
 * same however they were loaded.
 */
final class FrontPiecesTest
{
    /** The sheets of the view, the last one that of the board. */
    private static final int SHEETS = FrontSheet.values().length + FrontTuning.TUBE_WALLS.size() + 1;
    /** Steps of a change of view: the mist that comes, then goes. */
    private static final int CHANGE = (int) Math.ceil(2.0 * FrontTuning.MIST_SECONDS / PaddleRobot.STEP) + 2;
    /** Time of the switch in the ride, in seconds. */
    private static final double SWITCH = 1.0;

    /**
     * Get the view of a scene.
     * 
     * @param scene The scene.
     * @return The view.
     */
    private static FrontView getView(FirstScene scene)
    {
        return scene.getPlayer().getFront().getView();
    }

    /**
     * Get what a frame shows.
     * 
     * @param robot The player, its scene to draw.
     * @return For each command its place, its part of the frame and a sum of its pixels.
     */
    private static List<List<Number>> look(PaddleRobot robot)
    {
        final RecordingBackend backend = robot.getBackend();
        final List<List<Number>> seen = new ArrayList<>();
        for (final RecordedCommand command : robot.draw())
        {
            final int[] pixels = backend.getPixels(command.getTexture());
            final int row = backend.getTextureWidth(command.getTexture());
            final int width = command.getSourceWidth();
            int sum = 0;
            for (int pixel = 0; pixel < width * command.getSourceHeight(); pixel++)
            {
                final int y = command.getSourceY() + pixel / width;
                sum = 31 * sum + pixels[y * row + command.getSourceX() + pixel % width];
            }
            seen.add(List.of(Float.valueOf(command.getX()),
                             Float.valueOf(command.getY()),
                             Float.valueOf(command.getAlpha()),
                             Integer.valueOf(width),
                             Integer.valueOf(sum)));
        }
        return seen;
    }

    /**
     * Take off and ride for some time, seen from above.
     * 
     * @param robot The player.
     */
    private static void ride(PaddleRobot robot)
    {
        final SurfRobot surf = new SurfRobot(robot);
        while (robot.getSurfer().getRides().getRide().filter(ride -> ride.getTime() >= SWITCH).isEmpty())
        {
            surf.play();
        }
    }

    /**
     * Test that the beach behind the menu, and a session with a whole ride seen from above, load nothing.
     */
    @Test
    void testNever()
    {
        try (PlayRobot menu = new PlayRobot())
        {
            menu.step(Game.RATE);
            assertEquals(0, getView(menu.play.getScene()).getLoaded());
        }
        try (PaddleRobot robot = new PaddleRobot())
        {
            final SurfRobot surf = new SurfRobot(robot);
            while (robot.getSurfer().getRides().getRecords().isEmpty())
            {
                surf.play();
            }
            robot.draw();
            assertEquals(0, getView(robot.getScene()).getLoaded());
        }
    }

    /**
     * Test that a session with the view chosen loads a sheet a step from its start, while the picture comes back from
     * the dark, so nothing is left to load at the take-off.
     */
    @Test
    void testAhead()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final FirstScene scene = robot.getScene();
            scene.getPlayer().getFront().setOption(FrontOption.FRONT);
            assertEquals(0, getView(scene).getLoaded());
            for (int step = 1; step <= SHEETS; step++)
            {
                robot.advance();
                assertEquals(step, getView(scene).getLoaded());
            }
            assertTrue(SHEETS * PaddleRobot.STEP < ScreenTuning.SCREEN_FADE_SECONDS);
            robot.advance();
            assertEquals(SHEETS, getView(scene).getLoaded());
            assertTrue(robot.getSurfer().getRides().getTakeOff().isEmpty());
        }
    }

    /**
     * Test that a switch in a ride seen from above loads the sheets before the view shows, and that each picture is the
     * one of a scene that had them from its start.
     */
    @Test
    void testSwitch()
    {
        try (PaddleRobot late = new PaddleRobot(); PaddleRobot ahead = new PaddleRobot())
        {
            getView(ahead.getScene()).loadAll();
            for (final PaddleRobot robot : List.of(late, ahead))
            {
                ride(robot);
                robot.getScene().getPlayer().getFront().setOption(FrontOption.FRONT);
            }
            assertEquals(0, getView(late.getScene()).getLoaded());
            assertFalse(late.getScene().isFront());
            for (int step = 0; step < 2 * CHANGE; step++)
            {
                late.advance();
                ahead.advance();
                assertTrue(!late.getScene().isFront() || getView(late.getScene()).getLoaded() == SHEETS);
                assertEquals(look(ahead), look(late), "step " + step);
            }
            assertTrue(late.getScene().isFront());
        }
    }
}
