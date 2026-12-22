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

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * Draws the player over the beach and the waves, a cell tall on the sand whatever its true size, turned by quarter
 * turns only so the pixels of the sheet stay whole.
 */
final class SurferSprite implements AutoCloseable
{
    /** The sheet. */
    private static final ResourceKey SHEET = new ResourceKey("sprites/surfer.json");

    /** The player. */
    private final Surfer surfer;
    /** The image of the sheet. */
    private final SheetGroup group;
    /** The sprite. */
    private final Sprite sprite;
    /** The cell shown. */
    private final SurferFrames frames;
    /** The direction shown, one of the four main ones. */
    private Facing facing;
    /** The place alongshore at the last step, in meters. */
    private double lastX;
    /** The distance from the shoreline at the last step, in meters. */
    private double lastY;
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;

    /**
     * Create a sprite that shows the player as it is.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param surfer The player.
     */
    SurferSprite(Resources resources, ImageCache images, Surfer surfer)
    {
        super();
        this.surfer = surfer;
        group = new SheetGroup(images);
        final SpriteSheet sheet = new SheetLoader(resources).load(group, SHEET);
        sprite = new Sprite(sheet);
        frames = new SurferFrames(sheet);
        facing = surfer.getFacing();
        x = surfer.getX();
        y = surfer.getY();
        lastX = x;
        lastY = y;
        show();
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moveX The move asked alongshore, from -1 to 1.
     * @param moveY The move asked across the shore, from -1 to 1.
     */
    void update(double stepSeconds, double moveX, double moveY)
    {
        lastX = x;
        lastY = y;
        x = surfer.getX();
        y = surfer.getY();
        facing = facing.turn(moveX, moveY);
        frames.update(stepSeconds, surfer.getState(), surfer.getProgress(), surfer.getSpeed());
        show();
    }

    /**
     * Give the sprite its cell and its direction. The sheet faces the ocean.
     */
    private void show()
    {
        sprite.setFrame(frames.getCell());
        sprite.setRotation(facing.getAngle() - Facing.UP.getAngle());
    }

    /**
     * Draw the player, at a whole pixel of the frame.
     * 
     * @param commands The frame to fill.
     * @param view The view, that looks at the same time.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void render(CommandBuffer commands, BeachView view, double alpha)
    {
        final ViewWindow window = view.getWindow();
        sprite.render(commands,
                      window.toViewportX(view.toScreenX(Curve.mix(lastX, x, alpha), alpha)),
                      window.toViewportY(view.toScreenY(Curve.mix(lastY, y, alpha), alpha)));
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
