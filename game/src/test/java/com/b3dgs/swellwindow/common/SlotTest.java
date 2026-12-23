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

import org.junit.jupiter.api.Test;

/**
 * Test {@link Slot}.
 */
final class SlotTest
{
    /**
     * Test that each slot starts at its hour and lasts a session.
     */
    @Test
    void testHours()
    {
        assertEquals(Tuning.CALENDAR_DAWN_HOUR * Calendar.SECONDS_PER_HOUR, Slot.DAWN.getStart());
        assertEquals(Tuning.CALENDAR_MORNING_HOUR * Calendar.SECONDS_PER_HOUR, Slot.MORNING.getStart());
        assertEquals(Tuning.CALENDAR_AFTERNOON_HOUR * Calendar.SECONDS_PER_HOUR, Slot.AFTERNOON.getStart());
        assertEquals(Tuning.CALENDAR_EVENING_HOUR * Calendar.SECONDS_PER_HOUR, Slot.EVENING.getStart());
        for (final Slot slot : Slot.values())
        {
            assertEquals(Tuning.CALENDAR_SESSION_HOURS * Calendar.SECONDS_PER_HOUR, slot.getDuration());
        }
    }

    /**
     * Test that the slots are in order in the day, without overlap.
     */
    @Test
    void testOrder()
    {
        double end = 0.0;
        for (final Slot slot : Slot.values())
        {
            assertTrue(slot.getStart() >= end, slot.name());
            end = slot.getStart() + slot.getDuration();
        }
        assertTrue(end <= Calendar.SECONDS_PER_DAY);
    }
}
