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
package com.b3dgs.swellwindow.lookout;

import com.b3dgs.swellwindow.air.AirScene;
import com.b3dgs.swellwindow.life.Life;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * The session the lookout shows, that it only reads.
 * 
 * @param waves The waves of the slot and its clock.
 * @param surfer The player.
 * @param others The other surfers.
 * @param life What lives on the beach.
 * @param air The sky and the wind.
 */
public record LookoutWorld(SlotWaves waves, Surfer surfer, Others others, Life life, AirScene air)
{
    // Values only.
}
