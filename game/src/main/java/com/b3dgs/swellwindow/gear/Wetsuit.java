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
 * The wetsuits, from the thinnest to the thickest. Each is made for a range of water temperature, whose lower limit
 * belongs to it: the design gives exactly 16 degrees to the 3/2, and the other limits follow the same way.
 */
public enum Wetsuit implements GearModel
{
    /** 2/2 mm. */
    SUIT_2_2(2, 2, Wetsuit.WATER_2_2, GearTuning.GEAR_SUIT_2_2_ENERGY, ShopTuning.PRICE_SUIT_2_2),
    /** 3/2 mm. */
    SUIT_3_2(3, 2, Wetsuit.WATER_3_2, GearTuning.GEAR_SUIT_3_2_ENERGY, ShopTuning.PRICE_SUIT_3_2),
    /** 4/3 mm. */
    SUIT_4_3(4, 3, Wetsuit.WATER_4_3, GearTuning.GEAR_SUIT_4_3_ENERGY, ShopTuning.PRICE_SUIT_4_3),
    /** 5/4 mm, for any colder water. */
    SUIT_5_4(5, 4, Double.NEGATIVE_INFINITY, GearTuning.GEAR_SUIT_5_4_ENERGY, ShopTuning.PRICE_SUIT_5_4);

    /** Coldest water of the 2/2, in degrees Celsius (REQ-11; design, VALIDATED (owner)). */
    public static final double WATER_2_2 = 20.0;
    /** Coldest water of the 3/2, in degrees Celsius (REQ-11; design, VALIDATED (owner)). */
    public static final double WATER_3_2 = 16.0;
    /** Coldest water of the 4/3, in degrees Celsius (REQ-11; design, VALIDATED (owner)). */
    public static final double WATER_4_3 = 13.0;

    /** Thickness on the body, in millimeters. */
    private final int body;
    /** Thickness on the limbs, in millimeters. */
    private final int limbs;
    /** Coldest water, in degrees Celsius. */
    private final double coldest;
    /** Factor of the energy of each stroke. */
    private final double energy;
    /** Price in the surf shop, in units of the currency of the game. */
    private final int price;

    /**
     * Create a suit.
     * 
     * @param body The thickness on the body, in millimeters.
     * @param limbs The thickness on the limbs, in millimeters.
     * @param coldest The coldest water, in degrees Celsius.
     * @param energy The factor of the energy of each stroke.
     * @param price The price in the surf shop, in units of the currency of the game.
     */
    Wetsuit(int body, int limbs, double coldest, double energy, int price)
    {
        this.body = body;
        this.limbs = limbs;
        this.coldest = coldest;
        this.energy = energy;
        this.price = price;
    }

    /**
     * Get the suit of a water temperature.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The suit.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public static Wetsuit forWater(double water)
    {
        Check.finite(water, "water");
        Wetsuit suit = SUIT_5_4;
        for (final Wetsuit candidate : values())
        {
            if (water >= candidate.coldest && candidate.compareTo(suit) < 0)
            {
                suit = candidate;
            }
        }
        return suit;
    }

    /**
     * Get the steps between this suit and the one of a water temperature.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The steps, over zero when this suit is too thin, under zero when it is too thick.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public int stepsTo(double water)
    {
        return forWater(water).ordinal() - ordinal();
    }

    /**
     * Get the warmth a suit loses with its wear.
     * 
     * @param state The state of the suit, from 0, worn out, to 1, new.
     * @return The number of steps of the table it is as if thinner, 0 for a new one.
     */
    public static double getLoss(double state)
    {
        return GearTuning.SUIT_LOSS * (1.0 - state);
    }

    /**
     * Get the thickness on the body.
     * 
     * @return The thickness, in millimeters.
     */
    public int getBody()
    {
        return body;
    }

    /**
     * Get the thickness on the limbs.
     * 
     * @return The thickness, in millimeters.
     */
    public int getLimbs()
    {
        return limbs;
    }

    /**
     * Get the factor of the energy of each stroke. What a suit too thin or too thick costs is in {@code Comfort}.
     * 
     * @return The factor, 1 or more.
     */
    public double getEnergy()
    {
        return energy;
    }

    /**
     * Get the coldest water the suit is made for.
     * 
     * @return The temperature, in degrees Celsius, infinite under zero for the thickest.
     */
    public double getColdest()
    {
        return coldest;
    }

    @Override
    public GearKind getKind()
    {
        return GearKind.SUIT;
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
