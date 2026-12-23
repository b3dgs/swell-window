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

    /** Start of the dawn: rose sand, steel blue water (REQ-02; added by the life run, PROPOSED). */
    static final LightTone DAWN = LightTone.of(0.86,
                                               new LightRamp(0x2E4270, 0x7C86A6, 0xFFE2D4),
                                               new LightRamp(0x4C3444, 0xB47668, 0xFFDEC8));
    /** The sun over the land in the middle of the dawn: copper (REQ-02; added by the life run, PROPOSED). */
    static final LightTone SUNRISE = LightTone.of(0.78,
                                                  new LightRamp(0x2B4F82, 0x86A0BE, 0xFFE6CC),
                                                  new LightRamp(0x503A3A, 0xC0845C, 0xFFE2BE));
    /** End of the dawn: a little gold is left (REQ-02; added by the life run, PROPOSED). */
    static final LightTone EARLY = SUNRISE.mix(LightTone.NEUTRAL, 0.7);
    /** Start of the evening: gold (REQ-02; added by the life run, PROPOSED). */
    static final LightTone GOLD = LightTone.of(0.62,
                                               new LightRamp(0x2A4C80, 0x74A0B8, 0xFFE8C4),
                                               new LightRamp(0x523A30, 0xC48650, 0xFFE0AC));
    /** The sun gets low: lilac water, orange sand (REQ-02; added by the life run, PROPOSED). */
    static final LightTone LOW_SUN = LightTone.of(0.74,
                                                  new LightRamp(0x34427C, 0xA088B0, 0xFFE6C4),
                                                  new LightRamp(0x503434, 0xC07844, 0xFFDEB0));
    /** The sun on the sea: copper everywhere (REQ-02; added by the life run, PROPOSED). */
    static final LightTone COPPER = LightTone.of(0.84,
                                                 new LightRamp(0x3E3674, 0xD0746C, 0xFFE2C0),
                                                 new LightRamp(0x4C2E30, 0xBA6638, 0xFFD8AC));
    /** End of the evening: deep violet, the last orange on the foam (REQ-02; added by the life run, PROPOSED). */
    static final LightTone DUSK = LightTone.of(0.92,
                                               new LightRamp(0x35265E, 0x98547A, 0xFFD6B8),
                                               new LightRamp(0x3A2238, 0x9A483A, 0xFFCCA4));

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
