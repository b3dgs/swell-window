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
package com.b3dgs.swellwindow.gear;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The equipment taken to a session: one piece of each kind at most.
 * 
 * @param items The pieces, by kind.
 */
public record GearSet(Map<GearKind, GearItem> items)
{
    /**
     * Create an equipment.
     * 
     * @throws IllegalArgumentException If a piece is not of its kind.
     */
    public GearSet
    {
        final Map<GearKind, GearItem> copy = new EnumMap<>(GearKind.class);
        copy.putAll(items);
        copy.forEach(GearSet::check);
        items = Collections.unmodifiableMap(copy);
    }

    /**
     * Check the kind of a piece.
     * 
     * @param kind The kind asked.
     * @param item The piece.
     * @throws IllegalArgumentException If the piece is of another kind.
     */
    private static void check(GearKind kind, GearItem item)
    {
        if (item.getKind() != kind)
        {
            throw new IllegalArgumentException(item + " is not a " + kind);
        }
    }

    /**
     * Create an equipment.
     * 
     * @param items The pieces, the last one of each kind is kept.
     * @return The equipment.
     */
    static GearSet of(Collection<GearItem> items)
    {
        final Map<GearKind, GearItem> chosen = new EnumMap<>(GearKind.class);
        items.forEach(item -> chosen.put(item.getKind(), item));
        return new GearSet(chosen);
    }

    /**
     * Create a complete equipment in a new state: the board with three fins, the usual leash and the right wax.
     * 
     * @param board The board.
     * @param suit The wetsuit.
     * @param water The water temperature, in degrees Celsius.
     * @return The equipment.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public static GearSet complete(Board board, Wetsuit suit, double water)
    {
        final List<GearItem> items = new ArrayList<>();
        for (final GearModel model : List.of(board, suit, FinSetup.THRUSTER, Leash.STANDARD, Wax.forWater(water)))
        {
            items.add(new GearItem(items.size() + 1, GearPiece.of(model), 1.0));
        }
        return of(items);
    }

    /**
     * Get the piece of a kind.
     * 
     * @param kind The kind.
     * @return The piece, empty without one.
     */
    public Optional<GearItem> get(GearKind kind)
    {
        return Optional.ofNullable(items.get(kind));
    }

    /**
     * Get what the piece of a kind is.
     * 
     * @param <M> The type of the models of the kind.
     * @param kind The kind.
     * @param type The type of the models of the kind.
     * @return The model, empty without a piece of this kind.
     */
    public <M extends GearModel> Optional<M> getModel(GearKind kind, Class<M> type)
    {
        return get(kind).map(GearItem::getModel).map(type::cast);
    }

    /**
     * Get the board.
     * 
     * @return The shape of the board, empty without one.
     */
    public Optional<Board> getBoard()
    {
        return getModel(GearKind.BOARD, Board.class);
    }

    /**
     * Get the wetsuit.
     * 
     * @return The model of the wetsuit, empty without one.
     */
    public Optional<Wetsuit> getSuit()
    {
        return getModel(GearKind.SUIT, Wetsuit.class);
    }

    /**
     * Check if there is a piece of a kind.
     * 
     * @param kind The kind.
     * @return <code>true</code> with one, <code>false</code> without.
     */
    public boolean has(GearKind kind)
    {
        return items.containsKey(kind);
    }

    /**
     * Take a piece, in place of the one of its kind.
     * 
     * @param item The piece.
     * @return The equipment with it.
     */
    public GearSet with(GearItem item)
    {
        final Map<GearKind, GearItem> changed = new EnumMap<>(GearKind.class);
        changed.putAll(items);
        changed.put(item.getKind(), item);
        return new GearSet(changed);
    }

    /**
     * Leave the piece of a kind.
     * 
     * @param kind The kind.
     * @return The equipment without it.
     */
    public GearSet without(GearKind kind)
    {
        final Map<GearKind, GearItem> changed = new EnumMap<>(GearKind.class);
        changed.putAll(items);
        changed.remove(kind);
        return new GearSet(changed);
    }
}
