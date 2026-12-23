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
package com.b3dgs.swellwindow.wind;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.light.LightTuning;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The wind the sea shows: the one of the rules, followed smoothly, and what it drags along on the water since the start
 * of the scene. Moved in the update step only.
 */
public final class WindBreeze
{
    /** Turns of a line without a head, from one along the shore to the same one again. */
    public static final int TURNS = 8;
    /** Leans of the spray, from the upper left to the upper right. */
    static final int LEANS = 5;
    /** Degrees of half a circle. */
    private static final double HALF_CIRCLE = 180.0;

    /** The part that comes from the positive {@code x}, in knots. */
    private double along;
    /** The part that comes from the ocean, in knots. */
    private double onshore;
    /** The way of the water dragged along the shore, in pixels of the beach, positive to the right. */
    private double driftX;
    /** The way of the water dragged across the shore, in pixels of the beach, positive toward the land. */
    private double driftY;
    /** Time since the start, in seconds. */
    private double clock;

    /**
     * Create a wind that has always been there.
     * 
     * @param wind The wind.
     */
    public WindBreeze(Wind wind)
    {
        super();
        along = wind.along();
        onshore = wind.onshore();
    }

    /**
     * Get the place of a value between two others.
     * 
     * @param value The value.
     * @param from The value for 0.
     * @param to The value for 1.
     * @return The part, from 0 to 1.
     */
    private static double part(double value, double from, double to)
    {
        return Curve.clamp((value - from) / (to - from), 0.0, 1.0);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param wind The wind of the rules.
     */
    public void update(double stepSeconds, Wind wind)
    {
        final double way = Math.min(1.0, stepSeconds / LightTuning.WIND_FOLLOW);
        along = Curve.mix(along, wind.along(), way);
        onshore = Curve.mix(onshore, wind.onshore(), way);
        final double pixels = LightTuning.WIND_DRIFT * Tuning.VIEW_SCALE * stepSeconds;
        driftX -= along * pixels;
        driftY += onshore * pixels;
        clock += stepSeconds;
    }

    /**
     * Get the speed.
     * 
     * @return The speed, in knots.
     */
    public double getSpeed()
    {
        return Math.sqrt(along * along + onshore * onshore);
    }

    /**
     * Get how much the wind marks the water with streaks.
     * 
     * @return The part, 0 in a calm, 1 from a strong wind on.
     */
    public double getStreaks()
    {
        return part(getSpeed(), Tuning.WIND_LIGHT, Tuning.WIND_STRONG);
    }

    /**
     * Get how much the wind raises white caps. One from the land has no room to.
     * 
     * @return The part, 0 up to a moderate wind, 1 from {@link LightTuning#CAP_FULL} on.
     */
    double getCaps()
    {
        return part(getSpeed(), Tuning.WIND_MODERATE, LightTuning.CAP_FULL) * (1.0 - getOffshore());
    }

    /**
     * Get how much the wind tears the top of the waves toward the ocean.
     * 
     * @return The part, 0 unless it comes from the land, 1 from {@link LightTuning#SPRAY_FULL} on.
     */
    double getSpray()
    {
        return part(-onshore, Tuning.WIND_LIGHT, LightTuning.SPRAY_FULL);
    }

    /**
     * Get how much the wind comes from the land.
     * 
     * @return The part, 0 from the ocean or along the shore, 1 straight from the land.
     */
    double getOffshore()
    {
        return onshore < 0.0 ? -onshore / getSpeed() : 0.0;
    }

    /**
     * Get the way the wind goes to on the right of the screen.
     * 
     * @return The part of a unit way, from -1 to 1.
     */
    public double getRight()
    {
        final double speed = getSpeed();
        return speed > 0.0 ? -along / speed : 0.0;
    }

    /**
     * Get the way the wind goes to under it on the screen, toward the land.
     * 
     * @return The part of a unit way, from -1 to 1.
     */
    public double getDown()
    {
        final double speed = getSpeed();
        return speed > 0.0 ? onshore / speed : 1.0;
    }

    /**
     * Get the turn of a line along the wind.
     * 
     * @return The turn, from 0 along the shore, to the left by steps of an eighth of half a circle.
     */
    public int getTurn()
    {
        final double angle = Math.toDegrees(StrictMath.atan2(-getDown(), getRight()));
        return Math.floorMod((int) Math.round(angle * TURNS / HALF_CIRCLE), TURNS);
    }

    /**
     * Get the direction the wind goes to.
     * 
     * @return The closest direction.
     */
    Facing getFacing()
    {
        return Facing.of(getRight(), -getDown());
    }

    /**
     * Get the white cap this wind raises.
     * 
     * @param kind The number that tells its kind, from 0 to 1.
     * @return The kind times the number of directions, more the rank of the direction the wind goes to.
     */
    int getCap(double kind)
    {
        return (int) (kind * WindSheets.CAP_KINDS) * Facing.values().length + getFacing().ordinal();
    }

    /**
     * Get the lean of the spray.
     * 
     * @return The lean, from 0 to the upper left, to 4 to the upper right, 2 straight to the ocean.
     */
    int getLean()
    {
        final double angle = Math.toDegrees(StrictMath.atan2(getRight(), -getDown()));
        final int middle = LEANS / 2;
        return Curve.clamp((int) Math.round(angle * TURNS / HALF_CIRCLE), -middle, middle) + middle;
    }

    /**
     * Get the way of the water dragged along the shore.
     * 
     * @return The way, in pixels of the beach, positive to the right.
     */
    public double getDriftX()
    {
        return driftX;
    }

    /**
     * Get the way of the water dragged across the shore.
     * 
     * @return The way, in pixels of the beach, positive toward the land.
     */
    public double getDriftY()
    {
        return driftY;
    }

    /**
     * Get the time.
     * 
     * @return The time since the start, in seconds.
     */
    double getClock()
    {
        return clock;
    }
}
