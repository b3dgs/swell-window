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
import com.b3dgs.lionengine.camera.CameraView;

/**
 * The part of the beach on the screen: it follows the player alongshore, without going past the ends of the beach, and
 * never moves across the shore.
 */
final class BeachView
{
    /** The camera, in the meters of the beach. */
    private final Camera camera;
    /** The numbers of the camera. */
    private final CameraView view;

    /**
     * Create a view centered on the player.
     * 
     * @param width The width of the frame, in pixels.
     * @param height The height of the frame, in pixels.
     * @param beachLength The length of the beach, in meters.
     * @param surfer The player to follow.
     */
    BeachView(int width, int height, double beachLength, Surfer surfer)
    {
        super();
        final double scale = Tuning.VIEW_SCALE;
        camera = new Camera(width, height, width / scale);
        view = camera.getView();
        // as high as the view, so the view stays across the shore
        camera.setBounds(0.0, -Tuning.VIEW_LAND, beachLength, height / scale - Tuning.VIEW_LAND);
        final var follow = camera.getFollow();
        follow.setLookup((key, position) ->
        {
            position[0] = surfer.getX();
            position[1] = surfer.getY();
            return true;
        });
        follow.setDeadZone(Tuning.VIEW_FOLLOW_ZONE, 1.0);
        follow.setTimeConstant(Tuning.VIEW_FOLLOW_SECONDS);
        follow.start(1L);
        camera.snap();
    }

    /**
     * Keep the place of the last step, to draw between both. To call before {@link #update(double)}.
     */
    void capture()
    {
        camera.capture();
    }

    /**
     * Follow the player.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        camera.update(stepSeconds);
    }

    /**
     * Get the column of the beach at the left of the view.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The column, in pixels from the start of the beach.
     */
    int getLeft(double alpha)
    {
        return camera.getPixelX(alpha);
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
     * Get the column of the frame of a place.
     * 
     * @param x The place alongshore, in meters.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The column, in pixels.
     */
    double toScreenX(double x, double alpha)
    {
        return x * view.getScale(alpha) + view.getOffsetX(alpha);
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
        return view.getOffsetY(alpha) - y * view.getScale(alpha);
    }

    /**
     * Get the place under a column of the frame.
     * 
     * @param screenX The column, in pixels.
     * @return The place alongshore, in meters.
     */
    double toX(double screenX)
    {
        return (screenX - view.getPickingOffsetX(1.0)) / view.getScale(1.0);
    }

    /**
     * Get the place under a row of the frame.
     * 
     * @param screenY The row, in pixels from the top.
     * @return The distance from the shoreline, in meters.
     */
    double toY(double screenY)
    {
        return (view.getPickingOffsetY(1.0) - screenY) / view.getScale(1.0);
    }
}
