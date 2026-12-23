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
package com.b3dgs.swellwindow.beach;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.TideWindow;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.sea.WaveMath.BreakerType;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * How one wave breaks on the shoal of one bank, at a level of the tide and with a wind.
 * 
 * @param height The breaking height, in meters.
 * @param depth The depth of the water where the wave breaks, the wind included, in meters.
 * @param zone Where it breaks.
 * @param position The distance of the break from the shoreline on the shoal, in meters.
 * @param type The way it breaks.
 * @param side The side it peels to.
 * @param angle The peel angle, in degrees.
 * @param speed The peel speed, in meters per second.
 * @param open <code>true</code> if the wave opens: the surfer can hold the peel speed; <code>false</code> if it closes
 *            out.
 * @param face The face of the wave with the wind.
 * @param window The levels of the tide between which the wave breaks on the bar.
 * @param rating The rating of the surf, from 0 to 1: a product, so the wind, the bank and the tide can each spoil it
 *            and none can save it.
 */
public record BreakReport(double height,
                          double depth,
                          BreakZone zone,
                          double position,
                          BreakerType type,
                          PeelSide side,
                          double angle,
                          double speed,
                          boolean open,
                          WaveFace face,
                          TideWindow window,
                          double rating)
{
    /**
     * Get the report of a wave.
     * 
     * @param profile The sea bed across the shoal.
     * @param bank The bank.
     * @param wave The wave in deep water.
     * @param level The level of the tide, in meters.
     * @param wind The local wind.
     * @param surferSpeed The speed the surfer can hold along the wave, in meters per second.
     * @return The report.
     * @throws IllegalArgumentException If the height of the wave or the speed is not over zero, or a value not finite.
     */
    static BreakReport of(Profile profile, Bank bank, Swell wave, double level, Wind wind, double surferSpeed)
    {
        Check.finite(level, "level");
        Check.strictlyPositive(surferSpeed, "surferSpeed");
        final WaveFace face = WaveFace.of(wind);
        final double height = WaveMath.breakingHeight(wave.height(), wave.period());
        final double depth = WaveMath.breakingDepth(height) * face.depthFactor();
        final double position = profile.fromOcean(depth - level);
        final double slope = Math.abs(profile.slope(position));
        final BreakerType type = BreakerType.of(WaveMath.iribarren(slope, wave.height(), wave.period()));

        final BreakZone zone = zone(profile, depth, level);
        final boolean onBar = zone == BreakZone.BAR || zone == BreakZone.SHALLOW;
        final double shape = onBar ? bank.shape() : 0.0;
        final double left = peelAngle(shape, wave.period(), -wave.direction());
        final double right = peelAngle(shape, wave.period(), wave.direction());
        final PeelSide side = side(onBar ? bank.side() : PeelSide.BOTH, left, right);
        final double angle = side == PeelSide.LEFT ? left : right;
        final double speed = WaveMath.peelSpeed(WaveMath.shallowSpeed(depth), angle);

        final double shallow = Tuning.BREAK_SHALLOW * depth - profile.crest();
        final TideWindow window = new TideWindow(Math.max(shallow, depth - profile.barFoot()), depth - profile.crest());
        final double rating = face.quality()
                              * window.rate(level)
                              * part(height, Tuning.RATING_HEIGHT_MIN, Tuning.RATING_HEIGHT_FULL)
                              * part(surferSpeed / speed, Tuning.RATING_PEEL_MIN, Tuning.RATING_PEEL_FULL)
                              * rate(type);
        return new BreakReport(height,
                               depth,
                               zone,
                               position,
                               type,
                               side,
                               angle,
                               speed,
                               speed <= surferSpeed,
                               face,
                               window,
                               rating);
    }

    /**
     * Get the peel angle toward a side:
     * {@code PEEL_STRAIGHT + PEEL_SHOAL * shape * (1 - PEEL_LINED * lined) + PEEL_DIRECTION * help}, {@code lined}
     * going from 0 to 1 with the period, between {@link Tuning#PEEL_LINED_MIN} and {@link Tuning#PEEL_LINED_MAX}. It is
     * {@link Tuning#PEEL_STRAIGHT} at least: a swell against the side shortens the peel, it does not turn it round.
     * 
     * @param shape The shape of the bank, from 0 to 1.
     * @param period The period, in seconds.
     * @param help The angle of the swell that helps the side, in degrees: a swell from one side runs to the other.
     * @return The angle, in degrees, from over 0 to a quarter of a turn.
     */
    public static double peelAngle(double shape, double period, double help)
    {
        final double lined = Curve.clamp((period - Tuning.PEEL_LINED_MIN)
                                         / (Tuning.PEEL_LINED_MAX - Tuning.PEEL_LINED_MIN),
                                         0.0,
                                         1.0);
        final double shoal = Tuning.PEEL_SHOAL * shape * (1.0 - Tuning.PEEL_LINED * lined);
        return Curve.clamp(Tuning.PEEL_STRAIGHT + shoal + Tuning.PEEL_DIRECTION * help,
                           Tuning.PEEL_STRAIGHT,
                           WaveMath.QUARTER_TURN);
    }

    /**
     * Get the zone where a wave breaks.
     * 
     * @param profile The sea bed across the shoal.
     * @param depth The breaking depth, in meters.
     * @param level The level of the tide, in meters.
     * @return The zone.
     */
    private static BreakZone zone(Profile profile, double depth, double level)
    {
        final double water = profile.crest() + level;
        final BreakZone zone;
        if (water > depth)
        {
            zone = BreakZone.SHORE;
        }
        else if (depth - level > profile.barFoot())
        {
            zone = BreakZone.OUTSIDE;
        }
        else if (water < Tuning.BREAK_SHALLOW * depth)
        {
            zone = BreakZone.SHALLOW;
        }
        else
        {
            zone = BreakZone.BAR;
        }
        return zone;
    }

    /**
     * Get the side a wave peels to: the one of the bank, and for a peak the one the swell helps, or both when it comes
     * straight.
     * 
     * @param bank The side of the bank.
     * @param left The peel angle to the left, in degrees.
     * @param right The peel angle to the right, in degrees.
     * @return The side.
     */
    private static PeelSide side(PeelSide bank, double left, double right)
    {
        PeelSide side = bank;
        if (bank == PeelSide.BOTH && left > right)
        {
            side = PeelSide.LEFT;
        }
        else if (bank == PeelSide.BOTH && right > left)
        {
            side = PeelSide.RIGHT;
        }
        return side;
    }

    /**
     * Get the factor of the rating of a value.
     * 
     * @param value The value.
     * @param min The value worth nothing.
     * @param full The value that takes nothing.
     * @return The factor, from 0 to 1.
     */
    private static double part(double value, double min, double full)
    {
        return Curve.smooth((value - min) / (full - min));
    }

    /**
     * Get the factor of the rating of a type.
     * 
     * @param type The type.
     * @return The factor, 0 without a face to ride.
     */
    private static double rate(BreakerType type)
    {
        return switch (type)
        {
            case SPILLING -> Tuning.RATING_SPILLING;
            case PLUNGING -> 1.0;
            case SURGING -> 0.0;
        };
    }
}
