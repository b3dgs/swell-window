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
package com.b3dgs.swellwindow.gear;

import java.util.List;

/**
 * What a piece of equipment is, whatever its material and its color: a {@link Board}, a {@link FinSetup}, a
 * {@link Leash}, a {@link Wax}, a {@link Wetsuit} or a {@link Cover}.
 */
public interface GearModel
{
    /**
     * Get the name of the constant.
     * 
     * @return The name.
     */
    String name();

    /**
     * Get the place among the models of its kind.
     * 
     * @return The place, from 0.
     */
    int ordinal();

    /**
     * Get the kind of equipment.
     * 
     * @return The kind.
     */
    GearKind getKind();

    /**
     * Get the price in the first of its materials.
     * 
     * @return The price, in units of the currency of the game.
     */
    int getPrice();

    /**
     * Get the materials it is made in.
     * 
     * @return The materials, the usual one first.
     */
    List<GearMaterial> getMaterials();

    /**
     * Get the colors it is made in.
     * 
     * @return The colors, the usual one first.
     */
    List<GearColor> getColors();
}
