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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.platform.WindowIcon;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.ResourceProvider;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Utility;

/**
 * Test {@link Emblem}.
 */
final class EmblemTest
{
    /** Size of the largest drawing, in pixels. */
    private static final int SIZE = 64;

    /**
     * A folder whose files cannot be read.
     */
    private static final class Broken implements ResourceProvider
    {
        @Override
        public boolean has(ResourceKey key)
        {
            return true;
        }

        @Override
        public InputStream open(ResourceKey key)
        {
            return new InputStream()
            {
                @Override
                public int read() throws IOException
                {
                    throw new IOException(key.toString());
                }
            };
        }

        @Override
        public boolean isWritable()
        {
            return false;
        }

        @Override
        public OutputStream openWrite(ResourceKey key)
        {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Emblem.class);
    }

    /**
     * Test that the icon is the emblem: transparent in its corners, with the red of the board, the white of the wave
     * and the sand of the border.
     */
    @Test
    void testIcon()
    {
        final WindowIcon icon = Emblem.createIcon(Game.createResources());

        assertEquals(SIZE, icon.getWidth());
        assertEquals(SIZE, icon.getHeight());
        final int[] pixels = icon.getPixels();
        assertEquals(0, pixels[0]);
        assertEquals(0, pixels[pixels.length - 1]);
        assertEquals(0xFFEC5C46, pixels[30 * SIZE + 7]);
        assertEquals(0xFFFAFDFC, pixels[8 * SIZE + 42]);
        assertEquals(0xFFE9D2A0, pixels[30 * SIZE + 60]);
    }

    /**
     * Test that an emblem that cannot be read is an error.
     */
    @Test
    void testUnreadable()
    {
        final Resources resources = new Resources(new Broken());

        assertThrows(UncheckedIOException.class, () -> Emblem.createIcon(resources));
    }
}
