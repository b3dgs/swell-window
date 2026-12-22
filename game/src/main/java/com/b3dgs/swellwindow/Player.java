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
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The player in the scene: the {@link Surfer} moved as its input asks, its drawing, and the view that follows it.
 */
final class Player implements AutoCloseable
{
    /** The player. */
    private final Surfer surfer;
    /** The part of the beach in view. */
    private final BeachView view;
    /** The input of the player. */
    private final InputState input;
    /** The fingers on the screen. */
    private final TouchButtons buttons;
    /** The move asked. */
    private final Steering steering;
    /** The drawing. */
    private final SurferSprite sprite;

    /**
     * Create the player on the sand in the middle of a beach, in the middle of the view.
     * 
     * @param width The width of the view, in pixels.
     * @param height The height of the view, in pixels.
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param input The input of the player, advanced before each update.
     * @param beach The beach.
     * @param level The level of the tide, in meters.
     */
    Player(int width,
           int height,
           Resources resources,
           ImageCache images,
           InputState input,
           Beach beach,
           double level)
    {
        super();
        this.input = input;
        final double middle = beach.getLength() / 2.0;
        surfer = new Surfer(beach.getLength(),
                            middle,
                            beach.waterline(middle, level) - Tuning.PLAYER_START_SAND);
        view = new BeachView(width, height, beach.getLength(), surfer);
        buttons = new TouchButtons(input);
        steering = new Steering(input, buttons, view, surfer);
        sprite = new SurferSprite(resources, images, surfer);
    }

    /**
     * Check if the player is in the water, on its board or beside it.
     * 
     * @return <code>true</code> if afloat or in a broken wave, <code>false</code> on its feet.
     */
    boolean isInWater()
    {
        final SurferState state = surfer.getState();
        return state.isAfloat() || state.isPassing();
    }

    /**
     * Move as asked and as the waves do, then the view after it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves of the slot, at the end of the step.
     * @param beach The beach of the day.
     */
    void update(double stepSeconds, SlotWaves waves, Beach beach)
    {
        view.capture();
        buttons.update(isInWater());
        steering.update();
        surfer.update(stepSeconds,
                      new PaddleInput(steering.getMoveX(),
                                      steering.getMoveY(),
                                      input.wasPressed(Controls.ACT) || buttons.wasPressed(TouchButton.ACT),
                                      input.wasPressed(Controls.PADDLE) || buttons.wasPressed(TouchButton.PADDLE),
                                      waves.getBroken(),
                                      waves.getPlayed(),
                                      1.0),
                      new SurferSea(beach, waves.getDate(), waves.getConditions()));
        sprite.update(stepSeconds, waves.getPlayed());
        view.update(stepSeconds);
    }

    /**
     * Draw the player.
     * 
     * @param commands The frame to fill.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void render(CommandBuffer commands, double alpha)
    {
        sprite.render(commands, view, alpha);
    }

    /**
     * Check if the player is drawn under water, so under the foam.
     * 
     * @return <code>true</code> if to be drawn before the waves, <code>false</code> after them.
     */
    boolean isUnder()
    {
        return sprite.isUnder();
    }

    /**
     * Get the fingers on the screen.
     * 
     * @return The fingers and the buttons.
     */
    TouchButtons getButtons()
    {
        return buttons;
    }

    /**
     * Get the player on the beach.
     * 
     * @return The player.
     */
    Surfer getSurfer()
    {
        return surfer;
    }

    /**
     * Get the view that follows the player.
     * 
     * @return The view.
     */
    BeachView getView()
    {
        return view;
    }

    /**
     * Release the image.
     */
    @Override
    public void close()
    {
        sprite.close();
    }
}
