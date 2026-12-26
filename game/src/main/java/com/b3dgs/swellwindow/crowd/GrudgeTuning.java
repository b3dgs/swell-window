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
package com.b3dgs.swellwindow.crowd;

/**
 * The numbers of the grudges of the other surfers against the player, all proposed. A grudge goes from 0 for none to 1.
 */
public final class GrudgeTuning
{
    /** What a wave stolen from a surfer of a mean temper adds: twice makes it an enemy. */
    public static final double DROP = 0.36;
    /** Part of it for the kindest surfer; the hottest one takes as much more. */
    static final double KIND = 0.6;
    /** What a wave the player had a right to and left to the surfer takes away: three for a wave stolen. */
    public static final double GIVEN = 0.12;
    /** What any wave the surfer takes in peace beside the player takes away. */
    public static final double SHARED = 0.03;
    /** What the wave of the player spoiled on purpose takes away: the surfer had its revenge. */
    public static final double REVENGE = 0.3;
    /** What a day takes away: a wave stolen is forgotten in nine days. */
    public static final double DAY = 0.04;
    /** Grudge from which the surfer swears at the player it sees near. */
    public static final double SWEAR = 0.25;
    /** Grudge from which it spoils the wave of the player on purpose. */
    public static final double SPOIL = 0.55;
    /** Chance that it does on a wave, at that grudge: it grows to 1 with the grudge. */
    static final double SPOIL_CHANCE = 0.5;
    /** Grudge under which nothing is left of it. */
    static final double LEAST = 0.01;

    /**
     * Private constructor.
     */
    private GrudgeTuning()
    {
        throw new UnsupportedOperationException();
    }
}
