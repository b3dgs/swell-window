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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.SoundEmitter;
import com.b3dgs.lionengine.audio.VariantSet;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.life.Life;
import com.b3dgs.swellwindow.life.LifeBody;
import com.b3dgs.swellwindow.life.LifeDolphin;
import com.b3dgs.swellwindow.life.LifeFlock;
import com.b3dgs.swellwindow.life.LifeGull;
import com.b3dgs.swellwindow.life.LifeGulls;
import com.b3dgs.swellwindow.life.LifeTuning;

/**
 * The sounds of the life of the beach, each from the place of the animal: the wings of a group of gulls that takes
 * off, with a cry, a cry now and then while there are gulls in the wide view, and the splash of a dolphin close enough
 * to the player. It looks at the animals after each step and never changes them.
 */
final class LifeSounds
{
    /** Priority, under the waves and the steps of the player. */
    private static final int PRIORITY = 30;
    /** Half of the wide view alongshore, in meters. */
    private static final double HALF = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE;
    /** Time from the wings to the cry of the group, in seconds. */
    private static final double ALARM = 0.3;

    /** The audio. */
    private final Audio audio;
    /** The sounds. */
    private final SoundBank bank;
    /** The cries. */
    private final VariantSet cries;
    /** Where the last cry comes from. */
    private final SoundEmitter crier = new SoundEmitter();
    /** The changes of the pitch and the times of the cries. */
    private final RandomSource random = new RandomSource(Tuning.VIEW_SEED);
    /** The flights of each group already heard. */
    private final int[] flights = new int[LifeTuning.GULL_GROUPS];
    /** The splashes of each dolphin already heard. */
    private final int[] splashes = new int[LifeTuning.DOLPHIN_MAX];
    /** Time before the next cry, in seconds. */
    private double wait;

    /**
     * Create the sounds.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     */
    LifeSounds(Audio audio, SoundBank bank)
    {
        super();
        this.audio = audio;
        this.bank = bank;
        cries = VariantSet.random(Tuning.VIEW_SEED,
                                  bank.get(SoundName.GULL_1),
                                  bank.get(SoundName.GULL_2),
                                  bank.get(SoundName.GULL_3));
        drawWait();
    }

    /**
     * Draw the time before the next cry.
     */
    private void drawWait()
    {
        wait = Curve.mix(LifeTuning.CRY_MIN, LifeTuning.CRY_MAX, random.nextDouble());
    }

    /**
     * Get a pitch a little away from the normal one, so that a sound played again is not the same.
     * 
     * @return The pitch.
     */
    private double nextPitch()
    {
        return 1.0 + SoundTuning.SOUND_PITCH * Randomness.even(random);
    }

    /**
     * Follow the animals for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param life The animals.
     * @param viewX The place alongshore of the middle of the view, in meters.
     */
    void update(double stepSeconds, Life life, double viewX)
    {
        for (int rank = 0; rank < flights.length; rank++)
        {
            hearFlight(life.getGulls().getFlock(rank), rank, viewX);
        }
        for (int rank = 0; rank < splashes.length; rank++)
        {
            hearSplash(life.getDolphins().getDolphin(rank), rank);
        }
        wait -= stepSeconds;
        if (wait <= 0.0)
        {
            drawWait();
            cry(life.getGulls(), viewX);
        }
    }

    /**
     * Play the wings of a group that has just flown away.
     * 
     * @param flock The group.
     * @param rank Its rank.
     * @param viewX The place alongshore of the middle of the view, in meters.
     */
    private void hearFlight(LifeFlock flock, int rank, double viewX)
    {
        if (flock.getFlights() != flights[rank])
        {
            flights[rank] = flock.getFlights();
            final LifeBody body = flock.getGull(0).getBody();
            if (Math.abs(body.getX() - viewX) < HALF)
            {
                play(SoundName.GULL_FLIGHT, body);
                wait = ALARM;
            }
        }
    }

    /**
     * Play the splash of a dolphin whose tail has just come down, if the player is near.
     * 
     * @param dolphin The dolphin.
     * @param rank Its rank.
     */
    private void hearSplash(LifeDolphin dolphin, int rank)
    {
        if (dolphin.getSplashes() != splashes[rank])
        {
            splashes[rank] = dolphin.getSplashes();
            final double distance = dolphin.getBody().getDistance(audio.getListenerX(), audio.getListenerY());
            if (distance < LifeTuning.SPLASH_NEAR)
            {
                play(SoundName.SPLASH_SMALL, dolphin.getBody());
            }
        }
    }

    /**
     * Play a sound at the place of an animal.
     * 
     * @param name The sound.
     * @param body The animal.
     */
    private void play(SoundName name, LifeBody body)
    {
        final SoundEmitter emitter = new SoundEmitter();
        emitter.setPosition(body.getX(), body.getY());
        emitter.setPitch(nextPitch());
        audio.play(bank.get(name), PRIORITY, emitter);
    }

    /**
     * Play the cry of one of the gulls in the wide view, if any.
     * 
     * @param gulls The gulls.
     * @param viewX The place alongshore of the middle of the view, in meters.
     */
    private void cry(LifeGulls gulls, double viewX)
    {
        LifeGull crying = null;
        int seen = 0;
        for (int rank = 0; rank < gulls.getCount(); rank++)
        {
            final LifeFlock flock = gulls.getFlock(rank);
            for (int each = 0; each < flock.getSize(); each++)
            {
                final LifeGull gull = flock.getGull(each);
                if (gull.isThere() && Math.abs(gull.getBody().getX() - viewX) < HALF)
                {
                    seen++;
                    crying = random.nextInt(seen) == 0 ? gull : crying;
                }
            }
        }
        if (crying != null)
        {
            crier.setPosition(crying.getBody().getX(), crying.getBody().getY());
            crier.setPitch(nextPitch());
            audio.play(cries, PRIORITY, crier);
        }
    }
}
