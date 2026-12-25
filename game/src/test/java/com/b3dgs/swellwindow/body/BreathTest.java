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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link Breath}, and what its danger zone does to {@link Energy}.
 */
final class BreathTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /**
     * Test the numbers: the warning comes before the danger zone, the foam takes more than the way under a wave without
     * the board, rest gives more than the paddling, and the danger zone takes much more than the paddling.
     */
    @Test
    void testTuning()
    {
        assertTrue(BreathTuning.BREATH_SHORT > BreathTuning.BREATH_DANGER && BreathTuning.BREATH_SHORT < 1.0);
        assertTrue(BreathTuning.BREATH_DANGER > 0.0);
        assertTrue(BreathTuning.BREATH_FOAM > BreathTuning.BREATH_BAIL && BreathTuning.BREATH_BAIL > 0.0);
        assertTrue(BreathTuning.BREATH_REST > BreathTuning.BREATH_EASY && BreathTuning.BREATH_EASY > 0.0);
        assertTrue(BreathTuning.BREATH_DRAIN > 5.0 * EnergyTuning.ENERGY_PADDLE);
        final double tumble = Tuning.PASS_TUMBLE_SECONDS_MIN * BreathTuning.BREATH_FOAM;
        assertTrue(BreathTuning.BREATH_DIVE < tumble, "a poor dive is better than none");
        assertTrue(Tuning.PASS_TUMBLE_SECONDS_MAX * BreathTuning.BREATH_FOAM < BreathTuning.BREATH_TANK);
    }

    /**
     * Test the ways of the breath in the states: down in the foam, less beside a board thrown away, the same under a
     * dive, up at the surface and more at rest, within its tank.
     */
    @Test
    void testStates()
    {
        final Breath breath = new Energy().getBreath();
        assertEquals(BreathTuning.BREATH_TANK, breath.getSize());
        assertEquals(breath.getSize(), breath.getLevel());
        breath.update(3.0, SurferState.TUMBLING);
        double level = BreathTuning.BREATH_TANK - 3.0 * BreathTuning.BREATH_FOAM;
        assertEquals(level, breath.getLevel(), PRECISION);
        breath.update(2.0, SurferState.BAILING);
        level -= 2.0 * BreathTuning.BREATH_BAIL;
        assertEquals(level, breath.getLevel(), PRECISION);
        breath.update(5.0, SurferState.DIVING);
        assertEquals(level, breath.getLevel(), PRECISION);
        for (final SurferState state : new SurferState[] {SurferState.PADDLING, SurferState.CHASING, SurferState.RIDING})
        {
            breath.update(1.0, state);
            level += BreathTuning.BREATH_EASY;
            assertEquals(level, breath.getLevel(), PRECISION);
        }
        for (final SurferState state : new SurferState[] {SurferState.FLOATING, SurferState.STANDING})
        {
            breath.update(1.0, state);
            level += BreathTuning.BREATH_REST;
            assertEquals(level, breath.getLevel(), PRECISION);
        }
        breath.update(1000.0, SurferState.FLOATING);
        assertEquals(BreathTuning.BREATH_TANK, breath.getLevel());
        breath.update(1000.0, SurferState.TUMBLING);
        assertEquals(0.0, breath.getLevel());
    }

    /**
     * Test that the best dive costs nothing, and the poorest one the most.
     */
    @Test
    void testDive()
    {
        final Breath breath = new Energy().getBreath();
        breath.dive(1.0);
        assertEquals(BreathTuning.BREATH_TANK, breath.getLevel());
        breath.dive(0.5);
        assertEquals(BreathTuning.BREATH_TANK - BreathTuning.BREATH_DIVE / 2.0, breath.getLevel(), PRECISION);
        breath.dive(0.0);
        assertEquals(BreathTuning.BREATH_TANK - 1.5 * BreathTuning.BREATH_DIVE, breath.getLevel(), PRECISION);
        assertThrows(IllegalArgumentException.class, () -> breath.dive(Double.NaN));
    }

    /**
     * Test that the warning comes before the danger zone, and that the endurance and its mark fall fast there only,
     * until the breath is back.
     */
    @Test
    void testDanger()
    {
        final Energy energy = new Energy();
        final Breath breath = energy.getBreath();
        assertFalse(breath.isShort());
        double warned = 0.0;
        while (!breath.isDanger())
        {
            energy.update(STEP, SurferState.TUMBLING, false);
            warned += breath.isShort() ? STEP : 0.0;
        }
        assertTrue(breath.isShort());
        assertTrue(warned > 1.0, "warned for " + warned);
        final EnergyTank endurance = energy.getEndurance();
        assertTrue(endurance.getLevel() > endurance.getSize() - 1.0);

        energy.update(1.0, SurferState.TUMBLING, false);
        final double level = endurance.getLevel();
        final double mark = endurance.getMark();
        double seconds = 0.0;
        while (breath.isDanger())
        {
            energy.update(STEP, SurferState.PADDLING, false);
            seconds += STEP;
        }
        final double lost = seconds * BreathTuning.BREATH_DRAIN;
        assertEquals(level - lost, endurance.getLevel(), 0.1);
        assertTrue(mark - endurance.getMark() >= 0.99 * lost * EnergyTuning.ENERGY_WEAR_TUMBLE);
        final double left = endurance.getLevel();
        energy.update(1.0, SurferState.PADDLING, false);
        assertEquals(left, endurance.getLevel(), PRECISION);
    }

    /**
     * Test that a surfer kept in the danger zone ends exhausted.
     */
    @Test
    void testExhausted()
    {
        final Energy energy = new Energy(80.0, 1.0, Difficulty.REAL);
        double seconds = 0.0;
        while (!energy.isExhausted())
        {
            energy.update(STEP, SurferState.TUMBLING, false);
            seconds += STEP;
        }
        final double foam = (1.0 - BreathTuning.BREATH_DANGER) * BreathTuning.BREATH_TANK / BreathTuning.BREATH_FOAM;
        assertTrue(seconds > foam && seconds < foam + 80.0 / BreathTuning.BREATH_DRAIN + 1.0, "after " + seconds);
    }

    /**
     * Test the factors of each difficulty on what is lost, on what comes back and on what the danger zone takes.
     * 
     * @param difficulty The difficulty.
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void testDifficulty(Difficulty difficulty)
    {
        final Energy energy = new Energy(100.0, 1.0, difficulty);
        final Breath breath = energy.getBreath();
        breath.update(2.0, SurferState.TUMBLING);
        breath.dive(0.0);
        final double cost = difficulty.getCost() * (2.0 * BreathTuning.BREATH_FOAM + BreathTuning.BREATH_DIVE);
        assertEquals(BreathTuning.BREATH_TANK - cost, breath.getLevel(), PRECISION);
        breath.update(1.0, SurferState.PADDLING);
        final double back = difficulty.getRest() * BreathTuning.BREATH_EASY;
        assertEquals(BreathTuning.BREATH_TANK - cost + back, breath.getLevel(), PRECISION);

        breath.update(100.0, SurferState.TUMBLING);
        energy.update(1.0, SurferState.PADDLING, false);
        // with the little the time in the water takes from the mark
        assertEquals(100.0 - difficulty.getCost() * BreathTuning.BREATH_DRAIN,
                     energy.getEndurance().getLevel(),
                     0.05);
    }

    /**
     * Test what the skills change: a larger breath, a poor dive that costs less of it, and the time in the foam that
     * trains it, as an effort trains the endurance and the cold does not.
     */
    @Test
    void testSkills()
    {
        final Training training = new Training(Skills.of(1.0));
        final Breath breath = new Energy(100.0, 1.0, Difficulty.REAL, training).getBreath();
        assertEquals(SkillTuning.BREATH * BreathTuning.BREATH_TANK, breath.getSize(), PRECISION);
        assertEquals(breath.getSize(), breath.getLevel());
        breath.dive(0.0);
        assertEquals(breath.getSize() - BreathTuning.BREATH_DIVE / 2.0, breath.getLevel(), PRECISION);

        final Energy energy = new Energy();
        energy.update(1.0, SurferState.PADDLING, false);
        energy.chill(1.0);
        energy.tumble(1.0);
        assertEquals(Skills.INITIAL, energy.getTraining().getLearned());
        energy.update(1.0, SurferState.TUMBLING, false);
        assertTrue(energy.getTraining().getLearned().get(Skill.BREATH) > Skill.BREATH.getStart());
        assertEquals(Skill.ENDURANCE.getStart(), energy.getTraining().getLearned().get(Skill.ENDURANCE));
        energy.spend(1.0);
        assertTrue(energy.getTraining().getLearned().get(Skill.ENDURANCE) > Skill.ENDURANCE.getStart());
    }

    /**
     * Test the size refused.
     */
    @Test
    void testInvalid()
    {
        assertThrows(IllegalArgumentException.class, () -> new Breath(0.0, Difficulty.REAL, 1.0));
    }
}
