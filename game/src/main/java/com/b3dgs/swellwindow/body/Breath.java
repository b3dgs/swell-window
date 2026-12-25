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

/**
 * The breath of the surfer (REQ-13, REQ-17), in the difficulty of the session. It falls with the time spent in the
 * foam, after a dive missed, a take-off missed or a fall, and comes back at the surface. A good duck dive keeps it.
 * Under its danger zone {@link Energy} loses its endurance fast.
 */
public final class Breath
{
    /** The size. */
    private final double size;
    /** The difficulty. */
    private final Difficulty difficulty;
    /** What is left to pay of a poor dive, from 0 to 1. */
    private final double effort;
    /** The level. */
    private double level;

    /**
     * Create a full breath.
     * 
     * @param size The size, in points.
     * @param difficulty The difficulty.
     * @param effort What the skill of the surfer leaves to pay of a poor dive, from 0 to 1.
     * @throws IllegalArgumentException If the size is not over zero.
     */
    Breath(double size, Difficulty difficulty, double effort)
    {
        super();
        this.size = Check.strictlyPositive(size, "size");
        this.difficulty = difficulty;
        this.effort = effort;
        level = size;
    }

    /**
     * Pay a duck dive: nothing for the best one.
     * 
     * @param quality The quality of its press, from 0 to 1.
     * @throws IllegalArgumentException If the quality is not finite.
     */
    public void dive(double quality)
    {
        final double poor = 1.0 - Curve.clamp(Check.finite(quality, "quality"), 0.0, 1.0);
        change(-difficulty.getCost() * BreathTuning.BREATH_DIVE * effort * poor);
    }

    /**
     * Go on for a step: down in the foam, up at the surface, the same under a duck dive.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param state The state of the surfer.
     */
    void update(double stepSeconds, SurferState state)
    {
        final double rate = switch (state)
        {
            case TUMBLING -> -difficulty.getCost() * BreathTuning.BREATH_FOAM;
            case BAILING -> -difficulty.getCost() * BreathTuning.BREATH_BAIL;
            case DIVING -> 0.0;
            case PADDLING, CHASING, RIDING -> difficulty.getRest() * BreathTuning.BREATH_EASY;
            default -> difficulty.getRest() * BreathTuning.BREATH_REST;
        };
        change(rate * stepSeconds);
    }

    /**
     * Change the level, within the tank.
     * 
     * @param points The change, in points.
     */
    private void change(double points)
    {
        level = Curve.clamp(level + points, 0.0, size);
    }

    /**
     * Get the size.
     * 
     * @return The size, in points.
     */
    public double getSize()
    {
        return size;
    }

    /**
     * Get the level.
     * 
     * @return The level, in points, from 0 to the size.
     */
    public double getLevel()
    {
        return level;
    }

    /**
     * Check if the breath gets short, which warns before the danger zone.
     * 
     * @return <code>true</code> under {@link BreathTuning#BREATH_SHORT}, in the danger zone too.
     */
    public boolean isShort()
    {
        return level < BreathTuning.BREATH_SHORT * size;
    }

    /**
     * Check if the breath is in its danger zone, where the endurance falls.
     * 
     * @return <code>true</code> under {@link BreathTuning#BREATH_DANGER}.
     */
    public boolean isDanger()
    {
        return level < BreathTuning.BREATH_DANGER * size;
    }
}
