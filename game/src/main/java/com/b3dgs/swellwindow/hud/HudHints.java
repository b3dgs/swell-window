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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.SeaLimit;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.surfer.TakeOffMiss;
import com.b3dgs.swellwindow.surfer.TakeOffState;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Chooses the {@link HudHint} to show. Each starts the first time its thing happens, and stays for {@link
 * ScreenTuning#HUD_HINT_SECONDS}. One more urgent takes its place meanwhile: it shows again after it, for the time it
 * had left. The summary of a ride just over takes the place of them all, but of those that stay: it then waits for its
 * turn. On the sand, only the way to the sea is told, in the first session of a game.
 */
final class HudHints
{
    /** Time from a look at the waves that come to the next one, in seconds. */
    private static final double LOOK_SECONDS = 0.25;
    /** The hints, the most urgent first. */
    private static final HudHint[] HINTS = HudHint.values();
    /** Time left to show a hint that is not started. */
    private static final double NOT_STARTED = Double.NaN;

    /** Time left to show each hint, by its rank, in seconds, {@link #NOT_STARTED} until its thing happens. */
    private final double[] left = new double[HINTS.length];
    /** The last ride, shown in the place of the hints. */
    private final HudSummary summary = new HudSummary();
    /** The hint shown, <code>null</code> for none. */
    private HudHint shown;
    /** The mark of the endurance at the start, in points. */
    private double fresh;
    /** If a wave to paddle for comes. */
    private boolean coming;
    /** If the player is told to paddle for a wave now. */
    private boolean called;
    /** If a foam that can be ridden comes. */
    private boolean foamy;
    /** If a swell that the board of the player can ride comes. */
    private boolean swelling;
    /** If the last wave paddled for only lifts a board that floats more. */
    private boolean small;
    /** If the wave the player paddles for lifts it: the gauge of the take-off runs. */
    private boolean lifted;
    /** How the last paddle for a wave ended, <code>null</code> before the first one. */
    private TakeOffState last;
    /** The hint of the broken wave the player meets soon, <code>null</code> without any. */
    private HudHint ahead;
    /** If the hint shown stays as long as it is true. */
    private boolean lasting;
    /** If the player has to be told the way to the sea. */
    private boolean welcome;
    /** Time a player who has to be told the way to the sea was on the sand, in seconds. */
    private double landed;
    /** The time since the player looks at the sea from the sand, in seconds. */
    private double watched;
    /** What to tell about the other surfers, <code>null</code> for nothing. */
    private HudHint social;
    /** If the wave that comes, or the one the player paddles for, belongs to another surfer. */
    private boolean taken;
    /** If the player has looked far out by itself. */
    private boolean looked;
    /** Time left before the next look at the waves, in seconds. */
    private double look;

    /**
     * Create without any hint.
     */
    HudHints()
    {
        super();
        Arrays.fill(left, NOT_STARTED);
    }

    /**
     * Follow the rides for a step, wherever they leave the player.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param rides The waves the player paddles for and rides.
     */
    void follow(double stepSeconds, SurferRides rides)
    {
        summary.update(stepSeconds, rides, lasting);
    }

    /**
     * Tell the way to the sea, until the player gets there, and what the compass is: it is new in the game.
     */
    void welcome()
    {
        welcome = true;
        start(HudHint.COMPASS, true);
    }

    /**
     * Go on for a step out of the water: how to go in, what the compass tells, then the spot seen from the sand, and
     * how to come back from there.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The scene.
     */
    void land(double stepSeconds, FirstScene scene)
    {
        final boolean touch = scene.getButtons().isTouch();
        final boolean aside = SeaLimit.isAside(scene.getSurfer());
        lasting = false;
        shown = aside ? HudHint.END : null;
        final boolean looking = scene.getLookout().isOpen();
        watched = looking ? watched + stepSeconds : 0.0;
        if (looking)
        {
            // not for long: the sun sets behind it
            shown = watched > ScreenTuning.HUD_HINT_SECONDS ? null : getLeave(touch);
        }
        else if (welcome)
        {
            landed += stepSeconds;
            shown = touch ? HudHint.WALK_TOUCH : HudHint.WALK;
            if (landed > ScreenTuning.HUD_HINT_SECONDS && !tell(HudHint.COMPASS, stepSeconds))
            {
                tellLookout(stepSeconds, scene);
            }
        }
        else if (!aside)
        {
            tellLookout(stepSeconds, scene);
        }
    }

    /**
     * Get what tells how to come back from the lookout.
     * 
     * @param touch <code>true</code> for a player with a touch screen and no keyboard.
     * @return The hint.
     */
    private static HudHint getLeave(boolean touch)
    {
        return touch ? HudHint.LOOKOUT_LEAVE_TOUCH : HudHint.LOOKOUT_LEAVE;
    }

    /**
     * Tell of the spot seen from the sand, once the player is found there and until it has looked once.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The scene.
     */
    private void tellLookout(double stepSeconds, FirstScene scene)
    {
        final HudHint hint = scene.getButtons().isTouch() ? HudHint.LOOKOUT_TOUCH : HudHint.LOOKOUT;
        start(hint, true);
        if (!scene.getLookout().isUsed() && scene.getTime() > ScreenTuning.HUD_HERE_SECONDS)
        {
            tell(hint, stepSeconds);
        }
    }

    /**
     * Show a hint of the sand as long as some of its time is left.
     * 
     * @param hint The hint, already started.
     * @param stepSeconds The duration of the step, in seconds.
     * @return <code>true</code> if it shows.
     */
    private boolean tell(HudHint hint, double stepSeconds)
    {
        final boolean timely = left[hint.ordinal()] > 0.0;
        if (timely)
        {
            shown = hint;
            left[hint.ordinal()] -= stepSeconds;
        }
        return timely;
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
        welcome = false;
        look -= stepSeconds;
        if (look <= 0.0)
        {
            look = LOOK_SECONDS;
            announce(scene);
        }
        // in a wave, that of its own fall too, there is nothing to press any more
        final boolean free = !surfer.getState().isPassing();
        final HudHint wave = surfer.getWave()
                                   .filter(met -> free)
                                   .map(met -> getHint(surfer.isWaveTooStrong()))
                                   .orElse(null);
        if (wave != null)
        {
            ahead = wave;
            start(wave, true);
        }
        start(HudHint.COLD, surfer.getComfort().isCold());
        start(HudHint.HOT, surfer.getComfort().isHot());
        start(HudHint.SPRINT, surfer.getState() == SurferState.PADDLING);
        social = HudOthers.getHint(scene).orElse(null);
        taken = scene.getPlayer().getOthers().getFirst().isPresent();
        if (social != null)
        {
            start(social, true);
        }
        startRides(scene);
        startLook(scene);
        startEnergy(energy);
        shown = getLasting(surfer, scene.getPlayer().getSpot().isTooFar());
        lasting = shown != null;
        if (!lasting)
        {
            shown = choose(surfer);
            // the time of a hint under the summary of a ride is not lost
            if (shown != null && summary.getRide().isEmpty())
            {
                left[shown.ordinal()] -= stepSeconds;
            }
        }
    }

    /**
     * Get the hint that stays as long as it is true.
     * 
     * @param surfer The player.
     * @param far <code>true</code> if the waves break farther out than the player can go.
     * @return The hint, <code>null</code> for none.
     */
    private HudHint getLasting(Surfer surfer, boolean far)
    {
        final GearUse gear = surfer.getGear();
        final Energy energy = surfer.getEnergy();
        HudHint hint = null;
        if (energy.isExhausted())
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
        else if (ahead == null)
        {
            // a broken wave that comes is more urgent, and a wave that leads the player asks its own keys
            hint = energy.getBreath().isDanger() && !surfer.getState().isOnWave() ? HudHint.BREATHLESS
                                                                                 : getLimit(surfer, far);
        }
        return hint;
    }

    /**
     * Get the hint of a player that goes no farther.
     * 
     * @param surfer The player.
     * @param far <code>true</code> if the waves break farther out than it can go.
     * @return The hint, <code>null</code> within the limits.
     */
    private static HudHint getLimit(Surfer surfer, boolean far)
    {
        HudHint hint = null;
        if (SeaLimit.isOut(surfer))
        {
            hint = far ? HudHint.FAR : HudHint.OUT;
        }
        else if (SeaLimit.isAside(surfer))
        {
            hint = HudHint.END;
        }
        return hint;
    }

    /**
     * Start the hints of the two energies and of the breath.
     * 
     * @param energy The energies.
     */
    private void startEnergy(Energy energy)
    {
        final EnergyTank endurance = energy.getEndurance();
        fresh = Math.max(fresh, endurance.getMark());
        start(HudHint.WINDED, energy.getBurst().isEmpty());
        start(HudHint.BREATH, energy.getBreath().isShort());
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
        last = rides.getLastTakeOff().orElse(null);
        lifted = rides.getTakeOff().flatMap(TakeOff::getGauge).isPresent();
        start(HudHint.TAP, surfer.getState() == SurferState.CHASING && !lifted);
        start(HudHint.TAKE_OFF, lifted);
        final RideKind kind = rides.getRide().map(Ride::getKind).orElse(null);
        start(HudHint.RIDE, kind == RideKind.FACE);
        start(HudHint.FOAM_RIDE, kind == RideKind.FOAM);
        start(HudHint.SWELL_RIDE, kind == RideKind.SWELL);
        start(HudHint.WEAK, rides.getRide().filter(Ride::isWeak).isPresent());
        start(HudHint.VIEW, surfer.getState() == SurferState.RIDING);
        start(HudHint.MANOEUVRE, rides.getRide().flatMap(Ride::getOffer).isPresent());
        small = rides.getLastMiss().filter(TakeOffMiss.BOARD::equals).isPresent();
        start(HudHint.SMALL_BOARD, small);
        start(HudHint.UNDER, last == TakeOffState.BEHIND && !small);
        start(HudHint.BROKE, last == TakeOffState.FALLEN && !rides.isLastInFoam());
        start(HudHint.CLOSED, isClosed(rides.getRecords()));
        start(HudHint.BIG_FOAM, surfer.isFoamRefused());
        foamy = scene.getPlayer().getSpot().getFoam().filter(foam -> !foam.isTooBig()).isPresent();
        start(HudHint.FOAM, foamy);
        coming = scene.getPlayer().getSpot().isComing(RideTuning.LINEUP_HINT_SECONDS);
        swelling = !coming && scene.getPlayer().getSpot().getSwell().filter(LineupReading::isNear).isPresent();
        start(HudHint.SWELL, swelling);
        called = scene.getPlayer().getSpot().isCalled();
        start(HudHint.CATCH, coming);
        start(HudHint.LINEUP, scene.getPlayer().getSpot().getPeak().isPresent());
        start(HudHint.PEAKS, isChoosing(scene.getPlayer().getSpot()));
        start(HudHint.FAR, scene.getPlayer().getSpot().isTooFar());
    }

    /**
     * Start the hint of the far view, for a player beyond the break who has not found it yet.
     * 
     * @param scene The scene.
     */
    private void startLook(FirstScene scene)
    {
        looked = looked || scene.getView().getFar().isAsked();
        start(scene.getButtons().isTouch() ? HudHint.LOOK_TOUCH : HudHint.LOOK,
              !looked && scene.getPlayer().getSpot().isOutside());
    }

    /**
     * Check if the player beyond the break is shown other peaks.
     * 
     * @param spot The place to wait.
     * @return <code>true</code> if so.
     */
    private static boolean isChoosing(LineupSpot spot)
    {
        return spot.isOutside() && !spot.getMarks().getSeen().isEmpty();
    }

    /**
     * Check if the last ride closed at once: the player took a wave that no one can ride.
     * 
     * @param records The rides over, in order.
     * @return <code>true</code> if so.
     */
    private static boolean isClosed(List<RideRecord> records)
    {
        final RideRecord ride = records.isEmpty() ? null : records.get(records.size() - 1);
        return ride != null && ride.end() == RideEnd.CLOSED && ride.duration() < RideTuning.HUD_CLOSED_SECONDS;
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
     * Look for the next broken wave the player meets, and start the hint of the first one of its kind, early enough to
     * be read before its gauge.
     * 
     * @param scene The scene.
     */
    private void announce(FirstScene scene)
    {
        ahead = null;
        final Surfer surfer = scene.getSurfer();
        if (surfer.getState().isAfloat())
        {
            final double fatigue = surfer.getEnergy().getFatigue();
            final GearUse gear = surfer.getGear();
            final double dive = gear.getEffect().dive();
            ahead = scene.getWaves()
                         .getAhead(surfer, ScreenTuning.HUD_HINT_AHEAD)
                         .map(wave -> getHint(gear.hasBoard() && wave.isTooStrong(fatigue, dive)))
                         .orElse(null);
            if (ahead != null)
            {
                start(ahead, true);
            }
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
        if (happens && Double.isNaN(left[hint.ordinal()]))
        {
            left[hint.ordinal()] = ScreenTuning.HUD_HINT_SECONDS;
        }
    }

    /**
     * Get the most urgent hint started that was not shown for its time.
     * 
     * @param surfer The player.
     * @return The hint, <code>null</code> for none.
     */
    private HudHint choose(Surfer surfer)
    {
        final RideKind kind = surfer.getRides().getRide().map(Ride::getKind).orElse(RideKind.FACE);
        for (final HudHint hint : HINTS)
        {
            if (left[hint.ordinal()] > 0.0
                && hint.isFor(surfer.getState())
                && hint.isForRide(kind)
                && isTimely(hint))
            {
                return hint;
            }
        }
        return null;
    }

    /**
     * Tell if a hint about a wave has its wave: one that comes to be taken or passed, a foam that can be ridden, the
     * one paddled for, before or after it lifts the player, or the last one missed. Without it, it would tell the
     * wrong thing to do.
     * 
     * @param hint The hint.
     * @return <code>true</code> if it can show, <code>false</code> if its wave is missing.
     */
    private boolean isTimely(HudHint hint)
    {
        return switch (hint)
        {
            case DIVE, BAIL -> hint == ahead && !called;
            case TAP, CATCH -> isInvited(hint);
            case TAKE_OFF -> lifted;
            case FOAM -> foamy;
            case LOOK, LOOK_TOUCH -> !looked;
            case SWELL -> swelling;
            case SMALL_BOARD, UNDER, BROKE -> isMissed(hint);
            case STOLEN, ROBBED, PRIORITY, GIVEN -> hint == social;
            default -> true;
        };
    }

    /**
     * Check if the player is to go for the wave that comes, which is not the one of another surfer.
     * 
     * @param hint The hint that says so.
     * @return <code>true</code> if it is.
     */
    private boolean isInvited(HudHint hint)
    {
        return !taken && (hint == HudHint.TAP ? !lifted : coming);
    }

    /**
     * Tell if a hint about the last wave missed is about how it was.
     * 
     * @param hint The hint.
     * @return <code>true</code> if so.
     */
    private boolean isMissed(HudHint hint)
    {
        return switch (hint)
        {
            case SMALL_BOARD -> small;
            case UNDER -> last == TakeOffState.BEHIND && !small;
            default -> last == TakeOffState.FALLEN;
        };
    }

    /**
     * Get the ride just over, to show in the place of the hint.
     * 
     * @return The record, empty for none, or if the hint is more urgent.
     */
    Optional<RideRecord> getRide()
    {
        return lasting ? Optional.empty() : summary.getRide();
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
