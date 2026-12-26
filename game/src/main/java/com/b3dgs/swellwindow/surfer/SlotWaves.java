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

import java.util.Optional;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.lineup.RidePeel;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.paddle.RideFoam;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The waves of a slot, by its clock: those on their way, that are drawn, and the broken ones a surfer meets. Both
 * follow the same tide and the same wind, taken at the same steps, so that the foam drawn is the one that takes the
 * surfer.
 */
public final class SlotWaves
{
    /** Time from a place looked at ahead of a surfer to the next one, in seconds. */
    private static final double AHEAD_STEP = 0.25;

    /** The seed of the game. */
    private final long seed;
    /** The weather of the game. */
    private final Weather weather;
    /** The waves on their way. */
    private final WaveField field;
    /** What makes them peel. */
    private final RidePeel peel = new RidePeel();
    /** The beach of the day. */
    private Beach beach;
    /** The slot. */
    private Slot slot;
    /** The conditions of the slot. */
    private Conditions conditions;
    /** The time of the {@link Calendar} at the start of the slot, in seconds. */
    private double start;
    /** The breaking height of the slot, in meters. */
    private double breakingHeight;
    /** The waves of the slot. */
    private WaveSets sets;
    /** The broken waves. */
    private PaddleWaves broken;
    /** Played time since the start of the slot, in seconds. */
    private double played;
    /** Played time of the last look at the wind, in seconds. */
    private double windTime;
    /** The factor of the breaking depth with the wind. */
    private double depthFactor;
    /** The level the waves on their way follow, in meters. */
    private double level;

    /**
     * Create without waves.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param length The length of the beach, in meters.
     */
    private SlotWaves(long seed, Weather weather, double length)
    {
        super();
        this.seed = seed;
        this.weather = weather;
        field = WaveField.of(length);
    }

    /**
     * Create without waves over a whole beach.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param length The length of the beach, in meters.
     * @return The waves, to give a slot.
     */
    public static SlotWaves of(long seed, Weather weather, double length)
    {
        return new SlotWaves(seed, weather, length);
    }

    /**
     * Take the waves of a slot at its start, those that came before it in the water.
     * 
     * @param newBeach The beach of the day.
     * @param day The day index, from 0.
     * @param newSlot The slot.
     */
    public void enter(Beach newBeach, int day, Slot newSlot)
    {
        beach = newBeach;
        slot = newSlot;
        conditions = weather.at(day, slot);
        final Swell swell = conditions.primary();
        breakingHeight = WaveMath.breakingHeight(swell.height(), swell.period());
        start = Calendar.time(day, slot);
        sets = WaveSets.of(seed, weather, day, slot);
        played = 0.0;
        lookAtWind();
        level = Tide.level(getTideDate());
        field.enter(beach, sets, conditions, level, depthFactor);
        peel.follow(field, conditions.wind());
        broken = new RideFoam(field, conditions.wind());
    }

    /**
     * Go on with the clock alone.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void advance(double stepSeconds)
    {
        played += stepSeconds;
    }

    /**
     * Follow the tide and the wind at the time of the clock, then bring the waves to it.
     */
    public void follow()
    {
        final double current = Tide.level(getTideDate());
        if (played - windTime >= Tuning.VIEW_WIND_SECONDS)
        {
            lookAtWind();
        }
        if (Math.abs(current - level) >= Tuning.VIEW_WAVE_TIDE_STEP
            || Math.abs(depthFactor - field.getDepthFactor()) >= Tuning.VIEW_WAVE_WIND_STEP)
        {
            level = current;
            field.settle(level, depthFactor);
        }
        field.advance(played);
        // the foam drawn, the one heard, the one met and the one ridden are the same
        peel.follow(field, conditions.wind());
    }

    /**
     * Follow the waves around a surfer: a long coast has waves only on the banks around it.
     * 
     * @param x The place of the surfer alongshore, in meters.
     */
    public void watch(double x)
    {
        field.watch(x);
        peel.follow(field, conditions.wind());
    }

    /**
     * Take how early the waves break with the wind.
     */
    private void lookAtWind()
    {
        windTime = played;
        depthFactor = WaveFace.of(weather.wind(getDate())).depthFactor();
    }

    /**
     * Check if a place is beyond the line where the waves of the slot break: the lineup.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return <code>true</code> if beyond it.
     */
    public boolean isOutside(double x, double y)
    {
        return !conditions.isFlat() && y > getBreakLine(x);
    }

    /**
     * Check if the waves break beyond the farthest place a surfer goes to, from there.
     * 
     * @param x The place of the surfer alongshore, in meters.
     * @param y Its distance from the shoreline, in meters.
     * @return <code>true</code> if it is as far as it can go, and still inside.
     */
    boolean isTooFar(double x, double y)
    {
        return !conditions.isFlat() && y >= Math.min(getBreakLine(x), SeaTuning.SEA_LIMIT) && !isOutside(x, y);
    }

    /**
     * Get the line where the waves of the slot break by the depth.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    public double getBreakLine(double x)
    {
        final double depth = WaveMath.breakingDepth(breakingHeight) * depthFactor;
        return beach.breakLine(x, depth, level);
    }

    /**
     * Get the time of the slot: as fast as the clock in a set, {@link Tuning#CALENDAR_COMPRESSION} times faster in a
     * lull.
     * 
     * @return The time since its start, in seconds.
     */
    public double getSessionTime()
    {
        return sets.sessionTime(played);
    }

    /**
     * Get the simulated time.
     * 
     * @return The time of the {@link Calendar}, in seconds.
     */
    public double getDate()
    {
        return start + getSessionTime();
    }

    /**
     * Get the time that gives the tide: the simulated one, unless another tide was chosen for the session.
     * 
     * @return The time of the {@link Calendar}, in seconds.
     */
    public double getTideDate()
    {
        return getDate() + weather.getTideShift();
    }

    /**
     * Get the played time since the start of the slot, the one the waves come at.
     * 
     * @return The time, in seconds.
     */
    public double getPlayed()
    {
        return played;
    }

    /**
     * Get the slot.
     * 
     * @return The slot.
     */
    public Slot getSlot()
    {
        return slot;
    }

    /**
     * Get the start of the slot.
     * 
     * @return The time of the {@link Calendar}, in seconds.
     */
    public double getStart()
    {
        return start;
    }

    /**
     * Get the conditions of the slot.
     * 
     * @return The conditions.
     */
    public Conditions getConditions()
    {
        return conditions;
    }

    /**
     * Get the breaking height of the slot.
     * 
     * @return The height, in meters.
     */
    public double getBreakingHeight()
    {
        return breakingHeight;
    }

    /**
     * Get the waves on their way.
     * 
     * @return The waves, to read only.
     */
    public WaveField getField()
    {
        return field;
    }

    /**
     * Get the broken waves a surfer meets.
     * 
     * @return The waves.
     */
    public PaddleWaves getBroken()
    {
        return broken;
    }

    /**
     * Get the broken wave a surfer meets soon if it goes on as it does.
     * 
     * @param surfer The surfer.
     * @param seconds How long to look ahead, in seconds.
     * @return The wave, empty if none.
     */
    public Optional<PaddleWave> getAhead(Surfer surfer, double seconds)
    {
        final double angle = StrictMath.toRadians(surfer.getFacing().getAngle());
        final double along = surfer.getSpeed() * StrictMath.cos(angle);
        final double out = surfer.getSpeed() * StrictMath.sin(angle);
        Optional<PaddleWave> ahead = Optional.empty();
        for (double delay = AHEAD_STEP; delay <= seconds && ahead.isEmpty(); delay += AHEAD_STEP)
        {
            final double time = played + delay;
            ahead = broken.next(surfer.getX() + along * delay, surfer.getY() + out * delay, played)
                          .filter(wave -> wave.arrival() <= time);
        }
        return ahead;
    }
}
