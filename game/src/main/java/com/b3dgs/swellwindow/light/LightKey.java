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
package com.b3dgs.swellwindow.light;

import java.util.List;

/**
 * A light at an hour of the day.
 * 
 * @param hour The hour, from midnight.
 * @param tone The light.
 */
record LightKey(double hour, LightTone tone)
{
    /**
     * Get the light of an hour.
     * 
     * @param hour The hour, from midnight.
     * @return The light between those of {@link LightTuning#HOURS}.
     */
    static LightTone at(double hour)
    {
        final List<LightKey> keys = LightTuning.HOURS;
        int next = 0;
        while (next < keys.size() && keys.get(next).hour <= hour)
        {
            next++;
        }
        final LightTone tone;
        if (next == 0)
        {
            tone = keys.get(0).tone;
        }
        else if (next == keys.size())
        {
            tone = keys.get(next - 1).tone;
        }
        else
        {
            final LightKey from = keys.get(next - 1);
            final LightKey to = keys.get(next);
            tone = from.tone.mix(to.tone, (hour - from.hour) / (to.hour - from.hour));
        }
        return tone;
    }
}
