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
package com.b3dgs.swellwindow.crowd;

import java.util.List;
import java.util.Set;

/**
 * The numbers of the crowd of the spots. The owner asked on 2026-12-26 for 0 to 10 other surfers, by the date, the week
 * end and the quality of the day, and for bathers in summer at the town, many from 14 to 18 hours; the numbers are
 * {@code PROPOSED}.
 */
public final class CrowdTuning
{
    /** Most other surfers in the water of a spot. */
    public static final int SURFERS = 10;
    /** Most bathers at the town. */
    public static final int BATHERS = 40;

    /** Number of surfers of the coast, that come or not. */
    public static final int REGULARS = 26;
    /** Those at home at the town: the others by the fame of their spot. */
    static final int REGULARS_TOWN = 12;
    /** Fewest at home at a spot. */
    static final int REGULARS_FAR = 2;
    /** Skill under which a surfer learns, on a large and soft board. */
    static final double REGULARS_LEARNS = 0.3;
    /** Skill from which it has the board of the best ones. */
    static final double REGULARS_GOOD = 0.65;
    /** How much less one of another spot comes, as a difference of skill. */
    static final double REGULARS_AWAY = 0.25;
    /** How much the luck of the day changes who comes, as a difference of skill. */
    static final double REGULARS_LUCK = 0.35;

    /** Fewest surfers of a session worth a look from the sand. */
    static final int SHOW_SURFERS = 3;
    /** Least mean skill of the surfers of such a session, from 0 to 1. */
    static final double SHOW_SKILL = 0.6;
    /** Least quality of the waves of such a session, from 0 to 1. */
    static final double SHOW_QUALITY = 0.5;

    /** Public holidays, each a month times 100 and a day of it. */
    static final Set<Integer> HOLIDAYS = Set.of(101, 501, 508, 714, 815, 1101, 1111, 1225);
    /** First month of the summer holidays of the schools. */
    static final int SCHOOL_FIRST = 7;
    /** Last month of the summer holidays of the schools. */
    static final int SCHOOL_LAST = 8;

    /** Part of the surfers that come on a work day, from 0 to 1. */
    static final double DAY_WORK = 0.55;
    /** Part that come on a work day once the work is over, from 0 to 1. */
    static final double DAY_EVENING = 0.8;
    /** Part that come on a work day of the summer holidays, from 0 to 1. */
    static final double DAY_SCHOOL = 0.9;
    /** Hour from which the work is over. */
    static final double WORK_END = 17.0;
    /** How much the best waves make up for a work day, from 0 to 1. */
    static final double BEST_PULL = 0.6;

    /** Part of the surfers of the summer that come in winter, spring, summer and autumn, from 0 to 1. */
    static final List<Double> SEASONS = List.of(0.6, 0.85, 1.0, 0.9);

    /** Surfers in the water by hour, a part of the most of the day: the hour, then the part. */
    static final double[][] SURF_HOURS = {{5.5, 0.0}, {6.5, 0.4}, {8.0, 0.65}, {10.0, 0.95}, {12.5, 0.75},
                                          {14.5, 0.95}, {16.0, 1.0}, {18.0, 0.9}, {19.5, 0.55}, {21.0, 0.0}};
    /** Bathers by hour, a part of the most of the day: the hour, then the part. */
    static final double[][] BATHE_HOURS = {{8.5, 0.0}, {10.0, 0.15}, {12.0, 0.35}, {13.5, 0.6}, {14.0, 0.95},
                                           {16.0, 1.0}, {18.0, 0.95}, {18.5, 0.45}, {20.0, 0.1}, {21.0, 0.0}};

    /** Breaking height under which nobody surfs, in meters. */
    static final double HEIGHT_MIN = 0.4;
    /** Breaking height from which all who want to do, in meters. */
    static final double HEIGHT_LOW = 0.7;
    /** Breaking height from which some stay on the sand, in meters. */
    static final double HEIGHT_HIGH = 2.4;
    /** Breaking height from which nobody goes out, in meters. */
    static final double HEIGHT_MAX = 4.0;
    /** Part of the surfers that come for waves the wind spoils, from 0 to 1. */
    static final double WISH_SPOILED = 0.2;
    /** Part that come for clean waves that do not open, from 0 to 1. */
    static final double WISH_POOR = 0.55;
    /** Rating of the best bank that brings them all, from 0 to 1. */
    static final double WISH_FULL = 0.65;
    /** How much the luck of the day changes the number of surfers, as a part of it. */
    static final double LUCK_PART = 0.25;
    /** How much it changes it whatever the number, in surfers. */
    static final double LUCK_MORE = 0.7;

    /** Mean skill of the surfers of the town on a poor day, from 0 to 1. */
    static final double SKILL_TOWN = 0.3;
    /** Mean skill, more than at the town, of those of a spot nobody knows, from 0 to 1. */
    static final double SKILL_QUIET = 0.25;
    /** Mean skill added by the best waves, from 0 to 1. */
    static final double SKILL_QUALITY = 0.25;
    /** Mean skill added by the biggest waves, that keep the beginners on the sand, from 0 to 1. */
    static final double SKILL_SIZE = 0.3;
    /** Breaking height from which the beginners start to stay on the sand, in meters. */
    static final double SKILL_LOW = 0.9;
    /** Breaking height from which they all do, in meters. */
    static final double SKILL_HIGH = 2.2;
    /** Highest mean skill, from 0 to 1. */
    static final double SKILL_MAX = 0.95;

    /** Part of the bathers that come on a work day out of the holidays, from 0 to 1. */
    static final double BATHE_WORK = 0.4;
    /** Part that come on a work day of the summer holidays, from 0 to 1. */
    static final double BATHE_SCHOOL = 0.75;
    /** Air under which nobody bathes, in degrees Celsius. */
    static final double AIR_COLD = 17.0;
    /** Air from which all do, in degrees Celsius. */
    static final double AIR_WARM = 23.0;
    /** Water under which nobody bathes, in degrees Celsius. */
    static final double WATER_COLD = 15.0;
    /** Water from which all do, in degrees Celsius. */
    static final double WATER_WARM = 19.0;
    /** Wind from which the sand starts to fly on the bathers, in knots. */
    static final double WIND_LOW = 12.0;
    /** Wind from which none stays, in knots. */
    static final double WIND_HIGH = 24.0;
    /** Part of the bathers the thickest fog keeps home, from 0 to 1. */
    static final double FOG_LOSS = 0.9;
    /** How much the luck of the day changes the number of bathers, as a part of it. */
    static final double BATHE_LUCK = 0.15;

    /**
     * Private constructor.
     */
    private CrowdTuning()
    {
        throw new UnsupportedOperationException();
    }
}
