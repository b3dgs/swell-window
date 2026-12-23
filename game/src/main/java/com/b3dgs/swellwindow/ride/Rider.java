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

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * What the surfer brings to a wave: the level, the board and the fatigue make its actions easier or harder (REQ-16).
 * 
 * @param level The technical level, from 0 to 1, as {@link Character#level()}.
 * @param board The board.
 * @param fatigue How tired the surfer is, from 0 to 1, as {@link Energy#getFatigue()}.
 */
public record Rider(double level, Board board, double fatigue)
{
    /**
     * Create a rider.
     * 
     * @throws IllegalArgumentException If the level or the fatigue is not from 0 to 1.
     */
    public Rider
    {
        checkPart(level, "level");
        checkPart(fatigue, "fatigue");
    }

    /**
     * Check a part.
     * 
     * @param part The part.
     * @param name The name of the part, for the message.
     * @throws IllegalArgumentException If it is not from 0 to 1.
     */
    private static void checkPart(double part, String name)
    {
        if (Check.positive(part, name) > 1.0)
        {
            throw new IllegalArgumentException(name + " is over 1: " + part);
        }
    }

    /**
     * Get how well the board suits a wave.
     * 
     * @param height The height of the wave, in meters.
     * @return The part, from 0 not at all to 1.
     */
    double getSuit(double height)
    {
        final double best = RideTuning.RIDE_BOARD_HEIGHT.get(board.ordinal()).doubleValue();
        return 1.0 - Math.min(1.0, Math.abs(height - best) / RideTuning.RIDE_BOARD_SPAN);
    }

    /**
     * Get how fast the board turns.
     * 
     * @return The factor, 1 for a shortboard.
     */
    double getTurn()
    {
        return RideTuning.RIDE_BOARD_TURN.get(board.ordinal()).doubleValue();
    }

    /**
     * Get the paddling speed for a wave over the speed of the wave.
     * 
     * @param rate The rate of the presses, in presses per second, as {@code PaddleSprint.getRate()}.
     * @return The part, from {@link RideTuning#TAKEOFF_PADDLE_SLOW} down to a tired surfer without any press, to
     *         {@link RideTuning#TAKEOFF_PADDLE_MAX}.
     */
    public double getPaddle(double rate)
    {
        final double part = Curve.mix(RideTuning.TAKEOFF_PADDLE_SLOW,
                                      RideTuning.TAKEOFF_PADDLE_FAST,
                                      Math.min(1.0, rate / Tuning.SPRINT_RATE));
        final double help = Curve.mix(1.0, board.getPaddle(), RideTuning.TAKEOFF_PADDLE_BOARD);
        return Math.min(RideTuning.TAKEOFF_PADDLE_MAX, part * help * (1.0 - RideTuning.TAKEOFF_TIRED * fatigue));
    }

    /**
     * Get the speed the surfer holds along the wave in the pocket.
     * 
     * @param height The height of the wave, in meters.
     * @param quality How clean the wind leaves the face, from 0 to 1.
     * @return The speed, in meters per second.
     */
    double getHeldSpeed(double height, double quality)
    {
        return Math.min(RideTuning.RIDE_SPEED_MAX,
                        Tuning.SURFER_SPEED
                                               * Math.sqrt(height / RideTuning.RIDE_SPEED_HEIGHT)
                                               * Curve.mix(RideTuning.RIDE_SPEED_BEGINNER,
                                                           RideTuning.RIDE_SPEED_EXPERT,
                                                           level)
                                               * Curve.mix(RideTuning.RIDE_SPEED_WIND, 1.0, quality));
    }

    /**
     * Get the difficulty of an action on a wave, from the size of the wave, the wind, the board, the fatigue and the
     * level.
     * 
     * @param base The difficulty of the action itself, from 0 to 1.
     * @param wave The wave.
     * @return The difficulty, from 0 to 1.
     */
    public double getDifficulty(double base, RideWave wave)
    {
        final double height = wave.getHeight();
        final double wind = (1.0 - wave.getWind().windowFactor()) / (1.0 - Tuning.FACE_WINDOW_MIN);
        return Curve.clamp(base
                           + RideTuning.RIDE_DIFFICULTY_HEIGHT * Math.min(1.0, height / RideTuning.RIDE_HEIGHT_FULL)
                           + RideTuning.RIDE_DIFFICULTY_WIND * wind
                           + RideTuning.RIDE_DIFFICULTY_BOARD * (1.0 - getSuit(height))
                           + RideTuning.RIDE_DIFFICULTY_FATIGUE * fatigue
                           - RideTuning.RIDE_DIFFICULTY_LEVEL * level,
                           0.0,
                           1.0);
    }
}
