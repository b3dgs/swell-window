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
package com.b3dgs.swellwindow.settings;

/**
 * The units the player reads the measures in, and the only conversions to them. The simulation has units of its own,
 * those of the parameters here, that no choice changes. {@link ScreenTexts} writes the numbers.
 * 
 * @param wind The unit of the wind.
 * @param height The unit of the heights.
 * @param temperature The unit of the temperatures.
 */
public record Units(WindUnit wind, HeightUnit height, TemperatureUnit temperature)
{
    /** The units before the player chooses: those of the simulation. */
    public static final Units DEFAULT = new Units(WindUnit.KNOTS, HeightUnit.METERS, TemperatureUnit.CELSIUS);

    /** Kilometers per hour in a knot. */
    private static final double KNOT = 1.852;
    /** Meters in a foot. */
    private static final double FOOT = 0.3048;
    /** Degrees Fahrenheit in a degree Celsius. */
    private static final double FAHRENHEIT_STEP = 1.8;
    /** Degrees Fahrenheit where water freezes. */
    private static final double FAHRENHEIT_FREEZING = 32.0;
    /** First speed of each force of the Beaufort scale from force 1, in whole knots. */
    private static final int[] BEAUFORT =
    {
        1, 4, 7, 11, 17, 22, 28, 34, 41, 48, 56, 64
    };

    /**
     * Get the force of a wind on the Beaufort scale, whose limits are whole knots.
     * 
     * @param knots The speed, in knots, rounded to the nearest.
     * @return The force, from 0 to 12.
     */
    public static int beaufort(double knots)
    {
        final long speed = Math.round(knots);
        int force = 0;
        while (force < BEAUFORT.length && speed >= BEAUFORT[force])
        {
            force++;
        }
        return force;
    }

    /**
     * Convert the speed of a wind.
     * 
     * @param knots The speed, in knots.
     * @return The speed or the force, in the unit of the wind.
     */
    public double toWind(double knots)
    {
        return switch (wind)
        {
            case KNOTS -> knots;
            case KILOMETERS -> knots * KNOT;
            case BEAUFORT -> beaufort(knots);
        };
    }

    /**
     * Convert a height.
     * 
     * @param meters The height, in meters.
     * @return The height, in the unit of the heights.
     */
    public double toHeight(double meters)
    {
        return height == HeightUnit.FEET ? meters / FOOT : meters;
    }

    /**
     * Convert a temperature.
     * 
     * @param celsius The temperature, in degrees Celsius.
     * @return The temperature, in the unit of the temperatures.
     */
    public double toTemperature(double celsius)
    {
        return temperature == TemperatureUnit.FAHRENHEIT ? celsius * FAHRENHEIT_STEP + FAHRENHEIT_FREEZING : celsius;
    }

    /**
     * Change the unit of the wind.
     * 
     * @param unit The new unit.
     * @return The units, the others unchanged.
     */
    public Units with(WindUnit unit)
    {
        return new Units(unit, height, temperature);
    }

    /**
     * Change the unit of the heights.
     * 
     * @param unit The new unit.
     * @return The units, the others unchanged.
     */
    public Units with(HeightUnit unit)
    {
        return new Units(wind, unit, temperature);
    }

    /**
     * Change the unit of the temperatures.
     * 
     * @param unit The new unit.
     * @return The units, the others unchanged.
     */
    public Units with(TemperatureUnit unit)
    {
        return new Units(wind, height, unit);
    }
}
