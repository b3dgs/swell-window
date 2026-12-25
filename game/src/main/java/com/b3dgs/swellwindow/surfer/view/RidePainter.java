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

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.AnimationLoop;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.lineup.LineupPeak;
import com.b3dgs.swellwindow.surfer.LineupMark;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Draws the lineup and the ride seen from above, from the sheets of {@code ride/} and {@code sprites/}: the mark of
 * the place to wait on the water and the side its wave opens to, the wake and the sprays of the board, and the surfer
 * over its board, in the stance of its {@link RidePose}. It takes the place of the {@link SurferSprite} while there is
 * a stance.
 */
public final class RidePainter implements AutoCloseable
{
    /** The path of the images of the surfer. */
    private static final String PATH = "sprites/rider";
    /** Way from the middle of the mark to the one of its chevrons, in pixels. */
    private static final double PEEL = 20.0;
    /** The layer of the marks: over the one of the world, that the light of the hour colors, under the interface. */
    static final int MARK_LAYER = 1;

    /** The images. */
    private final SheetGroup group;
    /** The surfer. */
    private final SpriteSheet stances;
    /** The wake. */
    private final SpriteSheet wakes;
    /** The marks. */
    private final SpriteSheet marks;
    /** The surfer and its board. */
    private final SurferLayers layers;
    /** The sprite of a piece of the wake. */
    private final Sprite wakeSprite;
    /** The sprite of a mark. */
    private final Sprite markSprite;
    /** The animation of the surfer. */
    private final Animator animator = new Animator();
    /** The stance. */
    private final RidePose pose = new RidePose();
    /** What the board leaves. */
    private final RideWake wake = new RideWake();
    /** The stance played, <code>null</code> for none. */
    private RideStance played;

    /**
     * Load the sheets.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    RidePainter(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        stances = loader.load(group, new ResourceKey(PATH + ".json"));
        wakes = loader.load(group, new ResourceKey("ride/wake.json"));
        marks = loader.load(group, new ResourceKey("ride/lineup.json"));
        layers = SurferLayers.of(resources, stances, images, PATH);
        wakeSprite = new Sprite(wakes);
        markSprite = new Sprite(marks);
        markSprite.setLayer(MARK_LAYER);
    }

    /**
     * Take the look of an equipment.
     * 
     * @param board What the board shows.
     * @param suit The color of the wetsuit.
     */
    void setLook(BoardLook board, GearColor suit)
    {
        layers.setLook(board, suit);
    }

    /**
     * Follow the surfer for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The surfer.
     * @param facing The direction shown.
     * @param outside <code>true</code> if it is beyond the break.
     */
    void update(double stepSeconds, Surfer surfer, Facing facing, boolean outside)
    {
        pose.update(stepSeconds, surfer, outside);
        final RideStance stance = pose.getStance().orElse(null);
        wake.update(stepSeconds, surfer, facing, stance);
        if (stance != null)
        {
            final Animation animation = stances.getAnimation(stance.getName(facing));
            if (stance == played)
            {
                // a turn goes on with the same frame, in the other direction
                animator.replace(animation);
                animator.update(stepSeconds);
            }
            else
            {
                animator.play(animation);
            }
            layers.setFrame(animator.getFrame());
        }
        played = stance;
    }

    /**
     * Check if the surfer is drawn here.
     * 
     * @return <code>true</code> with a stance.
     */
    boolean isShown()
    {
        return played != null;
    }

    /**
     * Draw the wake on the water.
     * 
     * @param commands The frame to fill.
     * @param view The view.
     */
    void renderWater(CommandBuffer commands, BeachView view)
    {
        for (final RideWake.Piece piece : wake.getPieces())
        {
            wakeSprite.setFrame(getFrame(wakes.getAnimation(piece.name()), wake.getAge(piece)));
            render(commands, view, wakeSprite, piece.x(), piece.y());
        }
    }

    /**
     * Draw the marks of the places to wait: those of the peaks, pale, then the one of the wave that comes to the
     * player.
     * 
     * @param commands The frame to fill.
     * @param view The view.
     * @param spot The place to wait for that wave.
     */
    void renderSpot(CommandBuffer commands, BeachView view, LineupSpot spot)
    {
        for (final LineupMark mark : spot.getMarks().getSeen())
        {
            renderMark(commands, view, mark, spot.getTime());
        }
        if (spot.getMark().isSeen())
        {
            renderMark(commands, view, spot.getMark(), spot.getTime());
        }
    }

    /**
     * Draw the mark of a place to wait, with the sides the wave opens to, in its own yellow whatever the hour.
     * 
     * @param commands The frame to fill.
     * @param view The view.
     * @param mark The mark.
     * @param time The time of its animation, in seconds.
     */
    private void renderMark(CommandBuffer commands, BeachView view, LineupMark mark, double time)
    {
        markSprite.setAlpha(mark.getOpacity());
        markSprite.setFrame(getFrame(marks.getAnimation("spot"), time));
        render(commands, view, markSprite, mark.getX(), mark.getY());
        mark.getPeak().filter(LineupPeak::open).ifPresent(peak ->
        {
            final double away = PEEL / Tuning.VIEW_SCALE;
            // seen from above, the left of a surfer that goes to the shore is the right of the picture
            if (peak.side() != PeelSide.RIGHT)
            {
                markSprite.setFrame(getFrame(marks.getAnimation("peel_right"), time));
                render(commands, view, markSprite, mark.getX() + away, mark.getY());
            }
            if (peak.side() != PeelSide.LEFT)
            {
                markSprite.setFrame(getFrame(marks.getAnimation("peel_left"), time));
                render(commands, view, markSprite, mark.getX() - away, mark.getY());
            }
        });
    }

    /**
     * Draw the surfer in its stance.
     * 
     * @param commands The frame to fill.
     * @param view The view.
     * @param x Its place alongshore, in meters.
     * @param y Its distance from the shoreline, in meters.
     */
    void render(CommandBuffer commands, BeachView view, double x, double y)
    {
        final ViewWindow window = view.getWindow();
        layers.render(commands,
                      window.toViewportX(view.getFrame().toScreenX(x)),
                      window.toViewportY(view.getFrame().toScreenY(y)));
    }

    /**
     * Draw a sprite, at a whole pixel of the frame.
     * 
     * @param commands The frame to fill.
     * @param view The view, that looks at the same time.
     * @param sprite The sprite.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    private static void render(CommandBuffer commands,
                               BeachView view,
                               Sprite sprite,
                               double x,
                               double y)
    {
        final ViewWindow window = view.getWindow();
        sprite.render(commands,
                      window.toViewportX(view.getFrame().toScreenX(x)),
                      window.toViewportY(view.getFrame().toScreenY(y)));
    }

    /**
     * Get the cell of an animation at a time, its frames of the same duration.
     * 
     * @param animation The animation.
     * @param time The time since its start, in seconds.
     * @return The cell: the last one once over, unless it is a loop.
     */
    private static int getFrame(Animation animation, double time)
    {
        final int index = (int) (time / animation.getFrameDuration(0));
        final int count = animation.getFrameCount();
        final int last = Math.min(count - 1, index);
        return animation.getFrame(animation.getLoop() == AnimationLoop.LOOP ? index % count : last);
    }

    /**
     * Get the stance.
     * 
     * @return The stance of the surfer.
     */
    RidePose getPose()
    {
        return pose;
    }

    /**
     * Get what the board leaves on the water.
     * 
     * @return The wake.
     */
    RideWake getWake()
    {
        return wake;
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        layers.close();
        group.release();
    }
}
