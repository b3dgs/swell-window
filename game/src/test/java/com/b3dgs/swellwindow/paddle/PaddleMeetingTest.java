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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * Test {@link PaddleMeeting}.
 */
public final class PaddleMeetingTest
{
    /** Precision of the times, in seconds. */
    private static final double PRECISION = 0.005;
    /** Speed of the fronts, in meters per second. */
    private static final double SPEED = 5.0;
    /** Place of the surfer, in meters. */
    private static final double PLACE = 50.0;
    /** No wave met before. */
    private static final double NEVER = Double.NEGATIVE_INFINITY;

    /**
     * A wave of a test, straight and of an even speed.
     * 
     * @param crossing The time it crosses the outer line, in seconds.
     * @param height Its height, in meters.
     * @param speed Its speed, in meters per second.
     * @param breaks The distance of its break from the shoreline, in meters.
     * @param ends The distance of the end of its foam, in meters.
     */
    public record Front(double crossing, double height, double speed, double breaks, double ends)
    {
        /** Period of the waves, in seconds. */
        static final double PERIOD = 11.0;

        /**
         * Create a wave broken everywhere that reaches a place at a time.
         * 
         * @param arrival The time, in seconds.
         * @param place The place, in meters from the shoreline.
         * @param height Its height, in meters.
         * @return The wave.
         */
        public static Front at(double arrival, double place, double height)
        {
            return new Front(arrival - (Tuning.BEACH_OUTER_LINE - place) / SPEED,
                             height,
                             SPEED,
                             Tuning.BEACH_OUTER_LINE,
                             0.0);
        }

        /**
         * Get the wave at a place.
         * 
         * @param y The place, in meters from the shoreline.
         * @return The wave there.
         */
        private PaddleWave meet(double y)
        {
            return new PaddleWave(crossing, crossing + (Tuning.BEACH_OUTER_LINE - y) / speed, height, PERIOD, speed);
        }
    }

    /**
     * The waves of a test.
     * 
     * @param fronts The waves, by growing time.
     */
    public record Fronts(List<Front> fronts) implements PaddleWaves
    {
        /**
         * Create the waves of a test.
         * 
         * @param fronts The waves, by growing time.
         * @return The waves.
         */
        public static Fronts of(Front... fronts)
        {
            return new Fronts(List.of(fronts));
        }

        @Override
        public Optional<PaddleWave> next(double x, double y, double played)
        {
            return fronts.stream()
                         .filter(front -> y > front.ends() && y <= front.breaks())
                         .map(front -> front.meet(y))
                         .filter(wave -> wave.arrival() > played)
                         .findFirst();
        }
    }

    /**
     * Find a meeting.
     * 
     * @param waves The waves.
     * @param out The speed of the surfer toward the ocean, in meters per second.
     * @param last The crossing of the last wave met.
     * @return The meeting.
     */
    private static Optional<PaddleMeeting> find(PaddleWaves waves, double out, double last)
    {
        return PaddleMeeting.find(waves, new PaddleMeeting.Line(100.0, PLACE, 0.0, out), 0.0, last);
    }

    /**
     * Test the time to the front for a surfer that stays, goes to it, and goes before it.
     */
    @Test
    void testDelay()
    {
        final PaddleWaves waves = Fronts.of(Front.at(1.2, PLACE, 1.0));
        assertEquals(1.2, find(waves, 0.0, NEVER).orElseThrow().delay(), PRECISION);
        assertEquals(1.2 * SPEED / (SPEED + 20.0), find(waves, 20.0, NEVER).orElseThrow().delay(), PRECISION);
        assertEquals(1.2 * SPEED / (SPEED - 1.0), find(waves, -1.0, NEVER).orElseThrow().delay(), PRECISION);
        assertTrue(find(waves, -SPEED, NEVER).isEmpty());
        assertTrue(find(waves, -20.0, NEVER).isEmpty());
        assertTrue(find(PaddleWaves.NONE, 20.0, NEVER).isEmpty());
        assertTrue(find(Fronts.of(Front.at(Tuning.PASS_LOOK_SECONDS + 1.0, PLACE, 1.0)), 0.0, NEVER).isEmpty());
    }

    /**
     * Test that the last wave met does not count, nor those before it.
     */
    @Test
    void testLast()
    {
        final Front first = Front.at(0.4, PLACE, 1.0);
        final Front second = Front.at(1.1, PLACE, 1.0);
        final Front third = Front.at(2.0, PLACE, 1.0);
        final PaddleWaves waves = Fronts.of(first, second, third);
        assertEquals(first.crossing(), find(waves, 0.0, NEVER).orElseThrow().wave().crossing());
        assertEquals(2.0, find(waves, 0.0, second.crossing()).orElseThrow().delay(), PRECISION);
        assertTrue(find(waves, 0.0, third.crossing()).isEmpty());
    }

    /**
     * Test that a wave counts where the surfer meets it: broken there though it is not where the surfer is, and not
     * when it passes before it breaks.
     */
    @Test
    void testFoam()
    {
        final double crossing = Front.at(1.5, PLACE, 1.0).crossing();
        final double inside = PLACE + 5.0;
        final PaddleWaves reformed = Fronts.of(new Front(crossing, 1.0, SPEED, 200.0, inside));
        assertTrue(find(reformed, 0.0, NEVER).isEmpty());
        assertEquals(1.5 * SPEED / (SPEED + 20.0), find(reformed, 20.0, NEVER).orElseThrow().delay(), PRECISION);

        final PaddleWaves late = Fronts.of(new Front(crossing, 1.0, SPEED, inside, 0.0));
        assertEquals(1.5, find(late, 0.0, NEVER).orElseThrow().delay(), PRECISION);
        assertTrue(find(late, 20.0, NEVER).isEmpty());

        // it goes under the surfer, that then comes to where the wave is broken
        final Front ahead = new Front(Front.at(0.1, PLACE, 1.0).crossing(), 1.0, SPEED, PLACE - 6.0, 0.0);
        assertTrue(find(Fronts.of(ahead), -4.0, NEVER).isEmpty());
    }

    /**
     * Test that a wave met just where its foam ends is found from any place of the line, so that its gauge never goes
     * away and back.
     */
    @Test
    void testEndOfFoam()
    {
        final double out = 20.0;
        for (final double inside : new double[] {0.02, 0.3, 1.0, 1.9})
        {
            for (int start = 0; start < 60; start++)
            {
                // the same meeting, from a place a step farther each time
                final double delay = 1.2 + start * 0.007;
                final double place = PLACE + out * delay;
                final Front whole = Front.at(delay, place, 1.0);
                final PaddleWaves waves = Fronts.of(new Front(whole.crossing(), 1.0, SPEED, 400.0, place - inside));
                assertEquals(delay, find(waves, out, NEVER).orElseThrow().delay(), PRECISION, "inside " + inside);

                final PaddleWaves before = Fronts.of(new Front(whole.crossing(), 1.0, SPEED, 400.0, place + 0.5));
                assertTrue(find(before, out, NEVER).isEmpty());
            }
        }
    }
}
