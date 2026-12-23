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

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import com.b3dgs.lionengine.graphics.PixelBuffer;
import com.b3dgs.lionengine.graphics.PngDecoder;
import com.b3dgs.lionengine.platform.WindowIcon;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The emblem of the game: a window of sand on a big wave, the board planted beside it.
 */
final class Emblem
{
    /** The largest drawing of the emblem. */
    static final ResourceKey LARGE = new ResourceKey("identity/emblem-64.png");

    /**
     * Create the icon of the window of the game.
     * 
     * @param resources The resources of the game.
     * @return The icon.
     * @throws UncheckedIOException If the emblem cannot be read.
     */
    static WindowIcon createIcon(Resources resources)
    {
        try (InputStream input = resources.open(LARGE))
        {
            final PixelBuffer emblem = new PngDecoder().decode(input);
            return new WindowIcon(emblem.getWidth(), emblem.getHeight(), emblem.copyPixels());
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Private constructor.
     */
    private Emblem()
    {
        throw new UnsupportedOperationException();
    }
}
