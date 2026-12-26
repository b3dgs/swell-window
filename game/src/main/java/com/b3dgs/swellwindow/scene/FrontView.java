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
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.front.FrontPicture;
import com.b3dgs.swellwindow.front.FrontPieces;
import com.b3dgs.swellwindow.front.FrontSurfer;
import com.b3dgs.swellwindow.front.FrontTrail;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.front.FrontValue;
import com.b3dgs.swellwindow.front.FrontWave;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.surfer.view.BoardLook;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenTuning;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The ride seen from the front (REQ-15), the camera low on the side of the shore, facing the wave, in place of the view
 * from above: the foam runs after the surfer, the water goes by under the board, and the picture follows the surfer. It
 * draws a {@link Ride} and changes nothing of it, so both views show the same ride at the same time. Seen from the
 * shore as from above, the positive {@code x} is on the right of the picture and the lip is up: a surfer that rides a
 * wave that opens to its left goes to the right in both views, and the moves asked need no change.
 */
public final class FrontView implements AutoCloseable
{
    /** Row of the gauge of the manoeuvres, on the water in front of the wave, in pixels of the frame. */
    private static final int GAUGE_TOP = Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN - HudGauge.HEIGHT;

    /** The images. */
    private final FrontPieces pieces;
    /** The wave. */
    private final FrontWave wave = new FrontWave();
    /** The trail of the board. */
    private final FrontTrail trail = new FrontTrail();
    /** The surfer. */
    private final FrontSurfer surfer;
    /** The drawing. */
    private final FrontPicture picture;
    /** The time since the start of the ride in the picture. */
    private final FrontValue time = new FrontValue();
    /** The ride, <code>null</code> before the first one. */
    private Ride ride;
    /** The speed of the clouds, in pixels per second, positive the way of the surfer. */
    private double clouds;
    /** The time since the end of the ride, in seconds. */
    private double ending;

    /**
     * Create the view. Its images are loaded when they are first drawn, or before by {@link #loadNext()}.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    FrontView(Resources resources, ImageCache images)
    {
        super();
        pieces = new FrontPieces(resources, images);
        surfer = new FrontSurfer(pieces);
        picture = new FrontPicture(pieces, wave, trail, surfer);
    }

    /**
     * Load one more sheet ahead of its use, if there is one left.
     */
    void loadNext()
    {
        pieces.loadNext();
    }

    /**
     * Load all the sheets left.
     */
    public void loadAll()
    {
        boolean left = true;
        while (left)
        {
            left = pieces.loadNext();
        }
    }

    /**
     * Get the number of sheets loaded.
     * 
     * @return The number of sheets.
     */
    public int getLoaded()
    {
        return pieces.getLoaded();
    }

    /**
     * Take the look of an equipment.
     * 
     * @param board What the board shows.
     * @param look What the rest shows.
     */
    void setLook(BoardLook board, GearLook look)
    {
        surfer.setLook(board, look);
    }

    /**
     * Show a ride, from its start or from any time of it.
     * 
     * @param shown The ride, not over.
     * @param wind The wind, that moves the clouds.
     */
    public void start(Ride shown, Wind wind)
    {
        ride = shown;
        ending = 0.0;
        // a wind from the positive x goes to the negative one
        clouds = -FrontTuning.CLOUD_WIND * wind.along() * FrontWave.getWay(shown);
        time.set(shown.getTime());
        wave.start(shown);
        trail.start(wave.getScroll(1.0), shown);
        surfer.start(shown, isLeft());
        picture.getOthers().start(shown);
    }

    /**
     * Follow the ride for a step, once the ride has been updated. After its end, the picture goes on until
     * {@link #isOver()}.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        time.move(time.get() + stepSeconds);
        final RideEnd end = ride.getRecord().map(RideRecord::end).orElse(null);
        if (end == null)
        {
            wave.update(stepSeconds, ride);
            trail.update(time.get(), wave.getScroll(1.0), ride);
            surfer.update(stepSeconds, ride, wave.getScroll(1.0));
        }
        else
        {
            ending = Math.min(FrontTuning.END_SECONDS, ending + stepSeconds);
            final double part = ending / FrontTuning.END_SECONDS;
            wave.finish(stepSeconds, end, 1.0 - part);
            surfer.finish(stepSeconds, end, part);
        }
    }

    /**
     * Follow the other surfers on the wave for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param others The other surfers.
     */
    void follow(double stepSeconds, Others others)
    {
        picture.getOthers().update(stepSeconds, others);
    }

    /**
     * Get the picture.
     * 
     * @return The picture.
     */
    public FrontPicture getPicture()
    {
        return picture;
    }

    /**
     * Check if there is nothing more to show.
     * 
     * @return <code>true</code> some time after the end of the ride.
     */
    public boolean isOver()
    {
        return ending >= FrontTuning.END_SECONDS;
    }

    /**
     * Check if the surfer goes to the left of the picture.
     * 
     * @return <code>true</code> for a wave that opens to the right of the surfer.
     */
    public boolean isLeft()
    {
        return ride.getSide() == PeelSide.RIGHT;
    }

    /**
     * Draw the ride over the whole frame, in place of the beach. The light of the hour goes over it as over the beach.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void render(CommandBuffer commands, double alpha)
    {
        final double now = time.get(alpha);
        picture.render(commands, alpha, now, clouds * now, isLeft());
    }

    /**
     * Draw a mist over the whole frame.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param part How much it covers the frame, from 0 to 1.
     */
    void renderMist(CommandBuffer commands, double part)
    {
        picture.renderMist(commands, part);
    }

    /**
     * Get the column of the surfer in the frame, for the interface and for a finger.
     * 
     * @return The column, in pixels of the frame.
     */
    double getColumn()
    {
        final int column = isLeft() ? FrontTuning.WIDTH - FrontTuning.SURFER : FrontTuning.SURFER;
        return (double) column * FrontTuning.ZOOM;
    }

    /**
     * Get the row of the surfer in the last frame drawn.
     * 
     * @return The row, in pixels of the frame.
     */
    public double getRow()
    {
        return picture.getRow() * FrontTuning.ZOOM;
    }

    /**
     * Get the place of the gauge of the manoeuvres: on the flat water under the surfer, where the picture has nothing
     * to read.
     * 
     * @return The place, in pixels of the frame.
     */
    ScreenArea getGauge()
    {
        final int middle = (int) getColumn();
        return new ScreenArea(middle - HudGauge.WIDTH / 2, GAUGE_TOP, HudGauge.WIDTH, HudGauge.HEIGHT);
    }

    /**
     * Get the wave of the picture.
     * 
     * @return The wave, to read only.
     */
    public FrontWave getWave()
    {
        return wave;
    }

    /**
     * Get the surfer of the picture.
     * 
     * @return The surfer, to read only.
     */
    public FrontSurfer getSurfer()
    {
        return surfer;
    }

    /**
     * Set what is between the wave and the horizon.
     * 
     * @param far What draws it, given the frame to fill and the row of the horizon in pixels of the picture.
     */
    void setFar(ObjIntConsumer<CommandBuffer> far)
    {
        picture.setFar(far);
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        picture.getOthers().close();
        pieces.close();
    }
}
