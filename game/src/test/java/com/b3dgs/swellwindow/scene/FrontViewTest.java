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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.front.FrontKind;
import com.b3dgs.swellwindow.front.FrontNames;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.front.FrontWave;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.surfer.view.BoardLook;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test {@link FrontView}: the frames of scripted rides.
 */
final class FrontViewTest
{
    /** The most commands of a frame, far under what the scene has room for. */
    private static final int MOST = 1500;
    /** Steps from a frame looked at to the next one. */
    private static final int EVERY = 7;
    /** The longest ride played, in seconds. */
    private static final double LONGEST = 30.0;

    /**
     * Get the column of a piece as for a surfer that goes to the right.
     * 
     * @param script The ride.
     * @param command The piece.
     * @return The column of its side toward the foam, in pixels.
     */
    private static double getColumn(FrontScript script, RecordedCommand command)
    {
        final double x = command.getX();
        return script.view.isLeft() ? FrontTuning.WIDTH - x - command.getSourceWidth() : x;
    }

    /**
     * Get the name of a piece with the side of a ride.
     * 
     * @param script The ride.
     * @param name The name without its side.
     * @return The name.
     */
    private static String side(FrontScript script, String name)
    {
        return name + (script.view.isLeft() ? "_left" : "_right");
    }

    /**
     * Get the name of the face of a ride.
     * 
     * @param script The ride.
     * @return The name.
     */
    private static String face(FrontScript script)
    {
        return side(script, "face " + ScreenTexts.id(script.view.getWave().getKind()));
    }

    /**
     * Test the equipment on the surfer: a layer for a wetsuit that is not as in the sheet, then the board over both, in
     * its colors, all loaded ahead.
     */
    @Test
    void testEquipment()
    {
        final BoardLook wood = new BoardLook(Board.LONGBOARD, GearMaterial.WOOD, GearColor.BLUE);
        try (FrontScript script = FrontSwell.values()[0].open(0.0))
        {
            assertEquals(1, script.countSurfers());
            script.view.setLook(wood, new GearLook(GearColor.YELLOW, GearColor.GREEN, 4));
            script.view.loadAll();
            assertEquals(2, script.countSurfers());
            final List<RecordedCommand> frame = script.render(1.0);
            assertEquals(GearColor.YELLOW.getArgb(), frame.get(frame.size() - 2).getTint());
            final RecordedCommand board = frame.get(frame.size() - 1);
            assertEquals(CommandBuffer.NO_TINT, board.getTint());
            assertTrue(script.getName(board).startsWith("board "), script.getName(board));
            final Set<Integer> colors = script.getColors(board);
            assertTrue(colors.contains(Integer.valueOf(GearColor.BLUE.getArgb())));
            assertFalse(colors.contains(Integer.valueOf(GearColor.RED.getArgb())));
            script.view.setLook(BoardLook.DRAWN, new GearLook(GearColor.BLACK, GearColor.GREEN, 0));
            assertEquals(1, script.countSurfers());
            final List<RecordedCommand> red = script.render(1.0);
            assertTrue(script.getColors(red.get(red.size() - 1)).contains(Integer.valueOf(GearColor.RED.getArgb())));
        }
    }

    /**
     * Test the layers: each piece of the wave after those behind it, the surfer over all of them and its board
     * over it, on the only layer the
     * light of the hour goes over, and few enough for the scene.
     * 
     * @param scene The ride.
     */
    @ParameterizedTest
    @EnumSource
    void testLayers(FrontSwell scene)
    {
        try (FrontScript script = scene.open(0.0))
        {
            script.play(3.0, FrontScript.trim());
            final List<String> names = new ArrayList<>();
            for (final RecordedCommand command : script.render(1.0))
            {
                names.add(script.getName(command));
                assertEquals(LightEffects.WORLD, command.getLayer());
                assertEquals(FrontTuning.ZOOM, (int) command.getViewport().zoom());
            }
            int last = -1;
            for (final String name : List.of("water sky-high",
                                             "water sky-low",
                                             "water cloud-1",
                                             "water sea",
                                             face(script),
                                             side(script, "water shade"),
                                             "water trough",
                                             "water flat",
                                             side(script, "lip crest"),
                                             side(script, "spray trail"),
                                             side(script, "foam edge"),
                                             "foam top",
                                             side(script, "spray ball"),
                                             "foam foot",
                                             side(script, "surfer trim"),
                                             side(script, "board trim")))
            {
                final int first = names.indexOf(name);
                assertTrue(first > last, name + " at " + first + " after " + last);
                last = first;
            }
            assertEquals(names.size() - 1, last);
            assertTrue(names.contains("foam body"));
            assertTrue(names.size() < MOST);
        }
    }

    /**
     * Test the side: a wave that opens to the left of the surfer, toward the positive {@code x}, goes to the right of
     * the picture, the foam on the left, and no piece is of the other side.
     * 
     * @param scene The ride.
     */
    @ParameterizedTest
    @EnumSource
    void testSide(FrontSwell scene)
    {
        try (FrontScript script = scene.open(0.0))
        {
            final double x = script.ride.getX();
            script.play(3.0, FrontScript.trim());
            final boolean left = scene.getSide() == PeelSide.RIGHT;
            assertEquals(left, script.view.isLeft());
            assertEquals(left, script.ride.getX() < x);
            final List<RecordedCommand> frame = script.render(1.0);
            final double foam = script.find(frame, side(script, "spray ball")).get(0).getX() + 48.0;
            assertEquals(left, foam > script.view.getColumn() / FrontTuning.ZOOM);
            final String other = left ? "_right" : "_left";
            for (final RecordedCommand command : frame)
            {
                assertFalse(script.getName(command).endsWith(other), script.getName(command));
            }
        }
    }

    /**
     * Get the piece of the face under the surfer.
     * 
     * @param script The ride.
     * @param frame The frame.
     * @return The piece, from the lip to the trough.
     */
    private static RecordedCommand getFace(FrontScript script, List<RecordedCommand> frame)
    {
        for (final RecordedCommand command : script.find(frame, face(script)))
        {
            final double x = getColumn(script, command);
            if (x <= FrontTuning.SURFER && x + command.getSourceWidth() > FrontTuning.SURFER)
            {
                return command;
            }
        }
        throw new AssertionError("no face");
    }

    /**
     * Test the surfer: its board is as high on the face as the ride tells, all along, and its animation is the one of
     * what it does.
     * 
     * @param scene The ride.
     */
    @ParameterizedTest
    @EnumSource
    void testSurfer(FrontSwell scene)
    {
        try (FrontScript script = scene.open(0.0))
        {
            final Function<Ride, RideInput> pilot = FrontScript.surf();
            while (!script.ride.isOver())
            {
                assertTrue(script.ride.getTime() < LONGEST);
                script.play(EVERY * FrontScript.STEP, pilot);
                final List<RecordedCommand> frame = script.render(1.0);
                final RecordedCommand surfer = frame.get(frame.size() - 2);
                if (!script.ride.isOver())
                {
                    final RecordedCommand face = getFace(script, frame);
                    final double low = (double) face.getY() + face.getSourceHeight() - 9.0;
                    final double row = (double) surfer.getY() - script.getCut(surfer) + 64.0;
                    final double height = script.ride.getHeight();
                    // under the trough, on the flat water
                    final double under = Math.max(0.0, -height) * FrontTuning.DEEP;
                    assertEquals(Values.lerp(low, face.getY() + 3.0, Math.max(0.0, height)) + under, row, 0.51);
                    assertTrue(row <= FrontTuning.DEEP_ROW, "row " + row);
                    final String pose = FrontNames.get(script.view.getSurfer().getPose(), script.ride, script.view.isLeft());
                    assertEquals("surfer " + pose, script.getName(surfer));
                    assertEquals(script.getName(surfer).replace("surfer", "board"),
                                 script.getName(frame.get(frame.size() - 1)));
                    assertEquals(script.view.getRow(), row * FrontTuning.ZOOM, 0.01);
                }
            }
        }
    }

    /**
     * Test the wall: as tall as the size of the wave tells where it is the highest, and lower away from the foam.
     * 
     * @param scene The ride.
     */
    @ParameterizedTest
    @EnumSource
    void testWall(FrontSwell scene)
    {
        try (FrontScript script = scene.open(0.0))
        {
            script.play(3.0, FrontScript.trim());
            int highest = 0;
            int lowest = FrontTuning.HEIGHT;
            for (final RecordedCommand command : script.find(script.render(1.0), face(script)))
            {
                highest = Math.max(highest, command.getSourceHeight());
                lowest = Math.min(lowest, command.getSourceHeight());
            }
            final double height = FrontTuning.WALL_BASE + FrontTuning.WALL_METER * script.ride.getWave().getHeight();
            assertEquals(Math.min(FrontTuning.WALL_MAX, height), highest, 1.0);
            assertTrue(lowest < 0.8 * highest);
        }
    }

    /**
     * Test the foam: its edge is behind the surfer as far as the ride tells, true close to it.
     * 
     * @param scene The ride.
     */
    @ParameterizedTest
    @EnumSource
    void testFoam(FrontSwell scene)
    {
        try (FrontScript script = scene.open(0.0))
        {
            final Function<Ride, RideInput> pilot = FrontScript.trim();
            // the first foam may come from out of the picture
            script.play(1.5, pilot);
            int late = 0;
            int looks = 0;
            while (script.ride.getBreakIn() > 0.0)
            {
                final double most = RideSea.getFoamDistance(script.ride, FrontTuning.FOAM_AWAY);
                final FrontWave wave = script.view.getWave();
                final double edge = wave.getEdge(1.0);
                // the ride looks each 2 meters
                if (edge < FrontTuning.SURFER - FrontWave.toPixels(most) - 2.0)
                {
                    // a section that breaks at once: the picture comes to it in a short time
                    late++;
                }
                looks++;
                // or nearer, when the wave is about to break on the surfer at once
                final double least = Math.min(most - 2.0, FrontTuning.FOAM_RUN * script.ride.getBreakIn());
                assertTrue(edge <= FrontTuning.SURFER - FrontWave.toPixels(least) + 2.0, "close " + most);
                final List<RecordedCommand> balls = script.find(script.render(1.0), side(script, "spray ball"));
                if (!balls.isEmpty() && wave.getKind() == FrontKind.STEEP && wave.getTurned(1.0) >= 1.0)
                {
                    assertEquals(edge, getColumn(script, balls.get(0)) + 42.0, 1.0);
                }
                script.play(EVERY * FrontScript.STEP, pilot);
            }
            assertTrue(late <= looks / 10, late + " late of " + looks);
        }
        assertEquals(FrontTuning.METER, FrontWave.toPixels(1.0), 2.0);
        assertEquals(-FrontWave.toPixels(3.0), FrontWave.toPixels(-3.0));
    }

    /**
     * Get the column of the piece of water in front that is on the side of the foam.
     * 
     * @param script The ride.
     * @return The column in its cell, as for a surfer that goes to the right.
     */
    private static int getWater(FrontScript script)
    {
        for (final RecordedCommand command : script.find(script.render(1.0), "water trough"))
        {
            if (getColumn(script, command) <= 0.0)
            {
                final int left = command.getSourceX() % 256;
                return script.view.isLeft() ? 256 - left - command.getSourceWidth() : left;
            }
        }
        throw new AssertionError("no water");
    }

    /**
     * Test the way of the water: the picture goes along the wave as fast as the surfer, and so does what is drawn.
     * 
     * @param scene The ride.
     */
    @ParameterizedTest
    @EnumSource
    void testScroll(FrontSwell scene)
    {
        try (FrontScript script = scene.open(0.0))
        {
            script.play(3.0, FrontScript.trim());
            for (int step = 0; step < Game.RATE; step++)
            {
                final double x = script.ride.getX();
                final double before = script.view.getWave().getScroll(1.0);
                final int column = getWater(script);
                script.play(FrontScript.STEP, FrontScript.trim());
                final double way = FrontWave.getWay(script.ride) * (script.ride.getX() - x);
                final double moved = script.view.getWave().getScroll(1.0) - before;
                assertEquals(way * FrontTuning.METER, moved, 1.0E-6);
                assertEquals(way / FrontScript.STEP, script.view.getWave().getSpeed(), 1.0E-6);
                final int turned = Math.floorMod(getWater(script) - column + 128, 256) - 128;
                assertEquals(moved, turned, 1.01);
            }
        }
    }

    /**
     * Test the place of the gauge: in the frame, away from the buttons of the touch screen, under the surfer at any
     * time, over the water only.
     * 
     * @param scene The ride.
     */
    @ParameterizedTest
    @EnumSource
    void testGauge(FrontSwell scene)
    {
        try (FrontScript script = scene.open(1.0))
        {
            final ScreenArea gauge = script.view.getGauge();
            assertTrue(gauge.x() >= ScreenTuning.HUD_MARGIN);
            assertTrue(gauge.x() + gauge.width() < TouchButton.ACT.getArea().x());
            assertEquals(Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN, gauge.y() + gauge.height());
            assertTrue(gauge.y() > FrontTuning.TROUGH * FrontTuning.ZOOM);
            final Function<Ride, RideInput> pilot = FrontScript.surf();
            while (!script.view.isOver())
            {
                assertTrue(script.ride.getTime() < LONGEST);
                script.play(EVERY * FrontScript.STEP, pilot);
                script.render(1.0);
                assertTrue(script.view.getRow() + ScreenTuning.HUD_MARGIN < gauge.y());
                assertTrue(script.view.getRow() > ScreenTuning.HUD_MARGIN);
            }
        }
    }

    /**
     * Test that a frame between two steps shows the surfer between both.
     */
    @Test
    void testBetween()
    {
        try (FrontScript script = FrontSwell.TYPICAL_LEFT.open(0.0))
        {
            script.play(1.0, FrontScript.surf());
            final FrontWave wave = script.view.getWave();
            final double from = wave.getScroll(1.0);
            script.play(FrontScript.STEP, FrontScript.surf());
            final double to = wave.getScroll(1.0);
            assertEquals(from, wave.getScroll(0.0));
            assertEquals((from + to) / 2.0, wave.getScroll(0.5), 1.0E-9);
            script.render(0.0);
            final double before = script.view.getRow();
            script.render(1.0);
            final double after = script.view.getRow();
            script.render(0.5);
            assertTrue(script.view.getRow() >= Math.min(before, after));
            assertTrue(script.view.getRow() <= Math.max(before, after));
        }
    }

    /**
     * Describe a piece.
     * 
     * @param command The piece.
     * @return What draws it.
     */
    private static List<Object> describe(RecordedCommand command)
    {
        return List.of(command.getTexture(),
                       command.getSourceX(),
                       command.getSourceY(),
                       command.getSourceWidth(),
                       command.getSourceHeight(),
                       command.getX(),
                       command.getY(),
                       command.getAlpha());
    }

    /**
     * Play a ride and describe its frames.
     * 
     * @return The pieces of each frame.
     */
    private static List<List<Object>> replay()
    {
        final List<List<Object>> frames = new ArrayList<>();
        try (FrontScript script = FrontSwell.TYPICAL_RIGHT.open(1.0))
        {
            while (!script.view.isOver())
            {
                script.play(EVERY * FrontScript.STEP, FrontScript.surf());
                final List<Object> frame = new ArrayList<>();
                for (final RecordedCommand command : script.render(1.0))
                {
                    frame.add(describe(command));
                }
                frames.add(frame);
            }
        }
        return frames;
    }

    /**
     * Test that the same ride gives the same frames, and that no two of them are the same.
     */
    @Test
    void testReplay()
    {
        final List<List<Object>> frames = replay();
        assertEquals(frames, replay());
        final Set<List<Object>> all = new HashSet<>(frames);
        assertEquals(frames.size(), all.size());
    }
}
