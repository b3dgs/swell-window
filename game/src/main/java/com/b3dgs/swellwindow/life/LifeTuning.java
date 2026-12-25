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

import java.util.List;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the life of the beach (REQ-12), beside those of {@link Tuning}, whose file is full. The design states
 * none of them: all are added by the life run, {@code PROPOSED}.
 */
public final class LifeTuning
{
    /** Days of waves that leave wood and seaweed (REQ-12; added by the life run, PROPOSED). */
    public static final int STORM_DAYS = 3;
    /** Part of the run-up where the line of seaweed lies (REQ-12; added by the life run, PROPOSED). */
    public static final double WRACK_PART = 0.9;
    /** Part of the beach with that line after calm days (REQ-12; added by the life run, PROPOSED). */
    public static final double WRACK_CALM = 0.35;
    /** Part of the beach with that line after a storm (REQ-12; added by the life run, PROPOSED). */
    public static final double WRACK_STORM = 0.8;
    /** Distance of the things from the dune, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double DUNE_GAP = 6.0;
    /** Clumps of seaweed after calm days (REQ-12; added by the life run, PROPOSED). */
    public static final int WEED_CALM = 14;
    /** Clumps of seaweed after a storm (REQ-12; added by the life run, PROPOSED). */
    public static final int WEED_STORM = 40;
    /** Distance of the clumps down from the line, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double WEED_REACH = 40.0;
    /** Pieces of wood after calm days (REQ-12; added by the life run, PROPOSED). */
    public static final int WOOD_CALM = 16;
    /** Pieces of wood after a storm (REQ-12; added by the life run, PROPOSED). */
    public static final int WOOD_STORM = 42;
    /** Share of each size of wood, from the smallest (REQ-12; added by the life run, PROPOSED). */
    public static final List<Double> WOOD_SHARES = List.of(0.26, 0.22, 0.2, 0.12, 0.1, 0.06, 0.04);
    /** Distance from the water of a washed thing, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double WASH = 4.0;
    /**
     * Way on both sides of the start of a session that nothing the sea left lies on, in meters: the surfer has to be
     * seen there (REQ-12; added by the polish run, PROPOSED).
     */
    public static final double START_CLEAR = 12.0;
    /** Chance of gulls in a slot, from 0 to 1 (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_CHANCE = 0.5;
    /** Most groups of gulls on the beach (REQ-12; added by the life run, PROPOSED). */
    public static final int GULL_GROUPS = 3;
    /** Fewest gulls in a group (REQ-12; added by the life run, PROPOSED). */
    public static final int GULL_MIN = 2;
    /** Most gulls in a group (REQ-12; added by the life run, PROPOSED). */
    public static final int GULL_MAX = 6;
    /** Distance between two groups, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_APART = 600.0;
    /** Least distance from the start to a group, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_NEAR = 110.0;
    /** Largest distance from the start to one, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_FAR = 240.0;
    /** Distance between two gulls, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_ROOM = 14.0;
    /** Least distance of a gull to the water, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_EDGE_MIN = 9.0;
    /** Largest distance of a gull to the water, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_EDGE_MAX = 24.0;
    /** Speed of a gull on the sand, in meters per second (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_WALK = 5.0;
    /** Distance of the player that scares gulls, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_FLEE = 45.0;
    /** Longest time before a scared gull flies, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_DELAY = 0.5;
    /** Chance that gulls that fly leave, from 0 to 1 (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_LEAVE = 0.35;
    /** Least distance to where gulls land, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_AWAY_MIN = 180.0;
    /** Largest distance to where gulls land, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_AWAY_MAX = 340.0;
    /** Speed of a gull in the air, in meters per second (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_SPEED = 55.0;
    /** Speed of a gull that lands, in meters per second (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_LANDING = 14.0;
    /** Climb of a gull, in times its lowest shadow a second (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_CLIMB = 1.4;
    /** Height of a gull, in times its lowest shadow (REQ-12; added by the life run, PROPOSED). */
    public static final double GULL_HIGH = 4.0;
    /** Chance of birds over the sea in a slot, from 0 to 1 (REQ-12; added by the life run, PROPOSED). */
    public static final double BIRD_CHANCE = 0.5;
    /** Most birds in a group over the sea (REQ-12; added by the life run, PROPOSED). */
    public static final int BIRD_MAX = 5;
    /** Chance that such a bird is alone, from 0 to 1 (REQ-12; added by the life run, PROPOSED). */
    public static final double BIRD_ALONE = 0.4;
    /** Speed of such a bird, in meters per second (REQ-12; added by the life run, PROPOSED). */
    public static final double BIRD_SPEED = 32.0;
    /** Largest turn of such a bird, in degrees per second (REQ-12; added by the life run, PROPOSED). */
    public static final double BIRD_TURN = 2.0;
    /** Shortest time between two passages, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double BIRD_PAUSE_MIN = 10.0;
    /** Longest time between two passages, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double BIRD_PAUSE_MAX = 40.0;
    /** Chance of dolphins in a slot, from 0 to 1 (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_CHANCE = 0.2;
    /** Most dolphins in a pod (REQ-12; added by the life run, PROPOSED). */
    public static final int DOLPHIN_MAX = 3;
    /** Distance of dolphins beyond the break, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_GAP = 20.0;
    /** Closest place of the dolphins to the shoreline, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_NEAR = 170.0;
    /** Farthest place where dolphins are seen, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_FAR = 238.0;
    /** Least distance from the player to one, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_AWAY = 60.0;
    /** Speed of a dolphin, in meters per second (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_SPEED = 12.0;
    /** Longest time before the first pod, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_FIRST = 60.0;
    /** Shortest time between two pods, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_PAUSE_MIN = 90.0;
    /** Longest time between two pods, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double DOLPHIN_PAUSE_MAX = 240.0;
    /** Shortest time between two cries of gulls, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double CRY_MIN = 5.0;
    /** Longest time between two cries of gulls, in seconds (REQ-12; added by the life run, PROPOSED). */
    public static final double CRY_MAX = 18.0;
    /** Distance at which a dolphin is heard, in meters (REQ-12; added by the life run, PROPOSED). */
    public static final double SPLASH_NEAR = 200.0;
    /**
     * Volume of the cries of gulls, from 0 to 1 (REQ-12; added by the life run, PROPOSED). It was 0.3 as long as the
     * three cries were nearly the same.
     */
    public static final double SOUND_CRIES = 0.45;
    /** Volume of the wings of gulls, from 0 to 1 (REQ-12; added by the life run, PROPOSED). */
    public static final double SOUND_FLIGHT = 0.4;
    /** Volume of the splash of a dolphin, from 0 to 1 (REQ-12; added by the life run, PROPOSED). */
    public static final double SOUND_SPLASH = 0.5;

    /**
     * Private constructor.
     */
    private LifeTuning()
    {
        throw new UnsupportedOperationException();
    }
}
