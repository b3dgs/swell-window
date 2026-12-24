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
     * Distance beyond the sides of the wide view within which a wave is heard, in meters (REQ-02; added by the polish
     * run, PROPOSED).
     */
    public static final double SOUND_WAVE_MARGIN = 40.0;
    /**
     * Number of breaking waves heard at once: the closest and the highest win (REQ-02; added by the polish run,
     * PROPOSED).
     */
    public static final int SOUND_WAVE_VOICES = 3;
    /** Volume of the swash, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SWASH = 0.7;
    /** Distance within which a wave is at its full volume, in meters (REQ-02; added by the polish run, PROPOSED). */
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
     * Private constructor.
     */
    private SoundTuning()
    {
        throw new UnsupportedOperationException();
    }
}
