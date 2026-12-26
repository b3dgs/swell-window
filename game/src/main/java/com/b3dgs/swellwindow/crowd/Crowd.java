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
package com.b3dgs.swellwindow.crowd;

import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Check;

/**
 * Who is at a spot at a time, the player left out. Nobody is drawn by it: it only counts.
 * 
 * @param spot The spot.
 * @param surfers The number of other surfers in the water, from 0 to {@link CrowdTuning#SURFERS}.
 * @param skill The mean skill of these surfers, from 0 to 1, 0 without any.
 * @param quality The quality of the waves of the best bank of the spot, from 0 to 1.
 * @param bathers The number of bathers, on the sand and in the water, from 0 to {@link CrowdTuning#BATHERS}.
 */
public record Crowd(Spot spot, int surfers, double skill, double quality, int bathers)
{
    /**
     * Create a crowd.
     * 
     * @throws IllegalArgumentException If a value is out of its bounds.
     */
    public Crowd
    {
        Check.range(surfers, 0, CrowdTuning.SURFERS, "surfers");
        Check.part(skill, "skill");
        Check.part(quality, "quality");
        Check.range(bathers, 0, CrowdTuning.BATHERS, "bathers");
    }

    /**
     * Get how crowded the water is.
     * 
     * @return The level, for a word or an icon.
     */
    public CrowdLevel getLevel()
    {
        return CrowdLevel.of(surfers);
    }

    /**
     * Check if the session is worth a look from the sand: good waves, and enough good surfers on them.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isShow()
    {
        return surfers >= CrowdTuning.SHOW_SURFERS
               && skill >= CrowdTuning.SHOW_SKILL
               && quality >= CrowdTuning.SHOW_QUALITY;
    }
}
