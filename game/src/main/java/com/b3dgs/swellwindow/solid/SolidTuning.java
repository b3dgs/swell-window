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
package com.b3dgs.swellwindow.solid;

/**
 * The numbers of what stands in the way. The owner asked for it on 2026-12-26: "add collision to static beach objects
 * and other surfer (avoid to be over it, glancing collision around)"; the numbers are {@code PROPOSED}.
 */
public final class SolidTuning
{
    /** Half of the room a surfer takes, in meters of the wide view: the one of its picture on its feet. */
    public static final double SURFER = 3.0;
    /** The same for another surfer when it is on its board, in meters: the board is as long as its picture. */
    public static final double AFLOAT = 5.0;
    /** Half of the room a bather or a walking photographer takes, in meters. */
    public static final double PERSON = 2.0;
    /** Half of the room a photographer takes at work with its tripod, in meters. */
    public static final double TRIPOD = 3.0;

    /** Part of its speed left to who walks straight into a thing, along it. */
    static final double ROUND = 0.75;
    /** Part of a move along a thing from which it tells the side to go round it. */
    static final double SIDE = 0.2;
    /** Part of a move under which one is stopped. */
    static final double STOPPED = 0.25;
    /** Time one is stopped before the other side is tried, then before one stays there, in seconds. */
    static final double STOPPED_SECONDS = 0.12;
    /** Part of a move along a thing over which the other side of it would be a way back. */
    static final double BACK = 0.3;
    /** Time the side chosen is kept away from the thing, in seconds: its corners are round. */
    static final double SIDE_SECONDS = 0.25;
    /** Cosine of the change of the move from a step to the next one from which it is another one. */
    static final double TURNED = 0.9;
    /** Speed at which one is pushed out of a thing or of somebody that has come over it, in meters per second. */
    static final double OUT_SPEED = 20.0;

    /** Part of the push taken by somebody a surfer walks into. */
    static final double GIVE = 0.5;
    /** Farthest somebody goes out of the way of who moves, in meters. */
    static final double GIVE_MOST = 1.5;
    /** Farthest somebody goes round a surfer that stays where it is, in meters. */
    static final double GIVE_ROUND = 6.0;
    /** Speed at which one comes back to its place then, in meters per second. */
    static final double GIVE_BACK = 3.0;

    /**
     * Private constructor.
     */
    private SolidTuning()
    {
        throw new UnsupportedOperationException();
    }
}
