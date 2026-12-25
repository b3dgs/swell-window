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

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.ui.Contrast;

/**
 * Test {@link HudStyle}.
 */
final class HudStyleTest
{
    /**
     * Test that every color of a text of the interface of the session is read on its panels.
     */
    @Test
    void testTexts()
    {
        final int panel = Contrast.getGround("title-bar");
        for (final int color : new int[]
        {
            HudStyle.BRIGHT, HudStyle.GOOD, HudStyle.STRONG_TEXT, HudStyle.BAD_TEXT
        })
        {
            assertTrue(Contrast.of(color, panel) >= Contrast.TEXT, Integer.toHexString(color));
        }
        assertTrue(Contrast.of(HudStyle.EDGE, Contrast.getGround("button")) >= Contrast.TEXT);
    }
}
