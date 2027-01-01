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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Draws the player over the beach and the waves, at the scale of the sheet whatever its true size. Each
 * direction has its own cells: the sprite is never turned, and a turn goes through the directions between both ends.
 * It is drawn over its board, with the look of its equipment, and swims without the board that a wave took or broke.
 */
final class SurferSprite implements AutoCloseable
{
    /** The path of the images. */
    static final String PATH = "sprites/surfer";
    /** The sheet. */
    private static final ResourceKey SHEET = new ResourceKey(PATH + ".json");

    /** The player. */
    private final Surfer surfer;
    /** The image of the sheet. */
    private final SheetGroup group;
    /** The surfer and its board. */
    private final SurferLayers layers;
    /** The cell shown. */
    private final SurferFrames frames;
    /** The rings around its feet. */
    private final WadeRing ring;
    /** The direction shown, on its way to the one of the player. */
    private Facing facing;
    /** Time left before the direction shown can change, in seconds. */
    private double turning;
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
        layers = SurferLayers.of(resources, sheet, images, PATH);
        ring = new WadeRing(resources, images);
        facing = surfer.getFacing();
        frames = new SurferFrames(sheet, facing);
        x = surfer.getX();
        y = surfer.getY();
        lastX = x;
        lastY = y;
        layers.setFrame(frames.getCell());
    }

    /**
     * Take the look of an equipment.
     * 
     * @param board What the board shows.
     * @param suit The color of the wetsuit.
     */
    void setLook(BoardLook board, GearColor suit)
    {
        layers.setLook(board, suit);
    }

    /**
     * Get the surfer and its board.
     * 
     * @return Its layers.
     */
    SurferLayers getLayers()
    {
        return layers;
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param played The time at the end of the step, in seconds as played, the one of the waves of the player.
     * @param depth The depth of the water at the place of the player, in meters.
     */
    void update(double stepSeconds, double played, double depth)
    {
        lastX = x;
        lastY = y;
        x = surfer.getX();
        y = surfer.getY();
        turn(stepSeconds);
        // a dive stays under water until the front has passed, however early the press was
        final boolean under = surfer.getWave()
                                    .filter(wave -> played < wave.arrival() + Tuning.VIEW_DIVE_UNDER)
                                    .isPresent();
        frames.update(stepSeconds, surfer.getState(), facing, surfer.getProgress(), surfer.getPace(), under);
        layers.setFrame(frames.getCell());
        ring.update(stepSeconds, surfer, depth);
    }

    /**
     * Turn toward the direction of the player, one direction at a time.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void turn(double stepSeconds)
    {
        turning = Math.max(0.0, turning - stepSeconds);
        if (facing != surfer.getFacing() && turning <= 0.0)
        {
            facing = facing.turn(surfer.getFacing());
            turning = Tuning.VIEW_TURN_SECONDS;
        }
    }

    /**
     * Check if the player is shown under water, so that the foam goes over it.
     * 
     * @return <code>true</code> in the middle of a dive.
     */
    boolean isUnder()
    {
        return frames.isUnder();
    }

    /**
     * Get the direction shown.
     * 
     * @return The direction, the one of the player or one on the way to it.
     */
    Facing getFacing()
    {
        return facing;
    }

    /**
     * Draw the player, at a whole pixel of the frame.
     * 
     * @param commands The frame to fill.
     * @param view The view, that looks at the same time.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @param raised How much higher the water has it, in meters of the view.
     */
    void render(CommandBuffer commands, BeachView view, double alpha, double raised)
    {
        final ViewWindow window = view.getWindow();
        final double left = window.toViewportX(view.getFrame().toScreenX(getX(alpha)));
        final double top = window.toViewportY(view.getFrame().toScreenY(getY(alpha) + raised));
        ring.render(commands, left, top);
        if (surfer.getGear().hasBoard())
        {
            layers.render(commands, left, top);
        }
        else
        {
            layers.renderAlone(commands, left, top);
        }
    }

    /**
     * Get the place drawn alongshore.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The place, in meters.
     */
    double getX(double alpha)
    {
        return Values.lerp(lastX, x, alpha);
    }

    /**
     * Get the distance drawn from the shoreline.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The distance, in meters.
     */
    double getY(double alpha)
    {
        return Values.lerp(lastY, y, alpha);
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        layers.close();
        ring.close();
        group.release();
    }
}
