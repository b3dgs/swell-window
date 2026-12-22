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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.testsupport.RecordingBackend;

/**
 * Test {@link PlaySession}: the end asked by the player and confirmed, the end by exhaustion, and what it costs.
 */
final class PlaySessionTest
{
    /** Precision of the energies and of the times. */
    private static final double PRECISION = 1.0E-9;
    /** Number of the cell of the icon that leaves the session. */
    private static final int LEAVE_ICON = 54;
    /** Columns of the sheet of the icons. */
    private static final int ICON_COLUMNS = 8;

    /**
     * Check if a command draws the icon that leaves the session, in the button of the corner.
     * 
     * @param command The place in the sheet, then the place on the screen.
     * @return <code>true</code> if it does.
     */
    private static boolean isLeaveIcon(List<Number> command)
    {
        final int cellX = LEAVE_ICON % ICON_COLUMNS * ScreenLayout.ICON;
        final int cellY = LEAVE_ICON / ICON_COLUMNS * ScreenLayout.ICON;
        final ScreenArea area = TouchButtons.LEAVE;
        return command.get(0).intValue() == cellX
               && command.get(1).intValue() == cellY
               && area.contains(command.get(2).doubleValue(), command.get(3).doubleValue());
    }

    /**
     * Test that the question waits for the player with the beach still, that the default button and going back go on
     * with the session, and that only the other button ends it.
     */
    @Test
    void testQuestion()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            // until the picture is back
            robot.hold(Key.RIGHT, 30);
            for (final int key : new int[] {Key.ENTER, Key.ESCAPE})
            {
                final long steps = robot.getScene().getSteps();
                robot.press(Key.ESCAPE);
                final PlayQuestion question = robot.getSession().getQuestion().orElseThrow();
                assertTrue(robot.play.isQuestionAsked());
                assertEquals(PlayQuestion.KEEP, question.getPage().getFocus().orElseThrow());
                assertTrue(question.getCanvas().getTexts().contains("You only surf once a day."));
                final List<List<Number>> frame = robot.draw();
                robot.step(30);
                assertEquals(frame, robot.draw());
                assertEquals(steps, robot.getScene().getSteps());

                robot.press(key);
                assertFalse(robot.play.isQuestionAsked());
                assertFalse(robot.getSession().isEnded());
                assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
                assertTrue(robot.getScene().getSteps() > steps);
            }

            robot.press(Key.ESCAPE, Key.RIGHT, Key.LEFT, Key.RIGHT);
            assertTrue(robot.play.isQuestionAsked());
            final CareerCost cost = robot.getSession().getCost();
            assertEquals(robot.getScene().getTime(), cost.seconds());
            assertEquals(0.0, cost.energy());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertFalse(robot.play.isQuestionAsked());
        }
    }

    /**
     * Test the button of the corner, with the mouse and with a finger: it asks the question and never leads the player.
     */
    @Test
    void testLeaveButton()
    {
        for (final boolean touch : new boolean[] {false, true})
        {
            try (PlayRobot robot = new PlayRobot())
            {
                robot.touch.set(touch);
                robot.click("quick-session");
                robot.arrive();
                robot.step(1);
                assertTrue(robot.getScene().getButtons().isLeaveShown());
                assertTrue(robot.draw().stream().anyMatch(PlaySessionTest::isLeaveIcon));
                final double x = robot.getScene().getSurfer().getX();
                robot.click(TouchButtons.LEAVE);
                final PlayQuestion question = robot.getSession().getQuestion().orElseThrow();
                assertEquals(x, robot.getScene().getSurfer().getX());
                assertTrue(question.getCanvas().getTexts().contains("You will go back to the menu."));
                robot.click(question.getPage().getArea(PlayQuestion.KEEP).orElseThrow());
                assertFalse(robot.play.isQuestionAsked());
                robot.step(5);
                assertEquals(x, robot.getScene().getSurfer().getX());

                robot.click(TouchButtons.LEAVE);
                robot.click(robot.getSession()
                                 .getQuestion()
                                 .orElseThrow()
                                 .getPage()
                                 .getArea(PlayQuestion.END)
                                 .orElseThrow());
                robot.arrive();
                assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            }
        }
    }

    /**
     * Test that an exhausted player that comes back to the sand reads why the session ends, then is back to the
     * calendar, and what the session costs.
     */
    @Test
    void testExhausted()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.exhaust();
            final PlaySession session = robot.getSession();
            assertEquals(1.0, session.getCost().energy(), 0.02);
            robot.input.press(Key.DOWN);
            int steps = 0;
            while (!robot.getScene().getSurfer().getState().isOnFeet())
            {
                assertEquals(List.of(), session.getNotice().getCanvas().getTexts());
                robot.step(1);
                steps++;
            }
            assertTrue(steps < Tuning.SCREEN_TIRED_SECONDS * Game.RATE);
            robot.input.release(Key.DOWN);
            robot.step(1);
            assertEquals(List.of("Out of energy: the session is over."), session.getNotice().getCanvas().getTexts());
            robot.step((int) (Tuning.SCREEN_END_SECONDS * Game.RATE) - 5);
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
            robot.step(10);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());

            final Energy energy = robot.getScene().getSurfer().getEnergy();
            final Career career = robot.flow.getCareer().orElseThrow();
            final double spent = 1.0 - energy.getLevel() / energy.getSize();
            final CareerCost cost = new CareerCost(robot.getScene().getTime(), spent);
            assertEquals(cost.seconds(), session.getCost().seconds());
            assertEquals(cost.energy(), session.getCost().energy(), PRECISION);
            final double form = career.getCharacter().form();
            robot.arrive();
            robot.click("next-day");
            assertEquals(form - cost.fatigue(), career.getCharacter().form(), PRECISION);
        }
    }

    /**
     * Test that a player that does not come back ends its session in the water after a while, sooner if it asks once
     * the line is there.
     */
    @Test
    void testTooLate()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.click("quick-session");
            robot.arrive();
            robot.exhaust();
            // the question stops the time left
            robot.press(Key.ESCAPE);
            robot.step((int) (Tuning.SCREEN_TIRED_SECONDS * Game.RATE));
            robot.press(Key.ENTER);
            int steps = 0;
            while (robot.getSession().getNotice().getCanvas().getTexts().isEmpty())
            {
                // against the waves that carry it to the sand
                robot.input.press(Key.UP);
                robot.step(1);
                steps++;
            }
            assertEquals(Tuning.SCREEN_TIRED_SECONDS, steps / (double) Game.RATE, 0.1);
            assertTrue(robot.getScene().isInWater());
            robot.press(Key.ESCAPE);
            assertFalse(robot.play.isQuestionAsked());
            robot.arrive();
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
        }
    }

    /**
     * Test that the texts of the end fit in their place in every language.
     * 
     * @param language The language.
     */
    @ParameterizedTest
    @ValueSource(strings =
    {
        "en", "fr", "es", "de", "pt", "it"
    })
    void testLanguages(String language)
    {
        final InputState input = Controls.create(Game.createResources());
        try (ScreenArt art = new ScreenArt(Game.createResources(),
                                           new RecordingBackend(),
                                           new ScreenTexts(Strings.load(Game.createResources(), language),
                                                           new Settings())))
        {
            for (final boolean once : new boolean[] {false, true})
            {
                try (PlayQuestion question = new PlayQuestion(art, new ScreenInput(input), once))
                {
                    assertEquals(List.of(), question.getCanvas().getCut());
                    assertEquals(4, question.getCanvas().getTexts().size());
                }
            }
            final PlayNotice notice = new PlayNotice(art);
            notice.show(new PlayNotice.Look(true, true));
            assertEquals(List.of(), notice.getCanvas().getCut());
            assertEquals(1, notice.getCanvas().getTexts().size());
        }
    }

    /**
     * Test that the board of the session changes the timed action of its waves, and its seed the weather.
     */
    @Test
    void testGear()
    {
        final CareerSession quick = CareerSession.quick();
        assertNotEquals(getWindow(with(quick, Board.SHORTBOARD)), getWindow(with(quick, Board.LONGBOARD)));

        final CareerSession other = new CareerSession(quick.seed() + 1,
                                                      quick.day(),
                                                      quick.slot(),
                                                      quick.board(),
                                                      quick.suit(),
                                                      quick.tank(),
                                                      quick.energy(),
                                                      quick.stroke(),
                                                      quick.cold());
        try (FirstScene scene = create(other, Controls.create(Game.createResources())))
        {
            assertEquals(new Weather(other.seed()).at(other.day(), other.slot()), scene.getWaves().getConditions());
        }
    }

    /**
     * Get a session with another board.
     * 
     * @param session The session.
     * @param board The board.
     * @return The session with it.
     */
    private static CareerSession with(CareerSession session, Board board)
    {
        return new CareerSession(session.seed(),
                                 session.day(),
                                 session.slot(),
                                 board,
                                 session.suit(),
                                 session.tank(),
                                 session.energy(),
                                 session.stroke(),
                                 session.cold());
    }

    /**
     * Create the beach of a session.
     * 
     * @param session The session.
     * @param input The input.
     * @return The beach.
     */
    private static FirstScene create(CareerSession session, InputState input)
    {
        return new FirstScene(Tuning.VIEW_WIDTH,
                              Tuning.VIEW_HEIGHT,
                              Game.createResources(),
                              new RecordingBackend(),
                              input,
                              session);
    }

    /**
     * Get the width of the window of the first wave of a session.
     * 
     * @param session The session.
     * @return The width.
     */
    private static double getWindow(CareerSession session)
    {
        final InputState input = Controls.create(Game.createResources());
        try (FirstScene scene = create(session, input))
        {
            input.press(Key.UP);
            Optional<TimedAction> gauge = Optional.empty();
            while (gauge.isEmpty())
            {
                input.advance();
                scene.update(PlayRobot.STEP);
                gauge = scene.getSurfer().getGauge();
            }
            return gauge.get().getEnd() - gauge.get().getStart();
        }
    }
}
