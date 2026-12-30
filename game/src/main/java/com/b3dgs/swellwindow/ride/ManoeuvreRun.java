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
package com.b3dgs.swellwindow.ride;

import java.util.Optional;

import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.TimingAid;

/**
 * The manoeuvres of a ride as they come: an offer with its gauge, then the manoeuvre if it is pressed in time, then a
 * rest. No press lets the offer go.
 */
final class ManoeuvreRun
{
    /** The last manoeuvre offered, <code>null</code> before the first one. */
    private Manoeuvre manoeuvre;
    /** The gauge of the offer, <code>null</code> without one. */
    private TimedAction gauge;
    /** If the manoeuvre is on. */
    private boolean running;
    /** The quality of its press. */
    private double quality;
    /** The time since its start, in seconds. */
    private double time;
    /** The time it lasts, in seconds. */
    private double seconds;
    /** The time left before the next offer, in seconds. */
    private double rest = RideTuning.MANOEUVRE_REST_SECONDS / 2.0;

    /**
     * Create without any offer.
     */
    ManoeuvreRun()
    {
        super();
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param act <code>true</code> if the timed press went down in this step.
     * @return What the step changes.
     */
    ManoeuvreEvent update(double stepSeconds, boolean act)
    {
        final ManoeuvreEvent event;
        if (running)
        {
            time += stepSeconds;
            event = time >= seconds ? end() : ManoeuvreEvent.NONE;
        }
        else if (gauge != null)
        {
            gauge.update(stepSeconds);
            event = act ? press(stepSeconds) : ManoeuvreEvent.NONE;
            if (gauge != null && gauge.isLost())
            {
                gauge = null;
            }
        }
        else
        {
            rest = Math.max(0.0, rest - stepSeconds);
            event = ManoeuvreEvent.NONE;
        }
        return event;
    }

    /**
     * End the manoeuvre.
     * 
     * @return The event.
     */
    private ManoeuvreEvent end()
    {
        running = false;
        return ManoeuvreEvent.ENDED;
    }

    /**
     * Take a press. The manoeuvre it starts goes on from this step, so that the surfer does not stop for it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @return The event.
     */
    private ManoeuvreEvent press(double stepSeconds)
    {
        final double cursor = gauge.getCursor();
        final double away = Math.max(gauge.getStart() - cursor, cursor - gauge.getEnd());
        final ManoeuvreEvent event;
        if (gauge.press() == TimedState.SUCCEEDED)
        {
            quality = gauge.getQuality();
            running = true;
            time = stepSeconds;
            seconds = manoeuvre.getSeconds();
            event = ManoeuvreEvent.STARTED;
        }
        else
        {
            event = away > RideTuning.MANOEUVRE_MISS ? ManoeuvreEvent.FELL : ManoeuvreEvent.MISSED;
        }
        gauge = null;
        return event;
    }

    /**
     * Offer the manoeuvre of a section, if none is offered nor on, and the rest is over.
     * 
     * @param section The section.
     * @param rider The surfer.
     * @param wave The wave.
     * @param aid The help the player asks.
     */
    void offer(ManoeuvreSection section, Rider rider, RideWave wave, TimingAid aid)
    {
        if (!running && gauge == null && rest <= 0.0)
        {
            final Optional<Manoeuvre> found = section.find(rider.skills().getLevel(), manoeuvre);
            if (found.isPresent())
            {
                manoeuvre = found.get();
                gauge = TimedAction.of(rider.getTurnDifficulty(manoeuvre, wave),
                                       rider.getWindow(manoeuvre.getSkill()) * aid.getWindow(),
                                       aid.getSlow());
                rest = RideTuning.MANOEUVRE_REST_SECONDS;
            }
        }
    }

    /**
     * Take the offer back: there is no room for it any more. A manoeuvre that is on goes on.
     */
    void cancel()
    {
        if (gauge != null)
        {
            gauge = null;
            rest = RideTuning.MANOEUVRE_REST_SECONDS;
        }
    }

    /**
     * Get the manoeuvre offered.
     * 
     * @return The manoeuvre, empty without an offer.
     */
    Optional<Manoeuvre> getOffer()
    {
        return gauge == null ? Optional.empty() : Optional.of(manoeuvre);
    }

    /**
     * Get the last manoeuvre offered, tried or not.
     * 
     * @return The manoeuvre, <code>null</code> before the first one.
     */
    Manoeuvre getLast()
    {
        return manoeuvre;
    }

    /**
     * Get the gauge of the offer.
     * 
     * @return The gauge, empty without an offer.
     */
    Optional<TimedAction> getGauge()
    {
        return Optional.ofNullable(gauge);
    }

    /**
     * Get the manoeuvre that is on.
     * 
     * @return The manoeuvre, empty without one.
     */
    Optional<Manoeuvre> getCurrent()
    {
        return running ? Optional.of(manoeuvre) : Optional.empty();
    }

    /**
     * Get the quality of the press of the last manoeuvre done.
     * 
     * @return The quality, from 0 to 1.
     */
    double getQuality()
    {
        return quality;
    }

    /**
     * Set the time the manoeuvre that is on lasts, its own until then.
     * 
     * @param line The time of its line, in seconds.
     */
    void setSeconds(double line)
    {
        seconds = line;
    }

    /**
     * Get the time since the start of the manoeuvre that is on.
     * 
     * @return The time, in seconds, 0 without one.
     */
    double getTime()
    {
        return running ? time : 0.0;
    }
}
