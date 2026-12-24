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
package com.b3dgs.swellwindow.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearWarning;

/**
 * Test the wear of the equipment over the sessions of a game (REQ-11).
 */
final class GearSeasonTest
{
    /** An average player: two presses in three are right. */
    private static final double AVERAGE = 2.0 / 3.0;
    /** Lowest waves worth a session, in meters. */
    private static final double LEAST = 0.7;
    /** Highest waves of a careful player, in meters. */
    private static final double MOST = 2.2;

    /**
     * Test the first two weeks of a new game: the equipment wears a little, nothing is to be bought but some wax, and
     * the same weeks give the same equipment.
     */
    @Test
    void testFirstWeeks()
    {
        final GearSeason season = new GearSeason(Difficulty.ARCADE, AVERAGE, 4.0);
        season.play(14, LEAST, MOST);
        final Gear gear = season.getCareer().getGear();
        assertTrue(season.getSessions() > 1, season.toString());
        assertEquals(season.getBought(GearKind.WAX) * 5, season.getPaid(), season.toString());
        for (final GearKind kind : new GearKind[] {GearKind.BOARD, GearKind.LEASH, GearKind.SUIT})
        {
            final double state = gear.getSet().get(kind).map(GearItem::state).orElseThrow().doubleValue();
            assertTrue(state < 1.0 && state > 0.7, season.toString());
        }
        assertTrue(GearWarning.of(gear.getSet().without(GearKind.WAX), season.getCareer().getWater())
                              .stream()
                              .noneMatch(GearWarning.BOARD_DAMAGED::equals));

        final GearSeason again = new GearSeason(Difficulty.ARCADE, AVERAGE, 4.0);
        again.play(14, LEAST, MOST);
        assertEquals(season.getCareer().getState(), again.getCareer().getState());
    }

    /**
     * Play a whole year in each difficulty, to measure how long each piece lasts and what it costs. It takes some
     * minutes: only with <code>-DgearSeason=true</code>.
     * 
     * @param difficulty The difficulty.
     * @param reporter Where the measure is told.
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @EnabledIfSystemProperty(named = "gearSeason", matches = "true")
    void testYear(Difficulty difficulty, TestReporter reporter)
    {
        final GearSeason season = new GearSeason(difficulty, AVERAGE, 12.0);
        season.play(360, LEAST, MOST);
        assertTrue(season.getPaid() < season.getEarned() / 2, season.toString());
        assertTrue(season.getBought(GearKind.BOARD) > 0, season.toString());
        assertTrue(season.getBought(GearKind.WAX) > 0, season.toString());
        reporter.publishEntry("year", season.toString());
    }
}
