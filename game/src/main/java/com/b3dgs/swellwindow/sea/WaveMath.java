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
package com.b3dgs.swellwindow.sea;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The pure relations of the swell in deep water and at breaking, and the classes of period, wind and breaker the rules
 * use.
 */
public final class WaveMath
{
    /** Wavelength for a period of one second, in meters per square second: {@code g / (2 pi)}. */
    public static final double WAVELENGTH_FACTOR = 1.56;
    /** Power per meter of crest for a height of one meter and a period of one second, in kilowatts per meter. */
    public static final double POWER_FACTOR = 0.5;
    /** Group speed for a period of one second, in meters per square second: half of the wave speed. */
    public static final double GROUP_SPEED_FACTOR = 0.78;
    /** Acceleration of gravity, in meters per square second. */
    public static final double GRAVITY = 9.81;
    /** Factor of the breaking height of Komar and Gaughan, without unit. */
    public static final double BREAKING_FACTOR = 0.39;
    /** Exponent of the gravity in the breaking height of Komar and Gaughan. */
    public static final double BREAKING_GRAVITY_EXPONENT = 0.2;
    /** Exponent of {@code T * H0^2} in the breaking height of Komar and Gaughan. */
    public static final double BREAKING_EXPONENT = 0.4;
    /** Height of a wave over the depth of the water where it breaks, without unit. */
    public static final double BREAKING_INDEX = 0.78;
    /** Name of a height, for the messages. */
    private static final String HEIGHT = "height";
    /** Name of a depth, for the messages. */
    private static final String DEPTH = "depth";
    /** Name of a speed, for the messages. */
    private static final String SPEED = "speed";
    /** Degrees in a quarter of a turn, the largest peel angle. */
    public static final double QUARTER_TURN = 90.0;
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
        Check.positive(height, HEIGHT);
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
     * Get the height of a wave when it breaks (Komar and Gaughan): {@code Hb = 0.39 * g^0.2 * (T * H0^2)^0.4}.
     * 
     * @param height The deep-water height, in meters.
     * @param period The period, in seconds.
     * @return The breaking height, in meters.
     * @throws IllegalArgumentException If the height is negative or not finite, or the period not finite or not over
     *             zero.
     */
    public static double breakingHeight(double height, double period)
    {
        Check.positive(height, HEIGHT);
        checkPeriod(period);
        return BREAKING_FACTOR
               * StrictMath.pow(GRAVITY, BREAKING_GRAVITY_EXPONENT)
               * StrictMath.pow(period * height * height, BREAKING_EXPONENT);
    }

    /**
     * Get the depth of the water where a wave breaks: {@code Hb / 0.78}.
     * 
     * @param breakingHeight The breaking height, in meters.
     * @return The depth, in meters.
     * @throws IllegalArgumentException If the height is negative or not finite.
     */
    public static double breakingDepth(double breakingHeight)
    {
        return Check.positive(breakingHeight, "breakingHeight") / BREAKING_INDEX;
    }

    /**
     * Get the largest breaking height in a depth, the reverse of {@link #breakingDepth(double)}.
     * 
     * @param depth The depth, in meters.
     * @return The height, in meters.
     * @throws IllegalArgumentException If the depth is negative or not finite.
     */
    public static double heldHeight(double depth)
    {
        return Check.positive(depth, DEPTH) * BREAKING_INDEX;
    }

    /**
     * Get the speed of a wave in shallow water: {@code C = sqrt(g * d)}.
     * 
     * @param depth The depth of the water, in meters.
     * @return The speed, in meters per second.
     * @throws IllegalArgumentException If the depth is negative or not finite.
     */
    public static double shallowSpeed(double depth)
    {
        return StrictMath.sqrt(GRAVITY * Check.positive(depth, DEPTH));
    }

    /**
     * Get the surf similarity (Iribarren) number: {@code xi = tan(beta) / sqrt(H0 / L0)}.
     * 
     * @param slope The local slope of the sea bed, {@code tan(beta)}, without unit.
     * @param height The deep-water height, in meters.
     * @param period The period, in seconds.
     * @return The number, without unit.
     * @throws IllegalArgumentException If the slope is negative, the height or the period not over zero, or a value not
     *             finite.
     */
    public static double iribarren(double slope, double height, double period)
    {
        Check.positive(slope, "slope");
        Check.strictlyPositive(height, HEIGHT);
        return slope / StrictMath.sqrt(height / wavelength(period));
    }

    /**
     * Get the speed at which the breaking point runs along the crest: {@code Vp = C / sin(alpha)}.
     * 
     * @param speed The speed of the wave, in meters per second.
     * @param angle The peel angle between the crest and the contour of the bank, in degrees, over 0 and up to 90.
     * @return The peel speed, in meters per second.
     * @throws IllegalArgumentException If the speed is negative or not finite, or the angle out of its range.
     */
    public static double peelSpeed(double speed, double angle)
    {
        Check.positive(speed, SPEED);
        if (Check.strictlyPositive(angle, "angle") > QUARTER_TURN)
        {
            throw new IllegalArgumentException("angle is over a quarter of a turn: " + angle);
        }
        return speed / StrictMath.sin(StrictMath.toRadians(angle));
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
            Check.positive(speed, SPEED);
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

    /**
     * The way a wave breaks, by its surf similarity number.
     */
    public enum BreakerType
    {
        /** Soft and slow, under {@link Tuning#BREAKER_PLUNGING}. */
        SPILLING,
        /** Hollow and powerful, from {@link Tuning#BREAKER_PLUNGING} to {@link Tuning#BREAKER_SURGING}. */
        PLUNGING,
        /** Surging or collapsing, over {@link Tuning#BREAKER_SURGING}: no face to ride. */
        SURGING;

        /**
         * Get the type of a surf similarity number.
         * 
         * @param number The number, from {@link WaveMath#iribarren(double, double, double)}.
         * @return The type.
         * @throws IllegalArgumentException If the number is negative or not finite.
         */
        public static BreakerType of(double number)
        {
            Check.positive(number, "number");
            final BreakerType result;
            if (number < Tuning.BREAKER_PLUNGING)
            {
                result = SPILLING;
            }
            else if (number <= Tuning.BREAKER_SURGING)
            {
                result = PLUNGING;
            }
            else
            {
                result = SURGING;
            }
            return result;
        }
    }
}
