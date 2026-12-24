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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.air.AirScene;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sound.SoundTrack.Heard;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.weather.Wind;
import com.b3dgs.swellwindow.wind.WindBreeze;

/**
 * Test {@link SoundAir} in the {@link SoundScene}.
 */
final class SoundAirTest
{
    /** Day of a steady rain with a strong wind, in the afternoon. */
    private static final int RAIN_DAY = 127;

    /**
     * Test the volumes: nothing without rain nor in a light wind, more with both, and always under the sea.
     */
    @Test
    void testGains()
    {
        assertEquals(0.0, SoundAir.getRainGain(0.0));
        assertTrue(SoundAir.getRainGain(0.05) < SoundAir.getRainGain(0.3));
        assertTrue(SoundAir.getRainGain(0.3) < SoundAir.getRainGain(0.9));
        assertEquals(AirTuning.SOUND_RAIN, SoundAir.getRainGain(1.0), 1.0e-9);
        assertEquals(0.0, SoundAir.getWindGain(Tuning.WIND_LIGHT));
        assertTrue(SoundAir.getWindGain(12.0) < SoundAir.getWindGain(20.0));
        assertEquals(AirTuning.SOUND_WIND, SoundAir.getWindGain(45.0), 1.0e-9);
        assertTrue(Math.max(AirTuning.SOUND_RAIN, AirTuning.SOUND_WIND) < SoundTuning.SOUND_SEA);
    }

    /**
     * Test that both loops play from the first step of a rainy slot, once, at the volumes of the sky, without end.
     */
    @Test
    void testRain()
    {
        try (SoundTrack track = new SoundTrack(RAIN_DAY, Slot.AFTERNOON))
        {
            track.play(0.0, 0.0, 12.0);
            final AirScene air = track.getScene().getLight().getAir();
            for (final SoundName name : List.of(SoundName.RAIN, SoundName.WIND))
            {
                assertEquals(1L, track.getHeard().stream().filter(sound -> sound.name() == name).count());
                final Heard loop = track.find(name).orElseThrow();
                assertEquals(1, loop.step());
                assertTrue(track.getBackend().isLooping(loop.voice()));
                assertTrue(track.getBackend().isPlaying(loop.voice()));
            }
            assertEquals(SoundTuning.SOUND_MASTER * SoundAir.getRainGain(air.getShown().rain()),
                         track.getBackend().getGain(track.find(SoundName.RAIN).orElseThrow().voice()),
                         1.0e-6);
        }
    }

    /**
     * Test that a clear slot has no rain, and that the wind stops when it falls.
     */
    @Test
    void testClear()
    {
        try (SoundTrack track = new SoundTrack(Tuning.VIEW_DAY, Tuning.VIEW_SLOT))
        {
            track.play(0.0, 0.0, 3.0);
            assertEquals(Optional.empty(), track.find(SoundName.RAIN));
            final Optional<Heard> wind = track.find(SoundName.WIND);
            assertEquals(track.getScene().getLight().getBreeze().getSpeed() > AirTuning.SOUND_WIND_LEAST,
                         wind.isPresent());
            final WindBreeze breeze = track.getScene().getLight().getBreeze();
            for (int step = 0; step < 20 * Game.RATE; step++)
            {
                breeze.update(1.0 / Game.RATE, new Wind(0.0, 0.0));
            }
            track.getSounds().update(1.0 / Game.RATE, track.getScene());
            assertFalse(wind.filter(sound -> track.getBackend().isPlaying(sound.voice())).isPresent());
        }
    }
}
