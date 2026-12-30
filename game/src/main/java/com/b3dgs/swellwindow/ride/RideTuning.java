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
package com.b3dgs.swellwindow.ride;

import java.util.List;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the lineup, of the take-off and of the ride, beside those of {@link Tuning}. The
 * design states none of them: all are added by the ride run, {@code PROPOSED}.
 */
public final class RideTuning
{
    /** Longest time before a wave reaches the surfer from which it is read, in seconds (REQ-14). */
    public static final double LINEUP_SECONDS = 40.0;
    /** Way on both sides of the middle of a shoal where the peak of a wave is looked for, in meters (REQ-14). */
    public static final double LINEUP_SHOAL = 56.0;
    /** Way from the peak to the right place, toward the side the wave opens to, in meters (REQ-14). */
    public static final double LINEUP_SHOULDER = 10.0;
    /** Time left before the wave breaks where a well placed surfer meets it, in seconds (REQ-14). */
    public static final double LINEUP_EARLY = 1.5;
    /**
     * Way a surfer paddles toward the shore before the wave lifts it, in meters: the right place to wait is that much
     * farther out (REQ-14).
     */
    public static final double LINEUP_RUN = 12.0;
    /** Way along the crest from the right place at which the alignment is lost, in meters (REQ-14). */
    public static final double LINEUP_ALONG = 25.0;
    /** Way across the shore from the right place at which the alignment is lost, in meters (REQ-14). */
    public static final double LINEUP_ACROSS = 18.0;
    /** Longest time before a wave reaches the surfer from which it can paddle for it, in seconds (REQ-14). */
    public static final double TAKEOFF_LOOK_SECONDS = 7.0;
    /**
     * Shortest time before a wave reaches the surfer from which it can paddle for it, in seconds: later there is no
     * time to gather any speed, and the press is one of the sprint (REQ-14).
     */
    public static final double TAKEOFF_LEAST_SECONDS = 1.0;
    /** Paddling speed for a wave without any press, over the speed of the wave (REQ-14). */
    public static final double TAKEOFF_PADDLE_SLOW = 0.25;
    /** Paddling speed for a wave at the full rate of the sprint, over the speed of the wave (REQ-14, REQ-16). */
    public static final double TAKEOFF_PADDLE_FAST = 0.62;
    /** Part of the paddling factor of the board that counts when paddling for a wave, from 0 to 1 (REQ-14). */
    public static final double TAKEOFF_PADDLE_BOARD = 0.7;
    /**
     * How much flatter a wave lifts a board that paddles twice as fast as a shortboard, and how much slower it can go
     * for it, over the speed of the wave: a longer board glides sooner (REQ-11, REQ-14; feel run, PROPOSED).
     */
    public static final double TAKEOFF_GLIDE = 0.4;
    /**
     * Difficulty such a board takes from a take-off, from 0 to 1 (REQ-11, REQ-14, REQ-16; feel run, PROPOSED).
     */
    public static final double TAKEOFF_GLIDE_EASE = 0.4;
    /** Largest paddling speed for a wave over its own speed: it always catches up (REQ-14). */
    public static final double TAKEOFF_PADDLE_MAX = 0.9;
    /** Part of the paddling speed for a wave that a full fatigue takes, from 0 to 1 (REQ-14, REQ-17). */
    public static final double TAKEOFF_TIRED = 0.2;
    /** Time in which the paddling for a wave gathers its speed, in seconds (REQ-14). */
    public static final double TAKEOFF_GATHER_SECONDS = 0.8;
    /** Speed alongshore of a full move while paddling for a wave, in meters per second (REQ-14). */
    public static final double TAKEOFF_SIDE = 1.5;
    /** Steepness of the wave under which it passes under the surfer, from 0 to 1 where it breaks (REQ-14). */
    public static final double TAKEOFF_STEEP_MIN = 0.72;
    /** Paddling speed a wave barely steep enough asks, over its own speed (REQ-14). */
    public static final double TAKEOFF_SPEED_FLAT = 0.52;
    /** Paddling speed a wave about to break asks, over its own speed (REQ-14). */
    public static final double TAKEOFF_SPEED_STEEP = 0.4;
    /** Time left before the wave breaks under which a missed take-off is a fall, in seconds (REQ-14). */
    public static final double TAKEOFF_LATE_SECONDS = 1.5;
    /** Time left before the wave breaks under which no take-off is in time: too far inside, in seconds (REQ-14). */
    public static final double TAKEOFF_INSIDE_SECONDS = 0.25;
    /**
     * Time left before the wave breaks from which the place of a take-off is worth nothing for the first speed, in
     * seconds (REQ-14).
     */
    public static final double TAKEOFF_POCKET_SECONDS = 4.0;
    /**
     * Part of the gauge of the take-off before which a press does nothing, from 0 to 1: a tap too many of the paddle
     * with the wrong key does not lose the wave (REQ-14, REQ-16; polish run, PROPOSED).
     */
    public static final double TAKEOFF_PRESS_FROM = 0.25;
    /** Part of the press, against the place, in the first speed of a ride, from 0 to 1 (REQ-14). */
    public static final double TAKEOFF_PRESS_PART = 0.6;
    /** Difficulty of a take-off without any wave, from 0 to 1 (REQ-14, REQ-16). */
    public static final double TAKEOFF_DIFFICULTY = 0.1;
    /** Difficulty a wave about to break adds to a take-off, from 0 to 1 (REQ-14, REQ-16). */
    public static final double TAKEOFF_DIFFICULTY_STEEP = 0.15;
    /** Height of the wave of the full difficulty, in meters (REQ-16). */
    public static final double RIDE_HEIGHT_FULL = 3.0;
    /** Difficulty the full height adds to an action on a wave, from 0 to 1 (REQ-16). */
    public static final double RIDE_DIFFICULTY_HEIGHT = 0.5;
    /** Difficulty the worst wind adds to an action on a wave, from 0 to 1 (REQ-16). */
    public static final double RIDE_DIFFICULTY_WIND = 0.25;
    /** Difficulty a board that does not suit the wave at all adds to an action, from 0 to 1 (REQ-16). */
    public static final double RIDE_DIFFICULTY_BOARD = 0.2;
    /** Difficulty a full fatigue adds to an action on a wave, from 0 to 1 (REQ-16). */
    public static final double RIDE_DIFFICULTY_FATIGUE = 0.2;
    /**
     * Difficulty a board without fins adds to an action on a wave of 3 meters, from 0 to 1 (REQ-11, REQ-16; gear run,
     * PROPOSED). It goes down with the height, and fins that hold better than three take from it.
     */
    public static final double RIDE_DIFFICULTY_HOLD = 0.5;
    /**
     * Width of the window of the take-off and of the manoeuvres without wax, over the one of feet that grip, from 0 to
     * 1 (REQ-11, REQ-16; gear run, then polish run, PROPOSED): hard, but possible to aim at.
     */
    public static final double RIDE_GRIP_WINDOW = 0.35;
    /** How fast a board without fins slips down the face, in faces per second (REQ-11, REQ-15; gear run, PROPOSED). */
    public static final double RIDE_SLIP = 0.3;
    /** Hold under which the board slips, 1 for three fins (REQ-11, REQ-15; gear run, PROPOSED). */
    public static final double RIDE_SLIP_HOLD = 0.5;
    /** Difficulty the best skill takes from an action on a wave, from 0 to 1 (REQ-16). */
    public static final double RIDE_DIFFICULTY_LEVEL = 0.3;
    /** Difference from the best height at which a board does not suit the wave at all, in meters (REQ-11, REQ-15). */
    public static final double RIDE_BOARD_SPAN = 2.0;
    /** Part of the shape of a shoal that peels toward the side without channel, from 0 to 1 (REQ-08). */
    public static final double RIDE_PEEL_BACK = 0.3;
    /** Shortest foam of a wave held up by its peel, in seconds, before the place where it ends (REQ-08). */
    public static final double RIDE_PEEL_FOAM_SECONDS = 2.5;
    /** Depth of the water over the breaking depth in which a wave held up by its peel breaks anyway (REQ-08). */
    public static final double RIDE_PEEL_DEPTH = 0.35;
    /**
     * Way across the shore from the bottom of the face to the lip of a wave of 1 meter, in meters, larger than true
     * for the view (REQ-15).
     */
    public static final double RIDE_FACE_LENGTH = 4.0;
    /** Longest way across the shore from the bottom of the face to the lip, in meters (REQ-15). */
    public static final double RIDE_FACE_LENGTH_MAX = 9.0;
    /** Time left before the wave breaks from which its shoulder is the flattest, in seconds (REQ-15). */
    public static final double RIDE_SHOULDER_SECONDS = 5.0;
    /** Steepness of the flattest shoulder over the one of the pocket, from 0 to 1 (REQ-15). */
    public static final double RIDE_SHOULDER_STEEP = 0.35;
    /** Surf similarity number from which a face is hollow (REQ-08, REQ-15). */
    public static final double RIDE_HOLLOW_MIN = 0.4;
    /** Surf similarity number from which a face is as hollow as can be (REQ-08, REQ-15). */
    public static final double RIDE_HOLLOW_FULL = 1.0;
    /** Height of the wave on which a surfer holds {@link Tuning#SURFER_SPEED} in the pocket, in meters (REQ-15). */
    public static final double RIDE_SPEED_HEIGHT = 1.5;
    /** Largest speed along a wave, in meters per second (REQ-15). */
    public static final double RIDE_SPEED_MAX = 16.0;
    /** Speed of the worst rider over the one held in the pocket (REQ-15). */
    public static final double RIDE_SPEED_BEGINNER = 0.9;
    /** Speed of the best rider over the one held in the pocket (REQ-15). */
    public static final double RIDE_SPEED_EXPERT = 1.15;
    /** Speed on the face the wind spoils the most over the one on a clean face (REQ-15). */
    public static final double RIDE_SPEED_WIND = 0.8;
    /** Speed the wave gives at the bottom of the face over the one from its middle on (REQ-15). */
    public static final double RIDE_SPEED_BOTTOM = 0.7;
    /** Time in which the wave gives its speed to the surfer, in seconds (REQ-15). */
    public static final double RIDE_SPEED_SECONDS = 1.5;
    /** First speed of the worst take-off over the one held in the pocket (REQ-14, REQ-15). */
    public static final double RIDE_START_POOR = 0.45;
    /** First speed of the best take-off over the one held in the pocket (REQ-14, REQ-15). */
    public static final double RIDE_START_BEST = 0.95;
    /** Height on the face after the worst take-off, from 0 at the bottom to 1 at the lip (REQ-14, REQ-15). */
    public static final double RIDE_START_LOW = 0.2;
    /** Height on the face after the best take-off, from 0 at the bottom to 1 at the lip (REQ-14, REQ-15). */
    public static final double RIDE_START_HIGH = 0.6;
    /** Time from the place of the take-off to the one on the face, in seconds (REQ-14, REQ-15). */
    public static final double RIDE_START_SECONDS = 1.2;
    /**
     * Part of the speed that goes along the wave at the take-off (REQ-15): the surfer goes down with the wave first,
     * then turns along it.
     */
    public static final double RIDE_TRIM = 0.35;
    /** Fastest change of the part of the speed that goes along the wave on a shortboard, per second (REQ-15). */
    public static final double RIDE_TURN = 1.4;
    /** Part of the face a full move climbs or goes down in a second on a shortboard, once it has its speed (REQ-15). */
    public static final double RIDE_CLIMB = 0.9;
    /**
     * Time in which a shortboard takes the speed of a move, up, down or along the wave, in seconds (REQ-15): a board
     * that turns half as fast takes twice as long.
     */
    public static final double RIDE_EASE = 0.2;
    /** Time in which a push of the pumping, or a press missed, changes the speed, in seconds (REQ-15). */
    public static final double RIDE_PUSH_SECONDS = 0.2;
    /** Time in the foam from which it takes the surfer, in seconds (REQ-15). */
    public static final double RIDE_FOAM_SECONDS = 0.4;
    /** Width of the foam that comes at once ahead of a surfer from which the wave closes out, in meters (REQ-15). */
    public static final double RIDE_CLOSE_WIDTH = 8.0;
    /** Way ahead along the crest looked at for a section that closes, in meters (REQ-15). */
    public static final double RIDE_AHEAD = 24.0;
    /** Time left before a section ahead breaks under which it closes, in seconds (REQ-15). */
    public static final double RIDE_AHEAD_SECONDS = 1.0;
    /**
     * Steepness under which the wave leaves the surfer behind on a shortboard, from 0 to 1 (REQ-15): a longer board
     * glides on a flatter one, by its {@link #TAKEOFF_GLIDE}.
     */
    public static final double RIDE_FLAT = 0.5;
    /** Time on a face too flat from which the wave leaves the surfer behind, in seconds (REQ-15). */
    public static final double RIDE_FLAT_SECONDS = 0.8;
    /** Speed under which the wave leaves the surfer behind, in meters per second (REQ-15). */
    public static final double RIDE_SLOW = 2.0;
    /** Steepness of the pocket under which the wave fades: it finds deep water again, from 0 to 1 (REQ-15). */
    public static final double RIDE_FADED = 0.55;
    /** Depth of the water under which the wave ends on the shore, in meters (REQ-15). */
    public static final double RIDE_WATER_MIN = 0.5;
    /**
     * Time a move over the lip is held to leave the wave, in seconds (REQ-15). The move that climbed to the lip has to
     * be let go first: on it alone the surfer stays at the lip.
     */
    public static final double RIDE_LEAVE_SECONDS = 0.35;
    /** Time left before the wave breaks from which the surfer can leave it over the shoulder, in seconds (REQ-15). */
    public static final double RIDE_LEAVE_SHOULDER = 0.8;
    /** Energy of a second of ride, in points (REQ-15, REQ-17). */
    public static final double RIDE_ENERGY = 0.5;
    /** Effort of a second on a wave, that warms the surfer, 1 for the paddling (REQ-13, REQ-15). */
    public static final double RIDE_EFFORT = 1.2;
    /** Energy of a wave that closes out over the one of a fall in its foam (REQ-15, REQ-17). */
    public static final double RIDE_ENERGY_CLOSED = 0.5;
    /** Time from the end of a manoeuvre, or of its gauge, to the next offer, in seconds (REQ-15). */
    public static final double MANOEUVRE_REST_SECONDS = 2.0;
    /** Way from the window of the gauge from which a press is a fall, as a part of the gauge (REQ-15, REQ-16). */
    public static final double MANOEUVRE_MISS = 0.25;
    /** Speed left after a press just out of the window (REQ-15). */
    public static final double MANOEUVRE_MISS_SPEED = 0.7;
    /** Speed left after the worst manoeuvre done over the one its manoeuvre leaves (REQ-15). */
    public static final double MANOEUVRE_POOR_SPEED = 0.85;
    /** Energy of a manoeuvre, in points (REQ-15, REQ-17). */
    public static final double MANOEUVRE_ENERGY = 1.0;
    /**
     * Burst of each manoeuvre, in points of the tank of 20, in the order of {@link Manoeuvre} (REQ-15, REQ-17; owner
     * for the rule, added by the sea run of 2026-12-25, PROPOSED): the sharper the turn, the more, and a tube asks to
     * hold more than to push.
     */
    public static final List<Double> MANOEUVRE_BURSTS = List.of(4.0, 7.0, 7.0, 8.0, 8.0, 5.0, 12.0);
    /**
     * Part of the width and of the speed gathered left to a manoeuvre done without any burst, over the one with all it
     * costs, from 0 to 1 (REQ-15, REQ-17; added by the sea run, PROPOSED).
     */
    public static final double MANOEUVRE_WEAK = 0.4;
    /**
     * Speed left after a manoeuvre done without any burst over the one with all it costs (REQ-15, REQ-17; added by the
     * sea run, PROPOSED). Over {@link #MANOEUVRE_MISS_SPEED}: better than a press out of the window.
     */
    public static final double MANOEUVRE_WEAK_SPEED = 0.8;
    /** Height on the face up to which a bottom turn is offered (REQ-15). */
    public static final double MANOEUVRE_LOW = 0.25;
    /** Height on the face from which a snap is offered (REQ-15). */
    public static final double MANOEUVRE_HIGH = 0.75;
    /** Height on the face from which an aerial is offered (REQ-15). */
    public static final double MANOEUVRE_LIP = 0.9;
    /** Time left before the wave breaks in the pocket, where the tube is, in seconds (REQ-15). */
    public static final double MANOEUVRE_POCKET = 1.0;
    /** Time left before the wave breaks from which a cutback is offered, in seconds (REQ-15). */
    public static final double MANOEUVRE_SHOULDER = 2.0;
    /** Steepness from which a snap or an aerial is offered (REQ-15). */
    public static final double MANOEUVRE_STEEP = 0.8;
    /** How hollow a face has to be for a tube, from 0 to 1 (REQ-15). */
    public static final double MANOEUVRE_HOLLOW = 0.5;
    /** Lowest wave with a tube, in meters (REQ-15). */
    public static final double MANOEUVRE_TUBE_HEIGHT = 1.0;
    /** Speed a manoeuvre asks over the one held in the pocket (REQ-15). */
    public static final double MANOEUVRE_SPEED = 0.55;
    /** Speed a carve or an aerial asks over the one held in the pocket (REQ-15). */
    public static final double MANOEUVRE_SPEED_FAST = 0.8;
    /** Technical level from which each manoeuvre is offered, in the order of {@link Manoeuvre} (REQ-15). */
    public static final List<Double> MANOEUVRE_LEVELS = List.of(0.0, 0.0, 0.05, 0.1, 0.2, 0.3, 0.5);
    /**
     * Difficulty of each manoeuvre without any wave, from 0 to 1, in the order of {@link Manoeuvre} (REQ-15, REQ-16).
     */
    public static final List<Double> MANOEUVRE_DIFFICULTIES = List.of(0.05, 0.15, 0.2, 0.25, 0.35, 0.45, 0.6);
    /**
     * Shortest time of each manoeuvre, in seconds, in the order of {@link Manoeuvre} (REQ-15): long enough to be seen
     * (feel run, PROPOSED). The way it goes makes it longer, as {@link #MANOEUVRE_CLIMB} says.
     */
    public static final List<Double> MANOEUVRE_SECONDS = List.of(1.5, 2.8, 1.7, 1.4, 2.1, 4.0, 1.7);
    /**
     * Fastest way up or down the face in a manoeuvre with a shortboard, in faces per second, in the order of
     * {@link Manoeuvre} (REQ-15, PROPOSED): the flight of an aerial is the one of a fall.
     */
    public static final List<Double> MANOEUVRE_CLIMB = List.of(1.6, 2.1, 1.2, 1.5, 1.7, 0.6, 3.0);
    /**
     * Fastest change of the part of the speed that goes along the wave in a manoeuvre with a shortboard, per second
     * (REQ-15, PROPOSED).
     */
    public static final double MANOEUVRE_TURN = 5.0;
    /** Part of these two speeds that a board that does not turn at all keeps, from 0 to 1 (REQ-15, PROPOSED). */
    public static final double MANOEUVRE_HEAVY = 0.5;
    /**
     * Difficulty a board that does not turn at all adds to a manoeuvre, from 0 to 1, against a shortboard (REQ-11,
     * REQ-16; feel run, PROPOSED).
     */
    public static final double MANOEUVRE_DIFFICULTY_TURN = 0.35;
    /** Speed left by the best of each manoeuvre over the one before it, in the order of {@link Manoeuvre} (REQ-15). */
    public static final List<Double> MANOEUVRE_SPEEDS = List.of(1.15, 0.95, 1.0, 0.9, 0.95, 1.1, 0.85);
    /**
     * Parts done of each manoeuvre where its line is known, from 0 to 1, in the order of {@link Manoeuvre} (REQ-15;
     * feel run, PROPOSED). Before the first one the line comes from the one of the surfer.
     */
    public static final List<List<Double>> MANOEUVRE_PARTS = List.of(List.of(0.4, 0.75, 1.0),
                                                                    List.of(0.1, 0.22, 0.42, 0.62, 1.0),
                                                                    List.of(0.35, 0.65, 1.0),
                                                                    List.of(0.3, 0.5, 1.0),
                                                                    List.of(0.3, 0.7, 1.0),
                                                                    List.of(0.35, 0.75, 1.0),
                                                                    List.of(0.25, 0.55, 1.0));
    /**
     * Heights at {@link #MANOEUVRE_PARTS}: 0 at the bottom of the face, under 0 on the flat water before it, 1 at the
     * lip, over 1 in the air (REQ-15; feel run, PROPOSED).
     */
    public static final List<List<Double>> MANOEUVRE_HEIGHTS = List.of(List.of(-0.3, 0.55, 0.85),
                                                                      List.of(0.95, 0.7, 0.05, 0.6, 0.45),
                                                                      List.of(0.95, 0.5, 0.1),
                                                                      List.of(1.1, 1.0, 0.1),
                                                                      List.of(1.15, 1.15, 0.1),
                                                                      List.of(0.3, 0.55, 0.4),
                                                                      List.of(1.0, 1.9, 0.15));
    /**
     * Parts of the speed that go along the wave at {@link #MANOEUVRE_PARTS}, negative back toward the foam (REQ-15;
     * feel run, PROPOSED). Only a turn goes backward on a wave, and the cutback goes back the most.
     */
    public static final List<List<Double>> MANOEUVRE_HEADINGS = List.of(List.of(0.5, 0.7, 0.95),
                                                                       List.of(0.2, -1.0, -1.0, 0.5, 1.0),
                                                                       List.of(0.6, -0.5, 0.95),
                                                                       List.of(0.5, -0.8, 0.95),
                                                                       List.of(1.0, 1.0, 1.0),
                                                                       List.of(0.75, 0.95, 1.0),
                                                                       List.of(0.9, 0.8, 1.0));
    /**
     * Speed each manoeuvre gathers over the one held in the pocket, in the order of {@link Manoeuvre}: the drop of a
     * turn gives it, the most in a cutback (REQ-15; feel run, PROPOSED).
     */
    public static final List<Double> MANOEUVRE_DRIVES = List.of(1.0, 1.25, 1.0, 1.0, 0.95, 0.9, 1.0);
    /** Part of a manoeuvre in which it gathers that speed, from 0 to 1 (REQ-15; feel run, PROPOSED). */
    public static final double MANOEUVRE_DRIVE_PART = 0.3;
    /**
     * Part of the width of a manoeuvre that a board that does not turn at all keeps, from 0 to 1, against the one of a
     * shortboard (REQ-11, REQ-15; feel run, PROPOSED).
     */
    public static final double MANOEUVRE_STIFF = 0.4;
    /**
     * Shortest time before the wave breaks a turn back leaves, in seconds: the surfer turns on the edge of the foam,
     * too shortly to be taken (REQ-15; feel run, PROPOSED). Over the opposite of {@link #RIDE_FOAM_SECONDS}.
     */
    public static final double MANOEUVRE_CLOSE = -0.05;
    /** The same time at its end, in seconds (REQ-15; feel run, PROPOSED). */
    public static final double MANOEUVRE_LEFT = 0.5;
    /**
     * Height of the foam where the surfer is up to which it can be ridden, in meters: the one of a larger wave is taken
     * nearer to the shore, once it has lost some (REQ-14; feel run, PROPOSED).
     */
    public static final double FOAM_HEIGHT_MAX = 1.2;
    /** Shortest time a foam worth a paddle can be ridden from the surfer, in seconds (REQ-14; feel run, PROPOSED). */
    public static final double FOAM_LASTING = 4.0;
    /** Difficulty to stand up in the foam without any height, from 0 to 1 (REQ-14, REQ-16; feel run, PROPOSED). */
    public static final double FOAM_DIFFICULTY = 0.05;
    /**
     * Paddling speed the foam asks, over its own speed (REQ-14; feel run, PROPOSED): it pushes more than a wave, so a
     * few presses are enough.
     */
    public static final double FOAM_SPEED = 0.34;
    /**
     * Largest paddling speed before the foam, over its own speed (REQ-14; feel run, PROPOSED): strokes hold less in
     * broken water, and the foam comes soon.
     */
    public static final double FOAM_PACE = 0.42;
    /** Time before the foam comes at which the player is told to paddle, in seconds (REQ-14; feel run, PROPOSED). */
    public static final double FOAM_CALL_SECONDS = 2.5;
    /** Time the player is told that a foam is too big, in seconds (REQ-14; feel run, PROPOSED). */
    public static final double FOAM_REFUSED_SECONDS = 2.0;
    /**
     * Speed alongshore of a full move in the foam with a shortboard, in meters per second (REQ-15; feel run, PROPOSED).
     */
    public static final double FOAM_SIDE = 3.0;
    /** Time in which the board takes that speed, in seconds (REQ-15; feel run, PROPOSED). */
    public static final double FOAM_SIDE_SECONDS = 0.5;
    /** Way of the surfer before the front of the foam, in meters (REQ-15; feel run, PROPOSED). */
    public static final double FOAM_AHEAD = 1.0;
    /** Height on the face of a surfer in the foam: at its foot (REQ-15; feel run, PROPOSED). */
    public static final double FOAM_LOW = 0.08;
    /** Time out of the foam from which its ride ends, in seconds (REQ-15; feel run, PROPOSED). */
    public static final double FOAM_LOST_SECONDS = 0.3;
    /** Speed alongshore of a ride from which the view looks ahead as far as it does, in meters per second (REQ-15). */
    public static final double VIEW_RIDE_SPEED = 7.0;
    /** Time afloat without a move from which the surfer sits on the board in the lineup, in seconds (REQ-14). */
    public static final double VIEW_SIT_SECONDS = 0.6;
    /** Shortest time of a stance on a wave, so that it does not flicker, in seconds (REQ-15). */
    public static final double VIEW_STANCE_SECONDS = 0.18;
    /** Climb on the face, up or down, from which the surfer leans, as a part of the face per second (REQ-15). */
    public static final double VIEW_LEAN_CLIMB = 0.25;
    /** Time from a spray of a turn that lasts to the next one, in seconds (REQ-15). */
    public static final double VIEW_SPRAY_SECONDS = 0.28;
    /** Height of the waves whose place is shown over the one of the slot: smaller ones are let go (REQ-14). */
    public static final double LINEUP_WORTH = 0.7;
    /**
     * The same for a wave that opens, when the next one worth it closes out: a little smaller, it is still the one to
     * wait for (REQ-14; polish run, PROPOSED).
     */
    public static final double LINEUP_WORTH_OPEN = 0.5;
    /** Way inside of the break up to which the mark of the lineup leads the surfer out, in meters (REQ-14). */
    public static final double LINEUP_GUIDE = 45.0;
    /** Time from a look at the waves of the lineup to the next one, in seconds (REQ-14). */
    public static final double LINEUP_LOOK_SECONDS = 0.1;
    /** Time in which the mark of the lineup goes to a new place, and fades, in seconds (REQ-14). */
    public static final double LINEUP_MARK_SECONDS = 0.35;
    /** Opacity of the mark of the lineup up to which it is not drawn, from 0 to 1 (REQ-14). */
    public static final double LINEUP_MARK_SEEN = 0.03;
    /** Opacity of the marks of the other peaks, from 0 to 1 (REQ-14; asked by the owner on 2026-12-25, PROPOSED). */
    public static final double LINEUP_OTHER = 0.6;
    /**
     * Alignment under which the mark of the lineup comes back to a surfer that was there, from 0 to 1 (REQ-14; changed
     * by the review run, PROPOSED). Under {@link #LINEUP_THERE}, so that it does not blink.
     */
    public static final double LINEUP_NEAR = 0.6;
    /** Alignment from which the mark of the lineup is gone: the surfer is there (REQ-14). */
    public static final double LINEUP_THERE = 0.8;
    /** Time before the best moment to paddle from which the player is told to, in seconds (REQ-14). */
    public static final double LINEUP_CALL_SECONDS = 0.1;
    /** Time before the best moment to paddle from which the hint of the wave that comes shows, in seconds (REQ-14). */
    public static final double LINEUP_HINT_SECONDS = 4.0;
    /**
     * Longest ride closed out after which the player is told to let such waves go, in seconds (REQ-14; polish run,
     * PROPOSED).
     */
    public static final double HUD_CLOSED_SECONDS = 4.0;
    /** Time the summary of a ride stays, in seconds (REQ-15). */
    public static final double HUD_RIDE_SECONDS = 6.0;

    /**
     * Private constructor.
     */
    private RideTuning()
    {
        throw new UnsupportedOperationException();
    }
}
