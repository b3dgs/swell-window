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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.ShortSound;
import com.b3dgs.lionengine.audio.SoundEmitter;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Curve;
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
 * under the feet at the take-off, the water under it as long as the ride lasts, louder and higher with the speed, the
 * tick of each timed action once it is decided, the spray of each turn, softer for each good push of the pumping, and
 * the splash of an aerial that lands or of a fall before its tumble.
 */
final class SoundRide
{
    /** The audio. */
    private final Audio audio;
    /** The sounds. */
    private final SoundBank bank;
    /** The water under the board. */
    private final SoundLoop water;
    /** The spray of a push of the pumping. */
    private final ShortSound push;
    /** The pitch of the last spray. */
    private final SoundEmitter emitter = new SoundEmitter();
    /** The take-off of the last step, <code>null</code> without one. */
    private TakeOff takeOff;
    /** The ride of the last step, <code>null</code> without one. */
    private Ride ride;
    /** The gauge of the manoeuvre offered at the last step, <code>null</code> without one. */
    private TimedAction offer;
    /** The manoeuvre of the last step, <code>null</code> without one. */
    private Manoeuvre manoeuvre;
    /** The pushes of the pumping heard in the ride. */
    private int pushes;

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
        water = new SoundLoop(audio, bank.get(SoundName.RIDE));
        push = bank.load(SoundName.CARVE);
        push.setGain(SoundTuning.SOUND_PUMP);
    }

    /**
     * Get the volume of the water under the board.
     * 
     * @param speed The speed of the ride, in meters per second.
     * @return The volume, from 0 to 1.
     */
    static double getWaterGain(double speed)
    {
        return Values.lerp(SoundTuning.SOUND_RIDE_SLOW, SoundTuning.SOUND_RIDE_FAST, getFast(speed));
    }

    /**
     * Get the pitch of the water under the board.
     * 
     * @param speed The speed of the ride, in meters per second.
     * @param foam <code>true</code> in the foam, lower.
     * @return The pitch, 1 for the one of the file.
     */
    static double getWaterPitch(double speed, boolean foam)
    {
        return foam ? SoundTuning.SOUND_RIDE_PITCH_FOAM
                    : Values.lerp(SoundTuning.SOUND_RIDE_PITCH_SLOW, SoundTuning.SOUND_RIDE_PITCH_FAST, getFast(speed));
    }

    /**
     * Get how fast a ride is.
     * 
     * @param speed The speed, in meters per second.
     * @return The part of the way from a slow ride to a fast one, from 0 to 1.
     */
    private static double getFast(double speed)
    {
        return Curve.clamp((speed - SoundTuning.SOUND_RIDE_SPEED_SLOW)
                           / (SoundTuning.SOUND_RIDE_SPEED_FAST - SoundTuning.SOUND_RIDE_SPEED_SLOW),
                           0.0,
                           1.0);
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The player.
     */
    void update(double stepSeconds, Surfer surfer)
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
                play(SoundName.SPLASH_BIG);
            }
        }
        water.update(stepSeconds);
        nextRide.ifPresentOrElse(this::follow, water::release);
        takeOff = nextTakeOff.orElse(null);
        ride = nextRide.orElse(null);
        offer = nextRide.flatMap(Ride::getGauge).orElse(null);
        manoeuvre = nextRide.flatMap(Ride::getManoeuvre).orElse(null);
    }

    /**
     * Follow the speed of a ride with the water under the board, and its pumping with a spray.
     * 
     * @param now The ride.
     */
    private void follow(Ride now)
    {
        water.setPitch(getWaterPitch(now.getSpeed(), now.isInFoam()));
        water.follow(getWaterGain(now.getSpeed()));
        if (now.getPace().getPushes() > pushes)
        {
            emitter.setPitch(SoundTuning.SOUND_PUMP_PITCH);
            audio.play(push, Audio.DEFAULT_PRIORITY, emitter);
        }
        pushes = now.getPace().getPushes();
    }

    /**
     * Stop the water under the board until the next step, that starts it again if the ride goes on.
     */
    void pause()
    {
        water.stop();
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
     * Tell what became of the manoeuvre offered: its spray when it starts, a tick when it is missed; and the splash of
     * an aerial that lands.
     */
    private void tellManoeuvre()
    {
        final Manoeuvre now = ride.getManoeuvre().orElse(null);
        if (now != null && manoeuvre == null)
        {
            play(SoundName.TICK_GOOD);
            spray(now);
        }
        else if (now == null && manoeuvre == Manoeuvre.AERIAL && !ride.isOver())
        {
            play(SoundName.SPLASH_BIG);
        }
        else if (offer != null && offer.getState() == TimedState.FAILED && offer.getCursor() < 1.0)
        {
            play(SoundName.TICK_MISS);
        }
    }

    /**
     * Play the spray of a manoeuvre, longer and lower for a cutback. A tube has none: the board goes straight.
     * 
     * @param turn The manoeuvre.
     */
    private void spray(Manoeuvre turn)
    {
        if (turn != Manoeuvre.TUBE)
        {
            emitter.setPitch(turn == Manoeuvre.CUTBACK ? SoundTuning.SOUND_CUTBACK_PITCH : Audio.NORMAL_PITCH);
            audio.play(bank.get(SoundName.CARVE), Audio.DEFAULT_PRIORITY, emitter);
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
