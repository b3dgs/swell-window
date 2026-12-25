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
package com.b3dgs.swellwindow.light;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.GearColor;

/**
 * Test {@link Light}, {@link LightKey}, {@link LightTone}, {@link LightRamp} and {@link LightGrade}.
 */
final class LightTest
{
    /** Color of the dry sand. */
    private static final int SAND = 0xFFE9D2A0;
    /** Color of the foam. */
    private static final int FOAM = 0xFFFAFDFC;
    /** Color of the shallow water. */
    private static final int SHALLOW = 0xFF4CB8AE;
    /** Color of the deep water. */
    private static final int DEEP = 0xFF1F5B92;
    /** The colors looked at. */
    private static final List<Integer> COLORS = List.of(SAND, FOAM, SHALLOW, DEEP);

    /**
     * Get a color in the light of an hour.
     * 
     * @param tone The light.
     * @param color The color.
     * @return The color in the light.
     */
    private static int light(LightTone tone, int color)
    {
        final LightGrade grade = new LightGrade();
        for (int index = 0; index < LightTone.SIZE; index++)
        {
            grade.setParameter(LightFilter.NAMES.get(index), (float) tone.get(index));
        }
        return grade.light(color);
    }

    /**
     * Get a component of a color.
     * 
     * @param color The color.
     * @param rank The rank, 0 for the red, 1 for the green, 2 for the blue.
     * @return The component, from 0 to 255.
     */
    private static int get(int color, int rank)
    {
        return color >> 16 - 8 * rank & 0xFF;
    }

    /**
     * Get the largest change of a component between two lights, over the colors looked at.
     * 
     * @param one A light.
     * @param other Another light.
     * @return The change, from 0 to 255.
     */
    private static int compare(LightTone one, LightTone other)
    {
        int most = 0;
        for (final Integer color : COLORS)
        {
            final int first = light(one, color.intValue());
            final int second = light(other, color.intValue());
            for (int rank = 0; rank < 3; rank++)
            {
                most = Math.max(most, Math.abs(get(first, rank) - get(second, rank)));
            }
        }
        return most;
    }

    /**
     * Test that the morning and the afternoon are the clear light of the day from their start to their end.
     */
    @Test
    void testDay()
    {
        for (final Slot slot : List.of(Slot.MORNING, Slot.AFTERNOON))
        {
            for (double time = 0.0; time < slot.getDuration(); time += 60.0)
            {
                assertTrue(LightKey.at((slot.getStart() + time) / Calendar.SECONDS_PER_HOUR).isNeutral(), slot.name());
            }
        }
        for (final Integer color : COLORS)
        {
            assertEquals(color.intValue(), light(LightTone.NEUTRAL, color.intValue()));
        }
    }

    /**
     * Test the light of the dawn and of the evening: warm sand, foam that stays light and warm, deep water that stays
     * the darkest and blue or violet, shallow water less green.
     */
    @Test
    void testWarm()
    {
        for (final double hour : new double[]
        {
            6.0, 6.5, 7.0, 17.5, 18.0, 18.5, 19.0, 19.5
        })
        {
            final LightTone tone = LightKey.at(hour);
            final int sand = light(tone, SAND);
            assertTrue(get(sand, 0) > get(sand, 1) && get(sand, 1) > get(sand, 2), "sand at " + hour);
            assertTrue(get(sand, 0) - get(sand, 1) > get(SAND, 0) - get(SAND, 1), "copper at " + hour);
            final int foam = light(tone, FOAM);
            assertTrue(get(foam, 0) > 245 && get(foam, 1) > 195 && get(foam, 2) > 155, "foam at " + hour);
            assertTrue(get(foam, 0) - get(foam, 2) > 20, "warm foam at " + hour);
            final int deep = light(tone, DEEP);
            assertTrue(get(deep, 2) > get(deep, 0) + 30 && get(deep, 1) < 100, "deep water at " + hour);
            assertTrue(get(light(tone, SHALLOW), 1) < get(SHALLOW, 1) - 10, "shallow water at " + hour);
        }
        // violet at the end of the evening, steel blue at the start of the day
        final int dusk = light(LightKey.at(19.5), DEEP);
        assertTrue(get(dusk, 0) > get(dusk, 1));
        final int dawn = light(LightKey.at(6.0), DEEP);
        assertTrue(get(dawn, 0) < get(dawn, 1));
    }

    /**
     * Get how far two colors are, on their component that differs the most.
     * 
     * @param one The first color.
     * @param other The second color.
     * @return The distance, from 0 to 255.
     */
    private static int getDistance(int one, int other)
    {
        int most = 0;
        for (int rank = 0; rank < 3; rank++)
        {
            most = Math.max(most, Math.abs(get(one, rank) - get(other, rank)));
        }
        return most;
    }

    /**
     * Get how far a color is from all those of the beach.
     * 
     * @param color The color.
     * @return The part, from 0 for a color of the beach to 1 for a paint.
     */
    private static double getPaint(int color)
    {
        return LightGrade.getPaint(get(color, 0) / 255.0, get(color, 1) / 255.0, get(color, 2) / 255.0);
    }

    /**
     * Test that the colors of the boards and of the wetsuits stay apart from each other and from the skin at the dawn
     * and in the evening, and that the beach keeps none of its own: the light the owner chose does not change on it.
     */
    @Test
    void testPaint()
    {
        final int skin = 0xFFF0B88A;
        final List<GearColor> paints = List.of(GearColor.YELLOW, GearColor.RED, GearColor.BLUE, GearColor.GREEN);
        for (final double hour : new double[] {6.0, 7.0, 17.5, 18.0, 18.5, 19.5})
        {
            final LightTone tone = LightKey.at(hour);
            for (final GearColor paint : paints)
            {
                final int seen = light(tone, paint.getArgb());
                assertTrue(getDistance(seen, light(tone, skin)) >= 20, paint + " from the skin at " + hour);
                for (final GearColor other : paints)
                {
                    assertTrue(paint == other || getDistance(seen, light(tone, other.getArgb())) >= 40,
                               paint + " from " + other + " at " + hour);
                }
            }
        }
        for (final GearColor paint : paints)
        {
            assertEquals(1.0, getPaint(paint.getArgb()), 1.0e-2, paint.name());
        }
        // the reddest and the greenest sand, the bluest water, the greenest water, the foam, the skin
        for (final int color : new int[]
        {
            SAND, FOAM, SHALLOW, DEEP, 0xFFC4A674, 0xFF64BDA5, 0xFF3170A7, 0xFF9AE0CC, 0xFF184D82, skin
        })
        {
            assertEquals(0.0, getPaint(color), Integer.toHexString(color));
        }
    }

    /**
     * Test that the dawn and the evening are clearly apart from the day, and from each other, on the sea and on the
     * sand, from the very start of their slot.
     */
    @Test
    void testApart()
    {
        final LightTone dawn = LightKey.at(6.0);
        for (final double hour : new double[] {17.5, 18.5, 19.5})
        {
            final LightTone evening = LightKey.at(hour);
            for (final int color : new int[] {SHALLOW, SAND})
            {
                assertTrue(getDistance(color, light(dawn, color)) >= 25, "dawn from the day");
                assertTrue(getDistance(color, light(evening, color)) >= 45, "evening from the day at " + hour);
                assertTrue(getDistance(light(dawn, color), light(evening, color)) >= 30, "dawn from " + hour);
            }
            assertTrue(getDistance(DEEP, light(evening, DEEP)) >= 40, "deep water at " + hour);
        }
        assertTrue(getDistance(SHALLOW, light(dawn, SHALLOW)) >= 60);
        assertTrue(getDistance(DEEP, light(dawn, DEEP)) >= 25);
        // the end of the dawn is still not the day
        assertTrue(getDistance(SHALLOW, light(LightKey.at(8.0), SHALLOW)) >= 25);
    }

    /**
     * Test that the light moves without a jump along the whole day at the fastest pace of the clock.
     */
    @Test
    void testSmooth()
    {
        final double step = Tuning.CALENDAR_COMPRESSION / Game.RATE / Calendar.SECONDS_PER_HOUR;
        for (final LightKey key : LightTuning.HOURS)
        {
            assertTrue(compare(LightKey.at(key.hour() - step), LightKey.at(key.hour() + step)) <= 1, "at " + key.hour());
        }
        LightTone last = LightKey.at(5.0);
        for (double hour = 5.0; hour < 21.0; hour += 1.0 / 60.0)
        {
            final LightTone tone = LightKey.at(hour);
            assertTrue(compare(last, tone) <= 5, "at " + hour);
            last = tone;
        }
        assertSame(LightTuning.DAWN, LightKey.at(5.0));
        assertEquals(LightTuning.DUSK, LightKey.at(23.0));
    }

    /**
     * Test that the light goes from a slot to the next one, then from the evening to the next dawn, in a few seconds and
     * without a jump, to the very light of the hour.
     */
    @Test
    void testSlots()
    {
        final Slot[] slots = Slot.values();
        for (int from = 0; from < slots.length; from++)
        {
            final Slot next = slots[(from + 1) % slots.length];
            final double end = Calendar.time(3, slots[from]) + slots[from].getDuration();
            final double start = Calendar.time(from + 1 == slots.length ? 4 : 3, next);
            final Light light = new Light(end);
            assertEquals(LightKey.at(Calendar.timeOfDay(end) / Calendar.SECONDS_PER_HOUR), light.getTone());
            LightTone last = light.getTone();
            for (int step = 0; step <= LightTuning.LIGHT_SECONDS * Game.RATE; step++)
            {
                light.update(1.0 / Game.RATE, start);
                assertTrue(compare(last, light.getTone()) <= 3, slots[from] + " step " + step);
                last = light.getTone();
            }
            assertEquals(LightKey.at(Calendar.timeOfDay(start) / Calendar.SECONDS_PER_HOUR), light.getTone());
        }
    }

    /**
     * Test the lights between two others.
     */
    @Test
    void testMix()
    {
        final LightTone half = LightTone.NEUTRAL.mix(LightTuning.DUSK, 0.5);
        assertEquals(LightTuning.DUSK.get(0) / 2.0, half.get(0), 1.0e-9);
        // the colors of the dusk alone: the day has none
        assertEquals(LightTuning.DUSK.get(1), half.get(1), 1.0e-9);
        assertSame(LightTuning.DUSK, LightTuning.DUSK.mix(LightTuning.DAWN, 0.0));
        assertEquals(LightTuning.DAWN, LightTuning.DUSK.mix(LightTuning.DAWN, 1.0));
        assertEquals(LightTuning.DAWN.hashCode(), LightTuning.DUSK.mix(LightTuning.DAWN, 1.0).hashCode());
        assertTrue(LightTone.NEUTRAL.mix(LightTone.NEUTRAL, 0.5).isNeutral());
        assertNotEquals(LightTuning.DAWN, LightTuning.DUSK);
        assertNotEquals(LightTuning.DAWN.toString(), LightTuning.DUSK.toString());
    }
}
