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
package com.b3dgs.swellwindow.body;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.gear.Wetsuit;

/**
 * How warm the surfer is (REQ-11, REQ-17), from -1 for the coldest to 1 for the hottest, 0 being the best. The value
 * goes slowly toward the balance of the water, of the wetsuit and of the effort. In a band around the middle nothing
 * happens. Under it the cold takes energy and rest gives none back; over it the paddling costs more. With the suit the
 * water asks for, the value stays in the band whatever the surfer does.
 */
public final class Comfort
{
    /** The wetsuit. */
    private final Wetsuit suit;
    /** The balance of the water and of the suit, without the effort. */
    private final double balance;
    /** The value. */
    private double value;

    /**
     * Create in the water of the thinnest suit, with it: always comfortable.
     */
    public Comfort()
    {
        this(Wetsuit.SUIT_2_2, Wetsuit.WATER_2_2);
    }

    /**
     * Create at the best value with a new wetsuit.
     * 
     * @param suit The wetsuit.
     * @param water The water temperature, in degrees Celsius.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public Comfort(Wetsuit suit, double water)
    {
        this(suit, 1.0, water);
    }

    /**
     * Create at the best value. A worn wetsuit keeps less warm, as a thinner one does, but tires as much.
     * 
     * @param suit The wetsuit.
     * @param state The state of the wetsuit, from 0, worn out, to 1, new.
     * @param water The water temperature, in degrees Celsius.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public Comfort(Wetsuit suit, double state, double water)
    {
        this.suit = suit;
        final double chill = Curve.clamp((Wetsuit.WATER_2_2 - Check.finite(water, "water"))
                                         / (Wetsuit.WATER_2_2 - PaceTuning.COMFORT_WATER_COLD),
                                         0.0,
                                         1.0);
        balance = -PaceTuning.COMFORT_SUIT * (suit.stepsTo(water) + Wetsuit.getLoss(state))
                  - PaceTuning.COMFORT_CHILL * chill;
    }

    /**
     * Go on for a step on the sand or on the feet, where the surfer goes back to the best value.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void dry(double stepSeconds)
    {
        follow(stepSeconds, 0.0);
    }

    /**
     * Go on for a step in the water.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param effort The effort: 0 at rest, 1 for the paddling, 2 for the full sprint.
     */
    public void soak(double stepSeconds, double effort)
    {
        final double rest = Math.max(0.0, 1.0 - effort);
        final double paddle = Math.min(1.0, effort);
        final double sprint = Math.max(0.0, effort - 1.0);
        final double warmth = PaceTuning.COMFORT_PADDLE * paddle
                              + PaceTuning.COMFORT_SPRINT * sprint
                              - PaceTuning.COMFORT_REST * rest;
        follow(stepSeconds, balance + warmth);
    }

    /**
     * Go toward a balance.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param target The balance.
     */
    private void follow(double stepSeconds, double target)
    {
        final double part = Math.min(1.0, stepSeconds / PaceTuning.COMFORT_SECONDS);
        value += (Curve.clamp(target, -1.0, 1.0) - value) * part;
    }

    /**
     * Get how far a side is out of the band.
     * 
     * @param side The value on this side, positive.
     * @return The part of the way from the band to the end of the scale, from 0 to 1.
     */
    private static double beyond(double side)
    {
        return Math.max(0.0, side - PaceTuning.COMFORT_BAND) / (1.0 - PaceTuning.COMFORT_BAND);
    }

    /**
     * Get the value.
     * 
     * @return The value, from -1 for the coldest to 1 for the hottest.
     */
    public double getValue()
    {
        return value;
    }

    /**
     * Check if the surfer is too cold.
     * 
     * @return <code>true</code> under the band.
     */
    public boolean isCold()
    {
        return value < -PaceTuning.COMFORT_BAND;
    }

    /**
     * Check if the surfer is too hot.
     * 
     * @return <code>true</code> over the band.
     */
    public boolean isHot()
    {
        return value > PaceTuning.COMFORT_BAND;
    }

    /**
     * Get the energy the cold takes.
     * 
     * @return The energy, in points per second, 0 without any cold.
     */
    public double getDrain()
    {
        return PaceTuning.COMFORT_DRAIN * beyond(-value);
    }

    /**
     * Get the factor of the endurance of the paddling: the one of the suit, and more when too hot.
     * 
     * @return The factor, 1 or more.
     */
    public double getStroke()
    {
        return suit.getEnergy() * (1.0 + PaceTuning.COMFORT_HEAT * beyond(value));
    }
}
