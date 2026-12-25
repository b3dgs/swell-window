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
package com.b3dgs.swellwindow.body;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The character of the player on a day. Its level and its endurance rise with the sessions and fade without any, as
 * {@link ProgressTuning} says. The effect of the height and of the weight is TO BE DEFINED: nothing changes them yet.
 * 
 * @param height The height, in meters.
 * @param weight The weight, in kilograms.
 * @param level The technical level, from 0 to 1.
 * @param endurance The endurance, from 0 to 1: the size of its tank.
 * @param form The form of the day, from {@link Tuning#CAREER_FORM_FLOOR} to 1: how full the tank starts.
 * @param money The money, in units of the currency of the game.
 * @param leaveDays The leave days left this year.
 */
public record Character(double height,
                        double weight,
                        double level,
                        double endurance,
                        double form,
                        int money,
                        int leaveDays)
{
    /** Seconds in a minute. */
    private static final double SECONDS_PER_MINUTE = 60.0;

    /**
     * Create a character.
     * 
     * @throws IllegalArgumentException If the height or the weight is not over zero, if the level, the endurance or the
     *             form is out of its bounds, or if the money or the leave days are negative.
     */
    public Character
    {
        Check.strictlyPositive(height, "height");
        Check.strictlyPositive(weight, "weight");
        checkPart(level, 0.0, "level");
        checkPart(endurance, 0.0, "endurance");
        checkPart(form, Tuning.CAREER_FORM_FLOOR, "form");
        Check.range(money, 0, Integer.MAX_VALUE, "money");
        Check.range(leaveDays, 0, Integer.MAX_VALUE, "leaveDays");
    }

    /**
     * Get the character of a new game.
     * 
     * @return The character.
     */
    public static Character initial()
    {
        return new Character(Tuning.CAREER_HEIGHT,
                             Tuning.CAREER_WEIGHT,
                             Tuning.CAREER_LEVEL,
                             Tuning.CAREER_ENDURANCE,
                             Tuning.CAREER_FORM,
                             Tuning.CAREER_MONEY,
                             Tuning.CAREER_LEAVE_START);
    }

    /**
     * Check a part of a whole.
     * 
     * @param value The part.
     * @param min The lowest part, included.
     * @param name The name of the part, for the message.
     * @throws IllegalArgumentException If the part is not from the lowest one to 1.
     */
    public static void checkPart(double value, double min, String name)
    {
        if (Check.finite(value, name) < min || value > 1.0)
        {
            throw new IllegalArgumentException(name + " is not from " + min + " to 1: " + value);
        }
    }

    /**
     * Get the size of the tank of the endurance.
     * 
     * @return The size, in points of energy.
     */
    public double tank()
    {
        return Curve.mix(Tuning.CAREER_TANK_MIN, Tuning.CAREER_TANK_MAX, endurance);
    }

    /**
     * Get the character after a tiring day.
     * 
     * @param fatigue The form lost, as a part of the best, zero or more.
     * @return The character, its form no lower than the floor.
     * @throws IllegalArgumentException If the fatigue is negative or not finite.
     */
    public Character tired(double fatigue)
    {
        return withForm(form - Check.positive(fatigue, "fatigue"));
    }

    /**
     * Get the character after a day of rest.
     * 
     * @return The character, its form no higher than the best.
     */
    public Character rested()
    {
        return withForm(form + Tuning.CAREER_REST);
    }

    /**
     * Get the character after a paid work day.
     * 
     * @return The character.
     */
    public Character paid()
    {
        return earned(Tuning.CAREER_PAY);
    }

    /**
     * Get the character after it sold something.
     * 
     * @param price The price, in units of the currency.
     * @return The character.
     * @throws IllegalArgumentException If the price is negative.
     */
    public Character earned(int price)
    {
        final int more = money + Check.range(price, 0, Integer.MAX_VALUE, "sale");
        return new Character(height, weight, level, endurance, form, more, leaveDays);
    }

    /**
     * Get the character after it bought something.
     * 
     * @param price The price, the money at most.
     * @return The character.
     * @throws IllegalArgumentException If the price is negative or over the money.
     */
    public Character spent(int price)
    {
        final int left = money - Check.range(price, 0, money, "price");
        return new Character(height, weight, level, endurance, form, left, leaveDays);
    }

    /**
     * Get the character with other leave days.
     * 
     * @param days The leave days left.
     * @return The character.
     * @throws IllegalArgumentException If the days are negative.
     */
    public Character withLeaveDays(int days)
    {
        return new Character(height, weight, level, endurance, form, money, days);
    }

    /**
     * Get the character with another technical level.
     * 
     * @param newLevel The level, from 0 to 1.
     * @return The character.
     * @throws IllegalArgumentException If the level is out of its bounds.
     */
    public Character withLevel(double newLevel)
    {
        return withSkills(newLevel, endurance);
    }

    /**
     * Get the character after what it did in a session: the level rises with the waves and the manoeuvres, the
     * endurance with the time in the water, each by a part of what is left up to 1.
     * 
     * @param waves The waves ridden.
     * @param manoeuvres The manoeuvres done.
     * @param seconds The time in the water, in seconds.
     * @return The character.
     * @throws IllegalArgumentException If a number is negative or not finite.
     */
    public Character trained(int waves, int manoeuvres, double seconds)
    {
        return withSkills(raise(level, getPractice(waves, manoeuvres)), raise(endurance, getEffort(seconds)));
    }

    /**
     * Get the character as it was before what it did in a session, never under the one of a new game.
     * 
     * @param waves The waves ridden.
     * @param manoeuvres The manoeuvres done.
     * @param seconds The time in the water, in seconds.
     * @return The character.
     * @throws IllegalArgumentException If a number is negative or not finite.
     */
    public Character untrained(int waves, int manoeuvres, double seconds)
    {
        return withSkills(lower(level, raise(level, -getPractice(waves, manoeuvres)), Tuning.CAREER_LEVEL),
                          lower(endurance, raise(endurance, -getEffort(seconds)), Tuning.CAREER_ENDURANCE));
    }

    /**
     * Get the character after one more day too many without a session: its level and its endurance fade, never under
     * those of a new game.
     * 
     * @return The character.
     */
    public Character faded()
    {
        return withSkills(lower(level, level - ProgressTuning.FADE_DAY, Tuning.CAREER_LEVEL),
                          lower(endurance, endurance - ProgressTuning.FADE_DAY, Tuning.CAREER_ENDURANCE));
    }

    /**
     * Get what waves and manoeuvres teach.
     * 
     * @param waves The waves ridden.
     * @param manoeuvres The manoeuvres done.
     * @return The practice, without unit.
     */
    private static double getPractice(int waves, int manoeuvres)
    {
        return ProgressTuning.LEVEL_WAVE * Check.range(waves, 0, Integer.MAX_VALUE, "waves")
               + ProgressTuning.LEVEL_MANOEUVRE * Check.range(manoeuvres, 0, Integer.MAX_VALUE, "manoeuvres");
    }

    /**
     * Get what the time in the water gives.
     * 
     * @param seconds The time, in seconds.
     * @return The effort, without unit.
     */
    private static double getEffort(double seconds)
    {
        return ProgressTuning.ENDURANCE_MINUTE * Check.positive(seconds, "seconds") / SECONDS_PER_MINUTE;
    }

    /**
     * Raise a skill by a part of what is left up to 1, the same whatever comes first.
     * 
     * @param skill The skill, from 0 to 1.
     * @param amount The part, negative to take it back.
     * @return The skill, up to 1.
     */
    private static double raise(double skill, double amount)
    {
        return skill - (1.0 - skill) * Math.expm1(-amount);
    }

    /**
     * Lower a skill, never under a floor unless it is there already.
     * 
     * @param skill The skill, from 0 to 1.
     * @param wanted The skill wanted.
     * @param floor The floor.
     * @return The skill.
     */
    private static double lower(double skill, double wanted, double floor)
    {
        final double capped = Math.min(skill, floor);
        return capped < wanted ? wanted : capped;
    }

    /**
     * Get the character with another level and another endurance.
     * 
     * @param newLevel The level, from 0 to 1.
     * @param newEndurance The endurance, from 0 to 1.
     * @return The character.
     */
    private Character withSkills(double newLevel, double newEndurance)
    {
        return new Character(height, weight, newLevel, newEndurance, form, money, leaveDays);
    }

    /**
     * Get the character with another form.
     * 
     * @param value The form, brought back within its bounds.
     * @return The character.
     */
    private Character withForm(double value)
    {
        final double bounded = Curve.clamp(value, Tuning.CAREER_FORM_FLOOR, 1.0);
        return new Character(height, weight, level, endurance, bounded, money, leaveDays);
    }
}
