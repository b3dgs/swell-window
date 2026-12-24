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
 * The covers that keep a board from the knocks of the way to the beach and back. They do not wear.
 */
public enum Cover implements GearModel
{
    /** A sock of cloth. */
    SOCK(ShopTuning.PRICE_COVER_SOCK),
    /** A padded bag. */
    DAY_BAG(ShopTuning.PRICE_COVER_DAY_BAG),
    /** A thick bag made to travel. */
    TRAVEL_BAG(ShopTuning.PRICE_COVER_TRAVEL_BAG);

    /** Price, in units of the currency of the game. */
    private final int price;

    /**
     * Create a cover.
     * 
     * @param price The price, in units of the currency of the game.
     */
    Cover(int price)
    {
        this.price = price;
    }

    /**
     * Get the part of the damage it takes.
     * 
     * @return The part, from 0 to 1.
     */
    public double getPart()
    {
        return GearTuning.COVER_PARTS.get(ordinal()).doubleValue();
    }

    @Override
    public GearKind getKind()
    {
        return GearKind.COVER;
    }

    @Override
    public int getPrice()
    {
        return price;
    }

    @Override
    public List<GearMaterial> getMaterials()
    {
        return GearMaterial.ONE;
    }

    @Override
    public List<GearColor> getColors()
    {
        return GearColor.ONE;
    }
}
