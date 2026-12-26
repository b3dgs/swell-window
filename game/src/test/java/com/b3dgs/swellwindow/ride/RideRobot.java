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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.BreakReport;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearEffect;
import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.lineup.RidePeel;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.surfer.TakeOffState;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Surfs a slot without a display, as a player that reads the interface does: it goes to the right place of the best
 * peak, paddles for the waves, presses near the best moment, holds a line along the foam and presses the manoeuvres
 * offered.
 */
final class RideRobot
{
    /** Duration of a step, in seconds. */
    static final double STEP = 1.0 / Game.RATE;
    /** Duration of a step between the waves, in seconds. */
    private static final double WAIT = 0.1;
    /** Time after the best moment to paddle from which it lets a wave go, in seconds. */
    private static final double MISSED = 0.5;
    /** Alignment under which it lets a wave go. */
    private static final double ALIGNED = 0.5;
    /** Speed between the waves, in meters per second. */
    private static final double PADDLE = 3.0;
    /** Presses in a second when paddling for a wave. */
    private static final int PRESSES = 5;
    /** Largest error of a press, in seconds. */
    private static final double ERROR = 0.08;
    /** Part of the height of the slot of a wave worth a paddle. */
    private static final double WORTH = 0.8;
    /** Time from a line on the face to the next one, in seconds. */
    private static final double LINE_SECONDS = 2.5;

    /** The waves. */
    private final WaveField field;
    /** What makes them peel. */
    private final RidePeel peel = new RidePeel();
    /** The wind. */
    private final Wind wind;
    /** The breaking height of the slot, in meters. */
    private final double height;
    /** If the peak opens. */
    private boolean open;
    /** The technical level. */
    private final double level;
    /** What its equipment changes. */
    private final GearEffect gear;
    /** The errors of the presses. */
    private final RandomSource random;
    /** The rides. */
    private final List<RideRecord> rides = new ArrayList<>();
    /** The ends of the take-offs. */
    private final List<TakeOffState> takeOffs = new ArrayList<>();
    /** The number of manoeuvres offered in each ride. */
    private final List<Integer> offers = new ArrayList<>();
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;
    /** The time since the start of the slot as played, in seconds. */
    private double played;

    /**
     * Enter a slot, already out at the best peak. The tide and the wind stay those of its start: following them takes
     * much longer than the rides.
     * 
     * @param weather The weather.
     * @param beach The beach of the day.
     * @param day The day.
     * @param slot The slot.
     * @param level The technical level.
     */
    RideRobot(Weather weather, Beach beach, int day, Slot slot, double level)
    {
        this(weather, beach, day, slot, level, GearEffect.of(Board.FUNBOARD));
    }

    /**
     * Enter a slot with an equipment, already out at the best peak.
     * 
     * @param weather The weather.
     * @param beach The beach of the day.
     * @param day The day.
     * @param slot The slot.
     * @param level The technical level.
     * @param gear What the equipment changes.
     */
    RideRobot(Weather weather, Beach beach, int day, Slot slot, double level, GearEffect gear)
    {
        super();
        this.level = level;
        this.gear = gear;
        random = new RandomSource(day);
        final Conditions conditions = weather.at(day, slot);
        final Swell swell = conditions.primary();
        final double tide = Tide.level(Calendar.time(day, slot));
        height = WaveMath.breakingHeight(swell.height(), swell.period());
        wind = conditions.wind();
        field = WaveField.of(beach.getLength());
        field.enter(beach,
                    WaveSets.of(Tuning.VIEW_SEED, weather, day, slot),
                    conditions,
                    tide,
                    WaveFace.of(wind).depthFactor());
        double best = Double.POSITIVE_INFINITY;
        for (int unit = 1; unit < beach.getBanks().size() - 1 && !conditions.isFlat(); unit++)
        {
            final BreakReport report = beach.report(unit,
                                                    swell,
                                                    tide,
                                                    wind,
                                                    Tuning.SURFER_SPEED);
            if (report.speed() < best)
            {
                best = report.speed();
                open = report.open();
                x = beach.shoal(unit);
                y = report.position() + 2.0 * RideTuning.LINEUP_RUN;
            }
        }
        field.watch(x);
    }

    /**
     * Get the slots of a year.
     * 
     * @param step The days from one to the next.
     * @return The days.
     */
    static int[] days(int step)
    {
        return IntStream.range(0, 360).filter(day -> day % step == 0).toArray();
    }

    /**
     * Go on for some time.
     * 
     * @param seconds The time, in seconds.
     */
    private void advance(double seconds)
    {
        played += seconds;
        field.advance(played);
        peel.follow(field, wind);
    }

    /**
     * Get the surfer.
     * 
     * @return The surfer.
     */
    private Rider rider()
    {
        return new Rider(level, gear, 0.2);
    }

    /**
     * Surf for some time.
     * 
     * @param seconds The time, in seconds.
     */
    void surf(double seconds)
    {
        while (played < seconds)
        {
            advance(WAIT);
            final Optional<LineupReading> next = Lineup.next(field,
                                                             wind,
                                                             x,
                                                             y,
                                                             WORTH * height);
            if (next.isPresent())
            {
                final LineupReading reading = next.get();
                final double start = reading.getStartIn(rider());
                if (reading.isNear() && start <= 0.0 && start > -MISSED && reading.getAlignment() >= ALIGNED)
                {
                    paddle(reading);
                }
                else
                {
                    final double way = Math.hypot(reading.moveX(), reading.moveY());
                    final double part = Math.min(1.0, PADDLE * WAIT / Math.max(PADDLE * WAIT, way));
                    x += reading.moveX() * part;
                    y += reading.moveY() * part;
                }
            }
        }
    }

    /**
     * Check if a gauge is where the robot presses.
     * 
     * @param gauge The gauge.
     * @param error The error, in seconds.
     * @return <code>true</code> if so.
     */
    private static boolean isTime(Optional<TimedAction> gauge, double error)
    {
        return gauge.filter(action -> action.getLeft() <= Math.max(0.0, error) + STEP / 2.0).isPresent();
    }

    /**
     * Paddle for a wave, and ride it.
     * 
     * @param reading The reading of the wave.
     */
    private void paddle(LineupReading reading)
    {
        final TakeOff takeOff = new TakeOff(reading.wave(), rider(), x, y);
        final double error = ERROR * random.nextDouble();
        int count = 0;
        while (takeOff.getState() == TakeOffState.PADDLING)
        {
            advance(STEP);
            count++;
            final boolean press = count % (Game.RATE / PRESSES) == 0;
            takeOff.update(STEP, new RideInput(0.0, 0.0, isTime(takeOff.getGauge(), error), press));
        }
        takeOffs.add(takeOff.getState());
        final double startX = x;
        final double startY = y;
        takeOff.getRide(0.0).ifPresent(this::ride);
        // back out by the channel
        x = startX;
        y = startY;
    }

    /**
     * Ride a wave to its end.
     * 
     * @param ride The ride.
     */
    private void ride(Ride ride)
    {
        double error = 0.0;
        int count = 0;
        boolean offered = false;
        while (!ride.isOver())
        {
            advance(STEP);
            if (ride.getOffer().isPresent() && !offered)
            {
                count++;
                error = ERROR * random.nextDouble();
            }
            offered = ride.getOffer().isPresent();
            ride.update(STEP, steer(ride, isTime(ride.getGauge(), error)));
        }
        rides.add(ride.getRecord().orElseThrow());
        offers.add(count);
    }

    /**
     * Hold a line ahead of the foam, going down then up the face.
     * 
     * @param ride The ride.
     * @param act If the robot presses.
     * @return The input.
     */
    private static RideInput steer(Ride ride, boolean act)
    {
        final double way = ride.getSide() == PeelSide.LEFT ? 1.0 : -1.0;
        final double breakIn = ride.getBreakIn();
        double along = 0.0;
        if (breakIn < 1.0)
        {
            along = 1.0;
        }
        else if (breakIn > 3.0)
        {
            along = -0.5;
        }
        final boolean low = (int) (ride.getTime() / LINE_SECONDS) % 2 == 0;
        final double up = (low ? 0.2 : 0.8) - ride.getHeight();
        return new RideInput(way * along, Curve.clamp(4.0 * up, -1.0, 1.0), act, false);
    }

    /**
     * Get the breaking height of the slot.
     * 
     * @return The height, in meters.
     */
    double getHeight()
    {
        return height;
    }

    /**
     * Check if the peak surfed opens, by the rules of the bank.
     * 
     * @return <code>true</code> if so, <code>false</code> if it closes out.
     */
    boolean isOpen()
    {
        return open;
    }

    /**
     * Get the ends of the take-offs.
     * 
     * @return The ends, one for each wave paddled for.
     */
    List<TakeOffState> getTakeOffs()
    {
        return takeOffs;
    }

    /**
     * Get the rides.
     * 
     * @return The rides.
     */
    List<RideRecord> getRides()
    {
        return rides;
    }

    /**
     * Get the number of manoeuvres offered in each ride.
     * 
     * @return The numbers.
     */
    List<Integer> getOffers()
    {
        return offers;
    }
}
