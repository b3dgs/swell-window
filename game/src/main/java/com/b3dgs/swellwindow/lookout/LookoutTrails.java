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

import java.util.List;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * The net of foam the broken waves leave on the water behind them, that opens as it gets old: between where the wave is
 * and where it was a moment ago, only where it was broken.
 */
final class LookoutTrails
{
    /** Ages of the foam. */
    private static final int AGES = 5;
    /** Rows of an age in the image. */
    private static final int ROWS = LookoutTuning.HEIGHT - LookoutTuning.HORIZON;
    /** Columns of the image, that joins itself. */
    private static final int REPEAT = 320;
    /** Rows under which the foam of an age is, as tall as a wave goes in that time close to the shore. */
    private static final int TALLEST = 12;

    /** The images. */
    private final LookoutPictures pictures;
    /** The eye. */
    private final LookoutEye eye;
    /** The waves. */
    private final WaveField field;
    /** The waves on their way over the banks, the closest to the land first. */
    private final List<Breaker> breakers;
    /** The columns laid at once. */
    private final LookoutRun run = new LookoutRun();
    /** Where the wave is, and where it was at the end of each age. */
    private final LookoutLine[] lines = new LookoutLine[AGES + 1];

    /**
     * Create the drawing.
     * 
     * @param pictures The images.
     * @param eye The eye.
     * @param field The waves.
     */
    LookoutTrails(LookoutPictures pictures, LookoutEye eye, WaveField field)
    {
        super();
        this.pictures = pictures;
        this.eye = eye;
        this.field = field;
        breakers = field.getBreakers();
        for (int age = 0; age < lines.length; age++)
        {
            lines[age] = new LookoutLine();
        }
    }

    /**
     * Draw what every wave leaves.
     * 
     * @param commands The frame to fill.
     * @param side The way of the eye along the coast since it looks, in meters.
     */
    void render(CommandBuffer commands, double side)
    {
        run.start(commands, pictures.get(LookoutPart.FOAM));
        for (int index = breakers.size() - 1; index >= 0; index--)
        {
            final Breaker breaker = breakers.get(index);
            lines[0].trace(eye, field, breaker.getWave(), 0.0);
            if (isBreaking(breaker))
            {
                render(breaker, side);
            }
        }
    }

    /**
     * Check if a wave has broken somewhere in the picture.
     * 
     * @param breaker The wave, whose line was just followed.
     * @return <code>true</code> if so.
     */
    private boolean isBreaking(Breaker breaker)
    {
        boolean breaking = false;
        for (int column = 0; column < LookoutLine.COLUMNS && !breaking; column++)
        {
            breaking = lines[0].getTime(column) > breaker.getBreakAt(lines[0].getField(column));
        }
        return breaking;
    }

    /**
     * Draw what a wave leaves.
     * 
     * @param breaker The wave.
     * @param side The way of the eye along the coast since it looks, in meters.
     */
    private void render(Breaker breaker, double side)
    {
        final double step = breaker.getFoamSeconds() / AGES;
        for (int age = AGES - 1; age >= 0; age--)
        {
            lines[age + 1].trace(eye, field, breaker.getWave(), (age + 1) * step);
        }
        for (int age = AGES - 1; age >= 0; age--)
        {
            final int way = (int) Math.round(side * eye.getScale(lines[age].getPlace(LookoutLine.COLUMNS / 2)));
            for (int column = 0; column < LookoutLine.COLUMNS; column++)
            {
                render(breaker, age, column, way);
            }
            run.end();
        }
    }

    /**
     * Draw a column of what a wave has left at an age.
     * 
     * @param breaker The wave.
     * @param age The age.
     * @param column The rank of the column in the picture.
     * @param way The columns the image is moved by.
     */
    private void render(Breaker breaker, int age, int column, int way)
    {
        final LookoutLine near = lines[age];
        final LookoutLine far = lines[age + 1];
        final int place = near.getField(column);
        final double last = Math.min(near.getTime(column), breaker.getEndAt(place));
        final double start = Math.max(far.getTime(column), breaker.getBreakAt(place));
        if (start < last && !near.isSteep(column) && !far.isSteep(column))
        {
            final double low = last < near.getTime(column) ? field.getPlace(place, last) : near.getPlace(column);
            final double high = start > far.getTime(column) ? field.getPlace(place, start) : far.getPlace(column);
            final int top = (int) Math.round(eye.toRow(high));
            final int bottom = Math.min(LookoutTuning.HEIGHT, (int) Math.round(eye.toRow(low)));
            // a taller one is the way from a bank the wave ended on to the next one, not what it left
            final int rows = bottom - top < TALLEST ? bottom - top : 0;
            run.add(column,
                    Math.floorMod(column * LookoutRun.STEP + way, REPEAT) / LookoutRun.STEP * LookoutRun.STEP,
                    age * ROWS + top - LookoutTuning.HORIZON,
                    rows,
                    top,
                    1.0);
        }
        else
        {
            run.end();
        }
    }
}
