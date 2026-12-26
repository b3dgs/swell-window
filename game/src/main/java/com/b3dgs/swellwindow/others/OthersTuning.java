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

/**
 * The numbers of the other surfers, all proposed. The world is drawn larger than true, and so are the ways between two
 * surfers: a body is 12 meters long from above.
 */
public final class OthersTuning
{
    /** Time from a look at the waves of a peak to the next one, in seconds. */
    static final double LOOK_SECONDS = 0.1;
    /** Time from a count of who is there to the next one, in seconds. */
    static final double COUNT_SECONDS = 10.0;
    /** Shortest time from who comes to the next one, in seconds. */
    static final double COME_SECONDS = 12.0;
    /** Shortest time a surfer stays, in seconds. */
    static final double STAY_LEAST = 300.0;
    /** Longest time a surfer stays, in seconds. */
    static final double STAY_MOST = 780.0;
    /** Fewest surfers for one of them to be still on its way at the start of a session. */
    static final int LATE_FROM = 3;
    /** Most surfers that choose the same peak. */
    static final int PEAK_MOST = 5;
    /** Part of its choice a peak has without any wave that opens, for those who learn. */
    static final double PEAK_LEAST = 0.03;
    /** Way from the middle of the spot in which a peak loses most of its choice, in meters. */
    static final double PEAK_AWAY = 375.0;

    /** Speed on the sand, in meters per second: calmer than the player. */
    static final double WALK_SPEED = 16.0;
    /** Speed on the board, in meters per second. */
    static final double PADDLE_SPEED = 6.0;
    /** How much the skill changes it, from the slowest to the fastest, as a part. */
    static final double PADDLE_SKILL = 0.3;
    /** Time from a look at the depth to the next one, in seconds. */
    static final double DEPTH_SECONDS = 0.25;
    /** Way to a place under which a surfer is there, in meters. */
    static final double THERE = 1.5;
    /** Way to its place from which a surfer that waits goes back to it, in meters. */
    static final double DRIFT = 5.0;
    /** Time before a foam in which a surfer dives, in seconds. */
    static final double DIVE_BEFORE = 0.35;
    /** Time it stays under it, in seconds. */
    static final double DIVE_SECONDS = 0.9;
    /** Way from the lowest place of the beach where the surfers come from, in meters. */
    static final double HOME = 6.0;

    /** Depth in the peak of the one whose turn it is, in meters: on the peak itself. */
    static final double SEAT_DEEP = -3.0;
    /** Depth of the first of those who wait on the shoulder, in meters: beyond the ring of the player. */
    static final double SEAT_FIRST = 24.0;
    /** Way from one to the next one, in meters. */
    static final double SEAT_STEP = 14.0;
    /** Way around the player where nobody sits, in meters. */
    static final double SEAT_CLEAR = 10.0;
    /** Largest way from the common line where a surfer sits, in meters. */
    static final double SEAT_ASIDE = 2.5;
    /** Depth under which a surfer is too far behind the peak: the wave breaks on it. */
    static final double SEAT_TOO_DEEP = -14.0;
    /** Farthest place of the peak that has a right to its waves, in meters. */
    static final double SEAT_LAST = 85.0;
    /** Time the peak itself is left free once one of them took a wave, in seconds. */
    static final double TURN_SECONDS = 5.0;
    /** The same with the player at the peak, in seconds: its turn comes. */
    static final double TURN_PLAYER = 30.0;

    /** Lowest wave a surfer takes, over the height of the slot. */
    static final double WISH_LOW = 0.6;
    /** Highest wave who learns takes, in meters. */
    static final double WISH_HEIGHT = 1.2;
    /** What the best skill adds to it, in meters. */
    static final double WISH_SKILL = 3.2;
    /** Chance that a surfer takes a good wave: the others are not worth it to it. */
    static final double WISH = 0.8;
    /** Chance that who learns takes a wave that closes out: who masters lets them go. */
    static final double WISH_CLOSED = 0.35;
    /** Time before the wave in which the surfers judge it, in seconds: the one of the mark. */
    static final double MARK_SECONDS = 9.0;
    /** Time before the wave lifts it from which a surfer paddles for it, in seconds. */
    static final double CHASE_SECONDS = 2.2;
    /** The same for one that waits to see if the player takes the wave, in seconds. */
    static final double CHASE_AFTER = 1.5;
    /** The same under which it is too late, in seconds. */
    static final double CHASE_LATE = 0.6;
    /** Time left before the wave breaks over which it is too flat to take a surfer, in seconds. */
    static final double FLAT_SECONDS = 7.0;
    /** Time before the wave breaks in which a surfer gets to its feet, in seconds. */
    static final double STAND_BEFORE = 1.1;
    /** The same for one that takes the wave of another one, ahead of it on the shoulder, in seconds. */
    static final double STAND_AHEAD = 3.0;
    /** Chance of the take-off of who learns. */
    static final double STAND_LEARNS = 0.45;
    /** Chance of the take-off of who masters. */
    static final double STAND_MASTERS = 0.97;
    /** What a meter of wave over the first and a half takes from it, for who learns. */
    static final double STAND_HEIGHT = 0.25;
    /** Chance that a take-off missed is a fall, not a wave that passes under. */
    static final double STAND_FALL = 0.5;

    /** Speed along the wave of who learns, over the one of a mean surfer. */
    static final double RIDE_LEARNS = 0.75;
    /** Speed along the wave of who masters. */
    static final double RIDE_MASTERS = 1.05;
    /** Time left before the break under which a surfer goes at its full speed, in seconds. */
    static final double RIDE_POCKET = 1.3;
    /** The same for one that takes the wave of another one, farther on the shoulder, in seconds. */
    static final double RIDE_POCKET_AHEAD = 3.0;
    /** Speed of one in the way of another one right behind it, over the usual one. */
    static final double RIDE_HURRY = 1.35;
    /** Time over that one in which it slows down to wait for the foam, in seconds. */
    static final double RIDE_SHOULDER = 2.2;
    /** Part of its speed left there. */
    static final double RIDE_WAIT = 0.35;
    /** Time in which the speed changes, in seconds. */
    static final double RIDE_SPEED_SECONDS = 0.5;
    /** Shortest ride a surfer ends by itself, in seconds. */
    static final double RIDE_LEAST = 5.0;
    /** What the skill adds to it, in seconds. */
    static final double RIDE_SKILL = 14.0;
    /** Time from a turn to the next one of who learns, in seconds. */
    static final double RIDE_TURN_SLOW = 3.6;
    /** Time from a turn to the next one of who masters, in seconds. */
    static final double RIDE_TURN_FAST = 2.3;
    /** Way up and down the face of the turns of who learns, from 0 to a half. */
    static final double RIDE_TURN_SMALL = 0.08;
    /** Way up and down the face of the turns of who masters. */
    static final double RIDE_TURN_LARGE = 0.45;
    /** Time in which it goes from its place on the water to its line, in seconds. */
    static final double RIDE_START = 0.6;
    /** Time in which it leaves the wave over the lip, in seconds. */
    static final double RIDE_OUT = 0.6;
    /** How far over the lip it goes then, as a part of the face. */
    static final double RIDE_OVER = 0.35;
    /** Time the foam carries who goes straight, in seconds. */
    static final double RIDE_INSIDE = 1.6;
    /** Skill from which a surfer caught by the foam goes straight, without a fall. */
    static final double RIDE_STRAIGHT = 0.6;
    /** Time of a fall, in seconds. */
    static final double FALL_SECONDS = 1.6;
    /** Speed at which the foam carries who fell, in meters per second. */
    static final double FALL_SPEED = 4.0;

    /** Lead over which the first surfer on its feet keeps the wave, whoever is deeper, in seconds. */
    static final double PRIORITY_SECONDS = 1.0;
    /** Farthest a surfer that waits ahead of the player drops in on it, in meters. */
    static final double DROP_WAY = 42.0;
    /** Chance on a wave that who learns does not see the player, far from it. */
    static final double DROP_BLIND = 0.35;
    /** Part of it left for a surfer beside the player. */
    static final double DROP_BESIDE = 0.4;
    /** Chance on a wave that the hottest temper does not care. */
    static final double DROP_RUDE = 0.4;
    /** Shortest time from a wave stolen from the player to the next one, but for a revenge, in seconds. */
    static final double DROP_REST = 45.0;
    /** Chance over the one with the player that a surfer drops in on another one. */
    static final double DROP_OTHERS = 0.6;

    /** Way ahead of a surfer in which another one takes the room of its turns, in meters. */
    static final double CUT_WAY = 24.0;
    /** Way under which the one behind cannot go faster than the one ahead, in meters. */
    static final double CUT_HOLD = 14.0;
    /** Speed left to come nearer for a meter over that way, per second. */
    static final double CUT_CLOSER = 1.2;
    /** Way under which both boards may touch, in meters. */
    static final double CUT_HIT = 8.0;
    /** Farthest a surfer behind the player minds its wave stolen, in meters. */
    static final double ROB_WAY = 34.0;
    /** Time in which the surfer whose wave was stolen gives up, in seconds. */
    static final double ROB_SECONDS = 0.9;
    /** Chance that it falls then. */
    static final double ROB_FALL = 0.35;
    /** Time the player that stole a wave has no room for a manoeuvre, in seconds. */
    static final double ROB_SHAME = 2.0;
    /** Farthest from the player a surfer swears at it for an old grudge, in meters. */
    static final double SWEAR_WAY = 55.0;
    /** Time from such a word to the next one, in seconds. */
    static final double SWEAR_REST = 25.0;
    /** Chance that a surfer without any grudge thanks for a wave. */
    static final double THANKS = 0.35;

    /**
     * Private constructor.
     */
    private OthersTuning()
    {
        throw new UnsupportedOperationException();
    }
}
