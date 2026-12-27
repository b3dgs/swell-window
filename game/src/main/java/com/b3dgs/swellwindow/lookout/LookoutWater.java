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
package com.b3dgs.swellwindow.lookout;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.wind.WindBreeze;

/**
 * All that lies flat in the picture of the lookout: the open sea, the banks under the water, the ripples, the sun, the
 * white caps, the foam left by the waves, then the sand and the edge of the water on it.
 */
final class LookoutWater implements AutoCloseable
{
    /** The images. */
    private final LookoutPictures pictures;
    /** The open sea. */
    private final LookoutSea sea;
    /** The sand and the shallow water. */
    private final LookoutGround ground;
    /** The white caps. */
    private final LookoutCaps caps;
    /** The foam the waves leave. */
    private final LookoutTrails trails;
    /** The edge of the water. */
    private final LookoutEdge edge;

    /**
     * Create the water, nothing painted yet.
     * 
     * @param textures The textures of the renderer.
     * @param pictures The images.
     * @param eye The eye.
     * @param field The waves.
     */
    LookoutWater(TextureStore textures, LookoutPictures pictures, LookoutEye eye, WaveField field)
    {
        super();
        this.pictures = pictures;
        sea = new LookoutSea(pictures);
        ground = new LookoutGround(textures);
        caps = new LookoutCaps(pictures, eye, ground);
        trails = new LookoutTrails(pictures, eye, field);
        edge = new LookoutEdge(pictures, eye, ground);
    }

    /**
     * Paint what the tide has changed, once the images are loaded.
     * 
     * @param beach The beach of the day.
     * @param shore What the tide and the waves have done to it.
     */
    void update(Beach beach, Shore shore)
    {
        ground.load(pictures.get(LookoutPart.GROUND));
        ground.update(beach, shore);
    }

    /**
     * Follow the eye.
     * 
     * @param side The way of the eye along the coast from the place it opened at, in meters.
     */
    void look(double side)
    {
        sea.look(side);
        ground.look(side);
    }

    /**
     * Draw the water, then the sand.
     * 
     * @param commands The frame to fill.
     * @param breeze The wind.
     * @param sun The sun.
     * @param shown How much of the light of the sun comes through the air, from 0 to 1.
     * @param moment The time and the place of the eye.
     */
    void render(CommandBuffer commands, WindBreeze breeze, LookoutSun sun, double shown, LookoutMoment moment)
    {
        final double time = moment.time();
        sea.renderDeep(commands);
        ground.renderWater(commands);
        sea.renderRipples(commands, breeze, time);
        sea.renderSun(commands, sun, time, shown);
        caps.render(commands, breeze, time);
        trails.render(commands, moment.side());
        ground.renderSand(commands);
        edge.render(commands, time, moment.side());
    }

    /**
     * Get the sand and the shallow water.
     * 
     * @return The ground.
     */
    LookoutGround getGround()
    {
        return ground;
    }

    /**
     * Release what is painted.
     */
    @Override
    public void close()
    {
        ground.close();
    }
}
