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

import java.util.Optional;

import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.settings.ScreenTexts;

/**
 * What the surfer seen from the front does, by the names of the animations of its sheet.
 */
public enum FrontPose
{
    /** It takes off: it paddles, pushes on its arms, then gets to its feet. */
    POPUP,
    /** It goes along the wave. */
    TRIM,
    /** It goes down the face. */
    PUMP,
    /** It goes up the face. */
    CLIMB,
    /** It turns at the bottom. */
    BOTTOM_TURN,
    /** It turns at the top. */
    TOP_TURN,
    /** It turns back toward the foam, then again with the wave. */
    CUTBACK,
    /** It slides on the lip. */
    FLOATER,
    /** It is low under the lip. */
    TUBE,
    /** It is over the lip. */
    AIR,
    /** It falls. */
    FALL;

    /**
     * Get the pose of a manoeuvre.
     * 
     * @param manoeuvre The manoeuvre.
     * @return The pose.
     */
    public static FrontPose of(Manoeuvre manoeuvre)
    {
        return switch (manoeuvre)
        {
            case BOTTOM_TURN -> BOTTOM_TURN;
            case CUTBACK -> CUTBACK;
            case CARVE, SNAP -> TOP_TURN;
            case FLOATER -> FLOATER;
            case TUBE -> TUBE;
            case AERIAL -> AIR;
        };
    }

    /**
     * Get the pose of a ride.
     * 
     * @param ride The ride.
     * @return The pose of its manoeuvre, or else of the way it goes on the face.
     */
    static FrontPose of(Ride ride)
    {
        final Optional<Manoeuvre> manoeuvre = ride.getManoeuvre();
        final FrontPose pose;
        if (manoeuvre.isPresent())
        {
            pose = of(manoeuvre.get());
        }
        else if (ride.getTime() < FrontTuning.POPUP_SECONDS)
        {
            pose = POPUP;
        }
        else if (Math.abs(ride.getClimb()) < FrontTuning.POSE_CLIMB)
        {
            pose = TRIM;
        }
        else
        {
            pose = ride.getClimb() > 0.0 ? CLIMB : PUMP;
        }
        return pose;
    }

    /**
     * Get the pose at the end of a ride.
     * 
     * @param end The end.
     * @return The pose.
     */
    static FrontPose of(RideEnd end)
    {
        return switch (end)
        {
            case CAUGHT, MISSED, CUT -> FALL;
            case CLOSED -> PUMP;
            case BEHIND, LEFT -> CLIMB;
            case FADED, SHORE, WEAK, SLOW, STEEP -> TRIM;
        };
    }

    /**
     * Check if the ride owns its time: it shows the part done of the take-off, of a turn or of a flight, and does not
     * play its animation.
     * 
     * @return <code>true</code> if so.
     */
    boolean isTimed()
    {
        return switch (this)
        {
            case POPUP, BOTTOM_TURN, TOP_TURN, CUTBACK, AIR -> true;
            case TRIM, PUMP, CLIMB, FLOATER, TUBE, FALL -> false;
        };
    }

    /**
     * Get the name of its animation.
     * 
     * @param left <code>true</code> for a surfer that goes to the left of the picture.
     * @return The name.
     */
    String getName(boolean left)
    {
        return FrontPiece.getName(ScreenTexts.id(this), left);
    }
}
