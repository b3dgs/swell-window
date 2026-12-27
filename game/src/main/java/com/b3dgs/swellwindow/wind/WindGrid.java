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
package com.b3dgs.swellwindow.wind;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.ViewWindow;

/**
 * Places on the water that the wind drags along, one in each cell of a grid that moves with it. Each place lives for a
 * while, then is drawn again somewhere else in its cell. All is a function of the grid and of the time: nothing is kept
 * from step to step, and the places are the same whatever the part in view.
 */
public final class WindGrid
{
    /** Bits of a drawn number. */
    private static final int BITS = 16;
    /** Mask of a drawn number. */
    private static final int MASK = (1 << BITS) - 1;
    /** Number of values of a drawn number. */
    private static final double COUNT = 1 << BITS;
    /** Rank of the last number drawn at once. */
    private static final int LAST = 3;
    /** Middle of a cell. */
    private static final double HALF = 0.5;
    /** Part of a cell its place stays in. */
    private static final double ROOM = 0.8;

    /** The side of a cell, in pixels of the beach. */
    private final int size;
    /** The life of a place, in seconds. */
    private final double seconds;
    /** The part of the way of the wind the places go. */
    private final double pace;
    /** Tells this grid from the others. */
    private final long salt;
    /** The way of the grid along the shore, in pixels. */
    private double driftX;
    /** The way of the grid across the shore, in pixels. */
    private double driftY;
    /** The time, in lives. */
    private double lives;
    /** The first column. */
    private int left;
    /** The first row. */
    private int top;
    /** The number of columns. */
    private int columns;
    /** The column of the place, in pixels of the beach. */
    private double x;
    /** The row of the place, in pixels of the beach. */
    private double y;
    /** The part of its life. */
    private double way;
    /** The number of its kind, from 0 to 1. */
    private double chance;
    /** Another number, from 0 to 1. */
    private double kind;
    /** All the numbers drawn at once. */
    private long numbers;

    /**
     * Create a grid.
     * 
     * @param size The side of a cell, in pixels of the beach.
     * @param seconds The life of a place, in seconds.
     * @param pace The part of the way of the wind the places go.
     * @param salt Tells this grid from the others.
     */
    public WindGrid(int size, double seconds, double pace, long salt)
    {
        super();
        this.size = size;
        this.seconds = seconds;
        this.pace = pace;
        this.salt = salt;
    }

    /**
     * Look at a part of the beach.
     * 
     * @param window The part of the beach in view.
     * @param breeze The wind.
     * @return The number of places, those a little out of the view included.
     */
    public int look(ViewWindow window, WindBreeze breeze)
    {
        return look(window, breeze, 1);
    }

    /**
     * Look at a part of the beach and around it, for what is drawn away from its place.
     * 
     * @param window The part of the beach in view.
     * @param breeze The wind.
     * @param margin The number of cells around the view.
     * @return The number of places, those out of the view included.
     */
    public int look(ViewWindow window, WindBreeze breeze, int margin)
    {
        driftX = breeze.getDriftX() * pace;
        driftY = breeze.getDriftY() * pace;
        lives = breeze.getClock() / seconds;
        left = toCell(window.getLeft() - driftX) - margin;
        top = toCell(window.getTop() - driftY) - margin;
        columns = toCell(window.getLeft() + window.getWidth() - driftX) + margin + 1 - left;
        final int rows = toCell(window.getTop() + window.getHeight() - driftY) + margin + 1 - top;
        return columns * rows;
    }

    /**
     * Get the cell of a place of the grid.
     * 
     * @param place The place, in pixels.
     * @return The rank of the cell.
     */
    private int toCell(double place)
    {
        return (int) Math.floor(place / size);
    }

    /**
     * Go to one of the places.
     * 
     * @param index The rank of the place, under the number given by {@link #look(ViewWindow, WindBreeze, int)}.
     */
    public void go(int index)
    {
        final int column = left + index % columns;
        final int row = top + index / columns;
        final long cell = RandomSource.mix64(((long) column << Integer.SIZE | row & 0xFFFF_FFFFL) + salt);
        final double life = lives + (cell & MASK) / COUNT;
        final double turn = Math.floor(life);
        way = life - turn;
        final long drawn = RandomSource.mix64(cell + (long) turn);
        numbers = drawn;
        chance = draw(drawn, 0);
        kind = draw(drawn, 1);
        x = (column + HALF + (draw(drawn, LAST - 1) - HALF) * ROOM) * size + driftX;
        y = (row + HALF + (draw(drawn, LAST) - HALF) * ROOM) * size + driftY;
    }

    /**
     * Get one of the numbers drawn at once.
     * 
     * @param drawn The numbers.
     * @param rank The rank of the number.
     * @return The number, from 0 included to 1 excluded.
     */
    public static double draw(long drawn, int rank)
    {
        return (drawn >>> rank * BITS & MASK) / COUNT;
    }

    /**
     * Get the column of the place.
     * 
     * @return The column, in pixels of the beach from its start.
     */
    public double getX()
    {
        return x;
    }

    /**
     * Get the row of the place.
     * 
     * @return The row, in pixels of the beach from the outer limit.
     */
    public double getY()
    {
        return y;
    }

    /**
     * Get the part of its life the place has lived.
     * 
     * @return The part, from 0 to 1.
     */
    public double getWay()
    {
        return way;
    }

    /**
     * Get the number that tells if the place shows.
     * 
     * @return The number, from 0 to 1, the same for its whole life.
     */
    public double getChance()
    {
        return chance;
    }

    /**
     * Get one of the drawings a place may show, the same as long as it lives, whatever its other numbers.
     * 
     * @param count The number of drawings.
     * @return The rank of the drawing, from 0.
     */
    int getDrawing(int count)
    {
        return (int) (draw(RandomSource.mix64(numbers), 0) * count);
    }

    /**
     * Get the number that tells what the place shows.
     * 
     * @return The number, from 0 to 1, the same for its whole life.
     */
    public double getKind()
    {
        return kind;
    }
}
