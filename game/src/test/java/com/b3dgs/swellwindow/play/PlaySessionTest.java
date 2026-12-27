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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.GamepadButton;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.PaceTuning;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearEvent;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearTuning;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleSession;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.Overlay;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SoundObserver;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.screen.SessionOptions;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.Language;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.SoundVolume;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferSea;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenTuning;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link PlaySession}: the end asked by the player and confirmed, the end by exhaustion, and what it costs.
 */
final class PlaySessionTest
{
    /** Precision of the energies and of the times. */
    private static final double PRECISION = 1.0E-9;
    /** Number of the cell of the icon that pauses the session. */
    private static final int PAUSE_ICON = 70;
    /** Length of a beach, in meters. */
    private static final double LENGTH = 1875.0;
    /** Place of a surfer alongshore, in meters. */
    private static final double START = 900.0;
    /** Columns of the sheet of the icons. */
    private static final int ICON_COLUMNS = 8;

    /**
     * Check if a command draws the icon that pauses the session, in the button of the corner.
     * 
     * @param command The place in the sheet, then the place on the screen.
     * @return <code>true</code> if it does.
     */
    private static boolean isPauseIcon(List<Number> command)
    {
        final int cellX = PAUSE_ICON % ICON_COLUMNS * ScreenLayout.ICON;
        final int cellY = PAUSE_ICON / ICON_COLUMNS * ScreenLayout.ICON;
        final ScreenArea area = TouchButtons.PAUSE;
        return command.get(0).intValue() == cellX
               && command.get(1).intValue() == cellY
               && area.contains(command.get(2).doubleValue(), command.get(3).doubleValue());
    }

    /**
     * Test that the pause waits for the player with the beach still, that the default button and going back go on
     * with the session, and that only the last button ends it.
     */
    @Test
    void testPause()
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
                final PlayPause pause = robot.getSession().getPause().orElseThrow();
                assertTrue(robot.play.isPaused());
                assertEquals(PlayPause.KEEP, pause.getPage().getFocus().orElseThrow());
                final List<String> texts = pause.getCanvas().getTexts();
                assertTrue(texts.contains("Less than a minute in the water: the day stays yours."), texts.toString());
                final List<List<Number>> frame = robot.draw();
                robot.step(30);
                assertEquals(frame, robot.draw());
                assertEquals(steps, robot.getScene().getSteps());

                robot.press(key);
                assertFalse(robot.play.isPaused());
                assertFalse(robot.getSession().isEnded());
                assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
                assertTrue(robot.getScene().getSteps() > steps);
            }

            robot.press(Key.ESCAPE, Key.DOWN, Key.UP, Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN);
            assertTrue(robot.play.isPaused());
            final CareerCost cost = robot.getSession().getCost();
            assertEquals(robot.getScene().getTime(), cost.seconds());
            assertEquals(0.0, cost.energy());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertFalse(robot.play.isPaused());
        }
    }

    /**
     * Test that the sounds of the player are told once that the beach waits.
     */
    @Test
    void testPauseSounds()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            final AtomicInteger pauses = new AtomicInteger();
            robot.getScene().setSounds(new SoundObserver()
            {
                @Override
                public void update(double stepSeconds, FirstScene scene)
                {
                    assertFalse(robot.play.isPaused());
                }

                @Override
                public void pause()
                {
                    pauses.incrementAndGet();
                }
            });
            robot.step(5);
            assertEquals(0, pauses.get());
            robot.press(Key.ESCAPE);
            robot.step(5);
            assertEquals(1, pauses.get());
        }
    }

    /**
     * Test that a direction held to walk does not move the focus of the pause that comes, until it is pressed again.
     */
    @Test
    void testPauseHeld()
    {
        for (final int key : new int[] {Key.UP, Key.DOWN})
        {
            try (PlayRobot robot = new PlayRobot())
            {
                robot.surf(Slot.DAWN);
                robot.input.press(key);
                robot.step(30);
                robot.press(Key.ESCAPE);
                robot.step(Game.RATE);
                final PlayPause pause = robot.getSession().getPause().orElseThrow();
                assertEquals(PlayPause.KEEP, pause.getPage().getFocus().orElseThrow());
                robot.input.release(key);
                robot.step(1);
                robot.press(Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN);
                assertEquals(PlayPause.END, pause.getPage().getFocus().orElseThrow());
            }
        }
    }

    /**
     * Test the keys, read from the pause: they are there, and their button or going back leads to the pause again.
     */
    @Test
    void testKeys()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.press(Key.ESCAPE);
            final PlayPause pause = robot.getSession().getPause().orElseThrow();
            for (final int key : new int[] {Key.ENTER, Key.ESCAPE})
            {
                robot.click(pause.getPage().getArea(PlayPause.KEYS_PAGE).orElseThrow());
                final List<String> texts = pause.getKeys().orElseThrow().getCanvas().getTexts();
                assertTrue(texts.containsAll(List.of("Space, or Enter", "Right button", "Wheel button")));
                assertFalse(robot.draw().isEmpty());
                robot.press(key);
                assertTrue(pause.getKeys().isEmpty());
                assertTrue(robot.play.isPaused());
                assertEquals(PlayPause.KEYS_PAGE, pause.getPage().getFocus().orElseThrow());
            }
            robot.touch.set(true);
            robot.press(Key.ESCAPE);
            robot.step(1);
            robot.press(Key.ESCAPE);
            assertEquals(List.of(PlayPause.KEEP, PlayPause.SKILLS_PAGE, PlayPause.OPTIONS_PAGE, PlayPause.END),
                         robot.getSession().getPause().orElseThrow().getPage().getEnabled());
        }
    }

    /**
     * Test the options from the pause: all but the difficulty, and what is chosen is there when the session goes on: the
     * language of what is written, and the view of the ride.
     */
    @Test
    void testOptions()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.press(Key.ESCAPE);
            final PlayPause pause = robot.getSession().getPause().orElseThrow();
            robot.click(pause.getPage().getArea(PlayPause.OPTIONS_PAGE).orElseThrow());
            final SessionOptions options = pause.getOptions().orElseThrow();
            assertFalse(options.getView().getPage().getEnabled().contains("difficulty"));
            assertEquals("sound", options.getView().getPage().getFocus().orElseThrow());
            robot.press(Key.RIGHT, Key.DOWN, Key.RIGHT, Key.RIGHT);
            assertEquals(SoundVolume.HIGH, robot.flow.getSettings().getVolume());
            assertEquals(Language.FR, robot.flow.getSettings().getLanguage());
            assertEquals("language", options.getView().getPage().getFocus().orElseThrow());
            assertTrue(options.getView().getCanvas().getTexts().contains("Langue"));
            robot.press(Key.DOWN, Key.RIGHT);
            assertFalse(robot.draw().isEmpty());
            robot.press(Key.ESCAPE);
            assertTrue(pause.getOptions().isEmpty());
            assertTrue(pause.getCanvas().getTexts().contains("Terminer la session"));
            assertEquals(PlayPause.OPTIONS_PAGE, pause.getPage().getFocus().orElseThrow());
            assertEquals(FrontOption.FRONT, robot.getScene().getPlayer().getFront().getOption());
            robot.press(Key.ESCAPE);
            assertFalse(robot.play.isPaused());
            robot.hold(Key.UP, 15 * Game.RATE);
            robot.end();
            assertEquals(FrontOption.FRONT, robot.flow.getSettings().getRideView());
        }
    }

    /**
     * Test that the view switched in a ride stays the one of the session through the options of the pause, that show it,
     * and is kept at the end.
     */
    @Test
    void testViewKept()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.AFTERNOON);
            final FirstScene scene = robot.getScene();
            final SurfRobot surfer = new SurfRobot(scene, robot::play);
            while (scene.getSurfer().getRides().getRide().isEmpty())
            {
                surfer.play();
            }
            robot.play(0.0, 0.0, false, false);
            assertEquals(FrontOption.ABOVE, scene.getPlayer().getFront().getOption());
            robot.press(Key.V);
            assertEquals(FrontOption.FRONT, scene.getPlayer().getFront().getOption());

            robot.press(Key.ESCAPE);
            final PlayPause pause = robot.getSession().getPause().orElseThrow();
            robot.click(pause.getPage().getArea(PlayPause.OPTIONS_PAGE).orElseThrow());
            assertTrue(pause.getOptions().isPresent());
            assertEquals(FrontOption.FRONT, robot.flow.getSettings().getRideView());
            robot.press(Key.ESCAPE);
            assertTrue(pause.getOptions().isEmpty());
            robot.press(Key.ESCAPE);
            assertFalse(robot.play.isPaused());
            assertEquals(FrontOption.FRONT, scene.getPlayer().getFront().getOption());
            robot.end();
            assertEquals(FrontOption.FRONT, robot.flow.getSettings().getRideView());
        }
    }

    /**
     * Test that the interface is written again once for each change of the options, not at each step they are open.
     */
    @Test
    void testRewritten()
    {
        final AtomicInteger written = new AtomicInteger();
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.getScene().setOverlay(new Overlay()
            {
                @Override
                public void accept(CommandBuffer commands)
                {
                    // nothing to draw
                }

                @Override
                public void rewrite()
                {
                    written.incrementAndGet();
                }
            });
            robot.press(Key.ESCAPE);
            final PlayPause pause = robot.getSession().getPause().orElseThrow();
            robot.click(pause.getPage().getArea(PlayPause.OPTIONS_PAGE).orElseThrow());
            robot.step(Game.RATE);
            assertEquals(0, written.get());
            robot.press(Key.RIGHT);
            assertEquals(SoundVolume.HIGH, robot.flow.getSettings().getVolume());
            assertEquals(1, written.get());
            robot.press(Key.ESCAPE);
            assertTrue(pause.getOptions().isEmpty());
            assertEquals(1, written.get());
        }
    }

    /**
     * Test the button of the corner, with the mouse and with a finger: it pauses and never leads the player.
     */
    @Test
    void testPauseButton()
    {
        for (final boolean touch : new boolean[] {false, true})
        {
            try (PlayRobot robot = new PlayRobot())
            {
                robot.touch.set(touch);
                robot.quick();
                robot.step(1);
                assertTrue(robot.getScene().getButtons().isPauseShown());
                assertTrue(robot.draw().stream().anyMatch(PlaySessionTest::isPauseIcon));
                final double x = robot.getScene().getSurfer().getX();
                robot.click(TouchButtons.PAUSE);
                final PlayPause pause = robot.getSession().getPause().orElseThrow();
                assertEquals(x, robot.getScene().getSurfer().getX());
                assertTrue(pause.getCanvas().getTexts().contains("You will go back to the menu."));
                robot.click(pause.getPage().getArea(PlayPause.KEEP).orElseThrow());
                assertFalse(robot.play.isPaused());
                robot.step(5);
                assertEquals(x, robot.getScene().getSurfer().getX());

                robot.click(TouchButtons.PAUSE);
                robot.click(robot.getSession()
                                 .getPause()
                                 .orElseThrow()
                                 .getPage()
                                 .getArea(PlayPause.END)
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
            robot.stay();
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
            assertTrue(steps < PaceTuning.SCREEN_TIRED_SECONDS_MAX * Game.RATE);
            robot.input.release(Key.DOWN);
            robot.step(1);
            assertEquals(List.of("No endurance left: the session is over."),
                         session.getNotice().getCanvas().getTexts());
            robot.step((int) (ScreenTuning.SCREEN_END_SECONDS * Game.RATE) - 5);
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
            robot.step(10);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());

            final EnergyTank energy = robot.getScene().getSurfer().getEnergy().getEndurance();
            final Career career = robot.flow.getCareer().orElseThrow();
            final double spent = 1.0 - energy.getLevel() / energy.getSize();
            final CareerCost cost = new CareerCost(robot.getScene().getTime(), spent);
            assertEquals(cost.seconds(), session.getCost().seconds());
            assertEquals(cost.energy(), session.getCost().energy(), PRECISION);
            final double form = career.getCharacter().form();
            robot.arrive();
            robot.skipSumUp();
            robot.click("next-day");
            assertEquals(form - cost.fatigue(), career.getCharacter().form(), PRECISION);
        }
    }

    /**
     * Test that a board that breaks ends the session once the player is back on the sand, says why, and that no session
     * can start any more without another board.
     */
    @Test
    void testBroken()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.hold(Key.UP, 10 * Game.RATE);
            final Surfer surfer = robot.getScene().getSurfer();
            assertTrue(surfer.getState().isInWater());
            final GearUse gear = surfer.getGear();
            while (!gear.isBroken())
            {
                gear.tumble(1.0, 0.1);
                gear.land();
            }
            final PlaySession session = robot.getSession();
            robot.input.press(Key.DOWN);
            while (!surfer.getState().isOnFeet())
            {
                robot.step(1);
                assertEquals(List.of(), session.getNotice().getCanvas().getCut());
            }
            robot.input.release(Key.DOWN);
            robot.step(1);
            assertEquals(List.of("Your board is broken: the session is over."),
                         session.getNotice().getCanvas().getTexts());
            assertEquals(LogEnd.BROKEN, session.getCount().end());
            robot.step((int) (ScreenTuning.SCREEN_END_SECONDS * Game.RATE) + 5);
            robot.arrive();
            robot.skipSumUp();
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            final Career career = robot.flow.getCareer().orElseThrow();
            assertFalse(career.getGear().getSet().has(GearKind.BOARD));
            robot.click("next-day");
            assertEquals(Optional.of(FlowRefusal.NO_BOARD), career.sessionRefusal(Slot.DAWN));
            robot.click("tab-equipment");
            assertTrue(robot.play.getScreens().getView().getCanvas().getTexts().contains("You have no board left."));
            assertEquals(Optional.empty(), career.buy(GearPiece.of(Board.SOFT_TOP)));
            assertEquals(Optional.empty(), career.sessionRefusal(Slot.DAWN));
        }
    }

    /**
     * Test that the player is told what happens to its equipment, one thing after the other, for some time each, and that
     * the wear stays with the game after the session.
     */
    @Test
    void testTold()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            final GearUse gear = robot.getScene().getSurfer().getGear();
            final PlaySession session = robot.getSession();
            assertEquals(List.of(), session.getNotice().getCanvas().getTexts());
            while (gear.hasBoard())
            {
                gear.tumble(0.9, 1.1);
            }
            // on the sand, the board is found at once
            final List<GearEvent> events = new ArrayList<>(gear.getEvents());
            events.add(GearEvent.BOARD_BACK);
            final ScreenTexts texts = robot.play.getScreens().getArt().getTexts();
            for (final GearEvent event : events)
            {
                robot.step(2);
                assertEquals(List.of(texts.get("gear-event", event)), session.getNotice().getCanvas().getTexts());
                robot.step((int) (GearTuning.TOLD_SECONDS * Game.RATE) - 2);
            }
            robot.step(2);
            assertEquals(List.of(), session.getNotice().getCanvas().getTexts());

            final GearSet back = gear.getSet();
            robot.end();
            final Career career = robot.flow.getCareer().orElseThrow();
            assertEquals(back, career.getGear().getSet());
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
            robot.quick();
            robot.exhaust();
            final Surfer surfer = robot.getScene().getSurfer();
            final double sand = robot.getScene().getBeach().waterline(surfer.getX(), robot.getScene().getTide());
            final double left = PlaySession.getWayBack(surfer, sand);
            assertTrue(left > ScreenTuning.SCREEN_TIRED_SECONDS);
            // the pause stops the time left
            robot.press(Key.ESCAPE);
            robot.step((int) (left * Game.RATE));
            robot.press(Key.ENTER);
            int steps = 0;
            while (robot.getSession().getNotice().getCanvas().getTexts().isEmpty())
            {
                // against the waves that carry it to the sand
                robot.input.press(Key.UP);
                robot.step(1);
                steps++;
            }
            assertEquals(left, steps / (double) Game.RATE, 0.5);
            assertTrue(robot.getScene().isInWater());
            robot.press(Key.ESCAPE);
            assertFalse(robot.play.isPaused());
            robot.arrive();
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
        }
    }

    /**
     * Test the time to come back: the shortest one next to the sand, the longest one from too far, and enough from the
     * outer limit against the strongest rip of the day of the year that has the strongest ones.
     */
    @Test
    void testWayBack()
    {
        final Surfer near = new Surfer(LENGTH, START, 20.0);
        assertEquals(ScreenTuning.SCREEN_TIRED_SECONDS, PlaySession.getWayBack(near, 10.0));
        assertEquals(PaceTuning.SCREEN_TIRED_SECONDS_MAX, PlaySession.getWayBack(near, -LENGTH));

        final int day = 72;
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Beach beach = new Sandbanks(weather,
                                          Tuning.VIEW_SEED,
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(day);
        for (final Slot slot : Slot.values())
        {
            final Conditions conditions = weather.at(day, slot);
            final double time = Calendar.time(day, slot);
            final double level = Tide.level(time);
            final PaddleWaves waves = PaddleSession.of(beach,
                                                       WaveSets.of(Tuning.VIEW_SEED, weather, day, slot),
                                                       conditions,
                                                       level,
                                                       1.0);
            final double x = findRip(beach, time, conditions);
            final Surfer surfer = new Surfer(beach.getLength(),
                                             x,
                                             LENGTH,
                                             new Energy(EnergyTuning.ENERGY_TANK, 1.0E-6));
            final double left = PlaySession.getWayBack(surfer, beach.waterline(x, level));
            double played = 0.0;
            boolean afloat = false;
            while (!afloat || !surfer.getState().isOnFeet())
            {
                played += PlayRobot.STEP;
                surfer.update(PlayRobot.STEP,
                              new PaddleInput(0.0, -1.0, false, false, waves, played, 1.0),
                              new SurferSea(beach, time, conditions));
                afloat |= surfer.getState().isAfloat();
                assertTrue(played < left, slot + ": " + surfer.getY() + " after " + left);
            }
            assertTrue(played > ScreenTuning.SCREEN_TIRED_SECONDS);
        }
    }

    /**
     * Find the strongest rip of a beach.
     * 
     * @param beach The beach.
     * @param time The time, in seconds.
     * @param conditions The conditions.
     * @return Its place alongshore, in meters.
     */
    private static double findRip(Beach beach, double time, Conditions conditions)
    {
        double found = 0.0;
        double strongest = -1.0;
        for (double x = Tuning.PLAYER_MARGIN; x < beach.getLength() - Tuning.PLAYER_MARGIN; x += 10.0)
        {
            final double out = beach.current(x, 90.0, time, conditions).out();
            if (out > strongest)
            {
                strongest = out;
                found = x;
            }
        }
        return found;
    }

    /**
     * Test that the texts of the skills fit in their place, whichever has the focus.
     * 
     * @param art What to draw with.
     * @param input The input.
     * @param training The skills.
     */
    private static void testSkills(ScreenArt art, ScreenInput input, Training training)
    {
        for (final Skill skill : Skill.values())
        {
            training.practice(skill, 1000.0);
        }
        try (PlaySkills skills = new PlaySkills(art, input, training, true))
        {
            assertEquals(List.of(), skills.getCanvas().getCut());
            // the title, three texts in each cell with the one of the level, the detail and the button
            assertEquals(1 + 3 * (Skill.values().length + 1) + 2, skills.getCanvas().getTexts().size());
        }
    }

    /**
     * Test the skills, read from the pause: they show what the session teaches so far, one by one with the keys, the
     * mouse or a finger, and their button or going back leads to the pause again.
     */
    @Test
    void testSkills()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.getScene().getSurfer().getEnergy().getTraining().practice(Skill.PADDLING, 1000.0);
            robot.press(Key.ESCAPE);
            final PlayPause pause = robot.getSession().getPause().orElseThrow();
            for (final int key : new int[] {Key.ENTER, Key.ESCAPE})
            {
                robot.click(pause.getPage().getArea(PlayPause.SKILLS_PAGE).orElseThrow());
                final PlaySkills skills = pause.getSkills().orElseThrow();
                final List<String> texts = skills.getCanvas().getTexts();
                assertTrue(texts.stream().anyMatch(text -> text.contains("% (+")), texts.toString());
                assertTrue(texts.contains("Speed x1.00, cost x1.00"), texts.toString());
                assertFalse(robot.draw().isEmpty());
                robot.click(skills.getPage().getArea("skill-3").orElseThrow());
                assertEquals("skill-3", skills.getPage().getFocus().orElseThrow());
                assertTrue(skills.getCanvas()
                                 .getTexts()
                                 .stream()
                                 .anyMatch(text -> text.startsWith("The time you paddle raises it")));
                robot.press(Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN);
                assertEquals(PlaySkills.BACK, skills.getPage().getFocus().orElseThrow());
                robot.press(key);
                assertTrue(pause.getSkills().isEmpty());
                assertTrue(robot.play.isPaused());
                assertEquals(PlayPause.SKILLS_PAGE, pause.getPage().getFocus().orElseThrow());
            }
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
            for (final String reason : List.of("menu", "once", "short"))
            {
                for (final boolean keyboard : new boolean[] {true, false})
                {
                    try (PlayPause pause = new PlayPause(art,
                                                         new Flow(),
                                                         new ScreenInput(input),
                                                         new Training(Skills.INITIAL),
                                                         reason,
                                                         keyboard))
                    {
                        assertEquals(List.of(), pause.getCanvas().getCut());
                        // the title, the reason and the buttons, that of the keys for who has some
                        assertEquals(keyboard ? 7 : 6, pause.getCanvas().getTexts().size());
                    }
                }
            }
            try (PlayKeys keys = new PlayKeys(art, new ScreenInput(input)))
            {
                assertEquals(List.of(), keys.getCanvas().getCut());
                assertEquals(25, keys.getCanvas().getTexts().size());
            }
            for (final double level : new double[] {0.1, 0.4, 1.0})
            {
                testSkills(art, new ScreenInput(input), new Training(Skills.of(level)));
            }
            final PlayNotice notice = new PlayNotice(art);
            notice.show(true, "session.exhausted");
            assertEquals(List.of(), notice.getCanvas().getCut());
            assertEquals(1, notice.getCanvas().getTexts().size());
            for (final GearEvent event : GearEvent.values())
            {
                notice.show(true, "gear-event." + ScreenTexts.id(event));
                assertEquals(List.of(), notice.getCanvas().getCut(), event.name());
            }
            notice.show(true, "session.broken");
            assertEquals(List.of(), notice.getCanvas().getCut());
            for (final String reason : new String[] {"short", "once", "menu"})
            {
                notice.showLeaving(true, reason, 0.0);
                assertEquals(List.of(), notice.getCanvas().getCut(), reason);
                notice.showLeaving(true, reason, 0.5);
                assertEquals(List.of(), notice.getCanvas().getCut(), reason);
                assertEquals(2, notice.getCanvas().getTexts().size());
            }
        }
    }

    /**
     * Test that the board of the session changes the timed action of its waves, and its seed the weather.
     */
    @Test
    void testGear()
    {
        final CareerSession quick = CareerSession.quick(Difficulty.ARCADE);
        assertNotEquals(getWindow(with(quick, Board.SHORTBOARD)), getWindow(with(quick, Board.LONGBOARD)));

        final CareerSession other = new CareerSession(quick.seed() + 1,
                                                      quick.day(),
                                                      quick.slot(),
                                                      quick.gear(),
                                                      quick.wear(),
                                                      quick.tank(),
                                                      quick.energy(),
                                                      quick.water(),
                                                      quick.skills(),
                                                      quick.difficulty(),
                                                      null,
                                                      null);
        try (FirstScene scene = create(other, Controls.create(Game.createResources())))
        {
            assertEquals(new Weather(other.seed()).at(other.day(), other.slot()), scene.getWaves().getConditions());
        }
    }

    /**
     * Get a session with another board, on a day whose waves break straight out: those of the quick session peel away
     * from it.
     * 
     * @param session The session.
     * @param board The board.
     * @return The session with it.
     */
    private static CareerSession with(CareerSession session, Board board)
    {
        return new CareerSession(session.seed(),
                                 PaddleRobot.BIG_DAY,
                                 PaddleRobot.BIG_SLOT,
                                 GearSet.complete(board, Wetsuit.SUIT_3_2, session.water()),
                                 session.wear(),
                                 session.tank(),
                                 session.energy(),
                                 session.water(),
                                 session.skills(),
                                 session.difficulty(),
                                 null,
                                 null);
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

    /**
     * Test that the button B of a gamepad pauses a session, and goes on with it when pressed again.
     */
    @Test
    void testGamepad()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.press(GamepadButton.B);
            assertTrue(robot.play.isPaused());
            robot.press(GamepadButton.B);
            assertFalse(robot.play.isPaused());
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
        }
    }

    /**
     * Test that a look at the water does not use the day: the calendar still offers its slots, and the log is empty.
     */
    @Test
    void testShort()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.AFTERNOON);
            robot.hold(Key.UP, 15 * Game.RATE);
            assertTrue(robot.getSession().getCount().seconds() > 0.0);
            robot.end();
            final Career career = robot.flow.getCareer().orElseThrow();
            assertFalse(career.isSessionDone());
            assertEquals(0, career.getLog().entries().size());
            assertEquals("slot-2", robot.play.getScreens().getView().getPage().getFocus().orElseThrow());
            robot.surf(Slot.DAWN);
            robot.stay();
            robot.press(Key.ESCAPE);
            assertTrue(robot.getSession()
                            .getPause()
                            .orElseThrow()
                            .getCanvas()
                            .getTexts()
                            .contains("You only surf once a day."));
        }
    }
}
