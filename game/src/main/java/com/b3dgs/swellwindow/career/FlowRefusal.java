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
package com.b3dgs.swellwindow.career;

/**
 * Why a move of the {@code Flow} or of the {@link Career} is refused, for the screens to say it.
 */
public enum FlowRefusal
{
    /** The move is not one of the screen shown. */
    NOT_FROM_HERE,
    /** There is no saved game to continue. */
    NO_SAVED_GAME,
    /** The saved game is damaged, or of a later version of the game. */
    UNREAD_GAME,
    /** A session is being played. */
    SESSION_RUNNING,
    /** The character works today. */
    WORK_DAY,
    /** An event blocks the day. */
    BLOCKED_DAY,
    /** The slot is past. */
    SLOT_PAST,
    /** The session of the day is done. */
    SESSION_DONE,
    /** The day is already free: it needs no leave. */
    ALREADY_FREE,
    /** No leave day is left this year. */
    NO_LEAVE_LEFT,
    /** No board is left: they all broke. */
    NO_BOARD,
    /** The piece of equipment costs more than the money left. */
    NOT_ENOUGH_MONEY,
    /** The piece of equipment is of a kind the surf shop does not repair, or is as good as it can give it back. */
    NO_REPAIR,
    /** The piece of equipment is the last one of a kind a session needs. */
    LAST_PIECE
}
