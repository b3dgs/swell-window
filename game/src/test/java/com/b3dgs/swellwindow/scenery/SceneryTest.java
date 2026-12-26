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
package com.b3dgs.swellwindow.scenery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Landmark;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.shore.Shore;

/**
 * Test {@link Scenery}, {@link SceneryPlan} and {@link SceneryState}: what stands on the coast.
 */
final class SceneryTest
{
    /** Row of the top of a view of the sand. */
    private static final double TOP = SeaTuning.SEA_ROWS - Tuning.VIEW_HEIGHT;
    /** A shore at the middle of the tide with small waves. */
    private static final Shore SHORE = new Shore(0.0, 0.0, 0.5);

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The coast. */
    private final Beach beach = Beach.first(3L, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
    /** The view. */
    private final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);
    /** The places. */
    private final SceneryPlan plan = new SceneryPlan();
    /** The scenery. */
    private Scenery scenery;

    /**
     * Draw what is around a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The commands.
     */
    private List<RecordedCommand> draw(double x)
    {
        window.look(x * Tuning.VIEW_SCALE - Tuning.VIEW_WIDTH / 2.0, TOP, 1.0);
        final CommandBuffer commands = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 256);
        scenery.render(commands, window);
        backend.present(commands);
        return backend.getLastFrame();
    }

    /**
     * Load the scenery.
     */
    @BeforeEach
    void load()
    {
        final Resources resources = Game.createResources();
        scenery = Scenery.of(resources, new ImageCache(resources, backend), SeaTuning.SEA_ROWS);
        scenery.enter(beach);
        scenery.follow(SHORE);
    }

    /**
     * Release it.
     */
    @AfterEach
    void close()
    {
        scenery.close();
    }

    /**
     * Test the sea front: it fills the town between its two ends, with steps where a session starts.
     */
    @Test
    void testFront()
    {
        final List<SceneryFront> front = plan.getFront();
        assertSame(SceneryFront.LEFT, front.get(0));
        assertSame(SceneryFront.RIGHT, front.get(front.size() - 1));
        assertSame(SceneryFront.STEPS, front.get(front.size() / 2));
        assertEquals(Spot.TOWN.getStart(), SceneryPlan.getFrontX(front.size() / 2));
        assertEquals(Spot.TOWN.getLeft(), SceneryPlan.getFrontX(0) - SceneryPlan.FRONT / 2.0, SceneryPlan.FRONT);
        assertEquals(Spot.TOWN.getRight(),
                     SceneryPlan.getFrontX(front.size() - 1) + SceneryPlan.FRONT / 2.0,
                     SceneryPlan.FRONT);
        assertEquals(1, front.stream().filter(length -> length == SceneryFront.LEFT).count());
        assertEquals(-Tuning.VIEW_LAND, CoastTuning.WALL - SceneryPlan.FRONT_TALL);
    }

    /**
     * Test that each thing is at its spot or its landmark, on the sand but for the groynes, and that the place where a
     * session starts is free.
     */
    @Test
    void testThings()
    {
        final List<SceneryThing> things = plan.getThings();
        for (final SceneryThing thing : things)
        {
            final Optional<Spot> spot = Spot.at(thing.x());
            switch (thing.name().split("-")[0])
            {
                case "hut", "post", "rack", "boat", "stairs", "planks" -> assertEquals(Optional.of(Spot.TOWN), spot);
                case "rock" -> assertTrue(Math.min(Math.abs(thing.x() - Landmark.GROYNE_START.getX()),
                                                   Math.abs(thing.x() - Landmark.GROYNE_END.getX())) < 6.0);
                case "bunker" -> assertEquals(Landmark.BUNKERS.getX(), thing.x(), 60.0);
                default -> assertNotEquals(Optional.of(Spot.TOWN), spot);
            }
            assertTrue(thing.y() >= -Tuning.VIEW_LAND && (thing.isRock() || thing.y() < -40.0), thing.toString());
            final boolean way = "planks".equals(thing.name()) || "stairs".equals(thing.name());
            assertTrue(way || Math.abs(thing.x() - Spot.TOWN.getStart()) > 20.0, thing.toString());
        }
        assertEquals(things, new SceneryPlan().getThings());
    }

    /**
     * Test that the coast is drawn where it is, that the water of the stream and the flags move, and that nothing is
     * drawn far out at sea.
     */
    @Test
    void testDraw()
    {
        final int town = draw(Spot.TOWN.getStart()).size();
        assertTrue(town > 50 && town < 120, "town " + town);
        assertTrue(draw(Spot.STREAM.getStart()).size() < 15);
        final List<Integer> before = draw(Landmark.STREAM.getX()).stream().map(RecordedCommand::getSourceY).toList();
        scenery.update(0.25);
        assertNotEquals(before, draw(Landmark.STREAM.getX()).stream().map(RecordedCommand::getSourceY).toList());
        window.look(Spot.TOWN.getStart() * Tuning.VIEW_SCALE, 0.0, 1.0);
        final CommandBuffer commands = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 16);
        scenery.render(commands, window);
        backend.present(commands);
        assertEquals(0, backend.getLastFrame().size());
    }

    /**
     * Test that the stream ends at the edge of the water, higher on the beach when the tide is.
     */
    @Test
    void testStream()
    {
        final double x = Landmark.STREAM.getX();
        double last = Double.NEGATIVE_INFINITY;
        for (final double level : new double[] {1.5, 0.0, -1.5})
        {
            scenery.follow(new Shore(level, level, 0.5));
            final double top = draw(x).stream()
                                      .filter(command -> command.getSourceWidth() == 64)
                                      .filter(command -> command.getSourceHeight() <= 32)
                                      .mapToDouble(RecordedCommand::getY)
                                      .min()
                                      .orElseThrow();
            final double y = Tuning.VIEW_HEIGHT / (double) Tuning.VIEW_SCALE - Tuning.VIEW_LAND - top / Tuning.VIEW_SCALE;
            assertEquals(beach.waterline(x, level), y, 1.0);
            assertTrue(y > last);
            last = y;
        }
    }

    /**
     * Test that the rocks in the water are wet, more of them at high tide, and the flag of the bathing by the waves.
     */
    @Test
    void testState()
    {
        final SceneryState state = new SceneryState();
        state.enter(beach);
        final long[] wet = new long[2];
        for (int tide = 0; tide < 2; tide++)
        {
            state.follow(new Shore(tide * 1.5, 1.5, 0.5));
            wet[tide] = plan.getThings().stream().filter(SceneryThing::isRock).filter(state::isWet).count();
        }
        assertTrue(wet[0] > 0 && wet[1] > wet[0], wet[0] + " " + wet[1]);
        assertEquals("green", state.getFlag());
        state.follow(new Shore(0.0, 0.0, SceneryState.YELLOW));
        assertEquals("yellow", state.getFlag());
        state.follow(new Shore(0.0, 0.0, SceneryState.RED));
        assertEquals("red", state.getFlag());
    }
}
