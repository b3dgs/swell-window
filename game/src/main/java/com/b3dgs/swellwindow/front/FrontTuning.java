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
package com.b3dgs.swellwindow.front;

import java.util.List;

import com.b3dgs.swellwindow.ride.RideTuning;

/**
 * The numbers of the ride seen from the front (REQ-15): the picture, how the wave of the rules is drawn in it, and the
 * times of what is shown. No rule reads them. All are {@code PROPOSED}, for the trial asked by the owner on 2026-12-22;
 * those of the shape of the wave are the ones its images were drawn for. A pixel is one of the picture, drawn
 * {@link #ZOOM} times larger.
 */
public final class FrontTuning
{
    /** Pixels of the frame in one of the picture. */
    public static final int ZOOM = 2;
    /** Width of the picture, in pixels. */
    public static final int WIDTH = 640;
    /** Height of the picture, in pixels. */
    public static final int HEIGHT = 360;
    /** Row of the horizon. */
    public static final int HORIZON = 214;
    /** Row of the trough of the wave, where its face is the highest. */
    public static final int TROUGH = 298;
    /** Column of the surfer, from the side it leaves: more of the wave is behind it, where the foam comes. */
    public static final int SURFER = 340;
    /**
     * Pixels of a meter along the wave, and of the length and the width of a board: twice the ones of a board seen from
     * above. {@code generate-ride.py} reads it to draw the boards: run it again after a change.
     */
    public static final double METER = 32.0;
    /** Height of the face of a wave without any height, in pixels. */
    public static final double WALL_BASE = 40.0;
    /** Pixels the face gains with each meter of the wave, taller than true. */
    public static final double WALL_METER = 64.0;
    /** Tallest face, in pixels: a wave of 3 meters and more. */
    public static final double WALL_MAX = 232.0;
    /** The faces a tube is drawn for, in pixels: waves of 1 to 3 meters, each half a meter. */
    public static final List<Integer> TUBE_WALLS = List.of(104, 136, 168, 200, 232);
    /** Change of the height of the face toward the one of a tube, in pixels per second. */
    public static final double WALL_SPEED = 40.0;
    /** Longest way from the surfer where the foam is looked for, in meters: out of the picture. */
    public static final double FOAM_AWAY = 24.0;
    /**
     * Way from the surfer at which the foam is drawn twice as close as it is, in pixels: true beside the surfer, it
     * stays in the picture when it is far.
     */
    public static final double FOAM_CLOSER = 900.0;
    /** Way in which a section already broken ahead raises the face, in meters. */
    public static final double FOAM_COMES = 5.0;
    /** Fastest change of the way to the foam in the picture, in meters per second: a section that breaks at once. */
    public static final double FOAM_SPEED = 20.0;
    /**
     * Speed at which the foam comes in the picture to a place about to break, in meters per second: a section that
     * breaks at once is seen to come, and is there when it breaks. Under {@link #FOAM_SPEED}, to be on time.
     */
    public static final double FOAM_RUN = 16.0;
    /**
     * Steepness of the face under the surfer from which it is drawn lower, from 0 to 1, down to {@link #END_FADED} of
     * its height at {@link RideTuning#RIDE_FLAT}, where the wave leaves the surfer behind.
     */
    public static final double FLAT_FROM = 0.8;
    /** Time in which the face goes from its whole height to nothing, in seconds. */
    public static final double FLAT_SECONDS = 0.9;
    /** Part of its height the face loses far ahead of the foam. */
    public static final double SLOPE_AHEAD = 0.62;
    /** Way ahead of the foam where the face keeps its height, in pixels. */
    public static final double SLOPE_START = 50.0;
    /** Way in which it loses it, in pixels. */
    public static final double SLOPE_WIDTH = 430.0;
    /** Part of its height the broken wave loses far behind the edge of the foam. */
    public static final double SLOPE_BEHIND = 0.36;
    /** Way in which it loses it, in pixels. */
    public static final double SLOPE_FOAM = 210.0;
    /** Rows the trough goes up on the shoulder, in pixels. */
    public static final double TROUGH_RISE = 6.0;
    /** Part of the slope ahead that a section about to close takes back, from 0 to 1. */
    public static final double CLOSING_RISE = 0.7;
    /** Time in which such a section rises, in seconds. */
    public static final double CLOSING_SECONDS = 0.4;
    /** How hollow a face is from which its lip is thrown, from 0 to 1, as {@link RideTuning#MANOEUVRE_HOLLOW}. */
    public static final double HOLLOW = 0.5;
    /** How hollow a face is under which its lip only crumbles, from 0 to 1. */
    public static final double SOFT = 0.12;
    /** Time in which the face turns from a kind to another, in seconds. */
    public static final double KIND_SECONDS = 0.6;
    /** Time the face under the surfer is of another kind from which the picture turns to it, in seconds. */
    public static final double KIND_AFTER = 0.8;
    /** Speed of the water drawn up the face, in pixels per second along it: its lines lean. */
    public static final double RISE_SPEED = 30.0;
    /** Way of the sea far away for the one of the surfer. */
    public static final double FAR_SEA = 0.05;
    /** Way of the clouds for the one of the surfer. */
    public static final double FAR_CLOUDS = 0.01;
    /** Speed of the clouds in the wind, in pixels per second for a knot along the shore. */
    public static final double CLOUD_WIND = 0.3;
    /**
     * Time of the take-off, in seconds: the last strokes, the push on the arms, then the feet. The ride goes on under
     * it, and a manoeuvre cuts it. It is the one of the frames of {@code generate-ride.py}.
     */
    public static final double POPUP_SECONDS = 1.25;
    /** Shortest time of a pose without any manoeuvre, in seconds. */
    public static final double POSE_SECONDS = 0.15;
    /** Change of the height on the face from which the surfer goes up or down, per second. */
    public static final double POSE_CLIMB = 0.15;
    /** Time the trail of the board stays, in seconds. */
    public static final double TRAIL_SECONDS = 1.2;
    /** Part done of a turn at the top from which it throws its spray, from 0 to 1. */
    public static final double SPRAY_TURN = 0.35;
    /** Part done of an aerial from which it throws its spray, from 0 to 1. */
    public static final double SPRAY_AIR = 0.2;
    /** Rows of a unit of height over the lip, in pixels. */
    public static final double AIR = 90.0;
    /** Row over which the surfer moves the whole picture down, to stay in it. */
    public static final double AIR_ROW = 60.0;
    /** Farthest the picture goes down, in pixels. */
    public static final double AIR_DOWN = 30.0;
    /** Height of the wall of foam of a wave without any height, for a ride in it, in pixels. */
    public static final double FOAM_WALL_BASE = 26.0;
    /** Pixels that wall gains with each meter of the foam. */
    public static final double FOAM_WALL_METER = 44.0;
    /** Column of the edge of the foam in a ride in it: out of the picture, that shows nothing else. */
    public static final double FOAM_WHOLE = WIDTH + 200.0;
    /** Part of its height the top of the foam loses between its lumps, from 0 to 1. */
    public static final double FOAM_LUMPS = 0.2;
    /** Width of these lumps, in pixels: they roll over smaller ones. */
    public static final double FOAM_LUMP = 46.0;
    /** Speed at which they roll, in radians per second. */
    public static final double FOAM_ROLL = 1.7;
    /** Height of a swell that does not break of a wave without any height, for a ride on it, in pixels. */
    public static final double SWELL_WALL_BASE = 34.0;
    /** Pixels it gains with each meter of the swell: lower than a face, so that the sea shows over it. */
    public static final double SWELL_WALL_METER = 26.0;
    /** Part of that height left where the swell leaves the surfer behind, from 0 to 1. */
    public static final double SWELL_WALL_WEAK = 0.6;
    /** Part of its height the crest of the swell loses in its hollows, from 0 to 1. */
    public static final double SWELL_HOLLOW = 0.16;
    /** Way in which its long hollows turn by a radian, in pixels. */
    public static final double SWELL_LONG = 130.0;
    /** Way in which its short hollows turn by a radian, in pixels. */
    public static final double SWELL_SHORT = 57.0;
    /** Speed at which these hollows go along it, in radians per second. */
    public static final double SWELL_TURN = 0.5;
    /** Speed to a side in the foam from which the surfer turns to it, in meters per second. */
    public static final double FOAM_TURN = 0.6;
    /** Rows of a unit of height under the trough, on the flat water, in pixels. */
    public static final double DEEP = 80.0;
    /** Row under which the surfer moves the whole picture up, over the gauge. */
    public static final double DEEP_ROW = 290.0;
    /**
     * Time in which a tube opens over the surfer, in seconds: the one the surfer takes to its place in it, as the first
     * of {@link RideTuning#MANOEUVRE_PARTS} says.
     */
    public static final double TUBE_SECONDS = 1.4;
    /** Time in which it closes, in seconds: no longer than {@link #END_SECONDS}. */
    public static final double TUBE_CLOSE_SECONDS = 0.8;
    /** Way of the surfer from the edge of the foam in a tube, as a part of the height of the face. */
    public static final double TUBE_PLACE = 0.41;
    /** Time the picture goes on once the ride is over, in seconds. */
    public static final double END_SECONDS = 0.9;
    /** Speed of the foam over a surfer that ends in it, in meters per second. */
    public static final double END_FOAM = 20.0;
    /** Height of the face left where it is too flat to ride, from 0 to 1. */
    public static final double END_FADED = 0.45;
    /** Rows a surfer that leaves the wave sinks behind it, in pixels. */
    public static final double END_SINK = 60.0;
    /** Time in which the mist of a change of view comes, and then goes, in seconds. */
    public static final double MIST_SECONDS = 0.15;
    /** Time in a ride from which the button of the paddle switches the view, in seconds. */
    public static final double SWITCH_SECONDS = 1.0;
    /** Way of a finger from the surfer along the wave for a full move, in pixels of the frame. */
    public static final double POINT_ALONG = 160.0;
    /** Way of a finger from the surfer up or down the face for a full move, in pixels of the frame. */
    public static final double POINT_UP = 60.0;
    /** Way of a finger from the surfer that asks nothing, in pixels of the frame. */
    public static final double POINT_REST = 12.0;

    /**
     * Private constructor.
     */
    private FrontTuning()
    {
        throw new UnsupportedOperationException();
    }
}
