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
 * The leashes that tie the board to the surfer, by their quality.
 */
public enum Leash implements GearModel
{
    /** A cheap one, for small waves. */
    BASIC(ShopTuning.PRICE_LEASH_BASIC),
    /** A usual one. */
    STANDARD(ShopTuning.PRICE_LEASH_STANDARD),
    /** A good one, that holds in strong waves. */
    PREMIUM(ShopTuning.PRICE_LEASH_PREMIUM),
    /** A thick one for the big waves, that trails a little in the water. */
    BIG_WAVE(ShopTuning.PRICE_LEASH_BIG_WAVE);

    /** Price, in units of the currency of the game. */
    private final int price;

    /**
     * Create a leash.
     * 
     * @param price The price, in units of the currency of the game.
     */
    Leash(int price)
    {
        this.price = price;
    }

    /**
     * Get the strongest pull it always holds.
     * 
     * @param state The state of the leash, from 0, worn out, to 1, new.
     * @return The strength of the wave, 1 for one of 2.5 meters.
     */
    public double getHold(double state)
    {
        final double full = GearTuning.LEASH_HOLDS.get(ordinal()).doubleValue();
        return full * GearEffect.fall(1.0, GearTuning.LEASH_OLD, state);
    }

    /**
     * Get the factor of the speed of the paddling.
     * 
     * @return The factor, 1 for the speed without leash.
     */
    double getPaddle()
    {
        return GearTuning.LEASH_PADDLES.get(ordinal()).doubleValue();
    }

    @Override
    public GearKind getKind()
    {
        return GearKind.LEASH;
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
        return GearColor.DARK;
    }
}
