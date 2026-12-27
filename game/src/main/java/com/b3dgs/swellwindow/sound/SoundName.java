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

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.life.LifeTuning;
import com.b3dgs.swellwindow.weather.AirTuning;

/**
 * The sounds of the game, each with its file and its volume. The files are leveled one against the other by the script
 * that makes them.
 */
public enum SoundName
{
    /** The distant surf, a loop. Its volume is the largest one: {@link SoundScene} lowers it. */
    SEA("sea", SoundTuning.SOUND_SEA, true),
    /** The rain, a loop. {@link SoundAir} sets its volume. */
    RAIN("rain", AirTuning.SOUND_RAIN, true),
    /** The wind, a loop. {@link SoundAir} sets its volume. */
    WIND("wind", AirTuning.SOUND_WIND, true),
    /** A small wave that breaks. */
    WAVE_SMALL("wave-small", SoundTuning.SOUND_WAVES, false),
    /** A medium wave that breaks. */
    WAVE_MEDIUM("wave-medium", SoundTuning.SOUND_WAVES, false),
    /** A large wave that breaks. */
    WAVE_LARGE("wave-large", SoundTuning.SOUND_WAVES, false),
    /** The foam of a broken wave that rolls, a loop. {@link SoundRoll} sets its volume. */
    FOAM("foam", SoundTuning.SOUND_FOAM, true),
    /** Water that runs up the sand. */
    SWASH_1("swash-1", SoundTuning.SOUND_SWASH, false),
    /** Water that runs up the sand, slower. */
    SWASH_2("swash-2", SoundTuning.SOUND_SWASH, false),
    /** The cry of a gull. */
    GULL_1("gull-1", LifeTuning.SOUND_CRIES, false),
    /** Another cry of a gull. */
    GULL_2("gull-2", LifeTuning.SOUND_CRIES, false),
    /** One more cry of a gull. */
    GULL_3("gull-3", LifeTuning.SOUND_CRIES, false),
    /** The wings of gulls that take off. */
    GULL_FLIGHT("gull-flight", LifeTuning.SOUND_FLIGHT, false),
    /** A dolphin that goes back under the water. */
    SPLASH_SMALL("splash-small", LifeTuning.SOUND_SPLASH, false),
    /** A step on dry sand. */
    STEP_SAND_1("step-sand-1", SoundTuning.SOUND_STEPS, false),
    /** Another step on dry sand. */
    STEP_SAND_2("step-sand-2", SoundTuning.SOUND_STEPS, false),
    /** A step on wet sand. */
    STEP_WET_1("step-wet-1", SoundTuning.SOUND_STEPS, false),
    /** Another step on wet sand. */
    STEP_WET_2("step-wet-2", SoundTuning.SOUND_STEPS, false),
    /** A leg pushed through shallow water. */
    WADE_1("wade-1", SoundTuning.SOUND_STEPS, false),
    /** The other leg. */
    WADE_2("wade-2", SoundTuning.SOUND_STEPS, false),
    /** A stroke of an arm. */
    PADDLE_1("paddle-1", SoundTuning.SOUND_STROKES, false),
    /** A stroke of the other arm. */
    PADDLE_2("paddle-2", SoundTuning.SOUND_STROKES, false),
    /** The surfer that lies down on the board. */
    BOARD("board", SoundTuning.SOUND_SURFER, false),
    /** Under a wave. */
    DIVE("dive", SoundTuning.SOUND_DIVE, false),
    /** Rolled in white water, a loop. */
    TUMBLE("tumble", SoundTuning.SOUND_TUMBLE, true),
    /** A timed action done well. */
    TICK_GOOD("tick-good", SoundTuning.SOUND_TICKS, false),
    /** A timed action missed. */
    TICK_MISS("tick-miss", SoundTuning.SOUND_TICKS, false),
    /** The water under the board on a wave, a loop. {@link SoundRide} sets its volume. */
    RIDE("ride", SoundTuning.SOUND_RIDE_FAST, true),
    /** The spray of a turn. */
    CARVE("carve", SoundTuning.SOUND_CARVE, false),
    /** A fall from a wave, or an aerial that lands. */
    SPLASH_BIG("splash-big", SoundTuning.SOUND_SPLASH_BIG, false),
    /** The leash that snaps. */
    LEASH_SNAP("leash-snap", SoundTuning.SOUND_BREAKS, false),
    /** The board that breaks. */
    BOARD_BREAK("board-break", SoundTuning.SOUND_BREAKS, false),
    /** The board thrown away before a wave. */
    BOARD_THROWN("board-thrown", SoundTuning.SOUND_THROWN, false),
    /** Another line or button of the interface. */
    UI_MOVE("ui-move", SoundTuning.SOUND_SCREENS, false),
    /** A choice in the interface. */
    UI_CHOOSE("ui-choose", SoundTuning.SOUND_SCREENS, false),
    /** What the interface refuses. */
    UI_REFUSE("ui-refuse", SoundTuning.SOUND_SCREENS, false),
    /** A purchase, a repair or a sale. */
    UI_BUY("ui-buy", SoundTuning.SOUND_SCREENS, false);

    /** The sounds of the interface, that play over any beach. */
    static final Set<SoundName> INTERFACE = Collections.unmodifiableSet(EnumSet.range(UI_MOVE, UI_BUY));
    /** The sounds of the beach. */
    static final Set<SoundName> BEACH = Collections.unmodifiableSet(EnumSet.range(SEA, BOARD_THROWN));

    /** The file. */
    private final ResourceKey key;
    /** The volume, from 0 to 1. */
    private final double gain;
    /** If it plays until it is stopped. */
    private final boolean looping;

    /**
     * Create a sound.
     * 
     * @param file The name of the file, without its folder nor its extension.
     * @param gain The volume, from 0 to 1.
     * @param looping <code>true</code> if it plays until it is stopped.
     */
    SoundName(String file, double gain, boolean looping)
    {
        key = new ResourceKey("sounds/" + file + ".wav");
        this.gain = gain;
        this.looping = looping;
    }

    /**
     * Get the file.
     * 
     * @return The key of the file in the resources of the game.
     */
    ResourceKey getKey()
    {
        return key;
    }

    /**
     * Get the volume.
     * 
     * @return The volume, from 0 to 1, before the one of the whole game.
     */
    double getGain()
    {
        return gain;
    }

    /**
     * Check if the sound is a loop.
     * 
     * @return <code>true</code> if it plays until it is stopped.
     */
    boolean isLooping()
    {
        return looping;
    }
}
