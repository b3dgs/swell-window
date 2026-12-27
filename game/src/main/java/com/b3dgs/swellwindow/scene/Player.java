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
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.SurferSea;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.surfer.view.RidePainter;
import com.b3dgs.swellwindow.surfer.view.SurferPainter;

/**
 * The player in the scene: the {@link Surfer} moved as its input asks, its drawing, and the view that follows it.
 */
public final class Player implements AutoCloseable
{
    /** The player. */
    private final Surfer surfer;
    /** The other surfers. */
    private final OtherStage others;
    /** The part of the beach in view. */
    private final BeachView view;
    /** The fingers on the screen. */
    private final TouchButtons buttons;
    /** The move asked. */
    private final Steering steering;
    /** The presses. */
    private final Presses presses;
    /** The ride seen from the front. */
    private final FrontStage front;
    /** The drawing. */
    private final SurferPainter painter;
    /** The number of times a wave had hit the equipment when it was last drawn anew, under 0 before the first one. */
    private int dressed = -1;
    /** If the player looks at the sea from the sand. */
    private boolean still;
    /** The place to wait for the next wave. */
    private final LineupSpot spot = new LineupSpot();

    /**
     * Create the player, in the middle of the view.
     * 
     * @param width The width of the view, in pixels.
     * @param height The height of the view, in pixels.
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param input The input of the player, advanced before each update.
     * @param surfer The player, where it starts.
     * @param others The other surfers.
     */
    Player(int width,
           int height,
           Resources resources,
           ImageCache images,
           InputState input,
           Surfer surfer,
           Others others)
    {
        super();
        this.surfer = surfer;
        this.others = OtherStage.of(resources, images, others);
        view = new BeachView(width, height, surfer.getBeachLength(), surfer);
        presses = new Presses(input);
        buttons = presses.getButtons();
        steering = new Steering(input, buttons, view, surfer);
        painter = new SurferPainter(resources, images, surfer);
        front = FrontStage.of(resources, images, input, buttons);
        dress();
    }

    /**
     * Check if the player is in the water, on its board or beside it.
     * 
     * @return <code>true</code> if afloat, in a broken wave or on a wave, <code>false</code> else.
     */
    boolean isInWater()
    {
        return surfer.getState().isInWater();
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
        presses.update(stepSeconds, isInWater(), still);
        presses.look(view);
        steering.update(still);
        final SurferRides rides = surfer.getRides();
        final RideInput asked = front.isLed(rides) ? front.read() : null;
        final double moveX = asked == null ? steering.getMoveX() : asked.moveX();
        final double moveY = asked == null ? steering.getMoveY() : asked.moveY();
        final SurferSea sea = new SurferSea(beach, waves.getTideDate(), waves.getConditions());
        surfer.update(stepSeconds,
                      new PaddleInput(moveX,
                                      moveY,
                                      presses.isAct(),
                                      presses.isPaddle(),
                                      waves.getBroken(),
                                      waves.getPlayed(),
                                      surfer.getGear().getEffect().dive(),
                                      presses.getTiming()),
                      sea);
        dress();
        spot.update(stepSeconds, waves, surfer);
        others.update(stepSeconds, waves, beach, surfer);
        painter.update(stepSeconds, waves.getPlayed(), spot.isOutside(), sea.depth(surfer.getX(), surfer.getY()));
        front.update(stepSeconds, rides, waves.getConditions().wind());
        front.follow(stepSeconds, others.getOthers());
        view.update(stepSeconds);
    }

    /**
     * Stand still while the player looks at the sea from the sand, or move again as asked.
     * 
     * @param looking <code>true</code> to stand still.
     */
    void setStill(boolean looking)
    {
        still = looking;
    }

    /**
     * Take what the player chose in the options, from the next step on.
     * 
     * @param settings The choices.
     */
    public void follow(Settings settings)
    {
        front.setOption(settings.getRideView());
        presses.follow(settings);
    }

    /**
     * Check if the player plays with a mouse.
     * 
     * @return <code>true</code> for a moment after a press of its buttons.
     */
    public boolean isMouse()
    {
        return presses.isMouse();
    }

    /**
     * Show the equipment of the player as it is now: a fin may be lost.
     */
    private void dress()
    {
        final GearUse gear = surfer.getGear();
        if (gear.getHits() != dressed)
        {
            dressed = gear.getHits();
            final GearSet set = gear.getSet();
            painter.dress(set);
            front.setLook(painter.getBoard(), GearLook.of(set));
        }
    }

    /**
     * Draw the surfers who are under the waves, the player among them.
     * 
     * @param commands The frame to fill.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void renderUnder(CommandBuffer commands, double alpha)
    {
        others.renderUnder(commands, view, alpha);
        if (painter.isUnder())
        {
            painter.render(commands, view, alpha);
        }
    }

    /**
     * Draw the surfers who are not under the waves, the player over all, and what they leave on the water.
     * 
     * @param commands The frame to fill.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void renderOver(CommandBuffer commands, double alpha)
    {
        others.renderOver(commands, view, alpha);
        if (!painter.isUnder())
        {
            painter.render(commands, view, alpha);
        }
    }

    /**
     * Draw what the surfers let each other know.
     * 
     * @param commands The frame to fill, its viewport the whole frame.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void renderBubbles(CommandBuffer commands, double alpha)
    {
        if (front.isShown())
        {
            others.renderBubbles(commands, front.getView());
        }
        else
        {
            others.renderBubbles(commands, view, surfer, alpha);
        }
    }

    /**
     * Draw the place to wait for a wave, over the world lit by the hour.
     * 
     * @param commands The frame to fill, its viewport the one of the beach in view.
     */
    void renderMark(CommandBuffer commands)
    {
        painter.renderMark(commands, view, spot);
    }

    /**
     * Draw the ride from the front, in place of the beach.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void renderFront(CommandBuffer commands, double alpha)
    {
        front.render(commands, alpha);
    }

    /**
     * Draw what covers the change from a view of the ride to the other.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void renderMist(CommandBuffer commands, double alpha)
    {
        front.renderMist(commands, alpha);
    }

    /**
     * Get the ride seen from the front.
     * 
     * @return The view, and if it is shown.
     */
    public FrontStage getFront()
    {
        return front;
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
     * Get the place to wait for the next wave.
     * 
     * @return The place.
     */
    public LineupSpot getSpot()
    {
        return spot;
    }

    /**
     * Get the drawing of the lineup and of the ride.
     * 
     * @return The drawing.
     */
    public RidePainter getRides()
    {
        return painter.getRides();
    }

    /**
     * Get the other surfers.
     * 
     * @return The others.
     */
    public Others getOthers()
    {
        return others.getOthers();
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
     * Release the images.
     */
    @Override
    public void close()
    {
        others.close();
        painter.close();
        front.close();
    }
}
