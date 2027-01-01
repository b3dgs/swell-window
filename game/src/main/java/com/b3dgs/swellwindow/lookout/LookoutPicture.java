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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.render.Viewport;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Sky;

/**
 * The picture of the lookout: the sky, the open sea, the foam, the sand, then the waves from the farthest to the
 * closest with what floats between them, and the air over all. It only reads the session. Its images are loaded and its
 * ground is painted step by step, once it is opened.
 */
public final class LookoutPicture implements AutoCloseable
{
    /** The part of the frame the picture is in: all of it. */
    private static final Viewport VIEWPORT = new Viewport(0,
                                                          0,
                                                          LookoutTuning.WIDTH * LookoutTuning.ZOOM,
                                                          LookoutTuning.HEIGHT * LookoutTuning.ZOOM,
                                                          LookoutTuning.ZOOM);

    /** The images. */
    private final LookoutPictures pictures;
    /** The session. */
    private final LookoutWorld world;
    /** The eye. */
    private final LookoutEye eye = new LookoutEye();
    /** The sun. */
    private final LookoutSun star = new LookoutSun();
    /** The sky. */
    private final LookoutSky sky;
    /** The water and the sand. */
    private final LookoutWater water;
    /** The waves. */
    private final LookoutWaves waves;
    /** What stands, floats or flies, <code>null</code> until its images are loaded. */
    private LookoutFolk folk;
    /** The time since the first opening, in seconds. */
    private double time;

    /**
     * Create the picture, nothing loaded yet.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer.
     * @param images The images of the game.
     * @param world The session.
     */
    public LookoutPicture(Resources resources, TextureStore textures, ImageCache images, LookoutWorld world)
    {
        super();
        this.world = world;
        pictures = new LookoutPictures(resources, images);
        sky = new LookoutSky(pictures);
        final WaveField field = world.waves().getField();
        water = new LookoutWater(textures, pictures, eye, field);
        waves = new LookoutWaves(pictures, eye, field, water.getGround());
    }

    /**
     * Open the picture in front of a place of the coast.
     * 
     * @param x The place alongshore, in meters.
     */
    public void open(double x)
    {
        water.getGround().open(x);
        waves.reset();
    }

    /**
     * Go on for a step: load what is missing, paint the ground, move the clouds.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param beach The beach of the day.
     * @param shore What the tide and the waves have done to it.
     */
    public void update(double stepSeconds, Beach beach, Shore shore)
    {
        time += stepSeconds;
        if (pictures.isReady())
        {
            if (folk == null)
            {
                folk = LookoutFolk.of(pictures.getThings(), eye);
            }
            water.update(beach, shore);
            sky.update(stepSeconds, world.air().getBreeze());
            waves.update(stepSeconds);
        }
        else
        {
            pictures.loadNext();
        }
    }

    /**
     * Check if there is something to show.
     * 
     * @return <code>true</code> once all is loaded and painted.
     */
    public boolean isReady()
    {
        return folk != null && water.getGround().isReady();
    }

    /**
     * Draw a frame, the light left to who asks for it.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @param side The way of the eye along the coast from the place it opened at, in meters.
     */
    public void render(CommandBuffer commands, double alpha, double side)
    {
        final LookoutGround ground = water.getGround();
        final Sky air = world.air().getShown();
        final double shown = Math.max(0.0, 1.0 - air.fog()) * (1.0 - LookoutSky.getCover(air.rain()));
        final LookoutMoment moment = LookoutMoment.at(alpha, time, side);
        eye.look(ground.getMiddle() + side);
        water.look(side);
        star.set(world.waves().getDate());
        commands.setViewport(VIEWPORT);
        sky.render(commands, folk.start(commands), star, air.rain(), shown, getSeed());
        water.render(commands, world.air().getBreeze(), star, shown, moment);
        folk.render(commands, world, waves, ground, moment);
        world.air().renderFar(commands, LookoutTuning.HORIZON, LookoutTuning.HEIGHT, LookoutTuning.AIR_NEAR);
        commands.resetViewport();
    }

    /**
     * Draw the mist of the opening and of the closing.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param part How much it covers, from 0 to 1.
     */
    public void renderMist(CommandBuffer commands, double part)
    {
        commands.setViewport(VIEWPORT);
        world.air().renderMist(commands, LookoutTuning.HEIGHT, part);
        commands.resetViewport();
    }

    /**
     * Get what the clouds of the slot are drawn from.
     * 
     * @return The seed.
     */
    private long getSeed()
    {
        final long slots = Slot.values().length;
        return RandomSource.mix64(Calendar.day(world.waves().getStart()) * slots + world.waves().getSlot().ordinal());
    }

    /**
     * Get the sun of the last frame.
     * 
     * @return The sun, to read only.
     */
    LookoutSun getSun()
    {
        return star;
    }

    /**
     * Get what stood or floated in the last frame.
     * 
     * @return The cast.
     */
    LookoutCast getCast()
    {
        return folk.getCast();
    }

    /**
     * Get the eye.
     * 
     * @return The eye, where it was in the last frame.
     */
    LookoutEye getEye()
    {
        return eye;
    }

    /**
     * Get the sand and the shallow water.
     * 
     * @return The ground.
     */
    LookoutGround getGround()
    {
        return water.getGround();
    }

    /**
     * Release the images. The picture can be opened again: they are loaded as the first time.
     */
    @Override
    public void close()
    {
        folk = null;
        water.close();
        pictures.close();
    }
}
