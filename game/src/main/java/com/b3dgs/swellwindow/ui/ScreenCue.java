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
package com.b3dgs.swellwindow.ui;

/**
 * What the interface tells the player by a sound. When a step has several, the last one of this list is heard.
 */
public enum ScreenCue
{
    /** Another line, another button or another row of a list. */
    MOVE,
    /** A button pressed, a value changed, or the way back. */
    CHOOSE,
    /** What cannot be done now, or a price over the money. */
    REFUSE,
    /** Money spent or won, or a session to celebrate. */
    BUY
}
