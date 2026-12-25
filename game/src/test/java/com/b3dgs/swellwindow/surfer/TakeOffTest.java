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
package com.b3dgs.swellwindow.surfer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.common.AidTuning;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearEffect;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideFall;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.Rider;

/**
 * Test {@link TakeOff}.
 */
final class TakeOffTest
{
    /** A beginner. */
    private static final Rider RIDER = new Rider(0.1, Board.FUNBOARD, 0.0);
    /** Way beyond the right place where the wave is still a swell, in meters. */
    private static final double SWELL = 70.0;
    /** Way inside of the break where the foam of a wave of 1.7 meters is small enough, in meters. */
    private static final double FOAM = 30.0;

    /**
     * Take off on a bank that opens to the left.
     * 
     * @param moveX The way from the right place alongshore, in meters.
     * @param moveY The way from the right place toward the ocean, in meters.
     * @param rate The presses in a second.
     * @param late The time from the best moment to the press, in seconds.
     * @return The take-off, over.
     */
    private static TakeOff play(double moveX, double moveY, double rate, double late)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final TakeOff takeOff = sea.paddle(RIDER, moveX, moveY);
        sea.play(takeOff, rate, late);
        return takeOff;
    }

    /**
     * Test the best take-off: at the right place, with enough speed, at the best moment.
     */
    @Test
    void testBest()
    {
        final TakeOff takeOff = play(0.0, 0.0, Tuning.SPRINT_RATE, 0.0);
        assertEquals(TakeOffState.RIDING, takeOff.getState());
        assertTrue(takeOff.getQuality() > 0.7, "quality " + takeOff.getQuality());
        assertTrue(takeOff.getPace() > RideTuning.TAKEOFF_SPEED_FLAT);
        assertTrue(takeOff.getSpeed() < takeOff.getWave().getSpeed(takeOff.getX()));
        assertTrue(takeOff.getFall().isEmpty());
        final double front = takeOff.getWave().getFront(takeOff.getX());
        assertEquals(front, takeOff.getY(), 1.0);
        final Ride ride = takeOff.getRide(0.0).orElseThrow();
        assertEquals(PeelSide.LEFT, ride.getSide());
        assertEquals(takeOff.getX(), ride.getX());
        assertEquals(takeOff.getY(), ride.getY());
        assertEquals(PeelSide.RIGHT, takeOff.getRide(-1.0).orElseThrow().getSide());
        assertEquals(PeelSide.LEFT, takeOff.getRide(1.0).orElseThrow().getSide());
    }

    /**
     * Test that a press away from the best moment, still in the window, gives a worse ride.
     */
    @Test
    void testQuality()
    {
        final TakeOff best = play(0.0, 0.0, Tuning.SPRINT_RATE, 0.0);
        final TakeOff late = play(0.0, 0.0, Tuning.SPRINT_RATE, 0.12);
        assertEquals(TakeOffState.RIDING, late.getState());
        assertTrue(late.getQuality() < best.getQuality());
        final Ride good = best.getRide(0.0).orElseThrow();
        final Ride poor = late.getRide(0.0).orElseThrow();
        assertTrue(poor.getHeight() < good.getHeight());
    }

    /**
     * Test what the skill changes, with the same board at the same place: a press too early for a beginner, in the
     * wider window of a master, waits for the wave and takes it.
     */
    @Test
    void testMastered()
    {
        final Skills best = Skills.INITIAL.with(Skill.TAKE_OFF, 1.0);
        final Rider master = new Rider(best, GearEffect.of(Board.FUNBOARD), 0.0);
        for (final double late : new double[] {-0.4, 0.0, 0.3})
        {
            final RideSea sea = RideSea.open(PeelSide.LEFT);
            final TakeOff takeOff = sea.paddle(master, 0.0, 0.0);
            sea.play(takeOff, Tuning.SPRINT_RATE, late);
            assertEquals(TakeOffState.RIDING, takeOff.getState(), "at " + late);
            final TakeOff beginner = play(0.0, 0.0, Tuning.SPRINT_RATE, late);
            final TakeOffState expected = Math.abs(late) < 0.1 ? TakeOffState.RIDING : TakeOffState.BEHIND;
            assertEquals(expected, beginner.getState(), "at " + late);
        }
    }

    /**
     * Test that a surfer too slow stays behind the wave.
     */
    @Test
    void testSlow()
    {
        final TakeOff takeOff = play(0.0, 0.0, 0.0, 0.0);
        assertEquals(TakeOffState.BEHIND, takeOff.getState());
        assertTrue(takeOff.getRide(0.0).isEmpty());
        assertTrue(takeOff.getFall().isEmpty());
        assertEquals(0.0, takeOff.getQuality());
    }

    /**
     * Test that the wave passes under a surfer too far out, and under one too far on the shoulder.
     */
    @Test
    void testFar()
    {
        assertEquals(TakeOffState.BEHIND, play(0.0, 50.0, Tuning.SPRINT_RATE, 0.0).getState());
        assertEquals(TakeOffState.BEHIND, play(70.0, 0.0, Tuning.SPRINT_RATE, 0.0).getState());
    }

    /**
     * Test that a surfer too far inside falls in the foam, with the fall for the pass.
     */
    @Test
    void testInside()
    {
        final TakeOff takeOff = play(0.0, -20.0, Tuning.SPRINT_RATE, 0.0);
        assertEquals(TakeOffState.FALLEN, takeOff.getState());
        final RideFall fall = takeOff.getFall().orElseThrow();
        assertFalse(fall.gentle());
        assertEquals(fall.foam().tumbleEnergy(), fall.energy());
        assertEquals(takeOff.getWave().getHeight(), fall.foam().height());
        assertEquals(takeOff.getWave().getBreaker().getWave().played(), fall.foam().crossing());
    }

    /**
     * Test that a press in the window that fails tells why, always for the same reason: too slow, too flat there or
     * already breaking there. A ride and a press out of the window tell nothing.
     */
    @Test
    void testMiss()
    {
        assertEquals(Optional.empty(), play(0.0, 0.0, Tuning.SPRINT_RATE, 0.0).getMiss());
        assertEquals(Optional.of(TakeOffMiss.SLOW), play(0.0, 0.0, 0.0, 0.0).getMiss());
        // a swell there, for a board that floats more
        assertEquals(Optional.of(TakeOffMiss.BOARD), play(0.0, 50.0, Tuning.SPRINT_RATE, 0.0).getMiss());
        assertEquals(Optional.of(TakeOffMiss.FLAT), play(70.0, 0.0, Tuning.SPRINT_RATE, 0.0).getMiss());
        assertEquals(Optional.of(TakeOffMiss.BREAKING), play(0.0, -9.0, Tuning.SPRINT_RATE, 0.0).getMiss());
        // in the foam before the best moment
        assertEquals(Optional.of(TakeOffMiss.BREAKING), play(0.0, -20.0, Tuning.SPRINT_RATE, 0.0).getMiss());
        assertEquals(Optional.empty(), play(0.0, 5.0, Tuning.SPRINT_RATE, -0.7).getMiss());
        assertEquals(Optional.empty(), play(0.0, -7.0, Tuning.SPRINT_RATE, 5.0).getMiss());
    }

    /**
     * Take off in the foam of a wave of 1.7 meters.
     * 
     * @param rider The surfer.
     * @param away The way from the place where it breaks toward the shore, in meters.
     * @param rate The presses in a second.
     * @param late The time from the best moment to the press, in seconds.
     * @return The take-off, over.
     */
    private static TakeOff foam(Rider rider, double away, double rate, double late)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final TakeOff takeOff = sea.paddleFoam(rider, away);
        sea.play(takeOff, rate, late);
        return takeOff;
    }

    /**
     * Test the take-off in the foam: small enough it takes the surfer, whose ride is in it, even with a press a little
     * late, while the foam pushes.
     */
    @Test
    void testFoam()
    {
        final TakeOff best = foam(RIDER, FOAM, Tuning.SPRINT_RATE, 0.0);
        assertEquals(TakeOffState.RIDING, best.getState());
        assertTrue(best.isFoam());
        assertTrue(best.getMiss().isEmpty());
        assertTrue(best.getPace() < RideTuning.TAKEOFF_PADDLE_MAX);
        assertTrue(best.getAskedPace() < RideTuning.TAKEOFF_SPEED_STEEP);
        final Ride ride = best.getRide(0.0).orElseThrow();
        assertTrue(ride.isInFoam());
        final TakeOff late = foam(RIDER, FOAM, Tuning.SPRINT_RATE, 0.12);
        assertEquals(TakeOffState.RIDING, late.getState());
        assertTrue(late.getQuality() < best.getQuality());
        assertEquals(late.getWave().getFront(late.getX()), late.getY(), 0.3);
    }

    /**
     * Take off on the swell of a wave of 1.7 meters, far beyond its break.
     * 
     * @param rider The surfer.
     * @param rate The presses in a second.
     * @return The take-off, over.
     */
    private static TakeOff swell(Rider rider, double rate)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final TakeOff takeOff = sea.paddle(rider, 0.0, SWELL);
        sea.play(takeOff, rate, 0.0);
        return takeOff;
    }

    /**
     * Test the take-off on a swell that does not break: a board that floats enough, paddled fast enough, starts a ride on
     * it. Too slow it passes under; another board is told that it is too small, whatever its level.
     */
    @Test
    void testSwell()
    {
        final Rider big = new Rider(0.1, Board.LONGBOARD, 0.0);
        final TakeOff best = swell(big, Tuning.SPRINT_RATE);
        assertEquals(TakeOffState.RIDING, best.getState());
        assertTrue(best.isSwell());
        assertFalse(best.isFoam());
        assertTrue(best.getMiss().isEmpty());
        assertTrue(best.getPace() >= best.getAskedPace());
        assertEquals(RideKind.SWELL, best.getRide(0.0).orElseThrow().getKind());

        final TakeOff slow = swell(big, 0.0);
        assertEquals(TakeOffState.BEHIND, slow.getState());
        assertEquals(Optional.of(TakeOffMiss.SLOW), slow.getMiss());
        assertTrue(slow.getFall().isEmpty());

        final TakeOff small = swell(new Rider(1.0, Board.SHORTBOARD, 0.0), Tuning.SPRINT_RATE);
        assertEquals(TakeOffState.BEHIND, small.getState());
        assertEquals(Optional.of(TakeOffMiss.BOARD), small.getMiss());
        assertTrue(small.getFall().isEmpty());

        // the aid of the timing waits for the swell as for any wave
        final RideSea other = RideSea.open(PeelSide.LEFT);
        final TakeOff early = other.paddle(big, 0.0, SWELL);
        other.play(early, Tuning.SPRINT_RATE, -0.5, TimingAid.WIDE);
        assertEquals(TakeOffState.RIDING, early.getState());
        assertTrue(early.isSwell());

        // at the right place the same board rides the face
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        assertEquals(RideKind.FACE, sea.takeOff(big).getKind());
    }

    /**
     * Test the foam that does not take the surfer: too big near the break, always for that reason, too slow without any
     * press, or the moment missed. A foam small enough only rolls over it.
     */
    @Test
    void testFoamMissed()
    {
        final TakeOff big = foam(RIDER, 6.0, Tuning.SPRINT_RATE, 0.0);
        assertEquals(TakeOffState.FALLEN, big.getState());
        assertEquals(Optional.of(TakeOffMiss.BREAKING), big.getMiss());
        assertFalse(big.getFall().orElseThrow().gentle());

        final TakeOff slow = foam(new Rider(0.1, Board.SHORTBOARD, 0.0), FOAM, 0.0, 0.0);
        assertEquals(TakeOffState.FALLEN, slow.getState());
        assertEquals(Optional.of(TakeOffMiss.SLOW), slow.getMiss());
        final RideFall fall = slow.getFall().orElseThrow();
        assertTrue(fall.gentle());
        assertTrue(fall.foam().height() <= RideTuning.FOAM_HEIGHT_MAX);

        final TakeOff missed = foam(RIDER, FOAM, Tuning.SPRINT_RATE, 5.0);
        assertEquals(TakeOffState.FALLEN, missed.getState());
        assertTrue(missed.getMiss().isEmpty());
        assertTrue(missed.getFall().orElseThrow().gentle());
    }

    /**
     * Test that a longer board catches what a shortboard does not: slower for the same wave, and farther out where it
     * is flatter.
     */
    @Test
    void testBoards()
    {
        final int[] caught = new int[2];
        int rank = 0;
        for (final Board board : new Board[]
        {
            Board.SHORTBOARD, Board.LONGBOARD
        })
        {
            final Rider rider = new Rider(0.1, board, 0.0);
            for (int rate = 1; rate <= (int) Tuning.SPRINT_RATE; rate++)
            {
                for (int out = 0; out <= 20; out += 5)
                {
                    final RideSea sea = RideSea.open(PeelSide.LEFT);
                    final TakeOff takeOff = sea.paddle(rider, 0.0, out);
                    sea.play(takeOff, rate, 0.0);
                    caught[rank] += takeOff.getState() == TakeOffState.RIDING ? 1 : 0;
                }
            }
            rank++;
        }
        assertTrue(caught[0] > 0);
        assertTrue(2 * caught[1] >= 3 * caught[0], caught[0] + " " + caught[1]);
    }

    /**
     * Test the misses: a press too early leaves the surfer behind when the wave does not break yet, none when it breaks
     * is a fall.
     */
    @Test
    void testMissed()
    {
        assertEquals(TakeOffState.BEHIND, play(0.0, 5.0, Tuning.SPRINT_RATE, -0.7).getState());
        assertEquals(TakeOffState.FALLEN, play(0.0, -7.0, Tuning.SPRINT_RATE, 5.0).getState());
        assertEquals(TakeOffState.BEHIND, play(0.0, 30.0, Tuning.SPRINT_RATE, 5.0).getState());
    }

    /**
     * Test that the surfer can give up, and moves along the crest meanwhile.
     */
    @Test
    void testAbandon()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final TakeOff takeOff = sea.paddle(RIDER, 0.0, 0.0);
        final double x = takeOff.getX();
        final double y = takeOff.getY();
        takeOff.update(RideSea.STEP, new RideInput(1.0, 0.0, false, true));
        assertTrue(takeOff.getX() > x);
        assertTrue(takeOff.getY() < y);
        assertEquals(TakeOffState.PADDLING, takeOff.getState());
        takeOff.update(RideSea.STEP, new RideInput(0.0, 1.0, false, false));
        assertEquals(TakeOffState.ABANDONED, takeOff.getState());
        final double last = takeOff.getY();
        takeOff.update(RideSea.STEP, RideInput.NONE);
        assertEquals(last, takeOff.getY());
        assertThrows(IllegalArgumentException.class, () -> takeOff.update(0.0, RideInput.NONE));
    }

    /**
     * Test the endurance: the paddle alone, whatever the presses, taken once.
     */
    @Test
    void testEnergy()
    {
        final TakeOff slow = play(0.0, 0.0, 0.0, 0.0);
        final TakeOff fast = play(0.0, 0.0, Tuning.SPRINT_RATE, 0.0);
        final double energy = fast.takeEnergy();
        final double seconds = energy / EnergyTuning.ENERGY_PADDLE;
        assertTrue(seconds > 1.0 && seconds < RideTuning.TAKEOFF_LOOK_SECONDS, "after " + seconds);
        // only the time counts: the wave takes longer to catch up a faster surfer
        final double alone = slow.takeEnergy() / EnergyTuning.ENERGY_PADDLE;
        assertTrue(alone > 1.0 && alone < seconds, "after " + alone);
        assertEquals(0.0, fast.takeEnergy());
    }

    /**
     * Test that a press before the start of the window by far does nothing: a player that taps the wrong key still
     * takes the wave, when it presses again at the best moment.
     */
    @Test
    void testEarlyPress()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final TakeOff takeOff = sea.paddle(RIDER, 0.0, 0.0);
        int early = 0;
        for (int step = 0; takeOff.getState() == TakeOffState.PADDLING; step++)
        {
            final double cursor = takeOff.getGauge()
                                         .map(TimedAction::getCursor)
                                         .orElse(Double.valueOf(-1.0))
                                         .doubleValue();
            final boolean best = takeOff.getGauge().filter(gauge -> gauge.getLeft() <= RideSea.STEP).isPresent();
            final boolean tap = cursor < 0.8 * RideTuning.TAKEOFF_PRESS_FROM;
            early += tap && cursor >= 0.0 ? 1 : 0;
            sea.advance(RideSea.STEP);
            takeOff.update(RideSea.STEP, new RideInput(0.0, 0.0, tap || best, step % 12 == 0));
        }
        assertTrue(early > 0);
        assertEquals(TakeOffState.RIDING, takeOff.getState());
    }

    /**
     * Test the aid of the take-off: three times the time to press, an early press being held until the wave can take the
     * surfer, and the gauge there longer before the best moment. It does not make a wave out of a flat place.
     */
    @Test
    void testAid()
    {
        final int[] taken = new int[2];
        for (int late = -10; late <= 7; late++)
        {
            for (final TimingAid aid : new TimingAid[] {TimingAid.NORMAL, TimingAid.WIDE})
            {
                final RideSea sea = RideSea.open(PeelSide.LEFT);
                final TakeOff takeOff = sea.paddle(RIDER, 0.0, 0.0);
                sea.play(takeOff, Tuning.SPRINT_RATE, late / 10.0, aid);
                taken[aid.ordinal()] += takeOff.getState() == TakeOffState.RIDING ? 1 : 0;
                // 0.8 second before the best moment to 0.4 second after it
                assertTrue(aid == TimingAid.NORMAL || late < -8 || late > 4 || takeOff.getState() == TakeOffState.RIDING,
                           "late " + late);
            }
        }
        assertTrue(taken[1] >= 2.5 * taken[0], taken[0] + " " + taken[1]);

        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final double plain = sea.play(sea.paddle(RIDER, 0.0, 0.0), Tuning.SPRINT_RATE, 0.0, TimingAid.NORMAL);
        final RideSea other = RideSea.open(PeelSide.LEFT);
        final double wide = other.play(other.paddle(RIDER, 0.0, 0.0), Tuning.SPRINT_RATE, 0.0, TimingAid.WIDE);
        // more than its slower cursor alone: it starts while the surfer still gathers speed
        assertTrue(wide > AidTuning.AID_SLOW * plain && wide < 2.5 * plain, plain + " then " + wide);

        final RideSea flat = RideSea.open(PeelSide.LEFT);
        final TakeOff far = flat.paddle(RIDER, 0.0, 50.0);
        flat.play(far, Tuning.SPRINT_RATE, -0.5, TimingAid.WIDE);
        assertEquals(TakeOffState.BEHIND, far.getState());
        assertEquals(Optional.of(TakeOffMiss.BOARD), far.getMiss());
    }
}
