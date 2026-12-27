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

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.life.LifeKind;
import com.b3dgs.swellwindow.life.LifeWatcher;

/**
 * All that stands, floats or flies in the picture for a frame, from the farthest to the closest: what is behind a wave
 * is drawn before it. Nothing is made anew from a frame to the next one.
 */
final class LookoutCast implements LifeWatcher
{
    /** Looks of the bathers and kinds of parasols, by kind. */
    private static final int LOOKS = 3;
    /** Kinds of parasols. */
    private static final int PARASOLS = 4;
    /** Time between two looks of the same animation, in seconds. */
    private static final double APART = 0.37;

    /** What draws them. */
    private final LookoutThings things;
    /** The eye. */
    private final LookoutEye eye;
    /** The bathers on their feet. */
    private final Animation[] bathers;
    /** The bathers in the water. */
    private final Animation[] waders;
    /** The bathers on their towel. */
    private final Animation[] lying;
    /** The parasols. */
    private final Animation[] parasols;
    /** The photographers. */
    private final Animation photographer;
    /** The gulls on their feet. */
    private final Animation standing;
    /** The gulls close to the eye. */
    private final Animation gull;
    /** The gulls far from it. */
    private final Animation farGull;
    /** The birds over the sea. */
    private final Animation bird;
    /** The dolphins, to the right then to the left. */
    private final Animation[] dolphins;
    /** All that was ever there at once. */
    private final List<LookoutActor> actors = new ArrayList<>();
    /** The number of them that are there. */
    private int count;
    /** The time in the picture, in seconds. */
    private double time;

    /**
     * Create without anything.
     * 
     * @param things What draws them.
     * @param eye The eye.
     */
    LookoutCast(LookoutThings things, LookoutEye eye)
    {
        super();
        this.things = things;
        this.eye = eye;
        bathers = things.find("bather-", "", LOOKS);
        waders = things.find("wader-", "", LOOKS);
        lying = things.find("lying-", "", LOOKS);
        parasols = things.find("parasol-", "", PARASOLS);
        photographer = things.find("photographer");
        standing = things.find("stand");
        gull = things.find("gull");
        farGull = things.find("far-gull");
        bird = things.find("bird");
        dolphins = new Animation[]
        {
            things.find("dolphin_right"), things.find("dolphin_left")
        };
    }

    /**
     * Forget all of them for a new frame.
     * 
     * @param clock The time in the picture, in seconds.
     */
    void start(double clock)
    {
        time = clock;
        count = 0;
    }

    /**
     * Add something, if it is in the picture.
     * 
     * @param thing Its frames.
     * @param clock The time of its animation, in seconds.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param up How high it is, in pixels.
     * @param front How much closer it is than its place, for what is before it, in meters.
     * @param shown The opacity, from 0 to 1.
     */
    void add(Animation thing, double clock, double x, double y, double up, double front, double shown)
    {
        final double column = eye.toColumn(x, y);
        if (column > -LookoutTuning.MARGIN && column < LookoutTuning.WIDTH + LookoutTuning.MARGIN)
        {
            if (count == actors.size())
            {
                actors.add(new LookoutActor());
            }
            // the farthest first: a few dozens at most, nearly in order from a frame to the next one
            final LookoutActor actor = actors.get(count);
            actor.take(thing, clock, shown);
            actor.place(column, eye.toRow(y) - up, y - front);
            int rank = count;
            while (rank > 0 && actors.get(rank - 1).getPlace() < actor.getPlace())
            {
                actors.set(rank, actors.get(rank - 1));
                rank--;
            }
            actors.set(rank, actor);
            count++;
        }
    }

    @Override
    public void see(LifeKind kind, int look, double x, double y, double height, double shown)
    {
        final double clock = time + look * APART;
        final double up = height * LookoutTuning.FLIGHT * LookoutTuning.TALL * eye.getScale(y);
        switch (kind)
        {
            case BATHER -> add(bathers[look % LOOKS], clock, x, y, 0.0, 0.0, shown);
            case WADER -> add(waders[look % LOOKS], clock, x, y, 0.0, 0.0, shown);
            case LYING -> add(lying[look % LOOKS], clock, x, y, 0.0, 0.0, shown);
            case PARASOL -> add(parasols[look % PARASOLS], clock, x, y, 0.0, 0.0, shown);
            case PHOTOGRAPHER -> add(photographer, clock, x, y, 0.0, 0.0, shown);
            case GULL_STANDING -> add(standing, clock, x, y, 0.0, 0.0, shown);
            case GULL_FLYING -> add(y < LookoutTuning.SMALL ? gull : farGull,
                                    clock,
                                    x,
                                    y,
                                    up,
                                    Tuning.BEACH_OUTER_LINE,
                                    shown);
            case BIRD -> add(bird, clock, x, y, up, Tuning.BEACH_OUTER_LINE, shown);
            default -> add(dolphins[look], clock, x, y, 0.0, 0.0, shown);
        }
    }

    /**
     * Draw those that are behind the crest of a wave.
     * 
     * @param line The crest.
     */
    void renderBehind(LookoutLine line)
    {
        for (int rank = 0; rank < count; rank++)
        {
            if (actors.get(rank).isBehind(line))
            {
                actors.get(rank).render(things);
            }
        }
    }

    /**
     * Draw those that are left.
     */
    void renderLeft()
    {
        for (int rank = 0; rank < count; rank++)
        {
            actors.get(rank).render(things);
        }
    }

    /**
     * Get the number of them.
     * 
     * @return The number in the picture.
     */
    int getCount()
    {
        return count;
    }

    /**
     * Get one of them.
     * 
     * @param rank Its rank, from 0 for the farthest one.
     * @return What it is and where.
     */
    LookoutActor get(int rank)
    {
        return actors.get(rank);
    }
}
