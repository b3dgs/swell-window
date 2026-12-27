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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.audio.MixerGroup;
import com.b3dgs.lionengine.audio.PcmFormat;
import com.b3dgs.lionengine.audio.ShortSound;
import com.b3dgs.lionengine.audio.VariantSet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link SoundBank}, {@link SoundName} and the times of the animations they follow.
 */
final class SoundBankTest
{
    /**
     * Get half the cycle of an animation of the player.
     * 
     * @param name The name of the animation.
     * @return The time, in seconds.
     * @throws IOException If the sheet cannot be read.
     */
    private static double getHalfCycle(String name) throws IOException
    {
        final Configuration sheet;
        try (InputStream file = Game.createResources().open(new ResourceKey("sprites/surfer.json")))
        {
            sheet = new Configuration(new JsonReader().read(file.readAllBytes(), name).asObject());
        }
        final Configuration animation = sheet.getObject("animations").getObject(name);
        return animation.getDouble("frameDuration") * animation.getArray("frames").size() / 2.0;
    }

    /**
     * Test that every sound is loaded at its volume, mono to be placed, the loops only looping.
     */
    @Test
    void testLoad()
    {
        final Set<SoundName> loops = EnumSet.of(SoundName.SEA,
                                                SoundName.RAIN,
                                                SoundName.WIND,
                                                SoundName.FOAM,
                                                SoundName.TUMBLE,
                                                SoundName.RIDE);
        final SoundBank bank = new SoundBank(Game.createResources(), EnumSet.allOf(SoundName.class));
        for (final SoundName name : SoundName.values())
        {
            final ShortSound sound = bank.get(name);
            assertTrue(sound.isLoaded(), name.name());
            assertSame(sound, bank.get(name));
            assertEquals(name.getGain(), sound.getGain(), name.name());
            assertEquals(loops.contains(name), sound.isLooping(), name.name());
            assertEquals(PcmFormat.MONO, sound.getFormat().channels(), name.name());
            assertEquals(name.name().startsWith("UI_") ? MixerGroup.UI : MixerGroup.EFFECTS, sound.getGroup());
        }
        final ShortSound again = bank.load(SoundName.WAVE_LARGE);
        assertNotSame(bank.get(SoundName.WAVE_LARGE), again);

        bank.close();
        assertTrue(again.isReleased());
        for (final SoundName name : SoundName.values())
        {
            assertTrue(bank.get(name).isReleased(), name.name());
        }
    }

    /**
     * Test the sounds that wait for the paddle-out.
     */
    @Test
    void testPaddleOut()
    {
        try (SoundBank bank = new SoundBank(Game.createResources(), SoundName.BEACH))
        {
            for (final SoundName name : List.of(SoundName.DIVE,
                                                SoundName.TUMBLE,
                                                SoundName.TICK_GOOD,
                                                SoundName.TICK_MISS))
            {
                assertTrue(bank.get(name).getDuration() > 0.1, name.name());
                assertFalse(bank.get(name).isReleased(), name.name());
            }
        }
    }

    /**
     * Test that a sound is either of the beach or of the interface, whose sounds are short.
     */
    @Test
    void testParts()
    {
        final Set<SoundName> all = EnumSet.copyOf(SoundName.BEACH);
        assertTrue(all.addAll(SoundName.INTERFACE));
        assertEquals(EnumSet.allOf(SoundName.class), all);
        assertEquals(SoundName.values().length, SoundName.BEACH.size() + SoundName.INTERFACE.size());
        try (SoundBank bank = new SoundBank(Game.createResources(), SoundName.INTERFACE))
        {
            SoundName.INTERFACE.forEach(name -> assertTrue(bank.get(name).getDuration() < 0.15, name.name()));
            assertNull(bank.get(SoundName.SEA));
        }
    }

    /**
     * Test the pairs.
     */
    @Test
    void testPair()
    {
        try (SoundBank bank = new SoundBank(Game.createResources(), SoundName.BEACH))
        {
            final VariantSet pair = bank.pair(SoundName.WADE_1, SoundName.WADE_2);
            assertEquals(2, pair.size());
            assertSame(bank.get(SoundName.WADE_1), pair.getSound(0));
            assertSame(bank.get(SoundName.WADE_2), pair.getSound(1));
        }
    }

    /**
     * Test that a step and a stroke last half a cycle of what is drawn.
     * 
     * @throws IOException If the sheet cannot be read.
     */
    @Test
    void testCycles() throws IOException
    {
        assertEquals(SoundTuning.SOUND_STEP_SECONDS, getHalfCycle("walk_right"), 1.0E-9);
        assertEquals(SoundTuning.SOUND_STROKE_SECONDS, getHalfCycle("paddle_right"), 1.0E-9);
    }
}
