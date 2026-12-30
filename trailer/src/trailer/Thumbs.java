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
package trailer;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;

/**
 * Small pictures of a scouting run, one file each, named after their step.
 */
final class Thumbs
{
    /** The folder, <code>null</code> to keep none. */
    static File folder;
    /** The divisor of the size. */
    static int divisor = 2;

    static void add(int[] pixels, long step)
    {
        if (folder == null)
        {
            return;
        }
        final int w = Rig.WIDTH / divisor;
        final int h = Rig.HEIGHT / divisor;
        final BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++)
        {
            for (int x = 0; x < w; x++)
            {
                image.setRGB(x, y, pixels[y * divisor * Rig.WIDTH + x * divisor]);
            }
        }
        try
        {
            ImageIO.write(image, "png", new File(folder, String.format("t%06d.png", Long.valueOf(step))));
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    private Thumbs()
    {
        throw new UnsupportedOperationException();
    }
}
