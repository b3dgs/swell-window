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
 * The eight directions the player can face on the beach seen from above, counter-clockwise from the right. The names
 * are those of the view: up is toward the ocean, right is toward the positive {@code x}.
 */
public enum Facing
{
    /** Alongshore, toward the positive {@code x}. */
    RIGHT,
    /** Toward the ocean and the positive {@code x}. */
    UP_RIGHT,
    /** Toward the ocean. */
    UP,
    /** Toward the ocean and the negative {@code x}. */
    UP_LEFT,
    /** Alongshore, toward the negative {@code x}. */
    LEFT,
    /** Toward the land and the negative {@code x}. */
    DOWN_LEFT,
    /** Toward the land. */
    DOWN,
    /** Toward the land and the positive {@code x}. */
    DOWN_RIGHT;

    /** Angle between two directions, in degrees. */
    private static final double STEP = 45.0;
    /** The directions, never changed. */
    private static final Facing[] VALUES = values();

    /**
     * Get the direction closest to a vector.
     * 
     * @param x The part alongshore.
     * @param y The part across the shore, positive toward the ocean.
     * @return The direction.
     * @throws IllegalArgumentException If a part is not finite, or both are zero.
     */
    public static Facing of(double x, double y)
    {
        Check.finite(x, "x");
        Check.finite(y, "y");
        if (isZero(x, y))
        {
            throw new IllegalArgumentException("no direction");
        }
        final long turn = Math.round(StrictMath.toDegrees(StrictMath.atan2(y, x)) / STEP);
        return VALUES[Math.floorMod(turn, VALUES.length)];
    }

    /**
     * Get the next direction of a turn, by the shorter way.
     * 
     * @param target The direction the turn ends on.
     * @return The one beside this one, counter-clockwise for a half turn, or this one if it is the target.
     */
    public Facing turn(Facing target)
    {
        final int turns = Math.floorMod(target.ordinal() - ordinal(), VALUES.length);
        Facing next = this;
        if (turns > VALUES.length / 2)
        {
            next = VALUES[Math.floorMod(ordinal() - 1, VALUES.length)];
        }
        else if (turns > 0)
        {
            next = VALUES[(ordinal() + 1) % VALUES.length];
        }
        return next;
    }

    /**
     * Check if a vector has no direction.
     * 
     * @param x The part alongshore.
     * @param y The part across the shore.
     * @return <code>true</code> if both parts are zero, <code>false</code> else.
     */
    public static boolean isZero(double x, double y)
    {
        return Math.abs(x) + Math.abs(y) <= 0.0;
    }

    /**
     * Get the angle of the direction, as the engine counts them.
     * 
     * @return The angle, in degrees counter-clockwise from the right, from 0 included to 360 excluded: 90 toward the
     *         ocean.
     */
    public double getAngle()
    {
        return ordinal() * STEP;
    }
}
