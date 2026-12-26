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
package com.b3dgs.swellwindow.others;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Utility;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.crowd.Regulars;

/**
 * Test {@link Priority} and {@link DropRule}: whose wave it is, and who takes it anyway.
 */
final class PriorityTest
{
    /** Waves drawn. */
    private static final int WAVES = 4000;

    /**
     * Get a surfer.
     * 
     * @param skill Its skill.
     * @param temper Its temper.
     * @return The surfer.
     */
    private static Regular create(double skill, double temper)
    {
        final Regular any = Regulars.of(5L).get(0);
        return new Regular(0, any.home(), skill, temper, any.board(), any.material(), any.color(), any.suit());
    }

    /**
     * Count the reasons for which a surfer takes the wave of the player.
     * 
     * @param regular The surfer.
     * @param way How far ahead of the player it waits, in meters.
     * @param spoil The chance that it does on purpose.
     * @param often How often it forgets itself.
     * @return The number of waves by reason.
     */
    private static Map<DropReason, Integer> count(Regular regular, double way, double spoil, double often)
    {
        final RandomSource random = new RandomSource(3L);
        final Map<DropReason, Integer> found = new EnumMap<>(DropReason.class);
        for (int wave = 0; wave < WAVES; wave++)
        {
            DropRule.draw(regular, way, spoil, often, random)
                    .ifPresent(reason -> found.merge(reason, Integer.valueOf(1), Integer::sum));
        }
        return found;
    }

    /**
     * Test the constructors of what only has functions.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Priority.class);
        Utility.assertConstructorPrivate(DropRule.class);
        Utility.assertConstructorPrivate(OthersTuning.class);
    }

    /**
     * Test that the deepest has the wave, unless the other one was up long before.
     */
    @Test
    void testFirst()
    {
        final Priority.Claim deep = new Priority.Claim(2.0, 0.0);
        assertTrue(Priority.isFirst(deep, new Priority.Claim(12.0, 0.5)));
        assertFalse(Priority.isFirst(new Priority.Claim(12.0, 0.5), deep));
        assertFalse(Priority.isFirst(deep, new Priority.Claim(12.0, 3.0)));
        assertTrue(Priority.isFirst(new Priority.Claim(12.0, 3.0), deep));
    }

    /**
     * Test why a surfer drops in: who learns because it does not see, the hot blood because it does not care, the one
     * with a grudge on purpose, and nobody from too far.
     */
    @Test
    void testReasons()
    {
        final Map<DropReason, Integer> learner = count(create(0.0, 0.0), 30.0, 0.0, 1.0);
        assertEquals(1, learner.size());
        assertTrue(learner.get(DropReason.BLIND) > WAVES / 10);
        final Map<DropReason, Integer> rude = count(create(1.0, 1.0), 30.0, 0.0, 1.0);
        assertEquals(1, rude.size());
        assertTrue(rude.get(DropReason.RUDE) > WAVES / 10);
        assertEquals(Map.of(), count(create(1.0, 0.0), 30.0, 0.0, 1.0));
        assertEquals(Map.of(DropReason.SPITE, Integer.valueOf(WAVES)), count(create(1.0, 0.0), 30.0, 1.0, 0.0));
        assertEquals(Map.of(), count(create(0.0, 1.0), OthersTuning.DROP_WAY + 1.0, 1.0, 1.0));
        assertEquals(Optional.empty(), DropRule.draw(create(0.0, 1.0), 30.0, 0.0, 0.0, new RandomSource(3L)));
    }
}
