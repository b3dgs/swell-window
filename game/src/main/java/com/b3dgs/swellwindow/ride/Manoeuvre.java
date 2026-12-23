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
package com.b3dgs.swellwindow.ride;

import java.util.function.Predicate;

import com.b3dgs.swellwindow.common.Curve;

/**
 * The manoeuvres of a ride (REQ-15), from the simplest to the hardest one.
 */
public enum Manoeuvre
{
    /** A turn at the bottom of the face, back up it. */
    BOTTOM_TURN(ManoeuvreSection::isBottomTurn),
    /** A turn on the shoulder back toward the foam. */
    CUTBACK(ManoeuvreSection::isCutback),
    /** A long turn on the face, with speed. */
    CARVE(ManoeuvreSection::isCarve),
    /** A sharp turn under the lip of a steep section. */
    SNAP(ManoeuvreSection::isSnap),
    /** Over the foam of a section that closes. */
    FLOATER(ManoeuvreSection::isFloater),
    /** Under the lip of a hollow section. */
    TUBE(ManoeuvreSection::isTube),
    /** Over the lip, with speed. */
    AERIAL(ManoeuvreSection::isAerial);

    /** The sections and the lines that offer it. */
    private final Predicate<ManoeuvreSection> fit;

    /**
     * Create a manoeuvre.
     * 
     * @param fit The sections and the lines that offer it.
     */
    Manoeuvre(Predicate<ManoeuvreSection> fit)
    {
        this.fit = fit;
    }

    /**
     * Check if a section offers it, for a surfer of any level.
     * 
     * @param section The section, with the line of the surfer.
     * @return <code>true</code> if so.
     */
    boolean isFit(ManoeuvreSection section)
    {
        return fit.test(section);
    }

    /**
     * Get the technical level from which it is offered.
     * 
     * @return The level, from 0 to 1.
     */
    public double getLevel()
    {
        return RideTuning.MANOEUVRE_LEVELS.get(ordinal()).doubleValue();
    }

    /**
     * Get its difficulty without any wave.
     * 
     * @return The difficulty, from 0 to 1.
     */
    double getDifficulty()
    {
        return RideTuning.MANOEUVRE_DIFFICULTIES.get(ordinal()).doubleValue();
    }

    /**
     * Get the time it lasts.
     * 
     * @return The time, in seconds.
     */
    public double getSeconds()
    {
        return RideTuning.MANOEUVRE_SECONDS.get(ordinal()).doubleValue();
    }

    /**
     * Get the speed after it over the one before it.
     * 
     * @param quality The quality of its press, from 0 to 1.
     * @return The factor.
     */
    double getSpeed(double quality)
    {
        return RideTuning.MANOEUVRE_SPEEDS.get(ordinal()).doubleValue()
               * Curve.mix(RideTuning.MANOEUVRE_POOR_SPEED, 1.0, quality);
    }

    /**
     * Get the height on the face during it: from the present one, by its own in the middle, to the one it ends at.
     * 
     * @param from The height at its start, from 0 to 1.
     * @param part The part of it done, from 0 to 1.
     * @return The height, from 0 at the bottom to 1 at the lip, over 1 in the air.
     */
    double getHeight(double from, double part)
    {
        final double middle = RideTuning.MANOEUVRE_MIDDLES.get(ordinal()).doubleValue();
        final double end = RideTuning.MANOEUVRE_HEIGHTS.get(ordinal()).doubleValue();
        final double height;
        if (part < 1.0 / 2.0)
        {
            height = Curve.mix(from, middle, Curve.smooth(2.0 * part));
        }
        else
        {
            height = Curve.mix(middle, end, Curve.smooth(2.0 * part - 1.0));
        }
        return height;
    }

    /**
     * Check if the foam does not take the surfer during it.
     * 
     * @return <code>true</code> over the foam, under the lip or in the air.
     */
    boolean isOverFoam()
    {
        return this == FLOATER || this == TUBE || this == AERIAL;
    }
}
