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
        final double middle = beach.getLength() / 2.0;
        surfer = new Surfer(beach.getLength(),
                            middle,
                            beach.waterline(middle, level) - Tuning.PLAYER_START_SAND);
        view = new BeachView(width, height, beach.getLength(), surfer);
        steering = new Steering(input, view, surfer);
        sprite = new SurferSprite(resources, images, surfer);
    }

    /**
     * Move as asked, then the view after it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param beach The beach of the day.
     * @param time The time of the {@link Calendar}, in seconds.
     * @param conditions The conditions of the slot.
     */
    void update(double stepSeconds, Beach beach, double time, Conditions conditions)
    {
        view.capture();
        steering.update();
        surfer.update(stepSeconds,
                      steering.getMoveX(),
                      steering.getMoveY(),
                      new SurferSea(beach, time, conditions));
        sprite.update(stepSeconds, steering.getMoveX(), steering.getMoveY());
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
