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
package com.b3dgs.swellwindow.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.settings.SettingsChoices;

/**
 * Test how long the energies last (REQ-17), with simulated players over whole sessions. The tables of the design give
 * more of them ("Pace of the paddle-out").
 */
final class SessionPlayersTest
{
    /** Part of the presses of an average player that are right. */
    private static final double AVERAGE = 2.0 / 3.0;
    /** Seconds in a minute. */
    private static final double MINUTE = 60.0;

    /**
     * Test that a beginner is not exhausted in the first five minutes of the first session, even without any right
     * press, whatever the slot; and not in the first four in the real difficulty, where a player that never dives is
     * often out of breath.
     * 
     * @param difficulty The difficulty.
     * @param slot The slot.
     * @param minutes The time, in minutes.
     */
    @ParameterizedTest
    @CsvSource({"ARCADE,DAWN,5", "ARCADE,EVENING,5", "REAL,DAWN,4", "REAL,EVENING,4"})
    void testFirstMinutes(Difficulty difficulty, Slot slot, int minutes)
    {
        final SessionPlayer player = new SessionPlayer(Tuning.CAREER_START_DAY, slot, difficulty, 0.0);
        player.play(minutes * MINUTE);
        assertFalse(player.getSurfer().getEnergy().isExhausted());
        assertFalse(player.getSurfer().getLastPass().orElseThrow().isPassed());
        assertTrue(player.getOuts() > 0);
    }

    /**
     * Test that an average player, in the difficulty of a new player, tries waves and paddles out again several times
     * on a typical day, and still has endurance after a quarter of an hour in the water, with a lower mark; and that a
     * minute of rest then fills the endurance up to its mark.
     */
    @Test
    void testAverage()
    {
        final Difficulty difficulty = SettingsChoices.DEFAULT.difficulty();
        final SessionPlayer player = new SessionPlayer(Tuning.VIEW_DAY, Tuning.VIEW_SLOT, difficulty, AVERAGE);
        player.play(15.0 * MINUTE);
        final Energy energy = player.getSurfer().getEnergy();
        final EnergyTank endurance = energy.getEndurance();
        assertFalse(energy.isExhausted());
        assertTrue(player.getOuts() > 3, "out " + player.getOuts());
        assertTrue(player.getSurfer().getRides().getRecords().size() > 3);
        assertTrue(endurance.getMark() < 0.8 * endurance.getSize());
        assertTrue(endurance.getMark() > 0.3 * endurance.getSize());
        assertTrue(energy.getBurst().getMark() < energy.getBurst().getSize());

        for (int step = 0; step < MINUTE * Game.RATE; step++)
        {
            energy.update(PlayRobot.STEP, SurferState.FLOATING, false);
        }
        assertEquals(endurance.getMark(), endurance.getLevel());
    }

    /**
     * Test that a big day stays demanding: in the real difficulty, a beginner is exhausted before the end of the same
     * time.
     */
    @Test
    void testBigDay()
    {
        final SessionPlayer player = new SessionPlayer(9, Slot.EVENING, Difficulty.REAL, 0.0);
        player.play(15.0 * MINUTE);
        assertTrue(player.getSurfer().getEnergy().isExhausted());
    }
}
