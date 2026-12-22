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
package com.b3dgs.swellwindow;

/**
 * The wetsuits, from the thinnest to the thickest. Each is made for a range of water temperature, whose lower limit
 * belongs to it: the design gives exactly 16 degrees to the 3/2, and the other limits follow the same way.
 */
public enum Wetsuit
{
    /** 2/2 mm. */
    SUIT_2_2(2, 2, Wetsuit.WATER_2_2, Tuning.GEAR_SUIT_2_2_ENERGY),
    /** 3/2 mm. */
    SUIT_3_2(3, 2, Wetsuit.WATER_3_2, Tuning.GEAR_SUIT_3_2_ENERGY),
    /** 4/3 mm. */
    SUIT_4_3(4, 3, Wetsuit.WATER_4_3, Tuning.GEAR_SUIT_4_3_ENERGY),
    /** 5/4 mm, for any colder water. */
    SUIT_5_4(5, 4, Double.NEGATIVE_INFINITY, Tuning.GEAR_SUIT_5_4_ENERGY);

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

    /**
     * Create a suit.
     * 
     * @param body The thickness on the body, in millimeters.
     * @param limbs The thickness on the limbs, in millimeters.
     * @param coldest The coldest water, in degrees Celsius.
     * @param energy The factor of the energy of each stroke.
     */
    Wetsuit(int body, int limbs, double coldest, double energy)
    {
        this.body = body;
        this.limbs = limbs;
        this.coldest = coldest;
        this.energy = energy;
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
     * Get the factor of the energy of each stroke: a thicker suit tires more, and more again when it is too thick for
     * the water.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The factor, 1 or more.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public double stroke(double water)
    {
        return energy * (1.0 + Tuning.GEAR_SUIT_THICK * Math.max(0, -stepsTo(water)));
    }

    /**
     * Get the energy the cold takes when the suit is too thin for the water.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The energy, in points per simulated hour, zero for a suit thick enough.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public double cold(double water)
    {
        return Tuning.GEAR_SUIT_COLD * Math.max(0, stepsTo(water));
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
     * Get the factor of the energy of each stroke in the water the suit is made for.
     * 
     * @return The factor, 1 or more.
     */
    public double getEnergy()
    {
        return energy;
    }
}
