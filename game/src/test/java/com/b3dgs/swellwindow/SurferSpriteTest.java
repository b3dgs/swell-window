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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.Viewport;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;

/**
 * Test {@link SurferFrames} and {@link SurferSprite}.
 */
final class SurferSpriteTest
{
    /** A frame of the walk, in seconds, and a little more for the rounding. */
    private static final double TICK = 0.12 + 1.0E-9;
    /** A frame of the paddle, in seconds, and a little more for the rounding. */
    private static final double PULL = 0.18 + 1.0E-9;
    /** Length of the beach, in meters. */
    private static final double LENGTH = 1875.0;
    /** Place of the player, in meters. */
    private static final double START = 900.0;

    /** The resources. */
    private final Resources resources = Game.createResources();
    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The images. */
    private final ImageCache images = new ImageCache(resources, backend);
    /** The sheets. */
    private final SheetGroup group = new SheetGroup(images);
    /** The sheet. */
    private final SpriteSheet sheet = new SheetLoader(resources).load(group, new ResourceKey("sprites/surfer.json"));
    /** The frames. */
    private final SurferFrames frames = new SurferFrames(sheet);

    /**
     * Get the cells of an animation.
     * 
     * @param name The name of the animation.
     * @return The cells.
     */
    private List<Integer> cells(String name)
    {
        final Animation animation = sheet.getAnimation(name);
        final List<Integer> cells = new ArrayList<>();
        for (int index = 0; index < animation.getFrameCount(); index++)
        {
            cells.add(Integer.valueOf(animation.getFrame(index)));
        }
        return cells;
    }

    /**
     * Get the cells of a state step by step.
     * 
     * @param seconds The duration of a step, in seconds.
     * @param state The state.
     * @param speed The speed of the player, in meters per second.
     * @param count The number of steps.
     * @return The cell after each step.
     */
    private List<Integer> play(double seconds, SurferState state, double speed, int count)
    {
        final List<Integer> cells = new ArrayList<>();
        for (int step = 0; step < count; step++)
        {
            frames.update(seconds, state, 0.0, speed);
            cells.add(Integer.valueOf(frames.getCell()));
        }
        return cells;
    }

    /**
     * Get the cells of a transition.
     * 
     * @param state The state.
     * @return The cell in the middle of each quarter of its progress, then at its end.
     */
    private List<Integer> pass(SurferState state)
    {
        final List<Integer> cells = new ArrayList<>();
        for (final double progress : new double[] {0.125, 0.375, 0.625, 0.875, 1.0})
        {
            frames.update(TICK, state, progress, 1.0);
            cells.add(Integer.valueOf(frames.getCell()));
        }
        return cells;
    }

    /**
     * Release the sheet.
     */
    @AfterEach
    void close()
    {
        group.release();
    }

    /**
     * Test the cells of the player at rest: standing, then floating, at any time.
     */
    @Test
    void testStill()
    {
        assertEquals(cells("stand").get(0), Integer.valueOf(frames.getCell()));
        assertEquals(cells("stand"), play(3.0, SurferState.STANDING, 0.0, 5).stream().distinct().toList());
        assertEquals(cells("float"), play(3.0, SurferState.FLOATING, 1.0, 5).stream().distinct().toList());
    }

    /**
     * Test that the walk goes through its cells, half as fast while wading, not at all against a limit, and starts
     * again from its first cell.
     */
    @Test
    void testWalk()
    {
        final List<Integer> walk = cells("walk");
        final double speed = Tuning.PLAYER_WALK_SPEED;
        final double wade = Tuning.PLAYER_WADE_SPEED;

        assertEquals(walk, play(TICK, SurferState.WALKING, speed, 4));
        assertEquals(walk.subList(0, 1), play(TICK, SurferState.WALKING, speed, 1));
        final double half = TICK * wade / speed;
        assertEquals(walk.subList(0, 1), play(half, SurferState.WALKING, speed, 1));
        assertEquals(walk.subList(1, 2), play(half, SurferState.WALKING, speed, 1));
        assertEquals(walk.subList(1, 2), play(TICK, SurferState.WALKING, 0.0, 9).stream().distinct().toList());
        assertEquals(List.of(walk.get(1), walk.get(2)), play(TICK, SurferState.WALKING, wade, 2));

        play(TICK, SurferState.STANDING, 0.0, 1);
        assertEquals(walk.subList(0, 1), play(TICK, SurferState.WALKING, speed, 1));
    }

    /**
     * Test that the paddle goes through its cells whatever the speed, and holds when the player does not move.
     */
    @Test
    void testPaddle()
    {
        final List<Integer> paddle = cells("paddle");

        assertEquals(paddle, play(PULL, SurferState.PADDLING, Tuning.PLAYER_PADDLE_SPEED, 4));
        assertEquals(paddle.subList(3, 4), play(PULL, SurferState.PADDLING, 0.0, 9).stream().distinct().toList());
        assertEquals(paddle.subList(0, 1), play(PULL, SurferState.PADDLING, 1.0, 1));
    }

    /**
     * Test that the entry shows its cells in order, and the exit in the reverse order.
     */
    @Test
    void testTransitions()
    {
        final List<Integer> enter = new ArrayList<>(cells("enter"));
        assertEquals(4, enter.size());
        enter.add(enter.get(3));
        assertEquals(enter, pass(SurferState.ENTERING));

        final List<Integer> exit = new ArrayList<>(cells("enter").reversed());
        exit.add(exit.get(3));
        assertEquals(exit, pass(SurferState.EXITING));
    }

    /**
     * Test that the player is drawn at its place, turned by quarter turns, a diagonal keeping the direction shown, and
     * between its two last places when a frame falls between two steps.
     */
    @Test
    void testRender()
    {
        final Surfer surfer = new Surfer(LENGTH, START, -40.0);
        final BeachView view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
        final int texture;
        try (SurferSprite sprite = new SurferSprite(resources, images, surfer))
        {
            assertDrawn(sprite, view, 1.0, START, 0.0F);
            final double[][] moves =
            {
                {1.0, 0.0, -90.0}, {1.0, -1.0, -90.0}, {0.5, -0.8, 180.0}, {-1.0, 0.4, 90.0}, {0.0, 0.0, 90.0}
            };
            for (final double[] move : moves)
            {
                final double last = surfer.getX();
                surfer.update(0.25, move[0], move[1], new Dry());
                sprite.update(0.25, move[0], move[1]);
                assertDrawn(sprite, view, 1.0, surfer.getX(), (float) move[2]);
                assertDrawn(sprite, view, 0.5, (last + surfer.getX()) / 2.0, (float) move[2]);
            }
            texture = draw(sprite, view, 1.0).getTexture();
            assertTrue(backend.isAlive(texture));
        }
        group.release();
        assertFalse(backend.isAlive(texture));
    }

    /**
     * Test that the player keeps to whole pixels of the frame at any zoom, at its place.
     */
    @Test
    void testRenderZoom()
    {
        final Surfer surfer = new Surfer(LENGTH, START, 100.0);
        final BeachView view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
        try (SurferSprite sprite = new SurferSprite(resources, images, surfer))
        {
            for (int step = 0; step < 2 * Game.RATE; step++)
            {
                view.capture();
                surfer.update(1.0 / Game.RATE, 0.3, 1.0, new Deep());
                sprite.update(1.0 / Game.RATE, 0.3, 1.0);
                view.update(1.0 / Game.RATE);

                final Viewport viewport = view.look(1.0).getViewport();
                final RecordedCommand command = draw(sprite, view, 1.0);
                final double column = viewport.x() + command.getX() * viewport.zoom();
                final double row = viewport.y() + command.getY() * viewport.zoom();
                assertEquals(Math.round(view.toScreenX(surfer.getX(), 1.0)), column, 1.0E-3);
                assertEquals(Math.round(view.toScreenY(surfer.getY(), 1.0)), row, 1.0E-3);
            }
        }
        assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom());
    }

    /**
     * Draw the player.
     * 
     * @param sprite The sprite.
     * @param view The view.
     * @param alpha The part of the last step to draw.
     * @return The only command.
     */
    private RecordedCommand draw(SurferSprite sprite, BeachView view, double alpha)
    {
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);
        sprite.render(frame, view, alpha);
        backend.present(frame);
        assertEquals(1, backend.getLastFrame().size());
        return backend.getLastFrame().get(0);
    }

    /**
     * Assert how the player is drawn.
     * 
     * @param sprite The sprite.
     * @param view The view, centered on the start.
     * @param alpha The part of the last step to draw.
     * @param x The place alongshore, in meters.
     * @param angle The angle, in degrees.
     */
    private void assertDrawn(SurferSprite sprite, BeachView view, double alpha, double x, float angle)
    {
        final RecordedCommand command = draw(sprite, view, alpha);
        final double column = Tuning.VIEW_WIDTH / 2.0 + (x - START) * Tuning.VIEW_SCALE;
        assertEquals((float) Math.round(column), command.getX());
        assertEquals(angle, command.getRotation());
    }

    /**
     * Deep water everywhere, without any current.
     */
    private static final class Deep implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return 3.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }

    /**
     * Sand everywhere.
     */
    private static final class Dry implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return -1.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }
}
