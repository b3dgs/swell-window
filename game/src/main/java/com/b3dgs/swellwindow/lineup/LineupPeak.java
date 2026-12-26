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
package com.b3dgs.swellwindow.lineup;

import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.BreakReport;
import com.b3dgs.swellwindow.beach.BreakZone;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.sea.WaveMath.BreakerType;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The peak of a wave on the shoal of a bank (REQ-14): the place where it breaks first there, and how the break runs
 * from it to each side, by the rules of {@link BreakReport}.
 * 
 * @param x The place alongshore, in meters.
 * @param y The distance from the shoreline of the place where the wave breaks there, in meters.
 * @param seconds The time left before it breaks there, in seconds, negative once broken.
 * @param side The side the wave peels to: both when a surfer can hold both.
 * @param open <code>true</code> if a surfer can hold the peel, at {@link Tuning#SURFER_SPEED}; <code>false</code> if
 *            the wave closes out.
 * @param left The peel speed to the left, toward the positive {@code x}, in meters per second.
 * @param right The peel speed to the right, toward the negative {@code x}, in meters per second.
 * @param type The way it breaks.
 */
public record LineupPeak(double x,
                         double y,
                         double seconds,
                         PeelSide side,
                         boolean open,
                         double left,
                         double right,
                         BreakerType type)
{
    /**
     * Get the peak of a wave on the shoal of a unit.
     * 
     * @param field The waves.
     * @param breaker The wave.
     * @param unit The index of the unit of the beach, from 0.
     * @param wind The local wind.
     * @return The peak.
     * @throws IllegalArgumentException If there is no such unit.
     */
    static LineupPeak of(WaveField field, Breaker breaker, int unit, Wind wind)
    {
        final Beach beach = field.getBeach();
        final int column = column(field, breaker, beach.shoal(unit));
        final Swell swell = breaker.getWave().swell();
        final BreakReport report = beach.report(unit, swell, field.getLevel(), wind, Tuning.SURFER_SPEED);
        final Bank bank = beach.getBanks().get(unit);
        final boolean onBar = report.zone() == BreakZone.BAR || report.zone() == BreakZone.SHALLOW;
        final double shape = onBar ? bank.shape() : 0.0;
        final double speed = WaveMath.shallowSpeed(report.depth());
        final double back = RideTuning.RIDE_PEEL_BACK * shape;
        final double left = peel(speed,
                                 bank.side() == PeelSide.RIGHT ? back : shape,
                                 swell.period(),
                                 -swell.direction());
        final double right = peel(speed,
                                  bank.side() == PeelSide.LEFT ? back : shape,
                                  swell.period(),
                                  swell.direction());
        return new LineupPeak(field.getX(column),
                              field.getPlace(column, breaker.getBreakAt(column)),
                              breaker.getBreakAt(column) - field.getSince(breaker, column),
                              side(left, right),
                              Math.min(left, right) <= Tuning.SURFER_SPEED,
                              left,
                              right,
                              report.type());
    }

    /**
     * Find where a wave breaks first around the middle of a shoal.
     * 
     * @param field The waves.
     * @param breaker The wave.
     * @param shoal The middle of the shoal, in meters.
     * @return The column.
     */
    private static int column(WaveField field, Breaker breaker, double shoal)
    {
        int best = -1;
        double first = Double.POSITIVE_INFINITY;
        final double size = field.getX(1) - field.getX(0);
        final int middle = (int) ((shoal - field.getX(0)) / size);
        final int around = (int) Math.ceil(RideTuning.LINEUP_SHOAL / size) + 1;
        final int end = Math.min(field.getEnd(), middle + around + 1);
        for (int column = Math.max(field.getFrom(), middle - around); column < end; column++)
        {
            if (Math.abs(field.getX(column) - shoal) <= RideTuning.LINEUP_SHOAL)
            {
                final double left = breaker.getBreakAt(column) - field.getSince(breaker, column);
                if (left < first)
                {
                    first = left;
                    best = column;
                }
            }
        }
        return best;
    }

    /**
     * Get the peel speed to a side.
     * 
     * @param speed The speed of the wave where it breaks, in meters per second.
     * @param shape The shape of the bank on this side, from 0 to 1.
     * @param period The period, in seconds.
     * @param help The angle of the swell that helps this side, in degrees.
     * @return The peel speed, in meters per second.
     */
    private static double peel(double speed, double shape, double period, double help)
    {
        return WaveMath.peelSpeed(speed, BreakReport.peelAngle(shape, period, help));
    }

    /**
     * Get the side a wave peels to.
     * 
     * @param left The peel speed to the left, in meters per second.
     * @param right The peel speed to the right, in meters per second.
     * @return Both if both can be held, else the slowest one.
     */
    private static PeelSide side(double left, double right)
    {
        final PeelSide side;
        if (Math.max(left, right) <= Tuning.SURFER_SPEED)
        {
            side = PeelSide.BOTH;
        }
        else
        {
            side = left <= right ? PeelSide.LEFT : PeelSide.RIGHT;
        }
        return side;
    }

    /**
     * Get the time the break takes from the peak to a place.
     * 
     * @param place The place alongshore, in meters.
     * @return The time, in seconds.
     */
    double getPeelSeconds(double place)
    {
        return place >= x ? (place - x) / left : (x - place) / right;
    }

    /**
     * Get the place alongshore where a surfer waits: beside the peak, toward the side the wave opens to, on the side of
     * the surfer when both do.
     * 
     * @param from The place of the surfer alongshore, in meters.
     * @return The place alongshore, in meters.
     */
    double getPlace(double from)
    {
        final double way = switch (side)
        {
            case LEFT -> 1.0;
            case RIGHT -> -1.0;
            case BOTH -> from >= x ? 1.0 : -1.0;
        };
        return x + way * RideTuning.LINEUP_SHOULDER;
    }
}
