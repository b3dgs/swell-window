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
package com.b3dgs.swellwindow.lookout;

import com.b3dgs.lionengine.camera.Projection;

/**
 * The eye of the lookout, behind the beach and high over it: where a place of the beach is in the picture, and which
 * place a pixel shows. It looks straight at the ocean, and goes along the coast.
 */
final class LookoutEye
{
    /** The projection. A pixel of its view is a pixel of the picture. */
    private final Projection projection;

    /**
     * Create the eye in front of the start of the beach.
     */
    LookoutEye()
    {
        super();
        projection = new Projection(LookoutTuning.WIDTH, LookoutTuning.HEIGHT, LookoutTuning.WIDTH);
        projection.setReferenceDepth(LookoutTuning.FOCAL);
        projection.setRange(1.0, LookoutTuning.EYE_FAR);
        projection.setVanishingPoint(LookoutTuning.WIDTH / 2.0, LookoutTuning.HORIZON);
        look(0.0);
    }

    /**
     * Go to a place of the coast.
     * 
     * @param x The place alongshore, in meters.
     */
    void look(double x)
    {
        projection.setCamera(x, LookoutTuning.EYE_HEIGHT, -LookoutTuning.EYE_BACK);
    }

    /**
     * Get the place of the coast it is at.
     * 
     * @return The place alongshore, in meters.
     */
    double getX()
    {
        return projection.getCameraX();
    }

    /**
     * Get the column of a place.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The column, in pixels of the picture.
     */
    double toColumn(double x, double y)
    {
        return projection.toScreenX(x, y);
    }

    /**
     * Get the row of the sea or of the sand at a distance.
     * 
     * @param y The distance from the shoreline, in meters.
     * @return The row, in pixels of the picture.
     */
    double toRow(double y)
    {
        return projection.toScreenY(0.0, y);
    }

    /**
     * Get the place alongshore a pixel shows.
     * 
     * @param column The column, in pixels of the picture.
     * @param y The distance from the shoreline of what it shows, in meters.
     * @return The place, in meters.
     */
    double toX(double column, double y)
    {
        return projection.toWorldX(column, y);
    }

    /**
     * Get how large things are at a distance.
     * 
     * @param y The distance from the shoreline, in meters.
     * @return The pixels a meter takes.
     */
    double getScale(double y)
    {
        return projection.getScale(y);
    }

    /**
     * Get the distance from the shoreline of the sea or of the sand a row shows.
     * 
     * @param row The row, in pixels of the picture, under the horizon.
     * @return The distance, in meters.
     */
    static double toPlace(double row)
    {
        return LookoutTuning.EYE_HEIGHT * LookoutTuning.FOCAL / (row - LookoutTuning.HORIZON) - LookoutTuning.EYE_BACK;
    }
}
