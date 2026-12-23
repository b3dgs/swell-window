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
package com.b3dgs.swellwindow.surfer;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.weather.Conditions;

/**
 * The water of a beach at a time, for the {@link Surfer}.
 * 
 * @param beach The beach of the day.
 * @param time The time of the {@link Calendar}, in seconds, which gives the tide.
 * @param conditions The conditions of the current: those of the time, or of its slot.
 */
public record SurferSea(Beach beach, double time, Conditions conditions) implements SurferWater
{
    @Override
    public double depth(double x, double y)
    {
        return beach.depth(x, y) + Tide.level(time);
    }

    @Override
    public Current current(double x, double y)
    {
        return beach.current(x, y, time, conditions);
    }
}
