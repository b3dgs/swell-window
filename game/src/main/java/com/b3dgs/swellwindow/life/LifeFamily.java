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

import java.util.List;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;

/**
 * A group of bathers with its towels side by side, its parasol and its things, at a place of the sand of its own. The
 * same place all day, as high on the sand as the water asks: when the water comes the group goes back, and leaves when
 * no sand is left. Its children play ahead of the towels.
 */
final class LifeFamily
{
    /** Way from the middle of the group to the sides of its towels, in meters. */
    private static final double SIDE = 11.0;
    /** Half of the width of the room of two towels, in meters: a surfer goes between two groups. */
    private static final double HALF = 8.0;
    /** Half of the width of the room of a towel with its parasol, in meters. */
    private static final double HALF_ONE = 7.0;
    /** Half of the height of the room of the towels, in meters. */
    private static final double LOW_TALL = 4.5;
    /** Half of the height of the room of the towels with their parasol, in meters. */
    private static final double TALL = 6.5;
    /** Way from the middle of a towel to the one of its room with its parasol, alongshore, in meters. */
    private static final double BESIDE = 3.0;
    /** Way from the middle of the towels to the one of their room with their parasol, toward the land, in meters. */
    private static final double BEHIND = 2.5;
    /** How round the corners of the room are, in meters. */
    private static final double ROUND = 3.0;

    /** What the group is and brings, never changed. */
    private final Kind kind;
    /** The place alongshore of its middle, in meters. */
    private final double x;
    /** Its lowest place, in meters from the shoreline. */
    private final double low;
    /** The part of the free sand it leaves under it, from 0 to 1. */
    private final double part;
    /** Its place, in meters from the shoreline. */
    private double y;
    /** Where its things are, in meters from the shoreline. */
    private double laidY;
    /** Way from the middle of the group to the one of its room alongshore, in meters. */
    private final double besideX;
    /** The same toward the land, in meters. */
    private final double behindY;
    /** How much its things are shown, from 0 to 1. */
    private double shown;
    /** If there is sand for it. */
    private boolean open;
    /** The room of the group with its parasol, or of its towels alone. */
    private final Solid room;
    /** If somebody lies there. */
    private boolean lying;
    /** The number of its bathers that are settled. */
    private int home;

    /**
     * Create a group, to settle.
     * 
     * @param kind What it is.
     * @param x The place alongshore of its middle, in meters.
     * @param low Its lowest place, in meters from the shoreline.
     * @param part The part of the free sand it leaves under it, from 0 to 1.
     */
    LifeFamily(Kind kind, double x, double low, double part)
    {
        super();
        this.kind = kind;
        this.x = x;
        this.low = low;
        this.part = part;
        final boolean pair = kind.adults() > 1;
        final boolean covered = kind.parasol() >= 0;
        room = Solid.box(SolidKind.THING,
                         x,
                         0.0,
                         new Solid.Size(pair || !covered ? HALF : HALF_ONE, covered ? TALL : LOW_TALL, ROUND));
        besideX = pair || !covered ? 0.0 : BESIDE;
        behindY = covered ? BEHIND : 0.0;
    }

    /**
     * Have somebody lie on a towel in this step.
     */
    void lie()
    {
        lying = true;
    }

    /**
     * Take the room of the group: its parasol, and those who lie on their towels. The towels alone, the bags and the
     * castles are walked over.
     * 
     * @param people The room of the people, to add to.
     */
    void stand(List<Solid> people)
    {
        if (shown > 0.0 && (lying || kind.parasol() >= 0))
        {
            room.place(x + besideX, laidY - behindY);
            people.add(room);
        }
        lying = false;
    }

    /**
     * Get the least way from its middle to the water.
     * 
     * @return The way, in meters.
     */
    double getRoom()
    {
        return LifePeopleTuning.FLOOD + (kind.children() > 0 ? LifePeopleTuning.FLOOD_CHILDREN : 0.0);
    }

    /**
     * Get the edge of the water in front of the towels, where it is the closest.
     * 
     * @param shoreline The edge of the water.
     * @return The distance from the shoreline, in meters.
     */
    private double getWater(LifeShoreline shoreline)
    {
        return Math.min(shoreline.getWater(x),
                        Math.min(shoreline.getWater(x - SIDE), shoreline.getWater(x + SIDE)));
    }

    /**
     * Take a place on the dry sand, if there is one.
     * 
     * @param shoreline The edge of the water.
     */
    private void settle(LifeShoreline shoreline)
    {
        final double high = Math.min(LifePeopleTuning.HIGH,
                                     getWater(shoreline) - getRoom() - LifePeopleTuning.DRY);
        open = high >= low;
        if (open)
        {
            y = Values.lerp(low, high, part);
        }
    }

    /**
     * Be at its place from the start.
     * 
     * @param shoreline The edge of the water.
     */
    void enter(LifeShoreline shoreline)
    {
        settle(shoreline);
        laidY = y;
        shown = 0.0;
        home = 0;
    }

    /**
     * Have the things laid at once, for a group that was there before.
     */
    void lay()
    {
        shown = 1.0;
    }

    /**
     * Count one more bather that is settled in this step.
     */
    void count()
    {
        home++;
    }

    /**
     * Go on for a step, once its bathers are counted.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The edge of the water.
     */
    void update(double stepSeconds, LifeShoreline shoreline)
    {
        if (!open || getWater(shoreline) - y < getRoom())
        {
            settle(shoreline);
        }
        shown = follow(shown, home > 0 && isLaid(), stepSeconds);
        if (shown <= 0.0)
        {
            laidY = y;
        }
        home = 0;
    }

    /**
     * Lay a thing or take it, little by little.
     * 
     * @param now How much it is shown, from 0 to 1.
     * @param laid If it is laid, else taken.
     * @param stepSeconds The duration of the step, in seconds.
     * @return How much it is shown after the step.
     */
    static double follow(double now, boolean laid, double stepSeconds)
    {
        final double way = stepSeconds / LifePeopleTuning.LAY_SECONDS;
        return Curve.clamp(laid ? now + way : now - way, 0.0, 1.0);
    }

    /**
     * Check if the things are at the place of the group.
     * 
     * @return <code>true</code> if so, <code>false</code> when it has moved.
     */
    private boolean isLaid()
    {
        return Double.compare(laidY, y) == 0;
    }

    /**
     * Check if there is sand for the group.
     * 
     * @return <code>true</code> if so.
     */
    boolean isOpen()
    {
        return open;
    }

    /**
     * Get what the group is.
     * 
     * @return The numbers and the cells.
     */
    Kind getKind()
    {
        return kind;
    }

    /**
     * Get the place alongshore of its middle.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return x;
    }

    /**
     * Get its place across the shore.
     * 
     * @return The distance from the shoreline, in meters.
     */
    double getY()
    {
        return y;
    }

    /**
     * Get the place of its things across the shore.
     * 
     * @return The distance from the shoreline, in meters.
     */
    double getLaidY()
    {
        return laidY;
    }

    /**
     * Get how much its things are shown.
     * 
     * @return The part, from 0 to 1.
     */
    double getShown()
    {
        return shown;
    }

    /**
     * What a group is and brings, in cells of the sheet of the people.
     * 
     * @param adults The number of adults, each on a towel.
     * @param children The number of children.
     * @param lean The way the towels lie, from 0.
     * @param parasol The parasol, under 0 for none.
     * @param bag What is beside the towels.
     */
    record Kind(int adults, int children, int lean, int parasol, int bag)
    {
        // Values only.
    }
}
