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

import java.util.Optional;

/**
 * The meeting of a surfer on its line with the front of a broken wave.
 * 
 * @param wave The wave, at the place of the meeting.
 * @param delay The time until the meeting, in seconds.
 */
record PaddleMeeting(PaddleWave wave, double delay)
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
    static Optional<PaddleMeeting> find(PaddleWaves waves, Line line, double time, double last)
    {
        Optional<PaddleMeeting> found = Optional.empty();
        double delay = 0.0;
        while (found.isEmpty() && delay <= Tuning.PASS_LOOK_SECONDS)
        {
            final Optional<PaddleWave> next = line.next(waves, time, delay, last);
            double step = STEP_MAX;
            if (next.isPresent())
            {
                final PaddleWave wave = next.get();
                final double left = wave.arrival() - time - delay;
                final double closing = 1.0 + Math.max(0.0, line.out()) / wave.speed();
                if (left > REACHED)
                {
                    step = Math.min(STEP_MAX, Math.max(STEP_MIN, PART * left) / closing);
                }
                else if (left >= PASSED)
                {
                    found = Optional.of(new PaddleMeeting(wave, Math.max(0.0, delay + left / closing)));
                }
            }
            delay += step;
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
    record Line(double x, double y, double along, double out)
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
