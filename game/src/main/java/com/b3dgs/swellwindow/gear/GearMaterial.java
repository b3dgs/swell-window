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
 * The materials of the boards and of the fins. Fiber glass is the reference of all their factors.
 */
public enum GearMaterial
{
    /** The only one of what is not made in several. */
    PLAIN,
    /** Plastic: cheap and tough, but heavy and soft. */
    PLASTIC,
    /** Fiber glass. */
    FIBERGLASS,
    /** Wood: solid and fast, slower to turn. */
    WOOD,
    /** Carbon fiber: light, stiff and dear. */
    CARBON;

    /** What is not made in several materials. */
    static final List<GearMaterial> ONE = List.of(PLAIN);
    /** Those of the boards and of the fins, the usual one first. */
    static final List<GearMaterial> MANY = List.of(FIBERGLASS, PLASTIC, WOOD, CARBON);
    /** Those of a soft board. */
    static final List<GearMaterial> SOFT = List.of(PLASTIC);

    /**
     * Get the price over the one of fiber glass.
     * 
     * @return The factor.
     */
    double getPrice()
    {
        return GearTuning.MATERIAL_PRICES.get(ordinal()).doubleValue();
    }

    /**
     * Get the speed of the paddling over a board of fiber glass.
     * 
     * @return The factor.
     */
    double getPaddle()
    {
        return GearTuning.MATERIAL_PADDLES.get(ordinal()).doubleValue();
    }

    /**
     * Get how fast a board turns over one of fiber glass.
     * 
     * @return The factor.
     */
    double getTurn()
    {
        return GearTuning.MATERIAL_TURNS.get(ordinal()).doubleValue();
    }

    /**
     * Get the speed a board holds on a wave over one of fiber glass.
     * 
     * @return The factor.
     */
    double getSpeed()
    {
        return GearTuning.MATERIAL_SPEEDS.get(ordinal()).doubleValue();
    }

    /**
     * Get the damage a board takes over one of fiber glass.
     * 
     * @return The factor, lower for a tougher one.
     */
    public double getDamage()
    {
        return GearTuning.MATERIAL_DAMAGES.get(ordinal()).doubleValue();
    }

    /**
     * Get the hold of fins over fins of fiber glass.
     * 
     * @return The factor.
     */
    double getHold()
    {
        return GearTuning.MATERIAL_HOLDS.get(ordinal()).doubleValue();
    }

    /**
     * Get the chance to lose a fin over fins of fiber glass.
     * 
     * @return The factor, lower for tougher ones.
     */
    public double getLoss()
    {
        return GearTuning.MATERIAL_LOSSES.get(ordinal()).doubleValue();
    }
}
