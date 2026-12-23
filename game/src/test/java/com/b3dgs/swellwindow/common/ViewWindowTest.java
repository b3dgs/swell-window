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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.render.Viewport;

/**
 * Test {@link ViewWindow}.
 */
final class ViewWindowTest
{
    /** Width of the frame, in pixels. */
    private static final int WIDTH = 1280;
    /** Height of the frame, in pixels. */
    private static final int HEIGHT = 720;
    /** Precision of the places, in pixels. */
    private static final double PRECISION = 1.0E-3;

    /** The window. */
    private final ViewWindow window = new ViewWindow(WIDTH, HEIGHT);

    /**
     * Assert the part of the beach in view.
     * 
     * @param left The first column.
     * @param top The first row.
     * @param width The number of columns.
     * @param height The number of rows.
     */
    private void assertWindow(int left, int top, int width, int height)
    {
        assertEquals(left, window.getLeft());
        assertEquals(top, window.getTop());
        assertEquals(width, window.getWidth());
        assertEquals(height, window.getHeight());
    }

    /**
     * Test the window before the first look.
     */
    @Test
    void testStart()
    {
        assertWindow(0, 0, WIDTH, HEIGHT);
        assertEquals(new Viewport(0, 0, WIDTH, HEIGHT), window.getViewport());
        assertEquals(12.0, window.toViewportX(12.3));
        assertEquals(41.0, window.toViewportY(40.6));
    }

    /**
     * Test that without zoom a pixel of the beach is one of the frame, a place just before a pixel being on it.
     */
    @Test
    void testNoZoom()
    {
        window.look(1236.0 - 1.0E-9, -1.0E-9, 1.0);

        assertWindow(1236, 0, WIDTH, HEIGHT);
        assertEquals(new Viewport(0, 0, WIDTH, HEIGHT), window.getViewport());
    }

    /**
     * Test that a view twice as large moves by half a pixel of the beach, the first one being cut, and that the
     * viewport stays the same object while nothing changes.
     */
    @Test
    void testTwice()
    {
        window.look(100.0, 30.0, 2.0);
        assertWindow(100, 30, WIDTH / 2, HEIGHT / 2);
        assertEquals(new Viewport(0, 0, WIDTH, HEIGHT, 2.0F), window.getViewport());

        window.look(100.5, 30.0, 2.0);
        assertWindow(100, 30, WIDTH / 2 + 1, HEIGHT / 2);
        final Viewport cut = window.getViewport();
        assertEquals(new Viewport(-1, 0, WIDTH + 1, HEIGHT, 2.0F), cut);
        assertEquals(10.5, window.toViewportX(20.0));
        window.look(100.5, 30.0, 2.0);
        assertSame(cut, window.getViewport());

        window.look(101.0, 30.5, 2.0);
        assertWindow(101, 30, WIDTH / 2, HEIGHT / 2 + 1);
        assertEquals(new Viewport(0, -1, WIDTH, HEIGHT + 1, 2.0F), window.getViewport());
    }

    /**
     * Test that at any zoom the first pixel is at the edge of the frame or cut by it, that the view covers the frame,
     * and that a place is drawn at its pixel of the frame.
     */
    @Test
    void testAnyZoom()
    {
        final RandomSource random = new RandomSource(5L);
        for (int look = 0; look < 1000; look++)
        {
            final double x = random.nextDouble() * 2000.0;
            final double y = random.nextDouble() * 300.0;
            final double zoom = 1.0 + random.nextDouble();
            window.look(x, y, zoom);

            final Viewport viewport = window.getViewport();
            assertTrue(viewport.x() <= 0 && viewport.x() > -zoom - 1.0, viewport.toString());
            assertTrue(viewport.y() <= 0 && viewport.y() > -zoom - 1.0, viewport.toString());
            assertTrue(viewport.x() + window.getWidth() * zoom >= WIDTH - PRECISION);
            assertTrue(viewport.y() + window.getHeight() * zoom >= HEIGHT - PRECISION);
            assertEquals((window.getLeft() - x) * zoom, viewport.x(), 1.0 + PRECISION);
            assertEquals((window.getTop() - y) * zoom, viewport.y(), 1.0 + PRECISION);
            assertEquals(640.0, viewport.x() + window.toViewportX(640.2) * viewport.zoom(), PRECISION);
            assertEquals(504.0, viewport.y() + window.toViewportY(503.8) * viewport.zoom(), PRECISION);
        }
    }
}
