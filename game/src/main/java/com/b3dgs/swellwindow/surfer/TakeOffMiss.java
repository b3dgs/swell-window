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
package com.b3dgs.swellwindow.surfer;

/**
 * Why a wave does not take a surfer that presses at the right moment (REQ-14): nothing of it is a matter of chance.
 */
public enum TakeOffMiss
{
    /** The surfer paddled slower than the wave asks: it passes under. */
    SLOW,
    /** The wave is not steep enough there, too far out or too far on the shoulder: it passes under. */
    FLAT,
    /** The wave does not break there and only lifts a board that floats more: it passes under. */
    BOARD,
    /** The wave already breaks there and its foam is too big to be ridden: the surfer falls in it. */
    BREAKING
}
