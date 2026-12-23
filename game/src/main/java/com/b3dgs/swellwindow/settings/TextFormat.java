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
 * Writes the numbers of the screens, the same on every machine whatever its language.
 */
public final class TextFormat
{
    /** Base of the digits. */
    private static final double TEN = 10.0;
    /** Minutes in an hour. */
    private static final int MINUTES = 60;

    /**
     * Write a number with a fixed number of decimals, rounded to the nearest.
     * 
     * @param value The number.
     * @param decimals The number of decimals, from 0.
     * @param mark The decimal mark.
     * @return The text.
     */
    public static String fixed(double value, int decimals, String mark)
    {
        final double exponent = decimals;
        final long unit = Math.round(StrictMath.pow(TEN, exponent));
        final long rounded = Math.round(value * unit);
        final long size = Math.abs(rounded);
        final StringBuilder text = new StringBuilder();
        if (rounded < 0)
        {
            text.append('-');
        }
        text.append(size / unit);
        if (decimals > 0)
        {
            text.append(mark);
            pad(text, size % unit, decimals);
        }
        return text.toString();
    }

    /**
     * Write a time of the day, on 24 hours.
     * 
     * @param seconds The time since midnight, in seconds.
     * @return The hours and the minutes begun.
     */
    public static String clock(double seconds)
    {
        final long minutes = (long) (seconds / MINUTES);
        final StringBuilder text = new StringBuilder();
        pad(text, minutes / MINUTES, 2);
        text.append(':');
        pad(text, minutes % MINUTES, 2);
        return text.toString();
    }

    /**
     * Write a number after enough zeros.
     * 
     * @param text The text to complete.
     * @param value The number, positive.
     * @param digits The least number of digits.
     */
    private static void pad(StringBuilder text, long value, int digits)
    {
        final String number = Long.toString(value);
        for (int zero = number.length(); zero < digits; zero++)
        {
            text.append('0');
        }
        text.append(number);
    }

    /**
     * Private constructor.
     */
    private TextFormat()
    {
        throw new UnsupportedOperationException();
    }
}
