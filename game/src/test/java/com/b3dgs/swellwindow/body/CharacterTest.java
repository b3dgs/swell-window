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
     * Create a character whose height, weight and form are given.
     * 
     * @param height The height.
     * @param weight The weight.
     * @param form The form.
     * @return The character.
     */
    private static Character character(double height, double weight, double form)
    {
        return new Character(height, weight, Skills.INITIAL, form, 0, 0);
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
        assertEquals(Skills.INITIAL, character.skills());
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
     * Test that only the skills change with what a session taught and with the days without any.
     */
    @Test
    void testSkills()
    {
        final Character initial = Character.initial();
        final Skills learned = Skills.INITIAL.with(Skill.PADDLING, 0.4);
        final Character trained = initial.withSkills(learned);
        assertEquals(learned, trained.skills());
        assertEquals(initial, trained.withSkills(initial.skills()));
        assertEquals(initial.withSkills(learned.faded()), trained.faded());
        assertEquals(initial, initial.faded());
    }

    /**
     * Test that the values out of their bounds are refused.
     */
    @Test
    void testInvalid()
    {
        final double under = Tuning.CAREER_FORM_FLOOR / 2.0;
        assertThrows(IllegalArgumentException.class, () -> character(0.0, 1.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> character(1.0, 1.0, under));
        assertThrows(IllegalArgumentException.class, () -> new Character(1.0, 1.0, Skills.INITIAL, 1.0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Character(1.0, 1.0, Skills.INITIAL, 1.0, 0, -1));
    }
}
