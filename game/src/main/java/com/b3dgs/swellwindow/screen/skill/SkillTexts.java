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
package com.b3dgs.swellwindow.screen.skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.career.CareerProgress;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Rider;
import com.b3dgs.swellwindow.settings.ScreenTexts;

/**
 * The texts of the skills: their names, their values, what each gives now, what raises it and what it is for.
 */
public final class SkillTexts
{
    /** Percents in a whole. */
    private static final double PERCENT = 100.0;
    /** Smallest gain written, from 0 to 1: under it, its one decimal is 0. */
    private static final double READ = 0.0005;
    /** Decimals of a factor. */
    private static final int DECIMALS = 2;
    /** Start of the keys of what a skill gives now. */
    private static final String NOW = "skill-now.";
    /** Start of the keys of what raises a skill. */
    private static final String RAISED = "skill-raised.";
    /** Start of the keys of what a skill is for. */
    private static final String GIVES = "skill-gives.";
    /** End of the keys of what all the manoeuvres share. */
    private static final String MANOEUVRE = "manoeuvre";
    /** End of the keys of the technical level. */
    private static final String LEVEL = "level";

    /** The texts. */
    private final ScreenTexts texts;

    /**
     * Create the texts.
     * 
     * @param texts The texts of the screens.
     */
    public SkillTexts(ScreenTexts texts)
    {
        super();
        this.texts = texts;
    }

    /**
     * Get the manoeuvre of a skill.
     * 
     * @param skill The skill.
     * @return The manoeuvre, empty for the skill of something else.
     */
    static Optional<Manoeuvre> getManoeuvre(Skill skill)
    {
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            if (manoeuvre.getSkill() == skill)
            {
                return Optional.of(manoeuvre);
            }
        }
        return Optional.empty();
    }

    /**
     * Get the name of a skill.
     * 
     * @param skill The skill.
     * @return The name.
     */
    public String getName(Skill skill)
    {
        return getManoeuvre(skill).map(manoeuvre -> texts.get(MANOEUVRE, manoeuvre))
                                  .orElseGet(() -> texts.get("skill", skill));
    }

    /**
     * Get the name of the technical level.
     * 
     * @return The name.
     */
    String getLevelName()
    {
        return texts.get("skill." + LEVEL);
    }

    /**
     * Get a value, with a decimal: a session gives about one percent.
     * 
     * @param value The value, from 0 to 1.
     * @return The text, in percent.
     */
    private String getPercent(double value)
    {
        return texts.unit("percent", value * PERCENT, 1);
    }

    /**
     * Check if a gain is large enough to be written.
     * 
     * @param gain The gain, from 0 to 1.
     * @return <code>true</code> if so.
     */
    private static boolean isRead(double gain)
    {
        return gain >= READ;
    }

    /**
     * Get a value and what it gained.
     * 
     * @param value The value, from 0 to 1.
     * @param gain What it gained, from 0 to 1.
     * @return The text, without the gain if it is too small to be read.
     */
    String getValue(double value, double gain)
    {
        final String text = getPercent(value);
        return isRead(gain) ? text + " (+" + texts.number(gain * PERCENT, 1) + ")" : text;
    }

    /**
     * Get the skills that gained most in a session, as many as a line can hold.
     * 
     * @param progress What the session changed.
     * @param most The most skills told.
     * @param length The longest text, in characters.
     * @return The text, empty if none gained enough to be read.
     */
    public String getGains(CareerProgress progress, int most, int length)
    {
        final List<String> gains = new ArrayList<>();
        int left = length;
        for (final Skill skill : progress.getRisen())
        {
            final double gain = progress.getGain(skill);
            final String text = texts.get("log.gain", getName(skill), getPercent(gain));
            left -= text.length() + (gains.isEmpty() ? 0 : 2);
            if (gains.size() < most && left >= 0 && isRead(gain))
            {
                gains.add(text);
            }
        }
        return String.join(", ", gains);
    }

    /**
     * Get a factor.
     * 
     * @param factor The factor.
     * @return The text.
     */
    private String getFactor(double factor)
    {
        return texts.number(factor, DECIMALS);
    }

    /**
     * Get what a skill gives now.
     * 
     * @param skill The skill.
     * @param skills The skills.
     * @return The text, or the level that opens a manoeuvre still closed.
     */
    String getNow(Skill skill, Skills skills)
    {
        final Optional<Manoeuvre> closed = getClosed(skill, skills);
        if (closed.isPresent())
        {
            return texts.get(NOW + "closed", texts.percent(closed.get().getLevel()));
        }
        return switch (skill)
        {
            case RIDING -> texts.get(NOW + "riding", getFactor(Rider.getSpeed(skills)), getFactor(skills.getSide()));
            case PADDLING -> texts.get(NOW + "paddling",
                                       getFactor(skills.getPaddle()),
                                       getFactor(skills.getEffort(skill)));
            case ENDURANCE, BREATH ->
            {
                final double size = skill == Skill.BREATH ? skills.getBreath() : skills.getTank();
                yield texts.get(NOW + "size", texts.number(size, 0));
            }
            default -> texts.get(NOW + "window",
                                 getFactor(skills.getWindow(skill)),
                                 getFactor(skills.getEffort(skill)));
        };
    }

    /**
     * Get the manoeuvre of a skill if the technical level does not open it yet.
     * 
     * @param skill The skill.
     * @param skills The skills.
     * @return The manoeuvre, empty if it can be tried and for the skill of something else.
     */
    static Optional<Manoeuvre> getClosed(Skill skill, Skills skills)
    {
        return getManoeuvre(skill).filter(manoeuvre -> skills.getLevel() < manoeuvre.getLevel());
    }

    /**
     * Get what the technical level opens next.
     * 
     * @param skills The skills.
     * @return The text.
     */
    String getNext(Skills skills)
    {
        return CareerProgress.getNext(skills)
                             .map(next -> texts.get(NOW + "next",
                                                    texts.get(MANOEUVRE, next),
                                                    texts.percent(next.getLevel())))
                             .orElseGet(() -> texts.get(NOW + "all"));
    }

    /**
     * Get what raises a skill, then what it is for.
     * 
     * @param skill The skill.
     * @return The lines.
     */
    List<String> getDetail(Skill skill)
    {
        return getDetail(getManoeuvre(skill).isPresent() ? MANOEUVRE : ScreenTexts.id(skill));
    }

    /**
     * Get what raises the technical level, then what it is for.
     * 
     * @return The lines.
     */
    List<String> getLevelDetail()
    {
        return getDetail(LEVEL);
    }

    /**
     * Get what raises something, then what it is for.
     * 
     * @param id The end of the keys.
     * @return The lines.
     */
    private List<String> getDetail(String id)
    {
        return List.of(texts.get(RAISED + id), texts.get(GIVES + id));
    }
}
