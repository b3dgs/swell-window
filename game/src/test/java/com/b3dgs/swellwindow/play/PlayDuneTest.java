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
package com.b3dgs.swellwindow.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.QuickSetting;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenPlaces;

/**
 * Test {@link PlayDune}: the session ended by leaving the beach on foot (REQ-17), with the keys, the mouse alone and a
 * finger, and never by accident.
 */
final class PlayDuneTest
{
    /** The first text of the way out near the dune. */
    private static final String NEAR = "Keep walking this way to leave the beach and end the session.";
    /** The first text of the way out on the dune. */
    private static final String NOW = "You leave the beach: the session ends. Walk back to stay.";
    /** Number of tides of a quick session. */
    private static final int TIDES = 4;
    /** Longest walk, in steps. */
    private static final int LONGEST = 20 * Game.RATE;
    /** Column of the pointer, out of the notice and of the buttons. */
    private static final double POINT_X = 200.0;
    /** Row of the pointer at the bottom of the frame. */
    private static final double POINT_Y = Tuning.VIEW_HEIGHT - 8.0;

    /**
     * Get the texts over the beach.
     * 
     * @param robot The game.
     * @return The texts.
     */
    private static List<String> getTexts(PlayRobot robot)
    {
        return robot.getSession().getNotice().getCanvas().getTexts();
    }

    /**
     * Get how far the surfer is from the last sand.
     * 
     * @param robot The game.
     * @return The distance, in meters.
     */
    private static double getAway(PlayRobot robot)
    {
        return robot.getScene().getSurfer().getY() - Surfer.limitAcross(Double.NEGATIVE_INFINITY);
    }

    /**
     * Leave the beach on foot from the start of a session of a game, and check that it ends as the pause ends it: the
     * day stays to the player, whose session was short.
     * 
     * @param touch If the player has a touch screen and no keyboard.
     * @param lead Leads the surfer to the bottom of the frame, before each step.
     */
    private static void leave(boolean touch, Consumer<PlayRobot> lead)
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.touch.set(touch);
            robot.surf(Slot.DAWN);
            robot.step(Game.RATE);
            assertEquals(List.of(), getTexts(robot));
            int steps = 0;
            boolean told = false;
            while (robot.flow.getScreen() == FlowScreen.SESSION)
            {
                lead.accept(robot);
                robot.step(1);
                told = told || getTexts(robot).contains(NEAR);
                steps++;
                assertTrue(steps < LONGEST, "never left");
            }
            assertTrue(told, "not told");
            assertEquals(List.of(NOW, "Less than a minute in the water: the day stays yours."), getTexts(robot));
            assertEquals(LogEnd.ASKED, robot.getSession().getCount().end());
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertFalse(robot.flow.getCareer().orElseThrow().isSessionDone());
        }
    }

    /**
     * Test the way out with the keys.
     */
    @Test
    void testKeys()
    {
        leave(false, robot -> robot.input.press(Key.DOWN));
    }

    /**
     * Test the way out with the mouse alone, held at the bottom of the frame.
     */
    @Test
    void testMouse()
    {
        leave(false, robot ->
        {
            robot.input.setPointer(0, POINT_X, POINT_Y, true);
            robot.input.press(PointerButton.LEFT);
        });
    }

    /**
     * Test the way out with a finger, held at the bottom of the frame.
     */
    @Test
    void testTouch()
    {
        // the thumb lands, then slides down, and rests there
        final AtomicInteger steps = new AtomicInteger();
        leave(true, robot ->
        {
            final double row = steps.getAndIncrement() == 0 ? Tuning.VIEW_HEIGHT / 2.0 : POINT_Y;
            new TouchScreen(robot.input).touch(0, POINT_X, row);
        });
    }

    /**
     * Test that the wall of the sea front, that is not walked through, is a way out as the dune is.
     */
    @Test
    void testWall()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.hold(Key.RIGHT, 5 * Game.RATE);
            robot.input.press(Key.DOWN);
            double y = 0.0;
            int steps = 0;
            while (robot.flow.getScreen() == FlowScreen.SESSION)
            {
                y = robot.getScene().getSurfer().getY();
                robot.step(1);
                steps++;
                assertTrue(steps < LONGEST, "never left");
            }
            assertTrue(y > CoastTuning.WALL, "through the wall: " + y);
        }
    }

    /**
     * Test that a surfer that turns back stays, and that the time on the dune starts again.
     */
    @Test
    void testTurnBack()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.input.press(Key.DOWN);
            int steps = 0;
            while (!getTexts(robot).contains(NOW))
            {
                robot.step(1);
                steps++;
                assertTrue(steps < LONGEST, "never there");
            }
            robot.step((int) (PlayTuning.DUNE_SECONDS / 2.0 * Game.RATE));
            robot.input.release(Key.DOWN);
            robot.hold(Key.UP, Game.RATE / 2);
            assertFalse(getTexts(robot).contains(NOW));
            robot.hold(Key.UP, Game.RATE);
            assertEquals(List.of(), getTexts(robot));
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
        }
    }

    /**
     * Test that a surfer that looks at the spot from the dune stays, as long as it looks, and leaves when it walks on.
     */
    @Test
    void testLookout()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.input.press(Key.DOWN);
            int steps = 0;
            while (getAway(robot) > PlayTuning.DUNE_EDGE)
            {
                robot.step(1);
                steps++;
                assertTrue(steps < LONGEST, "never there");
            }
            robot.input.release(Key.DOWN);
            robot.press(Key.V);
            assertTrue(robot.getScene().getLookout().isOpen());
            robot.step(5 * Game.RATE);
            assertTrue(robot.getScene().getLookout().isShown());
            assertEquals(List.of(), getTexts(robot));
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());

            robot.press(Key.V);
            assertEquals(NOW, getTexts(robot).get(0));
            robot.step(2 * Game.RATE);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
        }
    }

    /**
     * Test that a surfer that starts near the dune, or on it, at the highest tides, is told nothing while it stands
     * there, and that one that starts on it does not leave even when it walks down, until it has been out of it.
     */
    @Test
    void testStartsThere()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            double closest = Double.POSITIVE_INFINITY;
            for (int tide = 0; tide < TIDES; tide++)
            {
                robot.flow.getQuick().choose(QuickSetting.TIDE, tide);
                robot.quick();
                final double away = getAway(robot);
                closest = Math.min(closest, away);
                robot.step(5 * Game.RATE);
                assertEquals(List.of(), getTexts(robot));
                robot.hold(Key.DOWN, 5 * Game.RATE);
                assertEquals(away <= PlayTuning.DUNE_EDGE ? FlowScreen.SESSION : FlowScreen.MENU,
                             robot.flow.getScreen());
                if (robot.flow.getScreen() == FlowScreen.SESSION)
                {
                    robot.hold(Key.UP, Game.RATE);
                    robot.hold(Key.DOWN, 5 * Game.RATE);
                    assertEquals(FlowScreen.MENU, robot.flow.getScreen());
                }
                robot.arrive();
                robot.skipSumUp();
            }
            // the first dawn of a new game is at high tide, the closest to the dune
            robot.surf(Slot.DAWN);
            assertTrue(getAway(robot) < closest);
            assertTrue(getAway(robot) <= PlayTuning.DUNE_NEAR);
            robot.step(5 * Game.RATE);
            assertEquals(List.of(), getTexts(robot));
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
        }
    }

    /**
     * Test a surfer that starts on the dune itself, wherever the tide of a day puts it.
     */
    @Test
    void testStartsOnIt()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            final Surfer surfer = robot.getScene().getSurfer();
            final PlayDune dune = new PlayDune();
            robot.input.press(Key.DOWN);
            int steps = 0;
            while (getAway(robot) > PlayTuning.DUNE_EDGE)
            {
                robot.step(1);
                steps++;
                assertTrue(steps < LONGEST, "never there");
            }
            // a session that would start here
            for (int step = 0; step < Game.RATE; step++)
            {
                dune.update(10.0, surfer, false);
                assertFalse(dune.isNear());
                assertFalse(dune.isLeft());
            }
        }
    }

    /**
     * Test that the notices, that last, cover nothing of what is always there in a session.
     */
    @Test
    void testNotices()
    {
        for (final ScreenArea place : List.of(ScreenPlaces.RINGS_AREA,
                                              ScreenPlaces.COMPASS,
                                              ScreenPlaces.PAUSE,
                                              ScreenPlaces.CONDITIONS,
                                              TouchButton.ACT.getArea(),
                                              TouchButton.PADDLE.getArea()))
        {
            assertFalse(PlayNotice.PANEL.overlaps(place), place.toString());
            assertFalse(PlayNotice.WAY_OUT.overlaps(place), place.toString());
        }
    }
}
