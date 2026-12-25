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
package com.b3dgs.swellwindow.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.audio.PcmBuffer;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearEvent;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Test {@link SoundGear}. The board thrown away is heard in {@link SoundSurferTest}, by a paddle-out.
 */
final class SoundGearTest
{
    /** The backend. */
    private final FakeAudioBackend backend = new FakeAudioBackend(SoundTrack.createInbox());
    /** The sounds. */
    private final SoundBank bank = new SoundBank(Game.createResources(), SoundName.BEACH);
    /** The energies of the surfer. */
    private final Energy energy = new Energy();
    /** The equipment. */
    private final GearUse gear = new GearUse(GearSet.complete(Board.SHORTBOARD, Wetsuit.SUIT_2_2, Wetsuit.WATER_2_2)
                                                    .with(new GearItem(9, GearPiece.of(Leash.BASIC), 0.5)),
                                             Wetsuit.WATER_2_2,
                                             1.0,
                                             new RandomSource(4L));
    /** The surfer. */
    private final Surfer surfer = new Surfer(1000.0, 500.0, 50.0, energy, gear, new Comfort(), Tuning.CAREER_LEVEL);
    /** The sounds of what it loses. */
    private final SoundGear sounds = new SoundGear(new Audio(backend), bank);

    /**
     * Release the sounds.
     */
    @AfterEach
    void close()
    {
        bank.close();
    }

    /**
     * Count what was heard of a sound.
     * 
     * @param name The sound.
     * @return The number of times.
     */
    private long count(SoundName name)
    {
        final int frames = (int) Math.round(bank.get(name).getDuration() * SoundTrack.RATE);
        return backend.getPlayed().stream().mapToInt(PcmBuffer::getFrames).filter(length -> length == frames).count();
    }

    /**
     * Test that the leash that snaps and the board that breaks are heard once each, however the other events come.
     */
    @Test
    void testBreaks()
    {
        sounds.update(surfer);
        assertEquals(List.of(), backend.getPlayed());
        int blows = 0;
        while (!gear.isBroken())
        {
            gear.tumble(1.0, 0.5);
            gear.land();
            sounds.update(surfer);
            sounds.update(surfer);
            blows++;
            assertTrue(blows < 10_000, "never broken");
        }
        final List<GearEvent> events = gear.getEvents();
        assertEquals(events.stream().filter(event -> event == GearEvent.LEASH_SNAPPED).count(),
                     count(SoundName.LEASH_SNAP));
        assertTrue(events.contains(GearEvent.LEASH_SNAPPED));
        assertEquals(1L, count(SoundName.BOARD_BREAK));
    }

    /**
     * Test that the end of the endurance is told by one tick.
     */
    @Test
    void testExhausted()
    {
        sounds.update(surfer);
        while (!energy.isExhausted())
        {
            energy.spend(10.0);
        }
        sounds.update(surfer);
        sounds.update(surfer);
        assertEquals(1, backend.getPlayed().size());
        assertEquals(1L, count(SoundName.TICK_MISS));
    }
}
