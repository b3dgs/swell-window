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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;

/**
 * Test {@link FirstScene}.
 */
final class FirstSceneTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 0.5;
    /** Precision of the times, in seconds. */
    private static final double PRECISION = 1.0E-6;

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The scene. */
    private final FirstScene scene = create();

    /**
     * Create a scene.
     * 
     * @return The scene in its initial state.
     */
    private FirstScene create()
    {
        return new FirstScene(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, Game.createResources(), backend);
    }

    /**
     * Update the scene.
     * 
     * @param seconds The played time, in seconds.
     */
    private void play(double seconds)
    {
        for (double played = 0.0; played < seconds; played += STEP)
        {
            scene.update(STEP);
        }
    }

    /**
     * Present the frame of a scene.
     * 
     * @param drawn The scene.
     * @return The pixels of the frame, by rows from the top.
     */
    private int[] draw(FirstScene drawn)
    {
        backend.present(drawn.render());
        final int[] pixels = new int[Tuning.VIEW_WIDTH * Tuning.VIEW_HEIGHT];
        for (final RecordedCommand command : backend.getLastFrame())
        {
            final int[] source = backend.getPixels(command.getTexture());
            final int width = backend.getTextureWidth(command.getTexture());
            for (int index = 0; index < command.getSourceWidth() * command.getSourceHeight(); index++)
            {
                final int column = index % command.getSourceWidth();
                final int row = index / command.getSourceWidth();
                final int x = Math.round(command.getX()) + column;
                final int y = Math.round(command.getY()) + row;
                if (x >= 0 && x < Tuning.VIEW_WIDTH && y >= 0 && y < Tuning.VIEW_HEIGHT)
                {
                    final int argb = source[(command.getSourceY() + row) * width + command.getSourceX() + column];
                    if (argb >>> 24 != 0)
                    {
                        // the opacity does not matter to compare two frames
                        pixels[y * Tuning.VIEW_WIDTH + x] = argb | 0xFF000000;
                    }
                }
            }
        }
        return pixels;
    }

    /**
     * Release the scene.
     */
    @AfterEach
    void close()
    {
        scene.close();
    }

    /**
     * Test that the scene starts on its day and slot.
     */
    @Test
    void testStart()
    {
        assertEquals(0L, scene.getSteps());
        assertEquals(0.0, scene.getTime());
        assertEquals(Tuning.VIEW_DAY, scene.getDay());
        assertSame(Tuning.VIEW_SLOT, scene.getSlot());
        assertEquals(Calendar.time(Tuning.VIEW_DAY, Tuning.VIEW_SLOT), scene.getDate());
        assertEquals(Tide.level(scene.getDate()), scene.getTide());
    }

    /**
     * Test that each update advances the steps and the played time, and that the simulated time follows the waves: ten
     * times faster in a lull, as fast in a set.
     */
    @Test
    void testUpdate()
    {
        final WaveSets sets = WaveSets.of(Tuning.VIEW_SEED,
                                          new Weather(Tuning.VIEW_SEED),
                                          Tuning.VIEW_DAY,
                                          Tuning.VIEW_SLOT);
        final double start = Calendar.time(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        for (int step = 1; step <= 100; step++)
        {
            scene.update(STEP);

            assertEquals(step, scene.getSteps());
            assertEquals(step * STEP, scene.getTime());
            assertEquals(start + sets.sessionTime(step * STEP), scene.getDate(), PRECISION);
        }
        assertTrue(scene.getDate() - start > scene.getTime());
        assertTrue(scene.getDate() - start < scene.getTime() * Tuning.CALENDAR_COMPRESSION);
    }

    /**
     * Test that every pixel of the frame is drawn, and that a state is drawn the same each time and by any scene.
     */
    @Test
    void testRender()
    {
        final CommandBuffer frame = scene.render();
        assertTrue(frame.size() > 0);
        assertSame(frame, scene.render());

        final int[] pixels = draw(scene);
        assertTrue(Arrays.stream(pixels).allMatch(argb -> argb >>> 24 == 0xFF));
        assertArrayEquals(pixels, draw(scene));
        try (FirstScene other = create())
        {
            assertArrayEquals(pixels, draw(other));
        }
    }

    /**
     * Test that the waves are there from the first frame: a swell line, then a breaking wave within two seconds, and
     * that the frames differ, a state being always drawn the same.
     */
    @Test
    void testWaves()
    {
        assertTrue(scene.getSwellLines() > 0);
        final int[] first = draw(scene);

        play(2.0);
        assertTrue(scene.getBreaking() > 0);
        final int[] second = draw(scene);
        assertFalse(Arrays.equals(first, second));

        play(28.0);
        assertTrue(scene.getSwellLines() > 0);
        assertFalse(Arrays.equals(second, draw(scene)));
        assertArrayEquals(draw(scene), draw(scene));
    }

    /**
     * Test that the sea moves from a second to the next one in a lull, and on a flat day, without any wave.
     */
    @Test
    void testLivingSea()
    {
        final WaveSets sets = WaveSets.of(Tuning.VIEW_SEED,
                                          new Weather(Tuning.VIEW_SEED),
                                          Tuning.VIEW_DAY,
                                          Tuning.VIEW_SLOT);
        assertTrue(sets.between(0.0, 2.0).stream().noneMatch(Wave::isInSet));
        assertEquals(Tuning.CALENDAR_COMPRESSION, sets.sessionTime(1.0), PRECISION);
        final int[] lull = draw(scene);
        play(1.0);
        assertFalse(Arrays.equals(lull, draw(scene)));

        final int day = findFlatDay();
        try (FirstScene flat = new FirstScene(Tuning.VIEW_WIDTH,
                                              Tuning.VIEW_HEIGHT,
                                              Game.createResources(),
                                              backend,
                                              day,
                                              Slot.MORNING))
        {
            final int[] first = draw(flat);
            flat.update(1.0);
            assertEquals(day, flat.getDay());
            assertEquals(0, flat.getSwellLines() + flat.getBreaking());
            assertFalse(Arrays.equals(first, draw(flat)));
        }
    }

    /**
     * Find a day whose morning is flat.
     * 
     * @return The first one.
     */
    private static int findFlatDay()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        int day = 0;
        while (!weather.at(day, Slot.MORNING).isFlat())
        {
            day++;
        }
        return day;
    }

    /**
     * Test that the scene goes on from slot to slot, then to the dawn of the next day, that the tide moves the beach in
     * a slot, and that each slot starts with its waves in the water.
     */
    @Test
    void testSlots()
    {
        final List<Slot> slots = new ArrayList<>();
        final List<Integer> days = new ArrayList<>();
        for (int slot = 0; slot < 4; slot++)
        {
            final double tide = scene.getTide();
            final Slot current = scene.getSlot();
            double last = tide;
            while (scene.getSlot() == current)
            {
                last = scene.getTide();
                scene.update(4.0 * STEP);
            }
            assertTrue(Math.abs(last - tide) > 0.1);
            assertEquals(Calendar.time(scene.getDay(), scene.getSlot()), scene.getDate(), PRECISION);
            assertTrue(scene.getSwellLines() > 0);
            slots.add(scene.getSlot());
            days.add(Integer.valueOf(scene.getDay() - Tuning.VIEW_DAY));
        }

        assertEquals(List.of(Slot.MORNING, Slot.AFTERNOON, Slot.EVENING, Slot.DAWN), slots);
        assertEquals(List.of(0, 0, 0, 1), days);
    }
}
