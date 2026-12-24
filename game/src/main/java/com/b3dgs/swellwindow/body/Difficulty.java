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

import com.b3dgs.swellwindow.gear.GearTuning;

/**
 * The difficulty of a session (REQ-16), chosen in the options: what the two energies cost and give back, how fast the
 * surfer paddles and how fast its equipment wears. It changes nothing else: neither the waves nor the timed actions.
 */
public enum Difficulty
{
    /** Easier: less is spent, more comes back, the surfer paddles faster and its equipment lasts longer. */
    ARCADE(EnergyTuning.ARCADE_COST, EnergyTuning.ARCADE_REST, EnergyTuning.ARCADE_SPEED, GearTuning.WEAR_ARCADE),
    /** The numbers as they are. */
    REAL(1.0, 1.0, 1.0, 1.0);

    /** The factor of what is spent. */
    private final double cost;
    /** The factor of what comes back. */
    private final double rest;
    /** The factor of the speed of the paddling. */
    private final double speed;
    /** The factor of the wear of the equipment. */
    private final double wear;

    /**
     * Create a difficulty.
     * 
     * @param cost The factor of what is spent.
     * @param rest The factor of what comes back.
     * @param speed The factor of the speed of the paddling.
     * @param wear The factor of the wear of the equipment.
     */
    Difficulty(double cost, double rest, double speed, double wear)
    {
        this.cost = cost;
        this.rest = rest;
        this.speed = speed;
        this.wear = wear;
    }

    /**
     * Get the factor of what is spent, of both energies.
     * 
     * @return The factor, without unit.
     */
    public double getCost()
    {
        return cost;
    }

    /**
     * Get the factor of what comes back, of both energies.
     * 
     * @return The factor, without unit.
     */
    public double getRest()
    {
        return rest;
    }

    /**
     * Get the factor of the speed of the paddling, with or without the sprint.
     * 
     * @return The factor, without unit.
     */
    public double getSpeed()
    {
        return speed;
    }

    /**
     * Get the factor of the wear of the equipment.
     * 
     * @return The factor, without unit.
     */
    public double getWear()
    {
        return wear;
    }
}
