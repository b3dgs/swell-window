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
package com.b3dgs.swellwindow.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link Desktop}.
 */
final class DesktopTest
{
    /** The first scene check, shared with the Android check: game/src/test/resources. */
    private static final String FIRST_SCENE_CHECK = "/first-scene-check.json";
    /** Mask of a color channel. */
    private static final int CHANNEL = 0xFF;
    /** Bits of a color channel. */
    private static final int BITS = 8;
    /** Number of color channels. */
    private static final int CHANNELS = 3;
    /** Looks at the screen, a tenth of a second apart, before the first scene is said missing. */
    private static final int SCENE_ATTEMPTS = 100;

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        final Constructor<Desktop> constructor = Desktop.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                                                                 constructor::newInstance);
        assertInstanceOf(UnsupportedOperationException.class, exception.getCause());
    }

    /**
     * Test that the first scene check has the aspect of the logical frame, finds it between the black bars, and refuses
     * a frame of one color, even one of its own.
     * 
     * @throws IOException If the check cannot be read.
     */
    @Test
    void testFirstSceneCheck() throws IOException
    {
        final Configuration check = readCheck();
        final Configuration aspect = check.getObject("aspect");
        assertEquals(Tuning.VIEW_WIDTH * aspect.getInt("height"), Tuning.VIEW_HEIGHT * aspect.getInt("width"));
        assertEquals(new Rectangle(0, 40, 1280, 720), findFrame(1280, 800, aspect));
        assertEquals(new Rectangle(0, 0, 1280, 720), findFrame(1280, 720, aspect));
        assertEquals(new Rectangle(240, 0, 1920, 1080), findFrame(2400, 1080, aspect));

        final BufferedImage image = new BufferedImage(320, 200, BufferedImage.TYPE_INT_RGB);
        assertFalse(findFailures(image).isEmpty());
        for (final Configuration region : getRegions(check))
        {
            final int color = Integer.parseInt(region.getString("color").substring(1), 16);
            for (int index = 0; index < image.getWidth() * image.getHeight(); index++)
            {
                image.setRGB(index % image.getWidth(), index / image.getWidth(), color);
            }
            assertFalse(findFailures(image).isEmpty(), region.getString("name"));
        }
    }

    /**
     * Test that the launcher covers the screen with its first scene until its window is closed.
     * 
     * @throws Exception If the display cannot be observed.
     */
    @Test
    @EnabledIfSystemProperty(named = "screenTest", matches = "true")
    void testCoversScreenWithFirstSceneUntilClosed() throws Exception
    {
        final Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                                                    .getDefaultScreenDevice()
                                                    .getDefaultConfiguration()
                                                    .getBounds();
        final AtomicReference<Throwable> error = new AtomicReference<>();
        final Thread game = new Thread(() -> Desktop.main(new String[0]));
        game.setUncaughtExceptionHandler((thread, failure) -> error.set(failure));
        final long start = System.nanoTime();
        game.start();

        final Frame frame = awaitVisibleFrame(game);
        assertNotNull(frame, () -> "No game window, launcher error " + error.get());
        System.out.println("Desktop startup to visible frame (ms) "
                           + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
        try
        {
            final Robot robot = new Robot();
            // the window shows before the scene is loaded, longer on a busy machine
            List<String> failures = findFailures(robot.createScreenCapture(screen));
            for (int attempt = 0; attempt < SCENE_ATTEMPTS && !failures.isEmpty(); attempt++)
            {
                robot.delay(100);
                failures = findFailures(robot.createScreenCapture(screen));
            }
            System.out.println("Desktop startup to first scene (ms) "
                               + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));

            assertTrue(game.isAlive());
            assertEquals(screen, frame.getBounds());
            assertEquals(List.of(), failures);
        }
        finally
        {
            EventQueue.invokeAndWait(() -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
            game.join(TimeUnit.SECONDS.toMillis(10));
        }
        assertFalse(game.isAlive());
        assertNull(error.get());
    }

    /**
     * Test that the keyboard reaches the game: Escape quits.
     * 
     * @throws Exception If the display cannot be observed.
     */
    @Test
    @EnabledIfSystemProperty(named = "screenTest", matches = "true")
    void testQuitsWithEscape() throws Exception
    {
        final Thread game = new Thread(() -> Desktop.main(new String[0]));
        game.start();
        final Frame frame = awaitVisibleFrame(game);
        assertNotNull(frame);
        final Robot robot = new Robot();
        // without a window manager, a click gives the focus; the right button does nothing on the menu
        final Rectangle bounds = frame.getBounds();
        robot.mouseMove(bounds.x + bounds.width - 2, bounds.y + bounds.height - 2);
        robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
        for (int attempt = 0; attempt < 50 && !hasFocus(); attempt++)
        {
            robot.delay(100);
        }
        assertTrue(hasFocus());

        robot.keyPress(KeyEvent.VK_ESCAPE);
        robot.keyRelease(KeyEvent.VK_ESCAPE);

        game.join(TimeUnit.SECONDS.toMillis(10));
        assertFalse(game.isAlive());
    }

    /**
     * Check if a component of the game has the keyboard.
     * 
     * @return <code>true</code> if one has it, <code>false</code> else.
     */
    private static boolean hasFocus()
    {
        return KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner() != null;
    }

    /**
     * Wait for the game window to be visible.
     * 
     * @param game The game thread.
     * @return The visible frame, <code>null</code> if none after the delay or if the game stopped.
     * @throws Exception If the wait is interrupted.
     */
    private static Frame awaitVisibleFrame(Thread game) throws Exception
    {
        final AtomicReference<Frame> window = new AtomicReference<>();
        for (int attempt = 0; attempt < 100 && game.isAlive() && window.get() == null; attempt++)
        {
            game.join(100);
            EventQueue.invokeAndWait(() ->
            {
                for (final Frame frame : Frame.getFrames())
                {
                    if (frame.isShowing())
                    {
                        window.set(frame);
                    }
                }
            });
        }
        return window.get();
    }

    /**
     * Read the first scene check.
     * 
     * @return The check.
     * @throws IOException If the check cannot be read.
     */
    private static Configuration readCheck() throws IOException
    {
        try (InputStream input = DesktopTest.class.getResourceAsStream(FIRST_SCENE_CHECK))
        {
            assertNotNull(input, FIRST_SCENE_CHECK);
            return new Configuration(new JsonReader().read(input.readAllBytes(), FIRST_SCENE_CHECK).asObject());
        }
    }

    /**
     * Get the regions of the first scene check.
     * 
     * @param check The check.
     * @return The regions, one at least.
     */
    private static List<Configuration> getRegions(Configuration check)
    {
        final JsonArray array = check.getArray("regions");
        final List<Configuration> regions = new ArrayList<>();
        for (int index = 0; index < array.size(); index++)
        {
            regions.add(new Configuration(array.get(index).asObject()));
        }
        assertFalse(regions.isEmpty());
        return regions;
    }

    /**
     * Find the logical frame in an image: the largest centered rectangle of its aspect.
     * 
     * @param width The width of the image.
     * @param height The height of the image.
     * @param aspect The aspect: a width and a height.
     * @return The frame.
     */
    private static Rectangle findFrame(int width, int height, Configuration aspect)
    {
        final double ratio = aspect.getInt("width") / (double) aspect.getInt("height");
        final int frameWidth = (int) Math.min(width, Math.round(height * ratio));
        final int frameHeight = (int) Math.min(height, Math.round(width / ratio));
        return new Rectangle((width - frameWidth) / 2, (height - frameHeight) / 2, frameWidth, frameHeight);
    }

    /**
     * Get the share of the pixels of a region close to its color.
     * 
     * @param image The image.
     * @param frame The logical frame in the image.
     * @param region The region, in fractions of the frame from its top left.
     * @return The share, from 0 to 1.
     */
    private static double getShare(BufferedImage image, Rectangle frame, Configuration region)
    {
        final int color = Integer.parseInt(region.getString("color").substring(1), 16);
        final int tolerance = region.getInt("tolerance");
        final int left = (int) Math.ceil(region.getDouble("x") * frame.width);
        final int top = (int) Math.ceil(region.getDouble("y") * frame.height);
        final int right = (int) Math.floor((region.getDouble("x") + region.getDouble("width")) * frame.width);
        final int bottom = (int) Math.floor((region.getDouble("y") + region.getDouble("height")) * frame.height);
        long matching = 0L;
        for (int y = top; y < bottom; y++)
        {
            for (int x = left; x < right; x++)
            {
                if (isClose(image.getRGB(frame.x + x, frame.y + y), color, tolerance))
                {
                    matching++;
                }
            }
        }
        return matching / (double) ((right - left) * (bottom - top));
    }

    /**
     * Get the regions of the first scene check an image fails: too few pixels of the color, or too many.
     * 
     * @param image The image to check.
     * @return The name and the coverage of each, none if the image passes.
     * @throws IOException If the check cannot be read.
     */
    private static List<String> findFailures(BufferedImage image) throws IOException
    {
        final Configuration check = readCheck();
        final Rectangle frame = findFrame(image.getWidth(), image.getHeight(), check.getObject("aspect"));
        final List<String> failures = new ArrayList<>();
        for (final Configuration region : getRegions(check))
        {
            final double share = getShare(image, frame, region);
            if (share < region.getDouble("coverage") || share > region.getDouble("most"))
            {
                failures.add(region.getString("name") + " " + share);
            }
        }
        return failures;
    }

    /**
     * Tell whether two colors differ by at most a tolerance on each channel.
     * 
     * @param rgb The pixel, alpha ignored.
     * @param color The expected color, alpha ignored.
     * @param tolerance The largest difference of a channel.
     * @return <code>true</code> if the pixel is close to the color.
     */
    private static boolean isClose(int rgb, int color, int tolerance)
    {
        boolean close = true;
        for (int channel = 0; channel < CHANNELS; channel++)
        {
            final int shift = channel * BITS;
            close &= Math.abs((rgb >> shift & CHANNEL) - (color >> shift & CHANNEL)) <= tolerance;
        }
        return close;
    }
}
