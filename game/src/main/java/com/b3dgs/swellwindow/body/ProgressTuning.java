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
 * The numbers of the progress of the surfer (REQ-04), in the form of {@code Tuning}. The skills by field, raised by the
 * tries missed too, were asked by the owner on 2026-12-25; the numbers are PROPOSED. An ordinary session of 12 waves, 9
 * manoeuvres and 10 minutes opens the floater after 10 of them, the tube after 21 and the aerial after 50, where the
 * single level of the polish run of 2026-12-24 asked 11, 24 and 55.
 */
public final class ProgressTuning
{
    /**
     * Part of what is left to learn that the practice of each skill gives, in the order of {@link Skill}, without unit
     * (REQ-04; added by the sea run, PROPOSED): for a try done, for a second on a wave, of paddling or under a broken
     * wave, or for a point of energy spent. What comes seldom teaches more each time.
     */
    static final List<Double> PRACTICES = List.of(0.0008,
                                                  0.00014,
                                                  0.00004,
                                                  0.0013,
                                                  0.00006,
                                                  0.0002,
                                                  0.003,
                                                  0.007,
                                                  0.006,
                                                  0.007,
                                                  0.015,
                                                  0.02,
                                                  0.02);
    /** Turns that count in the technical level, the best ones (REQ-04; added by the sea run, PROPOSED). */
    static final int LEVEL_TURNS = 2;
    /** What a try missed teaches over one done, from 0 to 1 (REQ-04; owner for the rule, PROPOSED). */
    public static final double PRACTICE_MISSED = 0.4;
    /** Days without a session that cost nothing (REQ-04; added by the polish run, PROPOSED). */
    public static final int FADE_DAYS = 7;
    /**
     * What each day without a session takes after them from each skill, from 0 to 1, never under those of a new game
     * (REQ-04; added by the polish run, PROPOSED).
     */
    public static final double FADE_DAY = 0.001;

    /**
     * Private constructor.
     */
    private ProgressTuning()
    {
        throw new UnsupportedOperationException();
    }
}
