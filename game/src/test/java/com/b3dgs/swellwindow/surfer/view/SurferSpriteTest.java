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
package com.b3dgs.swellwindow.surfer.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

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
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferWater;

/**
 * Test {@link SurferFrames} and {@link SurferSprite}.
 */
final class SurferSpriteTest
{
    /** A frame of the walk, in seconds, and a little more for the rounding. */
    private static final double TICK = 0.12 + 1.0E-9;
    /** A frame of the paddle, in seconds, and a little more for the rounding. */
    private static final double PULL = 0.15 + 1.0E-9;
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
    private final SurferFrames frames = new SurferFrames(sheet, Facing.UP);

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
     * @param pace The part of the time to play.
     * @param count The number of steps.
     * @return The cell after each step.
     */
    private List<Integer> play(double seconds, SurferState state, double pace, int count)
    {
        final List<Integer> cells = new ArrayList<>();
        for (int step = 0; step < count; step++)
        {
            frames.update(seconds, state, Facing.UP, 0.0, pace, false);
            cells.add(Integer.valueOf(frames.getCell()));
        }
        return cells;
    }

    /**
     * Get the cells of a transition.
     * 
     * @param state The state.
     * @param facing The direction shown.
     * @return The cell in the middle of each quarter of its progress, then at its end.
     */
    private List<Integer> pass(SurferState state, Facing facing)
    {
        final List<Integer> cells = new ArrayList<>();
        for (final double progress : new double[] {0.125, 0.375, 0.625, 0.875, 1.0})
        {
            frames.update(TICK, state, facing, progress, 1.0, false);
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
        assertEquals(cells("stand_up").get(0), Integer.valueOf(frames.getCell()));
        assertEquals(cells("stand_up"), play(3.0, SurferState.STANDING, 0.0, 5).stream().distinct().toList());
        assertEquals(cells("float_up"), play(3.0, SurferState.FLOATING, 1.0, 5).stream().distinct().toList());
    }

    /**
     * Test that the walk goes through its cells, slower while wading, not at all against a limit, and starts again from
     * its first cell.
     */
    @Test
    void testWalk()
    {
        final List<Integer> walk = cells("walk_up");
        final double wade = Tuning.PLAYER_WADE_SPEED / Tuning.PLAYER_WALK_SPEED;

        assertEquals(walk, play(TICK, SurferState.WALKING, 1.0, 4));
        assertEquals(walk.subList(0, 1), play(TICK, SurferState.WALKING, 1.0, 1));
        assertEquals(walk.subList(0, 1), play(TICK / 2.0, SurferState.WALKING, 1.0, 1));
        assertEquals(walk.subList(1, 2), play(TICK / 2.0, SurferState.WALKING, 1.0, 1));
        assertEquals(walk.subList(1, 2), play(TICK, SurferState.WALKING, 0.0, 9).stream().distinct().toList());
        assertEquals(walk.subList(2, 3), play(TICK / wade, SurferState.WALKING, wade, 1));

        play(TICK, SurferState.STANDING, 0.0, 1);
        assertEquals(walk.subList(0, 1), play(TICK, SurferState.WALKING, 1.0, 1));
    }

    /**
     * Test that the paddle goes through its cells, twice as fast in the full sprint, and holds when the player does not
     * move.
     */
    @Test
    void testPaddle()
    {
        final List<Integer> paddle = cells("paddle_up");

        assertEquals(paddle, play(PULL, SurferState.PADDLING, 1.0, 8));
        assertEquals(paddle.subList(7, 8), play(PULL, SurferState.PADDLING, 0.0, 9).stream().distinct().toList());
        assertEquals(paddle.subList(0, 1), play(PULL, SurferState.PADDLING, 1.0, 1));
        final double sprint = Tuning.SPRINT_FACTOR;
        assertEquals(paddle.subList(1, 3), play(PULL / sprint, SurferState.PADDLING, sprint, 2));
    }

    /**
     * Test that in every direction the entry shows its cells in order, and the exit in the reverse order.
     */
    @Test
    void testTransitions()
    {
        for (final Facing facing : Facing.values())
        {
            final List<Integer> cells = cells("enter_" + facing.name().toLowerCase(Locale.ROOT));
            assertEquals(4, cells.size());
            final List<Integer> enter = new ArrayList<>(cells);
            enter.add(enter.get(3));
            assertEquals(enter, pass(SurferState.ENTERING, facing));

            final List<Integer> exit = new ArrayList<>(cells.reversed());
            exit.add(exit.get(3));
            assertEquals(exit, pass(SurferState.EXITING, facing));
        }
    }

    /**
     * Test the animation of every state in every direction, the one of the tumble having none, and that no two
     * directions share a cell.
     */
    @Test
    void testDirections()
    {
        final Map<SurferState, String> names = Map.of(SurferState.STANDING,
                                                      "stand",
                                                      SurferState.WALKING,
                                                      "walk",
                                                      SurferState.ENTERING,
                                                      "enter",
                                                      SurferState.EXITING,
                                                      "enter",
                                                      SurferState.FLOATING,
                                                      "float",
                                                      SurferState.PADDLING,
                                                      "paddle",
                                                      SurferState.DIVING,
                                                      "dive",
                                                      SurferState.BAILING,
                                                      "bail",
                                                      SurferState.CHASING,
                                                      "paddle",
                                                      SurferState.RIDING,
                                                      "paddle");
        for (final SurferState state : SurferState.values())
        {
            final Set<Integer> shown = new HashSet<>();
            for (final Facing facing : Facing.values())
            {
                final String direction = "_" + facing.name().toLowerCase(Locale.ROOT);
                final String name = names.containsKey(state) ? names.get(state) + direction : "tumble";
                assertEquals(name, SurferFrames.getName(state, facing));
                final SurferFrames each = new SurferFrames(sheet, Facing.UP);
                each.update(TICK, state, facing, 0.0, 0.0, false);
                final int first = state == SurferState.EXITING ? 3 : 0;
                assertEquals(cells(name).get(first), Integer.valueOf(each.getCell()), name);
                shown.add(Integer.valueOf(each.getCell()));
            }
            assertEquals(names.containsKey(state) ? Facing.values().length : 1, shown.size(), state.name());
        }
    }

    /**
     * Test the poses of the paddle-out: the dive holds its last cell, the tumble and the bail go on.
     */
    @Test
    void testPasses()
    {
        final double dive = 0.15 + 1.0E-9;
        final List<Integer> cells = cells("dive_up");
        assertEquals(cells, play(dive, SurferState.DIVING, 1.0, 4));
        assertEquals(cells.subList(3, 4), play(dive, SurferState.DIVING, 1.0, 9).stream().distinct().toList());
        final double roll = 0.1 + 1.0E-9;
        assertEquals(cells("tumble"), play(roll, SurferState.TUMBLING, 1.0, 4));
        assertEquals(cells("tumble").subList(0, 1), play(roll, SurferState.TUMBLING, 1.0, 1));
        assertEquals(cells("bail_up"), play(0.25 + 1.0E-9, SurferState.BAILING, 1.0, 2));
    }

    /**
     * Test that a turn goes on with the same frame of the walk in the other direction.
     */
    @Test
    void testTurnFrames()
    {
        play(TICK, SurferState.WALKING, 1.0, 2);
        assertEquals(cells("walk_up").get(1), Integer.valueOf(frames.getCell()));

        frames.update(TICK / 2.0, SurferState.WALKING, Facing.UP_LEFT, 0.0, 1.0, false);
        assertEquals(cells("walk_up_left").get(1), Integer.valueOf(frames.getCell()));
        frames.update(TICK, SurferState.WALKING, Facing.LEFT, 0.0, 1.0, false);
        assertEquals(cells("walk_left").get(2), Integer.valueOf(frames.getCell()));
    }

    /**
     * Test that the sprite turns through the directions between both ends, each for its time, and is never turned
     * itself, its pivot on the player all along.
     */
    @Test
    void testTurn()
    {
        final Surfer surfer = new Surfer(LENGTH, START, -40.0);
        final BeachView view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
        final double step = 1.0 / Game.RATE;
        try (SurferSprite sprite = new SurferSprite(resources, images, surfer))
        {
            final List<Facing> shown = new ArrayList<>();
            for (int count = 0; count < 20; count++)
            {
                surfer.update(step, 0.0, -1.0, new Dry());
                sprite.update(step, 0.0, 0.0);
                shown.add(sprite.getFacing());
                final RecordedCommand command = draw(sprite, view, 1.0);
                assertEquals(0.0F, command.getRotation());
                assertEquals(24.0F, command.getPivotX());
                assertEquals(24.0F, command.getPivotY());
                assertEquals(Tuning.VIEW_WIDTH / 2.0F, command.getX());
            }
            assertEquals(List.of(Facing.UP_LEFT, Facing.LEFT, Facing.DOWN_LEFT, Facing.DOWN),
                         shown.stream().distinct().toList());
            final double seconds = shown.indexOf(Facing.DOWN) * step;
            assertEquals(3.0 * Tuning.VIEW_TURN_SECONDS, seconds, 3.0 * step);
        }
    }

    /**
     * Test that the player is drawn at its place, and between its two last places when a frame falls between two steps.
     */
    @Test
    void testRender()
    {
        final Surfer surfer = new Surfer(LENGTH, START, -40.0);
        final BeachView view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
        final int texture;
        try (SurferSprite sprite = new SurferSprite(resources, images, surfer))
        {
            assertDrawn(sprite, view, 1.0, START);
            for (final double[] move : new double[][] {{1.0, 0.0}, {1.0, -1.0}, {0.5, -0.8}, {-1.0, 0.4}, {0.0, 0.0}})
            {
                final double last = surfer.getX();
                surfer.update(0.25, move[0], move[1], new Dry());
                sprite.update(0.25, 0.0, 0.0);
                assertDrawn(sprite, view, 1.0, surfer.getX());
                assertDrawn(sprite, view, 0.5, (last + surfer.getX()) / 2.0);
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
                sprite.update(1.0 / Game.RATE, 0.0, 0.0);
                view.update(1.0 / Game.RATE);

                final Viewport viewport = view.look(1.0).getViewport();
                final RecordedCommand command = draw(sprite, view, 1.0);
                final double column = viewport.x() + command.getX() * viewport.zoom();
                final double row = viewport.y() + command.getY() * viewport.zoom();
                assertEquals((double) Math.round(view.toScreenX(surfer.getX())), column, 1.0E-3);
                assertEquals((double) Math.round(view.toScreenY(surfer.getY())), row, 1.0E-3);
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
        sprite.render(frame, view, alpha, 0.0);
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
     */
    private void assertDrawn(SurferSprite sprite, BeachView view, double alpha, double x)
    {
        final RecordedCommand command = draw(sprite, view, alpha);
        final double column = Tuning.VIEW_WIDTH / 2.0 + (x - START) * Tuning.VIEW_SCALE;
        assertEquals((float) Math.round(column), command.getX());
        assertEquals(0.0F, command.getRotation());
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
