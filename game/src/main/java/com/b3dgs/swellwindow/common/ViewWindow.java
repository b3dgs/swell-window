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
package com.b3dgs.swellwindow.common;

import com.b3dgs.lionengine.render.Viewport;

/**
 * The part of the beach a frame shows. The world is drawn in the pixels of the beach, those of the sheets, from the
 * start of the beach alongshore and from the outer limit of the view across the shore; the {@link Viewport} makes them
 * larger by the zoom. A frame starts at a pixel of the frame, not only at a pixel of the beach: the first pixels of the
 * beach may be cut by the edge, so a zoomed view moves as finely as one that is not. Before the first look, it shows
 * the start of the beach without zoom.
 */
public final class ViewWindow
{
    /** Middle of a pixel of the frame. */
    private static final double HALF = 0.5;

    /** The width of the frame, in pixels. */
    private final int frameWidth;
    /** The height of the frame, in pixels. */
    private final int frameHeight;
    /** The place of the world in the frame, replaced when it changes only. */
    private Viewport viewport;
    /** The first column shown, in pixels of the beach. */
    private int left;
    /** The first row shown, in pixels of the beach. */
    private int top;
    /** The number of columns shown, those cut included, in pixels of the beach. */
    private int width;
    /** The number of rows shown, those cut included, in pixels of the beach. */
    private int height;

    /**
     * Create a window at the start of the beach, without zoom.
     * 
     * @param frameWidth The width of the frame, in pixels.
     * @param frameHeight The height of the frame, in pixels.
     */
    public ViewWindow(int frameWidth, int frameHeight)
    {
        super();
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        width = frameWidth;
        height = frameHeight;
        viewport = new Viewport(0, 0, frameWidth, frameHeight);
    }

    /**
     * Look at a part of the beach.
     * 
     * @param x The place alongshore of the left of the frame, in pixels of the beach.
     * @param y The place across the shore of the top of the frame, in pixels of the beach from the outer limit.
     * @param zoom The pixels of the frame in one of the beach.
     */
    public void look(double x, double y, double zoom)
    {
        // in whole pixels of the frame first, so a place on the edge of a pixel never goes to the one before
        final long frameX = Math.round(x * zoom);
        final long frameY = Math.round(y * zoom);
        left = (int) Math.floor((frameX + HALF) / zoom);
        top = (int) Math.floor((frameY + HALF) / zoom);
        final int cutX = (int) Math.round(frameX - left * zoom);
        final int cutY = (int) Math.round(frameY - top * zoom);
        width = (int) Math.ceil((frameWidth + cutX) / zoom);
        height = (int) Math.ceil((frameHeight + cutY) / zoom);
        final float factor = (float) zoom;
        if (viewport.x() != -cutX || viewport.y() != -cutY || Float.compare(viewport.zoom(), factor) != 0)
        {
            viewport = new Viewport(-cutX, -cutY, frameWidth + cutX, frameHeight + cutY, factor);
        }
    }

    /**
     * Get the place of the world in the frame.
     * 
     * @return The viewport to draw the world in.
     */
    public Viewport getViewport()
    {
        return viewport;
    }

    /**
     * Get the first column shown.
     * 
     * @return The column, in pixels of the beach from its start.
     */
    public int getLeft()
    {
        return left;
    }

    /**
     * Get the first row shown.
     * 
     * @return The row, in pixels of the beach from the outer limit.
     */
    public int getTop()
    {
        return top;
    }

    /**
     * Get the number of columns shown.
     * 
     * @return The number of columns, in pixels of the beach, those cut by an edge included.
     */
    public int getWidth()
    {
        return width;
    }

    /**
     * Get the number of rows shown.
     * 
     * @return The number of rows, in pixels of the beach, those cut by an edge included.
     */
    public int getHeight()
    {
        return height;
    }

    /**
     * Get the column to draw at, in the viewport, to be on a whole pixel of the frame.
     * 
     * @param frameX The column of the frame, in pixels.
     * @return The column, in pixels of the beach from the left of the viewport.
     */
    public double toViewportX(double frameX)
    {
        final long column = Math.round(frameX) - viewport.x();
        return column / (double) viewport.zoom();
    }

    /**
     * Get the row to draw at, in the viewport, to be on a whole pixel of the frame.
     * 
     * @param frameY The row of the frame, in pixels.
     * @return The row, in pixels of the beach from the top of the viewport.
     */
    public double toViewportY(double frameY)
    {
        final long row = Math.round(frameY) - viewport.y();
        return row / (double) viewport.zoom();
    }
}
