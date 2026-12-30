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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearEffect;

/**
 * What the surfer brings to a wave: its skills, the equipment and the fatigue make its actions easier or harder
 * (REQ-16).
 * 
 * @param skills How good it is in each field, as {@link Character#skills()}.
 * @param gear What the equipment changes.
 * @param fatigue How tired the surfer is, from 0 to 1, as {@link Energy#getFatigue()}.
 */
public record Rider(Skills skills, GearEffect gear, double fatigue)
{
    /**
     * Create a rider.
     * 
     * @throws IllegalArgumentException If the fatigue is not from 0 to 1.
     */
    public Rider
    {
        checkPart(fatigue, "fatigue");
    }

    /**
     * Create a rider as good in every field.
     * 
     * @param level The technical level, from 0 to 1.
     * @param gear What the equipment changes.
     * @param fatigue How tired the surfer is, from 0 to 1.
     * @throws IllegalArgumentException If the level or the fatigue is not from 0 to 1.
     */
    public Rider(double level, GearEffect gear, double fatigue)
    {
        this(Skills.of(level), gear, fatigue);
    }

    /**
     * Create a rider as good in every field, with a new and complete equipment.
     * 
     * @param level The technical level, from 0 to 1.
     * @param board The board.
     * @param fatigue How tired the surfer is, from 0 to 1.
     * @throws IllegalArgumentException If the level or the fatigue is not from 0 to 1.
     */
    public Rider(double level, Board board, double fatigue)
    {
        this(level, GearEffect.of(board), fatigue);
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
        return 1.0 - Math.min(1.0, Math.abs(height - gear.height()) / RideTuning.RIDE_BOARD_SPAN);
    }

    /**
     * Get how fast the board turns.
     * 
     * @return The factor, 1 for a shortboard.
     */
    double getTurn()
    {
        return gear.turn();
    }

    /**
     * Get the time in which the board takes the speed of a move.
     * 
     * @return The time, in seconds, longer for a board that turns slower.
     */
    double getEase()
    {
        return RideTuning.RIDE_EASE / gear.turn();
    }

    /**
     * Get how quick the manoeuvres of the board are.
     * 
     * @return The factor of their speed, 1 for a shortboard: a board that turns slower is slower in them too.
     */
    double getQuick()
    {
        return Values.lerp(RideTuning.MANOEUVRE_HEAVY, 1.0, gear.turn());
    }

    /**
     * Get how wide the manoeuvres of the board are.
     * 
     * @return The factor, 1 for a shortboard: a board that turns slower draws them narrower.
     */
    double getWidth()
    {
        return Values.lerp(RideTuning.MANOEUVRE_STIFF, 1.0, gear.turn());
    }

    /**
     * Get how wide a manoeuvre is.
     * 
     * @param manoeuvre The manoeuvre.
     * @return The factor, 1 for a shortboard and the skill of a new game: wider once mastered.
     */
    double getWidth(Manoeuvre manoeuvre)
    {
        final double wide = getWidth() * skills.getWidth(manoeuvre.getSkill());
        // no flight goes higher than the one of a shortboard: it would leave the picture
        return manoeuvre == Manoeuvre.AERIAL ? Math.min(1.0, wide) : wide;
    }

    /**
     * Get how fast the surfer goes to a side in the foam and on a swell.
     * 
     * @return The factor, 1 for a shortboard and the skill of a new game.
     */
    double getSide()
    {
        return getWidth() * skills.getSide();
    }

    /**
     * Get the burst a manoeuvre costs.
     * 
     * @param manoeuvre The manoeuvre.
     * @return The energy in the real difficulty, in points, less once mastered.
     */
    public double getBurst(Manoeuvre manoeuvre)
    {
        return manoeuvre.getBurst() * skills.getEffort(manoeuvre.getSkill());
    }

    /**
     * Get how soon the board glides on a wave: a longer one is lifted by a flatter wave, at a slower pace.
     * 
     * @return The part taken from the steepness and from the pace a wave asks, 0 for a shortboard.
     */
    public double getGlide()
    {
        return RideTuning.TAKEOFF_GLIDE * getLength();
    }

    /**
     * Get the steepness under which a face does not carry the board.
     * 
     * @return The steepness, from 0 to 1, lower for a longer board.
     */
    public double getFlat()
    {
        return RideTuning.RIDE_FLAT - getGlide();
    }

    /**
     * Check if the board floats enough to be lifted by a swell that does not break.
     * 
     * @return <code>true</code> for the longest boards.
     */
    public boolean isFloating()
    {
        return gear.dive() >= SwellTuning.SWELL_FLOAT;
    }

    /**
     * Get the steepness from which a swell that does not break lifts the board.
     * 
     * @return The steepness, from 0 to 1, lower for a longer board.
     */
    double getSwellSteep()
    {
        return Math.max(SwellTuning.SWELL_STEEP_LEAST, SwellTuning.SWELL_STEEP - getGlide());
    }

    /**
     * Get how much more than a shortboard the board carries.
     * 
     * @return The part, 0 for a shortboard, 1 for a board that paddles twice as fast.
     */
    private double getLength()
    {
        return Math.max(0.0, gear.paddle() - 1.0);
    }

    /**
     * Get the paddling speed for a wave over the speed of the wave. A press counts for more with the skill, up to the
     * same speed: a faster surfer would be lifted farther out, where the wave is flatter.
     * 
     * @param rate The rate of the presses, in presses per second, as {@code PaddleSprint.getRate()}.
     * @return The part, from {@link RideTuning#TAKEOFF_PADDLE_SLOW} down to a tired surfer without any press, to
     *         {@link RideTuning#TAKEOFF_PADDLE_MAX}.
     */
    public double getPaddle(double rate)
    {
        final double strength = Math.min(1.0, rate * skills.getPaddle() / Tuning.SPRINT_RATE);
        final double part = Values.lerp(RideTuning.TAKEOFF_PADDLE_SLOW, RideTuning.TAKEOFF_PADDLE_FAST, strength);
        final double help = Values.lerp(1.0, gear.paddle(), RideTuning.TAKEOFF_PADDLE_BOARD);
        return Math.min(RideTuning.TAKEOFF_PADDLE_MAX, part * help * (1.0 - RideTuning.TAKEOFF_TIRED * fatigue));
    }

    /**
     * Get how fast a board that does not hold slips down the face.
     * 
     * @return The part of the face each second, 0 with a good hold.
     */
    double getSlip()
    {
        return RideTuning.RIDE_SLIP * Math.max(0.0, 1.0 - gear.hold() / RideTuning.RIDE_SLIP_HOLD);
    }

    /**
     * Get the width of the window of an action on the feet: feet that do not grip ask for a better press, and a skill
     * mastered for a poorer one.
     * 
     * @param skill The skill of the action.
     * @return The width over the one of the difficulty, 1 with the right wax and the skill of a new game.
     */
    public double getWindow(Skill skill)
    {
        return skills.getWindow(skill) * (1.0 - (1.0 - RideTuning.RIDE_GRIP_WINDOW) * (1.0 - gear.grip()));
    }

    /**
     * Get the speed a skill holds along the wave over the one of a new game.
     * 
     * @param skills The skills.
     * @return The factor, 1 for a new game.
     */
    public static double getSpeed(Skills skills)
    {
        return getHeld(skills) / getHeld(Skills.INITIAL);
    }

    /**
     * Get the speed a skill holds along the wave.
     * 
     * @param skills The skills.
     * @return The factor, 1 for a surfer neither poor nor good.
     */
    private static double getHeld(Skills skills)
    {
        return Values.lerp(RideTuning.RIDE_SPEED_BEGINNER, RideTuning.RIDE_SPEED_EXPERT, skills.get(Skill.RIDING));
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
                                               * getHeld(skills)
                                               * Values.lerp(RideTuning.RIDE_SPEED_WIND, 1.0, quality)
                                               * gear.speed());
    }

    /**
     * Get the difficulty of an action on a wave, from the size of the wave, the wind, the board, its fins, the
     * fatigue and the skill.
     * 
     * @param skill The skill of the action.
     * @param base The difficulty of the action itself, from 0 to 1.
     * @param wave The wave.
     * @return The difficulty, from 0 to 1.
     */
    double getDifficulty(Skill skill, double base, RideWave wave)
    {
        return getDifficulty(skill, base, wave, wave.getHeight());
    }

    /**
     * Get the difficulty of a manoeuvre: a board that turns slower makes it harder.
     * 
     * @param manoeuvre The manoeuvre.
     * @param wave The wave.
     * @return The difficulty, from 0 to 1.
     */
    double getTurnDifficulty(Manoeuvre manoeuvre, RideWave wave)
    {
        final double stiff = RideTuning.MANOEUVRE_DIFFICULTY_TURN * Math.max(0.0, 1.0 - getTurn());
        return getDifficulty(manoeuvre.getSkill(), manoeuvre.getDifficulty() + stiff, wave);
    }

    /**
     * Get the difficulty of a take-off: a board that carries more makes it easier.
     * 
     * @param base The difficulty of the take-off itself, from 0 to 1.
     * @param wave The wave.
     * @param height The height of the wave where it takes the surfer, in meters.
     * @return The difficulty, from 0 to 1.
     */
    public double getStandDifficulty(double base, RideWave wave, double height)
    {
        return getDifficulty(Skill.TAKE_OFF,
                             base - RideTuning.TAKEOFF_GLIDE_EASE * getLength(),
                             wave,
                             height);
    }

    /**
     * Get the difficulty of an action on a wave of some height.
     * 
     * @param skill The skill of the action.
     * @param base The difficulty of the action itself, from 0 to 1.
     * @param wave The wave.
     * @param height Its height, in meters.
     * @return The difficulty, from 0 to 1.
     */
    private double getDifficulty(Skill skill, double base, RideWave wave, double height)
    {
        final double wind = (1.0 - wave.getWind().windowFactor()) / (1.0 - Tuning.FACE_WINDOW_MIN);
        final double size = Math.min(1.0, height / RideTuning.RIDE_HEIGHT_FULL);
        return Curve.clamp(base
                           + RideTuning.RIDE_DIFFICULTY_HEIGHT * size
                           + RideTuning.RIDE_DIFFICULTY_WIND * wind
                           + RideTuning.RIDE_DIFFICULTY_BOARD * (1.0 - getSuit(height))
                           + RideTuning.RIDE_DIFFICULTY_HOLD * (1.0 - gear.hold()) * size
                           + RideTuning.RIDE_DIFFICULTY_FATIGUE * fatigue
                           - RideTuning.RIDE_DIFFICULTY_LEVEL * skills.get(skill),
                           0.0,
                           1.0);
    }
}
