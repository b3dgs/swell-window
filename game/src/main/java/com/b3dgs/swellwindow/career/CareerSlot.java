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

import java.util.Comparator;

import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.forecast.Forecast;

/**
 * A slot of a day of the calendar, as it is shown today.
 * 
 * @param forecast The forecast made today, the true conditions for today.
 * @param past <code>true</code> if the slot is past, never on a day ahead.
 * @param allowed <code>true</code> if a session can start in the slot now, never on a day ahead.
 * @param tooBig <code>true</code> if its waves are told to break farther out than the surfer can go.
 */
public record CareerSlot(Forecast forecast, boolean past, boolean allowed, boolean tooBig)
{
    /**
     * Get the slot.
     * 
     * @return The slot.
     */
    public Slot slot()
    {
        return forecast.slot();
    }

    /**
     * Compare two slots by what is told of them: one with waves out of reach comes before any other, then the rating
     * as it is shown, then the lighter wind, then the first of the day.
     * 
     * @return The order, the best slot last.
     */
    static Comparator<CareerSlot> byWorth()
    {
        return Comparator.comparing(CareerSlot::tooBig, Comparator.reverseOrder())
                         .thenComparingInt(slot -> slot.forecast().getPips())
                         .thenComparing(slot -> Double.valueOf(slot.forecast().wind().speed()),
                                        Comparator.reverseOrder())
                         .thenComparing(CareerSlot::slot, Comparator.reverseOrder());
    }
}
