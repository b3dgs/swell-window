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

/**
 * The numbers of the progress of the surfer (REQ-04), in the form of {@code Tuning}. All were added by the polish run
 * of 2026-12-24 and are PROPOSED. A session of 12 waves, 9 manoeuvres and 10 minutes opens the floater after 11 of
 * them, the tube after 24 and the aerial after 55, close to one year.
 */
public final class ProgressTuning
{
    /**
     * Part of what is left to learn that a wave ridden gives to the technical level, without unit (REQ-04; added by the
     * polish run, PROPOSED).
     */
    public static final double LEVEL_WAVE = 0.0006;
    /**
     * Part of what is left to learn that a manoeuvre done gives to the technical level, without unit (REQ-04; added by
     * the polish run, PROPOSED).
     */
    public static final double LEVEL_MANOEUVRE = 0.0004;
    /**
     * Part of what is left to gain that a minute in the water gives to the endurance, without unit (REQ-04; added by
     * the polish run, PROPOSED): from 30% to about 60% in 60 sessions of 10 minutes.
     */
    public static final double ENDURANCE_MINUTE = 0.001;
    /** Days without a session that cost nothing (REQ-04; added by the polish run, PROPOSED). */
    public static final int FADE_DAYS = 7;
    /**
     * What each day without a session takes after them from the technical level and from the endurance, from 0 to 1,
     * never under those of a new game (REQ-04; added by the polish run, PROPOSED).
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
