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
package com.b3dgs.swellwindow.body;

import com.b3dgs.swellwindow.common.Check;

/**
 * One of the two energies of the surfer (REQ-17): a level, spent and got back, under a mark, its highest value of the
 * moment. The mark only goes down, with the time and with what is spent, and nothing fills the tank over it.
 */
public final class EnergyTank
{
    /** Name of an energy, for the messages. */
    private static final String POINTS = "points";

    /** The size. */
    private final double size;
    /** The lowest mark. */
    private final double floor;
    /** The part of the mark from which it can be used again once empty. */
    private final double back;
    /** The highest value of the moment. */
    private double mark;
    /** The level. */
    private double level;
    /** If it went empty and is not back yet. */
    private boolean empty;

    /**
     * Create a tank, filled up to its mark.
     * 
     * @param size The size, in points.
     * @param form The first mark as a part of the size, from over 0 to 1.
     * @param floor The lowest mark as a part of the size, from 0 to 1. A lower form is brought up to it.
     * @param back The part of the mark from which it can be used again once empty, from 0 to 1.
     * @throws IllegalArgumentException If the size is not over zero, or the form out of its range.
     */
    EnergyTank(double size, double form, double floor, double back)
    {
        super();
        this.size = Check.strictlyPositive(size, "size");
        if (Check.strictlyPositive(form, "form") > 1.0)
        {
            throw new IllegalArgumentException("form is over 1: " + form);
        }
        this.floor = floor * size;
        this.back = back;
        mark = Math.max(this.floor, form * size);
        level = mark;
    }

    /**
     * Spend, down to an empty tank. The mark goes down with it.
     * 
     * @param points The energy, in points.
     * @param wear The points the mark loses for each point spent.
     * @throws IllegalArgumentException If a value is negative or not finite.
     */
    void spend(double points, double wear)
    {
        final double spent = Math.min(level, Check.positive(points, POINTS));
        level -= spent;
        if (level <= 0.0)
        {
            empty = true;
        }
        wear(spent * Check.positive(wear, "wear"));
    }

    /**
     * Lower the mark, down to its lowest value, and the level with it.
     * 
     * @param points The energy, in points.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    public void wear(double points)
    {
        mark = Math.max(floor, mark - Check.positive(points, POINTS));
        level = Math.min(mark, level);
    }

    /**
     * Get some back, up to the mark.
     * 
     * @param points The energy, in points.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    public void recover(double points)
    {
        level = Math.min(mark, level + Check.positive(points, POINTS));
        if (level > 0.0 && level >= back * mark)
        {
            empty = false;
        }
    }

    /**
     * Get the size of the tank.
     * 
     * @return The size, in points.
     */
    public double getSize()
    {
        return size;
    }

    /**
     * Get the highest value of the moment.
     * 
     * @return The mark, in points, from 0 to the size, that never goes up.
     */
    public double getMark()
    {
        return mark;
    }

    /**
     * Get the level.
     * 
     * @return The level, in points, from 0 to the mark.
     */
    public double getLevel()
    {
        return level;
    }

    /**
     * Check if there is nothing to use, from an empty tank until a part of the mark is back.
     * 
     * @return <code>true</code> if so, <code>false</code> else.
     */
    public boolean isEmpty()
    {
        return empty;
    }
}
