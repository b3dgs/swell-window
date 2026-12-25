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
package com.b3dgs.swellwindow.career;

import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.weather.SkyKind;

/**
 * What the player sets in a {@link QuickSession}: a choice among a few values, each with its rank from 0.
 */
public enum QuickSetting
{
    /** The slot of the day: a {@link Slot}. */
    SLOT(0.0, 1.0, Slot.values().length),
    /** The sky: a {@link SkyKind}. */
    SKY(0.0, 1.0, SkyKind.values().length),
    /** The tide in the middle of the slot, in quarters of a tide since the high water. */
    TIDE(0.0, 1.0, QuickTuning.TIDE_COUNT),
    /** The water temperature, in degrees Celsius. */
    WATER(QuickTuning.WATER_MIN, QuickTuning.WATER_STEP, QuickTuning.WATER_COUNT),
    /** The board: a {@link Board}. */
    BOARD(0.0, 1.0, Board.values().length),
    /** The technical level of the surfer, from 0 to 1. */
    LEVEL(Tuning.CAREER_LEVEL, QuickTuning.LEVEL_STEP, QuickTuning.LEVEL_COUNT),
    /** The height of the swell, in meters. */
    SWELL_HEIGHT(QuickTuning.HEIGHT_MIN, QuickTuning.HEIGHT_STEP, QuickTuning.HEIGHT_COUNT),
    /** The period of the swell, in seconds. */
    SWELL_PERIOD(QuickTuning.PERIOD_MIN, QuickTuning.PERIOD_STEP, QuickTuning.PERIOD_COUNT),
    /** The direction the swell comes from, in degrees from the normal to the beach. */
    SWELL_DIRECTION(QuickTuning.DIRECTION_MIN, QuickTuning.DIRECTION_STEP, QuickTuning.DIRECTION_COUNT),
    /** The strength of the wind, in knots. */
    WIND_SPEED(0.0, QuickTuning.WIND_STEP, QuickTuning.WIND_COUNT),
    /** The direction the wind comes from, in degrees from the normal to the beach. */
    WIND_DIRECTION(0.0, QuickTuning.WIND_DIRECTION_STEP, QuickTuning.WIND_DIRECTION_COUNT);

    /** The first value. */
    private final double first;
    /** From a value to the next. */
    private final double step;
    /** The number of values. */
    private final int count;

    /**
     * Create a setting.
     * 
     * @param first The first value.
     * @param step From a value to the next.
     * @param count The number of values.
     */
    QuickSetting(double first, double step, int count)
    {
        this.first = first;
        this.step = step;
        this.count = count;
    }

    /**
     * Get the number of values.
     * 
     * @return The number.
     */
    public int getCount()
    {
        return count;
    }

    /**
     * Get a value.
     * 
     * @param rank Its rank, from 0.
     * @return The value, or the rank again for what is not a measure.
     */
    double getValue(int rank)
    {
        return first + rank * step;
    }

    /**
     * Get the rank of the value the nearest to another.
     * 
     * @param value The other value, within the values.
     * @return The rank.
     */
    int getRank(double value)
    {
        return Math.floorMod((int) Math.round((value - first) / step), count);
    }
}
