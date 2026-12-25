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
package com.b3dgs.swellwindow.career;

import java.util.List;

import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Tells if waves break farther out than the surfer can go, along a good part of a beach (REQ-10): few of them could be
 * caught.
 */
final class CareerReach
{
    /** A beach with the straight sandbank of an ordinary day, for the days whose own ones are not to be told. */
    private static final Beach ORDINARY = new Beach(List.of(new Bank(CareerTuning.REACH_BANK_DISTANCE,
                                                                     CareerTuning.REACH_BANK_CREST,
                                                                     0.0,
                                                                     PeelSide.BOTH,
                                                                     CareerTuning.REACH_BANK_CREST,
                                                                     0.0)),
                                                    Tuning.BEACH_FACE_SLOPE);

    /**
     * Check if waves break out of reach.
     * 
     * @param beach The beach.
     * @param depth The depth of the water where they break, in meters.
     * @param level The level of the tide, in meters.
     * @return <code>true</code> if so along more than {@link QuickTuning#REACH_PART} of the beach.
     */
    static boolean isOut(Beach beach, double depth, double level)
    {
        int far = 0;
        int places = 0;
        for (double x = 0.0; x < beach.getLength(); x += QuickTuning.REACH_STEP)
        {
            final double line = beach.breakLine(x, depth, level);
            places++;
            if (line > Surfer.limitAcross(line))
            {
                far++;
            }
        }
        return far > QuickTuning.REACH_PART * places;
    }

    /**
     * Check if the waves of a forecast break out of reach, by its swell and its tide alone. The sandbanks are never
     * forecast (REQ-10): those of an ordinary day take their place, so nothing is told of the real ones.
     * 
     * @param forecast The forecast.
     * @return <code>true</code> if so.
     */
    static boolean isOut(Forecast forecast)
    {
        final Swell swell = forecast.swell();
        return isOut(ORDINARY,
                     WaveMath.breakingDepth(WaveMath.breakingHeight(swell.height(), swell.period())),
                     Tide.level(Weather.middle(forecast.day(), forecast.slot())));
    }

    /**
     * Private constructor.
     */
    private CareerReach()
    {
        throw new UnsupportedOperationException();
    }
}
