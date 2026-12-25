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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.hud.Hud;
import com.b3dgs.swellwindow.hud.HudCorner;
import com.b3dgs.swellwindow.hud.HudCue;
import com.b3dgs.swellwindow.hud.HudHint;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.hud.action.HudResult;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.ui.ScreenTuning;
import com.b3dgs.swellwindow.waves.WavePainter;

/**
 * Test the ride in the scene: a player that goes out, waits in the mark, catches a wave and rides it, what is drawn of
 * it, and what the interface tells.
 */
final class SceneRideTest
{
    /** Longest time to the end of the first ride, in seconds. */
    private static final double LONGEST = 130.0;
    /** The height of the sheet of the waves, the only one as tall, in pixels. */
    private static final int WAVES = 1072;
    /** The rows of the lines and of the foam fronts in the sheet of the waves. */
    private static final int CRESTS = 16 * WavePainter.ROWS;
    /** The row of the crest in its strip. */
    private static final int CREST = 18;
    /** Largest distance between the crest drawn and the one the surfer rides, in meters: 4 pixels of the frame. */
    private static final double NEAR = 1.0;
    /** The width of the sheet of the surfer on a wave, in pixels. */
    private static final int STANCES = 23 * 48;

    /**
     * Get the rides of a session.
     * 
     * @param scene The scene.
     * @return The rides that are over.
     */
    private static List<RideRecord> getRides(FirstScene scene)
    {
        return scene.getSurfer().getRides().getRecords();
    }

    /**
     * Get the distance from the shoreline of the crests drawn in the column of the player.
     * 
     * @param robot The player.
     * @param frame The commands of the frame.
     * @return The distances, in meters.
     */
    private static List<Double> findCrests(PaddleRobot robot, List<RecordedCommand> frame)
    {
        final BeachView view = robot.getScene().getView();
        final double column = view.toScreenX(robot.getSurfer().getX());
        final List<Double> crests = new ArrayList<>();
        for (final RecordedCommand command : frame)
        {
            final double zoom = command.getViewport().zoom();
            final double left = command.getViewport().x() + command.getX() * zoom;
            if (robot.getBackend().getTextureHeight(command.getTexture()) == WAVES
                && command.getSourceY() < CRESTS
                && column >= left
                && column < left + command.getSourceWidth() * zoom)
            {
                final int cut = command.getSourceY() % WavePainter.ROWS;
                crests.add(Double.valueOf(view.toY(command.getViewport().y() + (command.getY() + CREST - cut) * zoom)));
            }
        }
        return crests;
    }

    /**
     * Check that the surfer is drawn once, at its place, by the sheet of its stances, over the waves.
     * 
     * @param robot The player.
     * @param frame The commands of the frame.
     */
    private static void assertSurfer(PaddleRobot robot, List<RecordedCommand> frame)
    {
        final BeachView view = robot.getScene().getView();
        final RecordingBackend backend = robot.getBackend();
        final List<RecordedCommand> drawn = frame.stream()
                                                 .filter(each -> backend.getTextureWidth(each.getTexture()) == STANCES)
                                                 .toList();
        assertEquals(1, drawn.size());
        final RecordedCommand surfer = drawn.get(0);
        final double zoom = surfer.getViewport().zoom();
        final double column = surfer.getViewport().x() + surfer.getX() * zoom;
        final double row = surfer.getViewport().y() + surfer.getY() * zoom;
        assertEquals(view.toScreenX(robot.getSurfer().getX()), column, 1.0);
        assertEquals(view.toScreenY(robot.getSurfer().getY()), row, 1.0);
        assertEquals(0.0F, surfer.getRotation());
    }

    /**
     * Test a session to its first ride: the player waits sitting in the mark, paddles, gets up, rides a wave for more
     * than ten seconds with a manoeuvre, all of it drawn on the crest that is drawn, and the ride is kept. The view
     * looks along the wave.
     */
    @Test
    void testRide()
    {
        final Set<RideStance> stances = EnumSet.noneOf(RideStance.class);
        try (SurfRobot surf = new SurfRobot(new PaddleRobot()))
        {
            final PaddleRobot robot = surf.getRobot();
            final FirstScene scene = robot.getScene();
            final RidePainter painter = scene.getPlayer().getRides();
            int looks = 0;
            double ahead = 0.0;
            while (getRides(scene).isEmpty())
            {
                surf.play();
                painter.getPose().getStance().ifPresent(stances::add);
                assertTrue(scene.getTime() < LONGEST, "no ride");
                final Optional<Ride> ride = robot.getSurfer().getRides().getRide();
                if (scene.getSteps() % 30 == 0
                    && ride.filter(on -> on.getTime() > RideTuning.RIDE_START_SECONDS).isPresent())
                {
                    final List<RecordedCommand> frame = robot.draw();
                    assertSurfer(robot, frame);
                    final double crest = ride.get().getY()
                                         + (1.0 - ride.get().getHeight()) * ride.get().getWave().getFaceLength();
                    final List<Double> crests = findCrests(robot, frame);
                    assertTrue(crests.stream().anyMatch(y -> Math.abs(y.doubleValue() - crest) <= NEAR),
                               crest + " " + crests);
                    final double way = ride.get().getSide() == PeelSide.LEFT ? 1.0 : -1.0;
                    ahead = way * (scene.getViewX() - robot.getSurfer().getX());
                    looks++;
                }
            }
            assertTrue(looks > 20, "looks " + looks);
            assertTrue(ahead > 20.0, "ahead " + ahead);
            final RideRecord kept = getRides(scene).get(0);
            assertTrue(kept.duration() > 10.0, kept.toString());
            assertTrue(kept.length() > 60.0, kept.toString());
            assertFalse(kept.manoeuvres().isEmpty());
            assertTrue(stances.containsAll(EnumSet.of(RideStance.SIT,
                                                      RideStance.TURN,
                                                      RideStance.POPUP,
                                                      RideStance.RIDE,
                                                      RideStance.LOW)),
                       stances.toString());
            assertTrue(stances.contains(RideStance.lean(kept.side(), true)));

            // the wave closed out: thrown off, then rolled to the inside
            assertTrue(kept.end().isInFoam());
            final double y = robot.getSurfer().getY();
            surf.play();
            assertSame(RideStance.FALL, painter.getPose().getStance().orElseThrow());
            while (robot.getSurfer().getState() == SurferState.TUMBLING)
            {
                surf.play();
            }
            assertTrue(painter.getPose().getStance().isEmpty());
            assertTrue(robot.getSurfer().getY() < y);
            assertTrue(robot.getSurfer().getState().isAfloat());
        }
    }

    /**
     * Test that the same actions give the same ride again, and the same frame.
     */
    @Test
    void testReplay()
    {
        final List<List<Object>> runs = new ArrayList<>();
        for (int run = 0; run < 2; run++)
        {
            try (SurfRobot surf = new SurfRobot(new PaddleRobot(6, Slot.EVENING, Strings.REFERENCE, () -> false)))
            {
                surf.playRides(1, LONGEST);
                final PaddleRobot robot = surf.getRobot();
                runs.add(List.of(getRides(robot.getScene()),
                                 Double.valueOf(robot.getSurfer().getX()),
                                 Double.valueOf(robot.getSurfer().getEnergy().getEndurance().getLevel()),
                                 Long.valueOf(robot.getScene().getSteps()),
                                 Integer.valueOf(robot.draw().size())));
            }
        }
        assertEquals(runs.get(0), runs.get(1));
    }

    /**
     * Test the interface from the lineup to the end of the ride: the mark that fades, the call to paddle, the gauge and
     * the pace of the take-off, each manoeuvre with its own icon, the results, and the summary of the ride.
     */
    @Test
    void testInterface()
    {
        try (SurfRobot surf = new SurfRobot(new PaddleRobot(PaddleRobot.CALM_DAY,
                                                            PaddleRobot.CALM_SLOT,
                                                            Strings.REFERENCE,
                                                            () -> true)))
        {
            final PaddleRobot robot = surf.getRobot();
            final FirstScene scene = robot.getScene();
            final Hud hud = robot.getHud();
            final Set<HudAction> actions = EnumSet.noneOf(HudAction.class);
            final Set<HudResult> results = EnumSet.noneOf(HudResult.class);
            final Set<HudCue.Kind> cues = EnumSet.noneOf(HudCue.Kind.class);
            final Set<HudHint> hints = EnumSet.noneOf(HudHint.class);
            double mark = 0.0;
            while (getRides(scene).isEmpty())
            {
                surf.play();
                mark = Math.max(mark, scene.getPlayer().getSpot().getOpacity());
                hud.getCue().map(HudCue::kind).ifPresent(cues::add);
                hud.getCorner().map(HudCorner::note).map(HudCorner.Note::hint).ifPresent(hints::add);
                final Optional<HudGauge> gauge = hud.getGauge();
                gauge.map(HudGauge::action).ifPresent(actions::add);
                gauge.map(HudGauge::result).ifPresent(results::add);
                final Optional<TakeOff> takeOff = robot.getSurfer().getRides().getTakeOff();
                takeOff.ifPresent(paddling -> assertTakeOff(paddling, gauge.orElseThrow()));
                hud.getCorner()
                   .map(HudCorner::touch)
                   .ifPresent(touch -> assertEquals(HudAction.of(robot.getSurfer()), touch.action()));
            }
            assertTrue(mark > 0.9, "mark " + mark);
            assertTrue(cues.contains(HudCue.Kind.PADDLE), cues.toString());
            assertTrue(actions.contains(HudAction.TAKE_OFF), actions.toString());
            assertTrue(actions.size() > 2, actions.toString());
            assertEquals(EnumSet.of(HudResult.GOOD), results);
            assertTrue(hints.containsAll(EnumSet.of(HudHint.LINEUP,
                                                    HudHint.CATCH,
                                                    HudHint.TAP,
                                                    HudHint.TAKE_OFF,
                                                    HudHint.RIDE,
                                                    HudHint.MANOEUVRE)),
                       hints.toString());

            final RideRecord kept = getRides(scene).get(0);
            assertEquals(kept, hud.getCorner().orElseThrow().summary().ride());
            final List<String> texts = hud.getPainter().getTexts();
            assertTrue(texts.contains("The wave closed out"), texts.toString());
            assertTrue(texts.contains(kept.manoeuvres().size() + " manoeuvres"), texts.toString());
            assertTrue(texts.contains(Math.round(kept.length())
                                      + " m in "
                                      + Math.round(kept.duration())
                                      + " s, wave 1.5 m"),
                       texts.toString());
            final long steps = Math.round(RideTuning.HUD_RIDE_SECONDS * Game.RATE) + 1;
            for (long step = 0; step < steps; step++)
            {
                robot.step(0.0, false, false);
            }
            assertNull(hud.getCorner().map(HudCorner::summary).orElse(null));
        }
    }

    /**
     * Check the gauge of a take-off.
     * 
     * @param takeOff The take-off.
     * @param gauge The gauge drawn.
     */
    private static void assertTakeOff(TakeOff takeOff, HudGauge gauge)
    {
        // the strokes until the wave lifts the surfer, then the jump
        assertSame(takeOff.getGauge().isEmpty() ? HudAction.PADDLE : HudAction.TAKE_OFF, gauge.action());
        final double full = ScreenTuning.HUD_GAUGE_WIDTH / RideTuning.TAKEOFF_PADDLE_MAX;
        assertEquals(takeOff.getPace() * full, gauge.pace().width(), 0.51);
        assertEquals(takeOff.getAskedPace() * full, gauge.pace().asked(), 0.51);
        assertEquals(Boolean.valueOf(gauge.pace().width() >= gauge.pace().asked()),
                     Boolean.valueOf(gauge.pace().isEnough()));
        assertEquals(HudGauge.HEIGHT + HudGauge.PACE_HEIGHT, gauge.panel().height());
        assertEquals(takeOff.getGauge()
                            .map(action -> Long.valueOf(Math.round(action.getCursor() * ScreenTuning.HUD_GAUGE_WIDTH)))
                            .orElse(Long.valueOf(HudGauge.NOT_YET)),
                     Long.valueOf(gauge.cursor()));
    }

    /**
     * Test that a finger held on the screen shows the way on the face from the surfer, wherever the wave takes it: over
     * it to the lip, under it to the bottom.
     */
    @Test
    void testFinger()
    {
        try (SurfRobot surf = new SurfRobot(new PaddleRobot(PaddleRobot.CALM_DAY,
                                                            PaddleRobot.CALM_SLOT,
                                                            Strings.REFERENCE,
                                                            () -> true)))
        {
            final PaddleRobot robot = surf.getRobot();
            final SurferRides rides = robot.getSurfer().getRides();
            while (rides.getRide().isEmpty())
            {
                surf.play();
                assertTrue(robot.getScene().getTime() < LONGEST, "no ride");
            }
            final Ride ride = rides.getRide().get();
            final TouchScreen fingers = new TouchScreen(robot.getInput());
            final double start = ride.getHeight();
            fingers.touch(0, 640.0, 20.0);
            hold(robot, 0.4);
            final double high = ride.getHeight();
            fingers.touch(0, 640.0, 700.0);
            hold(robot, 0.8);
            assertFalse(ride.isOver());
            assertTrue(high > start + 0.2, start + " to " + high);
            assertTrue(ride.getHeight() < high - 0.3, high + " to " + ride.getHeight());
        }
    }

    /**
     * Go on with what the fingers hold.
     * 
     * @param robot The player.
     * @param seconds The time, in seconds.
     */
    private static void hold(PaddleRobot robot, double seconds)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            robot.advance();
        }
    }

    /**
     * Test that every stance has its frames in the eight directions, none shared.
     */
    @Test
    void testStances()
    {
        final RecordingBackend backend = new RecordingBackend();
        final SheetGroup group = new SheetGroup(new ImageCache(Game.createResources(), backend));
        final SheetLoader loader = new SheetLoader(Game.createResources());
        final SpriteSheet sheet = loader.load(group, new ResourceKey("sprites/rider.json"));
        final Set<Integer> cells = new HashSet<>();
        int frames = 0;
        for (final RideStance stance : RideStance.values())
        {
            for (final Facing facing : Facing.values())
            {
                final String name = stance.getName(facing);
                assertTrue(name.endsWith(facing.name().toLowerCase(Locale.ROOT)));
                assertTrue(sheet.hasAnimation(name), name);
                for (int index = 0; index < sheet.getAnimation(name).getFrameCount(); index++)
                {
                    cells.add(Integer.valueOf(sheet.getAnimation(name).getFrame(index)));
                    frames++;
                }
            }
        }
        assertEquals(sheet.getCellCount(), frames);
        assertEquals(frames, cells.size());
        group.release();
    }

    /**
     * Test the stances of the manoeuvres by the side ridden: the crest is on the left of a surfer that goes to the
     * right of the picture.
     */
    @Test
    void testManoeuvres()
    {
        assertSame(RideStance.LEAN_OUT, RideStance.lean(PeelSide.LEFT, true));
        assertSame(RideStance.LEAN_IN, RideStance.lean(PeelSide.LEFT, false));
        assertSame(RideStance.LEAN_IN, RideStance.lean(PeelSide.RIGHT, true));
        assertSame(RideStance.LEAN_OUT, RideStance.lean(PeelSide.RIGHT, false));

        final PeelSide side = PeelSide.LEFT;
        assertSame(RideStance.LOW, RidePose.getStance(Manoeuvre.BOTTOM_TURN, side, 0.1));
        assertSame(RideStance.LEAN_OUT, RidePose.getStance(Manoeuvre.BOTTOM_TURN, side, 0.9));
        assertSame(RideStance.LEAN_IN, RidePose.getStance(Manoeuvre.CUTBACK, side, 0.1));
        assertSame(RideStance.LEAN_OUT, RidePose.getStance(Manoeuvre.CARVE, side, 0.9));
        assertSame(RideStance.TOP, RidePose.getStance(Manoeuvre.SNAP, side, 0.5));
        assertSame(RideStance.RIDE, RidePose.getStance(Manoeuvre.FLOATER, side, 0.5));
        assertSame(RideStance.LOW, RidePose.getStance(Manoeuvre.TUBE, side, 0.5));
        assertSame(RideStance.LEAN_OUT, RidePose.getStance(Manoeuvre.AERIAL, side, 0.1));
        assertSame(RideStance.AIR, RidePose.getStance(Manoeuvre.AERIAL, side, 0.5));
        assertSame(RideStance.LOW, RidePose.getStance(Manoeuvre.AERIAL, side, 0.9));
    }

    /**
     * Test the side each spray is thrown to: the one the surfer does not lean to, over the lip for a snap.
     */
    @Test
    void testSprays()
    {
        assertSame(Facing.UP, RideWake.getSpray(RideStance.LEAN_IN, Facing.RIGHT));
        assertSame(Facing.DOWN, RideWake.getSpray(RideStance.LEAN_OUT, Facing.RIGHT));
        assertSame(Facing.DOWN, RideWake.getSpray(RideStance.LEAN_IN, Facing.LEFT));
        assertSame(Facing.UP, RideWake.getSpray(RideStance.LEAN_OUT, Facing.DOWN_LEFT));
        assertSame(Facing.RIGHT, RideWake.getSpray(RideStance.LEAN_IN, Facing.DOWN));
        assertSame(Facing.LEFT, RideWake.getSpray(RideStance.LEAN_OUT, Facing.DOWN));
        assertSame(Facing.UP, RideWake.getSpray(RideStance.TOP, Facing.RIGHT));
        assertNull(RideWake.getSpray(RideStance.LOW, Facing.RIGHT));
    }

    /**
     * Test the wake of a ride: pieces of its sheet one after the other, laid behind the board, that go away.
     */
    @Test
    void testWake()
    {
        final RecordingBackend backend = new RecordingBackend();
        final SheetGroup group = new SheetGroup(new ImageCache(Game.createResources(), backend));
        final SheetLoader loader = new SheetLoader(Game.createResources());
        final SpriteSheet sheet = loader.load(group, new ResourceKey("ride/wake.json"));
        try (SurfRobot surf = new SurfRobot(new PaddleRobot(6, Slot.EVENING, Strings.REFERENCE, () -> false)))
        {
            final FirstScene scene = surf.getRobot().getScene();
            final RideWake wake = scene.getPlayer().getRides().getWake();
            final Surfer surfer = surf.getRobot().getSurfer();
            RideWake.Piece last = null;
            int trails = 0;
            int sprays = 0;
            while (getRides(scene).isEmpty())
            {
                surf.play();
                for (final RideWake.Piece piece : wake.getPieces())
                {
                    assertTrue(sheet.hasAnimation(piece.name()), piece.name());
                    assertTrue(wake.getAge(piece) < piece.seconds());
                    if (wake.getAge(piece) <= 0.0)
                    {
                        final boolean trail = piece.name().startsWith("trail");
                        final double away = StrictMath.hypot(piece.x() - surfer.getX(), piece.y() - surfer.getY());
                        assertEquals(6.0, away, 3.0);
                        trails += trail ? 1 : 0;
                        sprays += trail ? 0 : 1;
                        if (trail && last != null)
                        {
                            assertNotEquals(last.name().substring(0, 7), piece.name().substring(0, 7));
                        }
                        last = trail ? piece : last;
                    }
                }
            }
            assertTrue(trails > 5, "trails " + trails);
            assertTrue(sprays > 2, "sprays " + sprays);
            for (int step = 0; step < RideWake.TRAIL_SECONDS * Game.RATE + 2; step++)
            {
                surf.play();
            }
            assertEquals(List.of(), List.copyOf(wake.getPieces()));
        }
        group.release();
    }
}
