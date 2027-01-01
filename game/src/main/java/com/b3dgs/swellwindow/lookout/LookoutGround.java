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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Argb;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.shore.Shore;

/**
 * The sand and the shallow water of the lookout, painted as the eye sees them from the depth of each place: the banks
 * show pale through the water, and the edge of the water is where the tide has it. It is painted some rows a step, over
 * all the coast the eye can go to, and again once the tide has moved; the one before stays until then. The rows are
 * laid each at its own speed as the eye goes along the coast, so that all is where the projection has it.
 */
final class LookoutGround implements AutoCloseable
{
    /** The first row painted. */
    static final int TOP = (int) (LookoutTuning.HORIZON
                                  + LookoutTuning.EYE_HEIGHT * LookoutTuning.FOCAL
                                    / (LookoutTuning.EYE_BACK + LookoutTuning.GROUND_FAR));
    /** The number of rows painted. */
    static final int ROWS = LookoutTuning.HEIGHT - TOP;
    /** The columns of a painting: the picture, and what the eye can go to on each side. */
    static final int WIDTH = LookoutTuning.WIDTH
                             + 2 * (int) Math.ceil(LookoutTuning.SIDE_MOST
                                                   * (LookoutTuning.HEIGHT - LookoutTuning.HORIZON)
                                                   / LookoutTuning.EYE_HEIGHT);
    /** Columns of the images, that join themselves. */
    private static final int REPEAT = 320;
    /** Rows of a ground in the images. */
    private static final int GROUND = LookoutTuning.HEIGHT - LookoutTuning.HORIZON;
    /** Way between two places whose bed is looked at, in meters. */
    private static final double STEP = 8.0;
    /** Half of the way of the coast looked at, in meters: what the farthest row shows. */
    private static final double HALF = WIDTH / 2.0 * (LookoutTuning.EYE_BACK + LookoutTuning.GROUND_FAR)
                                       / LookoutTuning.FOCAL
                                       + STEP;
    /** The number of places. */
    private static final int PLACES = 2 * (int) Math.ceil(HALF / STEP) + 2;
    /** The order in which the pixels of a soft limit change, by rows of a square of 4 by 4. */
    private static final int[] GRAIN =
    {
        0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5
    };
    /** Side of that square. */
    private static final int SIDE = 4;
    /** Steps of a color of the water into the next one. */
    private static final int SHADES = 5;
    /** Part of a depth over which its water changes into the next one, on each side of it. */
    private static final double SOFT = 0.28;
    /** An opaque part of a color. */
    private static final int OPAQUE = 255;
    /** Where the opacity of a color is. */
    private static final int ALPHA = 24;
    /** The part of a color without its opacity. */
    private static final int COLOR = 0xFFFFFF;
    /** Softness of the limit of the wet sand, in meters. */
    private static final double SOFT_SAND = 9.0;

    /** The textures of the renderer. */
    private final TextureStore textures;
    /** The bed at each place. */
    private final Profile[] beds = new Profile[PLACES];
    /** The depth at each place on the row painted, in meters, negative over the water. */
    private final double[] depths = new double[PLACES];
    /** The farthest the water went lately at each place, in meters from the shoreline. */
    private final double[] wets = new double[PLACES];
    /** The edge of the water at each place of the painting that is shown, in meters from the shoreline. */
    private final double[] edges = new double[PLACES];
    /** Where the deep water starts at each place of the painting that is shown, in meters from the shoreline. */
    private final double[] deeps = new double[PLACES];
    /** The rows of the paintings laid with the way of the eye. */
    private final LookoutRows lines = new LookoutRows(TOP, ROWS);
    /** The colors of the grounds, <code>null</code> until they are loaded, as those of the paintings. */
    private int[] colors;
    /** The colors of the water, by rows. */
    private int[] water;
    /** The colors of the sand, by rows. */
    private int[] sand;
    /** The beach painted. */
    private Beach beach;
    /** The shore painted, or on its way to be. */
    private Shore shore;
    /** The place of the coast in the middle, in meters. */
    private double middle;
    /** The next row to paint. */
    private int next = ROWS;
    /** The texture of the water, 0 for none. */
    private int waterTexture;
    /** The texture of the sand. */
    private int sandTexture;
    /** If there is something to show. */
    private boolean ready;

    /**
     * Create without any painting.
     * 
     * @param textures The textures of the renderer.
     */
    LookoutGround(TextureStore textures)
    {
        super();
        this.textures = textures;
    }

    /**
     * Take the colors of the grounds.
     * 
     * @param grounds The image of the grounds.
     */
    void load(Image grounds)
    {
        if (colors == null)
        {
            colors = grounds.copyToBuffer().copyPixels();
            water = new int[WIDTH * ROWS];
            sand = new int[WIDTH * ROWS];
        }
    }

    /**
     * Forget what is painted: the eye opens again elsewhere.
     * 
     * @param x The place of the coast to have in the middle, in meters.
     */
    void open(double x)
    {
        middle = x;
        shore = null;
        ready = false;
        next = ROWS;
    }

    /**
     * Go on painting for a step.
     * 
     * @param current The beach of the day.
     * @param now What the tide and the waves have done to it.
     */
    void update(Beach current, Shore now)
    {
        final boolean away = shore == null
                             || current != beach
                             || Math.abs(now.level() - shore.level()) >= LookoutTuning.TIDE_STEP;
        if (next >= ROWS && away)
        {
            begin(current, now);
        }
        if (next < ROWS)
        {
            final int end = Math.min(ROWS, next + LookoutTuning.GROUND_ROWS);
            while (next < end)
            {
                paint(next);
                next++;
            }
            if (next >= ROWS)
            {
                finish();
            }
        }
    }

    /**
     * Start a painting.
     * 
     * @param current The beach of the day.
     * @param now What the tide and the waves have done to it.
     */
    private void begin(Beach current, Shore now)
    {
        beach = current;
        shore = now;
        next = 0;
        for (int place = 0; place < PLACES; place++)
        {
            beds[place] = beach.profile(getX(place));
            wets[place] = shore.lines(beds[place], Tuning.VIEW_DUNE_FOOT).wet();
        }
    }

    /**
     * Get where a place is.
     * 
     * @param place Its rank.
     * @return The place alongshore, in meters.
     */
    private double getX(int place)
    {
        return middle + (place - (PLACES - 1) / 2.0) * STEP;
    }

    /**
     * Paint a row.
     * 
     * @param row The row, from 0 for the farthest one.
     */
    private void paint(int row)
    {
        final double y = LookoutEye.toPlace(TOP + row + 1.0 / 2.0);
        for (int place = 0; place < PLACES; place++)
        {
            depths[place] = beds[place].depth(y) + shore.level();
        }
        final double meters = (y + LookoutTuning.EYE_BACK) / LookoutTuning.FOCAL / STEP;
        final double start = (PLACES - 1) / 2.0 - WIDTH / 2.0 * meters;
        for (int column = 0; column < WIDTH; column++)
        {
            final double place = Curve.clamp(start + column * meters, 0.0, PLACES - 1.0);
            final int left = Math.min((int) place, PLACES - 2);
            final double part = place - left;
            final double depth = Values.lerp(depths[left], depths[left + 1], part);
            final double grain = (GRAIN[row % SIDE * SIDE + column % SIDE] + 1.0 / 2.0) / GRAIN.length - 1.0 / 2.0;
            final int pixel = row * WIDTH + column;
            water[pixel] = getWater(row, column, depth, grain);
            final double dry = y + SOFT_SAND * grain - Values.lerp(wets[left], wets[left + 1], part);
            final Ground bare = dry < 0.0 ? Ground.DRY : Ground.WET;
            sand[pixel] = depth > 0.0 ? 0 : getColor(bare, row, column);
        }
    }

    /**
     * Get the color of the water: it goes from a water to the next one by a few steps, each with the grain, so it is
     * soft without any band.
     * 
     * @param row The row, from 0 for the farthest one.
     * @param column The column.
     * @param depth The depth, in meters.
     * @param grain The order of the pixel in the soft limits, from -0.5 to 0.5.
     * @return The color, clear over the deep water, that is laid under all.
     */
    private int getWater(int row, int column, double depth, double grain)
    {
        final int color;
        if (depth < LookoutTuning.FILM * (1.0 + SOFT))
        {
            color = Argb.mix(getColor(Ground.FILM, row, column) & COLOR,
                             getColor(Ground.BANK, row, column) & COLOR,
                             getPart(depth, LookoutTuning.FILM, grain))
                    | OPAQUE << ALPHA;
        }
        else if (depth < LookoutTuning.BANK * (1.0 + SOFT))
        {
            color = Argb.mix(getColor(Ground.BANK, row, column) & COLOR,
                             getColor(Ground.SHALLOW, row, column) & COLOR,
                             getPart(depth, LookoutTuning.BANK, grain))
                    | OPAQUE << ALPHA;
        }
        else
        {
            final double part = 1.0 - getPart(depth, LookoutTuning.DEEP, grain);
            color = getColor(Ground.SHALLOW, row, column) & COLOR | (int) (part * OPAQUE) << ALPHA;
        }
        return color;
    }

    /**
     * Get how far a water is changed into the next one.
     * 
     * @param depth The depth, in meters.
     * @param limit The depth between both, in meters.
     * @param grain The order of the pixel, from -0.5 to 0.5.
     * @return The part, from 0 to 1, by steps.
     */
    private static double getPart(double depth, double limit, double grain)
    {
        final double part = Curve.clamp((depth / limit - 1.0) / (2.0 * SOFT) + 1.0 / 2.0, 0.0, 1.0);
        return Curve.clamp(Math.rint(Curve.smooth(part) * SHADES + grain) / SHADES, 0.0, 1.0);
    }

    /**
     * Get the color of a ground.
     * 
     * @param ground The ground.
     * @param row The row, from 0 for the farthest one.
     * @param column The column.
     * @return The color.
     */
    private int getColor(Ground ground, int row, int column)
    {
        return colors[(ground.ordinal() * GROUND + TOP - LookoutTuning.HORIZON + row) * REPEAT + column % REPEAT];
    }

    /**
     * Show the painting that is over.
     */
    private void finish()
    {
        release();
        waterTexture = textures.create(WIDTH, ROWS, water);
        sandTexture = textures.create(WIDTH, ROWS, sand);
        for (int place = 0; place < PLACES; place++)
        {
            edges[place] = beds[place].fromLand(-shore.level());
            deeps[place] = beds[place].fromOcean(LookoutTuning.DEEP - shore.level());
        }
        ready = true;
    }

    /**
     * Check if there is a painting to show.
     * 
     * @return <code>true</code> if so.
     */
    boolean isReady()
    {
        return ready;
    }

    /**
     * Get the place of the coast in the middle of the paintings.
     * 
     * @return The place alongshore, in meters.
     */
    double getMiddle()
    {
        return middle;
    }

    /**
     * Get the edge of the water that is shown.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getEdge(double x)
    {
        return get(edges, x);
    }

    /**
     * Get where the deep water starts.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getDeep(double x)
    {
        return get(deeps, x);
    }

    /**
     * Get a distance between two places looked at.
     * 
     * @param distances The distance at each place, in meters from the shoreline.
     * @param x The place alongshore, in meters.
     * @return The distance, in meters.
     */
    private double get(double[] distances, double x)
    {
        final double place = Curve.clamp((x - middle) / STEP + (PLACES - 1) / 2.0, 0.0, PLACES - 1.0);
        final int left = Math.min((int) place, PLACES - 2);
        return Values.lerp(distances[left], distances[left + 1], place - left);
    }

    /**
     * Follow the eye.
     * 
     * @param side The way of the eye along the coast from the middle, in meters.
     */
    void look(double side)
    {
        lines.look(side, (WIDTH - LookoutTuning.WIDTH) / 2, 0);
    }

    /**
     * Draw the shallow water.
     * 
     * @param commands The frame to fill.
     */
    void renderWater(CommandBuffer commands)
    {
        lines.lay(commands, waterTexture, 0, 0, WIDTH, 1.0);
    }

    /**
     * Draw the sand.
     * 
     * @param commands The frame to fill.
     */
    void renderSand(CommandBuffer commands)
    {
        lines.lay(commands, sandTexture, 0, 0, WIDTH, 1.0);
    }

    /**
     * Release the textures.
     */
    private void release()
    {
        if (waterTexture != 0)
        {
            textures.release(waterTexture);
            textures.release(sandTexture);
            waterTexture = 0;
        }
    }

    /**
     * Release the paintings and the colors, until the next ones are loaded.
     */
    @Override
    public void close()
    {
        release();
        colors = null;
        water = null;
        sand = null;
        ready = false;
    }

    /**
     * The grounds, in the order of their image.
     */
    private enum Ground
    {
        /** Deep water. */
        DEEP,
        /** Shallow water. */
        SHALLOW,
        /** A bank with little water over it. */
        BANK,
        /** A film of water on the sand. */
        FILM,
        /** The sand the water has left. */
        WET,
        /** The dry sand. */
        DRY
    }
}
