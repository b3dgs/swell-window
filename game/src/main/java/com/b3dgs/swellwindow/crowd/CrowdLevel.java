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

/**
 * How crowded the water of a spot is, from nobody to the most.
 */
public enum CrowdLevel
{
    /** Nobody. */
    NOBODY("nobody", 0),
    /** One surfer or two. */
    QUIET("quiet", 2),
    /** A few surfers, and waves for all. */
    SOME("some", 5),
    /** Waves to share. */
    BUSY("busy", 8),
    /** As many as the spot can take. */
    PACKED("packed", CrowdTuning.SURFERS);

    /** Start of the keys of the names in the strings. */
    private static final String KEY_START = "crowd.";

    /** The key of the name. */
    private final String key;
    /** The most surfers. */
    private final int most;

    /**
     * Create a level.
     * 
     * @param key The key of the name, without its start.
     * @param most The most surfers.
     */
    CrowdLevel(String key, int most)
    {
        this.key = KEY_START + key;
        this.most = most;
    }

    /**
     * Get the level of a number of surfers.
     * 
     * @param surfers The number of surfers.
     * @return The level.
     */
    public static CrowdLevel of(int surfers)
    {
        CrowdLevel level = NOBODY;
        for (final CrowdLevel next : values())
        {
            if (surfers > level.most)
            {
                level = next;
            }
        }
        return level;
    }

    /**
     * Get the key of the name in the strings.
     * 
     * @return The key.
     */
    public String getKey()
    {
        return key;
    }
}
