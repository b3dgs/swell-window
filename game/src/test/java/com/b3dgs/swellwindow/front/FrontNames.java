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

import com.b3dgs.swellwindow.ride.Ride;

/**
 * Names the animations of the surfer for the tests of the other packages.
 */
public final class FrontNames
{
    /**
     * Private constructor.
     */
    private FrontNames()
    {
        throw new AssertionError();
    }

    /**
     * Get the name of the animation of a pose.
     * 
     * @param pose The pose.
     * @param ride The ride.
     * @param left <code>true</code> for a surfer that goes to the left of the picture.
     * @return The name, with its side: the other one while a cutback goes back.
     */
    public static String get(FrontPose pose, Ride ride, boolean left)
    {
        final FrontCell cell = pose == FrontPose.CUTBACK ? FrontCell.getCutback(ride.getProgress())
                                                         : new FrontCell(pose, false, 0);
        return cell.pose().getName(left != cell.back());
    }
}
