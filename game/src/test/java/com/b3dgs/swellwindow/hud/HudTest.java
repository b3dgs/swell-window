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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.render.Viewport;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Breath;
import com.b3dgs.swellwindow.body.BreathTuning;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.hud.action.HudResult;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.scene.Overlay;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.settings.PaddleOption;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test {@link Hud} and its parts over a paddle-out in the scene.
 */
final class HudTest
{
    /** Layer of the marks of the peaks, over the world and under the panels. */
    private static final int MARKS = 1;
    /**
     * Get the texts of a language.
     * 
     * @param language The language.
     * @return The texts.
     */
    private static StringTable strings(String language)
    {
        return Strings.load(Game.createResources(), language);
    }

    /**
     * Get the gauge drawn, once a wave comes.
     * 
     * @param robot The robot.
     * @return The gauge.
     */
    private static HudGauge gauge(PaddleRobot robot)
    {
        return robot.getHud().getGauge().orElseThrow();
    }

    /**
     * Meet the first wave with a press at a place of its gauge.
     * 
     * @param away The place from the best moment, over the half width of the window.
     * @return The result shown.
     */
    private static HudResult press(double away)
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            final TimedAction gauge = robot.goToGauge();
            robot.press(gauge, gauge.getBest() + away * (gauge.getEnd() - gauge.getBest()));
            final HudResult result = gauge(robot).result();
            assertTrue(robot.getHud()
                            .getPainter()
                            .getTexts()
                            .contains(strings(Strings.REFERENCE).get("result." + ScreenTexts.id(result))));
            return result;
        }
    }

    /**
     * Press the key of the lookout and wait for the change of the picture.
     * 
     * @param robot The player.
     */
    private static void look(PaddleRobot robot)
    {
        robot.getInput().press(Key.V);
        robot.advance();
        robot.getInput().release(Key.V);
        for (int step = 0; step < 2 * Game.RATE; step++)
        {
            robot.advance();
        }
    }

    /**
     * Test what is told of the lookout: how to open it on the sand, for a time, then how to leave it at each opening,
     * for a time too, without the arrow over the player, and nothing more once it has been used; the conditions show there on a
     * touch screen too.
     */
    @Test
    void testLookout()
    {
        for (final boolean touch : new boolean[] {false, true})
        {
            try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                     PaddleRobot.CALM_SLOT,
                                                     Strings.REFERENCE,
                                                     () -> touch))
            {
                look(robot);
                final HudHint leave = touch ? HudHint.LOOKOUT_LEAVE_TOUCH : HudHint.LOOKOUT_LEAVE;
                assertSame(leave, robot.getHud().getCorner().orElseThrow().note().hint());
                assertTrue(robot.getHud().getCue().isEmpty());
                assertTrue(hasConditions(robot));
                for (int step = 0; step < ScreenTuning.HUD_HINT_SECONDS * Game.RATE; step++)
                {
                    robot.advance();
                }
                assertTrue(robot.getScene().getLookout().isShown());
                assertTrue(robot.getHud().getCorner().isEmpty());
                look(robot);
                assertEquals(Boolean.valueOf(!touch), Boolean.valueOf(hasConditions(robot)));
                for (int step = 0; step < 2 * ScreenTuning.HUD_HERE_SECONDS * Game.RATE; step++)
                {
                    robot.step(0.0, false, false);
                }
                assertTrue(robot.getHud().getCorner().isEmpty());
            }
        }
        try (PaddleRobot robot = new PaddleRobot())
        {
            int told = 0;
            for (int step = 0; step < 2 * ScreenTuning.HUD_HINT_SECONDS * Game.RATE; step++)
            {
                robot.step(0.0, false, false);
                told += robot.getHud().getCorner().filter(now -> now.note().hint() == HudHint.LOOKOUT).isPresent() ? 1
                                                                                                                 : 0;
            }
            assertEquals(ScreenTuning.HUD_HINT_SECONDS * Game.RATE, told, 2.0);
        }
    }

    /**
     * Check if the conditions of the sea are drawn.
     * 
     * @param robot The player.
     * @return <code>true</code> if so.
     */
    private static boolean hasConditions(PaddleRobot robot)
    {
        return robot.draw()
                    .stream()
                    .filter(command -> command.getLayer() > MARKS)
                    .anyMatch(command -> ScreenPlaces.CONDITIONS.contains(command.getX(), command.getY()));
    }

    /**
     * Test that only an arrow over the player is drawn on the sand at the start, then nothing for who has looked at the
     * sea from there, and nothing once back from the water.
     */
    @Test
    void testSand()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            while (robot.getScene().getTime() < ScreenTuning.HUD_HERE_SECONDS - PaddleRobot.STEP)
            {
                robot.step(0.0, false, false);
                final HudCue cue = robot.getHud().getCue().orElseThrow();
                assertSame(HudCue.Kind.HERE, cue.kind());
                final double row = robot.getScene().getView().toScreenY(robot.getSurfer().getY());
                assertTrue(cue.panel().y() + cue.panel().height() < row);
                assertTrue(robot.getHud().getCorner().isEmpty());
            }
            assertFalse(robot.draw().isEmpty());
            look(robot);
            look(robot);
            for (int step = 0; step < Game.RATE; step++)
            {
                robot.step(0.0, step == 1, step == 2);
                assertDrawn(robot, false);
            }
            robot.goUntil(SurferState.ENTERING);
            assertDrawn(robot, false);
            robot.goUntil(SurferState.PADDLING);
            assertDrawn(robot, true);

            while (robot.getSurfer().getState() != SurferState.WALKING)
            {
                robot.step(-1.0, false, false);
            }
            assertDrawn(robot, false);
        }
    }

    /**
     * Assert that the interface is drawn or not.
     * 
     * @param robot The robot.
     * @param shown <code>true</code> if it has to be.
     */
    private static void assertDrawn(PaddleRobot robot, boolean shown)
    {
        assertEquals(Boolean.valueOf(shown), Boolean.valueOf(robot.getHud().getCorner().isPresent()));
        // over the world and the marks of the peaks, whose layers are the first ones, at the size of the frame, beside
        // the times, the compass and the conditions, that are always there
        final List<RecordedCommand> over = robot.draw()
                                                .stream()
                                                .filter(command -> command.getLayer() > MARKS)
                                                .filter(command -> !isAlways(command))
                                                .toList();
        assertEquals(Boolean.valueOf(shown), Boolean.valueOf(!over.isEmpty()));
        final Viewport whole = new Viewport(0, 0, Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);
        assertTrue(over.stream().allMatch(command -> command.getViewport().equals(whole)));
    }

    /**
     * Check if a drawing is one of what is always there.
     * 
     * @param command The drawing.
     * @return <code>true</code> for the times, the compass with its marks, and the conditions.
     */
    private static boolean isAlways(RecordedCommand command)
    {
        final double x = command.getX();
        final double y = command.getY();
        return HudClock.PANEL.contains(x, y)
               || ScreenPlaces.CONDITIONS.contains(x, y)
               || x >= ScreenPlaces.COMPASS.x() - ScreenTuning.HUD_MARGIN
                  && y < ScreenPlaces.COMPASS.y() + ScreenPlaces.COMPASS.height();
    }

    /**
     * Test that the gauge drawn is the one of the rule at each step, near the player, and that it goes with the wave.
     */
    @Test
    void testGauge()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            final Surfer surfer = robot.getSurfer();
            final BeachView view = robot.getScene().getView();
            int running = 0;
            for (int step = 0; step < 60 * Game.RATE; step++)
            {
                robot.playBest();
                final Optional<TimedAction> rule = surfer.getGauge();
                final Optional<HudGauge> drawn = robot.getHud().getGauge();
                if (rule.isPresent())
                {
                    final HudGauge shown = drawn.orElseThrow();
                    assertEquals(rule.get().getCursor() * ScreenTuning.HUD_GAUGE_WIDTH, shown.cursor(), 0.5);
                    assertEquals(rule.get().getStart() * ScreenTuning.HUD_GAUGE_WIDTH, shown.start(), 0.5);
                    assertEquals(rule.get().getBest() * ScreenTuning.HUD_GAUGE_WIDTH, shown.best(), 0.5);
                    assertEquals(rule.get().getEnd() * ScreenTuning.HUD_GAUGE_WIDTH, shown.end(), 0.5);
                    assertEquals(Boolean.valueOf(surfer.isWaveTooStrong()), Boolean.valueOf(shown.action().isStrong()));
                    assertNull(shown.result());
                    final ScreenArea panel = shown.panel();
                    final double column = view.toScreenX(surfer.getX());
                    final double row = view.toScreenY(surfer.getY());
                    assertEquals(column, panel.x() + HudGauge.WIDTH / 2.0, 1.0);
                    assertEquals(row + ScreenTuning.HUD_GAUGE_AWAY, panel.y(), 1.0);
                    // never the hint of the other kind of wave
                    final HudCorner.Note note = robot.getHud().getCorner().orElseThrow().note();
                    final HudHint other = shown.action().isStrong() ? HudHint.DIVE : HudHint.BAIL;
                    assertTrue(note == null || note.hint() != other);
                    running++;
                }
                else
                {
                    assertTrue(drawn.isEmpty() || drawn.get().result() != null);
                }
            }
            assertTrue(running > 2 * Game.RATE, "running " + running);
        }
    }

    /**
     * Test what a press is said to be: too early, early, good, late, and missed without any.
     */
    @Test
    void testResults()
    {
        assertSame(HudResult.TOO_EARLY, press(-1.5));
        assertSame(HudResult.EARLY, press(-0.8));
        assertSame(HudResult.GOOD, press(0.0));
        assertSame(HudResult.LATE, press(0.8));
        try (PaddleRobot robot = PaddleRobot.big())
        {
            robot.goUntil(SurferState.TUMBLING);
            assertSame(HudResult.MISSED, gauge(robot).result());
            assertFalse(HudResult.MISSED.isPassed());
            final int cost = robot.getHud().getCorner().orElseThrow().bar().cost();
            assertTrue(cost > 0);
            for (int step = 0; step < ScreenTuning.HUD_RESULT_SECONDS * Game.RATE; step++)
            {
                robot.step(1.0, false, false);
            }
            assertTrue(robot.getHud().getGauge().isEmpty());
            assertEquals(0, robot.getHud().getCorner().orElseThrow().bar().cost());
        }
    }

    /**
     * Test that a press too early is told at once, and stays so when the wave takes the player.
     */
    @Test
    void testTooEarly()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            robot.press(robot.goToGauge(), 0.1);
            assertSame(HudResult.TOO_EARLY, gauge(robot).result());
            assertSame(SurferState.PADDLING, robot.getSurfer().getState());
            robot.goUntil(SurferState.TUMBLING);
            assertSame(HudResult.TOO_EARLY, gauge(robot).result());
        }
    }

    /**
     * Test a wave too strong: another color and another icon than a wave to dive, and a press throws the board away.
     */
    @Test
    void testStrong()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            final StringTable texts = strings(Strings.REFERENCE);
            robot.goToGauge();
            final List<Integer> dive = colors(robot);
            assertTrue(robot.getHud().getPainter().getTexts().contains(texts.get("gauge.dive")));
            while (!robot.getSurfer().isWaveTooStrong())
            {
                robot.playBest();
            }
            assertTrue(gauge(robot).action().isStrong());
            assertEquals(0, gauge(robot).start());
            assertEquals(gauge(robot).best(), gauge(robot).end());
            assertTrue(robot.getHud().getPainter().getTexts().contains(texts.get("gauge.bail")));
            assertTrue(robot.getHud().getPainter().getTexts().contains(texts.get("hint.bail")));
            final List<Integer> bail = colors(robot);
            assertTrue(bail.contains(dive.get(0)));
            assertFalse(dive.containsAll(bail));

            robot.step(1.0, true, false);
            assertSame(SurferState.BAILING, robot.getSurfer().getState());
            assertSame(HudResult.THROWN, gauge(robot).result());
        }
    }

    /**
     * Get the colors of the gauge drawn.
     * 
     * @param robot The robot.
     * @return The colors of the plain areas in its panel, in the order they are drawn.
     */
    private static List<Integer> colors(PaddleRobot robot)
    {
        final ScreenArea panel = gauge(robot).panel();
        final List<Integer> colors = new ArrayList<>();
        for (final RecordedCommand command : robot.draw())
        {
            if (robot.getBackend().getTextureWidth(command.getTexture()) == 1
                && panel.contains(command.getX(), command.getY()))
            {
                colors.add(Integer.valueOf(command.getTint()));
            }
        }
        return colors;
    }

    /**
     * Test the comfort: the cursor at the value, out of the band on the side of the suit, which flashes and tells it
     * once.
     */
    @Test
    void testComfort()
    {
        assertComfort(Wetsuit.SUIT_2_2, 10.0, HudHint.COLD);
        assertComfort(Wetsuit.SUIT_5_4, 25.0, HudHint.HOT);
        assertEquals(ScreenTuning.HUD_RING_STEPS / 2, HudCorner.Warmth.toStep(0.0));
        assertTrue(HudCorner.Warmth.COLD > 0 && HudCorner.Warmth.HOT < ScreenTuning.HUD_RING_STEPS);
    }

    /**
     * Paddle with the wrong suit until its hint, then for the time it stays.
     * 
     * @param suit The suit.
     * @param water The water temperature, in degrees Celsius.
     * @param hint The hint.
     */
    private static void assertComfort(Wetsuit suit, double water, HudHint hint)
    {
        final CareerSession plain = CareerSession.plain(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final CareerSession session = new CareerSession(plain.seed(),
                                                        plain.day(),
                                                        plain.slot(),
                                                        GearSet.complete(Board.SHORTBOARD, suit, water),
                                                        plain.wear(),
                                                        plain.tank(),
                                                        plain.energy(),
                                                        water,
                                                        plain.skills(),
                                                        plain.difficulty(),
                                                        null,
                                                        null);
        try (PaddleRobot robot = new PaddleRobot(session, Strings.REFERENCE, () -> false))
        {
            final Comfort comfort = robot.getSurfer().getComfort();
            robot.goUntil(SurferState.PADDLING);
            boolean told = false;
            int lit = 0;
            int out = 0;
            for (int step = 0; step < 60 * Game.RATE; step++)
            {
                robot.playBest();
                final HudCorner corner = robot.getHud().getCorner().orElseThrow();
                assertEquals(HudCorner.Warmth.toStep(comfort.getValue()), corner.warmth().cursor());
                if (comfort.isCold() || comfort.isHot())
                {
                    out++;
                    lit += corner.warmth().lit() ? 1 : 0;
                    told |= corner.note() != null && corner.note().hint() == hint;
                }
                else
                {
                    assertFalse(corner.warmth().lit());
                }
            }
            assertTrue(told);
            assertTrue(out > ScreenTuning.HUD_FLASH_SECONDS * Game.RATE, "out " + out);
            assertEquals(ScreenTuning.HUD_FLASH_SECONDS * Game.RATE / 2.0, lit, 3.0);
            assertEquals(Boolean.valueOf(hint == HudHint.COLD), Boolean.valueOf(comfort.isCold()));
        }
    }

    /**
     * Test the hints: that of the first wave before its gauge, that of the sprint after it, that of the first wave again
     * for the time it had left with the next one, that of the lineup beyond the break, and at the bottom of the frame
     * when the player is at the top.
     */
    @Test
    void testHints()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final List<HudHint> shown = new ArrayList<>();
            boolean announced = false;
            HudCorner.Note last = null;
            // it leaves the sand when a wave comes to break before it
            for (int step = 0; step < 48 * Game.RATE; step++)
            {
                robot.step(0.0, false, false);
            }
            for (int step = 0; step < 80 * Game.RATE; step++)
            {
                robot.playBest();
                final HudCorner.Note note = robot.getHud().getCorner().map(HudCorner::note).orElse(null);
                if (note != null && (last == null || last.hint() != note.hint()))
                {
                    shown.add(note.hint());
                }
                // it goes to the bottom once at most
                assertTrue(last == null || note == null || last.hint() != note.hint() || !last.bottom() || note.bottom());
                announced |= note != null && note.hint() == HudHint.DIVE && robot.getSurfer().getGauge().isEmpty();
                last = note;
            }
            assertTrue(announced);
            assertEquals(List.of(HudHint.DIVE,
                                 HudHint.SPRINT,
                                 HudHint.DIVE,
                                 HudHint.SPRINT,
                                 HudHint.LINEUP,
                                 HudHint.PEAKS,
                                 HudHint.LOOK),
                         shown);
            assertNull(last);

            final Energy energy = robot.getSurfer().getEnergy();
            energy.spend(energy.getEndurance().getLevel() - 0.2 * EnergyTuning.ENERGY_TANK);
            robot.step(1.0, false, false);
            final HudCorner corner = robot.getHud().getCorner().orElseThrow();
            assertEquals(new HudCorner.Note(HudHint.REST, false), corner.note());
            assertTrue(corner.bar().low());

            // over the limit of the sea the player is at the top of the view
            while (robot.getSurfer().getY() < SeaTuning.SEA_LIMIT + 5.0)
            {
                robot.step(1.0, robot.isBest(), false);
            }
            assertEquals(Optional.of(new HudCorner.Note(HudHint.OUT, true)), robot.getHud().getCorner().map(HudCorner::note));
            // the ways to the peaks stay over that hint
            final int clear = Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN - HudCornerPainter.HINT_HEIGHT;
            assertFalse(robot.getHud().getPeaks().isEmpty());
            assertTrue(robot.getHud()
                            .getPeaks()
                            .stream()
                            .allMatch(peak -> peak.panel().y() + peak.panel().height() <= clear));
        }
    }

    /**
     * Test the two energies: full at the start; the burst goes down with the presses, then its hint shows; what is left of
     * both stays under their marks, that go down, and the hint of the mark shows once it came down enough.
     */
    @Test
    void testEnergies()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            robot.goUntil(SurferState.PADDLING);
            robot.step(1.0, false, false);
            final HudCorner start = robot.getHud().getCorner().orElseThrow();
            assertEquals(new HudCorner.Burst(ScreenTuning.HUD_RING_STEPS, ScreenTuning.HUD_RING_STEPS, false, 0),
                         start.burst());
            assertEquals(ScreenTuning.HUD_RING_STEPS, start.bar().mark());
            assertFalse(start.bar().low());

            final Energy energy = robot.getSurfer().getEnergy();
            energy.press(EnergyTuning.BURST_TANK / 2.0);
            robot.step(1.0, false, false);
            final HudCorner half = robot.getHud().getCorner().orElseThrow();
            assertEquals(ScreenTuning.HUD_RING_STEPS / 2.0, half.burst().level(), 1.0);
            assertFalse(half.burst().empty());
            energy.press(EnergyTuning.BURST_TANK);
            robot.step(1.0, false, false);
            final HudCorner empty = robot.getHud().getCorner().orElseThrow();
            assertEquals(0, empty.burst().level());
            assertTrue(empty.burst().mark() < ScreenTuning.HUD_RING_STEPS);
            assertTrue(empty.burst().empty());

            final Set<HudHint> told = EnumSet.noneOf(HudHint.class);
            energy.getEndurance().wear(1.1 * EnergyTuning.HUD_WORN * EnergyTuning.ENERGY_TANK);
            for (int step = 0; step < 80 * Game.RATE; step++)
            {
                robot.playBest();
                final HudCorner corner = robot.getHud().getCorner().orElseThrow();
                assertTrue(corner.bar().level() <= corner.bar().mark());
                assertTrue(corner.burst().level() <= corner.burst().mark());
                Optional.ofNullable(corner.note()).map(HudCorner.Note::hint).ifPresent(told::add);
            }
            assertTrue(told.containsAll(EnumSet.of(HudHint.WINDED, HudHint.WORN)), told.toString());
            assertFalse(told.contains(HudHint.REST));
            assertTrue(robot.getHud().getCorner().orElseThrow().bar().mark() < start.bar().mark());
        }
    }

    /**
     * Test the gauge of the breath: full at the start; short, it flashes and its hint tells how to keep it; in the danger
     * zone it flashes as long as it is there, with a hint that stays, and is back once the player rested.
     */
    @Test
    void testBreath()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            robot.goUntil(SurferState.PADDLING);
            robot.step(0.0, false, false);
            assertEquals(new HudCorner.Air(ScreenTuning.HUD_RING_STEPS, false, false, false), getAir(robot));

            final Breath breath = robot.getSurfer().getEnergy().getBreath();
            while (breath.getLevel() > (BreathTuning.BREATH_SHORT - 0.1) * breath.getSize())
            {
                breath.dive(0.5);
            }
            robot.step(0.0, false, false);
            robot.step(0.0, false, false);
            assertTrue(getAir(robot).low() && getAir(robot).lit());
            assertFalse(getAir(robot).danger());
            assertEquals(breath.getLevel() / breath.getSize() * ScreenTuning.HUD_RING_STEPS, getAir(robot).level(), 1.0);
            assertEquals(HudHint.BREATH, robot.getHud().getCorner().orElseThrow().note().hint());

            while (breath.getLevel() > 0.0)
            {
                breath.dive(0.0);
            }
            int lit = 0;
            int steps = 0;
            while (breath.getLevel() < (BreathTuning.BREATH_DANGER - 0.01) * breath.getSize())
            {
                robot.step(0.0, false, false);
                steps++;
                lit += getAir(robot).lit() ? 1 : 0;
                assertTrue(getAir(robot).danger());
                assertTrue(robot.getSurfer().getEnergy().getEndurance().getLevel() > 0.0);
            }
            assertEquals(steps / 2.0, lit, 0.1 * steps);
            assertEquals(HudHint.BREATHLESS, robot.getHud().getCorner().orElseThrow().note().hint());
            while (breath.isDanger())
            {
                robot.step(0.0, false, false);
            }
            robot.step(0.0, false, false);
            assertFalse(getAir(robot).danger());
            assertTrue(getAir(robot).low());
            assertNotEquals(HudHint.BREATHLESS,
                            Optional.ofNullable(robot.getHud().getCorner().orElseThrow().note())
                                    .map(HudCorner.Note::hint)
                                    .orElse(null));
        }
    }

    /**
     * Get the bar of the breath shown.
     * 
     * @param robot The player of the scene.
     * @return The bar.
     */
    private static HudCorner.Air getAir(PaddleRobot robot)
    {
        return robot.getHud().getCorner().orElseThrow().air();
    }

    /**
     * Test that every text fits in its place in every language, with a keyboard and without, with the aids and
     * without.
     */
    @Test
    void testLanguages()
    {
        final ScreenArea panel = HudGauge.place(640.0, 300.0);
        final HudCorner.Bar bar = new HudCorner.Bar(35, 52, 7, true, false);
        final HudCorner.Burst burst = new HudCorner.Burst(35, 52, false, 2);
        final HudCorner.Air air = new HudCorner.Air(35, true, false, true);
        final HudCorner.Warmth warmth = new HudCorner.Warmth(35, false);
        final Settings helped = new Settings();
        helped.setPaddle(PaddleOption.HOLD);
        helped.setTiming(TimingAid.AUTOMATIC);
        for (int rank = 0; rank < 2 * Strings.LANGUAGES.size(); rank++)
        {
            final String language = Strings.LANGUAGES.get(rank / 2);
            final Settings settings = rank % 2 == 0 ? new Settings() : helped;
            final ScreenArt art = new ScreenArt(Game.createResources(),
                                                new RecordingBackend(),
                                                new ScreenTexts(strings(language), settings));
            final HudPainter painter = new Hud(art).getPainter();
            for (final HudHint hint : HudHint.values())
            {
                final HudCorner.Note note = new HudCorner.Note(hint, hint == HudHint.REST);
                painter.compose(new HudCorner(bar, burst, air, warmth, note, null, null));
                assertEquals(List.of(), painter.getCut(), language);
                painter.compose(new HudCorner(bar,
                                              burst,
                                              air,
                                              warmth,
                                              note,
                                              null,
                                              new HudCorner.Touch(true, false, HudAction.BAIL, false)));
                assertEquals(List.of(), painter.getCut(), language);
            }
            for (final HudAction action : HudAction.values())
            {
                painter.compose(new HudGauge(panel, action, HudGauge.Pace.NONE, 0, 1, 2, 3, null));
                assertEquals(List.of(), painter.getCut(), language);
            }
            for (final HudResult result : HudResult.values())
            {
                painter.compose(new HudGauge(panel, HudAction.DIVE, HudGauge.Pace.NONE, 0, 1, 2, 3, result));
                assertEquals(List.of(), painter.getCut(), language);
            }
            art.close();
        }
    }

    /**
     * Test the place of the gauge: under the player, over it without room, on the gauges of the body, on the buttons or
     * on the conditions that are in their place, always in the frame.
     */
    @Test
    void testPlace()
    {
        final int under = 300 + ScreenTuning.HUD_GAUGE_AWAY;
        assertEquals(new ScreenArea(640 - HudGauge.WIDTH / 2, under, HudGauge.WIDTH, HudGauge.HEIGHT),
                     HudGauge.placeTouch(640.0, 300.0));
        assertEquals(700 - ScreenTuning.HUD_GAUGE_AWAY - HudGauge.HEIGHT, HudGauge.place(640.0, 700.0).y());
        assertEquals(400 + ScreenTuning.HUD_GAUGE_AWAY, HudGauge.place(1200.0, 400.0).y());
        assertEquals(500 - ScreenTuning.HUD_GAUGE_AWAY - HudGauge.HEIGHT, HudGauge.place(1200.0, 500.0).y());
        assertEquals(500 - ScreenTuning.HUD_GAUGE_AWAY - HudGauge.HEIGHT, HudGauge.place(100.0, 500.0).y());
        assertEquals(500 + ScreenTuning.HUD_GAUGE_AWAY, HudGauge.place(640.0, 500.0).y());
        assertEquals(500 - ScreenTuning.HUD_GAUGE_AWAY - HudGauge.HEIGHT, HudGauge.placeTouch(1200.0, 500.0).y());
        assertEquals(ScreenTuning.HUD_MARGIN, HudGauge.place(20.0, 300.0).x());
        assertEquals(Tuning.VIEW_WIDTH - ScreenTuning.HUD_MARGIN, HudGauge.place(1270.0, 300.0).x() + HudGauge.WIDTH);
        for (final TouchButton button : TouchButton.values())
        {
            final ScreenArea area = button.getArea();
            assertTrue(area.x() >= (Tuning.VIEW_WIDTH + ScreenTuning.HUD_HINT_WIDTH) / 2 + ScreenTuning.HUD_MARGIN);
            assertTrue(area.y() + area.height() <= Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN);
        }
    }

    /**
     * Test that the interface is gone when another one takes its place, and leaves its images to their owner.
     */
    @Test
    void testClose()
    {
        final PaddleRobot robot = new PaddleRobot();
        robot.goUntil(SurferState.PADDLING);
        final int texture = robot.draw()
                                 .stream()
                                 .filter(command -> command.getLayer() > MARKS)
                                 .findFirst()
                                 .orElseThrow()
                                 .getTexture();
        assertTrue(robot.getBackend().isAlive(texture));
        robot.getScene().setOverlay(Overlay.NONE);
        assertTrue(robot.getBackend().isAlive(texture));
        assertTrue(robot.draw().stream().allMatch(command -> command.getLayer() <= MARKS));
        robot.close();
        assertFalse(robot.getBackend().isAlive(texture));
    }
}
