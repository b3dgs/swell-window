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

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.paddle.PaddleWaves;

/**
 * Draws the other surfers seen from above. The pictures of one are only made while it is close enough to be seen.
 */
public final class OtherPainter implements AutoCloseable
{
    /** Way from the player in which a surfer gets its pictures, in meters: half of the widest view and its board. */
    private static final double NEAR = Tuning.VIEW_WIDTH / Tuning.VIEW_SCALE / 2.0 + 40.0;
    /** Way from it over which it loses them, in meters. */
    private static final double AWAY = NEAR + 60.0;

    /** The game resources. */
    private final Resources resources;
    /** The images of the game. */
    private final ImageCache images;
    /** The sheets. */
    private final SheetGroup group;
    /** The cells of a surfer that walks, paddles or dives. */
    private final SpriteSheet surfers;
    /** The cells of a surfer that rides or sits. */
    private final SpriteSheet stances;
    /** The pieces of the trails. */
    private final SpriteSheet wakes;
    /** What draws the trails. */
    private final Sprite wakeSprite;
    /** The water under a board on an unbroken wave. */
    private final RippleRing ripples;
    /** The surfers that can be seen. */
    private final List<OtherSprite> sprites = new ArrayList<>();

    /**
     * Load the pictures.
     * 
     * @param resources The game resources.
     * @param images The images of the game.
     */
    public OtherPainter(Resources resources, ImageCache images)
    {
        super();
        this.resources = resources;
        this.images = images;
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        surfers = load(loader, SurferSprite.PATH);
        stances = load(loader, RidePainter.PATH);
        wakes = load(loader, "ride/wake");
        wakeSprite = new Sprite(wakes);
        ripples = new RippleRing(resources, images);
    }

    /**
     * Load a sheet.
     * 
     * @param loader What loads it.
     * @param path Its path, without its end.
     * @return The sheet.
     */
    private SpriteSheet load(SheetLoader loader, String path)
    {
        return loader.load(group, new ResourceKey(path + ".json"));
    }

    /**
     * Follow the surfers for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param others The surfers.
     * @param x The place of the player alongshore, in meters.
     * @param waves The waves under them.
     */
    public void update(double stepSeconds, Others others, double x, PaddleWaves waves)
    {
        final List<Other> all = others.getAll();
        sprites.removeIf(sprite ->
        {
            final boolean lost = !all.contains(sprite.getOther()) || isFar(sprite.getOther(), x, AWAY);
            if (lost)
            {
                sprite.close();
            }
            return lost;
        });
        for (final Other other : all)
        {
            final boolean known = sprites.stream().anyMatch(sprite -> sprite.getOther() == other);
            if (!known && !isFar(other, x, NEAR))
            {
                sprites.add(new OtherSprite(resources, images, surfers, stances, other));
            }
        }
        ripples.update(stepSeconds);
        for (final OtherSprite sprite : sprites)
        {
            sprite.update(stepSeconds);
            sprite.lift(stepSeconds, waves);
        }
    }

    /**
     * Check if a surfer is too far to be seen.
     * 
     * @param other The surfer.
     * @param x The place of the player alongshore, in meters.
     * @param way The way from which it is, in meters.
     * @return <code>true</code> if so.
     */
    private static boolean isFar(Other other, double x, double way)
    {
        return Math.abs(other.getX() - x) > way;
    }

    /**
     * Draw those who are under the waves, or those who are not with the trails of all.
     * 
     * @param commands The buffer of the frame.
     * @param view The view.
     * @param alpha The position between the last two steps, from 0 to 1.
     * @param under Which ones.
     */
    private void render(CommandBuffer commands, BeachView view, double alpha, boolean under)
    {
        final ViewWindow window = view.getWindow();
        for (final OtherSprite sprite : sprites)
        {
            if (sprite.isUnder() == under)
            {
                final Other other = sprite.getOther();
                final double lift = sprite.getLift(alpha);
                final double x = window.toViewportX(view.getFrame().toScreenX(other.getX(alpha)));
                final double y = other.getY(alpha) + sprite.getSway(alpha);
                ripples.render(commands, x, window.toViewportY(view.getFrame().toScreenY(y)), lift);
                sprite.render(commands,
                              x,
                              window.toViewportY(view.getFrame().toScreenY(y + lift * RippleRing.RAISE)));
            }
        }
    }

    /**
     * Draw those who are under the waves.
     * 
     * @param commands The buffer of the frame.
     * @param view The view.
     * @param alpha The position between the last two steps, from 0 to 1.
     */
    public void renderUnder(CommandBuffer commands, BeachView view, double alpha)
    {
        render(commands, view, alpha, true);
    }

    /**
     * Draw those who are on the water and on the sand, over what the rides leave behind.
     * 
     * @param commands The buffer of the frame.
     * @param view The view.
     * @param alpha The position between the last two steps, from 0 to 1.
     */
    public void renderOver(CommandBuffer commands, BeachView view, double alpha)
    {
        sprites.forEach(sprite -> renderWake(commands, view, sprite.getWake()));
        render(commands, view, alpha, false);
    }

    /**
     * Draw what a ride leaves behind.
     * 
     * @param commands The buffer of the frame.
     * @param view The view.
     * @param wake The trail.
     */
    private void renderWake(CommandBuffer commands, BeachView view, RideWake wake)
    {
        final ViewWindow window = view.getWindow();
        for (final RideWake.Piece piece : wake.getPieces())
        {
            wakeSprite.setFrame(RidePainter.getFrame(wakes.getAnimation(piece.name()), wake.getAge(piece)));
            wakeSprite.render(commands,
                              window.toViewportX(view.getFrame().toScreenX(piece.x())),
                              window.toViewportY(view.getFrame().toScreenY(piece.y())));
        }
    }

    @Override
    public void close()
    {
        sprites.forEach(OtherSprite::close);
        sprites.clear();
        ripples.close();
        group.release();
    }
}
