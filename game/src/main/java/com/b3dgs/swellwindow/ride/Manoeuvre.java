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

import java.util.List;
import java.util.function.Predicate;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.body.Skill;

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
     * Get the skill of the surfer it asks for.
     * 
     * @return The skill of the same name.
     */
    public Skill getSkill()
    {
        return Skill.valueOf(name());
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
     * Get the shortest time it lasts, as {@link ManoeuvreLine#getSeconds()} says for a surfer.
     * 
     * @return The time, in seconds.
     */
    public double getSeconds()
    {
        return RideTuning.MANOEUVRE_SECONDS.get(ordinal()).doubleValue();
    }

    /**
     * Get the speed it gathers.
     * 
     * @return The speed over the one held in the pocket.
     */
    double getDrive()
    {
        return RideTuning.MANOEUVRE_DRIVES.get(ordinal()).doubleValue();
    }

    /**
     * Get the burst it costs in a new game, as {@link Rider#getBurst(Manoeuvre)} says for a surfer.
     * 
     * @return The energy in the real difficulty, in points.
     */
    public double getBurst()
    {
        return RideTuning.MANOEUVRE_BURSTS.get(ordinal()).doubleValue();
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
               * Values.lerp(RideTuning.MANOEUVRE_POOR_SPEED, 1.0, quality);
    }

    /**
     * Get the parts done of it where its line is known.
     * 
     * @return The parts, from 0 to 1.
     */
    List<Double> getParts()
    {
        return RideTuning.MANOEUVRE_PARTS.get(ordinal());
    }

    /**
     * Get the heights on the face at its parts.
     * 
     * @return The heights: 0 at the bottom, under it on the flat water, 1 at the lip, over it in the air.
     */
    List<Double> getHeights()
    {
        return RideTuning.MANOEUVRE_HEIGHTS.get(ordinal());
    }

    /**
     * Get the parts of the speed that go along the wave at its parts.
     * 
     * @return The parts of the speed, negative back toward the foam.
     */
    List<Double> getHeadings()
    {
        return RideTuning.MANOEUVRE_HEADINGS.get(ordinal());
    }

    /**
     * Get the fastest way up or down the face during it.
     * 
     * @return The speed with a shortboard, in faces per second.
     */
    double getClimb()
    {
        return RideTuning.MANOEUVRE_CLIMB.get(ordinal()).doubleValue();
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
