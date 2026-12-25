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
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.settings.SettingsChoices;

/**
 * Test {@link Energy}, {@link EnergyTank} and {@link Difficulty}.
 */
final class EnergyTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Steps from a press of the full sprint to the next one. */
    private static final int EVERY = (int) (Game.RATE / Tuning.SPRINT_RATE);

    /**
     * Press as fast as counted until the burst is empty.
     * 
     * @param energy The energies.
     * @return The time it took, in seconds.
     */
    private static double sprint(Energy energy)
    {
        int steps = 0;
        while (!energy.getBurst().isEmpty())
        {
            if (steps % EVERY == 0)
            {
                assertTrue(energy.press(EnergyTuning.BURST_PRESS));
            }
            energy.update(STEP, SurferState.PADDLING, false);
            steps++;
        }
        return steps * STEP;
    }

    /**
     * Go on in a state until the burst is up to its mark.
     * 
     * @param energy The energies.
     * @param state The state.
     * @return The time it took, in seconds.
     */
    private static double breathe(Energy energy, SurferState state)
    {
        int steps = 0;
        while (energy.getBurst().getLevel() < energy.getBurst().getMark())
        {
            energy.update(STEP, state, false);
            steps++;
        }
        return steps * STEP;
    }

    /**
     * Test the numbers of the endurance: each cost over zero and in order, the rest on the feet faster than afloat and
     * afloat faster than the paddling spends, a tumble that wears more than the rest.
     */
    @Test
    void testTuningEndurance()
    {
        assertTrue(EnergyTuning.ENERGY_FORM > 0.0 && EnergyTuning.ENERGY_FORM <= 1.0);
        assertTrue(EnergyTuning.ENERGY_BACK > 0.0 && EnergyTuning.ENERGY_BACK < 1.0);
        assertTrue(EnergyTuning.ENERGY_STAND > EnergyTuning.ENERGY_FLOAT);
        assertTrue(EnergyTuning.ENERGY_FLOAT > EnergyTuning.ENERGY_PADDLE && EnergyTuning.ENERGY_PADDLE > 0.0);
        assertTrue(EnergyTuning.ENERGY_TUMBLE_MAX > EnergyTuning.ENERGY_TUMBLE_MIN);
        assertTrue(EnergyTuning.ENERGY_TUMBLE_MIN > 0.0);
        assertTrue(EnergyTuning.ENERGY_DIVE_POOR > EnergyTuning.ENERGY_DIVE_BEST);
        assertTrue(EnergyTuning.ENERGY_DIVE_POOR < 1.0);
        assertTrue(EnergyTuning.ENERGY_BAIL > 0.0 && EnergyTuning.ENERGY_BAIL < 1.0);
        assertTrue(EnergyTuning.ENERGY_EXHAUSTED_SPEED > 0.0 && EnergyTuning.ENERGY_EXHAUSTED_SPEED < 1.0);
        assertTrue(EnergyTuning.ENERGY_WEAR_TUMBLE > EnergyTuning.ENERGY_WEAR && EnergyTuning.ENERGY_WEAR > 0.0);
        assertTrue(EnergyTuning.ENERGY_WEAR_TUMBLE < 1.0);
    }

    /**
     * Test the numbers of the burst: it comes back faster at rest, and at its lowest mark it is still enough to paddle
     * for a wave from the first moment to the last one, and to stand up.
     */
    @Test
    void testTuningBurst()
    {
        assertTrue(EnergyTuning.BURST_REST > EnergyTuning.BURST_EASY && EnergyTuning.BURST_EASY > 0.0);
        assertTrue(EnergyTuning.BURST_EASY > EnergyTuning.BURST_RIDE && EnergyTuning.BURST_RIDE > 0.0);
        assertTrue(EnergyTuning.BURST_PAUSE_SECONDS > 1.0 / Tuning.SPRINT_RATE);
        assertTrue(EnergyTuning.BURST_BACK > 0.0 && EnergyTuning.BURST_BACK < 1.0);
        assertTrue(EnergyTuning.BURST_WEAR > 0.0 && EnergyTuning.BURST_WEAR < 1.0);
        final double wave = RideTuning.TAKEOFF_LOOK_SECONDS * Tuning.SPRINT_RATE * EnergyTuning.BURST_CHASE;
        assertTrue(wave < EnergyTuning.BURST_FLOOR * EnergyTuning.BURST_TANK);
    }

    /**
     * Test the sizes and the levels at the start: the form is the first mark of both.
     */
    @Test
    void testStart()
    {
        final Energy usual = new Energy();
        assertEquals(Difficulty.REAL, usual.getDifficulty());
        assertEquals(EnergyTuning.ENERGY_TANK, usual.getEndurance().getSize());
        assertEquals(EnergyTuning.ENERGY_TANK * EnergyTuning.ENERGY_FORM, usual.getEndurance().getLevel(), PRECISION);
        assertEquals(EnergyTuning.BURST_TANK, usual.getBurst().getLevel(), PRECISION);

        final Energy tired = new Energy(80.0, 0.6);
        assertEquals(48.0, tired.getEndurance().getLevel(), PRECISION);
        assertEquals(48.0, tired.getEndurance().getMark(), PRECISION);
        assertEquals(0.4, tired.getFatigue(), PRECISION);
        assertEquals(0.6 * EnergyTuning.BURST_TANK, tired.getBurst().getMark(), PRECISION);
        assertFalse(tired.isExhausted());

        final Energy worst = new Energy(80.0, 0.25);
        assertEquals(20.0, worst.getEndurance().getMark(), PRECISION);
        assertEquals(EnergyTuning.BURST_FLOOR * EnergyTuning.BURST_TANK, worst.getBurst().getMark(), PRECISION);
    }

    /**
     * Test the limits of a tank: nothing under zero, nothing over the mark, that goes down with what is spent and never
     * up, and empty until a part of the mark is back.
     */
    @Test
    void testTank()
    {
        final EnergyTank tank = new EnergyTank(40.0, 1.0, 0.5, 0.25);
        tank.spend(10.0, 0.1);
        assertEquals(30.0, tank.getLevel(), PRECISION);
        assertEquals(39.0, tank.getMark(), PRECISION);
        assertFalse(tank.isEmpty());

        // only what is there is spent
        tank.spend(100.0, 0.1);
        assertEquals(0.0, tank.getLevel());
        assertEquals(36.0, tank.getMark(), PRECISION);
        assertTrue(tank.isEmpty());
        tank.recover(8.9);
        assertTrue(tank.isEmpty());
        tank.recover(0.1 + PRECISION);
        assertFalse(tank.isEmpty());
        tank.recover(1000.0);
        assertEquals(36.0, tank.getLevel(), PRECISION);
        assertEquals(36.0, tank.getMark(), PRECISION);

        tank.wear(6.0);
        assertEquals(30.0, tank.getMark(), PRECISION);
        assertEquals(30.0, tank.getLevel(), PRECISION);
        tank.wear(1000.0);
        assertEquals(20.0, tank.getMark(), PRECISION);
        assertEquals(20.0, tank.getLevel(), PRECISION);
        assertEquals(40.0, tank.getSize());
    }

    /**
     * Test that a tank whose mark is down to nothing never comes back.
     */
    @Test
    void testWornOut()
    {
        final EnergyTank tank = new EnergyTank(40.0, 1.0, 0.0, 0.25);
        tank.wear(40.0);
        tank.spend(1.0, 0.0);
        tank.recover(10.0);
        assertEquals(0.0, tank.getLevel());
        assertTrue(tank.isEmpty());
    }

    /**
     * Test that a surfer that only floats is exhausted once the time took all of its endurance.
     */
    @Test
    void testWornOutAtRest()
    {
        final EnergyTank tank = new EnergyTank(40.0, 1.0, 0.0, 0.25);
        tank.wear(39.0);
        assertFalse(tank.isEmpty());
        tank.wear(2.0);
        assertEquals(0.0, tank.getLevel());
        assertTrue(tank.isEmpty());
        tank.recover(10.0);
        assertTrue(tank.isEmpty());

        final Energy energy = new Energy(EnergyTuning.ENERGY_TANK, 1.0, Difficulty.REAL);
        // a point of the mark a minute
        for (int minute = 0; minute <= EnergyTuning.ENERGY_TANK; minute++)
        {
            energy.update(60.0, SurferState.FLOATING, false);
        }
        assertEquals(0.0, energy.getEndurance().getMark());
        assertTrue(energy.isExhausted());
    }

    /**
     * Test the exhaustion, by the endurance alone: no press counts any more, until some of it is back.
     */
    @Test
    void testExhaustion()
    {
        final Energy energy = new Energy(40.0, 1.0);
        sprint(energy);
        assertFalse(energy.isExhausted());
        energy.update(10.0, SurferState.FLOATING, false);
        energy.spend(39.0);
        assertFalse(energy.isExhausted());
        energy.spend(2.0);
        assertEquals(1.0, energy.getFatigue());
        assertTrue(energy.isExhausted());
        final double burst = energy.getBurst().getLevel();
        assertFalse(energy.press(EnergyTuning.BURST_PRESS));
        assertEquals(burst, energy.getBurst().getLevel());
        energy.update(40.0, SurferState.STANDING, false);
        assertFalse(energy.isExhausted());
        assertTrue(energy.press(EnergyTuning.BURST_PRESS));
    }

    /**
     * Test the burst: empty after a few seconds of full sprint, without any endurance spent; then a press does nothing;
     * then full again in a few seconds of easy paddling, and sooner at rest.
     */
    @Test
    void testBurst()
    {
        final Energy energy = new Energy();
        final double mark = energy.getEndurance().getMark();
        final double seconds = sprint(energy);
        assertTrue(seconds > 5.0 && seconds < 10.0, "empty after " + seconds);
        assertEquals(mark, energy.getEndurance().getLevel(), 1.0);
        assertFalse(energy.press(EnergyTuning.BURST_PRESS));
        assertEquals(0.0, energy.getBurst().getLevel());

        final double easy = breathe(energy, SurferState.PADDLING);
        sprint(energy);
        final double rest = breathe(energy, SurferState.FLOATING);
        assertTrue(easy > rest && easy < 10.0, "full after " + easy);
        assertTrue(rest > 2.0 && rest < 6.0, "full after " + rest);
        sprint(energy);
        energy.update(5.0, SurferState.TUMBLING, false);
        assertEquals(0.0, energy.getBurst().getLevel());
    }

    /**
     * Test that the sprints get shorter with their number, down to a limit.
     */
    @Test
    void testShorterSprints()
    {
        final Energy energy = new Energy();
        final double first = sprint(energy);
        double last = first;
        for (int count = 0; count < 60; count++)
        {
            final double mark = energy.getBurst().getMark();
            breathe(energy, SurferState.FLOATING);
            assertTrue(energy.getBurst().getMark() <= mark);
            last = sprint(energy);
        }
        assertTrue(last < 0.7 * first, first + " then " + last);
        assertEquals(EnergyTuning.BURST_FLOOR * EnergyTuning.BURST_TANK, energy.getBurst().getMark(), PRECISION);
    }

    /**
     * Test the mark of the endurance: down with the time in the water but not on the sand, with what is spent, and more
     * with a tumble; rest fills up to it and no further, and none comes back in the cold.
     */
    @Test
    void testMark()
    {
        final Energy energy = new Energy();
        final EnergyTank endurance = energy.getEndurance();
        energy.update(60.0, SurferState.STANDING, false);
        assertEquals(EnergyTuning.ENERGY_TANK, endurance.getMark());
        energy.update(60.0, SurferState.FLOATING, false);
        final double water = EnergyTuning.ENERGY_TANK * (1.0 - EnergyTuning.ENERGY_WEAR_MINUTE);
        assertEquals(water, endurance.getMark(), PRECISION);

        energy.spend(10.0);
        final double spent = water - 10.0 * EnergyTuning.ENERGY_WEAR;
        assertEquals(spent, endurance.getMark(), PRECISION);
        energy.tumble(10.0);
        final double tumbled = spent - 10.0 * EnergyTuning.ENERGY_WEAR_TUMBLE;
        assertEquals(tumbled, endurance.getMark(), PRECISION);
        final double level = endurance.getLevel();
        energy.update(1.0, SurferState.FLOATING, true);
        assertEquals(level, endurance.getLevel(), PRECISION);
        energy.update(1.0, SurferState.PADDLING, false);
        assertEquals(level, endurance.getLevel(), PRECISION);
        energy.update(60.0, SurferState.FLOATING, false);
        assertTrue(endurance.getMark() < tumbled);
        assertEquals(endurance.getMark(), endurance.getLevel());
    }

    /**
     * Test the factors of each difficulty on what is spent and on what comes back, of both energies, the real one
     * changing nothing.
     * 
     * @param difficulty The difficulty.
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void testDifficulty(Difficulty difficulty)
    {
        final Energy energy = new Energy(100.0, 1.0, difficulty);
        energy.spend(10.0);
        energy.tumble(20.0);
        final double left = 100.0 - 30.0 * difficulty.getCost();
        assertEquals(left, energy.getEndurance().getLevel(), PRECISION);
        final double worn = difficulty.getCost()
                            * (10.0 * EnergyTuning.ENERGY_WEAR + 20.0 * EnergyTuning.ENERGY_WEAR_TUMBLE);
        assertEquals(100.0 - worn, energy.getEndurance().getMark(), PRECISION);
        assertTrue(energy.press(4.0));
        final double burst = EnergyTuning.BURST_TANK - 4.0 * difficulty.getCost();
        assertEquals(burst, energy.getBurst().getLevel(), PRECISION);

        energy.update(EnergyTuning.BURST_PAUSE_SECONDS, SurferState.STANDING, false);
        final double back = EnergyTuning.BURST_PAUSE_SECONDS * difficulty.getRest();
        assertEquals(left + back * EnergyTuning.ENERGY_STAND, energy.getEndurance().getLevel(), PRECISION);
        assertEquals(Math.min(energy.getBurst().getMark(), burst + back * EnergyTuning.BURST_REST),
                     energy.getBurst().getLevel(),
                     PRECISION);
    }

    /**
     * Test the order of the difficulties: the arcade one costs less, gives more back and goes faster.
     */
    @Test
    void testDifficulties()
    {
        assertTrue(Difficulty.ARCADE.getCost() < Difficulty.REAL.getCost());
        assertTrue(Difficulty.ARCADE.getRest() > Difficulty.REAL.getRest());
        assertTrue(Difficulty.ARCADE.getSpeed() > Difficulty.REAL.getSpeed());
        assertEquals(1.0, Difficulty.REAL.getCost());
        assertEquals(1.0, Difficulty.REAL.getRest());
        assertEquals(1.0, Difficulty.REAL.getSpeed());
        assertEquals(Difficulty.ARCADE, SettingsChoices.DEFAULT.difficulty());
    }

    /**
     * Test the burst of a manoeuvre: all it costs in the difficulty, down to nothing, and the burst waits before it
     * comes back slowly on the wave.
     * 
     * @param difficulty The difficulty.
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void testExert(Difficulty difficulty)
    {
        final Energy energy = new Energy(100.0, 1.0, difficulty);
        final EnergyTank burst = energy.getBurst();
        assertEquals(EnergyTuning.BURST_TANK / difficulty.getCost(), energy.getReady(), PRECISION);
        energy.exert(6.0);
        final double left = EnergyTuning.BURST_TANK - 6.0 * difficulty.getCost();
        assertEquals(left, burst.getLevel(), PRECISION);
        energy.update(EnergyTuning.BURST_PAUSE_SECONDS / 2.0, SurferState.RIDING, false);
        // no manoeuvre in a step changes nothing, the pause neither
        energy.exert(0.0);
        assertEquals(left, burst.getLevel(), PRECISION);
        energy.update(EnergyTuning.BURST_PAUSE_SECONDS / 2.0, SurferState.RIDING, false);
        final double back = EnergyTuning.BURST_PAUSE_SECONDS / 2.0 * difficulty.getRest() * EnergyTuning.BURST_RIDE;
        assertEquals(left + back, burst.getLevel(), PRECISION);
        energy.exert(energy.getReady() + 1.0);
        assertEquals(0.0, burst.getLevel(), PRECISION);
        assertThrows(IllegalArgumentException.class, () -> energy.exert(-1.0));
    }

    /**
     * Test the values refused.
     */
    @Test
    void testInvalid()
    {
        final Energy energy = new Energy();
        final EnergyTank tank = energy.getEndurance();
        assertThrows(IllegalArgumentException.class, () -> new Energy(0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Energy(1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Energy(1.0, 1.1));
        assertThrows(IllegalArgumentException.class, () -> energy.spend(-1.0));
        assertThrows(IllegalArgumentException.class, () -> energy.tumble(-1.0));
        assertThrows(IllegalArgumentException.class, () -> energy.press(-1.0));
        assertThrows(IllegalArgumentException.class, () -> tank.recover(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> tank.wear(-1.0));
    }

    /**
     * Test that a surfer that walks gets half of the endurance back that it gets standing.
     */
    @Test
    void testWalk()
    {
        final Energy walking = new Energy(EnergyTuning.ENERGY_TANK, 1.0);
        final Energy standing = new Energy(EnergyTuning.ENERGY_TANK, 1.0);
        walking.spend(40.0);
        standing.spend(40.0);
        final double before = walking.getEndurance().getLevel();
        walking.update(2.0, SurferState.WALKING, false);
        standing.update(2.0, SurferState.STANDING, false);
        assertEquals(2.0 * EnergyTuning.ENERGY_WALK, walking.getEndurance().getLevel() - before, 1.0E-9);
        assertEquals((standing.getEndurance().getLevel() - before) / 2.0,
                     walking.getEndurance().getLevel() - before,
                     1.0E-9);
    }
}
