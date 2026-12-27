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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * A broken wave that comes to a place.
 * 
 * @param crossing The time the wave crossed the outer line, as {@link Wave#played()}: it tells a wave from the others,
 *            and grows from one to the next.
 * @param arrival The time its front reaches the place, in seconds as played.
 * @param height Its height there, in meters.
 * @param period Its period, in seconds.
 * @param speed The speed of its front there, toward the shore, in meters per second.
 */
public record PaddleWave(double crossing, double arrival, double height, double period, double speed)
{
    /**
     * Create a wave.
     * 
     * @throws IllegalArgumentException If a value is not finite, the height negative, or the period or the speed not
     *             over zero.
     */
    public PaddleWave
    {
        Check.finite(crossing, "crossing");
        Check.finite(arrival, "arrival");
        Check.positive(height, "height");
        Check.strictlyPositive(period, "period");
        Check.strictlyPositive(speed, "speed");
    }

    /**
     * Check if this is the same wave at another place.
     * 
     * @param other The other one.
     * @return <code>true</code> if the same.
     */
    public boolean isSame(PaddleWave other)
    {
        return Double.compare(crossing, other.crossing) == 0;
    }

    /**
     * Get how strong the wave is for what it does to the surfer.
     * 
     * @return The strength, from 0 for no height to 1 from {@link Tuning#PASS_HEIGHT_FULL} on.
     */
    public double strength()
    {
        return Math.min(1.0, height / Tuning.PASS_HEIGHT_FULL);
    }

    /**
     * Get the difficulty of its pass, from its height, its power and the fatigue.
     * 
     * @param fatigue How tired the surfer is, from 0 to 1, as {@link Energy#getFatigue()}.
     * @param factor The factor of the part of the wave, 1 for none: what the board, the gear and the level change.
     * @return The difficulty, from 0 to 1.
     * @throws IllegalArgumentException If a value is negative or not finite.
     */
    public double difficulty(double fatigue, double factor)
    {
        final double power = Math.min(1.0, WaveMath.power(height, period) / Tuning.PASS_POWER_FULL);
        final double wave = Values.lerp(strength(), power, Tuning.PASS_POWER_PART);
        return Math.min(1.0,
                        Check.positive(factor, "factor") * wave
                             + Tuning.PASS_FATIGUE * Check.positive(fatigue, "fatigue"));
    }

    /**
     * Check if the wave is too strong for a duck dive, so that the board has to be thrown away.
     * 
     * @param fatigue How tired the surfer is, from 0 to 1, as {@link Energy#getFatigue()}.
     * @param factor The factor of the effort of the dive, 1 for a shortboard: a board that floats more dives under
     *            smaller waves only.
     * @return <code>true</code> if too strong, <code>false</code> if it can be dived.
     */
    public boolean isTooStrong(double fatigue, double factor)
    {
        final double highest = Values.lerp(Tuning.PASS_DIVE_HEIGHT, Tuning.PASS_DIVE_HEIGHT_TIRED, fatigue);
        return height >= highest * (1.0 - Tuning.PASS_DIVE_BOARD * Math.max(0.0, factor - 1.0));
    }

    /**
     * Get the energy a tumble in the wave costs: little in a small wave, and much more as it grows.
     * 
     * @return The energy, in points.
     */
    public double tumbleEnergy()
    {
        return Values.lerp(EnergyTuning.ENERGY_TUMBLE_MIN,
                           EnergyTuning.ENERGY_TUMBLE_MAX,
                           StrictMath.pow(strength(), EnergyTuning.ENERGY_TUMBLE_POWER));
    }

    /**
     * Get the time a tumble in the wave lasts.
     * 
     * @return The time, in seconds.
     */
    public double tumbleSeconds()
    {
        return Values.lerp(Tuning.PASS_TUMBLE_SECONDS_MIN, Tuning.PASS_TUMBLE_SECONDS_MAX, strength());
    }
}
