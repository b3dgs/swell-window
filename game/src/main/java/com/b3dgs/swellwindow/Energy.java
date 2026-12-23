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
 * The energy of the surfer (REQ-17): a tank, spent by the effort and the waves, that comes back at rest. Once empty the
 * surfer is exhausted, until the level is back to {@link Tuning#ENERGY_BACK} of the tank.
 * 
 * <p>
 * The design ends the session when the energy runs out. A session has no end yet: the run of the calendar will end it
 * where {@link #isExhausted()} becomes true. Until then the exhausted surfer goes on, weaker, and can rest.
 * </p>
 */
public final class Energy
{
    /** Name of an energy, for the messages. */
    private static final String POINTS = "points";

    /** The size of the tank. */
    private final double size;
    /** The level. */
    private double level;
    /** If the tank went empty and is not back over the threshold. */
    private boolean exhausted;

    /**
     * Create the default tank, {@link Tuning#ENERGY_TANK} filled at {@link Tuning#ENERGY_FORM}.
     */
    public Energy()
    {
        this(Tuning.ENERGY_TANK, Tuning.ENERGY_FORM);
    }

    /**
     * Create a tank.
     * 
     * @param size The size, the endurance of the surfer, in points of energy.
     * @param form The part filled at the start, the form of the surfer, from over 0 to 1.
     * @throws IllegalArgumentException If the size is not over zero, or the form out of its range.
     */
    public Energy(double size, double form)
    {
        this.size = Check.strictlyPositive(size, "size");
        if (Check.strictlyPositive(form, "form") > 1.0)
        {
            throw new IllegalArgumentException("form is over 1: " + form);
        }
        level = size * form;
    }

    /**
     * Spend energy, down to an empty tank.
     * 
     * @param points The energy, in points.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    void spend(double points)
    {
        level = Math.max(0.0, level - Check.positive(points, POINTS));
        if (level <= 0.0)
        {
            exhausted = true;
        }
    }

    /**
     * Get energy back, up to a full tank.
     * 
     * @param points The energy, in points.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    void recover(double points)
    {
        level = Math.min(size, level + Check.positive(points, POINTS));
        if (level >= Tuning.ENERGY_BACK * size)
        {
            exhausted = false;
        }
    }

    /**
     * Get the size of the tank.
     * 
     * @return The size, in points of energy.
     */
    public double getSize()
    {
        return size;
    }

    /**
     * Get the level.
     * 
     * @return The level, in points of energy, from 0 to the size.
     */
    public double getLevel()
    {
        return level;
    }

    /**
     * Get how tired the surfer is: the empty part of the tank.
     * 
     * @return The part, from 0 for a full tank to 1 for an empty one.
     */
    public double getFatigue()
    {
        return 1.0 - level / size;
    }

    /**
     * Check if the surfer is exhausted, from an empty tank until it is back to {@link Tuning#ENERGY_BACK}.
     * 
     * @return <code>true</code> if exhausted, <code>false</code> else.
     */
    public boolean isExhausted()
    {
        return exhausted;
    }
}
