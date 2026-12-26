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
package com.b3dgs.swellwindow.life;

/**
 * The numbers of the people of the beach who do not surf: the bathers of the town and the photographers. The owner
 * asked for both on 2026-12-26; how many bathers come and when a session is worth pictures are in the tuning of the
 * crowd. The numbers are {@code PROPOSED}.
 */
final class LifePeopleTuning
{
    /** Time of the calendar after which who comes is asked again, in seconds. */
    static final double FOLLOW = 300.0;

    /** Way on both sides of the start of a session where the bathers settle, in meters. */
    static final double SIDE = 312.0;
    /** Way on both sides of that start left free of towels, in meters: the surfer walks there. */
    static final double START_ROOM = 48.0;
    /** Way on both sides of that start no bather goes in, in meters. */
    static final double START_CLEAR = 24.0;
    /** Way from the place of a group to the next one, in meters. */
    static final double GROUP_WAY = 26.0;
    /** Way on both sides of a way of planks left free, in meters. */
    static final double PLANKS_ROOM = 18.0;
    /** Lowest place of a towel, in meters from the shoreline: over the huts and what is on the sand of the town. */
    static final double LOW = -54.0;
    /** Lowest place of a towel beside the post of the lifeguards, in meters from the shoreline. */
    static final double LOW_POST = -32.0;
    /** Way on both sides of the post where that one counts, in meters. */
    static final double POST_ROOM = 34.0;
    /** Farthest place of a towel at low tide, in meters from the shoreline. */
    static final double HIGH = 30.0;
    /** Way from the middle of a towel to the water under which the group moves, in meters. */
    static final double FLOOD = 8.0;
    /** More of it for a group with children, who play ahead of the towels, in meters. */
    static final double FLOOD_CHILDREN = 13.0;
    /** Way to the water more than that one for a group to settle, in meters. */
    static final double DRY = 2.0;

    /** Chance that a group has a parasol, from 0 to 1. */
    static final double PARASOL_CHANCE = 0.65;
    /** Time in which a towel is laid or taken, in seconds. */
    static final double LAY_SECONDS = 0.6;
    /** Longest time before one more bather comes or leaves, in seconds. */
    static final double COME_DELAY = 14.0;

    /** Speed of a bather on the sand, in meters per second. */
    static final double WALK = 11.0;
    /** Speed of a child on the sand, in meters per second. */
    static final double RUN = 15.0;
    /** Speed of a bather with the feet in the water, in meters per second. */
    static final double WADE = 5.0;
    /** Speed of a bather that swims, in meters per second. */
    static final double SWIM = 3.5;
    /** Least way in the water from its edge for the feet to be in it, in meters. */
    static final double EDGE_MIN = 2.0;
    /** Largest one of who only has the feet in it, in meters. */
    static final double EDGE_MAX = 7.0;
    /** Way in the water from its edge from which one swims, in meters. */
    static final double SWIM_MIN = 9.0;
    /** Farthest way in the water of a bather, in meters: the waves are surfed beyond. */
    static final double SWIM_MAX = 21.0;
    /** Way on both sides of the flag of the lifeguards where one swims, in meters. */
    static final double SWIM_SIDE = 65.0;
    /** Breaking height from which the flag is red and nobody swims, in meters. */
    static final double SWIM_HEIGHT = 1.8;

    /** Shortest time on a towel before something else, in seconds. */
    static final double REST_MIN = 12.0;
    /** Longest time on a towel before something else, in seconds. */
    static final double REST_MAX = 45.0;
    /** Chance that an adult then goes to the water, from 0 to 1. */
    static final double BATHE_ADULT = 0.25;
    /** Chance that a child does, from 0 to 1. */
    static final double BATHE_CHILD = 0.5;
    /** Part of the adults in the water when a session starts, from 0 to 1. */
    static final double START_ADULT = 0.25;
    /** Part of the children in the water when a session starts, from 0 to 1. */
    static final double START_CHILD = 0.5;
    /** Shortest time in the water, in seconds. */
    static final double BATHE_MIN = 25.0;
    /** Longest time in the water, in seconds. */
    static final double BATHE_MAX = 70.0;
    /** Longest time at a place of the water, in seconds. */
    static final double STILL_MAX = 6.0;

    /** Way under which a bather scares a gull, in meters: far less than the surfer with its board. */
    static final double GULL_FLEE = 11.0;
    /** Way from the bathers under which no gull stands when a slot starts, in meters. */
    static final double GULL_ROOM = 22.0;

    /** Way of a photographer from the start of its spot, in meters. */
    static final double PHOTO_SIDE = 35.0;
    /** Way of a photographer to the water when it settles, in meters. */
    static final double PHOTO_WATER = 18.0;
    /** Way to the water under which it goes back, in meters. */
    static final double PHOTO_NEAR = 6.0;
    /** Way to the water over which it goes closer, in meters. */
    static final double PHOTO_FAR = 70.0;
    /** Lowest place of a photographer, in meters from the shoreline. */
    static final double PHOTO_LOW = -62.0;
    /** Chance that two of them come, from 0 to 1. */
    static final double PHOTO_TWO = 0.3;
    /** Time for the camera to turn by one of its ways, in seconds: it follows a ride slowly. */
    static final double PHOTO_TURN = 0.55;
    /** Shortest time between two pictures, or two rows of them, in seconds. */
    static final double PHOTO_WAIT_MIN = 2.5;
    /** Longest time between them, in seconds. */
    static final double PHOTO_WAIT_MAX = 8.0;
    /** Most pictures in a row. */
    static final int PHOTO_ROW = 3;

    /**
     * Private constructor.
     */
    private LifePeopleTuning()
    {
        throw new UnsupportedOperationException();
    }
}
