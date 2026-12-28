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
package com.b3dgs.swellwindow.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SceneFrame;
import com.b3dgs.swellwindow.sound.SoundName;
import com.b3dgs.swellwindow.sound.SoundTrack;
import com.b3dgs.swellwindow.sound.SoundTrack.Heard;
import com.b3dgs.swellwindow.sound.SoundTuning;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.sun.management.ThreadMXBean;

/**
 * Test {@link Life} in the {@link FirstScene}, {@link LifePainter}, {@link LifeWindow} and {@code LifeSounds}.
 */
final class LifeSceneTest
{
    /** Day with gulls near the start. */
    private static final int GULLS_DAY = 80;
    /** Day of a slot with dolphins. */
    private static final int DOLPHINS_DAY = 145;

    /** Image of the gulls. */
    private static final String GULLS = "life/gulls.png";
    /** Image of the birds of the sea. */
    private static final String BIRDS = "life/birds.png";
    /** Side of a cell of the image of the gulls, in pixels. */
    private static final int GULL = 48;
    /** Side of a cell of the image of the birds of the sea, in pixels. */
    private static final int BIRD = 24;
    /** Way in the image from a gull that flies to its shadow, in pixels. */
    private static final int GULL_SHADOW = 6 * GULL;
    /** Way in the image from a bird of the sea to its shadow, in pixels. */
    private static final int BIRD_SHADOW = 4 * BIRD;
    /** Image of the dolphins. */
    private static final String DOLPHINS = "life/dolphin.png";
    /** Image of the wood. */
    private static final String WOOD = "life/wood.png";
    /** Image of the seaweed. */
    private static final String WEED = "life/weed.png";
    /** Height of a cell of the image of the seaweed, in pixels. */
    private static final int WEED_HEIGHT = 24;
    /** Image of the bathers. */
    private static final String PEOPLE = "life/people.png";
    /** Image of the photographers. */
    private static final String CAMERAS = "life/photographer.png";
    /** Day of a crowded afternoon. */
    private static final int BATHERS_DAY = 187;
    /** Day whose morning is worth pictures. */
    private static final int PHOTO_DAY = 110;

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The input of the player. */
    private final InputState input = Controls.create(Game.createResources());

    /**
     * Create a scene.
     * 
     * @param day The day.
     * @param slot The slot.
     * @return The scene.
     */
    private FirstScene create(int day, Slot slot)
    {
        return new FirstScene(Tuning.VIEW_WIDTH,
                              Tuning.VIEW_HEIGHT,
                              Game.createResources(),
                              backend,
                              input,
                              day,
                              slot);
    }

    /**
     * Play a step of a scene.
     * 
     * @param scene The scene.
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     */
    private void step(FirstScene scene, double moveX, double moveY)
    {
        final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
        actions.setValue(Controls.MOVE_X, moveX);
        actions.setValue(Controls.MOVE_Y, moveY);
        input.advance(actions);
        scene.update(1.0 / Game.RATE);
    }

    /**
     * Get the ranks in the frame of what is drawn from a sheet.
     * 
     * @param scene The scene.
     * @param image The key of the image.
     * @return The ranks, growing.
     */
    private List<Integer> find(FirstScene scene, String image)
    {
        SceneFrame.present(backend, scene);
        final List<RecordedCommand> commands = backend.getLastFrame();
        final List<Integer> ranks = new ArrayList<>();
        for (int rank = 0; rank < commands.size(); rank++)
        {
            if (PackedSprites.isFrom(backend, commands.get(rank), image))
            {
                ranks.add(Integer.valueOf(rank));
            }
        }
        return ranks;
    }

    /**
     * Move toward the closest group of gulls.
     * 
     * @param scene The scene.
     */
    private void walkToGulls(FirstScene scene)
    {
        final LifeBody gull = scene.getLife().getGulls().getFlock(0).getGull(0).getBody();
        final double x = gull.getX() - scene.getSurfer().getX();
        final double y = gull.getY() - scene.getSurfer().getY();
        final double distance = Math.sqrt(x * x + y * y);
        step(scene, x / distance, y / distance);
    }

    /**
     * Test the order of the drawings: the seaweed and the wood on the sand, the waves, the gulls on the sand, the
     * player, then the gulls that fly after their shadows.
     */
    @Test
    void testOrder()
    {
        try (FirstScene scene = create(GULLS_DAY, Slot.DAWN))
        {
            step(scene, 0.0, 0.0);
            final int gulls = scene.getGulls();
            assertTrue(gulls >= LifeTuning.GULL_MIN);
            final List<Integer> ground = find(scene, GULLS);
            assertEquals(gulls, ground.size());
            final List<Integer> wood = find(scene, WOOD);
            assertFalse(wood.isEmpty());
            final List<Integer> weed = find(scene, WEED);
            assertFalse(weed.isEmpty());
            // the waves between what lies on the sand and the gulls, then only the player, its board and itself
            final int sand = Math.max(wood.get(wood.size() - 1), weed.get(weed.size() - 1));
            assertTrue(ground.get(0) - sand > 100);
            assertEquals(countWorld() - 3, ground.get(ground.size() - 1));
            while (scene.getLife().getGulls().getFlock(0).getFlights() == 0)
            {
                walkToGulls(scene);
            }
            for (int step = 0; step < 2 * Game.RATE; step++)
            {
                step(scene, 0.0, 0.0);
            }
            final List<Integer> flying = find(scene, GULLS);
            assertEquals(2 * scene.getGulls(), flying.size());
            assertEquals(countWorld() - 1, flying.get(flying.size() - 1));
            assertShadows(flying, scene.getGulls());
        }
    }

    /**
     * Count the drawings of the world, before the marks of the peaks that are over it.
     * 
     * @return The number of commands.
     */
    private int countWorld()
    {
        return (int) backend.getLastFrame().stream().filter(command -> command.getLayer() == 0).count();
    }

    /**
     * Assert that shadows are drawn before what makes them, at its right and under it.
     * 
     * @param ranks The ranks of the shadows, then of the gulls.
     * @param count The number of gulls.
     */
    private void assertShadows(List<Integer> ranks, int count)
    {
        for (int gull = 0; gull < count; gull++)
        {
            final RecordedCommand shadow = backend.getLastFrame().get(ranks.get(gull).intValue());
            final RecordedCommand body = backend.getLastFrame().get(ranks.get(gull + count).intValue());
            assertTrue(shadow.getX() - body.getX() >= 9.0F);
            assertTrue(shadow.getY() - body.getY() >= 5.0F);
        }
    }

    /**
     * Look at the frames of what flies in the present picture: each shadow is the one of the same frame.
     * 
     * @param scene The scene.
     * @param count The number of animals that fly.
     * @param image The key of the image.
     * @param cell The side of a cell of the image, in pixels.
     * @param away The way in it from what flies to its shadow, in pixels.
     * @return The columns of what flies, in cells, none if other animals are in the view or some are out of it.
     */
    private Set<Integer> findFrames(FirstScene scene, int count, String image, int cell, int away)
    {
        final List<RecordedCommand> drawn = find(scene, image).stream()
                                                              .map(rank -> backend.getLastFrame().get(rank.intValue()))
                                                              .toList();
        final Set<Integer> frames = new TreeSet<>();
        if (drawn.size() == 2 * count)
        {
            for (int rank = 0; rank < count; rank++)
            {
                final RecordedCommand shadow = drawn.get(rank);
                final RecordedCommand body = drawn.get(rank + count);
                final int bodyX = PackedSprites.getSourceX(backend, body);
                final int shadowX = PackedSprites.getSourceX(backend, shadow);
                final int bodyY = PackedSprites.getSourceY(backend, body);
                if (PackedSprites.getSourceY(backend, shadow) != bodyY || shadowX - bodyX != away)
                {
                    throw new AssertionError("shadow " + shadowX + " under " + bodyX);
                }
                frames.add(Integer.valueOf(bodyX / cell));
            }
        }
        return frames;
    }

    /**
     * Test that the shadow of a gull and the one of a bird of the sea beat their wings with them: at every step, the
     * shadow drawn is the one of the frame drawn.
     */
    @Test
    void testShadows()
    {
        final Set<Integer> frames = new TreeSet<>();
        try (FirstScene scene = create(GULLS_DAY, Slot.DAWN))
        {
            final LifeFlock flock = scene.getLife().getGulls().getFlock(0);
            while (flock.getFlights() == 0)
            {
                walkToGulls(scene);
            }
            for (int time = 0; time < 12 * Game.RATE && scene.getGulls() > 0; time++)
            {
                step(scene, 0.0, 0.0);
                if (isAllInAir(flock))
                {
                    frames.addAll(findFrames(scene, flock.getSize(), GULLS, GULL, GULL_SHADOW));
                }
            }
        }
        // the four frames of the flight, then the two of the glide
        assertEquals(6, frames.size(), frames.toString());

        frames.clear();
        int day = 0;
        while (frames.size() < 4 && day < 20)
        {
            try (FirstScene scene = create(day, Slot.DAWN))
            {
                for (int time = 0; time < 20 * Game.RATE && scene.getLife().getBirds().isThere(); time++)
                {
                    step(scene, 0.0, 0.0);
                    if (scene.getLife().getBirds().getCount() > 0)
                    {
                        frames.addAll(findFrames(scene, scene.getLife().getBirds().getCount(), BIRDS, BIRD, BIRD_SHADOW));
                    }
                }
            }
            day++;
        }
        assertTrue(frames.size() >= 4, frames.toString());
    }

    /**
     * Check if all the gulls of the beach fly.
     * 
     * @param flock The group that flies.
     * @return <code>true</code> if no gull takes off, lands or is on the sand.
     */
    private static boolean isAllInAir(LifeFlock flock)
    {
        for (int rank = 0; rank < flock.getSize(); rank++)
        {
            if (!flock.getGull(rank).getMove().isInAir())
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Test that the line of seaweed is drawn at its rows, column by column, and that what lies on the sand is cheap.
     */
    @Test
    void testLine()
    {
        try (FirstScene scene = create(GULLS_DAY, Slot.DAWN))
        {
            final LifeSand sand = scene.getLife().getSand();
            final List<RecordedCommand> pieces = new ArrayList<>();
            for (final Integer rank : find(scene, WEED))
            {
                final RecordedCommand command = backend.getLastFrame().get(rank.intValue());
                // the pieces of the line are in the second row of the sheet
                if (PackedSprites.getSourceY(backend, command) / WEED_HEIGHT == 1)
                {
                    pieces.add(command);
                }
            }
            assertFalse(pieces.isEmpty());
            assertTrue(pieces.size() < 300, "commands " + pieces.size());
            final int left = scene.getView().look(1.0).getLeft();
            for (final RecordedCommand command : pieces)
            {
                final int column = left + Math.round(command.getX());
                assertEquals(Tuning.VIEW_HEIGHT - 12 - sand.getRow(column), command.getY());
                assertEquals(sand.getRow(column), sand.getRow(column + command.getSourceWidth() - 1));
            }
        }
    }

    /**
     * Test that the beach without anybody has the same life, that nothing scares, and that two scenes are the same.
     */
    @Test
    void testEmptyBeach()
    {
        try (FirstScene scene = create(GULLS_DAY, Slot.DAWN); FirstScene other = create(GULLS_DAY, Slot.DAWN))
        {
            scene.leaveEmpty();
            other.leaveEmpty();
            for (int step = 0; step < 30 * Game.RATE; step++)
            {
                step(scene, 0.0, 0.0);
                step(other, 0.0, 0.0);
            }
            assertTrue(scene.getGulls() > 0);
            assertEquals(0, scene.getLife().getGulls().getFlock(0).getFlights());
            assertEquals(find(scene, GULLS), find(other, GULLS));
            assertEquals(scene.getGulls() + scene.getBirds() + scene.getDolphins(),
                         other.getGulls() + other.getBirds() + other.getDolphins());
        }
    }

    /**
     * Get the memory taken by a minute of life.
     * 
     * @param beach The beach.
     * @param speed The way of a player along the beach in a step, in meters, 0 for nobody.
     * @return The memory, in bytes for each step.
     */
    private static double measure(LifeBeach beach, double speed)
    {
        final ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
        final int steps = 60 * Game.RATE;
        final double y = beach.getLife().getShoreline().getWater(LifeBeach.getMiddle());
        final long before = threads.getCurrentThreadAllocatedBytes();
        for (int step = 0; step < steps; step++)
        {
            final double x = speed > 0.0 ? step * speed : Life.NOBODY;
            beach.getLife().update(LifeBeach.STEP, LifeBeach.getMiddle(), x, y);
        }
        return (threads.getCurrentThreadAllocatedBytes() - before) / (double) steps;
    }

    /**
     * Test that the life of the beach keeps no object of its own at each step once it runs: a sine of Java, asked when
     * an animal turns, may take a few bytes until it is compiled.
     */
    @Test
    void testMemory()
    {
        try (LifeBeach beach = new LifeBeach(Tuning.VIEW_SEED))
        {
            beach.enter(GULLS_DAY, Slot.DAWN);
            assertTrue(beach.getLife().getGulls().getFlock(0).getSize() > 0);
            measure(beach, 0.0);
            assertTrue(measure(beach, 0.0) < 8.0);
            beach.enter(GULLS_DAY, Slot.MORNING);
            measure(beach, 1.0);
            final int animals = LifeTuning.GULL_GROUPS * LifeTuning.GULL_MAX + LifeTuning.BIRD_MAX;
            assertTrue(measure(beach, 1.0) < 64.0 * animals);
            // a crowd that goes back and forth
            beach.enter(BATHERS_DAY, Slot.AFTERNOON);
            measure(beach, 0.0);
            final double crowd = measure(beach, 0.0);
            assertTrue(crowd < 256.0, "crowd " + crowd);
        }
    }

    /**
     * Test that the bathers and the photographers are drawn over the waves and under the player, those of the view
     * only, and that a winter day has none.
     */
    @Test
    void testPeople()
    {
        try (FirstScene scene = create(BATHERS_DAY, Slot.AFTERNOON))
        {
            step(scene, 0.0, 0.0);
            final int bathers = scene.getLife().countBathers(scene.getView().look(1.0));
            assertTrue(bathers > 20, "bathers " + bathers);
            final List<Integer> people = find(scene, PEOPLE);
            // each with a towel at most, and with it the things of the groups
            assertTrue(people.size() > bathers && people.size() < 4 * bathers, "drawn " + people.size());
            assertEquals(people.size() - 1, people.get(people.size() - 1) - people.get(0));
            assertTrue(people.get(people.size() - 1) < countWorld() - 2);
        }
        try (FirstScene scene = create(PHOTO_DAY, Slot.MORNING))
        {
            step(scene, 0.0, 0.0);
            final int photographers = scene.getLife().countPhotographers(scene.getView().look(1.0));
            assertTrue(photographers > 0);
            assertEquals(photographers, find(scene, CAMERAS).size());
            assertEquals(0, scene.getLife().countBathers(scene.getView().look(1.0)));
        }
        try (FirstScene scene = create(0, Slot.AFTERNOON))
        {
            step(scene, 0.0, 0.0);
            assertEquals(0, find(scene, PEOPLE).size() + find(scene, CAMERAS).size());
        }
    }

    /**
     * Test that the bathers follow the clock of the session: they come as the morning goes.
     */
    @Test
    void testHour()
    {
        try (FirstScene scene = create(BATHERS_DAY, Slot.MORNING))
        {
            scene.leaveEmpty();
            step(scene, 0.0, 0.0);
            final int morning = scene.getLife().countBathers(scene.getView().look(1.0));
            final double end = scene.getDate() + 5400.0;
            while (scene.getDate() < end)
            {
                step(scene, 0.0, 0.0);
            }
            final int noon = scene.getLife().countBathers(scene.getView().look(1.0));
            assertTrue(noon > morning + 2, noon + " after " + morning);
        }
    }

    /**
     * Test the sounds of a group that flies: its wings once, then a cry, from its side, quiet.
     */
    @Test
    void testFlightSounds()
    {
        try (SoundTrack track = new SoundTrack(GULLS_DAY, Slot.DAWN))
        {
            final FirstScene scene = track.getScene();
            final LifeFlock flock = scene.getLife().getGulls().getFlock(0);
            final LifeBody gull = flock.getGull(0).getBody();
            while (flock.getFlights() == 0)
            {
                track.step(gull.getX() - scene.getSurfer().getX() < 0.0 ? -1.0 : 1.0, 0.0);
            }
            final List<Heard> wings = track.getHeard()
                                           .stream()
                                           .filter(sound -> sound.name() == SoundName.GULL_FLIGHT)
                                           .toList();
            assertEquals(1, wings.size());
            assertEquals(gull.getX() < scene.getSurfer().getX(), wings.get(0).pan() < 0.0);
            assertTrue(wings.get(0).gain() <= LifeTuning.SOUND_FLIGHT * SoundTuning.SOUND_MASTER);
            final List<Heard> after = track.play(0.0, 0.0, 1.0);
            assertEquals(1L, after.stream().filter(Heard::isLife).count());
            assertTrue(after.stream().filter(Heard::isLife).allMatch(sound -> sound.name() != SoundName.GULL_FLIGHT));
        }
    }

    /**
     * Test that gulls in the view cry now and then, with some time between two cries.
     */
    @Test
    void testCries()
    {
        try (SoundTrack track = new SoundTrack(GULLS_DAY, Slot.DAWN))
        {
            final List<Integer> cries = track.play(0.0, 0.0, 90.0)
                                             .stream()
                                             .filter(Heard::isLife)
                                             .map(Heard::step)
                                             .toList();
            assertTrue(cries.size() >= 90.0 / LifeTuning.CRY_MAX - 1.0, cries.toString());
            for (int cry = 1; cry < cries.size(); cry++)
            {
                assertTrue(cries.get(cry) - cries.get(cry - 1) >= LifeTuning.CRY_MIN * Game.RATE - 1.0,
                           cries.toString());
            }
        }
    }

    /**
     * Test that a dolphin is heard once each time its tail comes down, by a player near enough.
     */
    @Test
    void testSplash()
    {
        try (SoundTrack track = new SoundTrack(DOLPHINS_DAY, Slot.MORNING))
        {
            final LifeDolphins dolphins = track.getScene().getLife().getDolphins();
            assertTrue(dolphins.isThere());
            int near = 0;
            int splashes = 0;
            for (int step = 0; step < 120 * Game.RATE; step++)
            {
                track.step(0.0, step < 10 * Game.RATE ? 1.0 : 0.0);
                for (int rank = 0; rank < dolphins.getCount(); rank++)
                {
                    final LifeDolphin dolphin = dolphins.getDolphin(rank);
                    final Surfer surfer = track.getScene().getSurfer();
                    final boolean close = dolphin.getBody().getDistance(surfer.getX(), surfer.getY())
                                          < LifeTuning.SPLASH_NEAR;
                    final int before = splashes;
                    splashes = getSplashes(dolphins);
                    near += splashes > before && close ? 1 : 0;
                }
            }
            assertTrue(near > 0);
            assertEquals(near,
                         track.getHeard().stream().filter(sound -> sound.name() == SoundName.SPLASH_SMALL).count());
        }
    }

    /**
     * Get the number of splashes of all the dolphins.
     * 
     * @param dolphins The dolphins.
     * @return The number.
     */
    private static int getSplashes(LifeDolphins dolphins)
    {
        int splashes = 0;
        for (int rank = 0; rank < LifeTuning.DOLPHIN_MAX; rank++)
        {
            splashes += dolphins.getDolphin(rank).getSplashes();
        }
        return splashes;
    }

    /**
     * Test that the dolphins drawn are those counted in the view, under the waves.
     */
    @Test
    void testDolphins()
    {
        try (FirstScene scene = create(DOLPHINS_DAY, Slot.MORNING))
        {
            int seen = 0;
            for (int step = 0; step < 90 * Game.RATE && seen < 50; step++)
            {
                step(scene, 0.0, 0.0);
                if (scene.getDolphins() > 0)
                {
                    seen++;
                    assertTrue(find(scene, DOLPHINS).size() >= scene.getDolphins());
                }
            }
            assertEquals(50, seen);
        }
    }
}
