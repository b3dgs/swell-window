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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;

/**
 * Test {@link ViewEase} and {@link FarView}.
 */
final class ViewEaseTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** The largest change of the speed in a step, as a part of the largest speed. */
    private static final double CALM = 0.13;

    /**
     * Go on for a time, and check that the speed never changes at once.
     * 
     * @param ease The value.
     * @param before Its value at the step before.
     * @param seconds The time, in seconds.
     * @return Its value at the last step but one.
     */
    private static double run(ViewEase ease, double before, double seconds)
    {
        double last = before;
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            final double value = ease.getValue();
            ease.update(STEP);
            assertEquals(value - last, ease.getValue() - value, CALM * 1.5 * STEP, "step " + step);
            last = value;
        }
        return last;
    }

    /**
     * Test the curve: slow at the start, the fastest in the middle, slow at the end, at its value on time.
     */
    @Test
    void testCurve()
    {
        final ViewEase ease = new ViewEase(0.0);
        ease.go(1.0, 1.0);
        double last = run(ease, 0.0, 0.1);
        assertTrue(ease.getValue() < 0.03, "start " + ease.getValue());
        last = run(ease, last, 0.4);
        assertEquals(0.5, ease.getValue(), PRECISION);
        last = run(ease, last, 0.4);
        assertTrue(ease.getValue() > 0.97, "end " + ease.getValue());
        run(ease, last, 0.1);
        assertEquals(1.0, ease.getValue());
        assertEquals(1.0, ease.getTarget());
        ease.update(STEP);
        assertEquals(1.0, ease.getValue());
    }

    /**
     * Test a value sent back on its way: it slows down, turns and goes back, without any jump.
     */
    @Test
    void testBack()
    {
        final ViewEase ease = new ViewEase(0.0);
        ease.go(1.0, 1.0);
        double last = run(ease, 0.0, 0.5);
        ease.go(0.0, 1.0);
        last = run(ease, last, 0.1);
        assertTrue(ease.getValue() > 0.5, "still on its way " + ease.getValue());
        run(ease, last, 0.9);
        assertEquals(0.0, ease.getValue());
    }

    /**
     * Go on with a far view.
     * 
     * @param far The view.
     * @param seconds The time, in seconds.
     */
    private static void run(FarView far, double seconds)
    {
        for (long step = Math.round(seconds * Game.RATE); step > 0; step--)
        {
            far.update(STEP);
        }
    }

    /**
     * Test that the far view opens, holds and closes by itself, and stays for as long again when asked again.
     */
    @Test
    void testFar()
    {
        final FarView far = new FarView();
        run(far, 1.0);
        assertEquals(0.0, far.getPart());
        far.open();
        assertTrue(far.isAsked());
        run(far, FarTuning.FAR_OPEN_SECONDS);
        assertEquals(1.0, far.getPart());
        run(far, FarTuning.FAR_HOLD_SECONDS - 0.1);
        assertEquals(1.0, far.getPart());
        far.open();
        run(far, FarTuning.FAR_HOLD_SECONDS - 0.1);
        assertEquals(1.0, far.getPart());
        assertTrue(far.isAsked());
        run(far, 0.1 + FarTuning.FAR_CLOSE_SECONDS / 2.0);
        assertEquals(0.5, far.getPart(), 0.03);
        assertEquals(Boolean.FALSE, Boolean.valueOf(far.isAsked()));
        run(far, FarTuning.FAR_CLOSE_SECONDS / 2.0 + 0.1);
        assertEquals(0.0, far.getPart());
        run(far, 10.0);
        assertEquals(0.0, far.getPart());
    }

    /**
     * Test that the far view closes at once when asked, and opens again from where it is.
     */
    @Test
    void testClose()
    {
        final FarView far = new FarView();
        far.open();
        run(far, 2.0);
        far.close(FarTuning.FAR_CLOSE_SECONDS);
        run(far, FarTuning.FAR_CLOSE_SECONDS / 2.0);
        far.open();
        final double part = far.getPart();
        run(far, 0.5);
        assertTrue(far.getPart() > part - 0.3 && far.getPart() > 0.0);
        run(far, FarTuning.FAR_OPEN_SECONDS);
        assertEquals(1.0, far.getPart());
        far.close(FarTuning.FAR_HASTE_SECONDS);
        run(far, FarTuning.FAR_HASTE_SECONDS);
        assertEquals(0.0, far.getPart());
    }
}
