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

import java.util.function.ObjIntConsumer;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.front.FrontValue;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.view.BoardLook;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Which view of the ride the scene shows (REQ-15): from above with the rest of the beach, or {@link FrontView} in place
 * of it, as the player chose. The view from the front follows every ride, shown or not, so a switch shows the same ride
 * at the same time. A short mist goes over the change from a view to the other.
 * 
 * <p>
 * The images of the view are large, and most scenes never show it: they are only loaded once the player has chosen it,
 * one sheet a step. A session that starts with it does so while its picture is still dark, long before a ride; a switch
 * in a ride does so behind the mist.
 * </p>
 */
public final class FrontStage implements AutoCloseable
{
    /** The view from the front. */
    private final FrontView view;
    /** What the player asks of it. */
    private final FrontInput input;
    /** How much the mist covers the picture, from 0 to 1. */
    private final FrontValue mist = new FrontValue();
    /** The view the player chose. */
    private FrontOption option = FrontOption.ABOVE;
    /** The ride followed, <code>null</code> for none. */
    private Ride ride;
    /** If the view from the front is shown. */
    private boolean shown;

    /**
     * Create without any ride.
     * 
     * @param view The view from the front, closed with this.
     * @param input What the player asks of it.
     */
    private FrontStage(FrontView view, FrontInput input)
    {
        super();
        this.view = view;
        this.input = input;
    }

    /**
     * Create the view, not shown nor loaded yet.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param input The input of the player.
     * @param buttons The fingers and the mouse.
     * @return The choice of the view, to close.
     */
    static FrontStage of(Resources resources, ImageCache images, InputState input, TouchButtons buttons)
    {
        return new FrontStage(new FrontView(resources, images), new FrontInput(input, buttons));
    }

    /**
     * Follow the player for a step, once it has been updated.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param rides The rides of the player.
     * @param wind The wind.
     */
    void update(double stepSeconds, SurferRides rides, Wind wind)
    {
        if (rides.getRide().filter(input::isSwitching).isPresent())
        {
            option = option.other();
        }
        follow(stepSeconds, rides, wind);
        if (option == FrontOption.FRONT)
        {
            view.loadNext();
        }
        final boolean wanted = option == FrontOption.FRONT && ride != null && !view.isOver();
        mist.approach(wanted == shown ? 0.0 : 1.0, stepSeconds / FrontTuning.MIST_SECONDS);
        if (mist.get() >= 1.0)
        {
            if (wanted)
            {
                // the mist hides what the steps have not loaded yet
                view.loadAll();
            }
            shown = wanted;
        }
    }

    /**
     * Follow the other surfers on the wave of the player for a step, once it is seen from the front.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param others The other surfers.
     */
    void follow(double stepSeconds, Others others)
    {
        if (option == FrontOption.FRONT && ride != null)
        {
            view.follow(stepSeconds, others);
        }
    }

    /**
     * Follow the ride for a step, or the end of the last one.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param rides The rides of the player.
     * @param wind The wind.
     */
    private void follow(double stepSeconds, SurferRides rides, Wind wind)
    {
        final Ride current = rides.getRide().orElse(ride);
        if (current != ride)
        {
            ride = current;
            view.start(ride, wind);
        }
        else if (ride != null)
        {
            view.update(stepSeconds);
            if (view.isOver() && !shown)
            {
                ride = null;
            }
        }
    }

    /**
     * Read what the player asks in a ride seen from the front, where a finger does not show a place of the beach.
     * 
     * @return What the player asks along the wave and up the face, without any press.
     */
    RideInput read()
    {
        return input.read(view);
    }

    /**
     * Check if the view from the front is shown, in place of the beach.
     * 
     * @return <code>true</code> if so.
     */
    boolean isShown()
    {
        return shown;
    }

    /**
     * Check if the player leads a ride seen from the front.
     * 
     * @param rides The rides of the player.
     * @return <code>true</code> if so, <code>false</code> once the ride is over.
     */
    boolean isLed(SurferRides rides)
    {
        return shown && rides.getRide().isPresent();
    }

    /**
     * Get the view the player chose.
     * 
     * @return The view.
     */
    public FrontOption getOption()
    {
        return option;
    }

    /**
     * Choose the view.
     * 
     * @param chosen The view.
     */
    public void setOption(FrontOption chosen)
    {
        option = chosen;
    }

    /**
     * Take the look of an equipment.
     * 
     * @param board What the board shows.
     * @param look What the rest shows.
     */
    void setLook(BoardLook board, GearLook look)
    {
        view.setLook(board, look);
    }

    /**
     * Get the view from the front.
     * 
     * @return The view, to read only, that shows something once a ride has started.
     */
    public FrontView getView()
    {
        return view;
    }

    /**
     * Draw the ride from the front, in place of the beach.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void render(CommandBuffer commands, double alpha)
    {
        view.render(commands, alpha);
    }

    /**
     * Draw the mist of a change over the view shown.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void renderMist(CommandBuffer commands, double alpha)
    {
        final double part = mist.get(alpha);
        if (part > 0.0)
        {
            view.renderMist(commands, part);
        }
    }

    /**
     * Set what is between the wave and the horizon.
     * 
     * @param far What draws it, given the frame to fill and the row of the horizon in pixels of the picture.
     */
    void setFar(ObjIntConsumer<CommandBuffer> far)
    {
        view.setFar(far);
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        view.close();
    }
}
