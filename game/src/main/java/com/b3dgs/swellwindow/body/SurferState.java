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
package com.b3dgs.swellwindow.body;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * What the player is doing on the beach seen from above.
 */
public enum SurferState
{
    /** On the feet, the board under the arm, without any move asked. */
    STANDING,
    /** On the feet, the board under the arm: walking on the sand, wading in shallow water. */
    WALKING,
    /** From the feet to the board, for {@link Tuning#PLAYER_TRANSITION_SECONDS}. */
    ENTERING,
    /** Prone on the board, without any move asked: the current carries the player. */
    FLOATING,
    /** Prone on the board, paddling. */
    PADDLING,
    /** From the board to the feet, for {@link Tuning#PLAYER_TRANSITION_SECONDS}. */
    EXITING,
    /** Under a broken wave, by a duck dive. */
    DIVING,
    /** Taken by a broken wave, carried toward the shore with its foam. */
    TUMBLING,
    /** Beside the board, thrown away under a wave too strong for a duck dive. */
    BAILING,
    /** Prone on the board, paddling toward the shore for a wave that comes. */
    CHASING,
    /** On the feet on a wave. */
    RIDING;

    /**
     * Check if the state is a passage between the feet and the board, which always goes to its end.
     * 
     * @return <code>true</code> if entering or exiting, <code>false</code> else.
     */
    public boolean isTransition()
    {
        return this == ENTERING || this == EXITING;
    }

    /**
     * Check if the player is on its feet, out of any transition.
     * 
     * @return <code>true</code> if standing or walking, <code>false</code> else.
     */
    public boolean isOnFeet()
    {
        return this == STANDING || this == WALKING;
    }

    /**
     * Check if the player lies on the board, out of any transition.
     * 
     * @return <code>true</code> if floating or paddling, <code>false</code> else.
     */
    public boolean isAfloat()
    {
        return this == FLOATING || this == PADDLING;
    }

    /**
     * Check if the player is going through a broken wave.
     * 
     * @return <code>true</code> if diving, tumbling or bailing, <code>false</code> else.
     */
    public boolean isPassing()
    {
        return this == DIVING || this == TUMBLING || this == BAILING;
    }

    /**
     * Check if a wave leads the player: it paddles for it or rides it.
     * 
     * @return <code>true</code> if chasing or riding, <code>false</code> else.
     */
    public boolean isOnWave()
    {
        return this == CHASING || this == RIDING;
    }

    /**
     * Check if the player is in the water, on its board or beside it, out of any transition.
     * 
     * @return <code>true</code> if afloat, in a broken wave or on a wave, <code>false</code> else.
     */
    public boolean isInWater()
    {
        return isAfloat() || isPassing() || isOnWave();
    }
}
