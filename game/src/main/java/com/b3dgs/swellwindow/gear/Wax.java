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

import com.b3dgs.swellwindow.common.Check;

/**
 * The waxes, from the one for the coldest water to the one for the warmest. Each is made for a range of water
 * temperature, that shares a degree with the next one.
 */
public enum Wax implements GearModel
{
    /** For cold water. */
    COLD(Double.NEGATIVE_INFINITY, GearTuning.WAX_COLD),
    /** For cool water. */
    COOL(GearTuning.WAX_COLD - GearTuning.WAX_SHARED, GearTuning.WAX_COOL),
    /** For warm water. */
    WARM(GearTuning.WAX_COOL - GearTuning.WAX_SHARED, GearTuning.WAX_WARM),
    /** For tropical water. */
    TROPICAL(GearTuning.WAX_WARM - GearTuning.WAX_SHARED, Double.POSITIVE_INFINITY);

    /** Coldest water, in degrees Celsius. */
    private final double coldest;
    /** Warmest water, in degrees Celsius. */
    private final double warmest;

    /**
     * Create a wax.
     * 
     * @param coldest The coldest water, in degrees Celsius.
     * @param warmest The warmest water, in degrees Celsius.
     */
    Wax(double coldest, double warmest)
    {
        this.coldest = coldest;
        this.warmest = warmest;
    }

    /**
     * Get the wax of a water temperature.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The wax, the farthest from its limits where two of them fit.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public static Wax forWater(double water)
    {
        Check.finite(water, "water");
        Wax wax = COLD;
        for (final Wax candidate : values())
        {
            if (candidate.getMargin(water) > wax.getMargin(water))
            {
                wax = candidate;
            }
        }
        return wax;
    }

    /**
     * Get how far a water is inside its range.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The degrees to the nearest limit, negative out of the range.
     */
    private double getMargin(double water)
    {
        return Math.min(water - coldest, warmest - water);
    }

    /**
     * Check if it is made for a water.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return <code>true</code> if made for it, <code>false</code> if it grips less there.
     */
    public boolean isFor(double water)
    {
        return getMargin(water) >= 0.0;
    }

    /**
     * Get its grip in a water.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The grip, 1 in its range, less out of it.
     */
    public double getGrip(double water)
    {
        final double beyond = Math.max(0.0, -getMargin(water));
        return Math.max(GearTuning.WAX_WRONG, 1.0 - GearTuning.WAX_DEGREE * beyond);
    }

    /**
     * Get the coldest water it is made for.
     * 
     * @return The temperature, in degrees Celsius, without limit for the first one.
     */
    public double getColdest()
    {
        return coldest;
    }

    /**
     * Get the warmest water it is made for.
     * 
     * @return The temperature, in degrees Celsius, without limit for the last one.
     */
    public double getWarmest()
    {
        return warmest;
    }

    @Override
    public GearKind getKind()
    {
        return GearKind.WAX;
    }

    @Override
    public int getPrice()
    {
        return ShopTuning.PRICE_WAX;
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
