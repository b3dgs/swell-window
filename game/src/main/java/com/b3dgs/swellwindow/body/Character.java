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
 * The character of the player on a day. Its skills rise with the sessions and fade without any, as {@link
 * ProgressTuning} says. The effect of the height and of the weight is TO BE DEFINED: nothing changes them yet.
 * 
 * @param height The height, in meters.
 * @param weight The weight, in kilograms.
 * @param skills How good it is in each field.
 * @param form The form of the day, from {@link Tuning#CAREER_FORM_FLOOR} to 1: how full the tank starts.
 * @param money The money, in units of the currency of the game.
 * @param leaveDays The leave days left this year.
 */
public record Character(double height,
                        double weight,
                        Skills skills,
                        double form,
                        int money,
                        int leaveDays)
{
    /**
     * Create a character.
     * 
     * @throws IllegalArgumentException If the height or the weight is not over zero, if the form is out of its
     *             bounds, or if the money or the leave days are negative.
     */
    public Character
    {
        Check.strictlyPositive(height, "height");
        Check.strictlyPositive(weight, "weight");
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
                             Skills.INITIAL,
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
        return new Character(height, weight, skills, form, more, leaveDays);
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
        return new Character(height, weight, skills, form, left, leaveDays);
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
        return new Character(height, weight, skills, form, money, days);
    }

    /**
     * Get the character with other skills.
     * 
     * @param others The skills.
     * @return The character.
     */
    public Character withSkills(Skills others)
    {
        return new Character(height, weight, others, form, money, leaveDays);
    }

    /**
     * Get the character after one more day too many without a session: its skills fade.
     * 
     * @return The character.
     */
    public Character faded()
    {
        return withSkills(skills.faded());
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
        return new Character(height, weight, skills, bounded, money, leaveDays);
    }
}
