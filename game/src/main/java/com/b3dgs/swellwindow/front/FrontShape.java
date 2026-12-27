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
package com.b3dgs.swellwindow.front;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The line of the lip and the one of the trough across the picture, for a frame. The face is the highest at the edge of
 * the foam, lower and lower on the shoulder, and lower where it is broken: this slope tells the lip from a horizon. All
 * is as for a surfer that goes to the right, or from the other side of the picture once turned.
 */
final class FrontShape
{
    /** Columns of the picture beside its edges whose lines are known. */
    private static final int MARGIN = 128;
    /** Way ahead of the foam where the roof of a tube is the highest, in pixels. */
    private static final double ROOF = 90.0;
    /** Way the slope starts later over a tube, in pixels. */
    private static final double ROOF_LATER = 70.0;
    /** Part of the height lost at the foam by the roof of a tube. */
    private static final double ROOF_LOW = 0.05;
    /** Rows of the surfer over the trough at the bottom of the face, in pixels. */
    private static final double LOW = 9.0;
    /** Rows of the surfer under the lip at the top of the face, in pixels. */
    private static final double HIGH = 3.0;

    /** The rows of the lip. */
    private final int[] tops = new int[(FrontTuning.WIDTH + 2 * MARGIN) / FrontRun.WIDTH];
    /** The rows of the trough. */
    private final int[] lows = new int[tops.length];
    /** The column of the edge of the foam behind the surfer. */
    private double edge;
    /** The column of the edge of the foam ahead of it. */
    private double edgeAhead;
    /** How much of the foam ahead is there, from 0 to 1. */
    private double presence;
    /** How much a section ahead is about to close, from 0 to 1. */
    private double closing;
    /** The height of the face, in pixels. */
    private double wall;
    /** How much the tube is open, from 0 to 1. */
    private double tube;
    /** The kind of the face. */
    private FrontKind kind = FrontKind.STEEP;
    /** The kind of the face before. */
    private FrontKind lastKind = FrontKind.STEEP;
    /** The part shown of the present kind over the one before, from 0 to 1. */
    private double kindPart = 1.0;
    /** If the shape is seen from the side the surfer goes to. */
    private boolean turned;

    /**
     * Create without any wave.
     */
    FrontShape()
    {
        super();
    }

    /**
     * Take the shape of a frame.
     * 
     * @param wave The wave.
     * @param alpha The part of the last step, from 0 to 1.
     */
    void set(FrontWave wave, double alpha)
    {
        edge = wave.getEdge(alpha);
        edgeAhead = wave.getEdgeAhead(alpha);
        presence = wave.getPresence(alpha);
        closing = wave.getClosing(alpha);
        wall = wave.getWall(alpha);
        tube = wave.getTube(alpha);
        kind = wave.getKind();
        lastKind = wave.getLastKind();
        kindPart = wave.getTurned(alpha);
        turned = false;
        for (int index = 0; index < tops.length; index++)
        {
            final double x = (double) index * FrontRun.WIDTH - MARGIN;
            final double rise = switch (wave.getRidden())
            {
                case FACE -> getRise(x);
                case FOAM -> getLumps(x + wave.getScroll(alpha), wave.getRoll(alpha));
                case SWELL -> getSwell(x + wave.getScroll(alpha), wave.getRoll(alpha));
            };
            final int low = FrontTuning.TROUGH - (int) Math.round(FrontTuning.TROUGH_RISE * (1.0 - rise));
            lows[index] = low;
            tops[index] = low - (int) Math.round(wall * rise);
        }
    }

    /**
     * See the shape from the other side, or from its own again.
     * 
     * @param other <code>true</code> for the side the surfer goes to.
     */
    void setTurned(boolean other)
    {
        turned = other;
    }

    /**
     * Get the part of its height the foam has at a place of the wave, for a ride in it: lumps that roll.
     * 
     * @param place The place along the wave, in pixels.
     * @param time The time, in seconds.
     * @return The part, from 0 to 1.
     */
    private static double getLumps(double place, double time)
    {
        final double turn = FrontTuning.FOAM_ROLL * time;
        final double large = StrictMath.sin(place / FrontTuning.FOAM_LUMP + turn);
        final double small = StrictMath.sin(2.0 * place / FrontTuning.FOAM_LUMP - turn);
        return 1.0 - FrontTuning.FOAM_LUMPS * (1.0 - large * small) / 2.0;
    }

    /**
     * Get the part of its height a swell has at a place of it: long and smooth hollows that go along it.
     * 
     * @param place The place along the wave, in pixels.
     * @param time The time, in seconds.
     * @return The part, from 0 to 1.
     */
    private static double getSwell(double place, double time)
    {
        final double turn = FrontTuning.SWELL_TURN * time;
        final double large = StrictMath.sin(place / FrontTuning.SWELL_LONG + turn);
        final double small = StrictMath.sin(place / FrontTuning.SWELL_SHORT - turn);
        return 1.0 - FrontTuning.SWELL_HOLLOW * (1.0 - (large + small) / 2.0) / 2.0;
    }

    /**
     * Get the part of its height the face has at a column.
     * 
     * @param x The column, in pixels.
     * @return The part, from 0 to 1.
     */
    private double getRise(double x)
    {
        final double ahead = x - edge;
        final double rise;
        if (edgeAhead <= edge)
        {
            // one foam over the other: as high as the lip where they meet, lower on both sides
            rise = getBroken(Math.max(0.0, Math.max(edgeAhead - x, ahead)));
        }
        else if (ahead < 0.0)
        {
            rise = getBroken(-ahead) * (1.0 - ROOF_LOW * tube);
        }
        else
        {
            final double roof = 1.0 - Math.max(0.0, ahead) / ROOF;
            final double inTube = ahead < ROOF ? 1.0 - ROOF_LOW * roof * roof : getShoulder(ahead - ROOF_LATER);
            final double other = x < edgeAhead ? getShoulder(edgeAhead - x) : getBroken(x - edgeAhead);
            final double own = Values.lerp(getShoulder(ahead), inTube, tube);
            rise = Values.lerp(own, Math.max(own, other), presence);
        }
        return rise;
    }

    /**
     * Get the part of its height the face has at a way ahead of the foam.
     * 
     * @param away The way, in pixels.
     * @return The part, from 0 to 1.
     */
    private double getShoulder(double away)
    {
        return 1.0
               - FrontTuning.SLOPE_AHEAD
                 * (1.0 - FrontTuning.CLOSING_RISE * closing)
                 * Curve.smooth((away - FrontTuning.SLOPE_START) / FrontTuning.SLOPE_WIDTH);
    }

    /**
     * Get the part of its height the broken wave has at a way behind the edge of the foam.
     * 
     * @param away The way, in pixels.
     * @return The part, from 0 to 1.
     */
    private static double getBroken(double away)
    {
        return 1.0 - FrontTuning.SLOPE_BEHIND * Curve.smooth(away / FrontTuning.SLOPE_FOAM);
    }

    /**
     * Get the rank of a column.
     * 
     * @param x The column, in pixels.
     * @return The rank, of the closest column known.
     */
    private int getIndex(int x)
    {
        final int column = turned ? FrontTuning.WIDTH - FrontRun.WIDTH - x : x;
        return Curve.clamp(Math.floorDiv(column + MARGIN, FrontRun.WIDTH), 0, tops.length - 1);
    }

    /**
     * Get the row of the lip.
     * 
     * @param x The column, in pixels.
     * @return The row.
     */
    int getTop(int x)
    {
        return tops[getIndex(x)];
    }

    /**
     * Get the row of the trough.
     * 
     * @param x The column, in pixels.
     * @return The row.
     */
    int getLow(int x)
    {
        return lows[getIndex(x)];
    }

    /**
     * Get the column of the edge of the foam, the one that is on the left of the side seen.
     * 
     * @return The column.
     */
    int getEdge()
    {
        return (int) Math.round(turned ? FrontTuning.WIDTH - edgeAhead : edge);
    }

    /**
     * Get the column of the edge of the other foam, the one that is on the right of the side seen.
     * 
     * @return The column, out of the picture without any.
     */
    int getEdgeAhead()
    {
        return (int) Math.round(turned ? FrontTuning.WIDTH - edge : edgeAhead);
    }

    /**
     * Get the height of the face.
     * 
     * @return The height, in pixels.
     */
    double getWall()
    {
        return wall;
    }

    /**
     * Get how much the tube is open.
     * 
     * @return The part, from 0 without any tube to 1.
     */
    double getTube()
    {
        return tube;
    }

    /**
     * Get how much a section ahead is about to close.
     * 
     * @return The part, from 0 to 1.
     */
    double getClosing()
    {
        return closing;
    }

    /**
     * Get the kind of the face.
     * 
     * @return The kind.
     */
    FrontKind getKind()
    {
        return kind;
    }

    /**
     * Get the kind of the face before the present one.
     * 
     * @return The kind.
     */
    FrontKind getLastKind()
    {
        return lastKind;
    }

    /**
     * Get the part shown of the present kind over the one before.
     * 
     * @return The part, from 0 to 1.
     */
    double getKindPart()
    {
        return kindPart;
    }

    /**
     * Get the row of the surfer.
     * 
     * @param x The column, in pixels.
     * @param height The height: 0 at the bottom, under it on the flat water, 1 at the lip, over it in the air.
     * @return The row.
     */
    double getSpot(int x, double height)
    {
        final double top = getTop(x) + HIGH;
        final double low = getLow(x) - LOW;
        return Values.lerp(low, top, Curve.clamp(height, 0.0, 1.0))
               - Math.max(0.0, height - 1.0) * FrontTuning.AIR
               - Math.min(0.0, height) * FrontTuning.DEEP;
    }
}
