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

import java.util.List;

/**
 * What the skills of the surfer change in the play (REQ-04, REQ-16), in the form of {@code Tuning}. The owner asked on
 * 2026-12-25 that each skill makes its field easier; the numbers were added by the sea run and are PROPOSED. Each is
 * the one of the best skill, 1, and changes nothing for the one of a new game: between both it grows with the skill.
 * They multiply those of the board, of the wax, of the difficulty and of the aids.
 */
public final class SkillTuning
{
    /** Width of the window of a take-off, of a manoeuvre and of a dive. */
    public static final double WINDOW = 1.5;
    /**
     * Energy left to pay, in the order of {@link Skill}: the burst of a take-off, with its strokes, and of a
     * manoeuvre; the endurance of the paddling; the breath of a poor dive. The others cost nothing by themselves.
     */
    static final List<Double> EFFORTS = List.of(0.5, 1.0, 0.8, 0.5, 1.0, 1.0, 0.6, 0.6, 0.6, 0.6, 0.6, 0.6, 0.6);
    /** Width of a manoeuvre. A turn still looks at the room the foam leaves. */
    public static final double WIDTH = 1.2;
    /** Speed of the paddling, and what a press for a wave counts for. */
    public static final double PADDLE = 1.2;
    /** Speed to a side in the foam and on a swell. */
    public static final double SIDE = 1.3;
    /** Size of the breath. Two tumbles in a row in a wave of 1.5 meters no longer reach the danger zone. */
    public static final double BREATH = 1.7;
    /**
     * Longest time before the best moment from which a press of the best take-off waits for the wave to be able to take
     * the surfer, in seconds: without it, the wider window would only be "Too flat here!".
     */
    public static final double PATIENCE_SECONDS = 0.5;

    /**
     * Private constructor.
     */
    private SkillTuning()
    {
        throw new UnsupportedOperationException();
    }
}
