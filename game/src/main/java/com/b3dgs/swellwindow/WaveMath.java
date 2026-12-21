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
package com.b3dgs.swellwindow;

/**
 * The pure relations of the swell in deep water, and the classes of period and wind the rules use.
 */
public final class WaveMath
{
    /** Wavelength for a period of one second, in meters per square second: {@code g / (2 pi)}. */
    public static final double WAVELENGTH_FACTOR = 1.56;
    /** Power per meter of crest for a height of one meter and a period of one second, in kilowatts per meter. */
    public static final double POWER_FACTOR = 0.5;
    /** Group speed for a period of one second, in meters per square second: half of the wave speed. */
    public static final double GROUP_SPEED_FACTOR = 0.78;
    /** Degrees in a full turn. */
    private static final double TURN = 360.0;

    /**
     * Get the wavelength in deep water: {@code L0 = 1.56 * T^2}.
     * 
     * @param period The period, in seconds.
     * @return The wavelength, in meters.
     * @throws IllegalArgumentException If the period is not finite or not over zero.
     */
    public static double wavelength(double period)
    {
        checkPeriod(period);
        return WAVELENGTH_FACTOR * period * period;
    }

    /**
     * Get the power per meter of crest in deep water: {@code P = 0.5 * H0^2 * T}.
     * 
     * @param height The deep-water significant height, in meters.
     * @param period The peak period, in seconds.
     * @return The power, in kilowatts per meter.
     * @throws IllegalArgumentException If the height is negative or not finite, or the period not finite or not over
     *             zero.
     */
    public static double power(double height, double period)
    {
        Check.positive(height, "height");
        checkPeriod(period);
        return POWER_FACTOR * height * height * period;
    }

    /**
     * Get the speed the energy of a swell travels at in deep water: {@code 0.78 * T}.
     * 
     * @param period The period, in seconds.
     * @return The group speed, in meters per second.
     * @throws IllegalArgumentException If the period is not finite or not over zero.
     */
    public static double groupSpeed(double period)
    {
        checkPeriod(period);
        return GROUP_SPEED_FACTOR * period;
    }

    /**
     * Check a period.
     * 
     * @param period The period, in seconds.
     * @throws IllegalArgumentException If the period is not finite or not over zero.
     */
    private static void checkPeriod(double period)
    {
        Check.strictlyPositive(period, "period");
    }

    /**
     * Private constructor.
     */
    private WaveMath()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * The class of a swell by its period.
     */
    public enum PeriodClass
    {
        /** Wind swell, under {@link Tuning#PERIOD_MID}. */
        WIND_SWELL,
        /** Mid period, from {@link Tuning#PERIOD_MID} to under {@link Tuning#PERIOD_GROUND}. */
        MID,
        /** Ground swell, from {@link Tuning#PERIOD_GROUND}. */
        GROUND_SWELL;

        /**
         * Get the class of a period.
         * 
         * @param period The peak period, in seconds.
         * @return The class.
         * @throws IllegalArgumentException If the period is not finite or not over zero.
         */
        public static PeriodClass of(double period)
        {
            checkPeriod(period);
            final PeriodClass result;
            if (period < Tuning.PERIOD_MID)
            {
                result = WIND_SWELL;
            }
            else if (period < Tuning.PERIOD_GROUND)
            {
                result = MID;
            }
            else
            {
                result = GROUND_SWELL;
            }
            return result;
        }
    }

    /**
     * The class of a wind by its speed.
     */
    public enum WindStrength
    {
        /** Glassy, under {@link Tuning#WIND_LIGHT}. */
        GLASSY,
        /** Light, from {@link Tuning#WIND_LIGHT} to under {@link Tuning#WIND_MODERATE}. */
        LIGHT,
        /** Moderate, from {@link Tuning#WIND_MODERATE} to under {@link Tuning#WIND_STRONG}. */
        MODERATE,
        /** Strong, from {@link Tuning#WIND_STRONG}. */
        STRONG;

        /**
         * Get the class of a wind speed.
         * 
         * @param speed The wind speed, in knots.
         * @return The class.
         * @throws IllegalArgumentException If the speed is negative or not finite.
         */
        public static WindStrength of(double speed)
        {
            Check.positive(speed, "speed");
            final WindStrength result;
            if (speed < Tuning.WIND_LIGHT)
            {
                result = GLASSY;
            }
            else if (speed < Tuning.WIND_MODERATE)
            {
                result = LIGHT;
            }
            else if (speed < Tuning.WIND_STRONG)
            {
                result = MODERATE;
            }
            else
            {
                result = STRONG;
            }
            return result;
        }
    }

    /**
     * The side a wind comes from, against the beach.
     */
    public enum WindSide
    {
        /** From the ocean, under {@link Tuning#WIND_CROSS_ANGLE}. */
        ONSHORE,
        /** Along the beach, from {@link Tuning#WIND_CROSS_ANGLE} to under {@link Tuning#WIND_OFFSHORE_ANGLE}. */
        CROSS_SHORE,
        /** From the land, from {@link Tuning#WIND_OFFSHORE_ANGLE}. */
        OFFSHORE;

        /**
         * Get the side of a wind direction.
         * 
         * @param direction The direction the wind comes from, in degrees from the normal to the beach: 0 from the
         *            ocean, 180 or -180 from the land. Any number of turns is accepted.
         * @return The side, the same for a direction and its opposite sign.
         * @throws IllegalArgumentException If the direction is not finite.
         */
        public static WindSide of(double direction)
        {
            final double angle = Math.abs(StrictMath.IEEEremainder(Check.finite(direction, "direction"), TURN));
            final WindSide result;
            if (angle < Tuning.WIND_CROSS_ANGLE)
            {
                result = ONSHORE;
            }
            else if (angle < Tuning.WIND_OFFSHORE_ANGLE)
            {
                result = CROSS_SHORE;
            }
            else
            {
                result = OFFSHORE;
            }
            return result;
        }
    }
}
