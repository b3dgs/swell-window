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

import java.util.Optional;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.surfer.TakeOffState;

/**
 * The sounds of the waves the player paddles for and rides: the strokes are those of {@link SoundSurfer}, the board
 * under the feet at the take-off, the tick of each timed action once it is decided, the spray of each manoeuvre, and
 * the splash of a fall before its tumble.
 */
final class SoundRide
{
    /** The audio. */
    private final Audio audio;
    /** The sounds. */
    private final SoundBank bank;
    /** The take-off of the last step, <code>null</code> without one. */
    private TakeOff takeOff;
    /** The ride of the last step, <code>null</code> without one. */
    private Ride ride;
    /** The gauge of the manoeuvre offered at the last step, <code>null</code> without one. */
    private TimedAction offer;
    /** The manoeuvre of the last step, <code>null</code> without one. */
    private Manoeuvre manoeuvre;

    /**
     * Create the sounds of a player out of any wave.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     */
    SoundRide(Audio audio, SoundBank bank)
    {
        super();
        this.audio = audio;
        this.bank = bank;
    }

    /**
     * Follow the player for a step.
     * 
     * @param surfer The player.
     */
    void update(Surfer surfer)
    {
        final SurferRides rides = surfer.getRides();
        final Optional<TakeOff> nextTakeOff = rides.getTakeOff();
        final Optional<Ride> nextRide = rides.getRide();
        if (takeOff != null && nextTakeOff.isEmpty())
        {
            tellTakeOff(takeOff.getState());
        }
        if (ride != null)
        {
            tellManoeuvre();
            if (nextRide.isEmpty() && surfer.getState() == SurferState.TUMBLING)
            {
                play(SoundName.SPLASH_SMALL);
            }
        }
        takeOff = nextTakeOff.orElse(null);
        ride = nextRide.orElse(null);
        offer = nextRide.flatMap(Ride::getGauge).orElse(null);
        manoeuvre = nextRide.flatMap(Ride::getManoeuvre).orElse(null);
    }

    /**
     * Tell how a take-off ended. Nothing for a player that turned back.
     * 
     * @param state The end.
     */
    private void tellTakeOff(TakeOffState state)
    {
        final boolean up = state == TakeOffState.RIDING;
        if (state != TakeOffState.ABANDONED)
        {
            play(up ? SoundName.TICK_GOOD : SoundName.TICK_MISS);
        }
        if (up)
        {
            play(SoundName.BOARD);
        }
    }

    /**
     * Tell what became of the manoeuvre offered: its spray when it starts, a tick when it is missed.
     */
    private void tellManoeuvre()
    {
        final Manoeuvre now = ride.getManoeuvre().orElse(null);
        if (now != null && manoeuvre == null)
        {
            play(SoundName.TICK_GOOD);
            play(SoundName.SPLASH_SMALL);
        }
        else if (offer != null && offer.getState() == TimedState.FAILED && offer.getCursor() < 1.0)
        {
            play(SoundName.TICK_MISS);
        }
    }

    /**
     * Play a sound at the place of the player.
     * 
     * @param name The sound.
     */
    private void play(SoundName name)
    {
        audio.play(bank.get(name));
    }
}
