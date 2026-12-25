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

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The fields the surfer is skilled in (REQ-04), each trained by its own practice, that {@link Training} counts, and
 * each felt in its own part of the play, that {@link Skills} gives.
 */
public enum Skill
{
    /** Getting to the feet, on a face, in the foam or on a swell. A try is a wave paddled for. */
    TAKE_OFF,
    /** Holding the line of a wave: its speed, and the way to a side in the foam and on a swell. By the second. */
    RIDING,
    /** Paddling. By the second of a full move, twice as much at the full sprint. */
    PADDLING,
    /** The dive under a broken wave. A try is a broken wave met. */
    DUCK_DIVE,
    /** The size of the endurance. By the point of energy spent by an effort. */
    ENDURANCE,
    /** The size of the breath. By the second under a broken wave. */
    BREATH,
    /** The bottom turn. A try is a press for it. */
    BOTTOM_TURN,
    /** The cutback. A try is a press for it. */
    CUTBACK,
    /** The carve. A try is a press for it. */
    CARVE,
    /** The snap. A try is a press for it. */
    SNAP,
    /** The floater. A try is a press for it. */
    FLOATER,
    /** The tube ride. A try is a press for it. */
    TUBE,
    /** The aerial. A try is a press for it. */
    AERIAL;

    /**
     * Get the value of a new game.
     * 
     * @return The value, from 0 to 1. The skill never fades under it.
     */
    public double getStart()
    {
        return this == ENDURANCE ? Tuning.CAREER_ENDURANCE : Tuning.CAREER_LEVEL;
    }

    /**
     * Get what the practice teaches.
     * 
     * @return The part of what is left to learn, for a try done, a second or a point of energy.
     */
    double getPractice()
    {
        return ProgressTuning.PRACTICES.get(ordinal()).doubleValue();
    }

    /**
     * Get what the best skill leaves of the energy its actions cost.
     * 
     * @return The part, from over 0 to 1.
     */
    double getEffort()
    {
        return SkillTuning.EFFORTS.get(ordinal()).doubleValue();
    }

    /**
     * Check if the skill is one of the turns that a new game has. The best ones are a part of the technical level.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isTurn()
    {
        return switch (this)
        {
            case BOTTOM_TURN, CUTBACK, CARVE, SNAP -> true;
            default -> false;
        };
    }
}
