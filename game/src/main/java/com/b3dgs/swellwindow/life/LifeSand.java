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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * What the sea has left on the sand on a day, never changed: a line of seaweed where its highest tide ran up, in
 * lengths with gaps between them, clumps of seaweed down the sand and wood up to the dune, the large pieces rare. A
 * storm of the last days leaves more of all. The same seed and the same day give the same things at the same places,
 * whatever the slot; what the tide covers or the dune hides is told by {@link LifeThing#shown(LifeShoreline)}.
 */
final class LifeSand
{
    /** Width of a piece of the line of seaweed, in pixels of the beach. */
    static final int PIECE = 32;
    /** No piece of the line. */
    static final int NONE = -1;
    /** Shapes of the pieces of the line. */
    private static final int SHAPES = 6;
    /** Kinds of clumps of seaweed. */
    private static final int CLUMPS = 4;
    /** Fewest pieces in a length of the line. */
    private static final int LENGTH_MIN = 2;
    /** Pieces in a length of the line, over the fewest. */
    private static final int LENGTH_MORE = 6;
    /** Draws of the place of a thing that lies on another one before it is given up. */
    private static final int TRIES = 8;
    /** Distance the small pieces of wood may lie down the sand from the line of seaweed, in meters. */
    private static final double DOWN = 8.0;
    /** Distance between two pieces of wood of the same drawing, for the larger ones, in meters. */
    private static final double APART = 300.0;

    /** The row of the line of seaweed by column of pixels, in pixels from the land limit, up. */
    private final int[] rows;
    /** The shape of the line by piece, {@link #NONE} in a gap. */
    private final int[] pieces;
    /** The clumps and the wood, from the farthest to the closest to the land. */
    private final List<LifeThing> things = new ArrayList<>();
    /** The beach. */
    private final Beach beach;
    /** The shore at the highest tide of the day. */
    private final Shore high;
    /** The foot of the dune. */
    private final LifeShoreline shoreline;
    /** The power of the last days, from 0 for a calm to 1 for a storm. */
    private final double storm;

    /**
     * Lay the things of a day.
     * 
     * @param random The stream of the day.
     * @param beach The beach of the day.
     * @param high The shore at the highest tide of the day.
     * @param shoreline The foot of the dune of the day.
     * @param storm The power of the last days, from 0 to 1.
     */
    LifeSand(RandomSource random, Beach beach, Shore high, LifeShoreline shoreline, double storm)
    {
        super();
        this.beach = beach;
        this.high = high;
        this.shoreline = shoreline;
        this.storm = storm;
        rows = new int[(int) Math.floor(shoreline.getLength() * Tuning.VIEW_SCALE)];
        pieces = new int[rows.length / PIECE];
        layRows();
        layPieces(random);
        layWeed(random);
        layWood(random);
        clearStart();
        things.sort(Comparator.comparingDouble(LifeThing::y).reversed());
    }

    /**
     * Get what the sea has left on a day.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param day The day index, from 0.
     * @param beach The beach of the day.
     * @param shoreline The lines of the shore, on that beach.
     * @return The things.
     */
    static LifeSand of(long seed, Weather weather, int day, Beach beach, LifeShoreline shoreline)
    {
        return new LifeSand(Randomness.stream(seed, Use.LIFE_SAND, day),
                            beach,
                            getHighest(weather, day),
                            shoreline,
                            getStorm(weather, day));
    }

    /**
     * Get the shore at the highest tide of a day, with its largest waves.
     * 
     * @param weather The weather.
     * @param day The day.
     * @return The shore.
     */
    static Shore getHighest(Weather weather, int day)
    {
        double level = Tide.level(Calendar.time(day));
        for (final Tide.Water water : Tide.waters(day))
        {
            level = Math.max(level, water.level());
        }
        double height = 0.0;
        for (final Slot slot : Slot.values())
        {
            final Swell swell = weather.at(day, slot).primary();
            height = Math.max(height, WaveMath.breakingHeight(swell.height(), swell.period()));
        }
        return new Shore(level, level, height);
    }

    /**
     * Get how strong the waves of the days before one were, as the banks feel them.
     * 
     * @param weather The weather.
     * @param day The day.
     * @return The part, from 0 for calm days to 1 for a storm.
     */
    static double getStorm(Weather weather, int day)
    {
        double power = 0.0;
        for (int before = Math.max(0, day - LifeTuning.STORM_DAYS); before < day; before++)
        {
            power = Math.max(power, weather.power(before));
        }
        return Curve.smooth((power - Tuning.BANK_POWER_CALM) / (Tuning.BANK_POWER_STORM - Tuning.BANK_POWER_CALM));
    }

    /**
     * Get where the line of seaweed lies, over the dune.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    private double findLine(double x)
    {
        final double reached = beach.waterline(x, high.highest()) - LifeTuning.WRACK_PART * high.runUp(beach, x);
        return Math.max(reached, findDune(x) + LifeTuning.DUNE_GAP);
    }

    /**
     * Get the foot of the dune at the highest tide.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    private double findDune(double x)
    {
        return high.lines(beach, x, shoreline.getFoot(x)).dune();
    }

    /**
     * Take the row of the line of seaweed in each column.
     */
    private void layRows()
    {
        final double step = LifeShoreline.SPACING * Tuning.VIEW_SCALE;
        double before = findLine(0.0);
        double after = before;
        int last = 0;
        for (int column = 0; column < rows.length; column++)
        {
            final int place = (int) (column / step);
            if (column == 0 || place > last)
            {
                last = place;
                before = after;
                after = findLine((place + 1) * LifeShoreline.SPACING);
            }
            final double y = Values.lerp(before, after, column / step - place);
            rows[column] = (int) Math.round(ViewScale.toHeight(y));
        }
    }

    /**
     * Draw the lengths of the line of seaweed and the gaps between them.
     * 
     * @param random The stream.
     */
    private void layPieces(RandomSource random)
    {
        final double part = Values.lerp(LifeTuning.WRACK_CALM, LifeTuning.WRACK_STORM, storm);
        boolean there = random.nextDouble() < part;
        int left = 0;
        for (int piece = 0; piece < pieces.length; piece++)
        {
            if (left == 0)
            {
                there = !there;
                final int length = LENGTH_MIN + random.nextInt(LENGTH_MORE);
                final double gap = length * (1.0 - part) / part;
                left = there ? length : Math.max(1, (int) Math.round(gap));
            }
            left--;
            final int before = piece == 0 ? NONE : pieces[piece - 1];
            pieces[piece] = there ? drawShape(random, before) : NONE;
        }
    }

    /**
     * Draw the shape of a piece of the line of seaweed, never the one of the piece before.
     * 
     * @param random The stream.
     * @param before The shape of the piece before, {@link #NONE} for a gap.
     * @return The shape.
     */
    private static int drawShape(RandomSource random, int before)
    {
        return before == NONE ? random.nextInt(SHAPES) : (before + 1 + random.nextInt(SHAPES - 1)) % SHAPES;
    }

    /**
     * Lay a thing where it is not on another one.
     * 
     * @param random The stream.
     * @param weed <code>true</code> for seaweed, <code>false</code> for wood.
     * @param cell The cell of its sheet.
     */
    private void lay(RandomSource random, boolean weed, int cell)
    {
        for (int attempt = 0; attempt < TRIES; attempt++)
        {
            final double down = cell < LifeThing.LARGE ? DOWN : 0.0;
            final double x = Values.lerp(PIECE, shoreline.getLength() - PIECE, random.nextDouble());
            final double line = findLine(x);
            final double part = random.nextDouble();
            final double y;
            if (weed)
            {
                y = line + part * LifeTuning.WEED_REACH;
            }
            else
            {
                y = Values.lerp(findDune(x), line + down, part);
            }
            final LifeThing laid = new LifeThing(weed, cell, x, y).over(findDune(x) + LifeTuning.DUNE_GAP);
            if (things.stream().noneMatch(thing -> laid.isOver(thing) || isSame(laid, thing)))
            {
                things.add(laid);
                return;
            }
        }
    }

    /**
     * Check if two things would show that they are the same drawing.
     * 
     * @param one A thing.
     * @param other Another one.
     * @return <code>true</code> for two of the larger pieces of wood of one size, close to each other.
     */
    private static boolean isSame(LifeThing one, LifeThing other)
    {
        return one.isLarge()
               && other.isLarge()
               && one.cell() == other.cell()
               && Math.abs(one.x() - other.x()) < APART;
    }

    /**
     * Lay the clumps of seaweed.
     * 
     * @param random The stream.
     */
    private void layWeed(RandomSource random)
    {
        final long count = Math.round(Values.lerp(LifeTuning.WEED_CALM, LifeTuning.WEED_STORM, storm));
        for (int clump = 0; clump < count; clump++)
        {
            lay(random, true, random.nextInt(CLUMPS));
        }
    }

    /**
     * Lay the wood.
     * 
     * @param random The stream.
     */
    private void layWood(RandomSource random)
    {
        final long count = Math.round(Values.lerp(LifeTuning.WOOD_CALM, LifeTuning.WOOD_STORM, storm));
        for (int piece = 0; piece < count; piece++)
        {
            lay(random, false, drawSize(random));
        }
    }

    /**
     * Draw the size of a piece of wood.
     * 
     * @param random The stream.
     * @return The size, from 0 for the smallest.
     */
    private static int drawSize(RandomSource random)
    {
        double left = random.nextDouble();
        int size = 0;
        while (size < LifeTuning.WOOD_SHARES.size() - 1 && left >= LifeTuning.WOOD_SHARES.get(size).doubleValue())
        {
            left -= LifeTuning.WOOD_SHARES.get(size).doubleValue();
            size++;
        }
        return size;
    }

    /**
     * Leave the sand free where a session starts: the surfer has to be seen there.
     */
    private void clearStart()
    {
        final double start = shoreline.getStart();
        final double half = PIECE / 2.0 / Tuning.VIEW_SCALE;
        for (int piece = 0; piece < pieces.length; piece++)
        {
            final double place = piece * PIECE / (double) Tuning.VIEW_SCALE + half;
            if (Math.abs(place - start) < LifeTuning.START_CLEAR + half)
            {
                pieces[piece] = NONE;
            }
        }
        things.removeIf(thing -> Math.abs(thing.x() - start) < LifeTuning.START_CLEAR + thing.halfWidth());
    }

    /**
     * Get the number of pieces of the line of seaweed, gaps included.
     * 
     * @return The number of pieces, each of {@link #PIECE} columns.
     */
    int getPieces()
    {
        return pieces.length;
    }

    /**
     * Get the shape of a piece of the line of seaweed.
     * 
     * @param piece The rank of the piece, from the start of the beach.
     * @return The shape, from 0, or {@link #NONE} in a gap.
     */
    int getShape(int piece)
    {
        return pieces[piece];
    }

    /**
     * Get the row of the line of seaweed in a column.
     * 
     * @param column The column, in pixels from the start of the beach.
     * @return The row, in pixels up from the land limit.
     */
    int getRow(int column)
    {
        return rows[column];
    }

    /**
     * Get the clumps of seaweed and the wood.
     * 
     * @return The things, from the farthest to the closest to the land, to read only.
     */
    List<LifeThing> getThings()
    {
        return things;
    }
}
