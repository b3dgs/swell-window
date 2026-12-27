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
package com.b3dgs.swellwindow.beach;

import java.util.Objects;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The state of the bar of one unit of a beach on a day. The player never reads it: it shows in the waves.
 * 
 * @param distance The distance of the crest from the shoreline at mean sea level, in meters.
 * @param crest The depth of the crest under mean sea level, away from the shoal and the channel, in meters.
 * @param shape The shape, from 0 for a straight bar to 1 for a well-formed shoal and a deep channel.
 * @param side The side the waves peel to, so the side of the channel.
 * @param channel The depth of the channel through the bar under mean sea level, the one of the crest at least, in
 *            meters.
 * @param shoal The distance of the shoal from the middle of the unit, in meters, positive toward the positive
 *            {@code x}.
 */
public record Bank(double distance, double crest, double shape, PeelSide side, double channel, double shoal)
{
    /**
     * Create a bank.
     * 
     * @throws IllegalArgumentException If the distance is not over zero, the crest is negative or under the bed without
     *             a bar, the shape is not from 0 to 1, the channel is over the crest, or a value is not finite.
     * @throws NullPointerException If the side is <code>null</code>.
     */
    public Bank
    {
        Check.strictlyPositive(distance, "distance");
        Objects.requireNonNull(side, "side");
        Check.finite(shoal, "shoal");
        if (Check.positive(crest, "crest") > bed(distance))
        {
            throw new IllegalArgumentException("crest is under the bed: " + crest);
        }
        if (Check.positive(shape, "shape") > 1.0)
        {
            throw new IllegalArgumentException("shape is over 1: " + shape);
        }
        if (Check.finite(channel, "channel") < crest)
        {
            throw new IllegalArgumentException("channel is over the crest: " + channel);
        }
    }

    /**
     * Get the depth of the outer bed, the one without any bar, a plane through the shoreline.
     * 
     * @param y The distance from the shoreline, in meters.
     * @return The depth under mean sea level, in meters.
     */
    static double bed(double y)
    {
        return Tuning.BEACH_OUTER_SLOPE * y;
    }

    /**
     * Get how much the channel draws the water out: what makes its rip strong and cuts its bay in the beach. It takes
     * a formed bar and a channel deeper than it.
     * 
     * @return The pull, from 0 for a straight bar to 1.
     */
    double pull()
    {
        return shape * Math.min(1.0, (channel - crest) / Tuning.RIP_CUT);
    }

    /**
     * Get this bank without its shoal and its channel: a straight bar.
     * 
     * @return The bank, at the same distance and as deep.
     */
    Bank straight()
    {
        return new Bank(distance, crest, 0.0, side, crest, shoal);
    }

    /**
     * Get the bank after a day of waves. A storm moves the bar out, deepens and straightens it, the faster the
     * stronger. A moderate swell forms the shoal and the channel and brings the bar to its built place. A calm welds
     * the bar to the beach and fills the channel. Every day the shoal drifts and the bar moves a little on its own, so
     * that no two banks stay alike.
     * 
     * @param power The mean deep-water power of the day, in kilowatts per meter.
     * @param chance The random part of the day.
     * @return The bank of the next day.
     * @throws IllegalArgumentException If the power is negative or not finite.
     */
    Bank next(double power, Chance chance)
    {
        Check.positive(power, "power");
        final double storm = Curve.clamp((power - Tuning.BANK_POWER_STORM)
                                         / (Tuning.BANK_POWER_FULL - Tuning.BANK_POWER_STORM),
                                         0.0,
                                         1.0);
        final double calm = Math.max(0.0, 1.0 - power / Tuning.BANK_POWER_CALM);
        final double build = Curve.smooth(power / Tuning.BANK_POWER_CALM - 1.0)
                             * (1.0 - Curve.smooth(2.0 * power / Tuning.BANK_POWER_STORM - 1.0));
        final double out = Tuning.BANK_STORM_RATE * storm;
        final double creep = Tuning.BANK_CREEP_RATE * build;
        final double weld = Tuning.BANK_WELD_RATE * calm;

        final double newDistance = Curve.clamp(distance
                                               + out * (Tuning.BANK_DISTANCE_MAX - distance)
                                               + creep * (Tuning.BANK_DISTANCE_BUILT - distance)
                                               + weld * (Tuning.BANK_DISTANCE_MIN - distance)
                                               + Tuning.BANK_CHANCE_DISTANCE * chance.distance(),
                                               Tuning.BANK_DISTANCE_MIN,
                                               Tuning.BANK_DISTANCE_MAX);
        final double newCrest = Curve.clamp(crest
                                            + out * (Tuning.BANK_CREST_MAX - crest)
                                            + creep * (Tuning.BANK_CREST_BUILT - crest)
                                            + weld * (Tuning.BANK_CREST_MIN - crest)
                                            + Tuning.BANK_CHANCE_CREST * chance.crest(),
                                            Tuning.BANK_CREST_MIN,
                                            Math.min(Tuning.BANK_CREST_MAX, bed(newDistance)));
        final double newShape = Curve.clamp(shape
                                            + Tuning.BANK_BUILD_RATE * build * (1.0 - shape)
                                            - (out + Tuning.BANK_FILL_RATE * calm) * shape
                                            + Tuning.BANK_CHANCE_SHAPE * chance.shape(),
                                            0.0,
                                            1.0);
        final double cut = Values.lerp(newCrest, bed(newDistance), newShape);
        final double newChannel = Values.lerp(channel, cut, Math.max(out, Tuning.BANK_CHANNEL_RATE));
        final boolean rebuilt = shape < Tuning.BANK_SIDE_SHAPE && newShape >= Tuning.BANK_SIDE_SHAPE;
        return new Bank(newDistance,
                        newCrest,
                        newShape,
                        rebuilt ? chance.side() : side,
                        Curve.clamp(newChannel, newCrest, bed(newDistance)),
                        Curve.clamp(shoal + Tuning.BANK_DRIFT * chance.drift(),
                                    -Tuning.BANK_DRIFT_MAX,
                                    Tuning.BANK_DRIFT_MAX));
    }

    /**
     * The random part of a day of a bank. The numbers are of the normal law, of standard deviation 1.
     * 
     * @param drift The move of the shoal alongshore.
     * @param distance The move of the crest across the shore.
     * @param crest The change of the depth of the crest.
     * @param shape The change of the shape.
     * @param side The side the bar takes if it rebuilds this day.
     */
    record Chance(double drift, double distance, double crest, double shape, PeelSide side)
    {
        /**
         * Draw a day.
         * 
         * @param random The stream.
         * @param side The side drawn.
         * @return The random part.
         */
        static Chance draw(RandomSource random, PeelSide side)
        {
            return new Chance(Randomness.normal(random),
                              Randomness.normal(random),
                              Randomness.normal(random),
                              Randomness.normal(random),
                              side);
        }
    }
}
