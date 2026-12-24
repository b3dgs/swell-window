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
package com.b3dgs.swellwindow.air;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindGrid;
import com.b3dgs.swellwindow.wind.WindSheets;

/**
 * The pieces of what the air carries, drawn for each way they need: the drops, their marks, the wisps of sand and a
 * white veil. The one place that knows their names.
 */
public final class AirSheets implements AutoCloseable
{
    /** Sizes of the drops. */
    static final int DROP_SIZES = 3;
    /** Leans of the drops, from the lower left to the lower right. */
    static final int DROP_LEANS = 9;
    /** Angle from a lean to the next one, in degrees. */
    static final double DROP_ANGLE = 12.0;
    /** Sizes of the wisps. */
    static final int WISP_SIZES = 2;

    /** Rows of the veil laid at once, in pixels. */
    static final int VEIL_ROWS = 6;

    /** An opaque color. */
    private static final int OPAQUE = 0xFF000000;

    /** The images. */
    private final SheetGroup group;
    /** The rain and the veil. */
    private final SpriteSheet rain;
    /** The sand. */
    private final SpriteSheet sand;
    /** The drops, by size then by lean. */
    private final Animation[] drops = new Animation[DROP_SIZES * DROP_LEANS];
    /** The wisps, by size then by turn. */
    private final Animation[] wisps = new Animation[WISP_SIZES * WindBreeze.TURNS];
    /** The ring of a drop on the water. */
    private final Animation ring;
    /** The mark of a drop on the sand. */
    private final Animation fleck;
    /** The cell of the veil. */
    private final int veil;

    /**
     * Load the sheets.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    public AirSheets(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        rain = loader.load(group, new ResourceKey("life/air-rain.json"));
        sand = loader.load(group, new ResourceKey("sprites/wind-sand.json"));
        WindSheets.find(rain, "rain-", drops, DROP_LEANS);
        WindSheets.find(sand, "sand-", wisps, WindBreeze.TURNS);
        ring = rain.getAnimation("ring");
        fleck = rain.getAnimation("fleck");
        veil = rain.getAnimation("veil").getFrame(0);
    }

    /**
     * Draw a drop in the air.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param piece The size, from 0, times {@link #DROP_LEANS}, more the lean.
     * @param column The column of its middle, in pixels of the beach.
     * @param row The row of its middle, in pixels of the beach.
     */
    void drawDrop(CommandBuffer commands, ViewWindow window, int piece, double column, double row)
    {
        WindSheets.draw(commands, window, rain, drops[piece], 0.0, column, row);
    }

    /**
     * Draw the mark a drop leaves.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param water <code>true</code> for a ring on the water, <code>false</code> for a fleck on the sand.
     * @param way The part of its life, from 0 included to 1 excluded.
     * @param grid Its place.
     */
    void drawMark(CommandBuffer commands, ViewWindow window, boolean water, double way, WindGrid grid)
    {
        WindSheets.draw(commands, window, rain, water ? ring : fleck, way, grid.getX(), grid.getY());
    }

    /**
     * Draw a wisp of sand.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param piece The size, from 0, times {@link WindBreeze#TURNS}, more the turn.
     * @param grid Its place.
     */
    void drawWisp(CommandBuffer commands, ViewWindow window, int piece, WindGrid grid)
    {
        WindSheets.draw(commands, window, sand, wisps[piece], grid.getWay(), grid.getX(), grid.getY());
    }

    /**
     * Draw some rows of a veil across the whole picture of a ride seen from the front.
     * 
     * @param commands The frame to fill.
     * @param row The first row, in pixels of the picture.
     * @param color The color, as {@code 0xRRGGBB}.
     * @param part How much it covers what is behind it, from 0 to 1.
     */
    void drawVeil(CommandBuffer commands, int row, int color, double part)
    {
        final Image image = rain.getImage();
        final int size = rain.getCellWidth();
        final int across = FrontTuning.WIDTH / size;
        commands.add(image.getTexture(),
                     image.getTextureX() + rain.getCellX(veil),
                     image.getTextureY() + rain.getCellY(veil),
                     size,
                     VEIL_ROWS)
                .position(0.0F, (float) row)
                .scale((float) across, 1.0F)
                .tint(OPAQUE | color)
                .alpha((float) part);
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        group.release();
    }
}
