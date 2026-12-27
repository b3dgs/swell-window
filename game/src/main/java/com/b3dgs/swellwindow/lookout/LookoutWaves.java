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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * The waves of the lookout, from the lines of the swell far out to the foam that runs up the sand. Each one is where
 * the {@link WaveField} has it, as high as it is there, and breaks where it breaks: the light comes through its top
 * just before, its lip falls, then its foam runs to the edge. To draw from the farthest one to the closest one.
 */
final class LookoutWaves
{
    /** Columns of a strip of the images, that joins itself. */
    private static final int REPEAT = 128;
    /** Rows of a strip. */
    private static final int ROWS = 28;
    /** Row of the foot of a wave in its strip. */
    private static final int FOOT = 24;
    /** Strips of the faces, before those of the foam. */
    private static final int FACES = 3;
    /** Frames of the foam. */
    private static final int FRAMES = 4;
    /** Frames of the foam in a second. */
    private static final double SPEED = 6.0;
    /** Columns between the image of a wave and the one of the next wave. */
    private static final int SHIFT = 47;
    /** Height of the foam over the one of the wave. */
    private static final double FOAM = 1.15;
    /** Part of the height of the foam that is left at its sides. */
    private static final double SIDE_PART = 0.55;
    /** Columns on each side of one over which the look of a wave is made smooth. */
    private static final int AROUND = 5;
    /** Columns over which the foam gets lower toward its sides. */
    private static final int TAPER = 5;
    /** Way over which a wave gets green as it comes over the banks, in meters. */
    private static final double GREEN = 50.0;
    /** How fast the foam on the sand shows, over the time it stays. */
    private static final double RISE = 8.0;
    /** Way from the edge of the water under which a wave ends on the sand, not on a bank, in meters. */
    private static final double CLOSE = 25.0;
    /** Rows of the foam on the sand. */
    private static final int SWASH_ROWS = 12;
    /** Row of the edge of the foam on the sand. */
    private static final int SWASH_FOOT = 10;
    /** Ages of the foam on the sand. */
    private static final int SWASH_AGES = 4;
    /** Time between the spray of two columns, in seconds. */
    private static final double APART = 0.14;
    /** Time between two looks at the waves far out, in seconds. */
    private static final double LOOK_SECONDS = 0.5;

    /** The images. */
    private final LookoutPictures pictures;
    /** The eye. */
    private final LookoutEye eye;
    /** The waves of the sea. */
    private final WaveField field;
    /** What tells where the water is deep. */
    private final LookoutGround ground;
    /** The waves on their way over the banks, the closest to the land first. */
    private final List<Breaker> breakers;
    /** How close to break the wave drawn is in each column. */
    private final double[] ripes = new double[LookoutLine.COLUMNS];
    /** The height of the wave drawn in each column, in meters. */
    private final double[] heights = new double[LookoutLine.COLUMNS];
    /** Numbers before they are made smooth. */
    private final double[] raws = new double[LookoutLine.COLUMNS];
    /** The way of each column to the closest side of the foam of the wave drawn, in columns. */
    private final int[] sides = new int[LookoutLine.COLUMNS];
    /** The columns laid at once. */
    private final LookoutRun run = new LookoutRun();
    /** The line of the wave drawn. */
    private final LookoutLine line = new LookoutLine();
    /** The waves far out, the closest to the land first. */
    private List<Wave> outside = List.of();
    /** Time until the next look at them, in seconds. */
    private double wait;
    /** The first of them that is not among the others. */
    private int first;
    /** The time in the picture, in seconds. */
    private double time;
    /** The way of the eye along the coast since it looks, in meters. */
    private double side;

    /**
     * Create the drawing.
     * 
     * @param pictures The images.
     * @param eye The eye.
     * @param field The waves of the sea.
     * @param ground What tells where the water is deep.
     */
    LookoutWaves(LookoutPictures pictures, LookoutEye eye, WaveField field, LookoutGround ground)
    {
        super();
        this.pictures = pictures;
        this.eye = eye;
        this.field = field;
        this.ground = ground;
        breakers = field.getBreakers();
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        wait -= stepSeconds;
        if (wait <= 0.0)
        {
            wait = LOOK_SECONDS;
            outside = field.getOutside((LookoutTuning.WAVES_FAR - Tuning.BEACH_OUTER_LINE) / field.getOuterSpeed());
        }
    }

    /**
     * Look again at the waves far out in the next step.
     */
    void reset()
    {
        wait = 0.0;
    }

    /**
     * Start a frame.
     * 
     * @param clock The time in the picture, in seconds.
     * @param way The way of the eye along the coast since it looks, in meters.
     */
    void start(double clock, double way)
    {
        time = clock;
        side = way;
        final int last = breakers.isEmpty() ? -1 : breakers.get(breakers.size() - 1).getRank();
        first = 0;
        while (first < outside.size() && field.getRank(outside.get(first)) <= last)
        {
            first++;
        }
    }

    /**
     * Get the number of waves.
     * 
     * @return The number, those far out too.
     */
    int count()
    {
        return outside.size() - first + breakers.size();
    }

    /**
     * Follow the crest of a wave across the picture.
     * 
     * @param index The rank of the wave, from 0 for the farthest one.
     * @return Its line, the same one at each call.
     */
    LookoutLine trace(int index)
    {
        final int far = outside.size() - first;
        final Wave wave = index < far ? outside.get(outside.size() - 1 - index) : getBreaker(index - far).getWave();
        line.trace(eye, field, wave, 0.0);
        return line;
    }

    /**
     * Get a wave on its way over the banks.
     * 
     * @param index The rank, from 0 for the farthest one.
     * @return The wave.
     */
    private Breaker getBreaker(int index)
    {
        return breakers.get(breakers.size() - 1 - index);
    }

    /**
     * Draw a wave, whose line was just followed.
     * 
     * @param commands The frame to fill.
     * @param index The rank of the wave, from 0 for the farthest one.
     */
    void render(CommandBuffer commands, int index)
    {
        final int far = outside.size() - first;
        run.start(commands, pictures.get(LookoutPart.WAVES));
        if (index < far)
        {
            final Wave wave = outside.get(outside.size() - 1 - index);
            renderFar(wave, field.getRank(wave) * SHIFT);
        }
        else
        {
            final Breaker breaker = getBreaker(index - far);
            final int shift = breaker.getRank() * SHIFT;
            findRipes(breaker);
            findSides(breaker);
            renderFaces(breaker, shift, false);
            renderFaces(breaker, shift, true);
            renderFoam(breaker, shift);
            run.start(commands, pictures.get(LookoutPart.EDGE));
            renderSwash(breaker, shift);
        }
    }

    /**
     * Get how much a wave shows at a distance.
     * 
     * @param place The distance from the shoreline, in meters.
     * @return The opacity, from 0 to 1.
     */
    private static double getShown(double place)
    {
        final double reach = LookoutTuning.WAVES_FAR - LookoutTuning.WAVES_FADE;
        return Curve.clamp((LookoutTuning.WAVES_FAR - place) / reach, 0.0, 1.0);
    }

    /**
     * Get the height of a wave in the picture.
     * 
     * @param height Its height, in meters.
     * @param place The distance from the shoreline, in meters.
     * @return The height, in pixels, 0 when it is too small to be seen.
     */
    private int toSize(double height, double place)
    {
        final long size = Math.round(height * eye.getScale(place) * LookoutTuning.TALL);
        return (int) Math.min(LookoutTuning.TALLEST, size);
    }

    /**
     * Get the column of an image that joins itself for a column of the picture.
     * 
     * @param column The rank of the column in the picture.
     * @param shift The columns the image is moved by.
     * @return The column of the image, in pixels.
     */
    private int toSource(int column, int shift)
    {
        final int way = (int) Math.round(side * eye.getScale(line.getPlace(LookoutLine.COLUMNS / 2)));
        return Math.floorMod(column * LookoutRun.STEP + shift + way, REPEAT) / LookoutRun.STEP * LookoutRun.STEP;
    }

    /**
     * Lay a column of a strip.
     * 
     * @param column The rank of the column in the picture.
     * @param strip The rank of the strip across the image.
     * @param size The height of the wave, in pixels.
     * @param rows The rows laid from the top of the strip.
     * @param shift The columns the image is moved by.
     * @param alpha The opacity, from 0 to 1.
     */
    private void lay(int column, int strip, int size, int rows, int shift, double alpha)
    {
        if (size > 0)
        {
            run.add(column,
                    strip * REPEAT + toSource(column, shift),
                    (size - 1) * ROWS,
                    rows,
                    (int) Math.round(eye.toRow(line.getPlace(column))) - FOOT,
                    alpha);
        }
        else
        {
            run.end();
        }
    }

    /**
     * Draw the line of a swell that has not crossed the outer line.
     * 
     * @param wave The wave.
     * @param shift The columns the image is moved by.
     */
    private void renderFar(Wave wave, int shift)
    {
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            final double place = line.getPlace(column);
            final int size = toSize(wave.height() * Tuning.VIEW_LINE_OUTER, place);
            lay(column, 0, Math.max(1, size), ROWS, shift, getShown(place));
        }
        run.end();
    }

    /**
     * Get how close to break a wave is. Over the banks the light goes through it, as through the water around it.
     * 
     * @param breaker The wave.
     * @param column The rank of the column in the picture.
     * @return The part, from 0 for a swell to 2 for a wave whose lip falls.
     */
    private double getRipe(Breaker breaker, int column)
    {
        final int place = line.getField(column);
        final double since = line.getTime(column);
        final double left = breaker.getBreakAt(place) - since;
        final double ripe = since < breaker.getEndAt(place) ? (FACES - 1) * (1.0 - left / LookoutTuning.RIPE_SECONDS)
                                                            : 0.0;
        final double shallow = (ground.getDeep(field.getX(place)) - line.getPlace(column)) / GREEN + 1.0 / 2.0;
        return Math.max(Curve.clamp(ripe, 0.0, FACES - 1.0), Curve.clamp(shallow, 0.0, 1.0));
    }

    /**
     * Find how close to break a wave is in each column, and how high it is there.
     * 
     * @param breaker The wave, whose line was just followed.
     */
    private void findRipes(Breaker breaker)
    {
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            raws[column] = getRipe(breaker, column);
        }
        smooth(ripes);
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            raws[column] = breaker.getHeight(line.getField(column), line.getTime(column));
        }
        smooth(heights);
    }

    /**
     * Make numbers smooth from a column to the next ones: a bank that ends at once does not cut a wave in two.
     * 
     * @param smooth The mean of the numbers around each column, to write.
     */
    private void smooth(double[] smooth)
    {
        double sum = 0.0;
        int count = 0;
        for (int column = -AROUND; column < LookoutLine.COLUMNS; column++)
        {
            if (column + AROUND < LookoutLine.COLUMNS)
            {
                sum += raws[column + AROUND];
                count++;
            }
            if (column > AROUND)
            {
                sum -= raws[column - AROUND - 1];
                count--;
            }
            if (column >= 0)
            {
                smooth[column] = Math.max(0.0, sum / count);
            }
        }
    }

    /**
     * Find the way of each column to the side of the foam of a wave. Foam at a side of the picture goes on out of it.
     * 
     * @param breaker The wave, whose line was just followed.
     */
    private void findSides(Breaker breaker)
    {
        int way = TAPER;
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            way = breaker.isBroken(line.getField(column), line.getTime(column)) && !line.isSteep(column) ? way + 1 : 0;
            sides[column] = Math.min(TAPER, way);
        }
        way = TAPER;
        for (int column = LookoutLine.COLUMNS - 1; column >= 0; column--)
        {
            way = sides[column] > 0 ? Math.min(TAPER, way + 1) : 0;
            sides[column] = Math.min(sides[column], way);
        }
    }

    /**
     * Draw the face of a wave where it has not broken yet, and under the lip that falls: a strip, then the next one
     * over it as the wave ripens.
     * 
     * @param breaker The wave.
     * @param shift The columns the image is moved by.
     * @param over <code>true</code> for the strip that comes.
     */
    private void renderFaces(Breaker breaker, int shift, boolean over)
    {
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            final int place = line.getField(column);
            final double since = line.getTime(column);
            final double fallen = getFallen(breaker, column);
            final double ripe = ripes[column];
            final int strip = Math.min(FACES - 1, (int) ripe);
            final double alpha = over ? Math.min(1.0, ripe - strip) : 1.0;
            // the face goes down behind the foam that grows at its side
            final double left = fallen < 1.0 ? 1.0 : Math.min(1.0, 2.0 * (TAPER - sides[column]) / TAPER);
            if (left > 0.0 && since < breaker.getEdgeAt(place) && alpha > 0.0 && !line.isSteep(column))
            {
                final int size = toSize(heights[column] * left, line.getPlace(column));
                lay(column, over ? strip + 1 : strip, size, ROWS, shift, alpha);
            }
            else
            {
                run.end();
            }
        }
        run.end();
    }

    /**
     * Get how far the lip has fallen down the face.
     * 
     * @param breaker The wave.
     * @param column The rank of the column in the picture.
     * @return The part, 0 before the wave breaks and once it runs again behind a bank, 1 where it is all foam.
     */
    private double getFallen(Breaker breaker, int column)
    {
        final int place = line.getField(column);
        final double since = line.getTime(column);
        return breaker.isBroken(place, since)
                                              ? Math.min(1.0,
                                                         (since - breaker.getBreakAt(place))
                                                              / LookoutTuning.FALL_SECONDS)
                                              : 0.0;
    }

    /**
     * Draw the foam of a wave: it falls from the lip down the face, then runs.
     * 
     * @param breaker The wave.
     * @param shift The columns the image is moved by.
     */
    private void renderFoam(Breaker breaker, int shift)
    {
        final int strip = FACES + Math.floorMod((int) (time * SPEED) + breaker.getRank(), FRAMES);
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            final int place = line.getField(column);
            if (sides[column] > 0)
            {
                final double fallen = getFallen(breaker, column);
                final double whole = Values.lerp(SIDE_PART, 1.0, Curve.smooth(breaker.getSide(place)));
                final double height = heights[column] * FOAM * whole * Math.min(1.0, 2.0 * sides[column] / TAPER);
                final int size = Math.max(1, toSize(height, line.getPlace(column)));
                final int rows = fallen < 1.0 ? FOOT - size + (int) Math.ceil(fallen * size) : ROWS;
                lay(column, strip, size, rows, shift, 1.0);
            }
            else
            {
                run.end();
            }
        }
        run.end();
    }

    /**
     * Draw what is left of a wave on the sand: it runs up, then slips back.
     * 
     * @param breaker The wave.
     * @param shift The columns the image is moved by.
     */
    private void renderSwash(Breaker breaker, int shift)
    {
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            final int place = line.getField(column);
            final double way = (line.getTime(column) - breaker.getEdgeAt(place)) / Tuning.VIEW_SWASH_SECONDS;
            if (way >= 0.0 && way < 1.0)
            {
                final double height = breaker.getHeight(place, breaker.getEndAt(place));
                final double edge = getEdge(field.getX(place), field.getPlace(place, breaker.getEdgeAt(place)));
                final double reach = Tuning.VIEW_SWASH * height * getReach(way);
                run.add(column,
                        toSource(column, shift),
                        (int) (way * SWASH_AGES) * SWASH_ROWS,
                        SWASH_ROWS,
                        (int) Math.round(eye.toRow(edge - reach)) - SWASH_FOOT,
                        Math.min(1.0, way * RISE) * (1.0 - way * way));
            }
            else
            {
                run.end();
            }
        }
        run.end();
    }

    /**
     * Get the edge of the water a wave ends at: the one of the picture, unless the wave ends on a bank before it.
     * 
     * @param x The place alongshore, in meters.
     * @param end The end of the wave, in meters from the shoreline.
     * @return The distance from the shoreline, in meters.
     */
    private double getEdge(double x, double end)
    {
        final double edge = ground.getEdge(x);
        return end - edge < CLOSE ? edge : end;
    }

    /**
     * Get how far the foam is on the sand, as in the view from above: fast up, slower and slower, then a part of the
     * way back.
     * 
     * @param way The time over the duration of the swash, from 0 to 1.
     * @return The part of the reach, from 0 to 1.
     */
    private static double getReach(double way)
    {
        final double left = 1.0 - way / Tuning.VIEW_SWASH_RISE;
        return way < Tuning.VIEW_SWASH_RISE ? 1.0 - left * left : 1.0 - (way - Tuning.VIEW_SWASH_RISE) / 2.0;
    }

    /**
     * Draw the spray the wind tears off the waves that break, back toward the ocean.
     * 
     * @param things What draws it.
     * @param spray The spray.
     * @param strength How strong it is, from 0 to 1.
     * @param index The rank of the wave, whose line was just followed.
     */
    void renderSpray(LookoutThings things, Animation spray, double strength, int index)
    {
        final int far = outside.size() - first;
        if (index >= far && strength > 0.0)
        {
            final Breaker breaker = getBreaker(index - far);
            for (int column = breaker.getRank() % 2; column < LookoutLine.COLUMNS; column += 2)
            {
                final int place = line.getField(column);
                final double since = line.getTime(column) - breaker.getBreakAt(place);
                final boolean blown = since > -LookoutTuning.FALL_SECONDS && since < LookoutTuning.SPRAY_SECONDS;
                if (blown && !line.isSteep(column))
                {
                    final int size = toSize(heights[column], line.getPlace(column));
                    things.draw(spray,
                                time + column * APART,
                                (column + 1.0 / 2.0) * LookoutRun.STEP,
                                eye.toRow(line.getPlace(column)) - size,
                                strength * (size > 2 ? 1.0 : 0.0));
                }
            }
        }
    }
}
