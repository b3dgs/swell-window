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
package com.b3dgs.swellwindow.play;

import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * The way out of a session by the dune, at the bottom of the beach (REQ-17): told to a surfer that walks near it, it
 * ends the session of the one that stays on it for a moment. A surfer that starts near it, at high tide, is told
 * nothing until it goes down, and one that starts on it has to leave it first, so that nothing ends by accident. At the
 * town, where the wall of the sea front stops it, one that walks straight into the wall leaves over it the same way.
 */
final class PlayDune
{
    /** The farthest the surfer has been from the last sand, in meters. */
    private double farthest;
    /** If it is near the dune. */
    private boolean near;
    /** Time on the dune, in seconds. */
    private double time;

    /**
     * Create the way out, closed until the surfer has been out of the dune.
     */
    PlayDune()
    {
        super();
    }

    /**
     * Follow the surfer for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The surfer.
     * @param looking <code>true</code> if the player looks at the spot from the sand: the surfer goes nowhere.
     */
    void update(double stepSeconds, Surfer surfer, boolean looking)
    {
        final double away = surfer.getY() - Surfer.limitAcross(Double.NEGATIVE_INFINITY);
        final boolean ashore = surfer.getState().isOnFeet();
        farthest = Math.max(farthest, away);
        near = ashore
               && !looking
               && farthest > PlayTuning.DUNE_EDGE
               && away <= Math.min(PlayTuning.DUNE_NEAR, farthest - PlayTuning.DUNE_WAY);
        // at the town the wall ends the beach before the dune
        final boolean end = away <= PlayTuning.DUNE_EDGE || surfer.getPlace().isAtWall();
        time = near && end ? time + stepSeconds : 0.0;
    }

    /**
     * Check if the surfer is to be told the way out.
     * 
     * @return <code>true</code> near the dune and on it.
     */
    boolean isNear()
    {
        return near;
    }

    /**
     * Get how far the surfer is in its way out.
     * 
     * @return The part, from 0 before the dune to 1 when the session ends.
     */
    double getPart()
    {
        return Math.min(1.0, time / PlayTuning.DUNE_SECONDS);
    }

    /**
     * Check if the surfer has left the beach.
     * 
     * @return <code>true</code> if the session ends.
     */
    boolean isLeft()
    {
        return time >= PlayTuning.DUNE_SECONDS;
    }
}
