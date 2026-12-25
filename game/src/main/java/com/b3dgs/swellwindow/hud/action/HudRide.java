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
package com.b3dgs.swellwindow.hud.action;

import java.util.Optional;

import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The timed action the interface shows on a wave: the take-off, with the pace of the paddling, then each manoeuvre
 * offered, and how each ended for {@link ScreenTuning#HUD_RESULT_SECONDS}. An offer let go vanishes without a word.
 */
public final class HudRide
{
    /** The action shown, <code>null</code> for none. */
    private HudAction action;
    /** The gauge shown, <code>null</code> before the one of the take-off starts. */
    private TimedAction gauge;
    /** The paddling for the wave, <code>null</code> without it. */
    private TakeOff takeOff;
    /** How it ended, <code>null</code> while it runs. */
    private HudResult result;
    /** Time left to show it, in seconds. */
    private double left;

    /**
     * Create without any action.
     */
    public HudRide()
    {
        super();
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param rides The waves the player paddles for and rides.
     */
    public void update(double stepSeconds, SurferRides rides)
    {
        left -= stepSeconds;
        final Optional<TakeOff> paddling = rides.getTakeOff();
        final Optional<TimedAction> offer = rides.getRide().flatMap(Ride::getGauge);
        if (paddling.isPresent())
        {
            takeOff = paddling.get();
            final TimedAction running = takeOff.getGauge().orElse(null);
            // until the wave lifts the player there is nothing to do but to paddle
            show(running == null ? HudAction.PADDLE : HudAction.TAKE_OFF, running);
        }
        else if (takeOff != null)
        {
            end(getResult(takeOff));
            takeOff = null;
        }
        else if (offer.isPresent())
        {
            show(HudAction.of(rides.getRide().flatMap(Ride::getOffer).orElseThrow()), offer.get());
        }
        else if (action != null && result == null)
        {
            end(getResult(gauge));
        }
        else if (left <= 0.0)
        {
            action = null;
        }
    }

    /**
     * Show an action that runs.
     * 
     * @param running The action.
     * @param cursor Its gauge, <code>null</code> before its start.
     */
    private void show(HudAction running, TimedAction cursor)
    {
        action = running;
        gauge = cursor;
        result = null;
    }

    /**
     * Tell how the action ended.
     * 
     * @param end The result, <code>null</code> for nothing to tell.
     */
    private void end(HudResult end)
    {
        result = end;
        left = ScreenTuning.HUD_RESULT_SECONDS;
        if (end == null)
        {
            action = null;
        }
    }

    /**
     * Get the result of a take-off.
     * 
     * @param last The take-off, over.
     * @return The result, <code>null</code> if the player turned back.
     */
    private static HudResult getResult(TakeOff last)
    {
        return switch (last.getState())
        {
            case RIDING -> HudResult.of(last.getGauge().orElseThrow(), false);
            case BEHIND -> last.getMiss().map(HudResult::of).orElse(HudResult.UNDER);
            case FALLEN -> last.getMiss().map(HudResult::of).orElse(HudResult.BROKE);
            default -> null;
        };
    }

    /**
     * Get the result of a manoeuvre.
     * 
     * @param last Its gauge, over.
     * @return The result, <code>null</code> without any press.
     */
    private static HudResult getResult(TimedAction last)
    {
        final boolean pressed = last.getState() == TimedState.FAILED && last.getCursor() < 1.0;
        final HudResult missed = pressed ? HudResult.MISSED : null;
        return last.getState() == TimedState.SUCCEEDED ? HudResult.of(last, false) : missed;
    }

    /**
     * Get the action to show.
     * 
     * @return The action, empty for none.
     */
    public Optional<HudAction> getAction()
    {
        return Optional.ofNullable(action);
    }

    /**
     * Get the gauge of the action.
     * 
     * @return The gauge, empty before it starts.
     */
    public Optional<TimedAction> getGauge()
    {
        return Optional.ofNullable(gauge);
    }

    /**
     * Get the paddling for a wave.
     * 
     * @return The take-off that is on, empty without one.
     */
    public Optional<TakeOff> getTakeOff()
    {
        return Optional.ofNullable(takeOff);
    }

    /**
     * Get how the action ended.
     * 
     * @return The result, empty while it runs.
     */
    public Optional<HudResult> getResult()
    {
        return Optional.ofNullable(result);
    }
}
