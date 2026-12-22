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
package com.b3dgs.swellwindow;

import java.util.Optional;

/**
 * What the interface tells the player in words, the most urgent first. Each shows once in a session, except the one of
 * exhaustion, that stays as long as it is true.
 */
enum HudHint
{
    /** No energy left. */
    EXHAUSTED(null),
    /** A wave too strong comes. */
    BAIL(TouchButton.ACT),
    /** A wave to dive under comes. */
    DIVE(TouchButton.ACT),
    /** The player is too cold. */
    COLD(null),
    /** The player is too hot. */
    HOT(null),
    /** The player paddles. */
    SPRINT(TouchButton.PADDLE),
    /** Little energy left. */
    REST(null);

    /** The button to press, <code>null</code> for none. */
    private final TouchButton button;

    /**
     * Create a hint.
     * 
     * @param button The button to press, <code>null</code> for none.
     */
    HudHint(TouchButton button)
    {
        this.button = button;
    }

    /**
     * Get the button to press.
     * 
     * @return The button, or the key that does the same, empty for none.
     */
    Optional<TouchButton> getButton()
    {
        return Optional.ofNullable(button);
    }
}
