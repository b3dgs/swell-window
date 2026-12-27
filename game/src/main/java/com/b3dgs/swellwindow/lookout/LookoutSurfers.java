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

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.others.OtherRide;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Puts the surfers in the picture where they are: those who wait sit on their board, those who paddle lie on it, those
 * who ride stand on the face of their wave, the way they go.
 */
final class LookoutSurfers
{
    /** Colors of the boards. */
    private static final int BOARDS = 3;
    /** Sizes of a surfer in the water. */
    private static final int SIZES = 3;
    /** Way of a surfer before the crest of its wave, for what is before it, in meters: it is never behind it. */
    private static final double FRONT = 18.0;
    /** Distance from the shoreline of the closest place the player is drawn at, in meters. */
    static final double NEAR = -76.0;

    /** Where they are put. */
    private final LookoutCast cast;
    /** The eye. */
    private final LookoutEye eye;
    /** Those who sit, by board then by size. */
    private final Animation[][] sit = new Animation[BOARDS][];
    /** Those who paddle to the right, then to the left. */
    private final Animation[][][] paddle = new Animation[2][BOARDS][];
    /** Those who ride to the right, then to the left. */
    private final Animation[][][] ride = new Animation[2][BOARDS][];
    /** Those who walk to the right, then to the left. */
    private final Animation[][] walk = new Animation[2][];
    /** Those who fell, by size. */
    private final Animation[] fall;
    /** The player. */
    private final Animation player;

    /**
     * Create without anybody.
     * 
     * @param things The things.
     * @param cast Where they are put.
     * @param eye The eye.
     */
    LookoutSurfers(LookoutThings things, LookoutCast cast, LookoutEye eye)
    {
        super();
        this.cast = cast;
        this.eye = eye;
        final String[] ways =
        {
            "_right", "_left"
        };
        for (int board = 0; board < BOARDS; board++)
        {
            final String name = (board + 1) + "-";
            sit[board] = things.find("sit-" + name, "", SIZES);
            for (int way = 0; way < ways.length; way++)
            {
                paddle[way][board] = things.find("paddle-" + name, ways[way], SIZES);
                ride[way][board] = things.find("ride-" + name, ways[way], SIZES);
            }
        }
        for (int way = 0; way < ways.length; way++)
        {
            walk[way] = things.find("walk-", ways[way], BOARDS);
        }
        fall = things.find("fall-", "", SIZES);
        player = things.find("player");
    }

    /**
     * Put them.
     * 
     * @param others The other surfers.
     * @param surfer The player.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @param time The time in the picture, in seconds.
     */
    void add(Others others, Surfer surfer, double alpha, double time)
    {
        final List<Other> all = others.getAll();
        for (int rank = 0; rank < all.size(); rank++)
        {
            add(all.get(rank), alpha, time);
        }
        // the eye is just behind the player, that stays in the picture up on the sand too
        cast.add(player, 0.0, surfer.getX(), Math.max(NEAR, surfer.getY()), 0.0, 0.0, 1.0);
    }

    /**
     * Get the rank of the size of a surfer.
     * 
     * @param y Its distance from the shoreline, in meters.
     * @return The rank, 0 for the smallest one.
     */
    static int getSize(double y)
    {
        final int size;
        if (y < LookoutTuning.SMALL)
        {
            size = 2;
        }
        else
        {
            size = y < LookoutTuning.SMALLEST ? 1 : 0;
        }
        return size;
    }

    /**
     * Put a surfer.
     * 
     * @param other The surfer.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @param time The time in the picture, in seconds.
     */
    private void add(Other other, double alpha, double time)
    {
        final double x = other.getX(alpha);
        final double y = other.getY(alpha);
        final int size = getSize(y);
        final int board = Math.floorMod(other.getRegular().id(), BOARDS);
        final int left = other.getX(1.0) < other.getX(0.0) ? 1 : 0;
        final double clock = time + board * 1.0 / BOARDS;
        switch (other.getLook())
        {
            case STANDING, WALKING, EXITING -> cast.add(walk[left][board], clock, x, y, 0.0, 0.0, 1.0);
            case RIDING -> addRide(other, x, y, board, clock);
            case ENTERING, PADDLING, CHASING -> cast.add(paddle[left][board][size], clock, x, y, 0.0, 0.0, 1.0);
            case TUMBLING, BAILING -> cast.add(fall[size], clock, x, y, 0.0, FRONT, 1.0);
            case DIVING ->
            {
                // under the water
            }
            default -> cast.add(sit[board][size], clock, x, y, 0.0, 0.0, 1.0);
        }
    }

    /**
     * Put a surfer who rides, as high on its wave as it is on the face.
     * 
     * @param other The surfer.
     * @param x Its place alongshore, in meters.
     * @param y Its distance from the shoreline, in meters.
     * @param board The rank of its board.
     * @param clock The time of its animation, in seconds.
     */
    private void addRide(Other other, double x, double y, int board, double clock)
    {
        final OtherRide on = other.getRide().orElse(null);
        final int left = on != null && on.getWay() < 0.0 ? 1 : 0;
        double up = 0.0;
        if (on != null)
        {
            final double tall = on.getWave().getPresentHeight(x) * eye.getScale(y) * LookoutTuning.TALL;
            up = Math.min(LookoutTuning.TALLEST, tall) * Math.min(1.0, on.getHeight()) * LookoutTuning.ON_FACE;
        }
        cast.add(ride[left][board][getSize(y)], clock, x, y, up, FRONT, 1.0);
    }
}
