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
package com.b3dgs.swellwindow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Utility;

/**
 * Test {@link ScreenLayout} and {@link ScreenArea}.
 */
final class ScreenLayoutTest
{
    /**
     * Test that every color of a text is read on what it is written on, a button that is off too.
     */
    @Test
    void testTexts()
    {
        for (final String ground : List.of("panel", "panel-inset"))
        {
            for (final int color : new int[]
            {
                ScreenLayout.INK, ScreenLayout.WARNING, ScreenLayout.FAINT
            })
            {
                assertTrue(Contrast.of(color, Contrast.getGround(ground)) >= Contrast.TEXT, ground);
            }
        }
        for (final String ground : List.of("button", "button-focused", "panel-selected"))
        {
            assertTrue(Contrast.of(ScreenLayout.INK, Contrast.getGround(ground)) >= Contrast.TEXT, ground);
        }
        assertTrue(Contrast.of(ScreenLayout.FAINT, Contrast.getGround("button-disabled")) >= Contrast.TEXT);
        assertTrue(Contrast.of(ScreenLayout.LIGHT, Contrast.getGround("title-bar")) >= Contrast.TEXT);
        assertTrue(Contrast.of(ScreenLayout.LIGHT, Contrast.getGround("button-pressed")) >= Contrast.TEXT);
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(ScreenLayout.class);
    }

    /**
     * Test the areas.
     */
    @Test
    void testArea()
    {
        final ScreenArea area = new ScreenArea(10, 20, 30, 40);
        assertEquals(new ScreenArea(12, 22, 26, 36), area.inset(2));
        assertEquals(new ScreenArea(9, 19, 32, 42), area.inset(-1));
        assertTrue(area.overlaps(new ScreenArea(39, 59, 5, 5)));
        assertFalse(area.overlaps(new ScreenArea(40, 20, 5, 5)));
        assertFalse(area.overlaps(new ScreenArea(0, 60, 50, 5)));
        assertTrue(area.contains(10.0, 20.0));
        assertTrue(area.contains(39.9, 59.9));
        assertFalse(area.contains(9.9, 30.0));
        assertFalse(area.contains(40.0, 30.0));
        assertFalse(area.contains(20.0, 19.9));
        assertFalse(area.contains(20.0, 60.0));
    }

    /**
     * Test that an area goes to the pixels of the interface, up and to the left, and stays where it is when on them.
     */
    @Test
    void testGrid()
    {
        final ScreenArea on = new ScreenArea(10, 20, 30, 40);
        assertEquals(on, on.onGrid());
        assertEquals(on, new ScreenArea(11, 21, 30, 40).onGrid());
        assertEquals(new ScreenArea(10, 20, 32, 40), new ScreenArea(11, 20, 31, 41).onGrid());
        assertEquals(new ScreenArea(-2, 0, 2, 2), new ScreenArea(-1, 1, 1, 1).onGrid());
        assertEquals(-4, ScreenArea.toGrid(-1, 4));
    }
}
