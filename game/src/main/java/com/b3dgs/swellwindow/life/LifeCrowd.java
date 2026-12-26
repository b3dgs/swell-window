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

import java.util.Arrays;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.crowd.Crowd;
import com.b3dgs.swellwindow.crowd.CrowdRule;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Who the rule of the crowd brings on the sand, as the hour goes: the number of bathers of the town, and the spots
 * whose session is worth pictures. It is asked again from time to time only. A photographer that has come stays until
 * the next slot, whatever the luck of the sets.
 */
final class LifeCrowd
{
    /** Streams of a day, beside those of what the sea leaves on the sand, whose indices are from 0. */
    private static final long STREAMS = 16L;

    /** The seed of the game. */
    private final long seed;
    /** The weather of the game. */
    private final Weather weather;
    /** The spots whose session of the slot is worth pictures, by rank. */
    private final boolean[] shows = new boolean[Spot.values().length];
    /** The beach of the day. */
    private Beach beach;
    /** The time of the last answer, in seconds. */
    private double asked;
    /** The number of bathers. */
    private int bathers;

    /**
     * Create without anybody, to give a beach.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     */
    LifeCrowd(long seed, Weather weather)
    {
        super();
        this.seed = seed;
        this.weather = weather;
    }

    /**
     * Get a stream of the people of a day: the indices under 0 of the stream of what lies on the sand of a day.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @param rank The rank of the stream in the day, from 0 to 15.
     * @return The stream, at its start.
     */
    static RandomSource stream(long seed, int day, int rank)
    {
        return Randomness.stream(seed, Use.LIFE_SAND, -1L - (day * STREAMS + rank));
    }

    /**
     * Take the start of a slot.
     * 
     * @param newBeach The beach of the day.
     * @param date The time of the {@link Calendar}, in seconds.
     */
    void enter(Beach newBeach, double date)
    {
        beach = newBeach;
        Arrays.fill(shows, false);
        ask(date);
    }

    /**
     * Follow the hour.
     * 
     * @param date The time of the {@link Calendar}, in seconds.
     */
    void follow(double date)
    {
        if (Math.abs(date - asked) >= LifePeopleTuning.FOLLOW)
        {
            ask(date);
        }
    }

    /**
     * Ask who is there.
     * 
     * @param date The time, in seconds.
     */
    private void ask(double date)
    {
        asked = date;
        if (beach.isCoast())
        {
            for (final Spot spot : Spot.values())
            {
                take(CrowdRule.at(seed, weather, beach, spot, date));
            }
        }
    }

    /**
     * Take who is at a spot.
     * 
     * @param crowd The crowd.
     */
    private void take(Crowd crowd)
    {
        if (crowd.spot().isTown())
        {
            bathers = crowd.bathers();
        }
        if (crowd.isShow())
        {
            shows[crowd.spot().ordinal()] = true;
        }
    }

    /**
     * Get the number of bathers of the town.
     * 
     * @return The number.
     */
    int getBathers()
    {
        return bathers;
    }

    /**
     * Check if the session of a spot is worth pictures.
     * 
     * @param spot The spot.
     * @return <code>true</code> if so, until the end of the slot.
     */
    boolean isShow(Spot spot)
    {
        return shows[spot.ordinal()];
    }
}
