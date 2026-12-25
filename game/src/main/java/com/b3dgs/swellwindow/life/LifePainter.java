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

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;

/**
 * Draws the life of the beach in the world, in the pixels of the beach: what lies on the sand and the dolphins under
 * the waves, the gulls on the sand under the player, and what flies over all, after its shadows. Nothing is turned:
 * each direction has its own cells.
 */
final class LifePainter
{
    /** Distance of the shadow of a gull just off the sand, to its right, in pixels. */
    private static final int GULL_RIGHT = 9;
    /** Distance of the shadow of a gull just off the sand, under it, in pixels. */
    private static final int GULL_DOWN = 5;
    /** Distance of the shadow of a bird of the sea, to its right, in pixels. */
    private static final int BIRD_RIGHT = 14;
    /** Distance of the shadow of a bird of the sea, under it, in pixels. */
    private static final int BIRD_DOWN = 8;

    /** The sheets. */
    private final LifeSheets sheets;
    /** The place of the beach in the view. */
    private final LifeWindow window;
    /** The gulls. */
    private final Sprite gull;
    /** The birds of the sea. */
    private final Sprite bird;
    /** The dolphins. */
    private final Sprite dolphin;
    /** The wood. */
    private final Sprite wood;
    /** The clumps of seaweed. */
    private final Sprite weed;
    /** The shadows of the birds of the sea: the clear kind, then the dark one. */
    private final Animation[][] shadows;
    /** The cell of the first shape of the line of seaweed. */
    private final int line;
    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;

    /**
     * Create a painter.
     * 
     * @param sheets The sheets.
     * @param window The place of the beach in the view.
     * @param beachHeight The height of the beach, as high as the view without zoom, in pixels.
     */
    LifePainter(LifeSheets sheets, LifeWindow window, int beachHeight)
    {
        super();
        this.sheets = sheets;
        this.window = window;
        this.beachHeight = beachHeight;
        gull = new Sprite(sheets.getGulls());
        bird = new Sprite(sheets.getBirds());
        dolphin = new Sprite(sheets.getDolphins());
        wood = new Sprite(sheets.getWood());
        weed = new Sprite(sheets.getWeed());
        line = sheets.getLine();
        shadows = new Animation[][] {sheets.findShadow(false), sheets.findShadow(true)};
    }

    /**
     * Draw what lies on the sand: the line of seaweed, then the clumps and the wood, the farthest from the land first.
     * 
     * @param commands The frame to fill.
     * @param sand What the sea has left.
     * @param shoreline The edge of the water and the dune.
     * @param top The first row in the view, in pixels from the outer limit.
     */
    void renderSand(CommandBuffer commands, LifeSand sand, LifeShoreline shoreline, int top)
    {
        final int first = Math.max(0, window.getLeft() / LifeSand.PIECE);
        final int end = Math.min(sand.getPieces(), window.getRight() / LifeSand.PIECE + 1);
        for (int piece = first; piece < end; piece++)
        {
            final int left = piece * LifeSand.PIECE;
            final int middle = left + LifeSand.PIECE / 2;
            final double y = ViewScale.fromHeight(sand.getRow(middle));
            if (sand.getShape(piece) != LifeSand.NONE && y > shoreline.getDune(middle / (double) Tuning.VIEW_SCALE))
            {
                renderPiece(commands, sand, piece, top);
            }
        }
        for (final LifeThing thing : sand.getThings())
        {
            final double shown = thing.shown(shoreline);
            if (shown > 0.0)
            {
                final Sprite sprite = thing.weed() ? weed : wood;
                sprite.setFrame(thing.cell());
                sprite.setAlpha(shown);
                window.draw(commands, sprite, thing);
            }
        }
    }

    /**
     * Draw a piece of the line of seaweed, each of its columns at its own row, those of the same row at once: the line
     * follows the shore without steps.
     * 
     * @param commands The frame to fill.
     * @param sand What the sea has left.
     * @param piece The rank of the piece.
     * @param top The first row in the view, in pixels from the outer limit.
     */
    private void renderPiece(CommandBuffer commands, LifeSand sand, int piece, int top)
    {
        final SpriteSheet sheet = sheets.getWeed();
        final Image image = sheet.getImage();
        final int cell = line + sand.getShape(piece);
        final int height = sheet.getCellHeight();
        final int half = height / 2;
        final int left = piece * LifeSand.PIECE;
        int start = 0;
        for (int column = 1; column <= LifeSand.PIECE; column++)
        {
            final int row = sand.getRow(left + start);
            if (column == LifeSand.PIECE || sand.getRow(left + column) != row)
            {
                final int screenX = left + start - window.getLeft();
                final int screenY = beachHeight - row - half - top;
                commands.add(image.getTexture(),
                             image.getTextureX() + sheet.getCellX(cell) + start,
                             image.getTextureY() + sheet.getCellY(cell),
                             column - start,
                             height)
                        .position((float) screenX, (float) screenY);
                start = column;
            }
        }
    }

    /**
     * Draw the dolphins.
     * 
     * @param commands The frame to fill.
     * @param dolphins The dolphins.
     */
    void renderDolphins(CommandBuffer commands, LifeDolphins dolphins)
    {
        for (int rank = 0; rank < dolphins.getCount(); rank++)
        {
            final LifeDolphin each = dolphins.getDolphin(rank);
            if (each.getShown() > 0.0)
            {
                dolphin.setFrame(each.getBody().getCell());
                dolphin.setAlpha(each.getShown());
                window.draw(commands, dolphin, each.getBody());
            }
        }
    }

    /**
     * Draw the gulls on their feet, with their shadows.
     * 
     * @param commands The frame to fill.
     * @param flock A group.
     */
    void renderGround(CommandBuffer commands, LifeFlock flock)
    {
        for (int rank = 0; rank < flock.getSize(); rank++)
        {
            final LifeGull each = flock.getGull(rank);
            if (each.getMove().isOnFeet())
            {
                gull.setFrame(each.getBody().getCell());
                window.draw(commands, gull, each.getBody());
            }
        }
    }

    /**
     * Draw the shadows of the gulls in the air, farther from them as they are higher.
     * 
     * @param commands The frame to fill.
     * @param flock A group.
     */
    void renderShadows(CommandBuffer commands, LifeFlock flock)
    {
        for (int rank = 0; rank < flock.getSize(); rank++)
        {
            final LifeGull each = flock.getGull(rank);
            if (each.getMove().isInAir())
            {
                gull.setFrame(sheets.getShadow(each));
                window.drawAway(commands,
                                gull,
                                each.getBody(),
                                GULL_RIGHT * each.getHeight(),
                                GULL_DOWN * each.getHeight());
            }
        }
    }

    /**
     * Draw the gulls off the sand. Those that take off or land have their shadow with them.
     * 
     * @param commands The frame to fill.
     * @param flock A group.
     */
    void renderSky(CommandBuffer commands, LifeFlock flock)
    {
        for (int rank = 0; rank < flock.getSize(); rank++)
        {
            final LifeGull each = flock.getGull(rank);
            if (each.isThere() && !each.getMove().isOnFeet())
            {
                gull.setFrame(each.getBody().getCell());
                window.draw(commands, gull, each.getBody());
            }
        }
    }

    /**
     * Draw the birds of the sea, all their shadows first.
     * 
     * @param commands The frame to fill.
     * @param birds The birds.
     */
    void renderBirds(CommandBuffer commands, LifeBirds birds)
    {
        final Animation[] shadow = shadows[birds.isDark() ? 1 : 0];
        for (int rank = 0; rank < birds.getCount(); rank++)
        {
            final LifeBody body = birds.getBird(rank);
            bird.setFrame(LifeSheets.getShadow(shadow, body));
            window.drawAway(commands, bird, body, BIRD_RIGHT, BIRD_DOWN);
        }
        renderWings(commands, birds);
    }

    /**
     * Draw the bodies of the birds of the sea.
     * 
     * @param commands The frame to fill.
     * @param birds The birds.
     */
    private void renderWings(CommandBuffer commands, LifeBirds birds)
    {
        for (int rank = 0; rank < birds.getCount(); rank++)
        {
            final LifeBody body = birds.getBird(rank);
            bird.setFrame(body.getCell());
            window.draw(commands, bird, body);
        }
    }
}
