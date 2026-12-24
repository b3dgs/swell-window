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
package com.b3dgs.swellwindow.screen.gear;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearStack;

/**
 * What a player can take of a kind to the next session: one of the pieces owned, the same ones being a single choice,
 * or none if a session can start without.
 */
public final class GearOptions
{
    /** The kind. */
    private final GearKind kind;
    /** The game. */
    private final Career career;
    /** The pieces, those that are the same together. */
    private final List<GearStack> stacks;

    /**
     * Create the choices, with the pieces owned now.
     * 
     * @param kind The kind.
     * @param career The game.
     */
    public GearOptions(GearKind kind, Career career)
    {
        super();
        this.kind = kind;
        this.career = career;
        stacks = career.getGear().getStacks(kind);
    }

    /**
     * Get the kind.
     * 
     * @return The kind.
     */
    public GearKind getKind()
    {
        return kind;
    }

    /**
     * Get the model most surfers take in the water of the day, to show a kind of which none is taken.
     * 
     * @return The model.
     */
    public GearModel getUsual()
    {
        return GearShelf.getUsual(kind, career.getWater());
    }

    /**
     * Get the choices.
     * 
     * @return The pieces, then an empty one if none can be taken, at least one choice.
     */
    public List<Optional<GearStack>> getAll()
    {
        final List<Optional<GearStack>> all = new ArrayList<>();
        stacks.forEach(stack -> all.add(Optional.of(stack)));
        if (stacks.isEmpty() || !kind.isNeeded())
        {
            all.add(Optional.empty());
        }
        return all;
    }

    /**
     * Get the choice of the player.
     * 
     * @return The pieces among which is the one chosen, empty without any.
     */
    public Optional<GearStack> getChosen()
    {
        return stacks.stream().filter(stack -> career.getGear().isChosen(stack.item())).findFirst();
    }

    /**
     * Get the rank of the choice of the player.
     * 
     * @return The rank, in the order of all the choices.
     */
    public int getRank()
    {
        return getChosen().map(stack -> Integer.valueOf(stacks.indexOf(stack)))
                          .orElse(Integer.valueOf(stacks.size()))
                          .intValue();
    }

    /**
     * Choose for the next sessions.
     * 
     * @param rank The rank, in the order of all the choices.
     */
    public void choose(int rank)
    {
        final Optional<GearItem> item = getAll().get(rank).map(GearStack::item);
        if (item.isPresent())
        {
            career.choose(item.get());
        }
        else if (!kind.isNeeded())
        {
            career.leave(kind);
        }
    }
}
