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
package com.b3dgs.swellwindow.screen.report;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.career.CareerProgress;
import com.b3dgs.swellwindow.career.CareerReport;

/**
 * What a session gave to a skill, in points of experience: a hundred of them for one percent of the skill.
 * 
 * @param skill The skill.
 * @param from Its value before the session, from 0 to 1.
 * @param to Its value after it, from 0 to 1.
 * @param points The points, over 0.
 */
record ReportGain(Skill skill, double from, double to, int points)
{
    /**
     * Get what a session gave.
     * 
     * @param report The session.
     * @return The skills that gained a point at least, the one that gained most first, none if nothing is kept of it.
     */
    static List<ReportGain> of(CareerReport report)
    {
        final List<ReportGain> gains = new ArrayList<>();
        final CareerProgress progress = report.progress();
        if (progress != null)
        {
            for (final Skill skill : progress.getRisen())
            {
                final int points = (int) Math.round(progress.getGain(skill) / ReportTuning.POINT);
                if (points > 0)
                {
                    gains.add(new ReportGain(skill,
                                             progress.before().get(skill),
                                             progress.after().get(skill),
                                             points));
                }
            }
        }
        return Collections.unmodifiableList(gains);
    }

    /**
     * Get the points shown at a time.
     * 
     * @param part The part of the way, from 0 to 1.
     * @return The points, all of them at the end.
     */
    int getPoints(double part)
    {
        return (int) Math.round(points * part);
    }
}
