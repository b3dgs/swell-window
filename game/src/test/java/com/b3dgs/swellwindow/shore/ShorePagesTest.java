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
package com.b3dgs.swellwindow.shore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SceneFrame;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test when {@link ShorePages} paints the beach: little for the first picture, then a part a step, and never while the
 * view moves over it. The work is counted, not timed.
 */
final class ShorePagesTest
{
    /** Left of the view, in pixels. */
    private static final int LEFT = 1284;
    /** The parts of the beach in the view without zoom. */
    private static final int PARTS = 11;
    /** The steps that paint the parts in the view, then the one on each side. */
    private static final int STEPS = 2 * (PARTS + 2);
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** What counts the textures. */
    private final PageCounter counter = new PageCounter(backend);
    /** The map. */
    private final BeachMap map = create();
    /** The part of the beach in view. */
    private final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);
    /** The beach of a game, well formed. */
    private final Beach beach = createBeach();

    /**
     * Create the beach.
     * 
     * @return The beach.
     */
    private static Beach createBeach()
    {
        return new Sandbanks(new Weather(11L), 11L, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE).at(80);
    }

    /**
     * Create a map that counts its textures.
     * 
     * @return The map.
     */
    private BeachMap create()
    {
        final Resources resources = Game.createResources();
        return new BeachMap(resources,
                            counter,
                            new ImageCache(resources, counter),
                            Tuning.VIEW_WIDTH,
                            Tuning.VIEW_HEIGHT,
                            1L);
    }

    /**
     * Look at the middle of the beach, without zoom.
     */
    @BeforeEach
    void look()
    {
        window.look((double) LEFT, 0.0, 1.0);
        map.show(beach, new Shore(0.3, 0.3, 0.5));
        counter.reset();
    }

    /**
     * Release the map.
     */
    @AfterEach
    void close()
    {
        map.close();
    }

    /**
     * Draw the map.
     */
    private void draw()
    {
        BeachPicture.capture(backend, map, window);
    }

    /**
     * Test that the first picture paints the parts in the view only, and a small part of their frames, then that every
     * other step ends a part, one more on each side of the view at last, and nothing once all is done.
     */
    @Test
    void testStart()
    {
        draw();
        assertEquals(PARTS, counter.getPages());
        final long first = counter.getPixels();

        counter.reset();
        for (int step = 1; step <= STEPS; step++)
        {
            map.update(STEP);
            assertEquals(step / 2, counter.getPages(), "step " + step);
            draw();
            assertEquals(step / 2, counter.getPages(), "picture " + step);
        }
        assertTrue(first < counter.getPixels() / 2L, "at once " + first + " and after " + counter.getPixels());

        counter.reset();
        for (int step = 0; step < 2 * Game.RATE; step++)
        {
            map.update(STEP);
            draw();
        }
        assertEquals(0, counter.getPages());
    }

    /**
     * Test that a change of beach is painted at once, as little as the first one, and that what was painted is
     * released.
     */
    @Test
    void testOtherBeach()
    {
        draw();
        final long first = counter.getPixels();
        for (int step = 0; step < STEPS; step++)
        {
            map.update(STEP);
        }
        final int kept = counter.getAlive();
        counter.reset();

        map.show(beach, new Shore(0.3, 0.3, 0.9));
        draw();
        assertEquals(PARTS, counter.getPages());
        assertTrue(counter.getPixels() < 2L * first);
        for (int step = 0; step < STEPS; step++)
        {
            map.update(STEP);
            draw();
        }
        assertEquals(kept, counter.getAlive());
        map.close();
        assertEquals(0, counter.getAlive());
    }

    /**
     * Test that a tide that moves a little paints a part a step, and never in a picture.
     */
    @Test
    void testTide()
    {
        draw();
        for (int step = 0; step < STEPS; step++)
        {
            map.update(STEP);
        }
        map.show(beach, new Shore(0.3 + Tuning.VIEW_TIDE_STEP, 0.3 + Tuning.VIEW_TIDE_STEP, 0.5));
        counter.reset();
        for (int step = 1; step <= PARTS + 2; step++)
        {
            map.update(STEP);
            assertEquals(step, counter.getPages());
            draw();
            assertEquals(step, counter.getPages());
        }
        counter.reset();
        map.update(STEP);
        assertEquals(0, counter.getPages());
    }

    /**
     * Test that a first drawing the picture leaves behind before its turn is replaced at once: after a long step, the
     * sea has moved.
     */
    @Test
    void testLate()
    {
        draw();
        counter.reset();
        map.update(0.5);
        draw();
        assertEquals(PARTS, counter.getPages());
        counter.reset();
        for (int step = 0; step < STEPS; step++)
        {
            map.update(STEP);
        }
        draw();
        assertEquals(2, counter.getPages());
    }

    /**
     * Test that the view of a player that runs along the beach as fast as it can, one way then the other, never gets to
     * a part that is not ready: no picture paints anything but the first one, and one part when it runs at once, before
     * the steps have done the parts beside the view.
     */
    @Test
    void testWalk()
    {
        final InputState input = Controls.create(Game.createResources());
        try (FirstScene scene = new FirstScene(Tuning.VIEW_WIDTH,
                                               Tuning.VIEW_HEIGHT,
                                               Game.createResources(),
                                               counter,
                                               input))
        {
            SceneFrame.present(backend, scene);
            final CommandBuffer frame = SceneFrame.create();
            final double start = scene.getViewX();
            double farthest = start;
            double nearest = start;
            int early = 0;
            int late = 0;
            int rank = 0;
            final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
            for (final double way : new double[] {1.0, -1.0})
            {
                actions.setValue(Controls.MOVE_X, way);
                for (int step = 0; step < 14 * Game.RATE; step++)
                {
                    input.advance(actions);
                    scene.update(STEP);
                    counter.reset();
                    frame.clear();
                    scene.render(frame, 1.0);
                    rank++;
                    early += rank <= STEPS ? counter.getPages() : 0;
                    late += rank > STEPS ? counter.getPages() : 0;
                    farthest = Math.max(farthest, scene.getViewX());
                    nearest = Math.min(nearest, scene.getViewX());
                }
            }
            assertEquals(0, late);
            assertTrue(early <= 1, "early " + early);
            assertTrue(farthest > start + 400.0, "to " + farthest);
            assertTrue(nearest < farthest - 400.0, "back to " + nearest);
        }
    }
}
