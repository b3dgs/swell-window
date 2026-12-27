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
package com.b3dgs.swellwindow.waves;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.sea.Breaker;

/**
 * How the waves that are not broken move the water at a place: down in the trough before the crest, up on it, down
 * again behind it, then at rest. The water goes back toward the wave in the trough and to the shore on the crest, and
 * is at its place again once the wave has passed. Read again at each step, nothing is kept.
 */
public final class Ripple
{
    /** How the shape of a wave goes down: with it the water is at its place again after the wave. */
    private static final double SHAPE = 7.0;
    /** The deepest of that shape under the water at rest, for a crest of 1. */
    private static final double TROUGH = 32.0 / 49.0;
    /** The square of the time of the farthest place of the water, from 0 on the crest to 1 at the end of the wave. */
    private static final double FAR = 1.0 / SHAPE;
    /** The way of the water at that time. */
    private static final double FAR_WAY = Math.sqrt(FAR) * (1.0 - FAR) * (1.0 - FAR) * (1.0 - FAR);

    /** How high the water is over the sea at rest, in meters. */
    private double lift;
    /** How far the water is from its place toward the ocean, in meters. */
    private double sway;

    /**
     * Create water at rest.
     */
    public Ripple()
    {
        super();
    }

    /**
     * Have the water at rest: no wave.
     */
    public void rest()
    {
        lift = 0.0;
        sway = 0.0;
    }

    /**
     * Read the water at a place.
     * 
     * @param field The waves.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    public void look(WaveField field, double x, double y)
    {
        rest();
        final double first = field.getX(field.getFrom());
        final double index = field.getFrom() + (x - first) / (field.getX(field.getFrom() + 1) - first);
        final int column = Curve.clamp((int) index, field.getFrom(), field.getEnd() - 2);
        final double part = Curve.clamp(index - column, 0.0, 1.0);
        for (int rank = 0; rank < field.getBreakers().size(); rank++)
        {
            final Breaker breaker = field.getBreakers().get(rank);
            add(field, breaker, column, y, 1.0 - part);
            add(field, breaker, column + 1, y, part);
        }
        sway = Curve.clamp(sway, -RippleTuning.SWAY_MOST, RippleTuning.SWAY_MOST);
    }

    /**
     * Add what a wave does in a column.
     * 
     * @param field The waves.
     * @param breaker The wave.
     * @param column The column.
     * @param y The distance from the shoreline, in meters.
     * @param part The part of the column, from 0 to 1.
     */
    private void add(WaveField field, Breaker breaker, int column, double y, double part)
    {
        final double crossing = field.getTime(column, y);
        final double passed = field.getSince(breaker, column) - crossing;
        final double lasts = Math.min(RippleTuning.LONGEST,
                                      RippleTuning.PERIOD * breaker.getWave().swell().period());
        if (Math.abs(passed) < lasts)
        {
            final double height = part * getWhole(breaker, column, crossing) * breaker.getHeight(column, crossing);
            final double way = passed / lasts;
            final double left = 1.0 - way * way;
            lift += height * left * left * (1.0 - SHAPE * way * way) / (1.0 + TROUGH);
            sway -= height * RippleTuning.SWAY * way * left * left * left / FAR_WAY;
        }
    }

    /**
     * Get how much of a wave is felt at a place: none of it where it is broken.
     * 
     * @param breaker The wave.
     * @param column The column.
     * @param crossing The time the wave takes from the outer line to the place, in seconds.
     * @return The part, from 0 to 1.
     */
    private static double getWhole(Breaker breaker, int column, double crossing)
    {
        double whole = 0.0;
        if (breaker.isLine(column, crossing))
        {
            final double before = breaker.getBreakAt(column) - crossing;
            final double away = before > 0.0 ? before : crossing - breaker.getEndAt(column);
            whole = Curve.smooth(Math.min(1.0, away / RippleTuning.BREAK));
        }
        return whole;
    }

    /**
     * Get how high the water is.
     * 
     * @return The height over the sea at rest, in meters, under 0 in a trough.
     */
    public double getLift()
    {
        return lift;
    }

    /**
     * Get how far the water is from its place.
     * 
     * @return The way toward the ocean, in meters, under 0 toward the shore.
     */
    public double getSway()
    {
        return sway;
    }
}
