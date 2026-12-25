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
package com.b3dgs.swellwindow.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * Test {@link SkillScreen}.
 */
final class SkillScreenTest
{
    /**
     * Surf a session that teaches some skills, back on the calendar.
     * 
     * @param robot The player, on a day it can surf.
     * @param learned The skills after it.
     */
    private static void surf(ScreenRobot robot, Skills learned)
    {
        LogScript.reachOpen(robot.flow.getCareer().orElseThrow());
        robot.flow.setSlot(Slot.DAWN);
        robot.flow.ask(FlowMove.GO_SURFING);
        robot.step();
        robot.flow.endSession(new CareerCost(600.0, 0.5),
                              LogScript.count(600.0),
                              robot.flow.getCareer().orElseThrow().getGear().getSet(),
                              learned);
        robot.step();
    }

    /**
     * Test the way to the skills with the keys, along them, and back to the character.
     */
    @Test
    void testKeys()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.click("tab-character");
            robot.press(Key.DOWN, Key.RIGHT);
            assertEquals(CharacterScreen.SKILLS, robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.SKILLS, robot.flow.getScreen());
            assertEquals("skill-0", robot.getFocus());
            assertTrue(robot.getTexts().stream().anyMatch(text -> text.endsWith("It opens the manoeuvres.")));
            robot.press(Key.DOWN);
            assertEquals("skill-1", robot.getFocus());
            assertTrue(robot.getTexts().stream().anyMatch(text -> text.startsWith("Each wave you paddle for raises it")));
            robot.press(Key.RIGHT);
            assertEquals("skill-8", robot.getFocus());
            assertTrue(robot.getTexts().stream().anyMatch(text -> text.startsWith("Each press for it raises it")));
            // a press only looks at it
            robot.press(Key.ENTER);
            assertEquals("skill-8", robot.getFocus());
            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.CHARACTER, robot.flow.getScreen());
        }
    }

    /**
     * Test the way there and back with the mouse or a finger alone.
     */
    @Test
    void testPointer()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.click("tab-character");
            robot.click(CharacterScreen.SKILLS);
            robot.click("skill-5");
            assertEquals("skill-5", robot.getFocus());
            assertTrue(robot.getTexts().stream().anyMatch(text -> text.startsWith("Each effort raises it")));
            robot.click(SkillScreen.BACK_BUTTON);
            assertEquals(FlowScreen.CHARACTER, robot.flow.getScreen());
            robot.click(CharacterScreen.SKILLS);
            robot.click("tab-character");
            assertEquals(FlowScreen.CHARACTER, robot.flow.getScreen());
        }
    }

    /**
     * Test what is said of a new game, then of the skills a session raised, from the summary of the calendar.
     */
    @Test
    void testRisen()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.click("tab-character");
            robot.click(CharacterScreen.SKILLS);
            final List<String> fresh = robot.getTexts();
            assertEquals(12L, fresh.stream().filter("10.0%"::equals).count() - 1L);
            assertTrue(fresh.containsAll(List.of("Next: Floater at 20%",
                                                 "Opens at level 20%",
                                                 "Opens at level 50%",
                                                 "80 points",
                                                 "100 points",
                                                 "Green x1.00, cost x1.00")),
                       fresh.toString());

            surf(robot, Skills.INITIAL.with(Skill.PADDLING, 0.113).with(Skill.SNAP, 0.16).with(Skill.BREATH, 0.1002));
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertTrue(robot.getTexts().contains("Snap +6.0%, Paddling +1.3%"), robot.getTexts().toString());
            robot.click(CharacterScreen.SKILLS);
            final List<String> risen = robot.getTexts();
            assertTrue(risen.containsAll(List.of("16.0% (+6.0)", "11.3% (+1.3)", "11.5% (+1.5)")), risen.toString());
            robot.flow.ask(FlowMove.NEXT_DAY);
            robot.step();
            robot.flow.ask(FlowMove.SKILLS);
            robot.step();
            assertTrue(robot.getTexts().contains("16.0%"), robot.getTexts().toString());
        }
    }

    /**
     * Test the summary of a session that raised nothing enough to be told, as the one of an older save.
     */
    @Test
    void testNothing()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            surf(robot, Skills.INITIAL.with(Skill.SNAP, 0.1003));
            assertTrue(robot.getTexts().stream().noneMatch(text -> text.contains("+")), robot.getTexts().toString());
            robot.assertReadable("nothing");
            robot.click(CharacterScreen.SKILLS);
            assertTrue(robot.getTexts().stream().noneMatch(text -> text.contains("+")), robot.getTexts().toString());
        }
    }

    /**
     * Test that every text fits in each language: a new game, one half way after a session, the best skills, and those
     * that fade.
     * 
     * @param language The language.
     */
    @ParameterizedTest
    @ValueSource(strings =
    {
        "en", "fr", "es", "de", "pt", "it"
    })
    void testLanguages(String language)
    {
        try (ScreenRobot robot = new ScreenRobot(language))
        {
            robot.newGame();
            robot.click("tab-character");
            robot.click(CharacterScreen.SKILLS);
            for (int rank = 0; rank <= Skill.values().length; rank++)
            {
                robot.click("skill-" + rank);
                robot.assertReadable("skill-" + rank);
            }
            for (final double level : new double[] {0.35, 1.0})
            {
                robot.flow.ask(FlowMove.CALENDAR);
                surf(robot, Skills.of(level));
                robot.assertReadable("summary " + level);
                robot.click(CharacterScreen.SKILLS);
                robot.assertReadable("skills " + level);
            }
            final Career career = robot.flow.getCareer().orElseThrow();
            while (!career.isFading())
            {
                career.nextDay();
            }
            robot.click("tab-character");
            robot.click(CharacterScreen.SKILLS);
            robot.assertReadable("fading");
        }
    }
}
