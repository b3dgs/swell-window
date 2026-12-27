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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.BreathTuning;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.paddle.FoamReading;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.paddle.RideFoam;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.Rider;
import com.b3dgs.swellwindow.sea.Wave;

/**
 * Test {@link Surfer} on the waves of a sea that opens: the paddle for a wave, each end of the take-off, the ride and
 * each way out of it.
 */
final class SurferRidesTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = RideSea.STEP;
    /** The board of the surfer. */
    private static final Board BOARD = Board.SHORTBOARD;

    /** The sea. */
    private final RideSea sea = RideSea.open(PeelSide.LEFT);
    /** The waves met. */
    private final PaddleWaves waves = new RideFoam(sea.getField(), RideSea.GLASSY);
    /** The depth of the water, negative for the one of the beach. */
    private double depth = -1.0;
    /** The surfer. */
    private Surfer surfer;

    /**
     * The water of the sea, still.
     */
    private final class Water implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return depth < 0.0 ? sea.getField().getBeach().depth(x, y) : depth;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }

    /**
     * Get the take-off at the right place, in another sea that is the same, late enough for the surfer to be afloat.
     * 
     * @param out The way from the right place toward the ocean, in meters.
     * @return The take-off, before its start.
     */
    private TakeOff find(double out)
    {
        final RideSea later = RideSea.open(PeelSide.LEFT);
        later.advance(sea.getField().getPlayed() + 5.0);
        return later.paddle(new Rider(Tuning.CAREER_LEVEL, BOARD, 0.0), 0.0, out);
    }

    /**
     * Go on for a step.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     * @param act If the timed press goes down.
     * @param paddle If the repeated press goes down.
     */
    private void step(double moveX, double moveY, boolean act, boolean paddle)
    {
        sea.advance(STEP);
        surfer.update(STEP,
                      new PaddleInput(moveX, moveY, act, paddle, waves, sea.getField().getPlayed(), 1.0),
                      new Water());
    }

    /**
     * Wait at a place beside the peak until some time before the best moment to paddle.
     * 
     * @param out The way from the right place toward the ocean, in meters.
     * @param length The length of the beach of the surfer beyond its place, in meters.
     * @param seconds The time before the best moment, in seconds.
     */
    private void await(double out, double length, double seconds)
    {
        final TakeOff place = find(out);
        final double number = place.getWave().getBreaker().getWave().played();
        surfer = new Surfer(place.getX() + length, place.getX(), place.getY(), new Energy(), BOARD, new Comfort());
        final Rider rider = new Rider(Tuning.CAREER_LEVEL, BOARD, 0.0);
        while (!waves.lineup(place.getX(), place.getY())
                     .filter(reading -> reading.wave().getBreaker().getWave().played() == number)
                     .filter(reading -> reading.getStartIn(rider) <= seconds)
                     .isPresent())
        {
            step(0.0, 0.0, false, false);
        }
        assertSame(SurferState.FLOATING, surfer.getState());
    }

    /**
     * Wait at a place beside the peak until the best moment to paddle, then press once.
     * 
     * @param out The way from the right place toward the ocean, in meters.
     * @param length The length of the beach of the surfer beyond its place, in meters.
     */
    private void chase(double out, double length)
    {
        await(out, length, STEP);
        step(0.0, -1.0, false, true);
        assertSame(SurferState.CHASING, surfer.getState());
        assertTrue(surfer.getRides().getTakeOff().isPresent());
    }

    /**
     * Paddle to the end of the take-off.
     * 
     * @param rate The steps from a press to the next one.
     * @param press If the surfer presses at the best moment.
     */
    private void takeOff(int rate, boolean press)
    {
        int count = 0;
        while (surfer.getState() == SurferState.CHASING)
        {
            count++;
            final boolean best = surfer.getRides()
                                       .getTakeOff()
                                       .flatMap(TakeOff::getGauge)
                                       .filter(gauge -> gauge.getLeft() <= STEP)
                                       .isPresent();
            step(0.0, -1.0, best && press, count % rate == 0);
        }
    }

    /**
     * Ride to the end, holding a move.
     * 
     * @param moveY The move asked on the face.
     */
    private void ride(double moveY)
    {
        while (surfer.getState() == SurferState.RIDING)
        {
            step(0.0, moveY, false, false);
        }
    }

    /**
     * Test a wave caught at the right place: the state, the place and the direction are those of the ride, the energy
     * is spent, the record is kept once, and the wave does not meet the surfer again.
     */
    @Test
    void testRide()
    {
        chase(0.0, 400.0);
        final double before = surfer.getEnergy().getBurst().getLevel();
        final double rested = surfer.getEnergy().getEndurance().getLevel();
        takeOff(12, true);
        assertSame(SurferState.RIDING, surfer.getState());
        assertEquals(Optional.of(TakeOffState.RIDING), surfer.getRides().getLastTakeOff());
        assertTrue(surfer.getEnergy().getBurst().getLevel() < before - EnergyTuning.BURST_STAND);
        assertTrue(surfer.getEnergy().getEndurance().getLevel() < rested);

        final Ride ride = surfer.getRides().getRide().orElseThrow();
        for (int step = 0; step < 3 * Game.RATE; step++)
        {
            step(0.0, 0.0, false, false);
            assertEquals(ride.getX(), surfer.getX(), 1.0E-9);
            assertEquals(ride.getY(), surfer.getY(), 1.0E-9);
            assertSame(ride.getFacing(), surfer.getFacing());
        }
        assertTrue(surfer.isMoving());
        assertFalse(surfer.getState().isAfloat());
        assertTrue(surfer.getState().isInWater());
        assertEquals(List.of(), surfer.getRides().getRecords());

        ride(0.0);
        final List<RideRecord> records = surfer.getRides().getRecords();
        assertEquals(List.of(ride.getRecord().orElseThrow()), records);
        assertEquals(ride.getLength(), records.get(0).length());
        assertTrue(surfer.getRides().getRide().isEmpty());
        assertTrue(records.get(0).duration() > 3.0);
    }

    /**
     * Get what a skill learned in the session.
     * 
     * @param skill The skill.
     * @return The gain, from 0 to 1.
     */
    private double getGain(Skill skill)
    {
        return getGain(surfer.getEnergy().getTraining(), skill);
    }

    /**
     * Get what a skill learned in a training.
     * 
     * @param training The training.
     * @param skill The skill.
     * @return The gain, from 0 to 1.
     */
    private static double getGain(Training training, Skill skill)
    {
        return training.getLearned().get(skill) - training.getSkills().get(skill);
    }

    /**
     * Test that a wave given up teaches no take-off, and that a missed one does, less than one done.
     * 
     * @param missed <code>true</code> to miss it, <code>false</code> to give it up.
     */
    @ParameterizedTest
    @ValueSource(booleans =
    {
        true, false
    })
    void testMissedTraining(boolean missed)
    {
        chase(0.0, 400.0);
        if (missed)
        {
            takeOff(12, false);
        }
        else
        {
            step(0.0, 1.0, false, false);
        }
        final Training expected = new Training(Skills.INITIAL);
        if (missed)
        {
            expected.miss(Skill.TAKE_OFF);
        }
        assertEquals(getGain(expected, Skill.TAKE_OFF), getGain(Skill.TAKE_OFF));
        assertEquals(0.0, getGain(Skill.RIDING));
        assertTrue(getGain(Skill.PADDLING) > 0.0);
    }

    /**
     * Test what a wave ridden teaches: the take-off, then the riding for its time and the endurance.
     */
    @Test
    void testTraining()
    {
        chase(0.0, 400.0);
        takeOff(12, true);
        assertSame(SurferState.RIDING, surfer.getState());
        final Training expected = new Training(Skills.INITIAL);
        expected.succeed(Skill.TAKE_OFF);
        assertEquals(getGain(expected, Skill.TAKE_OFF), getGain(Skill.TAKE_OFF));
        final double paddled = getGain(Skill.PADDLING);
        final double tired = getGain(Skill.ENDURANCE);
        ride(0.0);
        expected.practice(Skill.RIDING, surfer.getRides().getRecords().get(0).duration());
        assertEquals(getGain(expected, Skill.RIDING), getGain(Skill.RIDING), 1.0E-4);
        assertEquals(paddled, getGain(Skill.PADDLING));
        assertTrue(getGain(Skill.ENDURANCE) > tired);
    }

    /**
     * Test the burst of the manoeuvres of a surfer: each takes what its kind costs in the step it starts, and one of
     * them follows the other until too little is left, which makes it weaker.
     */
    @Test
    void testManoeuvreBurst()
    {
        chase(0.0, 400.0);
        takeOff(12, true);
        assertSame(SurferState.RIDING, surfer.getState());
        final EnergyTank burst = surfer.getEnergy().getBurst();
        int done = 0;
        while (surfer.getState() == SurferState.RIDING)
        {
            final Ride ride = surfer.getRides().getRide().orElseThrow();
            final boolean before = ride.getManoeuvre().isPresent();
            final double level = burst.getLevel();
            final boolean act = ride.getGauge().filter(gauge -> gauge.getLeft() <= STEP).isPresent();
            step(ride.getBreakIn() < 1.5 ? 1.0 : 0.0, 0.0, act, false);
            if (!before && ride.getManoeuvre().isPresent())
            {
                done++;
                final double cost = ride.getManoeuvre().orElseThrow().getBurst();
                assertEquals(Math.max(0.0, level - cost), burst.getLevel(), 0.05);
                assertEquals(Boolean.valueOf(level < cost), Boolean.valueOf(ride.isWeak()));
            }
        }
        assertTrue(done > 0);
    }

    /**
     * Test a wave broken on the surfer, too far inside: the tumble of a failed pass, its energy once, then afloat
     * nearer to the shore, out of this wave.
     */
    @Test
    void testFallen()
    {
        chase(-13.0, 400.0);
        takeOff(12, true);
        assertSame(SurferState.TUMBLING, surfer.getState());
        assertEquals(Optional.of(TakeOffState.FALLEN), surfer.getRides().getLastTakeOff());
        assertFalse(surfer.getLastPass().orElseThrow().isPassed());
        assertEquals(List.of(), surfer.getRides().getRecords());

        final double y = surfer.getY();
        final double energy = surfer.getEnergy().getEndurance().getLevel();
        final double breath = surfer.getEnergy().getBreath().getLevel();
        final int tumble = (int) (surfer.getLastPass().orElseThrow().seconds() * Game.RATE);
        double slowest = Double.POSITIVE_INFINITY;
        for (int step = 0; step < tumble - 2; step++)
        {
            step(0.0, 1.0, true, true);
            assertSame(SurferState.TUMBLING, surfer.getState());
            slowest = Math.min(slowest, surfer.getSpeed());
        }
        // the energy of the fall is paid once: only the danger zone of the breath takes more, at the end of a long one
        final double drained = tumble * STEP * BreathTuning.BREATH_DRAIN;
        assertTrue(surfer.getEnergy().getEndurance().getLevel() > energy - drained / 2.0);
        // held in the foam it loses its breath, after a take-off missed as after a dive missed
        final double held = BreathTuning.BREATH_FOAM * (tumble - 2) * STEP;
        assertEquals(Math.max(0.0, breath - held), surfer.getEnergy().getBreath().getLevel(), 0.1);
        assertTrue(surfer.getY() < y - 3.0);
        assertTrue(slowest > 0.5, "slowest " + slowest);
        for (int step = 0; step < 10; step++)
        {
            step(0.0, 0.0, false, false);
        }
        assertSame(SurferState.FLOATING, surfer.getState());
    }

    /**
     * Test a fall from a wave, the surfer low on its face, so that its front is still to come: it goes back at once,
     * fast when the foam takes it, then slower, and never stays in place.
     */
    @Test
    void testFallFromWave()
    {
        // deep inside, the foam takes it soon, as strong as where the wave breaks
        chase(-7.0, 400.0);
        takeOff(12, true);
        while (surfer.getState() == SurferState.RIDING)
        {
            step(-1.0, -1.0, false, false);
        }
        assertSame(RideEnd.CAUGHT, surfer.getRides().getRecords().get(0).end());
        assertSame(SurferState.TUMBLING, surfer.getState());
        double y = surfer.getY();
        final List<Double> speeds = new ArrayList<>();
        while (surfer.getState() == SurferState.TUMBLING)
        {
            step(0.0, 1.0, false, false);
            speeds.add(Double.valueOf((y - surfer.getY()) / STEP));
            y = surfer.getY();
        }
        // the last step is the first one out of the foam
        speeds.remove(speeds.size() - 1);
        assertTrue(speeds.stream().allMatch(speed -> speed.doubleValue() > 0.5), speeds.toString());
        final double fast = Collections.max(speeds).doubleValue();
        assertTrue(fast > 2.5, speeds.toString());
        assertTrue(speeds.get(speeds.size() - 1).doubleValue() < fast / 2.0, speeds.toString());
    }

    /**
     * Wait inside of the break until a foam comes, small enough or not.
     * 
     * @param away The way from the line where the waves break by the depth toward the shore, in meters.
     * @param big If the foam is to be too big.
     */
    private void waitFoam(double away, boolean big)
    {
        final TakeOff place = find(0.0);
        final double y = place.getWave().getBreakPlace(place.getX(), 0.0) - away;
        surfer = new Surfer(place.getX() + 400.0, place.getX(), y, new Energy(), BOARD, new Comfort());
        while (waves.foam(surfer.getX(), surfer.getY(), sea.getField().getPlayed())
                    .filter(FoamReading::isTime)
                    .filter(foam -> foam.isTooBig() == big)
                    .isEmpty())
        {
            step(0.0, 0.0, false, false);
        }
    }

    /**
     * Test the foam of a broken wave, small enough: a surfer inside of the break turned to the shore paddles for it,
     * gets to its feet and goes straight to the shore, on its feet at the end; the ride counts.
     */
    @Test
    void testFoam()
    {
        waitFoam(40.0, false);
        step(0.0, -1.0, false, true);
        assertSame(SurferState.CHASING, surfer.getState());
        assertTrue(surfer.getRides().getTakeOff().orElseThrow().isFoam());
        assertTrue(surfer.getGauge().isEmpty());
        assertTrue(surfer.isTurnedToShore());
        takeOff(12, true);
        assertSame(SurferState.RIDING, surfer.getState());
        assertTrue(surfer.getRides().isLastInFoam());
        assertTrue(surfer.getRides().getRide().orElseThrow().isInFoam());
        final double y = surfer.getY();
        ride(0.0);
        final RideRecord last = surfer.getRides().getRecords().get(0);
        assertTrue(last.end() == RideEnd.SHORE || last.end() == RideEnd.FADED, last.toString());
        assertTrue(surfer.getY() < y - 10.0);
        assertTrue(surfer.getState() == SurferState.STANDING || surfer.getState() == SurferState.FLOATING);
    }

    /**
     * Test a swell that does not break, far beyond the lineup: a longboard turned to the shore paddles for it, glides and
     * stays afloat where it lets it go, without any fall; the ride counts. A shortboard is told that it is too small.
     */
    @Test
    void testSwell()
    {
        final TakeOff place = find(0.0);
        final Swimmer big = swell(Board.LONGBOARD, place);
        assertSame(SurferState.FLOATING, big.surfer().getState());
        final SurferRides rides = big.surfer().getRides();
        assertEquals(1, rides.getRecords().size());
        assertTrue(rides.getRecords().get(0).end().isOnSwell());
        assertTrue(rides.getLastMiss().isEmpty());
        assertTrue(big.surfer().getY() < big.start() - 20.0);
        assertTrue(big.surfer().getLastPass().isEmpty());

        final Swimmer small = swell(Board.SHORTBOARD, place);
        assertTrue(small.surfer().getRides().getRecords().isEmpty());
        assertEquals(Optional.of(TakeOffMiss.BOARD), small.surfer().getRides().getLastMiss());
        assertSame(TakeOffState.BEHIND, small.surfer().getRides().getLastTakeOff().orElseThrow());
        assertSame(SurferState.FLOATING, small.surfer().getState());
    }

    /**
     * A surfer that paddled for a swell.
     * 
     * @param surfer The surfer, once the swell is gone.
     * @param start The distance from the shoreline where it waited, in meters.
     */
    private record Swimmer(Surfer surfer, double start)
    {
        // Values only.
    }

    /**
     * Paddle for the next swell, and ride it if it carries the board.
     * 
     * @param board The board.
     * @param place The place to wait for the waves that break.
     * @return The surfer, once the swell is gone.
     */
    private Swimmer swell(Board board, TakeOff place)
    {
        final double start = place.getY() + 80.0;
        surfer = new Surfer(place.getX() + 400.0, place.getX(), start, new Energy(), board, new Comfort());
        final Rider rider = new Rider(Tuning.CAREER_LEVEL, board, 0.0);
        while (surfer.getState() != SurferState.FLOATING
               || !waves.lineup(surfer.getX(), surfer.getY())
                     .filter(reading -> reading.wave().getBreaker().getWave().set() != Wave.LULL)
                     .filter(reading -> reading.isNear() && reading.isInTime() && reading.getStartIn(rider) <= STEP)
                     .isPresent())
        {
            step(0.0, 0.0, false, false);
        }
        step(0.0, -1.0, false, true);
        assertSame(SurferState.CHASING, surfer.getState());
        takeOff(12, true);
        ride(0.0);
        return new Swimmer(surfer, start);
    }

    /**
     * Test that a foam refused is not told again when the clock of the next slot comes to the same time.
     */
    @Test
    void testFoamRefusedNextSlot()
    {
        waitFoam(12.0, true);
        step(0.0, -1.0, false, true);
        assertTrue(surfer.isFoamRefused());
        final double told = sea.getField().getPlayed();
        for (double time = STEP; time < told + RideTuning.FOAM_REFUSED_SECONDS; time += STEP)
        {
            surfer.update(STEP,
                          new PaddleInput(0.0, 0.0, false, false, PaddleWaves.NONE, time, 1.0),
                          new Water());
            assertFalse(surfer.isFoamRefused(), "at " + time);
        }
    }

    /**
     * Test the foam that rolls over a surfer that does not stand up in time: a tumble that costs half of the energy.
     */
    @Test
    void testFoamMissed()
    {
        waitFoam(40.0, false);
        step(0.0, -1.0, false, true);
        final double energy = surfer.getEnergy().getEndurance().getLevel();
        takeOff(12, false);
        assertSame(SurferState.TUMBLING, surfer.getState());
        assertEquals(Optional.of(TakeOffState.FALLEN), surfer.getRides().getLastTakeOff());
        assertTrue(surfer.getRides().isLastInFoam());
        assertTrue(surfer.getEnergy().getEndurance().getLevel() < energy);
    }

    /**
     * Test a foam too big: the surfer does not paddle for it, is told so for a time, and can still pass it.
     */
    @Test
    void testFoamRefused()
    {
        waitFoam(12.0, true);
        assertFalse(surfer.isFoamRefused());
        step(0.0, -1.0, false, true);
        assertFalse(surfer.getRides().isOn());
        assertTrue(surfer.isFoamRefused());
        boolean gauge = false;
        for (int step = 0; step <= (int) (RideTuning.FOAM_REFUSED_SECONDS * Game.RATE); step++)
        {
            step(0.0, 0.0, false, false);
            gauge |= surfer.getGauge().isPresent();
        }
        assertFalse(surfer.isFoamRefused());
        assertTrue(gauge);
    }

    /**
     * Test a wave that passes under a surfer that does not paddle enough: afloat where it was.
     */
    @Test
    void testBehind()
    {
        chase(8.0, 400.0);
        takeOff(1000, true);
        assertSame(SurferState.FLOATING, surfer.getState());
        assertEquals(Optional.of(TakeOffState.BEHIND), surfer.getRides().getLastTakeOff());
        assertTrue(surfer.getLastPass().isEmpty());
        final double y = surfer.getY();
        step(0.0, 0.0, false, false);
        assertEquals(y, surfer.getY());
    }

    /**
     * Test a surfer that turns back to the ocean: afloat at once, and paddling out.
     */
    @Test
    void testAbandoned()
    {
        chase(0.0, 400.0);
        step(0.0, 1.0, false, false);
        assertSame(SurferState.FLOATING, surfer.getState());
        assertEquals(Optional.of(TakeOffState.ABANDONED), surfer.getRides().getLastTakeOff());
        step(0.0, 1.0, false, true);
        assertSame(SurferState.PADDLING, surfer.getState());
    }

    /**
     * Go on for a step on the shoulder: up to the lip, where the move is let go for a while, then over it.
     */
    private void goOver()
    {
        final Ride ride = surfer.getRides().getRide().orElseThrow();
        final boolean up = ride.getHeight() < 1.0 || ride.getTime() > 1.0;
        step(1.0, up ? 1.0 : 0.0, false, false);
    }

    /**
     * Test the surfer that leaves the wave over its shoulder: afloat behind it.
     */
    @Test
    void testLeft()
    {
        chase(0.0, 400.0);
        takeOff(12, true);
        while (surfer.getState() == SurferState.RIDING)
        {
            goOver();
        }
        assertSame(SurferState.FLOATING, surfer.getState());
        assertSame(RideEnd.LEFT, surfer.getRides().getRecords().get(0).end());
    }

    /**
     * Test that a ride that ends in the shallows leaves the surfer on its feet.
     */
    @Test
    void testShallow()
    {
        chase(0.0, 400.0);
        takeOff(12, true);
        depth = Tuning.PLAYER_EXIT_DEPTH;
        while (surfer.getState() == SurferState.RIDING)
        {
            goOver();
        }
        assertSame(SurferState.STANDING, surfer.getState());
        step(0.0, 0.0, false, false);
        assertSame(SurferState.STANDING, surfer.getState());
    }

    /**
     * Test that the ride stops at the end of the beach, and counts.
     */
    @Test
    void testBeachEnd()
    {
        final double left = SeaTuning.SEA_SIDE + 1.0;
        chase(0.0, left);
        takeOff(12, true);
        ride(0.0);
        assertEquals(surfer.getBeachLength() - Tuning.PLAYER_MARGIN, surfer.getX(), 1.0E-9);
        assertSame(SurferState.FLOATING, surfer.getState());
        assertSame(RideEnd.FADED, surfer.getRides().getRecords().get(0).end());
        assertTrue(surfer.getRides().getRecords().get(0).length() > left - Tuning.PLAYER_MARGIN);
    }

    /**
     * Test that a wave that is no more there, with the end of its slot, leaves the surfer afloat, the ride counted; and
     * that a take-off is then forgotten.
     */
    @Test
    void testSlotEnd()
    {
        chase(0.0, 400.0);
        takeOff(12, true);
        surfer.update(STEP, PaddleInput.move(0.0, 0.0), new Water());
        assertSame(SurferState.FLOATING, surfer.getState());
        assertEquals(1, surfer.getRides().getRecords().size());

        chase(0.0, 400.0);
        surfer.update(STEP, PaddleInput.move(0.0, 0.0), new Water());
        assertSame(SurferState.FLOATING, surfer.getState());
        assertEquals(List.of(), surfer.getRides().getRecords());
    }

    /**
     * Test what does not start to paddle for a wave: a press toward the ocean, without energy, or without any wave
     * near.
     */
    @Test
    void testRefused()
    {
        final TakeOff place = find(0.0);
        surfer = new Surfer(2.0 * place.getX(), place.getX(), place.getY());
        while (!surfer.getState().isAfloat()
               || waves.lineup(surfer.getX(), surfer.getY()).filter(LineupReading::isNear).isPresent())
        {
            step(0.0, 0.0, false, false);
        }
        step(0.0, -1.0, false, true);
        assertSame(SurferState.PADDLING, surfer.getState());

        chase(0.0, 400.0);
        step(0.0, 1.0, false, false);
        step(0.0, 1.0, false, true);
        assertFalse(surfer.getRides().isOn());
        surfer.getEnergy().spend(EnergyTuning.ENERGY_TANK);
        step(0.0, -1.0, false, true);
        assertFalse(surfer.getRides().isOn());
    }

    /**
     * Test a surfer at rest that faces the ocean: the press turns it to the beach and starts the take-off when it is
     * told to paddle, and does nothing before. A move toward the ocean keeps it there.
     */
    @Test
    void testTurned()
    {
        await(0.0, 400.0, 1.0);
        assertSame(Facing.UP, surfer.getFacing());
        assertFalse(surfer.isTurnedToShore());
        step(0.0, 0.0, false, true);
        assertSame(SurferState.FLOATING, surfer.getState());

        await(0.0, 400.0, STEP);
        step(0.0, 1.0, false, true);
        assertSame(SurferState.PADDLING, surfer.getState());
        step(0.0, 0.0, false, true);
        assertSame(SurferState.CHASING, surfer.getState());
        assertSame(Facing.DOWN, surfer.getFacing());
    }
}
