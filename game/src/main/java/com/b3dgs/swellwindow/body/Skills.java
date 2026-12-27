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

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * How good the surfer is in each {@link Skill} (REQ-04), and what it changes in the play. The skill of a new game
 * changes nothing; the best one gives what {@link SkillTuning} says.
 * 
 * @param values The value of each skill, from 0 to 1.
 */
public record Skills(Map<Skill, Double> values)
{
    /** Those of a new game. */
    public static final Skills INITIAL = create(Skill::getStart);

    /**
     * Create skills.
     * 
     * @throws IllegalArgumentException If a skill is missing or not from 0 to 1.
     */
    public Skills
    {
        for (final Skill skill : Skill.values())
        {
            final Double value = values.get(skill);
            if (value == null)
            {
                throw new IllegalArgumentException("no value for " + skill);
            }
            Character.checkPart(value.doubleValue(), 0.0, skill.name());
        }
        values = Collections.unmodifiableMap(new EnumMap<>(values));
    }

    /**
     * Get the skills of a surfer as good in all of them. Its endurance is never under the one of a new game.
     * 
     * @param level The technical level, from 0 to 1.
     * @return The skills.
     * @throws IllegalArgumentException If the level is not from 0 to 1.
     */
    public static Skills of(double level)
    {
        return create(skill -> level).with(Skill.ENDURANCE, Math.max(level, Skill.ENDURANCE.getStart()));
    }

    /**
     * Create skills.
     * 
     * @param value Gives the value of each.
     * @return The skills.
     * @throws IllegalArgumentException If one is not from 0 to 1.
     */
    public static Skills create(ToDoubleFunction<Skill> value)
    {
        final Map<Skill, Double> values = new EnumMap<>(Skill.class);
        for (final Skill skill : Skill.values())
        {
            values.put(skill, Double.valueOf(value.applyAsDouble(skill)));
        }
        return new Skills(values);
    }

    /**
     * Get a skill.
     * 
     * @param skill The skill.
     * @return Its value, from 0 to 1.
     */
    public double get(Skill skill)
    {
        return values.get(skill).doubleValue();
    }

    /**
     * Get the same skills but one.
     * 
     * @param skill The skill.
     * @param value Its value, from 0 to 1.
     * @return The skills.
     * @throws IllegalArgumentException If the value is not from 0 to 1.
     */
    public Skills with(Skill skill, double value)
    {
        return create(each -> each == skill ? value : get(each));
    }

    /**
     * Get the skills after some practice. Each rises by a part of what is left up to 1, the same whatever comes first,
     * so less and less.
     * 
     * @param practice Gives the part of each, without unit, zero or more.
     * @return The skills.
     */
    Skills trained(ToDoubleFunction<Skill> practice)
    {
        return create(skill -> get(skill) - (1.0 - get(skill)) * Math.expm1(-practice.applyAsDouble(skill)));
    }

    /**
     * Get the skills after one more day too many without a session: they fade, never under those of a new game.
     * 
     * @return The skills.
     */
    public Skills faded()
    {
        return create(this::faded);
    }

    /**
     * Get a skill after one more day too many without a session.
     * 
     * @param skill The skill.
     * @return Its value, never under the one of a new game nor over the one it has.
     */
    private double faded(Skill skill)
    {
        final double value = get(skill);
        final double floor = Math.min(value, skill.getStart());
        final double less = value - ProgressTuning.FADE_DAY;
        return less < floor ? floor : less;
    }

    /**
     * Get the technical level, that opens the manoeuvres: the mean of the take-off, of the riding and of {@link
     * ProgressTuning#LEVEL_TURNS} turns, the best ones, so that none seldom offered holds it back.
     * 
     * @return The level, from 0 to 1, exactly the one of the skills when they are the same.
     */
    public double getLevel()
    {
        final double first = get(Skill.TAKE_OFF);
        final double turns = Stream.of(Skill.values())
                                   .filter(Skill::isTurn)
                                   .mapToDouble(skill -> first - get(skill))
                                   .sorted()
                                   .limit(ProgressTuning.LEVEL_TURNS)
                                   .sum();
        return first + (get(Skill.RIDING) - first - turns) / (2.0 + ProgressTuning.LEVEL_TURNS);
    }

    /**
     * Get what a skill gives, from nothing for the one of a new game to all for the best.
     * 
     * @param skill The skill.
     * @param best What the best skill gives, 1 being nothing.
     * @return The factor.
     */
    private double give(Skill skill, double best)
    {
        final double start = skill.getStart();
        return Values.lerp(1.0, best, Curve.clamp((get(skill) - start) / (1.0 - start), 0.0, 1.0));
    }

    /**
     * Get the width of the window of the timed actions of a skill.
     * 
     * @param skill The skill: the take-off, the dive or a manoeuvre.
     * @return The factor, 1 or more.
     */
    public double getWindow(Skill skill)
    {
        return give(skill, SkillTuning.WINDOW);
    }

    /**
     * Get what is left to pay of the energy, or of the breath, that the actions of a skill cost.
     * 
     * @param skill The skill.
     * @return The factor, 1 or less.
     */
    public double getEffort(Skill skill)
    {
        return give(skill, skill.getEffort());
    }

    /**
     * Get how wide the manoeuvres of a skill are.
     * 
     * @param skill The skill.
     * @return The factor, 1 or more.
     */
    public double getWidth(Skill skill)
    {
        return give(skill, SkillTuning.WIDTH);
    }

    /**
     * Get the speed of the paddling.
     * 
     * @return The factor, 1 or more.
     */
    public double getPaddle()
    {
        return give(Skill.PADDLING, SkillTuning.PADDLE);
    }

    /**
     * Get the speed to a side in the foam and on a swell.
     * 
     * @return The factor, 1 or more.
     */
    public double getSide()
    {
        return give(Skill.RIDING, SkillTuning.SIDE);
    }

    /**
     * Get the longest time a press of a take-off waits for the wave.
     * 
     * @return The time before the best moment, in seconds, 0 for the skill of a new game.
     */
    public double getPatience()
    {
        return SkillTuning.PATIENCE_SECONDS * (give(Skill.TAKE_OFF, 2.0) - 1.0);
    }

    /**
     * Get the size of the tank of the endurance.
     * 
     * @return The size, in points of energy.
     */
    public double getTank()
    {
        return Values.lerp(Tuning.CAREER_TANK_MIN, Tuning.CAREER_TANK_MAX, get(Skill.ENDURANCE));
    }

    /**
     * Get the size of the breath.
     * 
     * @return The size, in points.
     */
    public double getBreath()
    {
        return BreathTuning.BREATH_TANK * give(Skill.BREATH, SkillTuning.BREATH);
    }
}
