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
package com.b3dgs.swellwindow.common;

/**
 * The boards of the design. More volume and length paddle faster and dive harder. Their values, their prices and the
 * waves each one suits are TO BE DEFINED.
 */
public enum Board
{
    /** Shortboard. */
    SHORTBOARD(Tuning.GEAR_SHORTBOARD_PADDLE, Tuning.GEAR_SHORTBOARD_DIVE),
    /** Fish. */
    FISH(Tuning.GEAR_FISH_PADDLE, Tuning.GEAR_FISH_DIVE),
    /** Hybrid. */
    HYBRID(Tuning.GEAR_HYBRID_PADDLE, Tuning.GEAR_HYBRID_DIVE),
    /** Funboard. */
    FUNBOARD(Tuning.GEAR_FUNBOARD_PADDLE, Tuning.GEAR_FUNBOARD_DIVE),
    /** Egg. */
    EGG(Tuning.GEAR_EGG_PADDLE, Tuning.GEAR_EGG_DIVE),
    /** Longboard. */
    LONGBOARD(Tuning.GEAR_LONGBOARD_PADDLE, Tuning.GEAR_LONGBOARD_DIVE),
    /** Gun. */
    GUN(Tuning.GEAR_GUN_PADDLE, Tuning.GEAR_GUN_DIVE),
    /** Soft top. */
    SOFT_TOP(Tuning.GEAR_SOFT_TOP_PADDLE, Tuning.GEAR_SOFT_TOP_DIVE),
    /** Retro. */
    RETRO(Tuning.GEAR_RETRO_PADDLE, Tuning.GEAR_RETRO_DIVE);

    /** Factor of the paddling speed. */
    private final double paddle;
    /** Factor of the effort of a duck dive. */
    private final double dive;

    /**
     * Create a board.
     * 
     * @param paddle The factor of the paddling speed.
     * @param dive The factor of the effort of a duck dive.
     */
    Board(double paddle, double dive)
    {
        this.paddle = paddle;
        this.dive = dive;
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
}
