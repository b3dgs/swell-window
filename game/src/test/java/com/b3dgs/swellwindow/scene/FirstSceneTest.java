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
package com.b3dgs.swellwindow.scene;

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

import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.Viewport;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link FirstScene}.
 */
final class FirstSceneTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 0.5;
    /** Precision of the times, in seconds. */
    private static final double PRECISION = 1.0E-6;
    /** A day whose tide goes well up or down in every slot. */
    private static final int TIDE_DAY = 80;

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The input of the player. */
    private final InputState input = Controls.create(Game.createResources());
    /** The scene. */
    private final FirstScene scene = create();

    /**
     * Create a scene.
     * 
     * @return The scene in its initial state.
     */
    private FirstScene create()
    {
        return new FirstScene(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, Game.createResources(), backend, input);
    }

    /**
     * Create a scene on the day with a light wind and waves that can all be dived.
     * 
     * @param state The input of its player.
     * @return The scene in its initial state.
     */
    private FirstScene createCalm(InputState state)
    {
        return new FirstScene(Tuning.VIEW_WIDTH,
                              Tuning.VIEW_HEIGHT,
                              Game.createResources(),
                              backend,
                              state,
                              PaddleRobot.CALM_DAY,
                              PaddleRobot.CALM_SLOT);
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
            final Viewport viewport = command.getViewport();
            // the zoom of the view at rest is a whole number
            final int zoom = Math.round(viewport.zoom());
            final int drawnWidth = command.getSourceWidth() * zoom;
            final int left = viewport.x() + Math.round(command.getX() * zoom);
            final int top = viewport.y() + Math.round(command.getY() * zoom);
            for (int index = 0; index < drawnWidth * command.getSourceHeight() * zoom; index++)
            {
                final int column = index % drawnWidth / zoom;
                final int row = index / drawnWidth / zoom;
                final int x = left + index % drawnWidth;
                final int y = top + index / drawnWidth;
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
                                          PaddleRobot.CALM_DAY,
                                          PaddleRobot.CALM_SLOT);
        assertTrue(sets.between(0.0, 2.0).stream().allMatch(wave -> wave.set() == Wave.LULL));
        assertEquals(Tuning.CALENDAR_COMPRESSION, sets.sessionTime(1.0), PRECISION);
        try (FirstScene calm = createCalm(input))
        {
            final int[] lull = draw(calm);
            calm.update(1.0);
            assertFalse(Arrays.equals(lull, draw(calm)));
        }

        final int day = findFlatDay();
        try (FirstScene flat = new FirstScene(Tuning.VIEW_WIDTH,
                                              Tuning.VIEW_HEIGHT,
                                              Game.createResources(),
                                              backend,
                                              input,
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
        try (FirstScene dawn = new FirstScene(Tuning.VIEW_WIDTH,
                                              Tuning.VIEW_HEIGHT,
                                              Game.createResources(),
                                              backend,
                                              input,
                                              TIDE_DAY,
                                              Slot.DAWN))
        {
            for (int slot = 0; slot < 4; slot++)
            {
                final double tide = dawn.getTide();
                final Slot current = dawn.getSlot();
                double last = tide;
                while (dawn.getSlot() == current)
                {
                    last = dawn.getTide();
                    dawn.update(4.0 * STEP);
                }
                assertTrue(Math.abs(last - tide) > 0.1);
                assertEquals(Calendar.time(dawn.getDay(), dawn.getSlot()), dawn.getDate(), PRECISION);
                assertTrue(dawn.getSwellLines() > 0);
                slots.add(dawn.getSlot());
                days.add(Integer.valueOf(dawn.getDay() - TIDE_DAY));
            }
        }

        assertEquals(List.of(Slot.MORNING, Slot.AFTERNOON, Slot.EVENING, Slot.DAWN), slots);
        assertEquals(List.of(0, 0, 0, 1), days);
    }

    /**
     * Play recorded moves.
     * 
     * @param played The scene.
     * @param state The input of its player.
     * @return The player and the view after each step.
     */
    private static List<List<Object>> replay(FirstScene played, InputState state)
    {
        final double[][] moves =
        {
            {0.0, 0.0, 2.5}, {1.0, 0.0, 3.0}, {0.2, 1.0, 5.0}, {0.0, 0.0, 1.0}, {-0.5, 1.0, 1.0}, {0.0, -1.0, 9.0}
        };
        final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
        final List<List<Object>> steps = new ArrayList<>();
        for (final double[] move : moves)
        {
            actions.setValue(Controls.MOVE_X, move[0]);
            actions.setValue(Controls.MOVE_Y, move[1]);
            for (int step = 0; step < move[2] * Game.RATE; step++)
            {
                state.advance(actions);
                played.update(1.0 / Game.RATE);
                final Surfer surfer = played.getSurfer();
                steps.add(List.of(surfer.getState(),
                                  Double.valueOf(surfer.getX()),
                                  Double.valueOf(surfer.getY()),
                                  surfer.getFacing(),
                                  Double.valueOf(played.getViewX()),
                                  Double.valueOf(played.getViewY()),
                                  Double.valueOf(played.getZoom())));
            }
        }
        return steps;
    }

    /**
     * Test that the player starts on the dry sand where a session starts and in the middle of the view, and stands there without
     * input while the scene goes on.
     */
    @Test
    void testPlayerStart()
    {
        final Surfer surfer = scene.getSurfer();
        final double x = surfer.getX();
        final double y = surfer.getY();
        assertEquals(SeaTuning.SEA_START, x);
        assertEquals(x, scene.getViewX(), PRECISION);
        assertTrue(y < 0.0 && y > Tuning.VIEW_DUNE_FOOT + Tuning.VIEW_DUNE_WANDER);
        final int[] first = draw(scene);

        play(3.0);

        assertSame(SurferState.STANDING, surfer.getState());
        assertEquals(x, surfer.getX());
        assertEquals(y, surfer.getY());
        assertEquals(x, scene.getViewX(), PRECISION);
        assertFalse(Arrays.equals(first, draw(scene)));
    }

    /**
     * Test that recorded actions bring the player in the sea and back through every state in order, the view with it,
     * and that they give the same player and the same view again.
     */
    @Test
    void testReplay()
    {
        final InputState other = Controls.create(Game.createResources());
        try (FirstScene calm = createCalm(input); FirstScene again = createCalm(other))
        {
            assertEquals(assertReplay(calm), replay(again, other));
        }
    }

    /**
     * Assert that recorded actions bring the player in the sea and back through every state in order, the view with it.
     * 
     * @param played The scene, moved by the input.
     * @return The player and the view after each step.
     */
    private List<List<Object>> assertReplay(FirstScene played)
    {
        final double start = played.getSurfer().getX();
        final List<List<Object>> steps = replay(played, input);

        assertEquals(List.of(SurferState.STANDING,
                             SurferState.WALKING,
                             SurferState.ENTERING,
                             SurferState.PADDLING,
                             SurferState.FLOATING,
                             SurferState.EXITING),
                     steps.stream().map(step -> step.get(0)).distinct().toList());
        assertSame(SurferState.WALKING, played.getSurfer().getState());
        assertTrue(played.getSurfer().getX() > start + 100.0);
        assertTrue(played.getViewX() > start + 50.0);
        assertEquals(1.0, played.getZoom());
        final int zoom = steps.get(0).size() - 1;
        assertTrue(steps.stream()
                        .filter(step -> step.get(0) == SurferState.FLOATING)
                        .allMatch(step -> step.get(zoom).equals(Double.valueOf(Tuning.VIEW_WATER_ZOOM))));
        return steps;
    }

    /**
     * Test that the player stays at its place when the day changes.
     */
    @Test
    void testPlayerNextDay()
    {
        final double x = scene.getSurfer().getX();
        while (scene.getDay() == Tuning.VIEW_DAY)
        {
            scene.update(4.0 * STEP);
        }

        assertTrue(Math.abs(scene.getSurfer().getX() - x) < Tuning.VIEW_WIDTH / (double) Tuning.VIEW_SCALE);
        assertTrue(scene.getSwellLines() > 0);
    }

    /**
     * Test that in the water every pixel is drawn, on the whole way between two places of the view, and that the waves
     * counted are those in view.
     */
    @Test
    void testInWater()
    {
        try (FirstScene calm = createCalm(input))
        {
            final int lines = calm.getSwellLines();
            assertTrue(lines > 0);
            input.press(Key.UP);
            while (calm.getZoom() < Tuning.VIEW_WATER_ZOOM)
            {
                input.advance();
                calm.update(1.0 / Game.RATE);
            }
            for (int step = 0; step < 5; step++)
            {
                input.advance();
                calm.update(1.0 / Game.RATE);
                assertTrue(Arrays.stream(draw(calm)).allMatch(argb -> argb >>> 24 == 0xFF));
            }
            for (int step = 0; step < 60 * Game.RATE; step++)
            {
                calm.update(1.0 / Game.RATE);
            }
            assertTrue(Arrays.stream(draw(calm)).allMatch(argb -> argb >>> 24 == 0xFF));
            final double half = Tuning.VIEW_HEIGHT / 2.0 / Tuning.VIEW_SCALE / Tuning.VIEW_WATER_ZOOM;
            assertTrue(calm.getViewY() + half <= SeaTuning.SEA_OUT);
            assertTrue(calm.getViewY() - half >= -Tuning.VIEW_LAND);
        }
    }

    /**
     * Test that the interface is drawn over the world at the size of the frame, on the sand and in the water.
     */
    @Test
    void testOverlay()
    {
        final int probe = backend.create(1, 1, new int[] {0xFFFF00FF});
        scene.setOverlay(commands -> commands.add(probe, 0, 0, 1, 1).position(4.0F, 6.0F).scale(64.0F, 8.0F).layer(2));
        assertProbe(probe, 1.0F);

        input.press(Key.UP);
        input.advance();
        for (int step = 0; step < 8 * Game.RATE; step++)
        {
            scene.update(1.0 / Game.RATE);
        }
        assertProbe(probe, (float) Tuning.VIEW_WATER_ZOOM);

        scene.setOverlay(Overlay.NONE);
        backend.present(scene.render());
        assertTrue(backend.getLastFrame().stream().noneMatch(command -> command.getTexture() == probe));
    }

    /**
     * Assert that a probe is the last drawing of the frame, over the world and at its own size.
     * 
     * @param probe The texture of the probe.
     * @param zoom The zoom of the world.
     */
    private void assertProbe(int probe, float zoom)
    {
        backend.present(scene.render());
        final List<RecordedCommand> commands = backend.getLastFrame();
        final RecordedCommand last = commands.get(commands.size() - 1);
        assertEquals(probe, last.getTexture());
        assertEquals(new Viewport(0, 0, Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT), last.getViewport());
        assertEquals(4.0F, last.getX());
        assertEquals(6.0F, last.getY());
        assertEquals(64.0F, last.getScaleX());
        assertEquals(zoom, commands.get(0).getViewport().zoom());
    }

    /**
     * Test that every pixel is drawn at both ends of the beach, where the view stops.
     */
    @Test
    void testEnds()
    {
        for (final int side : new int[] {Key.LEFT, Key.RIGHT})
        {
            input.press(side);
            input.advance();
            play(140.0);
            assertTrue(Arrays.stream(draw(scene)).allMatch(argb -> argb >>> 24 == 0xFF));
            input.release(side);
        }
        final double half = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE;
        assertEquals(Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH - half, scene.getViewX(), PRECISION);
    }
}
