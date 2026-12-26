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
package com.b3dgs.swellwindow.ride;

import java.util.Collections;
import java.util.List;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.lineup.RidePeel;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.surfer.TakeOffState;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * A sea for the tests of the lineup and of the ride: five equal banks, a swell straight to the shore, a glassy face.
 */
public final class RideSea
{
    /** Duration of a step, in seconds. */
    public static final double STEP = 1.0 / Game.RATE;
    /** Way between two places looked at along a wave, in meters. */
    private static final double LOOK = 2.0;
    /** No wind. */
    public static final Wind GLASSY = new Wind(0.0, 0.0);
    /** The unit in the middle of the beach. */
    static final int MIDDLE = 2;
    /** Bank units of the beach: all alike, so not the whole coast, whose groynes have straight bars. */
    private static final int UNITS = 7;
    /** A swell of a mid-size day. */
    private static final Swell SWELL = new Swell(1.1, 11.0, 0.0);

    /** The waves. */
    private final WaveField field;
    /** What makes them peel. */
    private final RidePeel peel = new RidePeel();
    /** The time as played, in seconds. */
    private double played;

    /**
     * Create the sea.
     * 
     * @param shape The shape of the banks, from 0 for straight bars to 1.
     * @param side The side of the banks.
     * @param swell The swell.
     */
    public RideSea(double shape, PeelSide side, Swell swell)
    {
        super();
        final Bank bank = new Bank(180.0, 1.4, shape, side, Curve.mix(1.4, 3.2, shape), 0.0);
        final Beach beach = new Beach(Collections.nCopies(UNITS, bank), Tuning.BEACH_FACE_SLOPE);
        field = WaveField.of(beach.getLength());
        field.enter(beach,
                    new WaveSets(1L, 0, Slot.DAWN, swell, 3.0E6),
                    new Conditions(swell, List.of(), new Swell(0.0, 4.0, 0.0), GLASSY, 15.0, 15.0),
                    0.0,
                    1.0);
        peel.follow(field, GLASSY);
    }

    /**
     * Create a sea with a shoal and its channels.
     * 
     * @param side The side of the banks.
     * @return The sea.
     */
    public static RideSea open(PeelSide side)
    {
        return new RideSea(0.9, side, SWELL);
    }

    /**
     * Create a sea that closes out on straight bars.
     * 
     * @return The sea.
     */
    public static RideSea closed()
    {
        return new RideSea(0.0, PeelSide.BOTH, SWELL);
    }

    /**
     * Go on for some time.
     * 
     * @param seconds The time, in seconds.
     */
    public void advance(double seconds)
    {
        played += seconds;
        field.advance(played);
        peel.follow(field, GLASSY);
    }

    /**
     * Get how far ahead of the foam a surfer is, along the crest.
     * 
     * @param ride The ride.
     * @param most The longest way looked at, in meters.
     * @return The way, in meters, 0 in the foam: short in the pocket, long on the shoulder.
     */
    public static double getFoamDistance(Ride ride, double most)
    {
        final double back = ride.getSide() == PeelSide.LEFT ? -LOOK : LOOK;
        double x = ride.getX();
        double away = 0.0;
        while (away < most && !ride.getWave().isBroken(x))
        {
            away += LOOK;
            x += back;
        }
        return Math.min(most, away);
    }

    /**
     * Get the middle of the shoal in the middle of the beach.
     * 
     * @return The place alongshore, in meters.
     */
    public double getShoal()
    {
        return field.getBeach().shoal(MIDDLE);
    }

    /**
     * Get the waves.
     * 
     * @return The waves.
     */
    public WaveField getField()
    {
        return field;
    }

    /**
     * Go on until a wave of a set comes to a place.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param seconds The time it still takes to it, in seconds.
     * @return The reading of a surfer there.
     */
    public LineupReading waitWave(double x, double y, double seconds)
    {
        while (played < 1000.0)
        {
            advance(STEP);
            for (final Breaker breaker : field.getBreakers())
            {
                final LineupReading reading = Lineup.read(field, breaker, GLASSY, x, y);
                if (breaker.getWave().set() != Wave.LULL && Math.abs(reading.seconds() - seconds) <= STEP)
                {
                    return reading;
                }
            }
        }
        throw new AssertionError("no wave");
    }

    /**
     * Wait for a wave at the right place beside the peak in the middle of the beach.
     * 
     * @param rider The surfer.
     * @param moveX The way from the right place alongshore, in meters.
     * @param moveY The way from the right place toward the ocean, in meters.
     * @return The take-off, at the best moment to start to paddle.
     */
    public TakeOff paddle(Rider rider, double moveX, double moveY)
    {
        while (played < 1000.0)
        {
            advance(STEP);
            for (final Breaker breaker : field.getBreakers())
            {
                final LineupReading first = Lineup.read(field, breaker, GLASSY, getShoal(), 0.0);
                final double x = getShoal() + first.moveX() + moveX;
                final double y = first.moveY() + moveY;
                final LineupReading reading = Lineup.read(field, breaker, GLASSY, x, y);
                if (breaker.getWave().set() != Wave.LULL && Math.abs(reading.getStartIn(rider)) <= STEP)
                {
                    return new TakeOff(reading.wave(), rider, x, y);
                }
            }
        }
        throw new AssertionError("no wave");
    }

    /**
     * Wait for a wave inside of its break, in the middle of the beach, and turn to the shore when its foam comes.
     * 
     * @param rider The surfer.
     * @param away The way from the place where the wave breaks toward the shore, in meters.
     * @return The take-off, some time before the foam.
     */
    public TakeOff paddleFoam(Rider rider, double away)
    {
        while (played < 1000.0)
        {
            advance(STEP);
            for (final Breaker breaker : field.getBreakers())
            {
                final RideWave wave = new RideWave(field, breaker, GLASSY);
                final double y = wave.getBreakPlace(getShoal(), 0.0) - away;
                if (breaker.getWave().set() != Wave.LULL
                    && wave.getBroken(getShoal(), y).isPresent()
                    && Math.abs(wave.getArrival(getShoal(), y) - RideTuning.FOAM_CALL_SECONDS) <= STEP)
                {
                    return new TakeOff(wave, rider, getShoal(), y);
                }
            }
        }
        throw new AssertionError("no wave");
    }

    /**
     * Take off in the foam of a wave already broken.
     * 
     * @param rider The surfer.
     * @param away The way from the place where the wave breaks toward the shore, in meters.
     * @return The ride.
     */
    public Ride takeFoam(Rider rider, double away)
    {
        final TakeOff takeOff = paddleFoam(rider, away);
        play(takeOff, Tuning.SPRINT_RATE, 0.0);
        return takeOff.getRide(0.0).orElseThrow();
    }

    /**
     * Take off at the right place, at the best moment.
     * 
     * @param rider The surfer.
     * @return The ride.
     */
    public Ride takeOff(Rider rider)
    {
        final TakeOff takeOff = paddle(rider, 0.0, 0.0);
        play(takeOff, Tuning.SPRINT_RATE, 0.0);
        return takeOff.getRide(0.0).orElseThrow();
    }

    /**
     * Paddle for a wave to the end of the take-off.
     * 
     * @param takeOff The take-off.
     * @param rate The presses in a second.
     * @param late The time from the best moment to the press, in seconds, negative before it.
     */
    public void play(TakeOff takeOff, double rate, double late)
    {
        play(takeOff, rate, late, TimingAid.NORMAL);
    }

    /**
     * Paddle for a wave to the end of the take-off, with an aid.
     * 
     * @param takeOff The take-off.
     * @param rate The presses in a second.
     * @param late The time from the best moment to the press, in seconds, negative before it.
     * @param aid The help the player asks.
     * @return The time the gauge ran, in seconds.
     */
    public double play(TakeOff takeOff, double rate, double late, TimingAid aid)
    {
        double gauged = 0.0;
        double presses = 0.0;
        double since = 0.0;
        while (takeOff.getState() == TakeOffState.PADDLING)
        {
            advance(STEP);
            presses += rate * STEP;
            final boolean pressed = presses >= 1.0;
            presses = pressed ? presses - 1.0 : presses;
            final double left = takeOff.getGauge().map(TimedAction::getLeft).orElse(Double.POSITIVE_INFINITY);
            since = left <= 0.0 ? since + STEP : 0.0;
            final boolean act = late < 0.0 ? left <= -late : since > late;
            gauged += takeOff.getGauge().isPresent() ? STEP : 0.0;
            takeOff.update(STEP, new RideInput(0.0, 0.0, act, pressed, aid));
        }
        return gauged;
    }
}
