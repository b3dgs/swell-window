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
package com.b3dgs.swellwindow.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * Test {@link HudClock}: the time spent in the session and the time of the device.
 */
final class HudClockTest
{
    /**
     * Test how the times are written.
     */
    @Test
    void testTexts()
    {
        assertEquals("0:00", new HudClock(0, 0).getSpent());
        assertEquals("5:32", new HudClock(332, 0).getSpent());
        assertEquals("59:59", new HudClock(3599, 0).getSpent());
        assertEquals("1:05:07", new HudClock(3907, 0).getSpent());
        assertEquals("14:32", new HudClock(0, 872).getNow());
        assertEquals("06:05", new HudClock(0, 365).getNow());
    }

    /**
     * Test that both times are there from the first step on the sand, clear of the button that pauses, for a keyboard
     * and for a touch screen: the time played, and that of the device, that goes on while the beach waits.
     * 
     * @param touch If the player has a touch screen and no keyboard.
     */
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testScene(boolean touch)
    {
        final AtomicReference<LocalTime> now = new AtomicReference<>(LocalTime.of(23, 59, 59));
        try (PaddleRobot robot = new PaddleRobot(CareerSession.quick(Difficulty.ARCADE),
                                                 Strings.REFERENCE,
                                                 () -> touch))
        {
            final Hud hud = robot.getHud();
            hud.setTime(now::get);
            assertTrue(hud.getClock().isEmpty());
            robot.step(0.0, false, false);
            assertEquals(List.of("0:00", "23:59"), hud.getPainter().getTimes());
            for (int step = 0; step < 150; step++)
            {
                robot.step(1.0, false, false);
            }
            assertEquals((int) robot.getScene().getTime(), hud.getClock().orElseThrow().seconds());
            assertEquals(List.of("0:02", "23:59"), hud.getPainter().getTimes());
            now.set(LocalTime.of(0, 7));
            robot.draw();
            assertEquals(List.of("0:02", "00:07"), hud.getPainter().getTimes());
            assertEquals(List.of(), hud.getPainter().getCut());
        }
        assertFalse(HudClock.PANEL.overlaps(TouchButtons.PAUSE));
    }
}
