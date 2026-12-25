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
package com.b3dgs.swellwindow.career;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.ride.Manoeuvre;

/**
 * Test {@link CareerPractice}.
 */
final class CareerPracticeTest
{
    /**
     * Test that the constructor is private.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        final Constructor<CareerPractice> constructor = CareerPractice.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        assertThrows(InvocationTargetException.class, constructor::newInstance);
    }

    /**
     * Test what a session known by its count teaches: each count its own skills.
     */
    @Test
    void testLearn()
    {
        assertEquals(Skills.INITIAL, CareerPractice.learn(Skills.INITIAL, LogCount.NONE));
        final LogCount broken = new LogCount(0.0, LogWaves.NONE, 3, 2, 0.5, LogEnd.ASKED);
        final Skills dived = CareerPractice.learn(Skills.INITIAL, broken);
        assertTrue(dived.get(Skill.DUCK_DIVE) > Skill.DUCK_DIVE.getStart());
        assertTrue(dived.get(Skill.BREATH) > Skill.BREATH.getStart());
        assertEquals(Skills.INITIAL.getLevel(), dived.getLevel());
        final LogWaves waves = new LogWaves(4, 4.0, 1.0, 50.0, 6.0, 8.0, 2);
        final Skills ridden = CareerPractice.learn(Skills.INITIAL, new LogCount(60.0, waves, 0, 0, 0.5, LogEnd.ASKED));
        for (final Skill skill : Skill.values())
        {
            final boolean trained = switch (skill)
            {
                case DUCK_DIVE, BREATH, FLOATER, TUBE, AERIAL -> false;
                default -> true;
            };
            assertEquals(Boolean.valueOf(trained), Boolean.valueOf(ridden.get(skill) > skill.getStart()), skill.name());
        }
    }

    /**
     * Test the skills of an older game without any session: its level opens the same manoeuvres, whose skills are at
     * it, and the others wait at the value of a new game.
     * 
     * @param level The level.
     */
    @ParameterizedTest
    @ValueSource(doubles =
    {
        0.1, 0.2, 0.25, 0.5, 0.9
    })
    void testDeduce(double level)
    {
        final Skills skills = CareerPractice.deduce(level, 0.4, LogBook.EMPTY);
        assertEquals(level, skills.getLevel());
        assertEquals(0.4, skills.get(Skill.ENDURANCE));
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            final Skill skill = manoeuvre.getSkill();
            assertEquals(level >= manoeuvre.getLevel() ? level : skill.getStart(), skills.get(skill));
        }
        assertEquals(Skill.PADDLING.getStart(), skills.get(Skill.PADDLING));
    }
}
