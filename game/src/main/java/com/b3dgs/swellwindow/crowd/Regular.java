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
package com.b3dgs.swellwindow.crowd;

import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearMaterial;

/**
 * A surfer of the coast, the same all along a game: its look tells it from the others, and it remembers the player
 * ({@link Grudges}).
 * 
 * @param id The number that tells it from the others, from 0.
 * @param home The spot it goes to most.
 * @param skill How well it surfs, from 0 to 1.
 * @param temper How hot its blood is, from 0 for a kind one to 1 for one that cares for nobody.
 * @param board The shape of its board.
 * @param material The material of its board.
 * @param color The color of its board.
 * @param suit The color of its wetsuit.
 */
public record Regular(int id,
                      Spot home,
                      double skill,
                      double temper,
                      Board board,
                      GearMaterial material,
                      GearColor color,
                      GearColor suit)
{
    /**
     * Create a surfer.
     * 
     * @throws IllegalArgumentException If the skill or the temper is not from 0 to 1.
     */
    public Regular
    {
        Check.part(skill, "skill");
        Check.part(temper, "temper");
    }
}
