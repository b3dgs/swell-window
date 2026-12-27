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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.front.FrontPose;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.front.FrontWave;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * Test the ride seen from the front in the scene: which view shows, when it changes, what stays over it, and that no
 * view changes the ride.
 */
final class SceneFrontTest
{
    /** Longest time to the end of the first ride, in seconds. */
    private static final double LONGEST = 130.0;
    /** The width of the sheet of the surfer from the front, in pixels. */
    private static final int FRONT = 17 * 96;
    /** Width of the image of a board from the front, in pixels. */
    private static final int BOARD = 1736;
    /** The height of the sheet of the waves from above, in pixels. */
    private static final int WAVES = 1072;
    /** Steps of a change of view: the mist that comes, then goes. */
    private static final int CHANGE = (int) Math.ceil(2.0 * FrontTuning.MIST_SECONDS / PaddleRobot.STEP) + 2;

    /** If the switch goes down in the next step. */
    private boolean switching;

    /**
     * Create a surfer whose player can switch the view.
     * 
     * @param robot The player of the scene.
     * @return The surfer.
     */
    private SurfRobot create(PaddleRobot robot)
    {
        final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
        return new SurfRobot(robot.getScene(), (along, out, act, paddle) ->
        {
            actions.setValue(Controls.MOVE_X, along);
            actions.setValue(Controls.MOVE_Y, out);
            actions.setDigital(Controls.ACT, act, act, false);
            actions.setDigital(Controls.PADDLE, paddle, paddle, false);
            actions.setDigital(Controls.VIEW, switching, switching, false);
            switching = false;
            robot.getInput().advance(actions);
            robot.getScene().update(PaddleRobot.STEP);
            assertTrue(robot.getScene().getTime() < LONGEST, "no ride");
        });
    }

    /**
     * Get the ride that is on.
     * 
     * @param robot The player of the scene.
     * @return The ride.
     */
    private static Optional<Ride> getRide(PaddleRobot robot)
    {
        return robot.getSurfer().getRides().getRide();
    }

    /**
     * Get the rides that are over.
     * 
     * @param robot The player of the scene.
     * @return The records.
     */
    private static List<RideRecord> getRecords(PaddleRobot robot)
    {
        return robot.getSurfer().getRides().getRecords();
    }

    /**
     * Check what a frame draws: the ride from the front or the sea from above, never both, and the interface over it.
     * 
     * @param robot The player of the scene.
     * @param front <code>true</code> if the ride is seen from the front.
     */
    private static void assertDrawn(PaddleRobot robot, boolean front)
    {
        assertEquals(front, robot.getScene().isFront());
        final List<RecordedCommand> frame = robot.draw();
        int surfers = 0;
        int boards = 0;
        int waves = 0;
        for (final RecordedCommand command : frame)
        {
            if (robot.getBackend().getTextureWidth(command.getTexture()) == FRONT)
            {
                surfers++;
            }
            if (robot.getBackend().getTextureWidth(command.getTexture()) == BOARD)
            {
                boards++;
            }
            if (robot.getBackend().getTextureHeight(command.getTexture()) == WAVES)
            {
                waves++;
            }
        }
        // the surfer, then its board with its fins
        assertEquals(front ? 1 : 0, surfers);
        assertEquals(surfers, boards);
        assertEquals(front, waves == 0);
        assertTrue(frame.get(frame.size() - 1).getLayer() > LightEffects.WORLD);
        assertTrue(robot.getHud().getCorner().isPresent());
    }

    /**
     * Check that the picture from the front shows the ride of the rules as it is.
     * 
     * @param robot The player of the scene.
     * @param ride The ride.
     */
    private static void assertShown(PaddleRobot robot, Ride ride)
    {
        final FrontView view = robot.getScene().getPlayer().getFront().getView();
        assertEquals(ride.getSide() == PeelSide.RIGHT, view.isLeft());
        assertEquals(FrontWave.getWay(ride) * ride.getX() * FrontTuning.METER, view.getWave().getScroll(1.0), 1.0E-6);
        assertEquals(ride.getHeight(), view.getSurfer().getHeight());
        ride.getManoeuvre().ifPresent(on -> assertEquals(FrontPose.of(on), view.getSurfer().getPose()));
    }

    /**
     * Test that a ride is seen from above by default, all along.
     */
    @Test
    void testAbove()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final SurfRobot surf = create(robot);
            while (getRecords(robot).isEmpty())
            {
                surf.play();
                assertFalse(robot.getScene().isFront());
                getRide(robot).ifPresent(ride -> assertShown(robot, ride));
            }
            assertDrawn(robot, false);
        }
    }

    /**
     * Test a ride seen from the front: from its start, with the interface over it, the gauge on the water in front of
     * the wave; after its end the view from above comes back, over the surfer.
     */
    @Test
    void testFront()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final FirstScene scene = robot.getScene();
            scene.getPlayer().getFront().setOption(FrontOption.FRONT);
            final SurfRobot surf = create(robot);
            while (getRide(robot).isEmpty())
            {
                surf.play();
                assertFalse(scene.isFront());
            }
            for (int step = 0; step < CHANGE; step++)
            {
                surf.play();
            }
            boolean gauge = false;
            while (getRecords(robot).isEmpty())
            {
                getRide(robot).ifPresent(ride -> assertShown(robot, ride));
                assertTrue(scene.isFront());
                if (robot.getHud().getGauge().isPresent())
                {
                    gauge = true;
                    assertEquals(scene.getPlayer().getFront().getView().getGauge(),
                                 robot.getHud().getGauge().get().panel());
                }
                if (scene.getSteps() % 30 == 0)
                {
                    assertDrawn(robot, true);
                }
                surf.play();
            }
            assertTrue(gauge);
            assertDrawn(robot, true);
            final long steps = Math.round(FrontTuning.END_SECONDS / PaddleRobot.STEP) + CHANGE;
            for (long step = 0L; step < steps; step++)
            {
                surf.play();
            }
            assertDrawn(robot, false);
            final double column = scene.getView().toScreenX(robot.getSurfer().getX());
            final double row = scene.getView().toScreenY(robot.getSurfer().getY());
            assertTrue(column > 0.0 && column < Tuning.VIEW_WIDTH);
            assertTrue(row > 0.0 && row < Tuning.VIEW_HEIGHT);
        }
    }

    /**
     * Test a ride in the foam, from its start to the sand, seen from the front: the surfer goes to both sides, and
     * nothing of the wave shows but its foam.
     */
    @Test
    void testFoam()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            final FirstScene scene = robot.getScene();
            scene.getPlayer().getFront().setOption(FrontOption.FRONT);
            final SurfRobot surf = create(robot);
            while (getRide(robot).isEmpty())
            {
                surf.playFoam(0.0);
            }
            for (int step = 0; step < CHANGE; step++)
            {
                surf.playFoam(0.0);
            }
            final FrontWave wave = scene.getPlayer().getFront().getView().getWave();
            final double scroll = wave.getScroll(1.0);
            double far = 0.0;
            while (getRecords(robot).isEmpty())
            {
                assertTrue(getRide(robot).filter(Ride::isInFoam).isPresent());
                assertTrue(wave.isInFoam());
                assertTrue(wave.getEdge(1.0) > FrontTuning.WIDTH);
                assertDrawn(robot, true);
                far = Math.max(far, Math.abs(wave.getScroll(1.0) - scroll));
                surf.playFoam(far < 2.0 * FrontTuning.METER ? 1.0 : 0.0);
            }
            assertTrue(far >= 2.0 * FrontTuning.METER);
            assertTrue(getRecords(robot).get(0).manoeuvres().isEmpty());
        }
    }

    /**
     * Test a ride on a swell, on a longboard far beyond the break, seen from the front from its start: neither foam nor
     * lip, then the view from above again, over a surfer that floats.
     */
    @Test
    void testSwell()
    {
        final CareerSession plain = CareerSession.plain(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT);
        final CareerSession session = new CareerSession(plain.seed(),
                                                        plain.day(),
                                                        plain.slot(),
                                                        GearSet.complete(Board.LONGBOARD,
                                                                         Wetsuit.SUIT_2_2,
                                                                         Wetsuit.WATER_2_2),
                                                        0.0,
                                                        plain.tank(),
                                                        plain.energy(),
                                                        plain.water(),
                                                        plain.skills(),
                                                        plain.difficulty(),
                                                        null,
                                                        null);
        try (PaddleRobot robot = new PaddleRobot(session, Strings.REFERENCE, () -> false))
        {
            final FirstScene scene = robot.getScene();
            scene.getPlayer().getFront().setOption(FrontOption.FRONT);
            final SurfRobot surf = create(robot);
            while (getRide(robot).isEmpty())
            {
                surf.playSwell(0.0);
            }
            for (int step = 0; step < CHANGE; step++)
            {
                surf.playSwell(1.0);
            }
            final FrontWave wave = scene.getPlayer().getFront().getView().getWave();
            while (getRecords(robot).isEmpty())
            {
                assertTrue(getRide(robot).filter(Ride::isOnSwell).isPresent());
                assertTrue(wave.getEdge(1.0) < 0.0);
                assertDrawn(robot, true);
                surf.playSwell(0.0);
            }
            assertTrue(getRecords(robot).get(0).end().isOnSwell());
            for (int step = 0; step < 2 * Game.RATE; step++)
            {
                robot.step(0.0, 0.0, false, false);
            }
            assertDrawn(robot, false);
            assertSame(SurferState.FLOATING, robot.getSurfer().getState());
        }
    }

    /**
     * Ride a wave, and switch the view in it.
     * 
     * @param times The times in the ride of each switch, in seconds.
     * @return The rides.
     */
    private List<RideRecord> play(double... times)
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final SurfRobot surf = create(robot);
            int done = 0;
            while (getRecords(robot).isEmpty())
            {
                final double time = getRide(robot).map(Ride::getTime).orElse(Double.valueOf(-1.0)).doubleValue();
                if (done < times.length && time >= times[done])
                {
                    done++;
                    switching = true;
                }
                surf.play();
                if (done > 0 && time > times[done - 1] + CHANGE * PaddleRobot.STEP)
                {
                    assertDrawn(robot, done % 2 == 1);
                }
            }
            assertEquals(times.length, done);
            assertSame(times.length % 2 == 1 ? FrontOption.FRONT : FrontOption.ABOVE,
                       robot.getScene().getPlayer().getFront().getOption());
            return List.copyOf(getRecords(robot));
        }
    }

    /**
     * Test the switch in a ride, to the front and back, and that the ride is the same whatever the view.
     */
    @Test
    void testSwitch()
    {
        final List<RideRecord> above = play();
        assertEquals(above, play(2.0));
        assertEquals(above, play(1.0, 4.0));
    }

    /**
     * Test the mist of a change: over the view that goes then over the one that comes, under the interface.
     */
    @Test
    void testMist()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final SurfRobot surf = create(robot);
            while (getRide(robot).isEmpty())
            {
                surf.play();
            }
            switching = true;
            surf.play();
            boolean covered = false;
            for (int step = 0; step < CHANGE; step++)
            {
                final boolean before = robot.getScene().isFront();
                surf.play();
                double most = 0.0;
                for (final RecordedCommand command : robot.draw())
                {
                    if (command.getLayer() == LightEffects.WORLD && command.getAlpha() < 1.0F)
                    {
                        most = Math.max(most, command.getAlpha());
                    }
                }
                covered |= most > 0.8;
                // the views change under the thickest mist
                assertTrue(before == robot.getScene().isFront() || most == 0.0 || most > 0.8, "mist " + most);
            }
            assertTrue(covered);
            assertDrawn(robot, true);
        }
    }

    /**
     * Test the touch screen: the button of the paddle switches the view, not at the start of a ride where the last taps
     * still come, and a finger leads to its height on the face.
     */
    @Test
    void testTouch()
    {
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> true))
        {
            final SurfRobot surf = create(robot);
            while (getRide(robot).isEmpty())
            {
                surf.play();
            }
            final FrontStage stage = robot.getScene().getPlayer().getFront();
            final TouchScreen fingers = new TouchScreen(robot.getInput());
            fingers.touch(1, TouchButton.PADDLE);
            robot.advance();
            assertSame(FrontOption.ABOVE, stage.getOption());
            assertTrue(robot.getHud().getCorner().orElseThrow().touch().view());
            fingers.lift(1);
            while (getRide(robot).orElseThrow().getTime() < 1.0 + FrontTuning.SWITCH_SECONDS)
            {
                robot.advance();
            }
            fingers.touch(1, TouchButton.PADDLE);
            for (int step = 0; step < CHANGE; step++)
            {
                robot.advance();
            }
            assertSame(FrontOption.FRONT, stage.getOption());
            assertDrawn(robot, true);
            fingers.lift(1);
            final Ride ride = getRide(robot).orElseThrow();
            final double height = ride.getHeight();
            fingers.touch(0, stage.getView().getColumn(), FrontTuning.TROUGH * FrontTuning.ZOOM);
            for (int step = 0; step < Game.RATE / 3; step++)
            {
                robot.advance();
            }
            assertTrue(ride.getHeight() < height || ride.getHeight() == 0.0);
        }
    }

    /**
     * Test that a session opens with the view of the options, and that the one of its last ride is kept for the next
     * run.
     */
    @Test
    void testKept()
    {
        final MemoryProvider storage = new MemoryProvider();
        final Settings settings = Settings.open(new SaveStore(storage), new Log((level, message, error) ->
        {
            // the storage refuses nothing
        }));
        settings.setRideView(FrontOption.FRONT);
        try (PlayRobot robot = new PlayRobot(Strings.REFERENCE, new Flow(settings, new SaveSlot())))
        {
            robot.surf(Slot.DAWN);
            final FrontStage stage = robot.play.getScene().getPlayer().getFront();
            assertSame(FrontOption.FRONT, stage.getOption());
            stage.setOption(FrontOption.ABOVE);
            robot.end();
            assertSame(FrontOption.ABOVE, settings.getRideView());
            stage.setOption(FrontOption.FRONT);
        }
        assertSame(FrontOption.ABOVE, Settings.open(new SaveStore(storage), new Log((level, message, error) ->
        {
            // the storage refuses nothing
        })).getRideView());
    }
}
