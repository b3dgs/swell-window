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
package com.b3dgs.swellwindow.hud;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.sea.WaveMath.WindSide;
import com.b3dgs.swellwindow.sea.WaveMath.WindStrength;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The compass of a session. The beach faces west and the view never turns, so the west is at the top of the dial, over
 * the ocean, the north on the right, the east on the land and the south on the left. The directions are those of the
 * weather: 0 from the ocean, positive from the right. Both marks point to where what they show goes to, as the arrows
 * of the calendar do.
 * 
 * @param wind The step the wind comes from, clockwise from the ocean, under {@link #STEPS}.
 * @param waves The step the primary swell comes from.
 * @param side The side of the wind, <code>null</code> for a sea without any wind to feel, which lights no side.
 */
record HudCompass(int wind, int waves, WindSide side)
{
    /** Steps of a whole turn, the drawings of ui/compass-marks. */
    static final int STEPS = 64;
    /** A whole turn, in degrees. */
    private static final double TURN = 360.0;
    /** Space from the middle of the dial to the one of the mark of the waves, outside the ring. */
    private static final double WAVES_AWAY = 82.0;
    /** Most of it to a side, for the mark to stay in the frame and clear of the button that pauses. */
    private static final double WAVES_ASIDE = 60.0;

    /**
     * Get the compass of a scene.
     * 
     * @param scene The scene.
     * @return The compass, with the wind of the moment and the swell of the slot.
     */
    static HudCompass of(FirstScene scene)
    {
        return of(scene.getLight().getWind(), scene.getWaves().getConditions().primary().direction());
    }

    /**
     * Get the compass of a wind and of a swell.
     * 
     * @param wind The wind.
     * @param swell The direction the swell comes from, in degrees from the ocean.
     * @return The compass.
     */
    static HudCompass of(Wind wind, double swell)
    {
        final WindSide felt = wind.strength() == WindStrength.GLASSY ? null : wind.side();
        return new HudCompass(toStep(wind.direction()), toStep(swell), felt);
    }

    /**
     * Get the step of a direction.
     * 
     * @param direction The direction, in degrees from the ocean, positive from the right.
     * @return The step, from 0 to under {@link #STEPS}.
     */
    static int toStep(double direction)
    {
        return Math.floorMod((int) Math.round(direction * STEPS / TURN), STEPS);
    }

    /**
     * Get the column of the middle of the dial.
     * 
     * @return The column, in the frame.
     */
    static int getMiddleX()
    {
        return ScreenPlaces.COMPASS.x() + ScreenPlaces.COMPASS.width() / 2;
    }

    /**
     * Get the row of the middle of the dial.
     * 
     * @return The row, in the frame.
     */
    static int getMiddleY()
    {
        return ScreenPlaces.COMPASS.y() + ScreenPlaces.COMPASS.height() / 2;
    }

    /**
     * Get the column of the middle of the mark of the waves.
     * 
     * @return The column, in the frame.
     */
    int getWavesX()
    {
        final double aside = WAVES_AWAY * StrictMath.sin(getWavesAngle());
        return getMiddleX() + (int) Math.round(Curve.clamp(aside, -WAVES_ASIDE, WAVES_ASIDE));
    }

    /**
     * Get the row of the middle of the mark of the waves.
     * 
     * @return The row, in the frame.
     */
    int getWavesY()
    {
        return getMiddleY() - (int) Math.round(WAVES_AWAY * StrictMath.cos(getWavesAngle()));
    }

    /**
     * Get the angle of the waves.
     * 
     * @return The angle from the ocean, clockwise, in radians.
     */
    private double getWavesAngle()
    {
        return 2.0 * Math.PI * waves / STEPS;
    }
}
