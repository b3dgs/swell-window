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

import java.util.Optional;

/**
 * The section of the wave a surfer is on and its line, which offer the manoeuvres (REQ-15).
 * 
 * @param height The height on the face, from 0 at the bottom to 1 at the lip.
 * @param breakIn The time left before the wave breaks there, in seconds: how far on the shoulder the surfer is.
 * @param speed The speed over the one held in the pocket.
 * @param face The face.
 * @param closing If the section ahead closes.
 */
record ManoeuvreSection(double height, double breakIn, double speed, RideFace face, boolean closing)
{
    /**
     * Find the manoeuvre the section offers: the hardest one that fits.
     * 
     * @param level The technical level, from 0 to 1.
     * @param last The last manoeuvre, which is not offered twice in a row, <code>null</code> without one.
     * @return The manoeuvre, empty if none.
     */
    Optional<Manoeuvre> find(double level, Manoeuvre last)
    {
        Optional<Manoeuvre> found = Optional.empty();
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            if (manoeuvre != last && level >= manoeuvre.getLevel() && manoeuvre.isFit(this))
            {
                found = Optional.of(manoeuvre);
            }
        }
        return found;
    }

    /**
     * Check if the surfer has the speed of a manoeuvre.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isRunning()
    {
        return speed >= RideTuning.MANOEUVRE_SPEED;
    }

    /**
     * Check if the surfer has the speed of a manoeuvre that asks more.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isFast()
    {
        return speed >= RideTuning.MANOEUVRE_SPEED_FAST;
    }

    /**
     * Check if the surfer is between the bottom and the lip.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isOnFace()
    {
        return height > RideTuning.MANOEUVRE_LOW && height < RideTuning.MANOEUVRE_HIGH;
    }

    /**
     * Check if a bottom turn fits: at the bottom of the face.
     * 
     * @return <code>true</code> if so.
     */
    boolean isBottomTurn()
    {
        return isRunning() && height <= RideTuning.MANOEUVRE_LOW;
    }

    /**
     * Check if a cutback fits: on the shoulder.
     * 
     * @return <code>true</code> if so.
     */
    boolean isCutback()
    {
        return isRunning() && breakIn >= RideTuning.MANOEUVRE_SHOULDER;
    }

    /**
     * Check if a carve fits: on the face near the pocket, with speed.
     * 
     * @return <code>true</code> if so.
     */
    boolean isCarve()
    {
        return isFast() && isOnFace() && breakIn < RideTuning.MANOEUVRE_SHOULDER;
    }

    /**
     * Check if a snap fits: high on a steep section.
     * 
     * @return <code>true</code> if so.
     */
    boolean isSnap()
    {
        return isRunning()
               && height >= RideTuning.MANOEUVRE_HIGH
               && face.steepness() >= RideTuning.MANOEUVRE_STEEP;
    }

    /**
     * Check if a floater fits: before a section that closes.
     * 
     * @return <code>true</code> if so.
     */
    boolean isFloater()
    {
        return isRunning() && closing && height > RideTuning.MANOEUVRE_LOW;
    }

    /**
     * Check if a tube ride fits: in the pocket of a hollow section that does not close.
     * 
     * @return <code>true</code> if so.
     */
    boolean isTube()
    {
        final boolean throwing = face.hollow() >= RideTuning.MANOEUVRE_HOLLOW
                                 && face.height() >= RideTuning.MANOEUVRE_TUBE_HEIGHT;
        final boolean pocket = !closing && breakIn <= RideTuning.MANOEUVRE_POCKET;
        return isRunning() && isOnFace() && throwing && pocket;
    }

    /**
     * Check if an aerial fits: at the lip of a steep section, with speed.
     * 
     * @return <code>true</code> if so.
     */
    boolean isAerial()
    {
        return isFast() && isSnap() && height >= RideTuning.MANOEUVRE_LIP;
    }
}
