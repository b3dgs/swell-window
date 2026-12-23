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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Season}.
 */
final class SeasonTest
{
    /**
     * Test that winter opens on its month and that the seasons follow each other, each on its whole months, across the
     * end of the year.
     */
    @Test
    void testMonths()
    {
        assertEquals(Tuning.CALENDAR_WINTER_MONTH, Season.WINTER.getFirstMonth());
        int month = Tuning.CALENDAR_WINTER_MONTH;
        for (final Season season : Season.values())
        {
            assertEquals(month, season.getFirstMonth());
            for (int i = 0; i < Season.MONTHS; i++)
            {
                assertSame(season, Season.of(month));
                month = month % Tuning.CALENDAR_MONTHS + 1;
            }
        }
        assertEquals(Tuning.CALENDAR_WINTER_MONTH, month);
    }

    /**
     * Test that the months out of the year are refused.
     */
    @Test
    void testMonthOutOfYear()
    {
        assertThrows(IllegalArgumentException.class, () -> Season.of(0));
        assertThrows(IllegalArgumentException.class, () -> Season.of(Tuning.CALENDAR_MONTHS + 1));
    }
}
