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
                    pixels[y * Tuning.VIEW_WIDTH + x] = source[(command.getSourceY() + row) * width
                                                               + command.getSourceX()
                                                               + column];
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
     * Test that each update advances the steps and the played time, and ten times faster the simulated one.
     */
    @Test
    void testUpdate()
    {
        scene.update(STEP);
        scene.update(STEP);

        assertEquals(2L, scene.getSteps());
        assertEquals(2 * STEP, scene.getTime());
        assertEquals(Calendar.time(Tuning.VIEW_DAY, Tuning.VIEW_SLOT) + 2 * STEP * Tuning.CALENDAR_COMPRESSION,
                     scene.getDate(),
                     PRECISION);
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
     * Test that the tide changes the frame.
     */
    @Test
    void testRenderFollowsTide()
    {
        final int[] first = draw(scene);
        final double tide = scene.getTide();

        play(300.0);

        assertTrue(Math.abs(scene.getTide() - tide) > 0.5);
        assertFalse(Arrays.equals(first, draw(scene)));
    }

    /**
     * Test that the scene goes on from slot to slot, then to the dawn of the next day.
     */
    @Test
    void testSlots()
    {
        final double session = Tuning.CALENDAR_SESSION_HOURS * Calendar.SECONDS_PER_HOUR / Tuning.CALENDAR_COMPRESSION;
        final List<Slot> slots = new ArrayList<>();
        final List<Integer> days = new ArrayList<>();
        for (int slot = 0; slot < 4; slot++)
        {
            play(session);
            slots.add(scene.getSlot());
            days.add(Integer.valueOf(scene.getDay() - Tuning.VIEW_DAY));
            assertEquals(Calendar.time(scene.getDay(), scene.getSlot()), scene.getDate(), PRECISION);
        }

        assertEquals(List.of(Slot.AFTERNOON, Slot.EVENING, Slot.DAWN, Slot.MORNING), slots);
        assertEquals(List.of(0, 0, 1, 1), days);
    }

    /**
     * Test that a step longer than several slots crosses them all.
     */
    @Test
    void testLongStep()
    {
        final double session = Tuning.CALENDAR_SESSION_HOURS * Calendar.SECONDS_PER_HOUR / Tuning.CALENDAR_COMPRESSION;

        scene.update(3.0 * session + 1.0);

        assertEquals(Tuning.VIEW_DAY + 1, scene.getDay());
        assertSame(Slot.DAWN, scene.getSlot());
        assertEquals(Calendar.time(Tuning.VIEW_DAY + 1, Slot.DAWN) + Tuning.CALENDAR_COMPRESSION,
                     scene.getDate(),
                     PRECISION);
    }
}
