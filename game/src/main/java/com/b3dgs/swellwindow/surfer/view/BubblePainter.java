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
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.others.OtherBubble;
import com.b3dgs.swellwindow.others.OtherCry;

/**
 * Draws the bubbles over the surfers, as large whatever the view: they jump out, those who swear shake, and all stay
 * within the frame, under the panels at its top.
 */
public final class BubblePainter implements AutoCloseable
{
    /** Pixels of the frame for a pixel of the drawings. */
    static final int SCALE = 2;
    /** Half of the width of the largest bubble, and its height over the end of its tail, in pixels of the frame. */
    static final int SIZE = 48 * SCALE;
    /** Bottom of the panels at the top of the frame, under which the bubbles stay, in pixels. */
    static final int TOP = 158;
    /** Time in which a bubble is half as large as it will be, in seconds. */
    private static final double SMALL_SECONDS = 0.07;
    /** Time of the hop of a bubble that opens, in seconds. */
    private static final double HOP_SECONDS = 0.4;
    /** Height of it, in pixels. */
    private static final double HOP = 14.0;
    /** Time of the shake of a surfer that swears, in seconds. */
    private static final double SHAKE_SECONDS = 1.1;
    /** Width of it, in pixels. */
    private static final double SHAKE = 5.0;
    /** Shakes in a second, in radians. */
    private static final double SHAKE_SPEED = 44.0;
    /** Anger from which a surfer rages. */
    private static final double RAGE = 0.5;

    /** The drawings. */
    private final SheetGroup group;
    /** The cells. */
    private final SpriteSheet sheet;
    /** What draws them. */
    private final Sprite sprite;

    /**
     * Load the drawings.
     * 
     * @param resources The game resources.
     * @param images The images of the game.
     */
    public BubblePainter(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        sheet = new SheetLoader(resources).load(group, new ResourceKey("ride/bubble.json"));
        sprite = new Sprite(sheet);
        sprite.setLayer(RidePainter.MARK_LAYER);
    }

    /**
     * Get the name of the drawing of a cry.
     * 
     * @param cry The cry.
     * @param anger How angry the surfer is, from 0 to 1.
     * @return The name of its animation.
     */
    static String getName(OtherCry cry, double anger)
    {
        return switch (cry)
        {
            case SWEAR -> anger >= RAGE ? "rage" : "swear";
            case GRUMBLE -> "grumble";
            case SORRY -> "sorry";
            case THANKS -> "thanks";
        };
    }

    /**
     * Get the place of a bubble alongside, within the frame.
     * 
     * @param x The surfer, in pixels of the frame.
     * @return The end of the tail of the bubble.
     */
    static double getX(double x)
    {
        return Curve.clamp(x, SIZE, Tuning.VIEW_WIDTH - (double) SIZE);
    }

    /**
     * Get the place of a bubble up the frame, under the panels.
     * 
     * @param y The head of the surfer, in pixels of the frame.
     * @return The end of the tail of the bubble.
     */
    static double getY(double y)
    {
        return Curve.clamp(y, (double) TOP + SIZE, Tuning.VIEW_HEIGHT);
    }

    /**
     * Draw the bubble over a surfer.
     * 
     * @param commands The buffer of the frame, without any zoom.
     * @param bubble The bubble.
     * @param anger How angry the surfer is, from 0 to 1.
     * @param x The surfer, in pixels of the frame.
     * @param y Its head, in pixels of the frame.
     */
    public void render(CommandBuffer commands, OtherBubble bubble, double anger, double x, double y)
    {
        bubble.getCry().ifPresent(cry ->
        {
            final double time = bubble.getTime();
            final double open = Math.max(0.0, 1.0 - time / HOP_SECONDS);
            final double hop = HOP * StrictMath.sin(StrictMath.PI * open);
            final double fury = cry == OtherCry.SWEAR ? Math.max(0.0, 1.0 - time / SHAKE_SECONDS) : 0.0;
            final double shake = SHAKE * fury * StrictMath.sin(SHAKE_SPEED * time);
            final int scale = time < SMALL_SECONDS ? 1 : SCALE;
            draw(commands, getName(cry, anger), time, scale, getX(x) + shake, getY(y) - hop);
        });
    }

    /**
     * Draw the arrow over the surfer the next wave belongs to.
     * 
     * @param commands The buffer of the frame, without any zoom.
     * @param time The time, in seconds.
     * @param x The surfer, in pixels of the frame.
     * @param y Its head, in pixels of the frame.
     */
    public void renderFirst(CommandBuffer commands, double time, double x, double y)
    {
        draw(commands, "first", time, SCALE, x, y);
    }

    /**
     * Draw a cell.
     * 
     * @param commands The buffer of the frame.
     * @param name The name of its animation.
     * @param time The time since its start, in seconds.
     * @param scale How large it is.
     * @param x Its middle, in pixels of the frame.
     * @param y Its foot, in pixels of the frame.
     */
    private void draw(CommandBuffer commands, String name, double time, int scale, double x, double y)
    {
        final Animation cells = sheet.getAnimation(name);
        sprite.setFrame(cells.getFrame((int) (time / cells.getFrameDuration(0)) % cells.getFrameCount()));
        sprite.setScale(scale, scale);
        sprite.render(commands, Math.rint(x), Math.rint(y));
    }

    @Override
    public void close()
    {
        group.release();
    }
}
