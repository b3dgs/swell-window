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
package com.b3dgs.swellwindow.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.PaceTuning;
import com.b3dgs.swellwindow.sound.SoundTuning;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test the rules the numbers of {@link Tuning} must keep whatever their values.
 */
final class TuningTest
{
    /** Largest angle from the normal to the beach, in degrees. */
    private static final double HALF_TURN = 180.0;

    /**
     * Assert that numbers are over zero and strictly growing.
     * 
     * @param values The numbers.
     */
    private static void assertGrowing(double... values)
    {
        double previous = 0.0;
        for (final double value : values)
        {
            assertTrue(value > previous, value + " is not over " + previous);
            previous = value;
        }
    }

    /**
     * Assert that the spread of an error is given from nothing to the horizon, never falling.
     * 
     * @param days The leads, in days.
     * @param spreads The spread at each lead.
     */
    private static void assertSpread(List<Double> days, List<Double> spreads)
    {
        assertEquals(days.size(), spreads.size());
        assertEquals(0.0, days.get(0).doubleValue());
        assertEquals(0.0, spreads.get(0).doubleValue());
        assertEquals(Tuning.FORECAST_HORIZON, days.get(days.size() - 1).doubleValue());
        for (int i = 1; i < days.size(); i++)
        {
            assertTrue(days.get(i).doubleValue() > days.get(i - 1).doubleValue());
            assertTrue(spreads.get(i).doubleValue() >= spreads.get(i - 1).doubleValue());
        }
    }

    /**
     * Test that the volumes are volumes, and the sizes of the waves in order.
     */
    @Test
    void testSounds()
    {
        for (final double volume : new double[]
        {
            SoundTuning.SOUND_MASTER, SoundTuning.SOUND_SEA, SoundTuning.SOUND_SEA_CALM, SoundTuning.SOUND_SEA_ASHORE,
            SoundTuning.SOUND_WAVES, SoundTuning.SOUND_WAVE_LOW, SoundTuning.SOUND_SWASH, SoundTuning.SOUND_SURFER,
            SoundTuning.SOUND_STROKES, SoundTuning.SOUND_STEPS, SoundTuning.SOUND_DIVE, SoundTuning.SOUND_TUMBLE,
            SoundTuning.SOUND_TICKS
        })
        {
            assertTrue(volume > 0.0 && volume <= 1.0);
        }
        assertGrowing(SoundTuning.SOUND_WAVE_MEDIUM, SoundTuning.SOUND_WAVE_LARGE, SoundTuning.SOUND_WAVE_FULL);
        assertGrowing(SoundTuning.SOUND_NEAR, SoundTuning.SOUND_FAR);
        assertGrowing(SoundTuning.SOUND_PITCH, 0.5);
        assertTrue(SoundTuning.SOUND_WAVE_VOICES > 0);
    }

    /**
     * Test the rules of the interface: a warning before the exhaustion ends, a flash and a result that end before the
     * next wave, a hint before the gauge, a time to come up from a dive.
     */
    @Test
    void testInterface()
    {
        assertGrowing(EnergyTuning.ENERGY_BACK, ScreenTuning.HUD_ENERGY_LOW, 1.0);
        assertGrowing(ScreenTuning.HUD_BLINK_SECONDS, ScreenTuning.HUD_FLASH_SECONDS, Tuning.PERIOD_MID);
        assertGrowing(ScreenTuning.HUD_RESULT_SECONDS, Tuning.PERIOD_MID);
        assertGrowing(TimedAction.lead(0.0), ScreenTuning.HUD_HINT_AHEAD, ScreenTuning.HUD_HINT_SECONDS);
        assertGrowing(Tuning.TIMED_QUALITY_EDGE, ScreenTuning.HUD_GOOD, 1.0);
        assertGrowing(Tuning.VIEW_DIVE_UNDER, Tuning.PASS_DIVE_SECONDS);
        assertEquals(0, ScreenTuning.HUD_BUTTON_GAP % 2);
        assertGrowing(ScreenLayout.ICON, ScreenTuning.HUD_BUTTON);
    }

    /**
     * Test the rules of the screens: the days of a forecast in order, a beach quieter behind the screens, and the time
     * for an exhausted player to come back from the outer limit.
     */
    @Test
    void testScreens()
    {
        assertGrowing(Tuning.SCREEN_SURE_DAYS, Tuning.SCREEN_FAIR_DAYS, Tuning.FORECAST_HORIZON);
        assertGrowing(ScreenTuning.SCREEN_FAINT, 1.0);
        assertGrowing(ScreenTuning.SCREEN_SHADE, 1.0);
        assertGrowing(ScreenTuning.SCREEN_SOUND, 1.0);
        assertGrowing(ScreenTuning.SCREEN_FADE_SECONDS,
                      ScreenTuning.SCREEN_END_SECONDS,
                      ScreenTuning.SCREEN_TIRED_SECONDS);
        assertGrowing(ScreenLayout.ICON, ScreenTuning.SCREEN_PAUSE_BUTTON, ScreenTuning.HUD_BUTTON);
        final double farthest = Tuning.VIEW_HEIGHT / (double) Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
        final double way = farthest / (Tuning.PLAYER_PADDLE_SPEED * EnergyTuning.ENERGY_EXHAUSTED_SPEED);
        assertGrowing(1.0, PaceTuning.SCREEN_TIRED_MARGIN);
        assertGrowing(ScreenTuning.SCREEN_TIRED_SECONDS,
                      way * PaceTuning.SCREEN_TIRED_MARGIN,
                      PaceTuning.SCREEN_TIRED_SECONDS_MAX);
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Tuning.class);
        Utility.assertConstructorPrivate(PaceTuning.class);
    }

    /**
     * Test that the year is cut in whole seasons and that the slow changes are compressed.
     */
    @Test
    void testCalendar()
    {
        assertEquals(0, Tuning.CALENDAR_MONTHS % Season.values().length);
        assertTrue(Tuning.CALENDAR_MONTH_DAYS > 0);
        assertTrue(Tuning.CALENDAR_WINTER_MONTH >= 1 && Tuning.CALENDAR_WINTER_MONTH <= Tuning.CALENDAR_MONTHS);
        assertTrue(Tuning.CALENDAR_COMPRESSION > 1.0);
    }

    /**
     * Test that the frame holds whole cells alongshore, that the wet sand shows whatever the cell the waterline is in,
     * and that the dune stays in the view, behind the shoreline.
     */
    @Test
    void testView()
    {
        final int cell = 32;
        assertEquals(0, Tuning.VIEW_WIDTH % cell);
        assertEquals(0, cell % Tuning.VIEW_SCALE);
        assertTrue(Tuning.VIEW_RUN_UP >= 1.5 * cell / Tuning.VIEW_SCALE);
        assertTrue(Tuning.VIEW_DUNE_FOOT + Tuning.VIEW_DUNE_WANDER < 0.0);
        assertTrue(Tuning.VIEW_DUNE_FOOT > -Tuning.VIEW_LAND);
        assertGrowing(Tuning.VIEW_TIDE_STEP, Tuning.TIDE_HALF_RANGE);
        assertTrue(Tuning.VIEW_DAY >= 0);
        assertEquals(0, Tuning.VIEW_WIDTH % Tuning.VIEW_WAVE_COLUMN);
        assertGrowing(Tuning.VIEW_WAVE_TIDE_STEP, Tuning.VIEW_TIDE_STEP);
        assertGrowing(Tuning.VIEW_LINE_OUTER, 1.0);
        assertGrowing(Tuning.VIEW_FOAM_LEFT, 1.0);
        assertGrowing(Tuning.VIEW_REFORMED, 1.0);
        assertGrowing(Tuning.VIEW_SWASH_RISE, 1.0);
    }

    /**
     * Test that the bounds of the classes are in order.
     */
    @Test
    void testClasses()
    {
        assertGrowing(Tuning.PERIOD_MID, Tuning.PERIOD_GROUND);
        assertGrowing(Tuning.WIND_LIGHT, Tuning.WIND_MODERATE, Tuning.WIND_STRONG);
        assertGrowing(Tuning.WIND_CROSS_ANGLE, Tuning.WIND_OFFSHORE_ANGLE, HALF_TURN);
    }

    /**
     * Test the rules of the weather: the drifts divide the year, a regime lasts longer than its change, the longest
     * waves come first, and the hours of the breezes are in order in the day.
     */
    @Test
    void testWeather()
    {
        assertEquals(0, Calendar.DAYS_PER_YEAR % Tuning.WATER_DRIFT_DAYS);
        assertEquals(0, Calendar.DAYS_PER_YEAR % Tuning.AIR_DRIFT_DAYS);
        assertGrowing(Tuning.SYNOPTIC_CHANGE_HOURS / 24.0, Tuning.SYNOPTIC_DAYS_MIN, Tuning.SYNOPTIC_DAYS_MAX);
        assertGrowing(Tuning.SWELL_TAIL, 1.0, Tuning.SWELL_FORERUNNER);
        assertGrowing(Tuning.SWELL_REST_HEIGHT, Tuning.SWELL_FLAT_HEIGHT, Tuning.SWELL_HEIGHT_MAX);
        assertGrowing(1.0 - Tuning.SWELL_GAP_SPREAD, 1.0);
        assertGrowing(1.0 - Tuning.SWELL_DISTANCE_SPREAD, 1.0);
        assertGrowing(1.0 - Tuning.SWELL_STORM_SPREAD, 1.0);
        assertGrowing(Tuning.BREEZE_LAND_START_HOUR, Tuning.BREEZE_LAND_END_HOUR);
        assertGrowing(Tuning.BREEZE_SEA_HOUR_MIN,
                      Tuning.BREEZE_SEA_HOUR,
                      Tuning.BREEZE_SEA_HOUR_MAX,
                      Tuning.BREEZE_SEA_FADE_HOUR,
                      Tuning.BREEZE_SEA_END_HOUR,
                      24.0);
        assertGrowing(Tuning.WATER_COLD, Tuning.WATER_WARM);
    }

    /**
     * Test the rules of the banks and the waves: the bounds are in order, the bars stay over the outer bed and the
     * slopes over its slope.
     */
    @Test
    void testBanks()
    {
        assertGrowing(Tuning.BANK_DISTANCE_MIN,
                      Tuning.BANK_DISTANCE_BUILT,
                      Tuning.BANK_DISTANCE_MAX,
                      Tuning.BEACH_OUTER_LINE);
        assertGrowing(Tuning.BANK_CREST_MIN, Tuning.BANK_CREST_BUILT, Tuning.BANK_CREST_MAX);
        assertTrue(Tuning.BANK_CREST_MIN < Tuning.BEACH_OUTER_SLOPE * Tuning.BANK_DISTANCE_MIN);
        assertTrue(Tuning.BANK_CREST_MAX < Tuning.BEACH_OUTER_SLOPE * Tuning.BANK_DISTANCE_MAX);
        assertGrowing(Tuning.BEACH_OUTER_SLOPE, Tuning.BANK_SLOPE_STRAIGHT, Tuning.BANK_SLOPE_FORMED);
        assertGrowing(Tuning.BEACH_OUTER_SLOPE, Tuning.BEACH_FACE_SLOPE);
        assertGrowing(Tuning.BANK_POWER_CALM, Tuning.BANK_POWER_STORM, Tuning.BANK_POWER_FULL);
        assertGrowing(Tuning.BREAKER_PLUNGING, Tuning.BREAKER_SURGING);
        assertGrowing(RatingBounds.RATING_POOR, RatingBounds.RATING_GOOD, 1.0);
        assertGrowing(Tuning.SET_WAVES_MIN, Tuning.SET_WAVES_MAX);
        assertGrowing(Tuning.SET_LULL_MIN, Tuning.SET_LULL_MAX);
        assertGrowing(1.0 + Tuning.SET_HEIGHT_SPREAD, Tuning.SET_LARGEST_MIN, Tuning.SET_LARGEST_MAX);
        assertGrowing(Tuning.RIP_HOURS, Tuning.TIDE_PERIOD_HOURS / 2.0);
    }

    /**
     * Test the rules of the forecast: a spread for each lead given, from nothing and never falling, up to the horizon.
     */
    @Test
    void testForecast()
    {
        assertSpread(Tuning.FORECAST_ARRIVAL_DAYS, Tuning.FORECAST_ARRIVAL);
        assertSpread(Tuning.FORECAST_DAYS, Tuning.FORECAST_HEIGHT);
        assertSpread(Tuning.FORECAST_DAYS, Tuning.FORECAST_PERIOD);
        assertSpread(Tuning.FORECAST_DAYS, Tuning.FORECAST_DIRECTION);
        assertSpread(Tuning.FORECAST_DAYS, Tuning.FORECAST_WIND);
        assertSpread(Tuning.FORECAST_WIND_DAYS, Tuning.FORECAST_WIND_TIME);
        assertSpread(Tuning.FORECAST_DAYS, Tuning.FORECAST_WATER);
        assertSpread(Tuning.FORECAST_DAYS, Tuning.FORECAST_AIR);
        assertGrowing(Tuning.FORECAST_GROUND, Tuning.FORECAST_SHORT);
        assertGrowing(Tuning.FORECAST_BREEZE_MIN, Tuning.FORECAST_BREEZE_MAX);
        assertGrowing(Tuning.FORECAST_BREEZE_EDGE, 1.0 / 2.0);
    }

    /**
     * Test that the widest swings of the tide stay within the bounds of the coefficient, and that the first high water
     * is within the first period.
     */
    @Test
    void testTide()
    {
        assertGrowing(Tuning.TIDE_COEFFICIENT_MIN, Tuning.TIDE_COEFFICIENT_MEAN, Tuning.TIDE_COEFFICIENT_MAX);
        assertGrowing(Tuning.TIDE_SWING_SOLSTICE, Tuning.TIDE_SWING_EQUINOX);
        assertTrue(Tuning.TIDE_COEFFICIENT_MEAN - Tuning.TIDE_SWING_EQUINOX >= Tuning.TIDE_COEFFICIENT_MIN);
        assertTrue(Tuning.TIDE_COEFFICIENT_MEAN + Tuning.TIDE_SWING_EQUINOX <= Tuning.TIDE_COEFFICIENT_MAX);
        assertTrue(Tuning.TIDE_FIRST_HIGH_HOURS >= 0.0);
        assertTrue(Tuning.TIDE_FIRST_HIGH_HOURS < Tuning.TIDE_PERIOD_HOURS);
        assertGrowing(Tuning.TIDE_HALF_RANGE);
    }
}
