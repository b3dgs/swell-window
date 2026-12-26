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
package com.b3dgs.swellwindow.scenery;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Landmark;
import com.b3dgs.swellwindow.shore.Shore;

/**
 * What changes in the things of the coast: how far the sea comes to them, the flag of the bathing, and the time of the
 * water of the stream and of the flags.
 */
final class SceneryState
{
    /** Breaking height from which the bathing is watched, in meters. */
    static final double YELLOW = 0.9;
    /** Breaking height from which it is forbidden, in meters. */
    static final double RED = 1.8;
    /** The flag of the bathing without danger. */
    private static final String GREEN = "green";
    /** The groynes. */
    private static final Landmark[] GROYNE_MARKS = {Landmark.GROYNE_START, Landmark.GROYNE_END};

    /** The edge of the water at each groyne, in meters. */
    private final double[] groynes = new double[GROYNE_MARKS.length];
    /** The edge of the water at the stream, in meters. */
    private double stream;
    /** The beach of the day. */
    private Beach beach;
    /** The name of the flag of the bathing. */
    private String flag = GREEN;
    /** The time since the start, in seconds. */
    private double time;

    /**
     * Create, to give a beach.
     */
    SceneryState()
    {
        super();
    }

    /**
     * Take the beach of a day.
     * 
     * @param newBeach The beach.
     */
    void enter(Beach newBeach)
    {
        beach = newBeach;
    }

    /**
     * Follow the tide and the waves.
     * 
     * @param shore The shore.
     */
    void follow(Shore shore)
    {
        stream = beach.waterline(Landmark.STREAM.getX(), shore.level());
        for (int groyne = 0; groyne < GROYNE_MARKS.length; groyne++)
        {
            groynes[groyne] = beach.waterline(GROYNE_MARKS[groyne].getX(), shore.level());
        }
        flag = getFlag(shore.breakingHeight());
    }

    /**
     * Get the flag of the bathing for the waves of a slot.
     * 
     * @param height The breaking height, in meters.
     * @return The name of its animation.
     */
    static String getFlag(double height)
    {
        final String name;
        if (height < YELLOW)
        {
            name = GREEN;
        }
        else if (height < RED)
        {
            name = "yellow";
        }
        else
        {
            name = "red";
        }
        return name;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        time += stepSeconds;
    }

    /**
     * Check if a rock of a groyne is in the water.
     * 
     * @param rock The rock.
     * @return <code>true</code> if so.
     */
    boolean isWet(SceneryThing rock)
    {
        final double middle = (Landmark.GROYNE_START.getX() + Landmark.GROYNE_END.getX()) / 2.0;
        return rock.y() > groynes[rock.x() < middle ? 0 : 1];
    }

    /**
     * Get the edge of the water at the stream.
     * 
     * @return The distance from the shoreline, in meters.
     */
    double getStream()
    {
        return stream;
    }

    /**
     * Get the flag of the bathing.
     * 
     * @return The name of its animation.
     */
    String getFlag()
    {
        return flag;
    }

    /**
     * Get the time since the start.
     * 
     * @return The time, in seconds.
     */
    double getTime()
    {
        return time;
    }
}
