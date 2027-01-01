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

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.front.FrontValue;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.lookout.LookoutPicture;
import com.b3dgs.swellwindow.lookout.LookoutTuning;
import com.b3dgs.swellwindow.lookout.LookoutWorld;
import com.b3dgs.swellwindow.shore.Shore;

/**
 * The lookout of a session (REQ-12): from the sand, the player asks to see the spot as from the dune, far over the sea,
 * and comes back. The session goes on: the player only stands still, and nothing else of it changes. A short mist goes
 * over the change, under which the images are loaded the first time, and the ground is painted each time.
 */
public final class LookoutStage implements AutoCloseable
{
    /** The least move that brings the player back, from 0 to 1. */
    private static final double MOVE = 0.5;
    /** Part of the half of the frame, from its middle, where a finger does not turn the eye. */
    private static final double REST = 0.3;

    /** The picture. */
    private final LookoutPicture picture;
    /** The input. */
    private final InputState input;
    /** The fingers and the mouse. */
    private final TouchButtons buttons;
    /** How much the mist covers the picture, from 0 to 1. */
    private final FrontValue mist = new FrontValue();
    /** The way of the eye along the coast from the player, in meters. */
    private final FrontValue side = new FrontValue();
    /** The speed of the eye, over the fastest one, from -1 to 1. */
    private final FrontValue speed = new FrontValue();
    /** If the player looks. */
    private boolean open;
    /** If the picture has images, or some of them. */
    private boolean loaded;
    /** If the picture is shown. */
    private boolean shown;
    /** If a move brings the player back: not the one it was in when it opened the picture. */
    private boolean armed;
    /** If the player has ever looked. */
    private boolean used;
    /** The place of the coast the picture opened at, in meters. */
    private double middle;

    /**
     * Create it, not opened nor loaded yet.
     * 
     * @param picture The picture, closed with this.
     * @param input The input of the player.
     * @param buttons The fingers and the mouse.
     */
    private LookoutStage(LookoutPicture picture, InputState input, TouchButtons buttons)
    {
        super();
        this.picture = picture;
        this.input = input;
        this.buttons = buttons;
    }

    /**
     * Create the lookout of a session.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer.
     * @param images The images of the game.
     * @param input The input of the player.
     * @param scene The session, its player, its waves, its life and its light there.
     * @return The lookout, to close.
     */
    static LookoutStage of(Resources resources,
                           TextureStore textures,
                           ImageCache images,
                           InputState input,
                           FirstScene scene)
    {
        final LookoutWorld world = new LookoutWorld(scene.getWaves(),
                                                    scene.getSurfer(),
                                                    scene.getPlayer().getOthers(),
                                                    scene.getLife(),
                                                    scene.getLight().getAir());
        return new LookoutStage(new LookoutPicture(resources, textures, images, world), input, scene.getButtons());
    }

    /**
     * Follow the player for a step, once it has been updated.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The session.
     */
    void update(double stepSeconds, FirstScene scene)
    {
        ask(scene);
        if (open || shown)
        {
            final Beach beach = scene.getBeach();
            final Shore shore = scene.getShore();
            move(stepSeconds, beach.getLength());
            picture.update(stepSeconds, beach, shore);
        }
        mist.approach(open == shown ? 0.0 : 1.0, stepSeconds / LookoutTuning.MIST_SECONDS);
        if (mist.get() >= 1.0 && (!open || picture.isReady()))
        {
            shown = open;
        }
        if (loaded && !open && !shown)
        {
            // they are large, and most of a session is played without them
            picture.close();
            loaded = false;
        }
    }

    /**
     * Open or close the picture as the player asks.
     * 
     * @param scene The session.
     */
    private void ask(FirstScene scene)
    {
        final boolean switched = input.wasPressed(Controls.VIEW) || buttons.wasLookPressed();
        if (open)
        {
            open = isOffered(scene) && !switched && !isLeft();
        }
        else if (isOffered(scene) && (switched || input.wasPressed(Controls.FAR)))
        {
            open(scene.getSurfer().getX());
        }
    }

    /**
     * Check if the player leaves the picture by a press or by a move toward the sea or the land.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isLeft()
    {
        final boolean moved = Math.abs(input.getValue(Controls.MOVE_Y)) > MOVE;
        final boolean left = moved && armed;
        armed = armed || !moved;
        return left || input.wasPressed(Controls.NEAR) || input.wasPressed(Controls.ACT);
    }

    /**
     * Check if the player can look: on the sand, whatever it does there.
     * 
     * @param scene The session.
     * @return <code>true</code> if so.
     */
    private static boolean isOffered(FirstScene scene)
    {
        return !scene.isInWater() && !scene.isFront();
    }

    /**
     * Open the picture.
     * 
     * @param x The place of the player alongshore, in meters.
     */
    private void open(double x)
    {
        open = true;
        loaded = true;
        used = true;
        armed = false;
        if (!shown)
        {
            middle = x;
            side.set(0.0);
            speed.set(0.0);
            picture.open(x);
        }
    }

    /**
     * Move the eye along the coast as the player asks, up to the next bank on each side and to the ends of the beach.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param length The length of the beach, in meters.
     */
    private void move(double stepSeconds, double length)
    {
        speed.approach(open ? getAsked() : 0.0, stepSeconds / LookoutTuning.SIDE_SECONDS);
        final double least = Curve.clamp(-middle, -LookoutTuning.SIDE_MOST, 0.0);
        final double most = Curve.clamp(length - middle, 0.0, LookoutTuning.SIDE_MOST);
        final double way = speed.get() * LookoutTuning.SIDE_SPEED * stepSeconds;
        side.move(Curve.clamp(side.get() + way, least, most));
    }

    /**
     * Get the way the player asks the eye to go: by the keys, or by a finger or the mouse held on a side of the
     * picture.
     * 
     * @return The speed, from -1 to the left to 1 to the right.
     */
    private double getAsked()
    {
        final int pointer = buttons.getLeader();
        double asked = input.getValue(Controls.MOVE_X);
        if (Facing.isZero(asked, 0.0) && pointer != TouchButtons.NONE)
        {
            final double half = LookoutTuning.WIDTH * LookoutTuning.ZOOM / 2.0;
            final double away = input.getPointerX(pointer) / half - 1.0;
            asked = Math.signum(away) * Curve.clamp((Math.abs(away) - REST) / (1.0 - REST), 0.0, 1.0);
        }
        return asked;
    }

    /**
     * Check if the player looks: it stands still, and its keys are for the picture.
     * 
     * @return <code>true</code> from the press that opens the picture to the one that closes it.
     */
    public boolean isOpen()
    {
        return open;
    }

    /**
     * Check if the picture is shown, in place of the beach from above.
     * 
     * @return <code>true</code> between the mist of the opening and the one of the closing.
     */
    public boolean isShown()
    {
        return shown;
    }

    /**
     * Check if the player has looked in this session.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isUsed()
    {
        return used;
    }

    /**
     * Get the way of the eye along the coast from the player.
     * 
     * @return The way, in meters, positive to the right.
     */
    public double getSide()
    {
        return side.get();
    }

    /**
     * Get the picture.
     * 
     * @return The picture, to read only.
     */
    LookoutPicture getPicture()
    {
        return picture;
    }

    /**
     * Draw the picture, in place of the beach.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void render(CommandBuffer commands, double alpha)
    {
        picture.render(commands, alpha, side.get(alpha));
    }

    /**
     * Draw the mist of a change over what is shown.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void renderMist(CommandBuffer commands, double alpha)
    {
        final double part = mist.get(alpha);
        if (part > 0.0)
        {
            picture.renderMist(commands, part);
        }
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        picture.close();
    }
}
