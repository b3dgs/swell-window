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
package com.b3dgs.swellwindow.surfer.view;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The water under a board that an unbroken wave lifts: darker where the board was, with a few ripples around. The board
 * itself is drawn higher, so that the wave is seen going under it.
 */
final class RippleRing implements AutoCloseable
{
    /** How much higher a board is drawn for a meter of water, in meters of the view (PROPOSED). */
    static final double RAISE = 1.8;
    /** The sheet. */
    private static final ResourceKey SHEET = new ResourceKey("sprites/ripple.json");
    /** Height over the sea at rest from which the ripples show, in meters. */
    private static final double LOW = 0.1;
    /** Height from which they show whole, in meters. */
    private static final double HIGH = 0.6;

    /** The image. */
    private final SheetGroup group;
    /** The ripples. */
    private final Sprite sprite;
    /** Their animation. */
    private final Animation animation;
    /** The time, in seconds. */
    private double time;

    /**
     * Load the ripples.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    RippleRing(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SpriteSheet sheet = new SheetLoader(resources).load(group, SHEET);
        sprite = new Sprite(sheet);
        animation = sheet.getAnimation("ripple");
    }

    /**
     * Get how much the ripples show.
     * 
     * @param lift The height of the water over the sea at rest, in meters.
     * @return The opacity, from 0 in a trough and on a flat sea to 1.
     */
    static double getOpacity(double lift)
    {
        return Curve.smooth((lift - LOW) / (HIGH - LOW));
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        time += stepSeconds;
    }

    /**
     * Draw the ripples, before the board.
     * 
     * @param commands The frame to fill.
     * @param x The column of the board when the sea is at rest, in pixels of the view.
     * @param y The row of it, in pixels of the view.
     * @param lift The height of the water, in meters.
     */
    void render(CommandBuffer commands, double x, double y, double lift)
    {
        final double opacity = getOpacity(lift);
        if (opacity > 0.0)
        {
            sprite.setFrame(RidePainter.getFrame(animation, time));
            sprite.setAlpha(opacity);
            sprite.render(commands, x, y);
        }
    }

    /**
     * Release the image.
     */
    @Override
    public void close()
    {
        group.release();
    }
}
