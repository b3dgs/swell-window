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
package com.b3dgs.swellwindow.common;

/**
 * Checks of the arguments of the simulation.
 */
public final class Check
{
    /**
     * Check that a value is a finite number.
     * 
     * @param value The value.
     * @param name The name of the value, for the message.
     * @return The value.
     * @throws IllegalArgumentException If the value is infinite or not a number.
     */
    public static double finite(double value, String name)
    {
        if (!Double.isFinite(value))
        {
            throw new IllegalArgumentException(name + " is not finite: " + value);
        }
        return value;
    }

    /**
     * Check that a value is a finite number, zero or more.
     * 
     * @param value The value.
     * @param name The name of the value, for the message.
     * @return The value.
     * @throws IllegalArgumentException If the value is negative, infinite or not a number.
     */
    public static double positive(double value, String name)
    {
        if (finite(value, name) < 0.0)
        {
            throw new IllegalArgumentException(name + " is negative: " + value);
        }
        return value;
    }

    /**
     * Check that a value is a finite number over zero.
     * 
     * @param value The value.
     * @param name The name of the value, for the message.
     * @return The value.
     * @throws IllegalArgumentException If the value is zero, negative, infinite or not a number.
     */
    public static double strictlyPositive(double value, String name)
    {
        if (finite(value, name) <= 0.0)
        {
            throw new IllegalArgumentException(name + " is not over zero: " + value);
        }
        return value;
    }

    /**
     * Check that a value is a part of a whole.
     * 
     * @param value The value.
     * @param name The name of the value, for the message.
     * @return The value.
     * @throws IllegalArgumentException If the value is not from 0 to 1.
     */
    public static double part(double value, String name)
    {
        if (positive(value, name) > 1.0)
        {
            throw new IllegalArgumentException(name + " is over 1: " + value);
        }
        return value;
    }

    /**
     * Check that an integer is in a range.
     * 
     * @param value The value.
     * @param min The lowest value, included.
     * @param max The highest value, included.
     * @param name The name of the value, for the message.
     * @return The value.
     * @throws IllegalArgumentException If the value is out of the range.
     */
    public static int range(int value, int min, int max, String name)
    {
        if (value < min || value > max)
        {
            throw new IllegalArgumentException(name + " is not from " + min + " to " + max + ": " + value);
        }
        return value;
    }

    /**
     * Private constructor.
     */
    private Check()
    {
        throw new UnsupportedOperationException();
    }
}
