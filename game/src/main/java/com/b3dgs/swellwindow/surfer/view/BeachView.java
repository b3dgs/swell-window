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

import com.b3dgs.lionengine.Easing;
import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.camera.Camera;
import com.b3dgs.lionengine.camera.CameraBounds;
import com.b3dgs.lionengine.camera.CameraView;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * The part of the beach on the screen, which follows the player without going past the limits of the beach. On the sand
 * it shows the whole beach across the shore, looks ahead of a player that walks alongshore, and comes back over one
 * that stops. In the water it is closer by {@link Tuning#VIEW_WATER_ZOOM}, follows the player both ways and looks ahead
 * toward the ocean. The zoom goes from one to the other during the entry and the exit. In the water, the
 * {@link FarView} shows the sea from as far as the sand does, for a while.
 */
public final class BeachView
{
    /** Zoom on the sand. */
    private static final double SAND_ZOOM = 1.0;

    /** The player. */
    private final Surfer surfer;
    /** The camera, in the meters of the beach. */
    private final Camera camera;
    /** The camera in the frame to draw. */
    private final CameraView frame = new CameraView();
    /** The camera at the current state, for the step and the interface. */
    private final CameraView current = new CameraView();
    /** The length of the beach, in meters. */
    private final double length;
    /** The part of the beach in a frame. */
    private final ViewWindow window;
    /** The place alongshore of the player at the last step, in meters. */
    private double lastX;
    /** How far the view looks ahead alongshore, as a part of its width, positive to the right. */
    private double lead;
    /** The zoom of the place of the player, on the sand or in the water. */
    private final ViewEase near = new ViewEase(SAND_ZOOM);
    /** The far view. */
    private final FarView far = new FarView();

    /**
     * Create a view centered on the player, as on the sand.
     * 
     * @param width The width of the frame, in pixels.
     * @param height The height of the frame, in pixels.
     * @param beachLength The length of the beach, in meters.
     * @param surfer The player to follow.
     */
    public BeachView(int width, int height, double beachLength, Surfer surfer)
    {
        super();
        this.surfer = surfer;
        length = beachLength;
        final double scale = Tuning.VIEW_SCALE;
        camera = new Camera(width, height, width / scale);
        window = new ViewWindow(width, height);
        lastX = surfer.getX();
        camera.getBounds().set(0.0, -Tuning.VIEW_LAND, beachLength, SeaTuning.SEA_OUT);
        final var follow = camera.getFollow();
        follow.setLookup((key, position) ->
        {
            position[0] = surfer.getX();
            position[1] = surfer.getY();
            return true;
        });
        follow.setTimeConstant(Tuning.VIEW_FOLLOW_SECONDS);
        follow.start(1L);
        camera.snap();
        frame.sample(camera, 1.0);
        current.sample(camera, 1.0);
    }

    /**
     * Get the middle of the view closest to a place, the view staying in the limits of the beach.
     * 
     * @param place The place, in meters.
     * @param size The size of the view, in meters.
     * @param min The lowest place in view, in meters.
     * @param max The highest place in view, in meters.
     * @return The middle, in meters, the one of the limits when the view is as large as them.
     */
    private static double limit(double place, double size, double min, double max)
    {
        final double low = min + size / 2.0;
        final double high = max - size / 2.0;
        return low < high ? Curve.clamp(place, low, high) : (min + max) / 2.0;
    }

    /**
     * Check if the view is the one of the water.
     * 
     * @param state The state of the player.
     * @return <code>true</code> on the water and on the way to it, <code>false</code> on the sand.
     */
    private static boolean isWater(SurferState state)
    {
        return state == SurferState.ENTERING || state.isInWater();
    }

    /**
     * Keep the place of the last step, to draw between both. To call before {@link #update(double)}.
     */
    public void capture()
    {
        camera.capture();
        current.sample(camera, 1.0);
    }

    /**
     * Look at the sea from farther for a while, or for as long again. Nothing happens when {@link #isFarOffered()} says
     * no.
     */
    public void lookFar()
    {
        if (isFarOffered())
        {
            far.open();
        }
    }

    /**
     * Come back from the far view at once, with the same calm.
     */
    public void lookNear()
    {
        far.close(FarTuning.FAR_CLOSE_SECONDS);
    }

    /**
     * Check if the player can look far: from the water, without a wave to answer. The view of the sand is as far
     * already; a broken wave that comes, a wave paddled for and a ride ask for presses on time, seen from close.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isFarOffered()
    {
        return surfer.getState().isAfloat() && surfer.getWave().isEmpty();
    }

    /**
     * Follow the player, and come closer or go back as it enters or leaves the water, or looks far out.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        near.go(isWater(surfer.getState()) ? Tuning.VIEW_WATER_ZOOM : SAND_ZOOM, Tuning.VIEW_ZOOM_SECONDS);
        near.update(stepSeconds);
        if (!isFarOffered())
        {
            far.close(FarTuning.FAR_HASTE_SECONDS);
        }
        far.update(stepSeconds);
        lookAhead(stepSeconds, zoom(stepSeconds));
        camera.update(stepSeconds);
        current.sample(camera, 1.0);
    }

    /**
     * Change the zoom, and bring the middle of the view closer to the player as much, or farther: the zoom of the
     * camera keeps its middle, so the player would leave its place in the frame. The far view goes by equal factors,
     * not by equal steps: this is how a zoom looks even. It also opens the limit of the sea, that holds the view.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @return How many times larger the part of the beach in view gets in the step.
     */
    private double zoom(double stepSeconds)
    {
        final double last = camera.getZoom().getValue();
        final double zoom = near.getValue() * StrictMath.pow(FarTuning.FAR_ZOOM / near.getValue(), far.getPart());
        // as an animation of one step, so that the frames between two steps have a zoom between both
        camera.getZoom().animate(zoom, stepSeconds, Easing.LINEAR);
        final double wider = last / zoom;
        camera.translate((camera.getX() - surfer.getX()) * (wider - 1.0),
                         (camera.getY() - surfer.getY()) * (wider - 1.0));
        final double out = Values.lerp(SeaTuning.SEA_OUT, SeaTuning.SEA_FAR, far.getPart());
        camera.getBounds().set(0.0, -Tuning.VIEW_LAND, length, out);
        return wider;
    }

    /**
     * Look ahead of the player: alongshore as fast as it goes, and toward the ocean. The view aims at a place it can
     * reach, so it slows down before a limit.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param wider How many times larger the part in view gets in the step.
     */
    private void lookAhead(double stepSeconds, double wider)
    {
        final double x = surfer.getX();
        final double y = surfer.getY();
        final double speed = (x - lastX) / stepSeconds;
        lastX = x;
        // a ride is slower than the walk of the wide view, and has to show where the wave goes
        final double fast = surfer.getState() == SurferState.RIDING ? RideTuning.VIEW_RIDE_SPEED
                                                                    : Tuning.PLAYER_WALK_SPEED;
        final double full = Tuning.VIEW_LEAD * Curve.clamp(speed / fast, -1.0, 1.0);
        lead = Values.lerp(full, lead, StrictMath.exp(-stepSeconds / Tuning.VIEW_LEAD_SECONDS));

        final double width = current.getWidth() * wider;
        final double height = current.getHeight() * wider;
        final CameraBounds bounds = camera.getBounds();
        final double aimX = limit(x + lead * width, width, bounds.getMinX(), bounds.getMaxX());
        // from the sand, the view stays across the shore: the open sea only shows from the water
        final double outer = isWater(surfer.getState()) ? bounds.getMaxY() : ViewScale.fromHeight(Tuning.VIEW_HEIGHT);
        final double aimY = limit(y + Tuning.VIEW_WATER_LEAD * height, height, bounds.getMinY(), outer);
        camera.getFollow().setOffset(aimX - x, aimY - y);
    }

    /**
     * Look at the part of the beach of a frame. To call before the frame is drawn.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The part in view, the same object changed at each look.
     */
    public ViewWindow look(double alpha)
    {
        final double scale = Tuning.VIEW_SCALE;
        frame.sample(camera, alpha);
        final double top = frame.getBottom() + frame.getHeight();
        window.look(frame.getLeft() * scale,
                    (SeaTuning.SEA_OUT - top) * scale,
                    frame.getScale() / scale);
        return window;
    }

    /**
     * Get the part of the beach of the last {@link #look(double)}.
     * 
     * @return The part in view, the start of the beach before the first look.
     */
    ViewWindow getWindow()
    {
        return window;
    }

    /**
     * Get the camera of the last {@link #look(double)}, to place what is drawn in the frame.
     * 
     * @return The camera in the frame, the one of the start before the first look.
     */
    CameraView getFrame()
    {
        return frame;
    }

    /**
     * Get the place alongshore of the middle of the view.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return camera.getX();
    }

    /**
     * Get the distance from the shoreline of the middle of the view.
     * 
     * @return The distance, in meters, positive toward the ocean.
     */
    public double getY()
    {
        return camera.getY();
    }

    /**
     * Get how many times larger than from the sand the world is drawn.
     * 
     * @return The zoom, 1 on the sand.
     */
    public double getZoom()
    {
        return camera.getZoom().getValue();
    }

    /**
     * Get the far view.
     * 
     * @return The far view, to read only.
     */
    public FarView getFar()
    {
        return far;
    }

    /**
     * Get the column of the frame of a place at the current state.
     * 
     * @param x The place alongshore, in meters.
     * @return The column, in pixels.
     */
    public double toScreenX(double x)
    {
        return current.toScreenX(x);
    }

    /**
     * Get the row of the frame of a place at the current state.
     * 
     * @param y The distance from the shoreline, in meters.
     * @return The row, in pixels from the top.
     */
    public double toScreenY(double y)
    {
        return current.toScreenY(y);
    }

    /**
     * Get the place under a column of the frame.
     * 
     * @param screenX The column, in pixels.
     * @return The place alongshore, in meters.
     */
    public double toX(double screenX)
    {
        return current.toPickingX(screenX);
    }

    /**
     * Get the place under a row of the frame.
     * 
     * @param screenY The row, in pixels from the top.
     * @return The distance from the shoreline, in meters.
     */
    public double toY(double screenY)
    {
        return current.toPickingY(screenY);
    }
}
