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
 * The boards of the design. More volume and length paddle faster and dive harder. Their numbers are in
 * {@link GearTuning}, their prices in {@link ShopTuning}.
 */
public enum Board implements GearModel
{
    /** Shortboard. */
    SHORTBOARD(GearTuning.GEAR_SHORTBOARD_PADDLE, GearTuning.GEAR_SHORTBOARD_DIVE, ShopTuning.PRICE_SHORTBOARD),
    /** Fish. */
    FISH(GearTuning.GEAR_FISH_PADDLE, GearTuning.GEAR_FISH_DIVE, ShopTuning.PRICE_FISH),
    /** Hybrid. */
    HYBRID(GearTuning.GEAR_HYBRID_PADDLE, GearTuning.GEAR_HYBRID_DIVE, ShopTuning.PRICE_HYBRID),
    /** Funboard. */
    FUNBOARD(GearTuning.GEAR_FUNBOARD_PADDLE, GearTuning.GEAR_FUNBOARD_DIVE, ShopTuning.PRICE_FUNBOARD),
    /** Egg. */
    EGG(GearTuning.GEAR_EGG_PADDLE, GearTuning.GEAR_EGG_DIVE, ShopTuning.PRICE_EGG),
    /** Longboard. */
    LONGBOARD(GearTuning.GEAR_LONGBOARD_PADDLE, GearTuning.GEAR_LONGBOARD_DIVE, ShopTuning.PRICE_LONGBOARD),
    /** Gun. */
    GUN(GearTuning.GEAR_GUN_PADDLE, GearTuning.GEAR_GUN_DIVE, ShopTuning.PRICE_GUN),
    /** Soft top. */
    SOFT_TOP(GearTuning.GEAR_SOFT_TOP_PADDLE, GearTuning.GEAR_SOFT_TOP_DIVE, ShopTuning.PRICE_SOFT_TOP),
    /** Retro. */
    RETRO(GearTuning.GEAR_RETRO_PADDLE, GearTuning.GEAR_RETRO_DIVE, ShopTuning.PRICE_RETRO);

    /** Factor of the paddling speed. */
    private final double paddle;
    /** Factor of the effort of a duck dive. */
    private final double dive;
    /** Price in the surf shop, in units of the currency of the game. */
    private final int price;

    /**
     * Create a board.
     * 
     * @param paddle The factor of the paddling speed.
     * @param dive The factor of the effort of a duck dive.
     * @param price The price in the surf shop, in units of the currency of the game.
     */
    Board(double paddle, double dive, int price)
    {
        this.paddle = paddle;
        this.dive = dive;
        this.price = price;
    }

    /**
     * Get the factor of the paddling speed.
     * 
     * @return The factor, higher for a faster board.
     */
    public double getPaddle()
    {
        return paddle;
    }

    /**
     * Get the factor of the effort of a duck dive.
     * 
     * @return The factor, higher for a board harder to push under a wave.
     */
    public double getDive()
    {
        return dive;
    }

    /**
     * Check if it is too long to be pushed under a wave: the surfer rolls under it with the board.
     * 
     * @return <code>true</code> from the length of the funboard on.
     */
    public boolean isRolled()
    {
        return this == FUNBOARD || this == SOFT_TOP || this == GUN || this == LONGBOARD;
    }

    /**
     * Get how fast it turns.
     * 
     * @return The factor, 1 for the shortboard.
     */
    public double getTurn()
    {
        return GearTuning.BOARD_TURNS.get(ordinal()).doubleValue();
    }

    /**
     * Get the height of the waves it suits the most.
     * 
     * @return The height, in meters.
     */
    public double getHeight()
    {
        return GearTuning.BOARD_HEIGHTS.get(ordinal()).doubleValue();
    }

    @Override
    public GearKind getKind()
    {
        return GearKind.BOARD;
    }

    @Override
    public int getPrice()
    {
        return price;
    }

    @Override
    public List<GearMaterial> getMaterials()
    {
        return this == SOFT_TOP ? GearMaterial.SOFT : GearMaterial.MANY;
    }

    @Override
    public List<GearColor> getColors()
    {
        return GearColor.LIGHT;
    }
}
