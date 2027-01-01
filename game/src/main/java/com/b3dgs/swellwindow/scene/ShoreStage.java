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
package com.b3dgs.swellwindow.scene;

import com.b3dgs.lionengine.graphics.AtlasLoader;
import com.b3dgs.lionengine.graphics.ImageAtlas;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.shore.BeachMap;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.waves.WavePainter;

/**
 * The beach and its waves drawn from above, the ground first, what lies on it between both.
 */
final class ShoreStage implements AutoCloseable
{
    /** The images of the sheets of a session, packed. */
    private static final ResourceKey BEACH_ATLAS = new ResourceKey("atlas/beach.json");

    /** The images of the sheets of a session. */
    private final ImageAtlas atlas;
    /** The beach drawn. */
    private final BeachMap map;
    /** The drawing of the waves. */
    private final WavePainter painter;

    /**
     * Create the drawing, no beach shown yet.
     * 
     * @param atlas The images of the sheets of a session, released with this.
     * @param map The beach drawn, closed with this.
     * @param painter The drawing of the waves, closed with this.
     */
    private ShoreStage(ImageAtlas atlas, BeachMap map, WavePainter painter)
    {
        super();
        this.atlas = atlas;
        this.map = map;
        this.painter = painter;
    }

    /**
     * Load the images of the sheets of a beach.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @return The images, to release.
     */
    static ImageAtlas pack(Resources resources, ImageCache images)
    {
        return new AtlasLoader(resources).load(images, BEACH_ATLAS);
    }

    /**
     * Create the drawing of a session, before all that has a sheet: the images of the sheets come packed with it.
     * 
     * @param width The width of the view, in pixels.
     * @param resources The resources of the game.
     * @param textures The textures of the renderer.
     * @param images The images of the game.
     * @param field The waves.
     * @param seed The seed of the game.
     * @return The drawing, to close.
     */
    static ShoreStage of(int width,
                         Resources resources,
                         TextureStore textures,
                         ImageCache images,
                         WaveField field,
                         long seed)
    {
        final ImageAtlas atlas = pack(resources, images);
        return new ShoreStage(atlas,
                              new BeachMap(resources, textures, images, width, SeaTuning.SEA_ROWS, seed),
                              new WavePainter(images, field, SeaTuning.SEA_ROWS));
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        map.update(stepSeconds);
    }

    /**
     * Show a beach.
     * 
     * @param beach The beach.
     * @param shore What the tide and the waves have done to it.
     */
    void show(Beach beach, Shore shore)
    {
        map.show(beach, shore);
    }

    /**
     * Draw the ground.
     * 
     * @param commands The frame to fill, its viewport the one of the window.
     * @param window The part of the beach in view.
     */
    void renderGround(CommandBuffer commands, ViewWindow window)
    {
        map.render(commands, window);
    }

    /**
     * Draw the waves.
     * 
     * @param commands The frame to fill, its viewport the one of the window.
     * @param window The part of the beach in view.
     */
    void renderWaves(CommandBuffer commands, ViewWindow window)
    {
        painter.render(commands, window);
    }

    /**
     * Count the waves that show a swell line, without foam.
     * 
     * @param window The part of the beach in view.
     * @return The number of waves.
     */
    int countLines(ViewWindow window)
    {
        return painter.countLines(window);
    }

    /**
     * Count the waves that have a broken part.
     * 
     * @param window The part of the beach in view.
     * @return The number of waves.
     */
    int countBroken(ViewWindow window)
    {
        return painter.countBroken(window);
    }

    /**
     * Release the textures.
     */
    @Override
    public void close()
    {
        painter.close();
        map.close();
        atlas.release();
    }
}
