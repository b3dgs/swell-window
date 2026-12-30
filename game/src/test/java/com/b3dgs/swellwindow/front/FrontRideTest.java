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
package com.b3dgs.swellwindow.front;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.ride.RidePilot;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.Rider;
import com.b3dgs.swellwindow.scene.FrontScript;
import com.b3dgs.swellwindow.scene.FrontView;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.ScreenTexts;

/**
 * Test what {@link FrontView} shows of the manoeuvres and of the ends of the rides.
 */
final class FrontRideTest
{
    /** The longest ride played, in seconds. */
    private static final double LONGEST = 30.0;

    /**
     * Test the poses: each has its cells to both sides in the sheet, and each manoeuvre has the one of its name.
     */
    @Test
    void testPoses()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            final Set<Integer> cells = new HashSet<>();
            int count = 0;
            for (final FrontPose pose : FrontPose.values())
            {
                final FrontPiece piece = script.pieces.get(pose);
                for (int rank = 0; rank < piece.right().getFrameCount(); rank++)
                {
                    cells.add(Integer.valueOf(piece.right().getFrame(rank)));
                    cells.add(Integer.valueOf(piece.left().getFrame(rank)));
                    count += 2;
                }
            }
            assertEquals(count, cells.size());
        }
        assertEquals("bottom-turn_right", FrontPose.of(Manoeuvre.BOTTOM_TURN).getName(false));
        assertEquals("cutback_left", FrontPose.of(Manoeuvre.CUTBACK).getName(true));
        assertEquals("top-turn_left", FrontPose.of(Manoeuvre.CARVE).getName(true));
        assertEquals("top-turn_right", FrontPose.of(Manoeuvre.SNAP).getName(false));
        assertEquals("floater_right", FrontPose.of(Manoeuvre.FLOATER).getName(false));
        assertEquals("tube_right", FrontPose.of(Manoeuvre.TUBE).getName(false));
        assertEquals("air_left", FrontPose.of(Manoeuvre.AERIAL).getName(true));
    }

    /**
     * Start a ride to test its take-off.
     * 
     * @param kind What is ridden.
     * @param side The side the wave opens to.
     * @return The ride, just started.
     */
    private static FrontScript takeOff(RideKind kind, PeelSide side)
    {
        return switch (kind)
        {
            case FACE -> new FrontScript(side, FrontScript.TYPICAL, 1.0);
            case FOAM -> FrontScript.foam(side);
            case SWELL -> FrontScript.swell(side);
        };
    }

    /**
     * Test the take-off, the same on a face, in the foam and on a swell: each of its cells in its order as the ride goes
     * on, the surfer that keeps its side whatever the player asks, its board under it, then the pose of the line.
     * 
     * @param kind What is ridden.
     */
    @ParameterizedTest
    @EnumSource
    void testTakeOff(RideKind kind)
    {
        for (final PeelSide side : List.of(PeelSide.LEFT, PeelSide.RIGHT))
        {
            try (FrontScript script = takeOff(kind, side))
            {
                assertSame(kind, script.view.getWave().getRidden());
                final boolean left = script.view.isLeft();
                final Animation cells = script.pieces.get(FrontPose.POPUP).getAnimation(left);
                assertEquals(FrontTuning.POPUP_SECONDS,
                             cells.getFrameCount() * cells.getFrameDuration(0),
                             1.0E-9);
                final List<Integer> shown = new ArrayList<>();
                final FrontSurfer surfer = script.view.getSurfer();
                while (surfer.getPose() == FrontPose.POPUP)
                {
                    final Integer cell = Integer.valueOf(surfer.getCell());
                    if (shown.isEmpty() || !shown.get(shown.size() - 1).equals(cell))
                    {
                        shown.add(cell);
                    }
                    script.play(FrontScript.STEP, ride -> new RideInput(left ? 0.3 : -0.3, 0.0, false, false));
                }
                assertEquals(IntStream.range(0, cells.getFrameCount()).mapToObj(cells::getFrame).toList(), shown);
                assertEquals(FrontTuning.POPUP_SECONDS, script.ride.getTime(), 2.0 * FrontScript.STEP);
                assertFalse(script.ride.isOver());
            }
        }
    }

    /**
     * Test a view started in the middle of a take-off: it shows the part of it the ride is at.
     */
    @Test
    void testTakeOffSwitch()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 1.0))
        {
            script.play(FrontTuning.POPUP_SECONDS / 2.0, FrontScript.trim());
            final int cell = script.view.getSurfer().getCell();
            script.view.start(script.ride, RideSea.GLASSY);
            assertSame(FrontPose.POPUP, script.view.getSurfer().getPose());
            assertEquals(cell, script.view.getSurfer().getCell());
        }
    }

    /**
     * Test the manoeuvres of a ride of an expert: the pose of each while it is on, its cell the one of the part done,
     * its spray after a turn at the top and a flight, and the way back to the pose of the line.
     */
    @Test
    void testManoeuvres()
    {
        final Set<Manoeuvre> seen = EnumSet.noneOf(Manoeuvre.class);
        final Set<Manoeuvre> sprays = EnumSet.noneOf(Manoeuvre.class);
        final Set<FrontPose> free = EnumSet.noneOf(FrontPose.class);
        try (FrontScript script = new FrontScript(PeelSide.LEFT, new Swell(1.6, 12.0, 0.0), 1.0))
        {
            while (!script.ride.isOver())
            {
                script.play(FrontScript.STEP, FrontScript.pilot(0.3, FrontScript::getLip, true));
                final FrontSurfer surfer = script.view.getSurfer();
                final Animation animation = script.pieces.get(surfer.getPose()).right();
                assertTrue(FrontScript.has(animation, surfer.getCell()));
                if (script.ride.getManoeuvre().isPresent())
                {
                    final Manoeuvre manoeuvre = script.ride.getManoeuvre().get();
                    seen.add(manoeuvre);
                    assertSame(FrontPose.of(manoeuvre), surfer.getPose());
                    if (!script.find(script.render(1.0), "spray spray_right").isEmpty())
                    {
                        sprays.add(manoeuvre);
                    }
                    assertTimed(script, animation);
                }
                else
                {
                    free.add(surfer.getPose());
                }
            }
        }
        assertEquals(EnumSet.of(Manoeuvre.CARVE, Manoeuvre.SNAP, Manoeuvre.AERIAL), seen);
        assertEquals(EnumSet.of(Manoeuvre.CARVE, Manoeuvre.SNAP, Manoeuvre.AERIAL), sprays);
        assertTrue(free.containsAll(EnumSet.of(FrontPose.POPUP, FrontPose.TRIM, FrontPose.PUMP, FrontPose.CLIMB)));
    }

    /**
     * Test the cutback: the surfer turns to the other side, goes back toward the foam that comes near, then turns to
     * its side again, and the trail of its board shows the turn.
     * 
     * @param side The side ridden.
     */
    @ParameterizedTest
    @EnumSource(names =
    {
        "LEFT", "RIGHT"
    })
    void testCutback(PeelSide side)
    {
        try (FrontScript script = new FrontScript(side, FrontScript.TYPICAL, 1.0))
        {
            // only the shoulder has room for it, and only the pumping leads there
            final Function<Ride, RideInput> pressing = FrontScript.pilot(3.0, ride -> Double.valueOf(0.5), true);
            final Function<Ride, RideInput> waiting = FrontScript.pilot(3.0, ride -> Double.valueOf(0.5), false);
            final Function<Ride, RideInput> pilot = ride ->
            {
                final boolean offered = ride.getOffer().filter(Manoeuvre.CUTBACK::equals).isPresent();
                return (offered ? pressing : waiting).apply(ride);
            };
            while (script.ride.getManoeuvre().filter(Manoeuvre.CUTBACK::equals).isEmpty())
            {
                script.play(FrontScript.STEP, pilot);
                assertFalse(script.ride.isOver());
            }
            final double first = script.view.getWave().getScroll(1.0);
            final double edge = script.view.getWave().getEdge(1.0);
            double far = first;
            double back = 0.0;
            double near = edge;
            long cuts = 0L;
            final List<Boolean> sides = new ArrayList<>();
            while (script.ride.getManoeuvre().isPresent())
            {
                final FrontCell shown = FrontCell.getCutback(script.ride.getProgress());
                assertTrue(FrontScript.has(script.pieces.get(shown.pose())
                                                        .getAnimation(script.view.isLeft() != shown.back()),
                                           script.view.getSurfer().getCell()));
                if (sides.isEmpty() || sides.get(sides.size() - 1).booleanValue() != shown.back())
                {
                    sides.add(Boolean.valueOf(shown.back()));
                }
                script.play(FrontScript.STEP, pilot);
                far = Math.max(far, script.view.getWave().getScroll(1.0));
                back = Math.max(back, far - script.view.getWave().getScroll(1.0));
                near = Math.max(near, script.view.getWave().getEdge(1.0));
                cuts += countCuts(script);
            }
            // the trail ends in a point where the board turned back
            assertTrue(cuts > 0L);
            assertEquals(List.of(Boolean.FALSE, Boolean.TRUE, Boolean.FALSE), sides);
            assertTrue(back > 7.0 * FrontTuning.METER, "back " + back);
            assertTrue(near > edge + 5.0 * FrontTuning.METER, near + " from " + edge);
            assertFalse(script.ride.isOver());
        }
    }

    /**
     * Test the pumping: each good push throws a spray, and the surfer goes from the pose down the face to the one up it;
     * a surfer held by the pocket throws none, and has the foam in the picture right behind it.
     */
    @Test
    void testPump()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            script.play(6.0, FrontScript.trim());
            assertTrue(script.find(script.render(1.0), "spray spray_right").isEmpty());
            final double held = FrontTuning.SURFER - script.view.getWave().getEdge(1.0);
            assertTrue(held > 0.0 && held < 5.0 * FrontTuning.METER, "held " + held);
            final Set<FrontPose> poses = EnumSet.noneOf(FrontPose.class);
            int sprays = 0;
            while (script.ride.getTime() < 10.0)
            {
                final int pushes = script.ride.getPace().getPushes();
                script.play(FrontScript.STEP, ride -> new RideInput(0.0, RidePilot.pump(ride), false, false));
                poses.add(script.view.getSurfer().getPose());
                if (script.ride.getPace().getPushes() > pushes)
                {
                    sprays++;
                    assertEquals(1, script.find(script.render(1.0), "spray spray_right").size());
                }
            }
            assertTrue(sprays > 3, "sprays " + sprays);
            assertTrue(poses.containsAll(EnumSet.of(FrontPose.PUMP, FrontPose.CLIMB)), poses.toString());
            assertTrue(FrontTuning.SURFER - script.view.getWave().getEdge(1.0) > 2.0 * held);
        }
    }

    /**
     * Count the columns of the trail of the board that are cut.
     * 
     * @param script The ride.
     * @return The number of columns.
     */
    private static long countCuts(FrontScript script)
    {
        return script.render(1.0)
                     .stream()
                     .filter(command -> script.getName(command).startsWith("spray trail"))
                     .filter(command -> command.getSourceHeight() < 32)
                     .count();
    }

    /**
     * Test that the water in front of the wave stays at its row whatever the foot of the wave does over it, and that
     * the trail of a surfer that goes straight on is whole.
     */
    @Test
    void testFlat()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 1.0))
        {
            final Set<Float> rows = new HashSet<>();
            int pieces = 0;
            for (int second = 0; second < 4; second++)
            {
                script.play(1.0, FrontScript.trim());
                assertEquals(0L, countCuts(script));
                for (final RecordedCommand water : script.find(script.render(1.0), "water trough"))
                {
                    rows.add(Float.valueOf(water.getY() - water.getSourceY() % 64 * water.getScaleY()));
                    pieces++;
                }
            }
            assertTrue(pieces > 8, "pieces " + pieces);
            assertEquals(1, rows.size(), rows.toString());
        }
    }

    /**
     * Test the ride in the foam: the foam over the whole picture without any lip, lower and lower, a surfer at its foot
     * that turns to the side it goes to, then the wave that goes down at the shore.
     * 
     * @param side The side the wave opens to.
     */
    @ParameterizedTest
    @EnumSource(names =
    {
        "LEFT", "RIGHT"
    })
    void testFoam(PeelSide side)
    {
        try (FrontScript script = FrontScript.foam(side))
        {
            final FrontWave wave = script.view.getWave();
            assertTrue(wave.isInFoam());
            final double wall = wave.getWall(1.0);
            script.play(FrontTuning.POPUP_SECONDS + 0.5, ride -> new RideInput(1.0, 1.0, true, false));
            assertEquals("surfer trim_right", script.getName(getSurfer(script)));
            script.play(1.5, ride -> new RideInput(-1.0, 1.0, true, false));
            assertEquals("surfer trim_left", script.getName(getSurfer(script)));
            assertTrue(wave.getWall(1.0) < wall);
            final List<RecordedCommand> frame = script.render(1.0);
            assertTrue(frame.stream().map(script::getName).noneMatch(name -> name.startsWith("lip")), "a lip");
            assertFalse(script.find(frame, "foam body").isEmpty());
            assertTrue(script.view.getRow() > (FrontTuning.TROUGH - 40.0) * FrontTuning.ZOOM);
            while (!script.view.isOver())
            {
                script.play(FrontScript.STEP, ride -> RideInput.NONE);
                assertTrue(wave.getEdge(1.0) > FrontTuning.WIDTH);
            }
            assertSame(FrontPose.TRIM, script.view.getSurfer().getPose());
        }
    }

    /**
     * Test the ride on a swell: a low and smooth face, without lip, foam nor tube, whatever the player presses, a surfer
     * that turns to the side it goes to, then the swell that goes down and leaves it.
     * 
     * @param side The side the wave opens to.
     */
    @ParameterizedTest
    @EnumSource(names =
    {
        "LEFT", "RIGHT"
    })
    void testSwell(PeelSide side)
    {
        try (FrontScript script = FrontScript.swell(side))
        {
            final FrontWave wave = script.view.getWave();
            assertFalse(wave.isInFoam());
            assertFalse(wave.isOnFace());
            assertTrue(wave.getWall(1.0) < FrontTuning.WALL_BASE + FrontTuning.WALL_METER);
            assertSmooth(script);
            script.play(1.5, ride -> new RideInput(1.0, 1.0, true, false));
            assertEquals("surfer trim_right", script.getName(getSurfer(script)));
            assertSmooth(script);
            script.play(2.0, ride -> new RideInput(-1.0, 1.0, true, false));
            assertEquals("surfer trim_left", script.getName(getSurfer(script)));
            assertSmooth(script);
            final double wall = wave.getWall(1.0);
            while (!script.view.isOver())
            {
                script.play(FrontScript.STEP, ride -> RideInput.NONE);
            }
            assertTrue(script.ride.getRecord().orElseThrow().end().isOnSwell());
            assertSame(FrontPose.TRIM, script.view.getSurfer().getPose());
            assertTrue(wave.getWall(1.0) < wall);
            assertSmooth(script);
        }
    }

    /**
     * Assert that a frame shows a swell: its face over the whole picture, and nothing of a wave that breaks.
     * 
     * @param script The ride.
     */
    private static void assertSmooth(FrontScript script)
    {
        final List<RecordedCommand> frame = script.render(1.0);
        final List<String> names = frame.stream().map(script::getName).toList();
        assertTrue(names.stream().noneMatch(name -> name.startsWith("lip")), "a lip");
        assertTrue(names.stream().noneMatch(name -> name.startsWith("foam")), "some foam");
        assertTrue(names.stream().anyMatch(name -> name.startsWith("face")), names.toString());
    }

    /**
     * Get the piece of the surfer in the next frame.
     * 
     * @param script The ride.
     * @return The piece.
     */
    private static RecordedCommand getSurfer(FrontScript script)
    {
        return script.render(1.0)
                     .stream()
                     .filter(command -> script.getName(command).startsWith("surfer"))
                     .findFirst()
                     .orElseThrow();
    }

    /**
     * Assert that a turn or a flight shows the part of it the rules have done.
     * 
     * @param script The ride, a manoeuvre on.
     * @param animation The animation of the pose.
     */
    private static void assertTimed(FrontScript script, Animation animation)
    {
        if (script.view.getSurfer().getPose().isTimed())
        {
            final int count = animation.getFrameCount();
            final int rank = Math.min(count - 1, (int) (script.ride.getProgress() * count));
            assertEquals(animation.getFrame(rank), script.view.getSurfer().getCell());
        }
    }

    /**
     * Test the tube: the face takes the height of one the tube is drawn for, its inside is under the surfer and its lip
     * over it, the foam comes behind the surfer, and all goes back as it was.
     * 
     * @param side The side ridden.
     */
    @ParameterizedTest
    @EnumSource(names =
    {
        "LEFT", "RIGHT"
    })
    void testTube(PeelSide side)
    {
        try (FrontScript script = new FrontScript(side, FrontScript.HOLLOW, 1.0))
        {
            final FrontWave wave = script.view.getWave();
            final double wall = getSize(script);
            final Function<Ride, RideInput> pilot = FrontScript.pilot(0.5, ride -> Double.valueOf(0.45), true);
            while (script.ride.getManoeuvre().filter(Manoeuvre.TUBE::equals).isEmpty())
            {
                script.play(FrontScript.STEP, pilot);
                assertFalse(script.ride.isOver());
            }
            // it opens little by little, as the surfer goes to its place in it
            script.play(FrontTuning.TUBE_SECONDS / 2.0, pilot);
            assertEquals(0.5, wave.getTube(1.0), 0.05);
            script.play(FrontTuning.TUBE_SECONDS / 2.0, pilot);
            assertSame(FrontKind.HOLLOW, wave.getKind());
            assertEquals(1.0, wave.getTube(1.0));
            assertEquals(FrontTuning.TUBE_WALLS.get(FrontWave.getTubeRank(wall)).doubleValue(), wave.getWall(1.0));
            assertEquals(FrontTuning.SURFER - FrontTuning.TUBE_PLACE * wave.getWall(1.0), wave.getEdge(1.0), 1.0E-6);
            final List<RecordedCommand> frame = script.render(1.0);
            int surfer = 0;
            while (!script.getName(frame.get(surfer)).startsWith("surfer"))
            {
                surfer++;
            }
            final List<RecordedCommand> under = frame.subList(0, surfer);
            assertEquals(script.getName(frame.get(surfer)).replace("surfer", "board"),
                         script.getName(frame.get(surfer + 1)));
            final List<RecordedCommand> over = frame.subList(surfer + 2, frame.size());
            assertFalse(script.find(under, "tube").isEmpty());
            assertFalse(over.isEmpty());
            assertEquals(over.size(), script.find(over, "tube").size());
            while (script.ride.getManoeuvre().isPresent())
            {
                script.play(FrontScript.STEP, pilot);
            }
            script.play(FrontTuning.TUBE_CLOSE_SECONDS, pilot);
            assertEquals(0.0, wave.getTube(1.0));
        }
    }

    /**
     * Test the closest faces with a tube.
     */
    @Test
    void testTubeRank()
    {
        assertEquals(0, FrontWave.getTubeRank(40.0));
        assertEquals(0, FrontWave.getTubeRank(119.0));
        assertEquals(1, FrontWave.getTubeRank(121.0));
        assertEquals(4, FrontWave.getTubeRank(FrontTuning.WALL_MAX));
    }

    /**
     * Test a flight over a tall wave: the picture goes down, so the surfer stays in it.
     */
    @Test
    void testAir()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.BIG, 1.0))
        {
            final Function<Ride, RideInput> pilot = FrontScript.pilot(0.3, FrontScript::getLip, true);
            boolean flew = false;
            double highest = FrontTuning.HEIGHT;
            double lowest = 0.0;
            while (!script.ride.isOver())
            {
                script.play(FrontScript.STEP, pilot);
                flew |= script.ride.getManoeuvre().filter(Manoeuvre.AERIAL::equals).isPresent();
                final List<RecordedCommand> frame = script.render(1.0);
                highest = Math.min(highest, script.view.getRow() / FrontTuning.ZOOM);
                lowest = Math.max(lowest, script.find(frame, "water sky-low").get(0).getY());
            }
            assertTrue(flew);
            assertTrue(highest > 30.0, "highest " + highest);
            assertTrue(lowest > FrontTuning.HORIZON - 64.0);
            assertTrue(lowest <= FrontTuning.HORIZON - 64.0 + FrontTuning.AIR_DOWN);
        }
    }

    /**
     * Ride to an end, then to the end of the picture.
     * 
     * @param script The ride.
     * @param end The end expected.
     * @param pilot What steers.
     * @return The pieces of the first frame after the end, and those of the last one.
     */
    private static List<List<RecordedCommand>> finish(FrontScript script, RideEnd end, Function<Ride, RideInput> pilot)
    {
        while (!script.ride.isOver())
        {
            script.play(FrontScript.STEP, pilot);
            assertFalse(script.view.isOver());
            assertTrue(script.ride.getTime() < LONGEST);
        }
        assertSame(end, script.ride.getRecord().orElseThrow().end());
        script.play(FrontScript.STEP, pilot);
        final List<RecordedCommand> first = script.render(1.0);
        script.play(FrontTuning.END_SECONDS - 4.0 * FrontScript.STEP, pilot);
        assertFalse(script.view.isOver());
        assertSame(FrontPose.of(end), script.view.getSurfer().getPose());
        final List<RecordedCommand> last = script.render(1.0);
        script.play(4.0 * FrontScript.STEP, pilot);
        assertTrue(script.view.isOver());
        return List.of(first, last);
    }

    /**
     * Get the name of the last piece of a frame.
     * 
     * @param script The ride.
     * @param frame The frame.
     * @return The name.
     */
    private static String getLast(FrontScript script, List<RecordedCommand> frame)
    {
        return script.getName(frame.get(frame.size() - 1));
    }

    /**
     * Test a fall: the foam goes over the surfer, that falls, and the view of the next ride starts from nothing of it.
     */
    @Test
    void testFall()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            final List<List<RecordedCommand>> frames = finish(script,
                                                              RideEnd.CAUGHT,
                                                              ride -> new RideInput(-1.0, 0.0, false, false));
            assertTrue(script.view.getWave().getEdge(1.0) > FrontTuning.SURFER);
            assertEquals("board fall_right", getLast(script, frames.get(0)));
            // the foam covers it at the end
            assertEquals("spray ball_right", getLast(script, frames.get(1)));

            final RideSea sea = new RideSea(0.9, PeelSide.RIGHT, FrontScript.TYPICAL);
            script.view.start(sea.takeOff(new Rider(0.0, Board.FUNBOARD, 0.0)), RideSea.GLASSY);
            assertFalse(script.view.isOver());
            assertTrue(script.view.isLeft());
            assertSame(FrontPose.POPUP, script.view.getSurfer().getPose());
            assertTrue(script.find(script.render(1.0), "spray trail_left").isEmpty());
        }
    }

    /**
     * Test a wave that closes out: the foam comes from both sides.
     */
    @Test
    void testClosed()
    {
        try (FrontScript script = new FrontScript(new RideSea(0.0, PeelSide.BOTH, FrontScript.TYPICAL), 0.0))
        {
            final List<List<RecordedCommand>> frames = finish(script,
                                                              RideEnd.CLOSED,
                                                              ride -> new RideInput(FrontWave.getWay(ride),
                                                                                    0.0,
                                                                                    false,
                                                                                    false));
            assertTrue(script.view.getWave().getEdge(1.0) >= script.view.getWave().getEdgeAhead(1.0));
            assertFalse(script.find(frames.get(1), "foam edge_left").isEmpty());
            assertFalse(script.find(frames.get(1), "foam edge_right").isEmpty());
        }
    }

    /**
     * Get the height of the face of a wave where it is steep.
     * 
     * @param script The ride.
     * @return The height, in pixels.
     */
    private static double getSize(FrontScript script)
    {
        return Math.min(FrontTuning.WALL_MAX,
                        FrontTuning.WALL_BASE + FrontTuning.WALL_METER * script.ride.getWave().getHeight());
    }

    /**
     * Climb to the lip, let the move go there, then ask it again.
     * 
     * @param ride The ride.
     * @return The input.
     */
    private static RideInput goOver(Ride ride)
    {
        final boolean up = ride.getHeight() < 1.0 || ride.getTime() > 1.0;
        return new RideInput(0.0, up ? 1.0 : 0.0, false, false);
    }

    /**
     * Test that the picture ends with the ride: when a wave falls all at once, its foam is on the surfer in the picture
     * at the step the ride is over, not some time after, on a straight bar as at the end of a long ride.
     * 
     * @param shape The shape of the bank.
     */
    @ParameterizedTest
    @ValueSource(doubles =
    {
        0.0, 0.9
    })
    void testFoamOnTime(double shape)
    {
        try (FrontScript script = new FrontScript(new RideSea(shape, PeelSide.LEFT, FrontScript.TYPICAL), 0.0))
        {
            final FrontWave wave = script.view.getWave();
            while (!script.ride.isOver())
            {
                script.play(FrontScript.STEP, ride -> new RideInput(1.0, 0.0, false, false));
            }
            assertSame(RideEnd.CLOSED, script.ride.getRecord().orElseThrow().end());
            final double close = FrontWave.toPixels(1.0);
            assertTrue(wave.getEdge(1.0) > FrontTuning.SURFER - close
                       || wave.getEdgeAhead(1.0) < FrontTuning.SURFER + close,
                       wave.getEdge(1.0) + " to " + wave.getEdgeAhead(1.0));
        }
    }

    /**
     * Test a surfer that pumps too far on the shoulder: the face goes down under it before the wave leaves it behind, so
     * that the picture has nothing left to ride at that moment, and stays low to its end.
     */
    @Test
    void testBehind()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 1.0))
        {
            final FrontWave wave = script.view.getWave();
            final double size = getSize(script);
            double highest = 0.0;
            while (!script.ride.isOver())
            {
                script.play(FrontScript.STEP, ride -> new RideInput(0.0, RidePilot.pump(ride), false, false));
                highest = Math.max(highest, wave.getWall(1.0));
            }
            assertSame(RideEnd.BEHIND, script.ride.getRecord().orElseThrow().end());
            assertTrue(highest > 0.8 * size, highest + " of " + size);
            assertTrue(wave.getWall(1.0) < 0.55 * size, wave.getWall(1.0) + " of " + size);
            script.play(FrontTuning.END_SECONDS, FrontScript.trim());
            assertEquals(FrontTuning.END_FADED * size, wave.getWall(1.0), 0.01);
        }
    }

    /**
     * Test a surfer that leaves the wave: over the lip, then behind it, so under its face.
     */
    @Test
    void testLeft()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            final List<List<RecordedCommand>> frames = finish(script,
                                                              RideEnd.LEFT,
                                                              FrontRideTest::goOver);
            assertEquals("board climb_right", getLast(script, frames.get(0)));
            final List<RecordedCommand> last = frames.get(1);
            final int surfer = last.indexOf(script.find(last, "surfer climb_right").get(0));
            final String face = "face " + ScreenTexts.id(script.view.getWave().getKind()) + "_right";
            assertTrue(surfer < last.indexOf(script.find(last, face).get(0)));
        }
    }

    /**
     * Test that a view started in the middle of a ride shows the same surfer as one that has followed it, for a switch
     * during the ride.
     */
    @Test
    void testSwitch()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            script.play(4.0, FrontScript.trim());
            script.render(1.0);
            final double row = script.view.getRow();
            final double edge = script.view.getWave().getEdge(1.0);
            script.view.start(script.ride, RideSea.GLASSY);
            script.render(1.0);
            assertEquals(row, script.view.getRow());
            assertEquals(edge, script.view.getWave().getEdge(1.0), 1.0);
            assertSame(FrontPose.TRIM, script.view.getSurfer().getPose());
        }
        assertSame(FrontOption.FRONT, FrontOption.ABOVE.other());
        assertSame(FrontOption.ABOVE, FrontOption.FRONT.other());
    }

    /**
     * Test the kinds of faces, and the end of a wave that fades: its face goes down.
     */
    @Test
    void testKinds()
    {
        assertSame(FrontKind.SOFT, FrontKind.of(0.0));
        assertSame(FrontKind.STEEP, FrontKind.of(FrontTuning.SOFT));
        assertSame(FrontKind.HOLLOW, FrontKind.of(FrontTuning.HOLLOW));
        assertSame(FrontPose.TRIM, FrontPose.of(RideEnd.FADED));
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            final FrontWave wave = script.view.getWave();
            final double wall = getSize(script);
            for (int step = 0; step < Game.RATE; step++)
            {
                wave.finish(FrontScript.STEP, RideEnd.FADED, 0.0);
            }
            assertEquals(FrontTuning.END_FADED * wall, wave.getWall(1.0), 0.01);
        }
    }
}
