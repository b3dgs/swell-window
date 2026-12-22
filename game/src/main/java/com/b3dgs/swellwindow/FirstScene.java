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
package com.b3dgs.swellwindow;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The first scene: the beach of a day seen from above, from the day and the slot of {@link Tuning#VIEW_DAY} and
 * {@link Tuning#VIEW_SLOT}. The tide moves {@link Tuning#CALENDAR_COMPRESSION} times faster than the clock; the scene
 * goes on from slot to slot, then to the dawn of the next day with the beach of that day. Its state changes only in
 * {@link #update(double)}, at the fixed rate of {@link Game#RATE}, and {@link #render()} reads it. To create, use and
 * close on the thread that runs the game, once its renderer is attached.
 */
public final class FirstScene implements AutoCloseable
{
    /** Drawing commands expected in a frame: the chunks of the beach. */
    private static final int COMMAND_CAPACITY = 64;

    /** The weather of the game. */
    private final Weather weather = new Weather(Tuning.VIEW_SEED);
    /** The beach of each day. */
    private final Sandbanks sandbanks = new Sandbanks(weather,
                                                      Tuning.VIEW_SEED,
                                                      Tuning.BEACH_UNITS,
                                                      Tuning.BEACH_FACE_SLOPE);
    /** The frame, filled again at each rendering. */
    private final CommandBuffer frame;
    /** The beach drawn. */
    private final BeachMap map;
    /** Number of update steps since the start. */
    private long steps;
    /** Played time since the start, in seconds. */
    private double time;
    /** The day, from 0. */
    private int day = Tuning.VIEW_DAY;
    /** The slot. */
    private Slot slot = Tuning.VIEW_SLOT;
    /** Simulated time since the start of the slot, in seconds. */
    private double elapsed;
    /** The breaking height of the slot, in meters. */
    private double breakingHeight;
    /** The shore drawn. */
    private Shore shore;

    /**
     * Create the scene in its initial state, its beach ready to draw.
     * 
     * @param width The logical width of the frame, in pixels.
     * @param height The logical height of the frame, in pixels.
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     */
    public FirstScene(int width, int height, Resources resources, TextureStore textures)
    {
        super();
        frame = new CommandBuffer(width, height, COMMAND_CAPACITY);
        map = new BeachMap(resources, textures, width, height, Tuning.VIEW_SEED);
        enterSlot();
    }

    /**
     * Advance the state by one fixed step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        steps++;
        time += stepSeconds;
        elapsed += stepSeconds * Tuning.CALENDAR_COMPRESSION;
        if (elapsed >= slot.getDuration())
        {
            while (elapsed >= slot.getDuration())
            {
                elapsed -= slot.getDuration();
                nextSlot();
            }
            enterSlot();
        }
        else
        {
            final Shore current = Shore.at(getDate(), breakingHeight);
            if (current.isAway(shore))
            {
                show(current);
            }
        }
    }

    /**
     * Go to the next slot, the dawn of the next day after the evening.
     */
    private void nextSlot()
    {
        final Slot[] slots = Slot.values();
        final int next = slot.ordinal() + 1;
        if (next == slots.length)
        {
            day++;
        }
        slot = slots[next % slots.length];
    }

    /**
     * Take the waves of the slot, and show the beach of its day.
     */
    private void enterSlot()
    {
        final Swell swell = weather.at(day, slot).primary();
        breakingHeight = WaveMath.breakingHeight(swell.height(), swell.period());
        show(Shore.at(getDate(), breakingHeight));
    }

    /**
     * Show the beach of the day.
     * 
     * @param current The shore.
     */
    private void show(Shore current)
    {
        shore = current;
        map.show(sandbanks.at(day), current);
    }

    /**
     * Fill the frame with the current state.
     * 
     * @return The frame to present.
     */
    public CommandBuffer render()
    {
        frame.clear();
        map.render(frame);
        return frame;
    }

    /**
     * Release the textures of the scene, which must not be used any more.
     */
    @Override
    public void close()
    {
        map.close();
    }

    /**
     * Get the number of update steps since the start.
     * 
     * @return The number of steps.
     */
    public long getSteps()
    {
        return steps;
    }

    /**
     * Get the played time since the start.
     * 
     * @return The time, in seconds.
     */
    public double getTime()
    {
        return time;
    }

    /**
     * Get the day shown.
     * 
     * @return The day index, from 0.
     */
    public int getDay()
    {
        return day;
    }

    /**
     * Get the slot shown.
     * 
     * @return The slot.
     */
    public Slot getSlot()
    {
        return slot;
    }

    /**
     * Get the simulated time.
     * 
     * @return The time of the {@link Calendar}, in seconds.
     */
    public double getDate()
    {
        return Calendar.time(day, slot) + elapsed;
    }

    /**
     * Get the level of the tide.
     * 
     * @return The level relative to mean sea level, in meters.
     */
    public double getTide()
    {
        return Tide.level(getDate());
    }
}
