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
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.Breath;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.hud.action.HudResult;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.paddle.FoamReading;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.ride.RideMove;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.scene.LightEffects;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;
import com.b3dgs.swellwindow.sound.SoundName;
import com.b3dgs.swellwindow.sound.SoundScene;
import com.b3dgs.swellwindow.sound.SoundTrack;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.surfer.TakeOffState;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenSheet;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test what the interface and the sounds tell of the lineup and of the ride: {@link LineupSpot}, {@link HudCue},
 * {@link HudSummary} and {@code SoundRide}.
 */
final class HudRideTest
{
    /** Longest run, in seconds. */
    private static final double LONGEST = 130.0;
    /** Image of the marks. */
    private static final String MARKS = "ride/lineup.png";
    /** A place for a panel. */
    private static final ScreenArea PANEL = HudGauge.place(640.0, 300.0);

    /**
     * Surf until something happens.
     * 
     * @param surf The surfer.
     * @param end What happens.
     */
    private static void surfUntil(SurfRobot surf, BooleanSupplier end)
    {
        while (!end.getAsBoolean())
        {
            surf.play();
            assertTrue(surf.getRobot().getScene().getTime() < LONGEST, "nothing happens");
        }
    }

    /**
     * Test the mark of the lineup: none before the break nor on a wave, at the place of the reading, whole
     * until the player is there, over the light of the hour, then gone; and the way to it at the edge of the
     * view when the player goes far from it.
     */
    @Test
    void testSpot()
    {
        try (SurfRobot surf = new SurfRobot(new PaddleRobot()))
        {
            final PaddleRobot robot = surf.getRobot();
            final FirstScene scene = robot.getScene();
            final LineupSpot spot = scene.getPlayer().getSpot();
            robot.goUntil(SurferState.PADDLING);
            assertFalse(spot.isOutside());
            assertTrue(spot.getReading().isEmpty());
            assertTrue(spot.getPeak().isEmpty());
            assertEquals(0.0, spot.getOpacity());

            // a little inside of the break, the mark leads the player out, and there is no wave to paddle for yet
            surfUntil(surf, () -> spot.getOpacity() > 0.9);
            assertFalse(spot.isOutside());
            assertTrue(spot.getPeak().isPresent());
            assertTrue(spot.getReading().isEmpty());
            assertFalse(spot.isCalled());
            assertTrue(spot.getY() > robot.getSurfer().getY());

            surfUntil(surf, () -> spot.isOutside() && spot.getOpacity() > 0.5);
            final LineupReading reading = spot.getReading().orElseThrow();
            assertTrue(reading.wave().getHeight() >= RideTuning.LINEUP_WORTH * scene.getWaves().getBreakingHeight());
            assertEquals(robot.getSurfer().getX() + reading.moveX(), spot.getX(), 6.0);
            assertEquals(robot.getSurfer().getY() + reading.moveY(), spot.getY(), 6.0);

            surfUntil(surf, () -> spot.getOpacity() > 0.9);
            // over the light of the hour, that would take its yellow away, and under the interface
            assertTrue(robot.draw()
                            .stream()
                            .filter(command -> PackedSprites.isFrom(robot.getBackend(), command, MARKS))
                            .anyMatch(command -> command.getLayer() == LightEffects.WORLD + 1));

            surfUntil(surf, () -> spot.getReading().filter(next -> next.getAlignment() > 0.9).isPresent());
            surfUntil(surf, () -> spot.getOpacity() < RideTuning.LINEUP_MARK_SEEN);

            final double x = robot.getSurfer().getX();
            while (robot.getHud().getCue().filter(cue -> cue.kind() == HudCue.Kind.WAY).isEmpty())
            {
                robot.step(1.0, 0.0, false, false);
                assertTrue(robot.getSurfer().getX() < x + 250.0, "no way back");
            }
            final HudCue cue = robot.getHud().getCue().orElseThrow();
            final double away = StrictMath.hypot(spot.getX() - robot.getSurfer().getX(),
                                                 spot.getY() - robot.getSurfer().getY());
            assertEquals(away, cue.meters(), 2.6);
            assertTrue(robot.getHud().getPainter().getTexts().contains(cue.meters() + " m"));
            final boolean left = spot.getX() < robot.getSurfer().getX();
            assertEquals(Boolean.valueOf(left), Boolean.valueOf(cue.panel().x() < Tuning.VIEW_WIDTH / 2));
            final Set<Facing> ways = left ? Set.of(Facing.LEFT, Facing.UP_LEFT, Facing.DOWN_LEFT)
                                          : Set.of(Facing.RIGHT, Facing.UP_RIGHT, Facing.DOWN_RIGHT);
            assertTrue(ways.contains(cue.way()), cue.toString());
        }
    }

    /**
     * Test that a player that cannot go as far as the waves break is told so, once it is as far as it can go.
     */
    @Test
    void testTooFar()
    {
        try (PaddleRobot robot = new PaddleRobot(14, Slot.MORNING, Strings.REFERENCE, () -> false))
        {
            boolean told = false;
            while (!told)
            {
                robot.playBest();
                told = robot.getHud()
                            .getCorner()
                            .map(HudCorner::note)
                            .filter(note -> note.hint() == HudHint.FAR)
                            .isPresent();
                assertTrue(robot.getScene().getTime() < LONGEST, "never told");
            }
            assertTrue(robot.getSurfer().getY() >= SeaTuning.SEA_LIMIT);
            assertFalse(robot.getScene().getPlayer().getSpot().isOutside());
        }
    }

    /**
     * Test what is told of a swell to a player on a longboard far beyond the break: that it can ride it, when to paddle,
     * how to steer on it, nothing of a manoeuvre, then how it ended; and the ways to the other peaks, one on each side.
     */
    @Test
    void testSwell()
    {
        final GearSet gear = GearSet.complete(Board.LONGBOARD, Wetsuit.SUIT_2_2, Wetsuit.WATER_2_2);
        final CareerSession plain = CareerSession.plain(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT);
        final CareerSession session = new CareerSession(plain.seed(),
                                                        plain.day(),
                                                        plain.slot(),
                                                        gear,
                                                        0.0,
                                                        plain.tank(),
                                                        plain.energy(),
                                                        plain.water(),
                                                        plain.skills(),
                                                        plain.difficulty(),
                                                        null,
                                                        null);
        final Set<HudHint> hints = EnumSet.noneOf(HudHint.class);
        final Set<Facing> ways = EnumSet.noneOf(Facing.class);
        try (SurfRobot surf = new SurfRobot(new PaddleRobot(session, Strings.REFERENCE, () -> false)))
        {
            final PaddleRobot robot = surf.getRobot();
            boolean called = false;
            while (robot.getSurfer().getRides().getRecords().isEmpty())
            {
                final boolean told = robot.getHud()
                                          .getCue()
                                          .filter(cue -> cue.kind() == HudCue.Kind.PADDLE)
                                          .isPresent();
                called |= told && robot.getScene().getPlayer().getSpot().isSwellCalled();
                surf.playSwell(0.0);
                getHint(robot).ifPresent(hints::add);
                final List<HudCue> peaks = robot.getHud().getPeaks();
                assertTrue(peaks.size() <= 2);
                peaks.forEach(peak -> ways.add(peak.way()));
                assertTrue(robot.getScene().getTime() < 400.0, "no swell");
            }
            assertTrue(called, "never told to paddle");
            assertTrue(hints.containsAll(EnumSet.of(HudHint.SWELL, HudHint.SWELL_RIDE, HudHint.PEAKS)), hints.toString());
            assertFalse(hints.contains(HudHint.MANOEUVRE) || hints.contains(HudHint.RIDE), hints.toString());
            assertTrue(ways.contains(Facing.LEFT) || ways.contains(Facing.DOWN_LEFT), ways.toString());
            assertTrue(ways.contains(Facing.RIGHT) || ways.contains(Facing.DOWN_RIGHT), ways.toString());
            assertTrue(robot.getHud().getCorner().map(HudCorner::summary).orElseThrow().ride().end().isOnSwell());
        }
    }

    /**
     * Test that a player that walks to the end of the beach is told so there, as long as it stays.
     */
    @Test
    void testEnd()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            while (robot.getSurfer().getX() > SeaTuning.SEA_END + 1.0)
            {
                robot.step(-1.0, 0.0, false, false);
                assertNotEquals(Optional.of(HudHint.END), getHint(robot));
            }
            for (int step = 0; step < 2 * Game.RATE; step++)
            {
                robot.step(-1.0, 0.0, false, false);
            }
            assertEquals(Optional.of(HudHint.END), getHint(robot));
            while (robot.getSurfer().getX() < 2.0 * SeaTuning.SEA_END)
            {
                robot.step(1.0, 0.0, false, false);
            }
            assertNotEquals(Optional.of(HudHint.END), getHint(robot));
        }
    }

    /**
     * Get the hint shown.
     * 
     * @param robot The player of the scene.
     * @return The hint, empty for none.
     */
    private static Optional<HudHint> getHint(PaddleRobot robot)
    {
        return robot.getHud().getCorner().map(HudCorner::note).map(HudCorner.Note::hint);
    }

    /**
     * Get what is told beside the player.
     * 
     * @param robot The player of the scene.
     * @return What is told, empty for nothing.
     */
    private static Optional<HudCue.Kind> getKind(PaddleRobot robot)
    {
        return robot.getHud().getCue().map(HudCue::kind);
    }

    /**
     * Test what is told of the foam: how to take one, the moment to paddle once turned to the shore, then how to steer
     * in it, and nothing of the lip nor of the manoeuvres.
     */
    @Test
    void testFoam()
    {
        try (SurfRobot surf = new SurfRobot(PaddleRobot.big()))
        {
            final PaddleRobot robot = surf.getRobot();
            final Set<HudHint> hints = EnumSet.noneOf(HudHint.class);
            boolean called = false;
            while (robot.getSurfer().getRides().getRide().isEmpty())
            {
                surf.playFoam(0.0);
                called |= getKind(robot).filter(HudCue.Kind.PADDLE::equals).isPresent();
                getHint(robot).ifPresent(hints::add);
                assertTrue(robot.getScene().getTime() < LONGEST, "no foam");
            }
            assertTrue(called);
            assertTrue(hints.contains(HudHint.TAKE_OFF), hints.toString());
            hints.clear();
            while (robot.getSurfer().getState() == SurferState.RIDING)
            {
                surf.playFoam(0.0);
                if (robot.getSurfer().getState() == SurferState.RIDING)
                {
                    getHint(robot).ifPresent(hints::add);
                    assertTrue(getKind(robot).isEmpty());
                }
            }
            assertTrue(hints.contains(HudHint.FOAM_RIDE), hints.toString());
            assertFalse(hints.contains(HudHint.RIDE) || hints.contains(HudHint.MANOEUVRE), hints.toString());
            // on the sand
            assertSame(SurferState.STANDING, robot.getSurfer().getState());
            assertTrue(robot.getHud().getCorner().map(HudCorner::summary).isPresent());
            assertTrue(robot.getHud().getPainter().getTexts().contains("Up to the beach!"));
        }
    }

    /**
     * Test a player turned to the shore inside of the break: a press for a foam too big tells why it cannot be ridden,
     * and leaves the dive under it.
     */
    @Test
    void testBigFoam()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            final LineupSpot spot = robot.getScene().getPlayer().getSpot();
            while (spot.getFoam().filter(FoamReading::isTooBig).isEmpty())
            {
                robot.playBest();
            }
            assertTrue(getKind(robot).isEmpty());
            robot.step(-1.0, false, true);
            assertSame(HudCue.Kind.BIG_FOAM, getKind(robot).orElseThrow());
            assertFalse(robot.getSurfer().getRides().isOn());
            while (getHint(robot).filter(HudHint.BIG_FOAM::equals).isEmpty())
            {
                robot.step(0.0, robot.isBest(), false);
            }
            final int met = robot.getMet().size();
            while (robot.getMet().size() == met)
            {
                robot.step(0.0, robot.isBest(), false);
            }
            assertTrue(robot.getMet().get(met).isPassed());
        }
    }

    /**
     * Test which hints show in which state: on a wave only what helps there.
     */
    @Test
    void testHints()
    {
        assertTrue(HudHint.EXHAUSTED.isFor(SurferState.RIDING));
        assertTrue(HudHint.TAKE_OFF.isFor(SurferState.CHASING));
        assertFalse(HudHint.TAKE_OFF.isFor(SurferState.RIDING));
        assertTrue(HudHint.MANOEUVRE.isFor(SurferState.RIDING));
        assertFalse(HudHint.RIDE.isFor(SurferState.FLOATING));
        assertTrue(HudHint.CATCH.isFor(SurferState.PADDLING));
        assertFalse(HudHint.LINEUP.isFor(SurferState.TUMBLING));
        assertFalse(HudHint.DIVE.isFor(SurferState.CHASING));
        assertTrue(HudHint.UNDER.isFor(SurferState.FLOATING));
        assertTrue(HudHint.FOAM.isFor(SurferState.FLOATING));
        assertTrue(HudHint.FOAM_RIDE.isForRide(RideKind.FOAM));
        assertFalse(HudHint.FOAM_RIDE.isForRide(RideKind.FACE));
        assertFalse(HudHint.MANOEUVRE.isForRide(RideKind.FOAM));
        assertFalse(HudHint.WEAK.isForRide(RideKind.SWELL));
        assertTrue(HudHint.WEAK.isFor(SurferState.RIDING));
        assertFalse(HudHint.WEAK.isFor(SurferState.FLOATING));
        assertTrue(HudHint.BREATH.isFor(SurferState.TUMBLING));
        assertFalse(HudHint.BREATH.isFor(SurferState.RIDING));
        assertTrue(HudHint.VIEW.isForRide(RideKind.FOAM));
    }

    /**
     * Test what is told of a manoeuvre that costs more than the burst left: the bar of the burst warns with its offer,
     * then a hint tells why it was weaker.
     */
    @Test
    void testWeak()
    {
        try (SurfRobot surf = new SurfRobot(new PaddleRobot()))
        {
            final PaddleRobot robot = surf.getRobot();
            final Surfer surfer = robot.getSurfer();
            surfUntil(surf, () -> surfer.getRides().getRide().flatMap(Ride::getOffer).isPresent());
            assertFalse(robot.getHud().getCorner().orElseThrow().burst().empty());
            surfer.getEnergy().exert(surfer.getEnergy().getReady() - 1.0);
            robot.step(0.0, 0.0, false, false);
            assertFalse(surfer.getEnergy().getBurst().isEmpty());
            assertTrue(robot.getHud().getCorner().orElseThrow().burst().empty());
            surfUntil(surf, () -> surfer.getRides().getRide().flatMap(Ride::getManoeuvre).isPresent());
            assertTrue(surfer.getRides().getRide().orElseThrow().isWeak());
            assertSame(HudHint.WEAK, getHint(robot).orElseThrow());
        }
    }

    /**
     * Test the action and the result of each end of a take-off and of a manoeuvre.
     */
    @Test
    void testActions()
    {
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            final HudAction action = HudAction.of(manoeuvre);
            assertEquals(manoeuvre.name(), action.name());
            assertSame(ScreenSheet.RIDE, action.getSheet());
            assertEquals("manoeuvre." + ScreenTexts.id(manoeuvre), action.getKey());
        }
        assertFalse(HudAction.DIVE.isStrong());
        assertTrue(HudAction.BAIL.isStrong());
        assertFalse(HudResult.UNDER.isPassed());
        assertFalse(HudResult.BROKE.isPassed());
    }

    /**
     * Test that a press at the best moment that fails tells why: a surfer that paddles without any press of the sprint
     * is too slow, and the interface says so in place of a wave only missed.
     */
    @Test
    void testWhy()
    {
        try (SurfRobot surf = new SurfRobot(new PaddleRobot()))
        {
            final PaddleRobot robot = surf.getRobot();
            final Surfer surfer = robot.getSurfer();
            surfUntil(surf, () -> surfer.getState() == SurferState.CHASING);
            while (surfer.getState() == SurferState.CHASING)
            {
                final boolean best = surfer.getRides()
                                           .getTakeOff()
                                           .flatMap(TakeOff::getGauge)
                                           .filter(gauge -> gauge.getLeft() <= PaddleRobot.STEP)
                                           .isPresent();
                robot.step(0.0, -1.0, best, false);
            }
            assertSame(TakeOffState.BEHIND, surfer.getRides().getLastTakeOff().orElseThrow());
            assertSame(HudResult.SLOW, robot.getHud().getGauge().map(HudGauge::result).orElseThrow());
            assertTrue(robot.getHud().getPainter().getTexts().contains("Too slow for it!"));
        }
    }

    /**
     * Test that the cues, the pace and the summaries fit in their place in every language and with every unit, and that
     * the summary counts the manoeuvres.
     */
    @Test
    void testLanguages()
    {
        final HudCorner.Bar bar = new HudCorner.Bar(35, 52, 7, true, false);
        final HudCorner.Burst burst = new HudCorner.Burst(35, 52, false, 2);
        final HudCorner.Air air = new HudCorner.Air(35, true, false, true);
        final HudCorner.Warmth warmth = new HudCorner.Warmth(35, false);
        for (final String language : Strings.LANGUAGES)
        {
            for (final HeightUnit unit : HeightUnit.values())
            {
                final Settings settings = new Settings();
                settings.setUnits(new Units(WindUnit.KNOTS, unit, TemperatureUnit.CELSIUS));
                final ScreenTexts texts = new ScreenTexts(Strings.load(Game.createResources(), language), settings);
                final ScreenArt art = new ScreenArt(Game.createResources(), new RecordingBackend(), texts);
                final HudPainter painter = new Hud(art).getPainter();
                for (final HudCue.Kind kind : EnumSet.complementOf(EnumSet.of(HudCue.Kind.HERE)))
                {
                    final boolean way = kind == HudCue.Kind.WAY || kind == HudCue.Kind.PEAK;
                    final int width = way ? HudCue.WAY_WIDTH : HudCue.WORD_WIDTH;
                    painter.compose(new HudCue(kind,
                                               new ScreenArea(100, 100, width, HudCue.HEIGHT),
                                               way ? Facing.UP_LEFT : null,
                                               way ? 555 : 0,
                                               kind == HudCue.Kind.PADDLE),
                                    List.of());
                    assertEquals(List.of(), painter.getCut(), language);
                    assertEquals(kind == HudCue.Kind.PADDLE ? 2 : 1, painter.getTexts().size());
                }
                painter.compose(null, List.of());
                painter.compose(new HudGauge(PANEL,
                                             HudAction.TAKE_OFF,
                                             new HudGauge.Pace(100, 200),
                                             0,
                                             0,
                                             0,
                                             HudGauge.NOT_YET,
                                             null));
                assertEquals(List.of(), painter.getCut(), language);
                painter.compose((HudGauge) null);
                for (final RideEnd end : RideEnd.values())
                {
                    final RideMove move = new RideMove(Manoeuvre.CARVE, 1.0, 1.0);
                    final RideRecord ride = new RideRecord(2.96,
                                                           PeelSide.LEFT,
                                                           59.9,
                                                           888.8,
                                                           9.0,
                                                           Collections.nCopies(18, move),
                                                           end);
                    painter.compose(new HudCorner(bar, burst, air, warmth, null, new HudCorner.Summary(ride, true), null));
                    assertEquals(List.of(), painter.getCut(), language);
                    assertEquals(3, painter.getTexts().size());
                    assertTrue(painter.getTexts().get(2).startsWith("18 "));
                }
                art.close();
            }
        }
    }

    /**
     * Test the sounds of a ride: the good tick and the board at the take-off, the water under the board, the good tick
     * and the spray of each manoeuvre, a spray alone for each good push of the pumping, and the big splash and the tumble
     * of the end in the foam.
     */
    @Test
    void testSounds()
    {
        final Inbox inbox = SoundTrack.createInbox();
        final FakeAudioBackend backend = new FakeAudioBackend(inbox, 256);
        try (SurfRobot surf = new SurfRobot(new PaddleRobot()))
        {
            final FirstScene scene = surf.getRobot().getScene();
            final Surfer surfer = surf.getRobot().getSurfer();
            scene.setSounds(new SoundScene(new Audio(backend), Game.createResources()));
            final List<RideRecord> rides = surfer.getRides().getRecords();
            final List<SoundName> heard = new ArrayList<>();
            int played = 0;
            int pushes = 0;
            int alone = 0;
            while (rides.isEmpty())
            {
                inbox.deliverAll();
                surf.play();
                backend.advance(SoundTrack.RATE / Game.RATE);
                final boolean on = surfer.getState() == SurferState.RIDING || !rides.isEmpty();
                for (int index = played; index < backend.getPlayed().size(); index++)
                {
                    final SoundName name = SoundTrack.getName(backend.getPlayed().get(index));
                    if (on && name == SoundName.CARVE && heard.get(heard.size() - 1) != SoundName.TICK_GOOD)
                    {
                        alone++;
                    }
                    else if (on && name.ordinal() >= SoundName.SPLASH_SMALL.ordinal())
                    {
                        heard.add(name);
                    }
                }
                pushes = surfer.getRides().getRide().map(now -> now.getPace().getPushes()).orElse(pushes).intValue();
                played = backend.getPlayed().size();
                assertTrue(scene.getTime() < LONGEST, "no ride");
            }
            final List<SoundName> expected = new ArrayList<>(List.of(SoundName.TICK_GOOD,
                                                                    SoundName.BOARD,
                                                                    SoundName.RIDE));
            rides
                 .get(0)
                 .manoeuvres()
                 .forEach(move -> expected.addAll(List.of(SoundName.TICK_GOOD, SoundName.CARVE)));
            expected.addAll(List.of(SoundName.TUMBLE, SoundName.SPLASH_BIG));
            assertEquals(expected, heard);
            assertEquals(pushes, alone);
        }
    }

    /**
     * Test the way to the sea in the first session of a game: told on the sand until the player is in the water, with
     * the keys or with a finger, then what the compass is and how to see the spot, then the way again, and never again; not told in a later
     * session.
     * 
     * @param touch If the player has a touch screen and no keyboard.
     */
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testWelcome(boolean touch)
    {
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> touch))
        {
            robot.step(0.0, false, false);
            assertTrue(getHint(robot).isEmpty());
            robot.getHud().welcome();
            final HudHint walk = touch ? HudHint.WALK_TOUCH : HudHint.WALK;
            final List<HudHint> told = new ArrayList<>();
            int compass = 0;
            for (int step = 0; step < 4 * ScreenTuning.HUD_HINT_SECONDS * Game.RATE; step++)
            {
                robot.step(0.0, false, false);
                final HudHint hint = getHint(robot).orElseThrow();
                if (told.isEmpty() || told.get(told.size() - 1) != hint)
                {
                    told.add(hint);
                }
                compass += hint == HudHint.COMPASS ? 1 : 0;
                assertNull(robot.getHud().getCorner().orElseThrow().bar());
            }
            assertEquals(List.of(walk, HudHint.COMPASS, touch ? HudHint.LOOKOUT_TOUCH : HudHint.LOOKOUT, walk), told);
            assertEquals(ScreenTuning.HUD_HINT_SECONDS * Game.RATE, compass, 2.0);
            robot.goUntil(SurferState.PADDLING);
            while (robot.getSurfer().getState() != SurferState.WALKING)
            {
                robot.step(-1.0, false, false);
                assertFalse(getHint(robot).filter(hint -> !hint.isFor(robot.getSurfer().getState())).isPresent());
            }
            robot.step(0.0, false, false);
            assertTrue(robot.getHud().getCorner().isEmpty());
        }
    }

    /**
     * Test that the end of the endurance is told at once, before the summary of the ride that spent it, that comes on
     * the sand.
     */
    @Test
    void testExhaustedFirst()
    {
        try (SurfRobot surf = new SurfRobot(PaddleRobot.big()))
        {
            final PaddleRobot robot = surf.getRobot();
            final Surfer surfer = robot.getSurfer();
            while (surfer.getRides().getRide().isEmpty())
            {
                surf.playFoam(0.0);
            }
            surfer.getEnergy().spend(EnergyTuning.ENERGY_TANK);
            while (surfer.getRides().getRecords().isEmpty())
            {
                robot.step(0.0, 1.0, false, false);
                assertTrue(!surfer.getState().isInWater()
                           || getHint(robot).filter(HudHint.EXHAUSTED::equals).isPresent());
            }
            while (surfer.getState().isInWater())
            {
                assertSame(HudHint.EXHAUSTED, getHint(robot).orElseThrow());
                assertNull(robot.getHud().getCorner().orElseThrow().summary());
                robot.step(-1.0, false, false);
            }
            assertEquals(surfer.getRides().getRecords().get(0),
                         robot.getHud().getCorner().orElseThrow().summary().ride());
        }
    }

    /**
     * Test what is told in the fall from the first wave: where to wait, then that the breath gets short in the foam, and
     * not how to dive under a wave that already took the player.
     */
    @Test
    void testFallen()
    {
        try (SurfRobot surf = new SurfRobot(new PaddleRobot()))
        {
            final PaddleRobot robot = surf.getRobot();
            final Surfer surfer = robot.getSurfer();
            while (surfer.getRides().getLastTakeOff().filter(TakeOffState.FALLEN::equals).isEmpty())
            {
                if (surfer.getState() == SurferState.CHASING)
                {
                    robot.step(0.0, -1.0, false, robot.getScene().getSteps() % 12 == 0);
                }
                else
                {
                    surf.play();
                }
            }
            assertSame(SurferState.TUMBLING, surfer.getState());
            final Breath breath = surfer.getEnergy().getBreath();
            assertFalse(breath.isShort());
            while (surfer.getState() == SurferState.TUMBLING)
            {
                final HudHint told = breath.isDanger() ? HudHint.BREATHLESS : HudHint.BREATH;
                assertSame(breath.isShort() ? told : HudHint.BROKE, getHint(robot).orElseThrow());
                robot.step(0.0, false, false);
            }
        }
    }

    /**
     * Test what a press does under a broken wave by the board: a dive, a roll with a long one, and a dive of the surfer
     * alone once its board is gone. It is never told to throw a board it has not.
     */
    @Test
    void testBoards()
    {
        final Beach beach = new Beach(List.of(new Bank(150.0, 1.2, 0.0, PeelSide.BOTH, 1.2, 0.0)), 0.03);
        for (final Board board : Board.values())
        {
            final Surfer surfer = new Surfer(beach.getLength(), 100.0, 100.0, new Energy(), board, new Comfort());
            assertSame(board.isRolled() ? HudAction.TURTLE_ROLL : HudAction.DIVE, HudAction.of(surfer));
        }
        final GearUse gear = new GearUse(GearSet.complete(Board.LONGBOARD, Wetsuit.SUIT_2_2, 22.0)
                                                .without(GearKind.LEASH),
                                         22.0,
                                         1.0,
                                         new RandomSource(0L));
        gear.bail(1.0, 3.0);
        assertFalse(gear.hasBoard());
        final Surfer swimmer = new Surfer(beach.getLength(), 100.0, 100.0, new Energy(), gear, new Comfort());
        assertSame(HudAction.SWIM, HudAction.of(swimmer));
        assertFalse(HudAction.SWIM.isStrong());
        assertEquals(HudAction.DIVE.getIcon(), HudAction.SWIM.getIcon());
        assertEquals("gauge.turtle-roll", HudAction.TURTLE_ROLL.getKey());
    }

    /**
     * Test that a first ride that closes out at once tells to let such waves go, and that its end is neither good nor
     * bad.
     */
    @Test
    void testClosed()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            final Hud hud = new Hud(robot.play.getScreens().getArt());
            robot.getScene().setOverlay(hud);
            final SurfRobot surf = new SurfRobot(robot.getScene(), robot::play);
            surf.playRides(1, LONGEST);
            final RideRecord ride = robot.getScene().getSurfer().getRides().getRecords().get(0);
            assertSame(RideEnd.CLOSED, ride.end());
            assertTrue(ride.duration() < RideTuning.HUD_CLOSED_SECONDS);
            final Set<HudHint> told = EnumSet.noneOf(HudHint.class);
            for (int step = 0; step < 20 * Game.RATE; step++)
            {
                robot.play(0.0, 0.0, false, false);
                hud.getCorner()
                   .filter(corner -> corner.summary() == null && corner.note() != null)
                   .ifPresent(corner -> told.add(corner.note().hint()));
            }
            assertTrue(told.contains(HudHint.CLOSED), told.toString());
        }
    }
}
