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
package com.b3dgs.swellwindow.waves;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.WrapMode;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link WavePainter}.
 */
final class WavePainterTest
{
    /** The first row of the foam fronts in the sheet. */
    private static final int FRONTS = 192;
    /** The first row of the foam left behind in the sheet. */
    private static final int TRAILS = 384;
    /** The first row of the swash in the sheet. */
    private static final int SWASHES = 1024;
    /** The picture of the sheet. */
    private static final String PICTURE = "/com/b3dgs/swellwindow/sprites/waves.png";
    /** The size of the sheet, in pixels. */
    private static final int[] SHEET =
    {
        256, 1072
    };
    /** The most commands of the waves in a frame of any day: the foam left behind by age, then the crests. */
    private static final int CAPACITY = 6;
    /** The width of a column of a crest, in pixels. */
    private static final int WIDTH = Tuning.VIEW_WAVE_COLUMN;
    /** The most pixels alongshore of a piece of the mesh. */
    private static final int LONGEST = 64;
    /** The most rows of the thread at the end of a front. */
    private static final int THREAD = 2;
    /** What rounding may change in a place, in pixels. */
    private static final double EPSILON = 0.01;
    /** The left of a view in the middle of the beach, in pixels, at the left of a column of the waves. */
    private static final int LEFT = 5736;
    /** The weather of the first scene. */
    private static final Weather WEATHER = new Weather(Tuning.VIEW_SEED);

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The waves. */
    private final WaveField field = WaveField.of(Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH);
    /** The painter. */
    private final WavePainter painter = new WavePainter(new ImageCache(Game.createResources(), backend),
                                                        field,
                                                        Tuning.VIEW_HEIGHT);
    /** The part of the beach in view. */
    private final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);

    /**
     * Look at the middle of the beach, from the outer limit, without zoom.
     */
    @BeforeEach
    void look()
    {
        window.look((double) LEFT, 0.0, 1.0);
    }

    /**
     * Start the waves of a slot on a beach.
     * 
     * @param beach The beach.
     * @param conditions The conditions.
     * @param level The level of the tide, in meters.
     */
    private void enter(Beach beach, Conditions conditions, double level)
    {
        field.watch((LEFT + Tuning.VIEW_WIDTH / 2.0) / Tuning.VIEW_SCALE);
        field.enter(beach,
                    new WaveSets(1L, 0, Slot.DAWN, conditions.primary(), 3.0E6),
                    conditions,
                    level,
                    WaveFace.of(conditions.wind()).depthFactor());
    }

    /**
     * Draw the waves at a time, each column checked to be in the view.
     * 
     * @param played The time since the start of the session, in seconds.
     * @return The columns of the waves, in the order they are drawn.
     */
    private List<WaveColumn> draw(double played)
    {
        final List<WaveColumn> columns = new ArrayList<>();
        for (final RecordedCommand command : present(played))
        {
            assertEquals(WrapMode.REPEAT, command.getMeshWrap());
            assertEquals(SHEET[0], command.getSourceWidth());
            columns.addAll(WaveColumn.of(command));
        }
        for (final WaveColumn column : columns)
        {
            assertTrue(column.right() > 0.0 && column.left() < window.getWidth(), column.toString());
            assertTrue(Math.max(column.leftBottom(), column.rightBottom()) > 0.0, column.toString());
            assertTrue(Math.min(column.leftTop(), column.rightTop()) < window.getHeight(), column.toString());
        }
        return columns;
    }

    /**
     * Draw the waves at a time.
     * 
     * @param played The time since the start of the session, in seconds.
     * @return The commands.
     */
    private List<RecordedCommand> present(double played)
    {
        field.advance(played);
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, CAPACITY);
        painter.render(frame, window);
        backend.present(frame);
        return backend.getLastFrame();
    }

    /**
     * Get the columns of a part of the sheet.
     * 
     * @param columns The columns.
     * @param first The first row of the part.
     * @param last The row after it.
     * @return The columns of this part.
     */
    private static List<WaveColumn> find(List<WaveColumn> columns, int first, int last)
    {
        return columns.stream().filter(column -> column.source() >= first && column.source() < last).toList();
    }

    /**
     * Release the painter.
     */
    @AfterEach
    void close()
    {
        painter.close();
    }

    /**
     * Test that the start slot shows swell lines, then foam fronts with the foam they leave, then the swash, and that
     * two times differ while a time is always drawn the same.
     */
    @Test
    void testParts()
    {
        final Conditions conditions = WEATHER.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final Beach beach = new Sandbanks(WEATHER, 1L, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE).at(0);
        enter(beach, conditions, 0.0);
        boolean line = false;
        boolean front = false;
        boolean trail = false;
        boolean swash = false;
        assertFalse(draw(0.0).isEmpty());
        for (double played = 5.0; played < 200.0; played += 5.0)
        {
            final List<WaveColumn> columns = draw(played);
            final int fronts = find(columns, FRONTS, TRAILS).size();
            line |= !find(columns, 0, FRONTS).isEmpty();
            front |= fronts > 0;
            trail |= !find(columns, TRAILS, SWASHES).isEmpty();
            swash |= !find(columns, SWASHES, SHEET[1]).isEmpty();
            assertEquals(columns, draw(played));
            if (fronts > 0)
            {
                assertTrue(painter.countBroken(window) > 0);
            }
        }
        assertTrue(line && front && trail && swash);
        final List<WaveColumn> places = find(draw(201.0), 0, FRONTS);
        assertNotEquals(places, find(draw(203.0), 0, FRONTS));
    }

    /**
     * Check if a front goes on beside one of its sides: another part of it, or its end, has the same side.
     * 
     * @param fronts The columns of the fronts.
     * @param x The side, in pixels of the view.
     * @param y The row of the crest there.
     * @param left <code>true</code> to look on the left of the side.
     * @return <code>true</code> if it does.
     */
    private static boolean isJoined(List<WaveColumn> fronts, double x, double y, boolean left)
    {
        return fronts.stream()
                     .filter(column -> x == (left ? column.right() : column.left()))
                     .anyMatch(column -> Math.abs(y - (left ? column.getRightCrest()
                                                            : column.getLeftCrest())) < EPSILON);
    }

    /**
     * Test that a front never starts nor ends on its whole thickness and has no step: each side of it is the one of the
     * column beside it, down to the thread of its end, but at the edges of the view, and no piece of foam stands alone
     * on a line. The columns that a straight line shows are one piece.
     */
    @Test
    void testEnds()
    {
        final Conditions conditions = WEATHER.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        enter(new Sandbanks(WEATHER, 1L, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE).at(0), conditions, 0.0);
        int ends = 0;
        int leaning = 0;
        int pieces = 0;
        int columns = 0;
        for (double played = 20.0; played < 200.0; played += 3.0)
        {
            final List<WaveColumn> fronts = find(draw(played), FRONTS, TRAILS);
            for (final WaveColumn front : fronts)
            {
                // not at the top nor at the bottom of the view, where what goes on may be out of it
                final boolean inside = front.leftTop() > WavePainter.ROWS
                                       && front.leftTop() < window.getHeight() - 2.0 * WavePainter.ROWS;
                final boolean whole = front.leftBottom() - front.leftTop() > THREAD;
                assertEquals(0.0, (front.right() - front.left()) % WIDTH);
                assertTrue(front.right() - front.left() <= LONGEST);
                pieces++;
                columns += (int) (front.right() - front.left()) / WIDTH;
                if (inside && whole)
                {
                    assertTrue(front.left() == 0.0 || isJoined(fronts, front.left(), front.getLeftCrest(), true),
                               front.toString());
                    assertTrue(front.right() >= window.getWidth()
                               || isJoined(fronts, front.right(), front.getRightCrest(), false),
                               front.toString());
                }
                ends += whole ? 0 : 1;
                leaning += front.leftTop() == front.rightTop() ? 0 : 1;
            }
        }
        assertTrue(ends > 0 && leaning > 0);
        assertTrue(pieces * 2 < columns, pieces + " pieces for " + columns);
    }

    /**
     * Test that what a line or a front does not lay of its strip is empty in the sheet, so that nothing of it is lost.
     * 
     * @throws IOException If the sheet cannot be read.
     */
    @Test
    void testStrips() throws IOException
    {
        final BufferedImage sheet;
        try (InputStream input = WavePainter.class.getResourceAsStream(PICTURE))
        {
            sheet = ImageIO.read(input);
        }
        for (int row = 0; row < TRAILS; row++)
        {
            final int strip = row / WavePainter.ROWS;
            final int place = row % WavePainter.ROWS;
            boolean empty = true;
            for (int x = 0; x < sheet.getWidth(); x++)
            {
                empty &= sheet.getRGB(x, row) >>> Byte.SIZE * 3 == 0;
            }
            assertTrue(empty || place >= WavePainter.getStripTop(strip) && place < WavePainter.getStripEnd(strip),
                       "row " + row);
        }
    }

    /**
     * Test that the waves of any day are drawn within the capacity, the storm of the year, a swell very oblique and the
     * welded bars of the summer among them, at a high and at a low tide.
     */
    @Test
    void testDays()
    {
        final Sandbanks sandbanks = new Sandbanks(WEATHER, 1L, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        double highest = 0.0;
        for (final int day : new int[] {26, 28, 60, 190})
        {
            final Conditions conditions = WEATHER.at(day, Slot.AFTERNOON);
            highest = Math.max(highest, conditions.height());
            for (final double level : new double[] {-2.2, 0.0, 2.2})
            {
                enter(sandbanks.at(day), conditions, level);
                for (double played = 40.0; played < 160.0; played += 20.0)
                {
                    draw(played);
                }
            }
        }
        assertTrue(highest > 5.0);
    }

    /**
     * Test that a closer view draws the same waves at the same places of the beach, only those that it shows, and
     * counts them.
     */
    @Test
    void testCloser()
    {
        final Beach beach = new Sandbanks(WEATHER, 1L, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE).at(0);
        enter(beach, WEATHER.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT), 0.0);
        final List<WaveColumn> wide = find(draw(60.0), 0, TRAILS);
        final int lines = painter.countLines(window);

        final int top = 200;
        window.look((double) LEFT, (double) top, 2.0);
        assertTrue(painter.countLines(window) <= lines);
        final List<WaveColumn> closer = find(draw(60.0), 0, TRAILS);

        assertFalse(closer.isEmpty());
        assertTrue(closer.size() < wide.size());
        for (final WaveColumn column : closer)
        {
            assertTrue(wide.stream()
                           .anyMatch(other -> other.left() == column.left()
                                              && other.source() == column.source()
                                              && Math.abs(other.leftTop() - top - column.leftTop()) < EPSILON),
                       column.toString());
        }

        // only the sand in view
        window.look((double) LEFT, Tuning.VIEW_HEIGHT - 40.0, 18.0);
        assertEquals(0, painter.countLines(window) + painter.countBroken(window));
    }

    /**
     * Test that a flat sea draws nothing.
     */
    @Test
    void testFlat()
    {
        enter(new Beach(List.of(new Bank(130.0, 1.0, 0.8, PeelSide.LEFT, 2.4, 0.0)), Tuning.BEACH_FACE_SLOPE),
              new Conditions(new Swell(0.2, 9.0, 0.0),
                             List.of(),
                             new Swell(0.0, 4.0, 0.0),
                             new Wind(0.0, 0.0),
                             15.0,
                             15.0),
              0.0);

        assertTrue(draw(100.0).isEmpty());
    }

    /**
     * Test that closing releases the texture of the sheet.
     */
    @Test
    void testClose()
    {
        enter(new Beach(List.of(new Bank(130.0, 1.0, 0.8, PeelSide.LEFT, 2.4, 0.0)), Tuning.BEACH_FACE_SLOPE),
              WEATHER.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT),
              0.0);
        final int texture = present(100.0).get(0).getTexture();
        assertTrue(backend.isAlive(texture));
        assertEquals(SHEET[0], backend.getTextureWidth(texture));
        assertEquals(SHEET[1], backend.getTextureHeight(texture));

        painter.close();

        assertFalse(backend.isAlive(texture));
    }
}
