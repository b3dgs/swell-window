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
package com.b3dgs.swellwindow.body;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link Character}.
 */
final class CharacterTest
{
    /** Precision of the form. */
    private static final double PRECISION = 1.0e-9;

    /**
     * Create a character whose height, weight, level, endurance and form are given.
     * 
     * @param height The height.
     * @param weight The weight.
     * @param level The level.
     * @param endurance The endurance.
     * @param form The form.
     * @return The character.
     */
    private static Character character(double height, double weight, double level, double endurance, double form)
    {
        return new Character(height, weight, level, endurance, form, 0, 0);
    }

    /**
     * Test the character of a new game.
     */
    @Test
    void testInitial()
    {
        final Character character = Character.initial();
        assertEquals(Tuning.CAREER_HEIGHT, character.height());
        assertEquals(Tuning.CAREER_WEIGHT, character.weight());
        assertEquals(Tuning.CAREER_LEVEL, character.level());
        assertEquals(Tuning.CAREER_ENDURANCE, character.endurance());
        assertEquals(Tuning.CAREER_FORM, character.form());
        assertEquals(Tuning.CAREER_MONEY, character.money());
        assertEquals(Tuning.CAREER_LEAVE_START, character.leaveDays());
    }

    /**
     * Test that the form falls with the fatigue and comes back with rest, between its floor and 1, and nothing else
     * changes.
     */
    @Test
    void testForm()
    {
        final Character initial = Character.initial();
        final Character tired = initial.tired(0.5);
        assertEquals(initial.form() - 0.5, tired.form(), PRECISION);
        assertEquals(tired.form() + Tuning.CAREER_REST, tired.rested().form(), PRECISION);
        assertEquals(Tuning.CAREER_FORM_FLOOR, initial.tired(2.0).form());
        assertEquals(1.0, initial.rested().form());
        assertEquals(initial, initial.tired(0.0));
        assertEquals(initial, initial.tired(2.0).tired(0.0).rested().rested().rested().rested().rested().rested());
        assertThrows(IllegalArgumentException.class, () -> initial.tired(-1.0));
    }

    /**
     * Test the pay and the leave days.
     */
    @Test
    void testPayAndLeave()
    {
        final Character initial = Character.initial();
        assertEquals(initial.money() + Tuning.CAREER_PAY, initial.paid().money());
        assertEquals(initial.leaveDays(), initial.paid().leaveDays());
        assertEquals(3, initial.withLeaveDays(3).leaveDays());
        assertEquals(initial.money(), initial.withLeaveDays(3).money());
        assertThrows(IllegalArgumentException.class, () -> initial.withLeaveDays(-1));
    }

    /**
     * Test that the tank grows with the endurance.
     */
    @Test
    void testTank()
    {
        assertTrue(Tuning.CAREER_TANK_MIN > 0.0);
        assertTrue(Tuning.CAREER_TANK_MIN < Tuning.CAREER_TANK_MAX);
        assertEquals(Tuning.CAREER_TANK_MIN, character(1.0, 1.0, 0.0, 0.0, 1.0).tank(), PRECISION);
        assertEquals(Tuning.CAREER_TANK_MAX, character(1.0, 1.0, 0.0, 1.0, 1.0).tank(), PRECISION);
    }

    /**
     * Test that the level rises with the waves and the manoeuvres and the endurance with the time, the less the higher
     * they are, never up to 1, and that what a session gave can be taken back.
     */
    @Test
    void testTrained()
    {
        final Character initial = Character.initial();
        final Character waves = initial.trained(10, 0, 0.0);
        assertTrue(waves.level() > initial.level());
        assertEquals(initial.endurance(), waves.endurance());
        assertTrue(initial.trained(10, 5, 0.0).level() > waves.level());
        final Character water = initial.trained(0, 0, 600.0);
        assertEquals(initial.level(), water.level(), PRECISION);
        assertTrue(water.endurance() > initial.endurance());
        assertEquals(initial.trained(4, 6, 60.0).trained(6, 3, 120.0).level(),
                     initial.trained(10, 9, 180.0).level(),
                     PRECISION);

        final Character master = initial.trained(1_000_000, 0, 0.0);
        assertTrue(master.level() <= 1.0);
        final double high = initial.withLevel(0.8).trained(10, 0, 0.0).level() - 0.8;
        assertTrue(high < waves.level() - initial.level());

        final Character back = initial.trained(12, 9, 600.0).untrained(12, 9, 600.0);
        assertEquals(initial.level(), back.level(), PRECISION);
        assertEquals(initial.endurance(), back.endurance(), PRECISION);
        assertEquals(initial, initial.untrained(500, 0, 60_000.0));
        assertThrows(IllegalArgumentException.class, () -> initial.trained(-1, 0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> initial.trained(0, -1, 0.0));
        assertThrows(IllegalArgumentException.class, () -> initial.trained(0, 0, -1.0));
    }

    /**
     * Test that the skills fade by the same part each day, never under those of a new game, and that nothing else
     * changes.
     */
    @Test
    void testFaded()
    {
        final Character initial = Character.initial();
        assertEquals(initial, initial.faded());
        final Character trained = initial.trained(100, 100, 6000.0);
        final Character faded = trained.faded();
        assertEquals(trained.level() - ProgressTuning.FADE_DAY, faded.level(), PRECISION);
        assertEquals(trained.endurance() - ProgressTuning.FADE_DAY, faded.endurance(), PRECISION);
        assertEquals(trained.money(), faded.money());
        assertEquals(trained.form(), faded.form());
        Character idle = trained;
        for (int day = 0; day < 1000; day++)
        {
            idle = idle.faded();
        }
        assertEquals(initial, idle);
        final Character beginner = character(1.0, 1.0, 0.0, 0.0, 1.0);
        assertEquals(beginner, beginner.faded());
        assertEquals(beginner, beginner.untrained(1, 1, 60.0));
    }

    /**
     * Test that the values out of their bounds are refused.
     */
    @Test
    void testInvalid()
    {
        final double under = Tuning.CAREER_FORM_FLOOR / 2.0;
        assertThrows(IllegalArgumentException.class, () -> character(0.0, 1.0, 0.0, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 0.0, 0.0, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 1.0, -0.1, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 1.0, 1.1, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 1.0, 0.0, Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 1.0, 0.0, 1.1, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 1.0, 0.0, 0.0, under));
        assertThrows(IllegalArgumentException.class, () -> new Character(1.0, 1.0, 0.0, 0.0, 1.0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Character(1.0, 1.0, 0.0, 0.0, 1.0, 0, -1));
    }
}
