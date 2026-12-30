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

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.editor.ViewPlatform;
import com.b3dgs.lionengine.platform.Platform;

/**
 * The platform of a take: the one of the editor, that draws the logical frame without a window.
 */
final class Platforms
{
    static Platform create(int width, int height, Log log)
    {
        return new ViewPlatform(width, height, log.getSink());
    }

    private Platforms()
    {
        throw new UnsupportedOperationException();
    }
}
