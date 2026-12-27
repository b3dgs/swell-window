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
package com.b3dgs.swellwindow.lookout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * Test {@link LookoutPicture}: what it shows is where it is in the session.
 */
final class LookoutPictureTest
{
    /** A day with a large swell that breaks far out. */
    private static final int LARGE = 116;
    /** A day of summer with small waves and other surfers. */
    private static final int CROWDED = 186;
    /** A day of the lowest tides, in the morning. */
    private static final int LOW = 312;
    /** A day of the highest tides, in the afternoon. */
    private static final int HIGH = 207;
    /** The commands a frame keeps under, of the 6144 there is room for. */
    private static final int MOST = 4500;
    /** Precision of a place on the picture, in pixels. */
    private static final double PIXEL = 1.0;

    /**
     * Get the first row of what is drawn.
     * 
     * @param frame The commands.
     * @return The row of the highest one, in pixels of the picture.
     */
    private static double getTop(List<RecordedCommand> frame)
    {
        return frame.stream().mapToDouble(RecordedCommand::getY).min().orElse(Double.POSITIVE_INFINITY);
    }

    /**
     * Test the lines of the swell: there are some beyond the outer line of the beach, the farther ones the higher and
     * the smaller, all under the horizon.
     */
    @Test
    void testSwell()
    {
        try (LookoutScript script = new LookoutScript(LARGE, Slot.AFTERNOON))
        {
            script.step(30 * Game.RATE);
            final List<RecordedCommand> lines = script.filter(script.draw(), LookoutPart.WAVES);
            final LookoutEye eye = script.getPicture().getEye();
            final double outer = eye.toRow(Tuning.BEACH_OUTER_LINE);
            assertTrue(getTop(lines) > LookoutTuning.HORIZON);
            assertTrue(getTop(lines) < outer - LookoutTuning.TALLEST);
            // a strip of the image holds each height, the highest ones at the bottom
            final int far = lines.stream()
                                 .filter(line -> line.getY() < outer - LookoutTuning.TALLEST)
                                 .mapToInt(RecordedCommand::getSourceY)
                                 .max()
                                 .orElseThrow();
            final int near = lines.stream().mapToInt(RecordedCommand::getSourceY).max().orElseThrow();
            assertTrue(far < near, far + " and " + near);
        }
    }

    /**
     * Test the waves that break: the foam of the picture is where the waves of the session have broken, and there is
     * none beyond the first of them.
     */
    @Test
    void testFoam()
    {
        try (LookoutScript script = new LookoutScript(LARGE, Slot.AFTERNOON))
        {
            int broken = 0;
            for (int look = 0; look < 20; look++)
            {
                script.step(2 * Game.RATE);
                final List<RecordedCommand> foam = script.filter(script.draw(), LookoutPart.FOAM);
                final double far = getFarthest(script);
                if (far > 0.0)
                {
                    broken++;
                    final LookoutEye eye = script.getPicture().getEye();
                    final double row = eye.toRow(far);
                    assertFalse(foam.isEmpty());
                    assertEquals(row, getTop(foam) + LookoutTuning.TALLEST, LookoutTuning.TALLEST + PIXEL);
                }
            }
            assertTrue(broken > 10, "looks at foam: " + broken);
        }
    }

    /**
     * Get the farthest place where a wave has broken and still goes, in the picture.
     * 
     * @param script The picture.
     * @return The distance from the shoreline, in meters, 0 for none.
     */
    private static double getFarthest(LookoutScript script)
    {
        final WaveField field = script.getScene().getField();
        final LookoutEye eye = script.getPicture().getEye();
        double far = 0.0;
        for (final Breaker breaker : field.getBreakers())
        {
            for (int column = field.getFrom(); column < field.getEnd(); column++)
            {
                final double since = field.getSince(breaker.getWave(), column);
                if (since > breaker.getBreakAt(column) + LookoutTuning.FALL_SECONDS && since < breaker.getEndAt(column))
                {
                    final double place = field.getPlace(column, since);
                    final double at = eye.toColumn(field.getX(column), place);
                    far = at > 0.0 && at < LookoutTuning.WIDTH ? Math.max(far, place) : far;
                }
            }
        }
        return far;
    }

    /**
     * Test the tide: the edge of the water is lower in the picture at high tide, with less sand under it.
     */
    @Test
    void testTide()
    {
        final double low;
        final double high;
        try (LookoutScript script = new LookoutScript(LOW, Slot.MORNING))
        {
            low = getEdge(script);
        }
        try (LookoutScript script = new LookoutScript(HIGH, Slot.AFTERNOON))
        {
            high = getEdge(script);
        }
        assertTrue(high > low + 20.0, "low " + low + " high " + high);
        assertTrue(high < LookoutTuning.HEIGHT);
    }

    /**
     * Get the row of the edge of the water before the player, checked with where it is in the session.
     * 
     * @param script The picture.
     * @return The row, in pixels.
     */
    private static double getEdge(LookoutScript script)
    {
        final LookoutPicture picture = script.getPicture();
        script.draw();
        final double edge = picture.getGround().getEdge(script.getScene().getSurfer().getX());
        assertTrue(edge > script.getScene().getSurfer().getY(), "the player stands on the sand");
        return picture.getEye().toRow(edge);
    }

    /**
     * Test the others: each one that is not under the water is in the picture where it is in the sea, and the player on
     * the sand.
     */
    @Test
    void testOthers()
    {
        try (LookoutScript script = new LookoutScript(CROWDED, Slot.AFTERNOON))
        {
            int seen = 0;
            for (int look = 0; look < 30; look++)
            {
                script.step(5 * Game.RATE);
                script.draw();
                final Surfer surfer = script.getScene().getSurfer();
                assertTrue(isDrawn(script, surfer.getX(), Math.max(LookoutSurfers.NEAR, surfer.getY()), 0.0));
                for (final Other other : script.getScene().getPlayer().getOthers().getAll())
                {
                    final double at = script.getPicture().getEye().toColumn(other.getX(), other.getY());
                    if (at > 0.0 && at < LookoutTuning.WIDTH && other.getLook() != SurferState.DIVING)
                    {
                        seen++;
                        final double up = other.getLook() == SurferState.RIDING ? LookoutTuning.TALLEST : 0.0;
                        assertTrue(isDrawn(script, other.getX(), other.getY(), up), other.getLook().name());
                    }
                }
            }
            assertTrue(seen > 0);
        }
    }

    /**
     * Check if something stands at a place of the last frame.
     * 
     * @param script The picture.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param up How much higher it may be, in pixels.
     * @return <code>true</code> if so.
     */
    private static boolean isDrawn(LookoutScript script, double x, double y, double up)
    {
        final LookoutEye eye = script.getPicture().getEye();
        final LookoutCast cast = script.getPicture().getCast();
        for (int rank = 0; rank < cast.getCount(); rank++)
        {
            final LookoutActor actor = cast.get(rank);
            final double rise = eye.toRow(y) - actor.getRow();
            if (Math.abs(actor.getColumn() - eye.toColumn(x, y)) < PIXEL && rise > -PIXEL && rise < up + PIXEL)
            {
                return true;
            }
        }
        return false;
    }

    /**
     * Test the room: a frame of the busiest day keeps far under what the renderer has room for.
     */
    @Test
    void testRoom()
    {
        try (LookoutScript script = new LookoutScript(LARGE, Slot.AFTERNOON))
        {
            for (int look = 0; look < 10; look++)
            {
                script.step(3 * Game.RATE);
                final int count = script.draw().size();
                assertTrue(count < MOST, "commands: " + count);
            }
        }
    }
}
