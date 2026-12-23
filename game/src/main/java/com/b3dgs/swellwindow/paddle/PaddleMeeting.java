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
package com.b3dgs.swellwindow.paddle;

import java.util.Optional;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * The meeting of a surfer on its line with the front of a broken wave.
 * 
 * @param wave The wave, at the place of the meeting.
 * @param delay The time until the meeting, in seconds.
 */
public record PaddleMeeting(PaddleWave wave, double delay)
{
    /** Time from which the front is there, in seconds: far under a step. */
    private static final double REACHED = 0.002;
    /** Longest time since a front passed the surfer for a meeting, in seconds. More: it passed before it broke. */
    private static final double PASSED = -0.05;
    /** Part of the time to the front looked over at once, so that the search does not go past it. */
    private static final double PART = 0.7;
    /** Shortest way of the front looked over at once, in seconds. */
    private static final double STEP_MIN = 0.02;
    /** Longest time looked over at once, in seconds, for the shape of the foam along the line. */
    private static final double STEP_MAX = 0.1;

    /**
     * Find the first meeting, looking along the line.
     * 
     * @param waves The waves.
     * @param line The line of the surfer.
     * @param time The present time, in seconds as played.
     * @param last The crossing of the last wave met, which does not count, nor do those before it.
     * @return The meeting, empty if there is none within {@link Tuning#PASS_LOOK_SECONDS}.
     */
    public static Optional<PaddleMeeting> find(PaddleWaves waves, Line line, double time, double last)
    {
        Optional<PaddleMeeting> found = Optional.empty();
        Optional<PaddleWave> before = Optional.empty();
        double delay = 0.0;
        double step = 0.0;
        while (found.isEmpty() && delay <= Tuning.PASS_LOOK_SECONDS)
        {
            final Optional<PaddleWave> next = line.next(waves, time, delay, last);
            final double lastStep = step;
            step = STEP_MAX;
            if (next.isPresent())
            {
                final PaddleWave wave = next.get();
                final double left = wave.arrival() - time - delay;
                if (left > REACHED)
                {
                    step = Math.min(STEP_MAX, Math.max(STEP_MIN, PART * left) / closing(line, wave));
                }
                else if (left >= PASSED)
                {
                    found = Optional.of(meet(line, wave, delay, left));
                }
                else if (before.filter(wave::isSame).isEmpty())
                {
                    // the foam begins between the place before and this one, and its front may be in between too
                    found = enter(waves, line, time, wave, delay - lastStep, delay);
                }
            }
            before = next;
            delay += step;
        }
        return found;
    }

    /**
     * Get how much faster a surfer meets a wave than if it stayed.
     * 
     * @param line The line of the surfer.
     * @param wave The wave.
     * @return The factor, 1 for a surfer that does not go toward the ocean.
     */
    private static double closing(Line line, PaddleWave wave)
    {
        return 1.0 + Math.max(0.0, line.out()) / wave.speed();
    }

    /**
     * Get the meeting with a front close to a surfer.
     * 
     * @param line The line of the surfer.
     * @param wave The wave, at the place of the surfer after some time.
     * @param delay This time, in seconds.
     * @param left The time the front still takes to this place, in seconds, negative if it passed it.
     * @return The meeting.
     */
    private static PaddleMeeting meet(Line line, PaddleWave wave, double delay, double left)
    {
        return new PaddleMeeting(wave, Math.max(0.0, delay + left / closing(line, wave)));
    }

    /**
     * Find the meeting with a wave between a place where it is not broken and one its front has passed.
     * 
     * @param waves The waves.
     * @param line The line of the surfer.
     * @param time The present time, in seconds as played.
     * @param wave The wave.
     * @param from The time to the place where it is not broken, in seconds.
     * @param to The time to the place its front has passed, in seconds.
     * @return The meeting, empty if the front passes before the wave is broken.
     */
    private static Optional<PaddleMeeting> enter(PaddleWaves waves,
                                                 Line line,
                                                 double time,
                                                 PaddleWave wave,
                                                 double from,
                                                 double to)
    {
        Optional<PaddleMeeting> found = Optional.empty();
        double low = from;
        double high = to;
        while (found.isEmpty() && high - low > REACHED)
        {
            final double middle = (low + high) / 2.0;
            final Optional<PaddleWave> there = line.next(waves, time, middle, Double.NEGATIVE_INFINITY)
                                                   .filter(wave::isSame);
            final double left = there.map(PaddleWave::arrival).orElse(Double.POSITIVE_INFINITY) - time - middle;
            if (left < PASSED)
            {
                high = middle;
            }
            else if (left > REACHED)
            {
                low = middle;
            }
            else
            {
                found = Optional.of(meet(line, there.orElseThrow(), middle, left));
            }
        }
        return found;
    }

    /**
     * A surfer that keeps its velocity.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param along The speed alongshore, in meters per second.
     * @param out The speed toward the ocean, in meters per second.
     */
    public record Line(double x, double y, double along, double out)
    {
        /**
         * Get the next wave at the place of the surfer after some time.
         * 
         * @param waves The waves.
         * @param time The present time, in seconds as played, after which the wave comes.
         * @param delay The time of the line, in seconds.
         * @param last The crossing of the last wave met, which does not count, nor do those before it.
         * @return The wave, empty if none.
         */
        private Optional<PaddleWave> next(PaddleWaves waves, double time, double delay, double last)
        {
            final double placeX = x + along * delay;
            final double placeY = y + out * delay;
            Optional<PaddleWave> wave = waves.next(placeX, placeY, time);
            while (wave.isPresent() && wave.get().crossing() <= last)
            {
                wave = waves.next(placeX, placeY, wave.get().arrival());
            }
            return wave;
        }
    }
}
