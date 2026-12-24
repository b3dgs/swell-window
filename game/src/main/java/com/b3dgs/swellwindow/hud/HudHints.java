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
package com.b3dgs.swellwindow.hud;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOffState;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Chooses the {@link HudHint} to show. Each starts the first time its thing happens, and stays for {@link
 * ScreenTuning#HUD_HINT_SECONDS}. One more urgent takes its place meanwhile: it shows again after it, for the time it
 * had left. The summary of a ride just over takes the place of them all.
 */
final class HudHints
{
    /** Time from a look at the waves that come to the next one, in seconds. */
    private static final double LOOK_SECONDS = 0.25;

    /** Time left to show each hint started, in seconds. */
    private final Map<HudHint, Double> left = new EnumMap<>(HudHint.class);
    /** The last ride, shown in the place of the hints. */
    private final HudSummary summary = new HudSummary();
    /** The hint shown, <code>null</code> for none. */
    private HudHint shown;
    /** The mark of the endurance at the start, in points. */
    private double fresh;
    /** If a wave to paddle for comes. */
    private boolean coming;
    /** If a foam that can be ridden comes. */
    private boolean foamy;
    /** Time left before the next look at the waves, in seconds. */
    private double look;

    /**
     * Create without any hint.
     */
    HudHints()
    {
        super();
    }

    /**
     * Follow the rides for a step, wherever they leave the player.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param rides The waves the player paddles for and rides.
     */
    void follow(double stepSeconds, SurferRides rides)
    {
        summary.update(stepSeconds, rides);
    }

    /**
     * Follow the scene for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The scene, whose player is in the water.
     */
    void update(double stepSeconds, FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final Energy energy = surfer.getEnergy();
        look -= stepSeconds;
        if (look <= 0.0)
        {
            look = LOOK_SECONDS;
            announce(scene);
        }
        final HudHint wave = surfer.getWave().map(met -> getHint(surfer.isWaveTooStrong())).orElse(null);
        if (wave != null)
        {
            start(wave, true);
        }
        start(HudHint.COLD, surfer.getComfort().isCold());
        start(HudHint.HOT, surfer.getComfort().isHot());
        start(HudHint.SPRINT, surfer.getState() == SurferState.PADDLING);
        startRides(scene);
        startEnergy(energy);
        shown = getLasting(surfer);
        if (shown == null)
        {
            shown = choose(wave, surfer);
            if (shown != null)
            {
                left.merge(shown, Double.valueOf(-stepSeconds), Double::sum);
            }
        }
    }

    /**
     * Get the hint that stays as long as it is true.
     * 
     * @param surfer The player.
     * @return The hint, <code>null</code> for none.
     */
    private static HudHint getLasting(Surfer surfer)
    {
        final GearUse gear = surfer.getGear();
        HudHint hint = null;
        if (surfer.getEnergy().isExhausted())
        {
            hint = HudHint.EXHAUSTED;
        }
        else if (gear.isBroken())
        {
            hint = HudHint.BROKEN;
        }
        else if (!gear.hasBoard())
        {
            hint = HudHint.SWIM;
        }
        return hint;
    }

    /**
     * Start the hints of the two energies.
     * 
     * @param energy The energies.
     */
    private void startEnergy(Energy energy)
    {
        final EnergyTank endurance = energy.getEndurance();
        fresh = Math.max(fresh, endurance.getMark());
        start(HudHint.WINDED, energy.getBurst().isEmpty());
        start(HudHint.REST, endurance.getLevel() < ScreenTuning.HUD_ENERGY_LOW * endurance.getSize());
        start(HudHint.WORN, fresh - endurance.getMark() > EnergyTuning.HUD_WORN * endurance.getSize());
    }

    /**
     * Start the hints of the lineup and of the ride.
     * 
     * @param scene The scene.
     */
    private void startRides(FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final SurferRides rides = surfer.getRides();
        final TakeOffState last = rides.getLastTakeOff().orElse(null);
        start(HudHint.TAKE_OFF, surfer.getState() == SurferState.CHASING);
        final boolean foamed = rides.getRide().filter(Ride::isInFoam).isPresent();
        start(HudHint.RIDE, surfer.getState() == SurferState.RIDING && !foamed);
        start(HudHint.FOAM_RIDE, foamed);
        start(HudHint.VIEW, surfer.getState() == SurferState.RIDING);
        start(HudHint.MANOEUVRE, rides.getRide().flatMap(Ride::getOffer).isPresent());
        start(HudHint.UNDER, last == TakeOffState.BEHIND);
        start(HudHint.BROKE, last == TakeOffState.FALLEN && !rides.isLastInFoam());
        start(HudHint.BIG_FOAM, surfer.isFoamRefused());
        foamy = scene.getPlayer().getSpot().getFoam().filter(foam -> !foam.isTooBig()).isPresent();
        start(HudHint.FOAM, foamy);
        coming = scene.getPlayer().getSpot().isComing(RideTuning.LINEUP_HINT_SECONDS);
        start(HudHint.CATCH, coming);
        start(HudHint.LINEUP, scene.getPlayer().getSpot().getPeak().isPresent());
        start(HudHint.FAR, scene.getPlayer().getSpot().isTooFar());
    }

    /**
     * Get the hint of a wave.
     * 
     * @param strong <code>true</code> if it is too strong for a duck dive.
     * @return The hint.
     */
    private static HudHint getHint(boolean strong)
    {
        return strong ? HudHint.BAIL : HudHint.DIVE;
    }

    /**
     * Start the hint of the first wave of its kind, early enough to be read before its gauge.
     * 
     * @param scene The scene.
     */
    private void announce(FirstScene scene)
    {
        if (!left.containsKey(HudHint.DIVE) || !left.containsKey(HudHint.BAIL))
        {
            final double fatigue = scene.getSurfer().getEnergy().getFatigue();
            final GearUse gear = scene.getSurfer().getGear();
            final double dive = gear.getEffect().dive();
            final SlotWaves waves = scene.getWaves();
            waves.getAhead(scene.getSurfer(), ScreenTuning.HUD_HINT_AHEAD)
                 .ifPresent(wave -> start(getHint(gear.hasBoard() && wave.isTooStrong(fatigue, dive)), true));
        }
    }

    /**
     * Start a hint the first time its thing happens.
     * 
     * @param hint The hint.
     * @param happens <code>true</code> if it happens.
     */
    private void start(HudHint hint, boolean happens)
    {
        if (happens)
        {
            left.putIfAbsent(hint, Double.valueOf(ScreenTuning.HUD_HINT_SECONDS));
        }
    }

    /**
     * Get the most urgent hint started that was not shown for its time. With a wave on the player, the hint of the
     * other kind of wave waits: it would tell the wrong thing to do.
     * 
     * @param wave The hint of the wave that comes or that is passed, <code>null</code> without one.
     * @param surfer The player.
     * @return The hint, <code>null</code> for none.
     */
    private HudHint choose(HudHint wave, Surfer surfer)
    {
        final boolean foamed = surfer.getRides().getRide().filter(Ride::isInFoam).isPresent();
        // the map keeps the order of the hints
        return left.entrySet()
                   .stream()
                   .filter(entry -> entry.getValue().doubleValue() > 0.0)
                   .map(Map.Entry::getKey)
                   .filter(hint -> hint.isFor(surfer.getState()) && hint.isForRide(foamed))
                   .filter(this::isTimely)
                   .filter(hint -> wave == null || hint == wave || !isPass(hint))
                   .findFirst()
                   .orElse(null);
    }

    /**
     * Tell if a hint about a wave to take has its wave: one that comes, or a foam that can be ridden.
     * 
     * @param hint The hint.
     * @return <code>true</code> if it can show, <code>false</code> if its wave is missing.
     */
    private boolean isTimely(HudHint hint)
    {
        final boolean caught = coming || hint != HudHint.CATCH;
        final boolean ridden = foamy || hint != HudHint.FOAM;
        return caught && ridden;
    }

    /**
     * Tell if a hint is one of the two ways to pass a broken wave.
     * 
     * @param hint The hint.
     * @return <code>true</code> for the dive or the thrown board, <code>false</code> else.
     */
    private static boolean isPass(HudHint hint)
    {
        return hint == HudHint.BAIL || hint == HudHint.DIVE;
    }

    /**
     * Get the ride just over, to show in the place of the hint.
     * 
     * @return The record, empty for none.
     */
    Optional<RideRecord> getRide()
    {
        return summary.getRide();
    }

    /**
     * Get the hint to show.
     * 
     * @return The hint, empty for none.
     */
    Optional<HudHint> getShown()
    {
        return Optional.ofNullable(shown);
    }
}
