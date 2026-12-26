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

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;

/**
 * What the surfers of the coast hold against the player: a counter for each {@link Regular}, up with each wave stolen
 * from it, down with the days, with the waves left to it, and with its revenge. A surfer that is not in it holds
 * nothing. It never changes: each change gives another one.
 * 
 * @param values The grudge of each surfer that has one, from 0 excluded to 1, by the number of the surfer.
 */
public record Grudges(Map<Integer, Double> values)
{
    /** Nobody holds anything against the player. */
    public static final Grudges NONE = new Grudges(Map.of());

    /**
     * Create the grudges.
     * 
     * @throws IllegalArgumentException If the number of a surfer is negative, or a grudge not from 0 to 1.
     */
    public Grudges
    {
        values.forEach((id, grudge) ->
        {
            Check.range(id.intValue(), 0, CrowdTuning.REGULARS - 1, "surfer");
            Check.part(grudge.doubleValue(), "grudge");
        });
        // in order, so that the same grudges are always written the same
        values = Collections.unmodifiableMap(new TreeMap<>(values));
    }

    /**
     * Get what a surfer holds against the player.
     * 
     * @param regular The surfer.
     * @return The grudge, from 0 for none to 1.
     */
    public double get(Regular regular)
    {
        return values.getOrDefault(Integer.valueOf(regular.id()), Double.valueOf(0.0)).doubleValue();
    }

    /**
     * Get the chance that a surfer spoils the next wave of the player on purpose.
     * 
     * @param regular The surfer.
     * @return The chance, 0 under {@link GrudgeTuning#SPOIL}, then larger with the grudge, up to 1.
     */
    public double getSpoilChance(Regular regular)
    {
        final double over = get(regular) - GrudgeTuning.SPOIL;
        return over < 0.0 ? 0.0 : Curve.mix(GrudgeTuning.SPOIL_CHANCE, 1.0, over / (1.0 - GrudgeTuning.SPOIL));
    }

    /**
     * Get the grudges once the player has stolen a wave.
     * 
     * @param regular The surfer it was the wave of.
     * @return The grudges: the hotter its blood is, the more it minds.
     */
    public Grudges robbed(Regular regular)
    {
        final double hot = Curve.mix(GrudgeTuning.KIND, 2.0 - GrudgeTuning.KIND, regular.temper());
        return change(regular, GrudgeTuning.DROP * hot);
    }

    /**
     * Get the grudges once a surfer forgives something.
     * 
     * @param regular The surfer.
     * @param part What it forgives, over 0.
     * @return The grudges.
     */
    public Grudges eased(Regular regular, double part)
    {
        return change(regular, -part);
    }

    /**
     * Get the grudges on the next day.
     * 
     * @return The grudges, each a little lower.
     */
    public Grudges faded()
    {
        final Map<Integer, Double> next = new TreeMap<>();
        values.forEach((id, grudge) -> put(next, id, grudge.doubleValue() - GrudgeTuning.DAY));
        return new Grudges(next);
    }

    /**
     * Get the grudges with the one of a surfer changed.
     * 
     * @param regular The surfer.
     * @param change The change.
     * @return The grudges.
     */
    private Grudges change(Regular regular, double change)
    {
        final Map<Integer, Double> next = new TreeMap<>(values);
        put(next, Integer.valueOf(regular.id()), get(regular) + change);
        return new Grudges(next);
    }

    /**
     * Put a grudge, or take it away when nothing is left of it.
     * 
     * @param target Where to put it.
     * @param id The number of the surfer.
     * @param grudge The grudge.
     */
    private static void put(Map<Integer, Double> target, Integer id, double grudge)
    {
        if (grudge < GrudgeTuning.LEAST)
        {
            target.remove(id);
        }
        else
        {
            target.put(id, Double.valueOf(Math.min(1.0, grudge)));
        }
    }
}
