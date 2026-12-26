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

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The life of a beach without a scene, for the tests: any slot of a game, with a player put where a test wants it.
 */
final class LifeBeach implements AutoCloseable
{
    /** Duration of a step, in seconds. */
    static final double STEP = 1.0 / Game.RATE;
    /** Number of slots in a day. */
    static final int SLOTS = Slot.values().length;

    /** The weather. */
    private final Weather weather;
    /** The banks. */
    private final Sandbanks sandbanks;
    /** The life. */
    private final Life life;
    /** The time of the slot, in seconds. */
    private double time;
    /** The breaking height of the slot, in meters. */
    private double height;
    /** The place alongshore of the player, in meters. */
    private double playerX = Life.NOBODY;
    /** The distance from the shoreline of the player, in meters. */
    private double playerY;

    /**
     * Create a beach without a slot.
     * 
     * @param seed The seed of the game.
     */
    LifeBeach(long seed)
    {
        super();
        final Resources resources = Game.createResources();
        weather = new Weather(seed);
        sandbanks = new Sandbanks(weather, seed, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        life = Life.of(resources,
                       new ImageCache(resources, new RecordingBackend()),
                       weather,
                       seed,
                       sandbanks.at(0).getLength());
    }

    /**
     * Get the middle of the beach.
     * 
     * @return The place alongshore, in meters.
     */
    static double getMiddle()
    {
        return Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH / 2.0;
    }

    /**
     * Take a slot, with nobody on the beach.
     * 
     * @param day The day.
     * @param slot The slot.
     */
    void enter(int day, Slot slot)
    {
        final Swell swell = weather.at(day, slot).primary();
        time = Calendar.time(day, slot);
        height = WaveMath.breakingHeight(swell.height(), swell.period());
        playerX = Life.NOBODY;
        life.enter(sandbanks.at(day), day, slot, getShore());
    }

    /**
     * Take a slot by its rank since day 0.
     * 
     * @param rank The rank.
     */
    void enter(int rank)
    {
        enter(rank / SLOTS, Slot.values()[rank % SLOTS]);
    }

    /**
     * Get the shore at the time of the slot.
     * 
     * @return The shore.
     */
    Shore getShore()
    {
        return Shore.at(time, height);
    }

    /**
     * Put the player at a place.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    void putPlayer(double x, double y)
    {
        playerX = x;
        playerY = y;
    }

    /**
     * Go on for a step, the clock of the tide as in a lull and the view on the middle of the beach.
     */
    void step()
    {
        time += STEP * Tuning.CALENDAR_COMPRESSION;
        life.follow(getShore());
        life.follow(time);
        life.update(STEP, getMiddle(), playerX, playerY);
    }

    /**
     * Go on for a while.
     * 
     * @param seconds The time, in seconds.
     */
    void play(double seconds)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            step();
        }
    }

    /**
     * Get the time.
     * 
     * @return The time, in seconds.
     */
    double getTime()
    {
        return time;
    }

    /**
     * Get the life.
     * 
     * @return The life.
     */
    Life getLife()
    {
        return life;
    }

    /**
     * Get the weather.
     * 
     * @return The weather.
     */
    Weather getWeather()
    {
        return weather;
    }

    /**
     * Get the beach of a day.
     * 
     * @param day The day.
     * @return The beach.
     */
    Beach getBeach(int day)
    {
        return sandbanks.at(day);
    }

    @Override
    public void close()
    {
        life.close();
    }
}
