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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.career.QuickSession;
import com.b3dgs.swellwindow.career.QuickSetting;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenTuning;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.SkyKind;

/**
 * Test {@link Play}: the walk of REQ-03 from the menu to a session and back, and what each session starts with.
 */
final class PlayTest
{
    /** Precision of the energies and of the times. */
    private static final double PRECISION = 1.0E-9;
    /** Pixels of a large image. */
    private static final int LARGE = 1024 * 1024;

    /**
     * Test the walk with the keys alone: the menu, a new game, a session, back to the calendar, the next day, the menu,
     * the game continued, then left.
     */
    @Test
    void testWalk()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            final Flow flow = robot.flow;
            assertEquals(FlowScreen.MENU, flow.getScreen());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, flow.getScreen());
            final Career career = flow.getCareer().orElseThrow();
            final int day = career.getDay();
            // the best slot of the day is chosen: the afternoon
            robot.press(Key.DOWN, Key.DOWN, Key.DOWN, Key.RIGHT, Key.ENTER);
            assertEquals(FlowScreen.SESSION, flow.getScreen());
            assertTrue(robot.play.isLeaving());
            assertEquals(Optional.empty(), robot.play.getSession());
            robot.arrive();
            robot.hold(Key.RIGHT, 30);
            assertEquals(SurferState.STANDING, robot.getScene().getSurfer().getState());

            robot.stay();
            robot.end();
            assertEquals(FlowScreen.CALENDAR, flow.getScreen());
            assertEquals(day, career.getDay());
            assertTrue(career.isSessionDone());
            assertTrue(career.calendar().get(0).slots().get(0).past());
            assertEquals("tab-calendar", robot.play.getScreens().getView().getPage().getFocus().orElseThrow());
            robot.press(Key.DOWN, Key.DOWN, Key.RIGHT, Key.RIGHT);
            assertEquals("next-day", robot.play.getScreens().getView().getPage().getFocus().orElseThrow());
            robot.press(Key.ENTER);
            assertEquals(day + 1, career.getDay());
            robot.skipClock();

            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.MENU, flow.getScreen());
            assertFalse(robot.play.isQuitAsked());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, flow.getScreen());
            assertEquals(career, flow.getCareer().orElseThrow());
            robot.press(Key.ESCAPE);
            robot.input.press(Key.ESCAPE);
            robot.step(1);
            assertTrue(robot.play.isQuitAsked());
        }
    }

    /**
     * Test that nothing can be continued before a game starts, that a game can be continued from then on, with or
     * without a session, and that a new one starts again.
     */
    @Test
    void testContinue()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            assertTrue(robot.flow.refusal(FlowMove.CONTINUE).isPresent());
            robot.click("new-game");
            robot.click("next-day");
            final int day = robot.flow.getCareer().orElseThrow().getDay();
            robot.click("menu");
            assertFalse(robot.flow.refusal(FlowMove.CONTINUE).isPresent());
            robot.click("continue");
            assertEquals(day, robot.flow.getCareer().orElseThrow().getDay());
            robot.surf(Slot.DAWN);
            robot.end();
            robot.click("menu");
            assertFalse(robot.flow.refusal(FlowMove.CONTINUE).isPresent());
            robot.click("new-game");
            assertEquals(FlowScreen.CONFIRM, robot.flow.getScreen());
            robot.press(Key.RIGHT, Key.ENTER);
            assertFalse(robot.flow.getCareer().orElseThrow().isSessionDone());
        }
    }

    /**
     * Test that the session is the one of the calendar: its day, its slot, the conditions it shows, the banks of that
     * day, and the character and the gear chosen.
     */
    @Test
    void testSessionOfTheCalendar()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.click("new-game");
            robot.click("tab-equipment");
            final Career career = robot.flow.getCareer().orElseThrow();
            robot.click("sheet-inventory");
            robot.click("item-" + career.getGear().find(Wetsuit.SUIT_3_2).orElseThrow().id());
            robot.click("take");
            robot.click("tab-calendar");
            final Slot slot = Slot.AFTERNOON;
            final Forecast shown = career.calendar().get(0).slots().get(slot.ordinal()).forecast();
            robot.surf(slot);

            final FirstScene scene = robot.getScene();
            assertEquals(career.getDay(), scene.getDay());
            assertEquals(slot, scene.getSlot());
            assertEquals(Calendar.time(career.getDay(), slot), scene.getDate(), PRECISION);
            final Conditions played = scene.getWaves().getConditions();
            assertEquals(career.getWeather().at(career.getDay(), slot), played);
            assertEquals(shown.swell(), played.primary());
            assertEquals(shown.wind(), played.wind());
            assertEquals(shown.water(), played.water());
            final Beach beach = new Sandbanks(career.getWeather(),
                                              career.getSeed(),
                                              Tuning.BEACH_UNITS,
                                              Tuning.BEACH_FACE_SLOPE).at(career.getDay());
            for (int x = 0; x < beach.getLength(); x += 50)
            {
                assertEquals(beach.barDepth(x), scene.getBeach().barDepth(x));
            }

            final CareerSession session = robot.flow.getSession().orElseThrow();
            assertEquals(Wetsuit.SUIT_3_2, session.gear().getSuit().orElseThrow());
            assertEquals(career.getGear().getSet().getBoard().orElseThrow(), session.gear().getBoard().orElseThrow());
            assertEquals(Difficulty.ARCADE, session.difficulty());
            assertEquals(session.difficulty(), scene.getSurfer().getEnergy().getDifficulty());
            final EnergyTank energy = scene.getSurfer().getEnergy().getEndurance();
            assertEquals(career.getCharacter().skills().getTank(), energy.getSize(), PRECISION);
            assertEquals(career.getCharacter().skills().getTank() * career.getCharacter().form(), energy.getLevel(), PRECISION);
        }
    }

    /**
     * Test that a second session keeps nothing of the first one: another beach, its own waves, the player on the sand
     * with the energy of its day, and no image more.
     */
    @Test
    void testFresh()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.MORNING);
            final int alive = robot.count();
            final FirstScene first = robot.getScene();
            final double startX = first.getSurfer().getX();
            robot.stay();
            robot.exhaust();
            robot.end();
            final int screens = robot.count();
            final Career career = robot.flow.getCareer().orElseThrow();
            robot.click("next-day");
            assertTrue(career.getCharacter().form() < 1.0);

            robot.surf(Slot.DAWN);
            final FirstScene second = robot.getScene();
            assertNotSame(first, second);
            assertEquals(alive, robot.count());
            assertEquals(career.getDay(), second.getDay());
            assertEquals(Slot.DAWN, second.getSlot());
            assertEquals(career.getWeather().at(career.getDay(), Slot.DAWN), second.getWaves().getConditions());
            assertEquals(0L, second.getSteps());
            assertEquals(startX, second.getSurfer().getX());
            assertEquals(SurferState.STANDING, second.getSurfer().getState());
            assertEquals(Optional.empty(), second.getSurfer().getLastPass());
            assertFalse(second.isExhausted());
            assertEquals(career.getCharacter().form(),
                         second.getSurfer().getEnergy().getEndurance().getLevel() / career.getCharacter().skills().getTank(),
                         PRECISION);
            robot.end();
            assertEquals(screens, robot.count());
        }
    }

    /**
     * Test that a session that starts, then ends, loads again neither the pictures of the interface nor those of the
     * beach, and that nothing is left once the game is closed.
     */
    @Test
    void testImagesKept()
    {
        final PlayRobot robot = new PlayRobot();
        final RecordingBackend backend = robot.backend;
        final List<Integer> large = getLarge(backend, 0);
        assertFalse(large.isEmpty());
        robot.click("new-game");
        final int before = countCreated(backend);
        robot.surf(Slot.DAWN);
        assertEquals(List.of(), getLarge(backend, before));
        assertTrue(large.stream().allMatch(backend::isAlive));
        final int session = countCreated(backend);
        robot.end();
        assertEquals(List.of(), getLarge(backend, session));
        assertTrue(large.stream().allMatch(backend::isAlive));
        robot.close();
        assertEquals(0, robot.count());
    }

    /**
     * Test that a beach goes before the next one comes, so that a game never has the memory of two of them: once the
     * next one is there, the only textures left of the last frame are those it still has at the end of the change.
     */
    @Test
    void testOneBeach()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.draw();
            final List<Integer> last = robot.backend.getLastFrame()
                                                    .stream()
                                                    .map(command -> Integer.valueOf(command.getTexture()))
                                                    .distinct()
                                                    .toList();
            final List<Integer> left = new ArrayList<>();
            robot.onBeach = () -> last.stream().filter(robot.backend::isAlive).forEach(left::add);
            robot.surf(Slot.DAWN);
            assertEquals(last.stream().filter(robot.backend::isAlive).toList(), left);
            assertTrue(left.size() < last.size());
        }
    }

    /**
     * Get the number of textures created.
     * 
     * @param backend The renderer.
     * @return The number, one more than the last one.
     */
    private static int countCreated(RecordingBackend backend)
    {
        final int next = backend.create(1, 1, new int[1]);
        backend.release(next);
        return next + 1;
    }

    /**
     * Get the textures as large as the tiles of the beach or as the pictures of the equipment.
     * 
     * @param backend The renderer.
     * @param from The first texture looked at.
     * @return Those alive.
     */
    private static List<Integer> getLarge(RecordingBackend backend, int from)
    {
        return IntStream.range(from, countCreated(backend))
                        .filter(backend::isAlive)
                        .filter(texture -> backend.getTextureWidth(texture) * backend.getTextureHeight(texture) >= LARGE)
                        .boxed()
                        .toList();
    }

    /**
     * Test that the sea behind the menu goes on while the picture goes dark, and that a session that is over does not.
     */
    @Test
    void testAliveWhileLeaving()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.click("quick-session");
            robot.click("go-surfing");
            assertTrue(robot.play.isLeaving());
            final FirstScene back = robot.getScene();
            final long before = back.getSteps();
            robot.step(5);
            assertTrue(robot.play.isLeaving());
            assertEquals(before + 5L, back.getSteps());
            robot.arrive();

            robot.press(Key.ESCAPE, Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN, Key.ENTER);
            assertTrue(robot.play.isLeaving());
            final FirstScene over = robot.getScene();
            final long last = over.getSteps();
            robot.step(5);
            assertTrue(robot.play.isLeaving());
            assertEquals(last, over.getSteps());
        }
    }

    /**
     * Test when the screens are there, for their music: on the menu and its pages, not once the picture goes dark for a
     * session nor in it, its pause included, then again from its sum-up, twice the same.
     */
    @Test
    void testOnScreens()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            for (int round = 0; round < 2; round++)
            {
                assertTrue(robot.play.isOnScreens());
                robot.click("quick-session");
                assertTrue(robot.play.isOnScreens());
                robot.click("go-surfing");
                assertTrue(robot.play.isLeaving());
                assertFalse(robot.play.isOnScreens());
                robot.arrive();
                assertFalse(robot.play.isOnScreens());
                robot.step(30);
                robot.press(Key.ESCAPE);
                assertTrue(robot.play.isPaused());
                assertFalse(robot.play.isOnScreens());
                robot.press(Key.ESCAPE);

                robot.ask();
                assertFalse(robot.play.isOnScreens());
                robot.arrive();
                // the sum-up of the session
                assertTrue(robot.play.getScreens().isShown());
                assertTrue(robot.play.isOnScreens());
                robot.skipSumUp();
                assertEquals(FlowScreen.MENU, robot.play.getFlow().getScreen());
            }
        }
    }

    /**
     * Test the quick session: the day and the slot of the first scene, without a game, then back to the menu, whatever
     * game is in progress.
     */
    @Test
    void testQuickSession()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.quick();
            assertEquals(Tuning.VIEW_DAY, robot.getScene().getDay());
            assertEquals(Tuning.VIEW_SLOT, robot.getScene().getSlot());
            assertEquals(CareerSession.quick(Difficulty.ARCADE), robot.flow.getSession().orElseThrow());
            robot.end();
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            assertEquals(Optional.empty(), robot.flow.getCareer());
            assertTrue(robot.flow.refusal(FlowMove.CONTINUE).isPresent());

            robot.surf(Slot.DAWN);
            robot.end();
            final Career career = robot.flow.getCareer().orElseThrow();
            robot.click("menu");
            robot.quick();
            robot.end();
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            assertFalse(robot.flow.refusal(FlowMove.CONTINUE).isPresent());
            assertEquals(career, robot.flow.getCareer().orElseThrow());
        }
    }

    /**
     * Test that the beach of a quick session is the one the player set: its slot, its swell, its wind, its sky and its
     * tide, that stay the same into the next slot.
     */
    @Test
    void testQuickChosen()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            final QuickSession quick = robot.flow.getQuick();
            quick.choose(QuickSetting.SLOT, Slot.AFTERNOON.ordinal());
            quick.choose(QuickSetting.SKY, SkyKind.RAIN_STEADY.ordinal());
            quick.choose(QuickSetting.TIDE, 0);
            quick.choose(QuickSetting.SWELL_HEIGHT, 5);
            quick.choose(QuickSetting.WIND_SPEED, 6);
            quick.choose(QuickSetting.BOARD, Board.EGG.ordinal());
            robot.quick();
            final FirstScene scene = robot.getScene();
            assertEquals(Slot.AFTERNOON, scene.getSlot());
            assertEquals(quick.getValue(QuickSetting.SWELL_HEIGHT, 5),
                         scene.getWaves().getConditions().primary().height());
            assertEquals(18.0, scene.getWaves().getConditions().wind().speed());
            assertEquals(SkyKind.RAIN_STEADY, robot.play.getSky().kind());
            assertEquals(Board.EGG, robot.flow.getSession().orElseThrow().gear().getBoard().orElseThrow());
            final double tide = scene.getTide();
            assertTrue(tide > 0.8, "tide " + tide);
            assertNotEquals(Tide.level(scene.getDate()), tide);
            assertEquals(Tide.level(scene.getWaves().getTideDate()), tide);
        }
    }

    /**
     * Test that sessions drawn at random can be played, whatever is drawn.
     */
    @Test
    void testQuickRandom()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            for (int draw = 0; draw < 6; draw++)
            {
                robot.click("quick-session");
                robot.click("random");
                robot.click("go-surfing");
                robot.arrive();
                robot.hold(Key.UP, 5 * Game.RATE);
                assertFalse(robot.draw().isEmpty());
                robot.end();
                assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            }
        }
    }

    /**
     * Test a game created on a session: it is there from the first step.
     */
    @Test
    void testStartsOnSession()
    {
        final Flow flow = new Flow();
        flow.ask(FlowMove.QUICK_SESSION);
        flow.ask(FlowMove.QUICK_START);
        try (PlayRobot robot = new PlayRobot("fr", flow))
        {
            assertFalse(robot.play.isLeaving());
            assertEquals(flow, robot.play.getFlow());
            robot.step(1);
            assertEquals(1L, robot.getScene().getSteps());
            robot.end();
            assertEquals(FlowScreen.MENU, flow.getScreen());
            assertTrue(robot.play.getScreens().isShown());
        }
    }

    /**
     * Test that the beach lives behind the screens with nobody on it, quieter than in a session.
     */
    @Test
    void testBack()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            final FirstScene back = robot.getScene();
            final List<List<Number>> first = robot.draw();
            robot.input.press(Key.UP);
            robot.step(60);
            assertEquals(60L, back.getSteps());
            assertNotEquals(first, robot.draw());
            assertEquals(SurferState.STANDING, back.getSurfer().getState());
            robot.input.release(Key.UP);
            robot.click("new-game");
            assertEquals(back, robot.getScene());
            robot.surf(Slot.DAWN);
            robot.end();
            assertEquals(List.of(ScreenTuning.SCREEN_SOUND, 1.0, ScreenTuning.SCREEN_SOUND), robot.volumes);
        }
    }

    /**
     * Test that the picture goes dark over the last screen, then comes back over the session, each in its time.
     */
    @Test
    void testDark()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.draw();
            assertEquals(0, countDark(robot));
            robot.press(Key.DOWN, Key.ENTER, Key.ENTER);
            final long half = Math.round(ScreenTuning.SCREEN_FADE_SECONDS * Game.RATE / 2.0);
            robot.step((int) half);
            assertTrue(robot.play.isLeaving());
            assertEquals(1, countDark(robot));
            // the waves go on behind, and the last screen is still there
            assertTrue(robot.backend.getLastFrame().stream().anyMatch(command -> command.getLayer() == 8));
            robot.arrive();
            assertEquals(1, countDark(robot));
            robot.step((int) (2 * half + 2));
            assertEquals(0, countDark(robot));
        }
    }

    /**
     * Count the darkness drawn.
     * 
     * @param robot The robot.
     * @return The number of commands over all the others.
     */
    private static long countDark(PlayRobot robot)
    {
        robot.draw();
        return robot.backend.getLastFrame()
                            .stream()
                            .filter(command -> command.getLayer() == 2 * ScreenCanvas.LAYERS)
                            .count();
    }

    /**
     * Test that the same input gives the same walk, frame by frame.
     */
    @Test
    void testSame()
    {
        assertEquals(walk(), walk());
    }

    /**
     * Play a walk with a session.
     * 
     * @return The state and the frame after each action.
     */
    private static List<List<Object>> walk()
    {
        final List<List<Object>> states = new ArrayList<>();
        try (PlayRobot robot = new PlayRobot())
        {
            final List<Runnable> walk = List.of(() -> robot.surf(Slot.EVENING),
                                                () -> robot.hold(Key.LEFT, 40),
                                                () -> robot.hold(Key.UP, 400),
                                                () -> robot.press(Key.SPACE),
                                                () -> robot.press(Key.ESCAPE),
                                                () -> robot.press(Key.ESCAPE),
                                                () -> robot.hold(Key.DOWN, 100),
                                                robot::end,
                                                () -> robot.click("next-day"));
            for (final Runnable action : walk)
            {
                action.run();
                final Surfer surfer = robot.getScene().getSurfer();
                states.add(List.of(robot.flow.getScreen(),
                                   Double.valueOf(surfer.getX()),
                                   Double.valueOf(surfer.getY()),
                                   Double.valueOf(surfer.getEnergy().getEndurance().getLevel()),
                                   robot.flow.getCareer().orElseThrow().getCharacter(),
                                   robot.draw()));
            }
        }
        return states;
    }

    /**
     * Test that all the images are released, from the screens and from a session with its pause.
     */
    @Test
    void testClose()
    {
        final PlayRobot robot = new PlayRobot();
        robot.close();
        assertEquals(0, robot.count());

        final PlayRobot other = new PlayRobot();
        other.surf(Slot.DAWN);
        other.press(Key.ESCAPE);
        assertTrue(other.play.isPaused());
        other.close();
        assertEquals(0, other.count());
    }
}
