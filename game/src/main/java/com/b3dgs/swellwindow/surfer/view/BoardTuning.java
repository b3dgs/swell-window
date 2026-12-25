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
package com.b3dgs.swellwindow.surfer.view;

/**
 * The numbers of the board under the surfer, seen from above and from the front (REQ-02, REQ-11), beside those of
 * {@link com.b3dgs.swellwindow.common.Tuning}, whose file is full. The design states none of them: all are added by
 * the feel run, {@code PROPOSED}. The lengths are those of the boards of the shop; {@code generate-assets.py} reads
 * them and the scale here to draw the boards from above and {@code generate-ride.py} the lengths, with the scale of the
 * view from the front, to draw them there: run both again after a change.
 */
final class BoardTuning
{
    /** Scale the boards seen from above are drawn at, in pixels for a meter (added by the feel run, PROPOSED). */
    static final double BOARD_SCALE = 16.0;
    /** Length of a shortboard, a little longer than the surfer, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double SHORTBOARD_LENGTH = 1.83;
    /** Length of a fish, the shortest, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double FISH_LENGTH = 1.68;
    /** Length of a hybrid, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double HYBRID_LENGTH = 1.91;
    /** Length of a funboard, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double FUNBOARD_LENGTH = 2.29;
    /** Length of an egg, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double EGG_LENGTH = 2.08;
    /** Length of a longboard, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double LONGBOARD_LENGTH = 2.79;
    /** Length of a gun, long and narrow, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double GUN_LENGTH = 2.54;
    /** Length of a soft top, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double SOFT_TOP_LENGTH = 2.44;
    /** Length of a retro, in meters (REQ-11; added by the feel run, PROPOSED). */
    static final double RETRO_LENGTH = 2.01;
    /** Part of white in the edge of a board on the side of the light (added by the feel run, PROPOSED). */
    static final double EDGE_LIGHT = 0.35;
    /** Part of black in the edge of a board on the side of the shade (added by the feel run, PROPOSED). */
    static final double EDGE_SHADE = 0.24;

    /**
     * Private constructor.
     */
    private BoardTuning()
    {
        throw new UnsupportedOperationException();
    }
}
