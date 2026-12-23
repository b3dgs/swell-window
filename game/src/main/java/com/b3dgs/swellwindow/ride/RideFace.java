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
package com.b3dgs.swellwindow.ride;

import com.b3dgs.swellwindow.weather.WaveFace;

/**
 * The face of a wave at a place along its crest (REQ-15), from its height, the bed under it and the wind.
 * 
 * @param height The height, in meters.
 * @param steepness How steep it is, from 0 for a flat swell to 1 where the wave is about to break.
 * @param hollow How hollow, from 0 for a soft face to 1.
 * @param quality How clean the wind leaves it, from 0 to 1, as {@link WaveFace#quality()}.
 */
public record RideFace(double height, double steepness, double hollow, double quality)
{
    // Values only.
}
