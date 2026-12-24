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
 * The fins of a board, by their number. Each setup goes on any board; three fins are the reference of the factors.
 */
public enum FinSetup implements GearModel
{
    /** One fin: a long and steady line, slow to turn. */
    SINGLE(ShopTuning.PRICE_SINGLE),
    /** Two fins: fast and lively on small waves, loose on big ones. */
    TWIN(ShopTuning.PRICE_TWIN),
    /** Three fins, that do everything. */
    THRUSTER(ShopTuning.PRICE_THRUSTER),
    /** Four fins: speed and hold on big waves, a little slower to turn. */
    QUAD(ShopTuning.PRICE_QUAD);

    /** Price in fiber glass, in units of the currency of the game. */
    private final int price;

    /**
     * Create a setup.
     * 
     * @param price The price in fiber glass, in units of the currency of the game.
     */
    FinSetup(int price)
    {
        this.price = price;
    }

    /**
     * Get the number of fins.
     * 
     * @return The number of fins, from 1 to 4.
     */
    public int getCount()
    {
        return ordinal() + 1;
    }

    /**
     * Get how fast the board turns with all of them, over three fins.
     * 
     * @return The factor.
     */
    double getTurn()
    {
        return GearTuning.FIN_TURNS.get(ordinal()).doubleValue();
    }

    /**
     * Get the speed held on a wave with all of them, over three fins.
     * 
     * @return The factor.
     */
    double getSpeed()
    {
        return GearTuning.FIN_SPEEDS.get(ordinal()).doubleValue();
    }

    /**
     * Get the hold on the face with all of them, over three fins.
     * 
     * @return The factor.
     */
    double getHold()
    {
        return GearTuning.FIN_HOLDS.get(ordinal()).doubleValue();
    }

    @Override
    public GearKind getKind()
    {
        return GearKind.FINS;
    }

    @Override
    public int getPrice()
    {
        return price;
    }

    @Override
    public List<GearMaterial> getMaterials()
    {
        return GearMaterial.MANY;
    }

    @Override
    public List<GearColor> getColors()
    {
        return GearColor.DARK;
    }
}
