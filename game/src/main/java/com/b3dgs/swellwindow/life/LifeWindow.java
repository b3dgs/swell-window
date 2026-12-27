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
package com.b3dgs.swellwindow.life;

import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.solid.Solid;

/**
 * Where the places of the beach are in the view: a {@link ViewWindow} looked at with the meters of the life of the
 * beach.
 */
final class LifeWindow
{
    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;
    /** The part of the beach in view. */
    private ViewWindow window;
    /** The part of the last step to draw. */
    private double alpha;

    /**
     * Create a window, to look at a view.
     * 
     * @param beachHeight The height of the beach, as high as the view without zoom, in pixels.
     */
    LifeWindow(int beachHeight)
    {
        super();
        this.beachHeight = beachHeight;
    }

    /**
     * Look at a part of the beach.
     * 
     * @param view The part of the beach in view.
     * @param part The part of the last step to draw, from 0 to 1.
     */
    void look(ViewWindow view, double part)
    {
        window = view;
        alpha = part;
    }

    /**
     * Get the column of a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The column, in pixels of the beach from the left of the view.
     */
    double toColumn(double x)
    {
        return x * Tuning.VIEW_SCALE - window.getLeft();
    }

    /**
     * Get the row of a place.
     * 
     * @param y The distance from the shoreline, in meters.
     * @return The row, in pixels of the beach from the top of the view.
     */
    double toRow(double y)
    {
        return ViewScale.toRow(y, beachHeight) - window.getTop();
    }

    /**
     * Check if a place is in the view.
     * 
     * @param body The animal, at the end of the last step.
     * @return <code>true</code> if its middle is.
     */
    boolean isIn(LifeBody body)
    {
        return isNear(toColumn(body.getX()), toRow(body.getY()), 0.0, 0.0);
    }

    /**
     * Check if a drawing has a part in the view.
     * 
     * @param column The column of its middle, in pixels of the beach.
     * @param row The row of its middle, in pixels of the beach.
     * @param halfWidth Half of its width, in pixels.
     * @param halfHeight Half of its height, in pixels.
     * @return <code>true</code> if so.
     */
    private boolean isNear(double column, double row, double halfWidth, double halfHeight)
    {
        return column > -halfWidth
               && column < window.getWidth() + halfWidth
               && row > -halfHeight
               && row < window.getHeight() + halfHeight;
    }

    /**
     * Draw an animal.
     * 
     * @param commands The frame to fill.
     * @param sprite The sprite, on its cell.
     * @param body The animal.
     */
    void draw(CommandBuffer commands, Sprite sprite, LifeBody body)
    {
        drawAway(commands, sprite, body, 0.0, 0.0);
    }

    /**
     * Draw somebody, pushed a little out of the way or not.
     * 
     * @param commands The frame to fill.
     * @param sprite The sprite, on its cell.
     * @param body The body.
     * @param room The room it takes.
     */
    void draw(CommandBuffer commands, Sprite sprite, LifeBody body, Solid room)
    {
        drawAway(commands,
                 sprite,
                 body,
                 room.getGiveX(alpha) * Tuning.VIEW_SCALE,
                 -room.getGiveY(alpha) * Tuning.VIEW_SCALE);
    }

    /**
     * Draw a shadow, or anything away from an animal.
     * 
     * @param commands The frame to fill.
     * @param sprite The sprite, on its cell.
     * @param body The animal.
     * @param right The distance to its right, in pixels of the beach.
     * @param down The distance under it on the screen, in pixels of the beach.
     */
    void drawAway(CommandBuffer commands, Sprite sprite, LifeBody body, double right, double down)
    {
        drawAt(commands, sprite, toColumn(body.getX(alpha)) + right, toRow(body.getY(alpha)) + down);
    }

    /**
     * Draw a thing of the sand.
     * 
     * @param commands The frame to fill.
     * @param sprite The sprite, on its cell.
     * @param thing The thing.
     */
    void draw(CommandBuffer commands, Sprite sprite, LifeThing thing)
    {
        draw(commands, sprite, thing.x(), thing.y());
    }

    /**
     * Draw a still thing on a whole pixel of the beach.
     * 
     * @param commands The frame to fill.
     * @param sprite The sprite, on its cell.
     * @param x The place alongshore of its middle, in meters.
     * @param y The distance of its middle from the shoreline, in meters.
     */
    void draw(CommandBuffer commands, Sprite sprite, double x, double y)
    {
        final long column = Math.round(toColumn(x));
        final long row = Math.round(toRow(y));
        drawAt(commands, sprite, (double) column, (double) row);
    }

    /**
     * Draw a sprite on a whole pixel of the frame, if a part of it is in the view.
     * 
     * @param commands The frame to fill.
     * @param sprite The sprite.
     * @param column The column, in pixels of the beach from the left of the view.
     * @param row The row, in pixels of the beach from the top of the view.
     */
    private void drawAt(CommandBuffer commands, Sprite sprite, double column, double row)
    {
        if (isNear(column, row, sprite.getWidth() / 2.0, sprite.getHeight() / 2.0))
        {
            final double zoom = window.getViewport().zoom();
            sprite.render(commands, Math.round(column * zoom) / zoom, Math.round(row * zoom) / zoom);
        }
    }

    /**
     * Get the first column in the view.
     * 
     * @return The column, in pixels of the beach from its start.
     */
    int getLeft()
    {
        return window.getLeft();
    }

    /**
     * Get the column after the last one in the view.
     * 
     * @return The column, in pixels of the beach from its start.
     */
    int getRight()
    {
        return window.getLeft() + window.getWidth();
    }
}
