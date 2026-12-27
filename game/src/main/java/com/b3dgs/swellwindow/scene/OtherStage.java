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
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.others.OtherBubble;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.surfer.view.BubblePainter;
import com.b3dgs.swellwindow.surfer.view.OtherPainter;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenPlaces;

/**
 * The other surfers in the scene: what they do, and how they are drawn from above, with their bubbles in both views.
 */
public final class OtherStage implements AutoCloseable
{
    /** Way up from the board of the player seen from the front to its head, in pixels of the frame. */
    private static final double HEAD_FRONT = 92.0;
    /** Way up from a surfer seen from above to its head, in pixels of the view without any zoom. */
    private static final double HEAD = 12.0;
    /** Half of the width of the largest bubble, and its height over the end of its tail, in pixels of the frame. */
    private static final double BUBBLE = 96.0;

    /** The surfers. */
    private final Others others;
    /** What draws them from above. */
    private final OtherPainter painter;
    /** What draws their bubbles. */
    private final BubblePainter bubbles;
    /** The time, in seconds. */
    private double time;

    /**
     * Create the other surfers.
     * 
     * @param resources The game resources.
     * @param images The images of the game.
     * @param others The surfers.
     */
    private OtherStage(Resources resources, ImageCache images, Others others)
    {
        super();
        this.others = others;
        painter = new OtherPainter(resources, images);
        bubbles = new BubblePainter(resources, images);
    }

    /**
     * Create the other surfers.
     * 
     * @param resources The game resources.
     * @param images The images of the game.
     * @param others The surfers.
     * @return The stage.
     */
    static OtherStage of(Resources resources, ImageCache images, Others others)
    {
        return new OtherStage(resources, images, others);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves.
     * @param beach The beach.
     * @param surfer The player.
     */
    void update(double stepSeconds, SlotWaves waves, Beach beach, Surfer surfer)
    {
        time += stepSeconds;
        others.update(stepSeconds, waves, beach, surfer);
        painter.update(stepSeconds, others, surfer.getX(), waves.getBroken());
    }

    /**
     * Draw from above those who are under the waves.
     * 
     * @param commands The buffer of the frame.
     * @param view The view.
     * @param alpha The position between the last two steps, from 0 to 1.
     */
    void renderUnder(CommandBuffer commands, BeachView view, double alpha)
    {
        painter.renderUnder(commands, view, alpha);
    }

    /**
     * Draw from above those who are not under the waves.
     * 
     * @param commands The buffer of the frame.
     * @param view The view.
     * @param alpha The position between the last two steps, from 0 to 1.
     */
    void renderOver(CommandBuffer commands, BeachView view, double alpha)
    {
        painter.renderOver(commands, view, alpha);
    }

    /**
     * Draw the bubbles over those who are seen from above, and the arrow over the one the next wave belongs to.
     * 
     * @param commands The buffer of the frame, without any zoom.
     * @param view The view.
     * @param surfer The player.
     * @param alpha The position between the last two steps, from 0 to 1.
     */
    void renderBubbles(CommandBuffer commands, BeachView view, Surfer surfer, double alpha)
    {
        others.getFirst()
              .filter(first -> first.getBubble().getCry().isEmpty())
              .ifPresent(first -> bubbles.renderFirst(commands,
                                                      time,
                                                      view.toScreenX(first.getX(alpha)),
                                                      getHead(view, first.getY(alpha))));
        for (final Other other : others.getAll())
        {
            final double x = view.toScreenX(other.getX(alpha));
            if (x > 0.0 && x < Tuning.VIEW_WIDTH)
            {
                final double y = getHead(view, other.getY(alpha));
                render(commands, other.getBubble(), others.getAnger(other), x, y);
            }
        }
        render(commands, others.getBubble(), 0.0, view.toScreenX(surfer.getX()), getHead(view, surfer.getY()));
    }

    /**
     * Draw a bubble over a surfer, under the compass if it is there: it goes lower than the other panels of the top.
     * 
     * @param commands The buffer of the frame, without any zoom.
     * @param bubble The bubble.
     * @param anger How angry the surfer is, from 0 to 1.
     * @param x The surfer, in pixels of the frame.
     * @param y Its head, in pixels of the frame.
     */
    private void render(CommandBuffer commands, OtherBubble bubble, double anger, double x, double y)
    {
        final ScreenArea compass = ScreenPlaces.COMPASS;
        final boolean beside = x < compass.x() - BUBBLE;
        final double row = beside ? y : Math.max(y, compass.y() + compass.height() + BUBBLE);
        bubbles.render(commands, bubble, anger, x, row);
    }

    /**
     * Get the row of the head of a surfer seen from above.
     * 
     * @param view The view.
     * @param y Its distance from the shoreline, in meters.
     * @return The row, in pixels of the frame.
     */
    private static double getHead(BeachView view, double y)
    {
        return view.toScreenY(y) - HEAD * view.getZoom();
    }

    /**
     * Draw the bubbles over those who are seen from the front.
     * 
     * @param commands The buffer of the frame, without any zoom.
     * @param view The view from the front.
     */
    void renderBubbles(CommandBuffer commands, FrontView view)
    {
        view.getPicture()
            .placeOthers(head -> render(commands,
                                        head.other().getBubble(),
                                        others.getAnger(head.other()),
                                        head.x(),
                                        head.y()));
        render(commands, others.getBubble(), 0.0, view.getColumn(), view.getRow() - HEAD_FRONT);
    }

    /**
     * Get the surfers.
     * 
     * @return The surfers.
     */
    Others getOthers()
    {
        return others;
    }

    @Override
    public void close()
    {
        painter.close();
        bubbles.close();
    }
}
