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
package com.b3dgs.swellwindow.light;

import java.util.List;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the light of the hour (REQ-02, REQ-05), beside those of {@link Tuning}, whose file is full. The design
 * states none of them: all are added by the life run, {@code PROPOSED}.
 */
public final class LightTuning
{
    /** Time the light takes to follow a jump of the clock, in seconds (REQ-05; added by the life run, PROPOSED). */
    public static final double LIGHT_SECONDS = 6.0;
    /** Change of the hour in a step that is a jump, in hours (REQ-05; added by the life run, PROPOSED). */
    public static final double LIGHT_JUMP = 0.1;

    /** Time the wind drawn takes to follow the rules, in seconds (REQ-06; added by the life run, PROPOSED). */
    public static final double WIND_FOLLOW = 3.0;
    /** Way of the water in a second for a knot, in meters (REQ-06; added by the life run, PROPOSED). */
    public static final double WIND_DRIFT = 0.9;
    /** Distance from the shore of a whole wind from the land, in meters (REQ-06; added by the life run, PROPOSED). */
    public static final double WIND_FETCH = 170.0;
    /** Pixels after which the gusts are the same again (REQ-06; added by the life run, PROPOSED). */
    public static final int WIND_PERIOD = 2560;

    /** Side of the part of the water that has a streak, in pixels (REQ-06; added by the life run, PROPOSED). */
    public static final int STREAK_CELL = 40;
    /** Life of a streak, in seconds (REQ-06; added by the life run, PROPOSED). */
    public static final double STREAK_SECONDS = 1.4;
    /** Share of the places with a streak between two gusts (REQ-06; added by the life run, PROPOSED). */
    public static final double STREAK_LEAST = 0.3;
    /** Share a gust adds to it (REQ-06; added by the life run, PROPOSED). */
    public static final double STREAK_GUST = 1.0;
    /** How much the streaks are short, in sizes (REQ-06; added by the life run, PROPOSED). */
    public static final double STREAK_SHORT = 0.9;
    /** Least depth under a streak, in meters (REQ-06; added by the life run, PROPOSED). */
    public static final double STREAK_DEPTH = 0.8;

    /** Wind that raises the most white caps, in knots (REQ-06; added by the life run, PROPOSED). */
    public static final double CAP_FULL = 28.0;
    /** Side of the part of the water that has a white cap, in pixels (REQ-06; added by the life run, PROPOSED). */
    public static final int CAP_CELL = 52;
    /** Life of a white cap, in seconds (REQ-06; added by the life run, PROPOSED). */
    public static final double CAP_SECONDS = 1.8;
    /** Part of the way of the wind a white cap goes (REQ-06; added by the life run, PROPOSED). */
    public static final double CAP_PACE = 0.4;
    /** Share of the places with a white cap, at most (REQ-06; added by the life run, PROPOSED). */
    public static final double CAP_MOST = 0.7;
    /** Least depth under a white cap, in meters (REQ-06; added by the life run, PROPOSED). */
    public static final double CAP_DEPTH = 2.0;

    /** Wind from the land that tears the most spray, in knots (REQ-06; added by the life run, PROPOSED). */
    public static final double SPRAY_FULL = 11.0;
    /** Columns of a wave that share a plume (REQ-06; added by the life run, PROPOSED). */
    public static final int CREST_COLUMNS = 4;
    /** Share of a wave that crumbles before the break, at most (REQ-06; added by the life run, PROPOSED). */
    public static final double CRUMB_MOST = 0.45;
    /** Life of a plume, in seconds (REQ-06; added by the life run, PROPOSED). */
    public static final double SPRAY_SECONDS = 0.7;
    /** Time from the break to the last plume, in seconds (REQ-06; added by the life run, PROPOSED). */
    public static final double SPRAY_AGE = 7.0;
    /** Share of the plumes a new break has over the wind (REQ-06; added by the life run, PROPOSED). */
    public static final double SPRAY_MORE = 0.4;
    /** Height of a wave with long plumes, in meters (REQ-06; added by the life run, PROPOSED). */
    public static final double SPRAY_HEIGHT = 1.4;
    /** Height of the top of a wave over its place, in pixels (REQ-06; added by the life run, PROPOSED). */
    public static final double SPRAY_RISE = 8.0;

    /** Start of the dawn: rose sky on a pale slate sea, pink sand (REQ-02; the feel run, PROPOSED). */
    static final LightTone DAWN = LightTone.of(0.94,
                                               new LightRamp(0x2C3560, 0x9A88AE, 0xFFE2DA),
                                               new LightRamp(0x4A2C44, 0xD07C74, 0xFFD0BC));
    /** The sun over the land in the middle of the dawn: rose copper (REQ-02; the feel run, PROPOSED). */
    static final LightTone SUNRISE = LightTone.of(0.92,
                                                  new LightRamp(0x33406E, 0xBE8AA6, 0xFFE4C6),
                                                  new LightRamp(0x522F30, 0xD8844E, 0xFFD8A4));
    /** End of the dawn: gold, still far from the day (REQ-02; the feel run, PROPOSED). */
    static final LightTone EARLY = LightTone.of(0.66,
                                                new LightRamp(0x2C5290, 0x88A0D0, 0xFFF0DA),
                                                new LightRamp(0x54382E, 0xD8985A, 0xFFE4B4));
    /** Start of the evening: deep gold, the sea of copper (REQ-02; the feel run, PROPOSED). */
    static final LightTone GOLD = LightTone.of(0.92,
                                               new LightRamp(0x3A3264, 0xC87470, 0xFFE2B0),
                                               new LightRamp(0x4E281C, 0xC46A2A, 0xFFDCA4));
    /** The sun gets low: burnt orange (REQ-02; the feel run, PROPOSED). */
    static final LightTone LOW_SUN = LightTone.of(0.94,
                                                  new LightRamp(0x3A2A60, 0xBE6664, 0xFFD69E),
                                                  new LightRamp(0x48201C, 0xBA5422, 0xFFD29E));
    /** The sun on the sea: red copper everywhere (REQ-02; the feel run, PROPOSED). */
    static final LightTone COPPER = LightTone.of(0.96,
                                                 new LightRamp(0x36205A, 0xB04C5C, 0xFFC490),
                                                 new LightRamp(0x401C20, 0xA84022, 0xFFC89E));
    /** End of the evening: deep violet, the last orange on the foam (REQ-02; the feel run, PROPOSED). */
    static final LightTone DUSK = LightTone.of(0.98,
                                               new LightRamp(0x24184A, 0x7C3C6C, 0xFCBA9E),
                                               new LightRamp(0x2A1630, 0x763034, 0xFAC8A2));

    /**
     * Part of its own color that a paint keeps in the whole light, that of a board or of a wetsuit, from 0 to 1
     * (REQ-02, REQ-11; the review run, PROPOSED). The sand, the sea, the foam and the skin are no paint: they keep
     * none.
     */
    static final double PAINT_KEPT = 0.45;

    /** The light by the hour, those between two are mixed (REQ-05; added by the life run, PROPOSED). */
    static final List<LightKey> HOURS = List.of(new LightKey(Tuning.CALENDAR_DAWN_HOUR, DAWN),
                                                new LightKey(Tuning.CALENDAR_DAWN_HOUR + 1.0, SUNRISE),
                                                new LightKey(Tuning.CALENDAR_DAWN_HOUR + 2.0, EARLY),
                                                new LightKey(Tuning.CALENDAR_MORNING_HOUR, LightTone.NEUTRAL),
                                                new LightKey(Tuning.CALENDAR_AFTERNOON_HOUR + 2.0, LightTone.NEUTRAL),
                                                new LightKey(Tuning.CALENDAR_EVENING_HOUR, GOLD),
                                                new LightKey(Tuning.CALENDAR_EVENING_HOUR + 0.5, LOW_SUN),
                                                new LightKey(Tuning.CALENDAR_EVENING_HOUR + 1.0, COPPER),
                                                new LightKey(Tuning.CALENDAR_EVENING_HOUR + 2.0, DUSK));

    /**
     * Private constructor.
     */
    private LightTuning()
    {
        throw new UnsupportedOperationException();
    }
}
