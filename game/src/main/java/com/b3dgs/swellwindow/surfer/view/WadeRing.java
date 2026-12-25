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

import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * The rings on the water around a player on its feet, from the depth that slows its walk: without them it would walk on
 * the water. They go out faster when it walks.
 */
final class WadeRing implements AutoCloseable
{
    /** The sheet. */
    private static final ResourceKey SHEET = new ResourceKey("sprites/wade.json");
    /** The pace of the rings of a player that stands, over the one of a player that walks. */
    private static final double STANDING = 0.4;

    /** The image. */
    private final SheetGroup group;
    /** The rings. */
    private final Sprite sprite;
    /** Their animation. */
    private final Animator animator = new Animator();
    /** If the player is in the water, on its feet. */
    private boolean shown;

    /**
     * Load the rings.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    WadeRing(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SpriteSheet sheet = new SheetLoader(resources).load(group, SHEET);
        sprite = new Sprite(sheet);
        animator.play(sheet.getAnimation("wade"));
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The player.
     * @param depth The depth of the water at its place, in meters.
     */
    void update(double stepSeconds, Surfer surfer, double depth)
    {
        shown = surfer.getState().isOnFeet() && depth >= Tuning.PLAYER_WADE_DEPTH;
        animator.update(stepSeconds * (surfer.isMoving() ? 1.0 : STANDING));
        sprite.setFrame(animator.getFrame());
    }

    /**
     * Check if the rings show.
     * 
     * @return <code>true</code> if they do.
     */
    boolean isShown()
    {
        return shown;
    }

    /**
     * Draw the rings, under the player.
     * 
     * @param commands The frame to fill.
     * @param x The horizontal place of the player in the view, in pixels.
     * @param y The vertical place of the player in the view, in pixels.
     */
    void render(CommandBuffer commands, double x, double y)
    {
        if (shown)
        {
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
