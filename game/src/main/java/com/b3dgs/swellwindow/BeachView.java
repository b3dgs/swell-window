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

import com.b3dgs.lionengine.camera.Camera;
import com.b3dgs.lionengine.camera.CameraBounds;
import com.b3dgs.lionengine.camera.CameraView;

/**
 * The part of the beach on the screen, which follows the player without going past the limits of the beach. On the sand
 * it shows the whole beach across the shore, looks ahead of a player that walks alongshore, and comes back over one
 * that stops. In the water it is closer by {@link Tuning#VIEW_WATER_ZOOM}, follows the player both ways and looks ahead
 * toward the ocean. The zoom goes from one to the other during the entry and the exit.
 */
final class BeachView
{
    /** Zoom on the sand. */
    private static final double SAND_ZOOM = 1.0;

    /** The player. */
    private final Surfer surfer;
    /** The camera, in the meters of the beach. */
    private final Camera camera;
    /** The numbers of the camera, read through {@link #sample(double)}. */
    private final CameraView view = new CameraView();
    /** The part of the beach in a frame. */
    private final ViewWindow window;
    /** The place alongshore of the player at the last step, in meters. */
    private double lastX;
    /** How far the view looks ahead alongshore, as a part of its width, positive to the right. */
    private double lead;
    /** The zoom before the last step. */
    private double lastZoom = SAND_ZOOM;

    /**
     * Create a view centered on the player, as on the sand.
     * 
     * @param width The width of the frame, in pixels.
     * @param height The height of the frame, in pixels.
     * @param beachLength The length of the beach, in meters.
     * @param surfer The player to follow.
     */
    BeachView(int width, int height, double beachLength, Surfer surfer)
    {
        super();
        this.surfer = surfer;
        final double scale = Tuning.VIEW_SCALE;
        camera = new Camera(width, height, width / scale);
        window = new ViewWindow(width, height);
        lastX = surfer.getX();
        // as high as the view of the sand, so that one stays across the shore
        camera.getBounds().set(0.0, -Tuning.VIEW_LAND, beachLength, height / scale - Tuning.VIEW_LAND);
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
     * Keep the place of the last step, to draw between both. To call before {@link #update(double)}.
     */
    void capture()
    {
        camera.capture();
    }

    /**
     * Follow the player, and come closer or go back as it enters or leaves the water.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        final SurferState state = surfer.getState();
        final boolean water = state == SurferState.ENTERING || state.isInWater();
        final double zoom = water ? Tuning.VIEW_WATER_ZOOM : SAND_ZOOM;
        if (Double.compare(camera.getZoom().getTarget(), zoom) != 0)
        {
            camera.getZoom().animate(zoom, Tuning.VIEW_ZOOM_SECONDS);
        }
        keepPlayer();
        lookAhead(stepSeconds);
        camera.update(stepSeconds);
    }

    /**
     * Bring the middle of the view closer to the player as much as the zoom of the last step did, or farther: the zoom
     * of the camera keeps its middle, so the player would leave its place in the frame.
     */
    private void keepPlayer()
    {
        final double zoom = camera.getZoom().getValue();
        final double closer = lastZoom / zoom - 1.0;
        camera.translate((camera.getX() - surfer.getX()) * closer, (camera.getY() - surfer.getY()) * closer);
        lastZoom = zoom;
    }

    /**
     * Look ahead of the player: alongshore as fast as it goes, and toward the ocean. The view aims at a place it can
     * reach, so it slows down before a limit.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void lookAhead(double stepSeconds)
    {
        final double x = surfer.getX();
        final double y = surfer.getY();
        final double speed = (x - lastX) / stepSeconds;
        lastX = x;
        // a ride is slower than the walk of the wide view, and has to show where the wave goes
        final double fast = surfer.getState() == SurferState.RIDING ? RideTuning.VIEW_RIDE_SPEED
                                                                    : Tuning.PLAYER_WALK_SPEED;
        final double full = Tuning.VIEW_LEAD * Curve.clamp(speed / fast, -1.0, 1.0);
        lead = Curve.mix(full, lead, StrictMath.exp(-stepSeconds / Tuning.VIEW_LEAD_SECONDS));

        final CameraView now = sample(1.0);
        final double width = now.getWidth();
        final double height = now.getHeight();
        final CameraBounds bounds = camera.getBounds();
        final double aimX = limit(x + lead * width, width, bounds.getMinX(), bounds.getMaxX());
        final double aimY = limit(y + Tuning.VIEW_WATER_LEAD * height,
                                  height,
                                  bounds.getMinY(),
                                  bounds.getMaxY());
        camera.getFollow().setOffset(aimX - x, aimY - y);
    }

    /**
     * Read the camera at a moment of the last step. The drawing and the step ask for different moments, in any order,
     * so each question reads the camera again.
     * 
     * @param alpha The part of the last step, from 0 to 1, 1 for the current state.
     * @return The numbers of the camera, the same object changed at each call.
     */
    private CameraView sample(double alpha)
    {
        view.sample(camera, alpha);
        return view;
    }

    /**
     * Look at the part of the beach of a frame.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The part in view, the same object changed at each look.
     */
    ViewWindow look(double alpha)
    {
        final double scale = Tuning.VIEW_SCALE;
        final CameraView frame = sample(alpha);
        final double top = frame.getBottom() + frame.getHeight();
        window.look(frame.getLeft() * scale,
                    (camera.getBounds().getMaxY() - top) * scale,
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
     * Get the place alongshore of the middle of the view.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return camera.getX();
    }

    /**
     * Get the distance from the shoreline of the middle of the view.
     * 
     * @return The distance, in meters, positive toward the ocean.
     */
    double getY()
    {
        return camera.getY();
    }

    /**
     * Get how many times larger than from the sand the world is drawn.
     * 
     * @return The zoom, 1 on the sand.
     */
    double getZoom()
    {
        return camera.getZoom().getValue();
    }

    /**
     * Get the column of the frame of a place.
     * 
     * @param x The place alongshore, in meters.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The column, in pixels.
     */
    double toScreenX(double x, double alpha)
    {
        return sample(alpha).toScreenX(x);
    }

    /**
     * Get the row of the frame of a place.
     * 
     * @param y The distance from the shoreline, in meters.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The row, in pixels from the top.
     */
    double toScreenY(double y, double alpha)
    {
        return sample(alpha).toScreenY(y);
    }

    /**
     * Get the place under a column of the frame.
     * 
     * @param screenX The column, in pixels.
     * @return The place alongshore, in meters.
     */
    double toX(double screenX)
    {
        return sample(1.0).toPickingX(screenX);
    }

    /**
     * Get the place under a row of the frame.
     * 
     * @param screenY The row, in pixels from the top.
     * @return The distance from the shoreline, in meters.
     */
    double toY(double screenY)
    {
        return sample(1.0).toPickingY(screenY);
    }
}
