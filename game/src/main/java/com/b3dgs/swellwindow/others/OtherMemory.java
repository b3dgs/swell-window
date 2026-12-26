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
package com.b3dgs.swellwindow.others;

import java.util.Optional;

import com.b3dgs.swellwindow.crowd.GrudgeTuning;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.crowd.Regular;

/**
 * What the player and the others did to each other in the session, and what is left of it: the counts, the last event
 * and the grudges.
 */
public final class OtherMemory
{
    /** What the surfers hold against the player. */
    private Grudges grudges;
    /** The counts. */
    private Manners manners = Manners.NONE;
    /** The last event, <code>null</code> before any. */
    private OtherEvent event;
    /** The time since then, in seconds. */
    private double time;
    /** The time since the last wave stolen from the player, in seconds. */
    private double rest = Double.POSITIVE_INFINITY;
    /** If the others let a newcomer discover the beach. */
    private boolean welcomed;

    /**
     * Create the memory of a session.
     * 
     * @param grudges What the surfers hold against the player at its start.
     */
    OtherMemory(Grudges grudges)
    {
        super();
        this.grudges = grudges;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        time += stepSeconds;
        rest += stepSeconds;
    }

    /**
     * Tell what happened.
     * 
     * @param last The event.
     */
    private void tell(OtherEvent last)
    {
        event = last;
        time = 0.0;
    }

    /**
     * The player stole a wave.
     * 
     * @param regular The surfer it was the wave of.
     */
    void rob(Regular regular)
    {
        grudges = grudges.robbed(regular);
        manners = manners.withRobbed();
        tell(OtherEvent.ROBBED);
    }

    /**
     * A wave of the player was stolen.
     * 
     * @param regular The surfer that did it.
     * @param reason Why: a revenge counts as one.
     */
    void suffer(Regular regular, DropReason reason)
    {
        if (reason == DropReason.SPITE)
        {
            grudges = grudges.eased(regular, GrudgeTuning.REVENGE);
        }
        manners = manners.withSuffered();
        rest = 0.0;
        tell(OtherEvent.SUFFERED);
    }

    /**
     * The player left a wave it had a right to.
     * 
     * @param regular The surfer that took it.
     */
    void give(Regular regular)
    {
        grudges = grudges.eased(regular, GrudgeTuning.GIVEN);
        manners = manners.withGiven();
        tell(OtherEvent.GIVEN);
    }

    /**
     * A surfer took its own wave in peace beside the player.
     * 
     * @param regular The surfer.
     */
    void share(Regular regular)
    {
        if (grudges.get(regular) > 0.0)
        {
            grudges = grudges.eased(regular, GrudgeTuning.SHARED);
        }
    }

    /**
     * Let the player discover the beach: in the whole session those who wait beside it leave it the waves, and nobody
     * steals one, but for a revenge.
     */
    public void welcome()
    {
        welcomed = true;
    }

    /**
     * Check if the others let a newcomer discover the beach.
     * 
     * @return <code>true</code> if so.
     */
    boolean isWelcoming()
    {
        return welcomed;
    }

    /**
     * Get how often the others forget themselves with the player.
     * 
     * @return The part of the usual chance: none with a newcomer, or for some time after a wave stolen.
     */
    double getDropRate()
    {
        return welcomed || rest < OthersTuning.DROP_REST ? 0.0 : 1.0;
    }

    /**
     * Get what the surfers hold against the player.
     * 
     * @return The grudges.
     */
    public Grudges getGrudges()
    {
        return grudges;
    }

    /**
     * Get the counts of the session.
     * 
     * @return The counts.
     */
    public Manners getManners()
    {
        return manners;
    }

    /**
     * Get what happened lately.
     * 
     * @param seconds The longest time since then, in seconds.
     * @return The event, empty for none.
     */
    public Optional<OtherEvent> getLast(double seconds)
    {
        return time <= seconds ? Optional.ofNullable(event) : Optional.empty();
    }
}
