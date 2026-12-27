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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RidePilot;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.sound.SoundTrack.Heard;

/**
 * Test {@link SoundRide}.
 */
final class SoundRideTest
{
    /** Time to surf, in seconds. */
    private static final double SECONDS = 240.0;

    /**
     * Test that the water under the board is louder and higher with the speed, within its bounds, and lower in the
     * foam.
     */
    @Test
    void testWater()
    {
        assertEquals(SoundTuning.SOUND_RIDE_SLOW, SoundRide.getWaterGain(0.0));
        assertEquals(SoundTuning.SOUND_RIDE_FAST, SoundRide.getWaterGain(20.0));
        assertTrue(SoundRide.getWaterGain(9.0) > SoundRide.getWaterGain(7.0));
        assertEquals(SoundTuning.SOUND_RIDE_PITCH_SLOW, SoundRide.getWaterPitch(0.0, false));
        assertEquals(SoundTuning.SOUND_RIDE_PITCH_FAST, SoundRide.getWaterPitch(20.0, false));
        assertTrue(SoundRide.getWaterPitch(9.0, false) > SoundRide.getWaterPitch(7.0, false));
        assertEquals(SoundTuning.SOUND_RIDE_PITCH_FOAM, SoundRide.getWaterPitch(9.0, true));
    }

    /**
     * Test the sounds of rides as they are played: the water from the first step of each ride to its end, a spray for
     * each turn, lower for a cutback, a higher one for each good push of the pumping, and the big splash of each fall before the tumble.
     */
    @Test
    void testRides()
    {
        try (SoundTrack track = new SoundTrack(PaddleRobot.CALM_DAY, PaddleRobot.CALM_SLOT);
             SurfRobot robot = new SurfRobot(track.getScene(), track::step))
        {
            final List<Manoeuvre> done = new ArrayList<>();
            int falls = 0;
            int pushes = 0;
            int pushed = 0;
            boolean riding = false;
            Optional<Manoeuvre> last = Optional.empty();
            while (track.getScene().getTime() < SECONDS)
            {
                robot.play();
                final Optional<Ride> ride = track.getScene().getSurfer().getRides().getRide();
                final Optional<Manoeuvre> now = ride.flatMap(Ride::getManoeuvre);
                if (now.isPresent() && last.isEmpty())
                {
                    done.add(now.get());
                }
                if (riding && ride.isEmpty() && isTumbling(track))
                {
                    falls++;
                }
                if (ride.isPresent())
                {
                    final Heard water = getLast(track, SoundName.RIDE);
                    assertTrue(track.getBackend().isPlaying(water.voice()));
                    assertEquals(SoundRide.getWaterGain(ride.get().getSpeed()) * SoundTuning.SOUND_MASTER,
                                 track.getBackend().getGain(water.voice()),
                                 1.0E-9);
                    assertEquals(SoundRide.getWaterPitch(ride.get().getSpeed(), ride.get().isInFoam()),
                                 track.getBackend().getPitch(water.voice()));
                }
                final int count = ride.map(current -> current.getPace().getPushes()).orElse(0).intValue();
                pushes += Math.max(0, count - pushed);
                pushed = count;
                riding = ride.isPresent();
                last = now;
            }
            final Predicate<Heard> pump = spray -> spray.pitch() == SoundTuning.SOUND_PUMP_PITCH;
            assertTrue(pushes > 3, "pushes " + pushes);
            assertEquals(pushes, getAll(track, SoundName.CARVE).stream().filter(pump).count());
            final List<Heard> sprays = getAll(track, SoundName.CARVE).stream().filter(pump.negate()).toList();
            assertEquals(done.size(), sprays.size());
            assertTrue(done.size() > 3, "manoeuvres " + done);
            for (int rank = 0; rank < done.size(); rank++)
            {
                assertEquals(done.get(rank) == Manoeuvre.CUTBACK ? SoundTuning.SOUND_CUTBACK_PITCH : 1.0,
                             sprays.get(rank).pitch());
            }
            assertEquals(falls, getAll(track, SoundName.SPLASH_BIG).size());
            assertTrue(falls > 0);
        }
    }

    /**
     * Test that a surfer good enough for an aerial, that stays at the lip, is heard when it lands: a big splash for
     * each aerial landed as for each fall.
     */
    @Test
    void testAerial()
    {
        final CareerSession plain = CareerSession.plain(123, Slot.AFTERNOON);
        final CareerSession skilled = new CareerSession(plain.seed(),
                                                        plain.day(),
                                                        plain.slot(),
                                                        plain.gear(),
                                                        0.0,
                                                        150.0,
                                                        150.0,
                                                        plain.water(),
                                                        Skills.of(0.7),
                                                        Difficulty.ARCADE,
                                                        null,
                                                        null);
        try (SoundTrack track = new SoundTrack(skilled);
             SurfRobot robot = new SurfRobot(track.getScene(), track::step))
        {
            int landed = 0;
            int falls = 0;
            Optional<Ride> last = Optional.empty();
            Optional<Manoeuvre> lastMove = Optional.empty();
            while (track.getScene().getTime() < SECONDS)
            {
                last.ifPresentOrElse(ride -> stayHigh(track, ride), robot::play);
                final Optional<Ride> ride = track.getScene().getSurfer().getRides().getRide();
                final Optional<Manoeuvre> move = ride.flatMap(Ride::getManoeuvre);
                final boolean aerial = lastMove.filter(done -> done == Manoeuvre.AERIAL).isPresent();
                landed += aerial && ride.isPresent() && move.isEmpty() ? 1 : 0;
                falls += last.isPresent() && ride.isEmpty() && isTumbling(track) ? 1 : 0;
                last = ride;
                lastMove = move;
            }
            assertTrue(landed > 0);
            assertEquals(landed + falls, getAll(track, SoundName.SPLASH_BIG).size());
        }
    }

    /**
     * Stay at the lip of a wave, and press for an aerial only.
     * 
     * @param track The scene played.
     * @param ride The ride.
     */
    private static void stayHigh(SoundTrack track, Ride ride)
    {
        final boolean press = ride.getOffer().filter(offer -> offer == Manoeuvre.AERIAL).isPresent()
                              && ride.getGauge()
                                     .filter(gauge -> gauge.getState() == TimedState.RUNNING)
                                     .filter(gauge -> gauge.getLeft() <= PaddleRobot.STEP)
                                     .isPresent();
        track.step(0.0, RidePilot.reach(ride, 0.95), press, false);
    }

    /**
     * Check if the player is rolled in white water.
     * 
     * @param track The scene played.
     * @return <code>true</code> if it is.
     */
    private static boolean isTumbling(SoundTrack track)
    {
        return track.getScene().getSurfer().getState() == SurferState.TUMBLING;
    }

    /**
     * Get all the sounds of a name.
     * 
     * @param track The scene played.
     * @param name The name.
     * @return The sounds, in order.
     */
    private static List<Heard> getAll(SoundTrack track, SoundName name)
    {
        return track.getHeard().stream().filter(sound -> sound.name() == name).toList();
    }

    /**
     * Get the last sound of a name.
     * 
     * @param track The scene played.
     * @param name The name.
     * @return The sound.
     */
    private static Heard getLast(SoundTrack track, SoundName name)
    {
        final List<Heard> all = getAll(track, name);
        assertFalse(all.isEmpty(), name.name());
        return all.get(all.size() - 1);
    }
}
