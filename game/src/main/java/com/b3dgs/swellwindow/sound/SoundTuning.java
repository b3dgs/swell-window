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

/**
 * The numbers of the sounds: their volumes, how far they are heard, and the pace of the steps and of the strokes.
 */
public final class SoundTuning
{
    /** Volume of all the sounds, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_MASTER = 0.8;
    /**
     * Volume of the sea at its loudest, on the board with waves of {@link #SOUND_SEA_HEIGHT}, from 0 to 1 (REQ-02;
     * added by the polish run, PROPOSED). It never stops: well under all the others.
     */
    public static final double SOUND_SEA = 0.5;
    /** Breaking height from which the sea is at its loudest, in meters (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SEA_HEIGHT = 2.5;
    /** Part of the volume of the sea left without waves, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SEA_CALM = 0.5;
    /**
     * Part of the volume of the sea heard from the sand, from 0 to 1, 1 being on the board (REQ-02; added by the polish
     * run, PROPOSED).
     */
    public static final double SOUND_SEA_ASHORE = 0.7;
    /** Time the volume of the sea takes to change, in seconds (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SEA_SECONDS = 2.0;
    /**
     * Volume of a wave that breaks at the place of the player, from 0 to 1 (REQ-02; added by the polish run, PROPOSED).
     */
    public static final double SOUND_WAVES = 1.0;
    /**
     * Part of that volume for the lowest wave of each of the three sizes, from 0 to 1 (REQ-02; added by the polish run,
     * PROPOSED). It makes up for the 3 dB from a file to the next, so that the volume grows with the height without a
     * jump.
     */
    public static final double SOUND_WAVE_LOW = 0.7;
    /**
     * Breaking height from which a wave has the medium sound, in meters (REQ-02; added by the polish run, PROPOSED).
     */
    public static final double SOUND_WAVE_MEDIUM = 1.0;
    /** Breaking height from which a wave has the large sound, in meters (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_WAVE_LARGE = 2.0;
    /** Breaking height of the loudest wave, in meters (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_WAVE_FULL = 3.5;
    /**
     * Width of the broken part from which a wave is heard, in meters (REQ-02; added by the polish run, PROPOSED). A few
     * meters of foam at the edge of a shoal are not a wave.
     */
    public static final double SOUND_WAVE_WIDTH = 40.0;
    /**
     * Time after it breaks, or reaches the sand, within which a wave can start to be heard, in seconds (REQ-02; added
     * by the polish run, PROPOSED).
     */
    public static final double SOUND_WAVE_START = 0.5;
    /**
     * Distance within which a wave is at its full volume, in meters (REQ-02; added by the far run of 2026-12-26,
     * PROPOSED).
     */
    public static final double SOUND_EAR_NEAR = 12.0;
    /**
     * Way beyond {@link #SOUND_EAR_NEAR} that halves the volume of a wave, in meters (REQ-02; added by the far run of
     * 2026-12-26, PROPOSED). The next half takes twice the way: the last meters count, and a set is heard from far.
     */
    public static final double SOUND_EAR_HALF = 60.0;
    /**
     * Part of {@link #SOUND_FAR} from which a wave goes down to silence (REQ-02; added by the far run of 2026-12-26,
     * PROPOSED).
     */
    public static final double SOUND_EAR_LAST = 0.6;
    /**
     * How much a wave on a side leaves the ear of the other one, from 0 to 1 (REQ-02; added by the far run of
     * 2026-12-26, PROPOSED). Never all of it, which would be tiring with headphones.
     */
    public static final double SOUND_EAR_SIDE = 0.8;
    /**
     * Way toward the ocean or the shore within which a side is softened, in meters (REQ-02; added by the far run of
     * 2026-12-26, PROPOSED): a wave that passes the surfer goes from an ear to the other without a jump.
     */
    public static final double SOUND_EAR_WIDTH = 20.0;
    /**
     * Highest frequency of the waves behind the surfer, on the side of the shore, in hertz (REQ-02; added by the far
     * run of 2026-12-26, PROPOSED): a little dull, as behind the head.
     */
    public static final double SOUND_BEHIND_HERTZ = 1800.0;
    /**
     * How far behind a wave has to be to sound so, for each meter aside, in meters (REQ-02; added by the far run of
     * 2026-12-26, PROPOSED).
     */
    public static final double SOUND_BEHIND_SLOPE = 0.5;
    /**
     * Pitch of the waves behind the surfer, 1 for the one of those ahead (REQ-02; added by the far run of 2026-12-26,
     * PROPOSED).
     */
    public static final double SOUND_BEHIND_PITCH = 0.94;
    /**
     * Part of the full volume under which a wave that breaks is not worth a voice (REQ-02; added by the far run of
     * 2026-12-26, PROPOSED).
     */
    public static final double SOUND_BREAK_LEAST = 0.1;
    /**
     * How many times louder than the last time the same wave is heard breaking again, as it peels toward the surfer
     * (REQ-02; added by the far run of 2026-12-26, PROPOSED).
     */
    public static final double SOUND_BREAK_AGAIN = 2.0;
    /**
     * Least time between two sections of the same wave, in seconds (REQ-02; added by the far run of 2026-12-26,
     * PROPOSED).
     */
    public static final double SOUND_BREAK_SECONDS = 2.5;
    /**
     * How many times louder than the least of the waves heard another one has to be to take its voice (REQ-02; added by
     * the far run of 2026-12-26, PROPOSED): two waves alike do not cut each other.
     */
    public static final double SOUND_BREAK_OVER = 1.5;
    /**
     * Volume of the foam that rolls at the place of the surfer, from 0 to 1 (REQ-02; added by the far run of
     * 2026-12-26, PROPOSED).
     */
    public static final double SOUND_FOAM = 0.7;
    /** Part of that volume for the lowest foam (REQ-02; added by the far run of 2026-12-26, PROPOSED). */
    public static final double SOUND_FOAM_LOW = 0.3;
    /** Height of the foam at its loudest, in meters (REQ-02; added by the far run of 2026-12-26, PROPOSED). */
    public static final double SOUND_FOAM_HEIGHT = 2.0;
    /**
     * Part of the volume of the foam left while a wave takes the surfer, which has its own sounds (REQ-02; added by the
     * far run of 2026-12-26, PROPOSED).
     */
    public static final double SOUND_FOAM_UNDER = 0.3;
    /**
     * Time the foam takes to go most of the way to the volume and the side of another wave, in seconds (REQ-02; added
     * by the far run of 2026-12-26, PROPOSED).
     */
    public static final double SOUND_FOAM_SECONDS = 0.25;
    /**
     * Distance of the edge of the water from a surfer on its board within which the swash is heard, in meters (REQ-02;
     * set by the far run of 2026-12-26, PROPOSED). It was the bottom of the view, that now goes far without the ears of
     * the surfer. On the sand, it is heard from anywhere.
     */
    public static final double SOUND_SWASH_REACH = 54.0;
    /**
     * Number of breaking waves heard at once: the closest and the highest win (REQ-02; added by the polish run,
     * PROPOSED).
     */
    public static final int SOUND_WAVE_VOICES = 3;
    /** Volume of the swash, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SWASH = 0.7;
    /**
     * Distance within which the swash and an animal are at their full volume, in meters (REQ-02; added by the polish
     * run, PROPOSED).
     */
    public static final double SOUND_NEAR = 30.0;
    /**
     * Distance from which a wave is not heard, in meters (REQ-02; added by the polish run, PROPOSED). The far corners
     * of the wide view are 400 meters away. A wave there is faint, and mostly on its side.
     */
    public static final double SOUND_FAR = 450.0;
    /** Volume of the board, and of what a wave does, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SURFER = 0.7;
    /**
     * Volume of the strokes, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). Each one is longer than the time
     * to the next: low, so that they do not make a noise of their own.
     */
    public static final double SOUND_STROKES = 0.4;
    /**
     * Volume of the steps, on the sand and in the water, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). They
     * come often: lower than the board.
     */
    public static final double SOUND_STEPS = 0.6;
    /**
     * Largest change of the pitch from a wave, a step or a stroke to the next, as a part of it (REQ-02; added by the
     * polish run, PROPOSED).
     */
    public static final double SOUND_PITCH = 0.06;
    /**
     * Time from a step to the next at full speed, in seconds (REQ-02; added by the polish run, PROPOSED). Half the
     * cycle of the walk in {@code sprites/surfer.json}.
     */
    public static final double SOUND_STEP_SECONDS = 0.24;
    /**
     * Time from a stroke to the next without any sprint, in seconds (REQ-02; set by the pace batch of the paddle-out
     * run, PROPOSED). Half the cycle of the paddle in {@code sprites/surfer.json}: a stroke takes the player
     * almost three meters further.
     */
    public static final double SOUND_STROKE_SECONDS = 0.6;
    /** Volume of a dive, from 0 to 1 (REQ-02; added by the paddle-out run, PROPOSED). */
    public static final double SOUND_DIVE = 0.7;
    /** Volume of a tumble, from 0 to 1 (REQ-02; added by the paddle-out run, PROPOSED). */
    public static final double SOUND_TUMBLE = 0.7;
    /**
     * Volume of the result of a timed action, from 0 to 1 (REQ-02; added by the paddle-out run, PROPOSED). Heard over
     * the wave that breaks.
     */
    public static final double SOUND_TICKS = 0.8;

    /**
     * Volume of the water under the board on a slow ride, from 0 to 1 (REQ-02; added by the polish run of 2026-12-24,
     * PROPOSED).
     */
    public static final double SOUND_RIDE_SLOW = 0.3;
    /**
     * Volume of the water under the board on a fast ride, from 0 to 1 (REQ-02; added by the polish run of 2026-12-24,
     * PROPOSED).
     */
    public static final double SOUND_RIDE_FAST = 0.6;
    /** Speed of a slow ride, in meters per second (REQ-02; added by the polish run of 2026-12-24, PROPOSED). */
    public static final double SOUND_RIDE_SPEED_SLOW = 4.0;
    /** Speed of a fast ride, in meters per second (REQ-02; added by the polish run of 2026-12-24, PROPOSED). */
    public static final double SOUND_RIDE_SPEED_FAST = 12.0;
    /**
     * Pitch of the water under the board on a slow ride, 1 for the one of the file (REQ-02; added by the polish run of
     * 2026-12-24, PROPOSED).
     */
    public static final double SOUND_RIDE_PITCH_SLOW = 0.85;
    /**
     * Pitch of the water under the board on a fast ride, 1 for the one of the file (REQ-02; added by the polish run of
     * 2026-12-24, PROPOSED).
     */
    public static final double SOUND_RIDE_PITCH_FAST = 1.2;
    /**
     * Pitch of the water under the board in the foam, 1 for the one of the file (REQ-02; added by the polish run of
     * 2026-12-24, PROPOSED).
     */
    public static final double SOUND_RIDE_PITCH_FOAM = 0.7;
    /** Volume of the spray of a turn, from 0 to 1 (REQ-02; added by the polish run of 2026-12-24, PROPOSED). */
    public static final double SOUND_CARVE = 0.8;
    /**
     * Volume of a good push of the pumping, the spray of a turn far softer, from 0 to 1 (REQ-02, REQ-15; added by the
     * far run of 2026-12-26, PROPOSED).
     */
    public static final double SOUND_PUMP = 0.32;
    /**
     * Pitch of a good push of the pumping, higher and shorter than a turn, 1 for the one of the file (REQ-02, REQ-15;
     * added by the far run of 2026-12-26, PROPOSED).
     */
    public static final double SOUND_PUMP_PITCH = 1.35;
    /**
     * Pitch of the spray of a cutback, longer and lower than the others, 1 for the one of the file (REQ-02; added by
     * the polish run of 2026-12-24, PROPOSED).
     */
    public static final double SOUND_CUTBACK_PITCH = 0.85;
    /**
     * Volume of a fall from a wave and of the landing of an aerial, from 0 to 1 (REQ-02; added by the polish run of
     * 2026-12-24, PROPOSED).
     */
    public static final double SOUND_SPLASH_BIG = 0.7;
    /**
     * Volume of a leash that snaps and of a board that breaks, from 0 to 1 (REQ-02; added by the polish run of
     * 2026-12-24, PROPOSED).
     */
    public static final double SOUND_BREAKS = 0.8;
    /** Volume of the board thrown away, from 0 to 1 (REQ-02; added by the polish run of 2026-12-24, PROPOSED). */
    public static final double SOUND_THROWN = 0.6;
    /** Volume of the interface, from 0 to 1 (REQ-02; added by the polish run of 2026-12-24, PROPOSED). */
    public static final double SOUND_SCREENS = 0.8;
    /**
     * Volume of the music of the screens, from 0 to 1: it is mastered louder than the sounds, and the beach is heard
     * behind it (REQ-02, PROPOSED).
     */
    public static final double SOUND_MUSIC = 0.5;
    /** Time the music takes to fade when a session starts, as the picture goes dark, in seconds (REQ-02, PROPOSED). */
    public static final double SOUND_MUSIC_FADE = 0.35;
    /**
     * Time the tumble and the ride take to be silent once over, in seconds (REQ-02; added by the polish run of
     * 2026-12-24, PROPOSED).
     */
    public static final double SOUND_RELEASE_SECONDS = 0.4;

    /**
     * Private constructor.
     */
    private SoundTuning()
    {
        throw new UnsupportedOperationException();
    }
}
