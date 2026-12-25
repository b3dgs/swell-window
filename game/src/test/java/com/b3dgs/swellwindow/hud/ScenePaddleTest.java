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
package com.b3dgs.swellwindow.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WavePainter;

/**
 * Test the paddle-out in {@link FirstScene}: the waves drawn are those that take the player.
 */
final class ScenePaddleTest
{
    /** Longest time to the outer limit, in steps. */
    private static final int LONGEST = 120 * Game.RATE;
    /** Largest distance between the foam drawn and the rule, in meters: the pixels and the columns are 0.5 and 2. */
    private static final double FOAM = 1.5;
    /** The rows of the foam fronts in the sheet of the waves. */
    private static final int FRONTS = 8 * WavePainter.ROWS;
    /** The row of the crest in its strip. */
    private static final int CREST = 18;
    /** Distance from the shoreline of the outer limit of the player, in meters. */
    private static final double LINEUP = SeaTuning.SEA_LIMIT;

    /**
     * Play toward the outer limit at the best moments.
     * 
     * @param robot The robot.
     * @return The state of the player at each step.
     */
    private static List<List<Object>> playBest(PaddleRobot robot)
    {
        final List<List<Object>> steps = new ArrayList<>();
        final Surfer surfer = robot.getSurfer();
        for (int step = 0; step < LONGEST && surfer.getY() < LINEUP; step++)
        {
            robot.playBest();
            steps.add(List.of(surfer.getState(),
                              Double.valueOf(surfer.getX()),
                              Double.valueOf(surfer.getY()),
                              Double.valueOf(surfer.getEnergy().getEndurance().getLevel()),
                              Double.valueOf(robot.getScene().getViewY()),
                              robot.getHud().getGauge(),
                              robot.getHud().getCorner(),
                              robot.getHud().getPainter().getTexts()));
        }
        return steps;
    }

    /**
     * Get the distance from the shoreline of the foam front drawn over the player.
     * 
     * @param robot The robot, its view at rest on whole pixels.
     * @param frame The commands of the frame.
     * @return The distances of the fronts in the column of the player, in meters.
     */
    private static List<Double> findFronts(PaddleRobot robot, List<RecordedCommand> frame)
    {
        final BeachView view = robot.getScene().getView();
        final double column = view.toScreenX(robot.getSurfer().getX());
        final List<Double> fronts = new ArrayList<>();
        for (final RecordedCommand command : frame)
        {
            final double zoom = command.getViewport().zoom();
            final double left = command.getViewport().x() + command.getX() * zoom;
            final int strip = command.getSourceY();
            // the sheet of the waves is the only one as tall
            if (robot.getBackend().getTextureHeight(command.getTexture()) == 1072
                && strip >= FRONTS
                && strip < 2 * FRONTS
                && column >= left
                && column < left + command.getSourceWidth() * zoom)
            {
                final int cut = strip % WavePainter.ROWS;
                final double row = command.getViewport().y() + (command.getY() + CREST - cut) * zoom;
                fronts.add(Double.valueOf(view.toY(row)));
            }
        }
        return fronts;
    }

    /**
     * Assert that a foam front is drawn on the player.
     * 
     * @param robot The robot.
     * @param away The largest distance, in meters.
     */
    private static void assertFoam(PaddleRobot robot, double away)
    {
        final double y = robot.getSurfer().getY();
        final List<Double> fronts = findFronts(robot, robot.draw());
        assertTrue(fronts.stream().anyMatch(front -> Math.abs(front.doubleValue() - y) <= away), y + " " + fronts);
    }

    /**
     * Pass the first wave of the day with larger ones, whose foam ends just where it meets the player.
     * 
     * @param robot The robot.
     */
    private static void passFirst(PaddleRobot robot)
    {
        while (robot.getMet().isEmpty() || robot.getSurfer().getWave().isPresent())
        {
            robot.playBest();
        }
    }

    /**
     * Test that the best presses pass every wave up to the outer limit, by dives then by a board thrown away, and that
     * the same script gives the same run again.
     */
    @Test
    void testBest()
    {
        final List<List<Object>> steps;
        try (PaddleRobot robot = PaddleRobot.big())
        {
            steps = playBest(robot);
            assertTrue(robot.getSurfer().getY() >= LINEUP);
            assertEquals(List.of(SurferState.DIVING, SurferState.DIVING, SurferState.BAILING),
                         robot.getMet().stream().map(PaddleResult::state).toList());
            assertTrue(robot.getMet().stream().allMatch(result -> result.quality() > 0.9), robot.getMet().toString());
            assertTrue(robot.getSurfer().getEnergy().getEndurance().getLevel() > EnergyTuning.ENERGY_TANK / 2.0);
            assertFalse(robot.getScene().isExhausted());
        }
        try (PaddleRobot robot = PaddleRobot.big())
        {
            assertEquals(steps, playBest(robot));
        }
    }

    /**
     * Test that without a press the player tumbles, goes back with the foam and loses energy, the view following it
     * close and without a jump.
     */
    @Test
    void testTumble()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            final Surfer surfer = robot.getSurfer();
            final BeachView view = robot.getScene().getView();
            passFirst(robot);
            robot.goToGauge();
            final double energy = surfer.getEnergy().getEndurance().getLevel();
            robot.goUntil(SurferState.TUMBLING);
            final double start = surfer.getY();
            double row = view.toScreenY(surfer.getY());
            double lowest = start;
            while (surfer.getState() == SurferState.TUMBLING)
            {
                robot.step(1.0, false, false);
                final double next = view.toScreenY(surfer.getY());
                assertEquals(row, next, 3.0);
                assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom());
                row = next;
                lowest = Math.min(lowest, surfer.getY());
            }
            assertTrue(lowest < start - 2.0, start + " to " + lowest);
            assertTrue(surfer.getEnergy().getEndurance().getLevel() < energy - EnergyTuning.ENERGY_TUMBLE_MIN);
            assertFalse(surfer.getLastPass().orElseThrow().isPassed());
        }
    }

    /**
     * Test that the foam drawn is the one of the rule: its front is on the player at the best moment of the gauge, and
     * goes with it for the first half of the tumble. It never leaves the player in place.
     */
    @Test
    void testFoam()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            final Surfer surfer = robot.getSurfer();
            final SlotWaves waves = robot.getScene().getWaves();
            passFirst(robot);
            for (int wave = 0; wave < 2; wave++)
            {
                final TimedAction gauge = robot.goToGauge();
                while (gauge.getCursor() < gauge.getBest())
                {
                    robot.step(1.0, false, false);
                }
                final PaddleWave met = surfer.getWave().orElseThrow();
                assertEquals(waves.getPlayed(), met.arrival(), 2.0 * PaddleRobot.STEP);
                assertFoam(robot, FOAM);

                robot.goUntil(SurferState.TUMBLING);
                int carried = 0;
                final double half = surfer.getLastPass().orElseThrow().seconds() / 2.0;
                while (surfer.getState() == SurferState.TUMBLING)
                {
                    robot.step(1.0, false, false);
                    assertTrue(surfer.getState() != SurferState.TUMBLING || surfer.isMoving());
                    // once caught again, until it goes on without the player
                    if (surfer.getStateTime() > 0.5 && surfer.getStateTime() < half)
                    {
                        assertFoam(robot, FOAM);
                        carried++;
                    }
                }
                assertTrue(carried > Game.RATE / 4, "carried " + carried);
            }
        }
    }

    /**
     * Test the frames of the passes in the scene: the dive goes under the foam and out of it, at any moment of the
     * press, the tumble and the board thrown away go on over it.
     */
    @Test
    void testFrames()
    {
        final RecordingBackend textures = new RecordingBackend();
        final SheetGroup group = new SheetGroup(new ImageCache(Game.createResources(), textures));
        final SpriteSheet sheet = new SheetLoader(Game.createResources()).load(group,
                                                                               new ResourceKey("sprites/surfer.json"));
        for (final boolean early : new boolean[] {true, false})
        {
            try (PaddleRobot robot = PaddleRobot.big())
            {
                final TimedAction gauge = robot.goToGauge();
                final double window = gauge.getEnd() - gauge.getBest();
                robot.press(gauge, gauge.getBest() + (early ? -0.9 : 0.8) * window);
                final double arrival = robot.getSurfer().getWave().orElseThrow().arrival();
                assertSame(SurferState.DIVING, robot.getSurfer().getState());
                final List<Integer> cells = new ArrayList<>();
                while (robot.getSurfer().getState() == SurferState.DIVING)
                {
                    final int cell = findCell(robot, sheet);
                    cells.add(Integer.valueOf(cell));
                    final boolean under = cell == sheet.getAnimation("dive_up").getFrame(1);
                    assertEquals(under, isUnderFoam(robot));
                    final double since = robot.getScene().getWaves().getPlayed() - arrival;
                    assertTrue(!early || under || since < 0.0 || since > 0.3, "since " + since);
                    robot.step(1.0, false, false);
                }
                assertEquals(toList(sheet.getAnimation("dive_up")), cells.stream().distinct().toList());

                robot.goUntil(SurferState.TUMBLING);
                assertTrue(toList(sheet.getAnimation("tumble")).contains(Integer.valueOf(findCell(robot, sheet))));
                assertFalse(isUnderFoam(robot));
            }
        }
        try (PaddleRobot robot = PaddleRobot.big())
        {
            while (robot.getSurfer().getState() != SurferState.BAILING)
            {
                robot.playBest();
            }
            assertTrue(toList(sheet.getAnimation("bail_up")).contains(Integer.valueOf(findCell(robot, sheet))));
            assertFalse(isUnderFoam(robot));
        }
        group.release();
    }

    /**
     * Get the cells of an animation.
     * 
     * @param animation The animation.
     * @return The cells.
     */
    private static List<Integer> toList(Animation animation)
    {
        final List<Integer> cells = new ArrayList<>();
        for (int index = 0; index < animation.getFrameCount(); index++)
        {
            cells.add(Integer.valueOf(animation.getFrame(index)));
        }
        return cells;
    }

    /**
     * Find the drawing of the player.
     * 
     * @param robot The robot.
     * @param frame The commands of the frame.
     * @return Its rank in the frame.
     */
    private static int findPlayer(PaddleRobot robot, List<RecordedCommand> frame)
    {
        int found = -1;
        for (int rank = 0; rank < frame.size(); rank++)
        {
            // the sheet of the player: 20 cells of 48 pixels by 9
            final int texture = frame.get(rank).getTexture();
            if (robot.getBackend().getTextureWidth(texture) == 1152 && robot.getBackend().getTextureHeight(texture) == 432)
            {
                assertEquals(-1, found);
                found = rank;
            }
        }
        return found;
    }

    /**
     * Get the cell of the player drawn.
     * 
     * @param robot The robot.
     * @param sheet The sheet of the player.
     * @return The cell.
     */
    private static int findCell(PaddleRobot robot, SpriteSheet sheet)
    {
        final List<RecordedCommand> frame = robot.draw();
        final RecordedCommand command = frame.get(findPlayer(robot, frame));
        return command.getSourceY() / sheet.getCellHeight() * sheet.getColumns()
               + command.getSourceX() / sheet.getCellWidth();
    }

    /**
     * Check if foam is drawn over the player.
     * 
     * @param robot The robot.
     * @return <code>true</code> if the waves are drawn after it.
     */
    private static boolean isUnderFoam(PaddleRobot robot)
    {
        final List<RecordedCommand> frame = robot.draw();
        return frame.subList(findPlayer(robot, frame), frame.size())
                    .stream()
                    .anyMatch(command -> robot.getBackend().getTextureHeight(command.getTexture()) == 1072);
    }

    /**
     * Test that the repeated presses raise the rate and the speed, and that an action held counts once.
     */
    @Test
    void testSprint()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final Surfer surfer = robot.getSurfer();
            robot.goUntil(SurferState.PADDLING);
            robot.step(1.0, false, false);
            final double speed = surfer.getSpeed();
            assertEquals(0.0, surfer.getSprintRate());

            for (int step = 0; step < Game.RATE; step++)
            {
                robot.step(1.0, false, step % (int) (Game.RATE / Tuning.SPRINT_RATE) == 0);
            }
            assertEquals(Tuning.SPRINT_RATE, surfer.getSprintRate());
            assertEquals(speed + (Tuning.SPRINT_FACTOR - 1.0) * Tuning.PLAYER_PADDLE_SPEED, surfer.getSpeed(), 1.0);
            assertEquals(HudCorner.Burst.MARKS, robot.getHud().getCorner().orElseThrow().burst().rate());
        }
    }

    /**
     * Test that a player that lost all its energy is told to be exhausted, and can no more dive.
     */
    @Test
    void testExhausted()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            robot.goUntil(SurferState.PADDLING);
            final Surfer surfer = robot.getSurfer();
            surfer.getEnergy().spend(EnergyTuning.ENERGY_TANK);
            robot.step(1.0, false, false);
            assertTrue(robot.getScene().isExhausted());
            final HudCorner corner = robot.getHud().getCorner().orElseThrow();
            assertEquals(0, corner.bar().width());
            assertTrue(corner.bar().low());
            assertSame(HudHint.EXHAUSTED, corner.note().hint());

            robot.goUntil(SurferState.TUMBLING);
            assertTrue(robot.getHud().getGauge().isEmpty());
            assertSame(HudHint.EXHAUSTED, robot.getHud().getCorner().orElseThrow().note().hint());

            surfer.getEnergy().getEndurance().recover(EnergyTuning.ENERGY_TANK);
            robot.step(1.0, false, false);
            assertFalse(robot.getScene().isExhausted());
            // nothing to press any more in the wave that took it
            assertNotSame(HudHint.DIVE, robot.getHud().getCorner().orElseThrow().note().hint());
        }
    }
}
