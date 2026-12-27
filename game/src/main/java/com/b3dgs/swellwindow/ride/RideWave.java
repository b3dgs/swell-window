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

import java.util.Optional;
import java.util.function.IntToDoubleFunction;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * A wave of the {@link WaveField} read at any place along its crest, for the surfer that waits for it, paddles for it
 * and rides it. It holds no state of its own: it follows the field.
 */
public final class RideWave
{
    /** Longest way of a foam looked at, in meters. */
    private static final double FOAM_WAY = 40.0;

    /** The waves. */
    private final WaveField field;
    /** The wave. */
    private final Breaker breaker;
    /** What the wind does to its face. */
    private final WaveFace wind;

    /**
     * Create the reading of a wave.
     * 
     * @param field The waves.
     * @param breaker The wave, one of the field.
     * @param wind The local wind.
     */
    public RideWave(WaveField field, Breaker breaker, Wind wind)
    {
        this.field = field;
        this.breaker = breaker;
        this.wind = WaveFace.of(wind);
    }

    /**
     * Read a value of the columns at a place, between the middles of the two closest ones.
     * 
     * @param x The place alongshore, in meters.
     * @param value The value of a column.
     * @return The value.
     */
    private double read(double x, IntToDoubleFunction value)
    {
        final double first = field.getX(0);
        final double index = Curve.clamp((x - first) / (field.getX(1) - first), 0.0, field.getColumns() - 1.0);
        final int low = Math.min((int) index, field.getColumns() - 2);
        return Values.lerp(value.applyAsDouble(low), value.applyAsDouble(low + 1), index - low);
    }

    /**
     * Get the wave of the field, to draw it.
     * 
     * @return The wave.
     */
    public Breaker getBreaker()
    {
        return breaker;
    }

    /**
     * Get what the wind does to the face.
     * 
     * @return The face.
     */
    WaveFace getWind()
    {
        return wind;
    }

    /**
     * Get the height of the wave where it breaks.
     * 
     * @return The height, in meters.
     */
    public double getHeight()
    {
        return breaker.getWave().height();
    }

    /**
     * Get the place of the crest.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    public double getFront(double x)
    {
        return read(x, column -> field.getPlace(column, field.getSince(breaker, column)));
    }

    /**
     * Get the time left before the crest comes to a place.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The time, in seconds, negative once it passed.
     */
    public double getArrival(double x, double y)
    {
        return read(x, column -> field.getTime(column, y) - field.getSince(breaker, column));
    }

    /**
     * Get the time left before the wave breaks.
     * 
     * @param x The place alongshore, in meters.
     * @return The time, in seconds, negative once broken.
     */
    public double getBreakIn(double x)
    {
        return read(x, column -> breaker.getBreakAt(column) - field.getSince(breaker, column));
    }

    /**
     * Get the place of the crest some time before it breaks.
     * 
     * @param x The place alongshore, in meters.
     * @param seconds The time before it breaks, in seconds, 0 for the line where the wave starts to break.
     * @return The distance from the shoreline, in meters.
     */
    public double getBreakPlace(double x, double seconds)
    {
        return read(x, column -> field.getPlace(column, breaker.getBreakAt(column) - seconds));
    }

    /**
     * Check if the wave is broken.
     * 
     * @param x The place alongshore, in meters.
     * @return <code>true</code> if broken, <code>false</code> else.
     */
    public boolean isBroken(double x)
    {
        return getBreakIn(x) <= 0.0;
    }

    /**
     * Check if the wave is foam: broken, and not gone yet in deeper water nor at the shore.
     * 
     * @param x The place alongshore, in meters.
     * @return <code>true</code> if so.
     */
    public boolean isFoam(double x)
    {
        return isBroken(x) && read(x, column -> breaker.getEndAt(column) - field.getSince(breaker, column)) > 0.0;
    }

    /**
     * Get the time the foam of the wave can be ridden from a place it comes to: it ends in deeper water, or where the
     * shore is near.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The time, in seconds, negative if its foam ends before.
     */
    public double getFoamSeconds(double x, double y)
    {
        double shore = y;
        while (y - shore < FOAM_WAY && getDepth(x, shore) >= RideTuning.RIDE_WATER_MIN)
        {
            shore -= Profile.TRAVEL_STEP;
        }
        final double last = shore;
        return read(x,
                    column -> Math.min(breaker.getEndAt(column), field.getTime(column, last))
                              - field.getTime(column, y));
    }

    /**
     * Get the height of the wave as it is now: the foam loses some on its way.
     * 
     * @param x The place alongshore, in meters.
     * @return The height, in meters.
     */
    public double getPresentHeight(double x)
    {
        return read(x, column -> breaker.getHeight(column, field.getSince(breaker, column)));
    }

    /**
     * Get the depth of the water.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The depth, in meters, negative on the dry sand.
     */
    double getDepth(double x, double y)
    {
        return field.getBeach().depth(x, y) + field.getLevel();
    }

    /**
     * Get the speed of the wave toward the shore.
     * 
     * @param x The place alongshore, in meters.
     * @return The speed, in meters per second.
     */
    public double getSpeed(double x)
    {
        return WaveMath.shallowSpeed(Math.max(RideTuning.RIDE_WATER_MIN, getDepth(x, getFront(x))));
    }

    /**
     * Get how steep the water under it makes the wave.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance of the crest from the shoreline, in meters.
     * @return The steepness, from 0 in deep water to 1 where the wave breaks.
     */
    public double getSteepness(double x, double y)
    {
        final double breaking = WaveMath.breakingDepth(getHeight()) * field.getDepthFactor();
        return breaking / Math.max(breaking, getDepth(x, y));
    }

    /**
     * Get the face at a place along the crest: the steepest in the pocket beside the foam, flatter on the shoulder.
     * 
     * @param x The place alongshore, in meters.
     * @return The face.
     */
    public RideFace getFace(double x)
    {
        final double away = Curve.clamp(getBreakIn(x) / RideTuning.RIDE_SHOULDER_SECONDS, 0.0, 1.0);
        final double depth = WaveMath.breakingDepth(getHeight()) * field.getDepthFactor();
        final Beach beach = field.getBeach();
        final Swell swell = breaker.getWave().swell();
        // the bed where the wave breaks by its depth alone, not the one behind the bar
        final double slope = Math.abs(beach.slope(x, beach.breakLine(x, depth, field.getLevel())));
        final double number = WaveMath.iribarren(slope, swell.height(), swell.period());
        final double hollow = Curve.smooth((number - RideTuning.RIDE_HOLLOW_MIN)
                                           / (RideTuning.RIDE_HOLLOW_FULL - RideTuning.RIDE_HOLLOW_MIN));
        return new RideFace(getPresentHeight(x),
                            getSteepness(x, getFront(x)) * Values.lerp(1.0, RideTuning.RIDE_SHOULDER_STEEP, away),
                            hollow * wind.quality(),
                            wind.quality());
    }

    /**
     * Get the way across the shore from the bottom of the face to the lip.
     * 
     * @return The way, in meters, larger than true for the view.
     */
    public double getFaceLength()
    {
        return Math.min(RideTuning.RIDE_FACE_LENGTH_MAX, RideTuning.RIDE_FACE_LENGTH * getHeight());
    }

    /**
     * Get the wave as it will come broken to a place.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The broken wave, empty if it is not broken when it comes there.
     */
    public Optional<PaddleWave> getBroken(double x, double y)
    {
        final double at = read(x, column -> field.getTime(column, y));
        Optional<PaddleWave> broken = Optional.empty();
        if (at >= read(x, breaker::getBreakAt) && at < read(x, breaker::getEndAt))
        {
            final double next = read(x, column -> field.getTime(column, y - Profile.TRAVEL_STEP));
            broken = Optional.of(new PaddleWave(breaker.getWave().played(),
                                                field.getPlayed() + getArrival(x, y),
                                                read(x, column -> breaker.getHeight(column, at)),
                                                breaker.getWave().swell().period(),
                                                Profile.TRAVEL_STEP / (next - at)));
        }
        return broken;
    }

    /**
     * Get the foam of the wave as the surfer that falls in it where it breaks meets it, for what a failed pass already
     * does.
     * 
     * @param x The place alongshore, in meters.
     * @return The broken wave, its front on the surfer now.
     */
    public PaddleWave toFoam(double x)
    {
        return toFoam(x, getHeight());
    }

    /**
     * Get the foam of the wave as the surfer that falls in it meets it.
     * 
     * @param x The place alongshore, in meters.
     * @param height The height of the foam, in meters.
     * @return The broken wave, its front on the surfer now.
     */
    public PaddleWave toFoam(double x, double height)
    {
        return new PaddleWave(breaker.getWave().played(),
                              field.getPlayed(),
                              height,
                              breaker.getWave().swell().period(),
                              getSpeed(x));
    }
}
