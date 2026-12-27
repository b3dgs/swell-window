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
package com.b3dgs.swellwindow.paddle;

import java.util.Optional;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;

/**
 * The broken waves of a session on the beach of the day, at a level of the tide, without their peel: the game breaks
 * them where {@link RideFoam} says. For the tests of a surfer that meets waves known in advance. They follow the rules of
 * {@link WaveField}, so the surfer meets the foam where it is drawn: a wave is broken from its break line to the end of
 * its foam, a bar nearly dry stopping it, and an oblique swell comes later on the side it goes to.
 * 
 * @param beach The beach of the day.
 * @param sets The waves of the session.
 * @param swell The swell they come from, in deep water.
 * @param level The level of the tide, in meters.
 * @param depthFactor The factor of the breaking depth with the wind, as {@link WaveFace#depthFactor()}.
 */
public record PaddleSession(Beach beach, WaveSets sets, Swell swell, double level, double depthFactor)
                           implements PaddleWaves
{
    /** Time ahead the waves that come to a place are looked for, in seconds as played, over the longest period. */
    public static final double AHEAD_SECONDS = 30.0;

    /**
     * Create the waves.
     * 
     * @throws IllegalArgumentException If the level is not finite, or the factor not over zero.
     */
    public PaddleSession
    {
        Check.finite(level, "level");
        Check.strictlyPositive(depthFactor, "depthFactor");
    }

    /**
     * Get the waves of a session with its conditions.
     * 
     * @param beach The beach of the day.
     * @param sets The waves of the session.
     * @param conditions The conditions they come with. A flat sea has no wave.
     * @param level The level of the tide, in meters.
     * @param depthFactor The factor of the breaking depth with the wind.
     * @return The waves.
     * @throws IllegalArgumentException If the level is not finite, or the factor not over zero.
     */
    public static PaddleWaves of(Beach beach, WaveSets sets, Conditions conditions, double level, double depthFactor)
    {
        final PaddleWaves waves = new PaddleSession(beach, sets, conditions.primary(), level, depthFactor);
        return conditions.isFlat() ? NONE : waves;
    }

    @Override
    public Optional<PaddleWave> next(double x, double y, double played)
    {
        Optional<PaddleWave> next = Optional.empty();
        if (y <= Tuning.BEACH_OUTER_LINE)
        {
            final double way = delay(x) + beach.travel(x, y, level);
            for (final Wave wave : sets.between(played - way, played - way + AHEAD_SECONDS))
            {
                final double arrival = wave.played() + way;
                final double depth = WaveMath.breakingDepth(wave.height()) * depthFactor;
                final double breaks = beach.breakLine(x, depth, level);
                if (arrival > played && y <= breaks && y > end(x, depth))
                {
                    next = Optional.of(meet(wave, arrival, x, y, breaks));
                    break;
                }
            }
        }
        return next;
    }

    /**
     * Get a wave where it is broken.
     * 
     * @param wave The wave.
     * @param arrival The time its front reaches the place, in seconds as played.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param breaks The distance of its break from the shoreline, in meters.
     * @return The wave there.
     */
    private PaddleWave meet(Wave wave, double arrival, double x, double y, double breaks)
    {
        final double travel = beach.travel(x, y, level);
        final double foam = travel - beach.travel(x, breaks, level);
        final double left = Curve.mix(1.0, Tuning.VIEW_FOAM_LEFT, Math.min(1.0, foam / Tuning.VIEW_FOAM_LIFE));
        final double step = beach.travel(x, y - Profile.TRAVEL_STEP, level) - travel;
        return new PaddleWave(wave.played(),
                              arrival,
                              wave.height() * left,
                              wave.swell().period(),
                              Profile.TRAVEL_STEP / step);
    }

    /**
     * Get the end of the foam of a wave.
     * 
     * @param x The place alongshore, in meters.
     * @param depth The breaking depth, in meters.
     * @return The distance from the shoreline, in meters.
     */
    private double end(double x, double depth)
    {
        final double end;
        if (beach.barDepth(x) + level < Tuning.VIEW_BAR_WATER)
        {
            end = beach.breakLine(x, Tuning.VIEW_BAR_WATER, level);
        }
        else
        {
            end = beach.foamEnd(x, depth, level);
        }
        return end;
    }

    /**
     * Get the delay of the crossing of the outer line at a place: an oblique crest keeps along the shore the speed it
     * has in deep water. None in the middle of the beach.
     * 
     * @param x The place alongshore, in meters.
     * @return The delay, in seconds, negative where the wave crosses it before.
     */
    private double delay(double x)
    {
        final double speed = WaveMath.wavelength(swell.period()) / swell.period();
        return -(x - Math.min(beach.getLength() / 2.0, SeaTuning.SEA_MIDDLE)) * StrictMath.sin(StrictMath.toRadians(swell.direction())) / speed;
    }
}
