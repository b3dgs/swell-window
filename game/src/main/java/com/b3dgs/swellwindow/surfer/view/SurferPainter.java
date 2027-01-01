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
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Draws the player from the sand to the end of its rides: by the {@link SurferSprite}, or by the {@link RidePainter} as
 * long as it has a stance in the lineup and on a wave, over what is on the water around it.
 */
public final class SurferPainter implements AutoCloseable
{
    /** The player. */
    private final Surfer surfer;
    /** The drawing from the sand to the paddle-out. */
    private final SurferSprite sprite;
    /** The drawing of the lineup and of the ride. */
    private final RidePainter rides;
    /** The water under the board on an unbroken wave. */
    private final RippleRing ripples;
    /** The height of the water before the last step, in meters. */
    private double lastLift;
    /** The height of the water, in meters. */
    private double lift;
    /** The way of the water toward the ocean before the last step, in meters. */
    private double lastSway;
    /** The way of the water toward the ocean, in meters. */
    private double sway;
    /** What the board shows. */
    private BoardLook board = BoardLook.DRAWN;

    /**
     * Create a drawing that shows the player as it is.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param surfer The player.
     */
    public SurferPainter(Resources resources, ImageCache images, Surfer surfer)
    {
        super();
        this.surfer = surfer;
        sprite = new SurferSprite(resources, images, surfer);
        rides = new RidePainter(resources, images);
        ripples = new RippleRing(resources, images);
    }

    /**
     * Take the look of an equipment: the shape, the material and the color of its board, the color of its wetsuit.
     * 
     * @param set The equipment.
     */
    public void dress(GearSet set)
    {
        final GearColor suit = GearLook.of(set).suit();
        board = BoardLook.of(set, board);
        sprite.setLook(board, suit);
        rides.setLook(sprite.getLayers());
    }

    /**
     * Get what the board shows.
     * 
     * @return Its look, the last one for a player without a board any more.
     */
    public BoardLook getBoard()
    {
        return board;
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param played The time at the end of the step, in seconds as played.
     * @param outside <code>true</code> if the player is beyond the break.
     * @param depth The depth of the water at the place of the player, in meters.
     */
    public void update(double stepSeconds, double played, boolean outside, double depth)
    {
        sprite.update(stepSeconds, played, depth);
        ripples.update(stepSeconds);
        lastLift = lift;
        lift = surfer.getPlace().getLift();
        lastSway = sway;
        sway = surfer.getPlace().getSway();
        rides.update(stepSeconds, surfer, sprite.getFacing(), outside);
    }

    /**
     * Draw the player, over what its board leaves.
     * 
     * @param commands The frame to fill.
     * @param view The view, that looks at the same time.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    public void render(CommandBuffer commands, BeachView view, double alpha)
    {
        rides.renderWater(commands, view);
        final double height = Values.lerp(lastLift, lift, alpha);
        final double x = sprite.getX(alpha);
        final double way = Values.lerp(lastSway, sway, alpha);
        final double raised = way + height * RippleRing.RAISE;
        final double y = sprite.getY(alpha);
        final ViewWindow window = view.getWindow();
        ripples.render(commands,
                       window.toViewportX(view.getFrame().toScreenX(x)),
                       window.toViewportY(view.getFrame().toScreenY(y + way)),
                       height);
        if (rides.isShown())
        {
            rides.render(commands, view, x, y + raised);
        }
        else
        {
            sprite.render(commands, view, alpha, raised);
        }
    }

    /**
     * Draw the mark of the lineup, over the world and out of the light of the hour.
     * 
     * @param commands The frame to fill.
     * @param view The view, that looks at the same time.
     * @param spot The place to wait for a wave.
     */
    public void renderMark(CommandBuffer commands, BeachView view, LineupSpot spot)
    {
        rides.renderSpot(commands, view, spot);
    }

    /**
     * Check if the player is drawn under water, so under the foam.
     * 
     * @return <code>true</code> in the middle of a dive.
     */
    public boolean isUnder()
    {
        return sprite.isUnder() && !rides.isShown();
    }

    /**
     * Get the drawing of the lineup and of the ride.
     * 
     * @return The drawing.
     */
    public RidePainter getRides()
    {
        return rides;
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        ripples.close();
        rides.close();
        sprite.close();
    }
}
