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

/**
 * A cell of the surfer shown in a turn made of several poses.
 * 
 * @param pose The pose.
 * @param back <code>true</code> for the surfer that goes to the other side, back toward the foam.
 * @param index The rank of the cell in the pose.
 */
record FrontCell(FrontPose pose, boolean back, int index)
{
    /**
     * The cells of a cutback, each for the same part of it: up, the turn at the top, down back toward the foam, the
     * turn on it, up, then with the wave again.
     */
    private static final List<FrontCell> CUTBACK = List.of(new FrontCell(FrontPose.CLIMB, false, 0),
                                                           new FrontCell(FrontPose.TOP_TURN, false, 0),
                                                           new FrontCell(FrontPose.TOP_TURN, true, 2),
                                                           new FrontCell(FrontPose.PUMP, true, 0),
                                                           new FrontCell(FrontPose.PUMP, true, 1),
                                                           new FrontCell(FrontPose.BOTTOM_TURN, true, 1),
                                                           new FrontCell(FrontPose.CLIMB, true, 0),
                                                           new FrontCell(FrontPose.TOP_TURN, true, 0),
                                                           new FrontCell(FrontPose.CUTBACK, false, 2),
                                                           new FrontCell(FrontPose.PUMP, false, 0),
                                                           new FrontCell(FrontPose.TRIM, false, 0));

    /**
     * Get the cell of a cutback.
     * 
     * @param progress The part of it done, from 0 to 1.
     * @return The cell.
     */
    static FrontCell getCutback(double progress)
    {
        return CUTBACK.get(Math.min(CUTBACK.size() - 1, (int) (progress * CUTBACK.size())));
    }
}
