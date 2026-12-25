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
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * The equipment a surfer owns, several pieces of a kind, and the one chosen for the next session: it stays the same
 * from a session to the next until the player changes it.
 * 
 * @param items The pieces owned, the oldest first, with a wetsuit at least.
 * @param chosen The numbers of those chosen, one of each kind at most. A surfer who owns a board always takes one.
 */
public record Gear(List<GearItem> items, Set<Integer> chosen)
{
    /**
     * Create the equipment owned.
     * 
     * @throws IllegalArgumentException If two pieces have the same number, one chosen is not owned or not alone of its
     *             kind, or a board owned or a wetsuit is not chosen.
     */
    public Gear
    {
        items = List.copyOf(items);
        // in order, so that the same choice is always written the same
        chosen = Collections.unmodifiableSet(new TreeSet<>(chosen));
        final Set<Integer> ids = new HashSet<>();
        items.forEach(item -> ids.add(Integer.valueOf(item.id())));
        final GearSet set = select(items, chosen);
        if (ids.size() != items.size() || set.items().size() != chosen.size())
        {
            throw new IllegalArgumentException("pieces mixed up: " + items + " " + chosen);
        }
        final boolean bare = !set.has(GearKind.BOARD) && !getAll(items, GearKind.BOARD).isEmpty();
        if (bare || !set.has(GearKind.SUIT))
        {
            throw new IllegalArgumentException("a suit and a board owned are to be chosen: " + items + chosen);
        }
    }

    /**
     * Get the equipment of a new game.
     * 
     * @param water The water temperature of the first day, in degrees Celsius.
     * @return The equipment, complete and new.
     */
    public static Gear initial(double water)
    {
        return of(GearTuning.GEAR_BOARDS, GearTuning.GEAR_SUITS, water);
    }

    /**
     * Create a complete equipment in a new state: with the boards and the wetsuits, three fins, the usual leash and
     * some bars of the wax of the water. The first board and the suit nearest to the one of the water are chosen.
     * 
     * @param boards The boards, one at least.
     * @param suits The wetsuits, one at least.
     * @param water The water temperature, in degrees Celsius.
     * @return The equipment.
     * @throws IllegalArgumentException If there is no wetsuit.
     */
    public static Gear of(Collection<Board> boards, Collection<Wetsuit> suits, double water)
    {
        final List<GearModel> models = new ArrayList<>(boards);
        models.add(FinSetup.THRUSTER);
        models.add(Leash.STANDARD);
        models.addAll(Collections.nCopies(GearTuning.WAX_START, Wax.forWater(water)));
        models.addAll(suits);

        final List<GearItem> items = new ArrayList<>();
        models.forEach(model -> items.add(new GearItem(items.size() + 1, GearPiece.of(model), 1.0)));

        final Set<Integer> chosen = new TreeSet<>();
        for (final GearKind kind : GearKind.values())
        {
            final List<GearItem> owned = getAll(items, kind);
            final Optional<GearItem> first = kind == GearKind.SUIT ? getNearest(owned, water)
                                                                   : owned.stream().findFirst();
            first.ifPresent(item -> chosen.add(Integer.valueOf(item.id())));
        }
        return new Gear(items, chosen);
    }

    /**
     * Get the pieces of a kind.
     * 
     * @param items The pieces.
     * @param kind The kind.
     * @return Those of the kind, in the same order.
     */
    private static List<GearItem> getAll(List<GearItem> items, GearKind kind)
    {
        final List<GearItem> found = new ArrayList<>(items);
        found.removeIf(item -> item.getKind() != kind);
        return found;
    }

    /**
     * Get the pieces chosen.
     * 
     * @param items The pieces.
     * @param chosen The numbers of those chosen.
     * @return The equipment.
     */
    private static GearSet select(List<GearItem> items, Set<Integer> chosen)
    {
        final List<GearItem> taken = new ArrayList<>(items);
        taken.removeIf(item -> !chosen.contains(Integer.valueOf(item.id())));
        return GearSet.of(taken);
    }

    /**
     * Get the suit nearest to the one of the water.
     * 
     * @param suits The suits.
     * @param water The water temperature, in degrees Celsius.
     * @return The suit, the thickest then the newest of those as near, empty without suit.
     */
    static Optional<GearItem> getNearest(List<GearItem> suits, double water)
    {
        return suits.stream()
                    .min(Comparator.comparingInt((GearItem item) -> getDistance(item.getModel(), water))
                                   .thenComparing(item -> item.getModel().ordinal(), Comparator.reverseOrder())
                                   .thenComparing(GearItem::state, Comparator.reverseOrder()));
    }

    /**
     * Get the pieces owned of a kind.
     * 
     * @param kind The kind.
     * @return The pieces, the oldest first.
     */
    public List<GearItem> getItems(GearKind kind)
    {
        return Collections.unmodifiableList(getAll(items, kind));
    }

    /**
     * Get the pieces owned of a kind, those that a player cannot tell from each other together.
     * 
     * @param kind The kind.
     * @return The pieces, in the order of their models, the best state of each first.
     */
    public List<GearStack> getStacks(GearKind kind)
    {
        final List<GearStack> stacks = new ArrayList<>();
        for (final GearItem item : getItems(kind))
        {
            int rank = 0;
            while (rank < stacks.size() && !stacks.get(rank).isSame(item))
            {
                rank++;
            }
            if (rank < stacks.size())
            {
                final GearStack stack = stacks.get(rank);
                stacks.set(rank, new GearStack(isChosen(item) ? item : stack.item(), stack.count() + 1));
            }
            else
            {
                stacks.add(new GearStack(item, 1));
            }
        }
        // those as good stay in the order they were bought
        stacks.sort(Comparator.comparingInt((GearStack stack) -> stack.item().getModel().ordinal())
                              .thenComparing(stack -> stack.item().state(), Comparator.reverseOrder()));
        return Collections.unmodifiableList(stacks);
    }

    /**
     * Count the same pieces owned, whatever their state.
     * 
     * @param piece The piece.
     * @return The number owned.
     */
    public int count(GearPiece piece)
    {
        return (int) items.stream().filter(item -> item.piece().equals(piece)).count();
    }

    /**
     * Get the piece of a model in the best state.
     * 
     * @param model The model.
     * @return The one chosen if it is of this model, or else the newest, empty if none is owned.
     */
    public Optional<GearItem> find(GearModel model)
    {
        return items.stream()
                    .filter(item -> item.getModel() == model)
                    .max(Comparator.comparing(this::isChosen).thenComparingDouble(GearItem::state));
    }

    /**
     * Check if a piece is chosen for the next session.
     * 
     * @param item The piece.
     * @return <code>true</code> if chosen, <code>false</code> else.
     */
    public boolean isChosen(GearItem item)
    {
        return chosen.contains(Integer.valueOf(item.id()));
    }

    /**
     * Get the pieces chosen for the next session.
     * 
     * @return The equipment.
     */
    public GearSet getSet()
    {
        return select(items, chosen);
    }

    /**
     * Choose a piece for the next sessions, in place of the one of its kind.
     * 
     * @param item The piece, owned.
     * @return The equipment with this choice.
     * @throws IllegalArgumentException If the piece is not owned.
     */
    public Gear choose(GearItem item)
    {
        final Set<Integer> ids = getOthers(item.getKind());
        ids.add(Integer.valueOf(items.get(getRank(item)).id()));
        return new Gear(items, ids);
    }

    /**
     * Take no piece of a kind for the next sessions.
     * 
     * @param kind The kind, neither the boards nor the wetsuits.
     * @return The equipment with this choice.
     * @throws IllegalArgumentException If a session needs one.
     */
    public Gear leave(GearKind kind)
    {
        if (kind.isNeeded())
        {
            throw new IllegalArgumentException("a session needs one: " + kind);
        }
        return new Gear(items, getOthers(kind));
    }

    /**
     * Get the numbers of the pieces chosen in the other kinds.
     * 
     * @param kind The kind to leave out.
     * @return The numbers, in a set to change.
     */
    private Set<Integer> getOthers(GearKind kind)
    {
        final Set<Integer> ids = new TreeSet<>(chosen);
        getSet().get(kind).ifPresent(item -> ids.remove(Integer.valueOf(item.id())));
        return ids;
    }

    /**
     * Own a new piece. It is the one of the next sessions at once, but for a suit or a wax that does not fit the water
     * better than the one chosen.
     * 
     * @param piece The piece.
     * @param water The water temperature of the day, in degrees Celsius.
     * @return The equipment with it.
     */
    public Gear with(GearPiece piece, double water)
    {
        final int last = items.stream().mapToInt(GearItem::id).max().orElse(0);
        final GearItem bought = new GearItem(last + 1, piece, 1.0);
        final List<GearItem> more = new ArrayList<>(items);
        more.add(bought);
        final Set<Integer> ids = new TreeSet<>(chosen);
        if (getSet().get(piece.getKind()).filter(item -> !isBetter(piece.model(), item.getModel(), water)).isEmpty())
        {
            ids.removeAll(getIds(piece.getKind()));
            ids.add(Integer.valueOf(bought.id()));
        }
        return new Gear(more, ids);
    }

    /**
     * Own a piece once repaired, chosen or not as before.
     * 
     * @param item The piece.
     * @return The equipment.
     * @throws IllegalArgumentException If the piece is not owned.
     */
    public Gear repair(GearItem item)
    {
        final List<GearItem> all = new ArrayList<>(items);
        all.set(getRank(item), item.repaired());
        return new Gear(all, chosen);
    }

    /**
     * Own a piece no more. If it was chosen, the nearest one left of its kind takes its place.
     * 
     * @param item The piece.
     * @return The equipment.
     * @throws IllegalArgumentException If the piece is not owned, or is the last one of a kind a session needs.
     */
    public Gear without(GearItem item)
    {
        if (isLastNeeded(item))
        {
            throw new IllegalArgumentException("a session needs it: " + item);
        }
        final List<GearItem> left = new ArrayList<>(items);
        left.remove(getRank(item));
        final Set<Integer> ids = new TreeSet<>(chosen);
        if (ids.remove(Integer.valueOf(item.id())))
        {
            getAll(left, item.getKind()).stream()
                                        .min(getOrder(item))
                                        .ifPresent(next -> ids.add(Integer.valueOf(next.id())));
        }
        return new Gear(left, ids);
    }

    /**
     * Check if a piece is the last one owned of a kind a session needs.
     * 
     * @param item The piece.
     * @return <code>true</code> if it is.
     */
    public boolean isLastNeeded(GearItem item)
    {
        return item.getKind().isNeeded() && getItems(item.getKind()).equals(List.of(item));
    }

    /**
     * Get the rank of a piece owned.
     * 
     * @param item The piece.
     * @return The rank, from 0.
     * @throws IllegalArgumentException If the piece is not owned.
     */
    private int getRank(GearItem item)
    {
        final int rank = items.indexOf(item);
        if (rank < 0)
        {
            throw new IllegalArgumentException("not owned: " + item);
        }
        return rank;
    }

    /**
     * Get the numbers of the pieces of a kind.
     * 
     * @param kind The kind.
     * @return The numbers.
     */
    private Set<Integer> getIds(GearKind kind)
    {
        final Set<Integer> ids = new TreeSet<>();
        getItems(kind).forEach(item -> ids.add(Integer.valueOf(item.id())));
        return ids;
    }

    /**
     * Check if what was just bought takes the place of what was chosen.
     * 
     * @param bought What was bought.
     * @param before What was chosen, of the same kind.
     * @param water The water temperature, in degrees Celsius.
     * @return <code>true</code> to use it at once, <code>false</code> to keep it for later.
     */
    private static boolean isBetter(GearModel bought, GearModel before, double water)
    {
        return switch (bought.getKind())
        {
            case SUIT -> bought == before || getDistance(bought, water) < getDistance(before, water);
            case WAX -> ((Wax) bought).getGrip(water) > ((Wax) before).getGrip(water);
            default -> true;
        };
    }

    /**
     * Get how far a suit is from the one of a water.
     * 
     * @param suit The suit.
     * @param water The water temperature, in degrees Celsius.
     * @return The number of steps, thinner or thicker.
     */
    private static int getDistance(GearModel suit, double water)
    {
        return Math.abs(((Wetsuit) suit).stepsTo(water));
    }

    /**
     * Come back from a session with the pieces chosen. What was lost, broken or used is not owned any more, and the
     * nearest piece left of its kind takes its place in the choice.
     * 
     * @param back The pieces in their new state.
     * @return The equipment after the session.
     */
    public Gear after(GearSet back)
    {
        final List<GearItem> left = new ArrayList<>();
        final Set<Integer> ids = new TreeSet<>();
        for (final GearItem item : items)
        {
            final Optional<GearItem> next = isChosen(item) ? back.get(item.getKind()).filter(kept -> isKept(kept, item))
                                                           : Optional.of(item);
            next.ifPresent(left::add);
        }
        for (final GearItem item : getSet().items().values())
        {
            // itself if it is still there
            getAll(left, item.getKind()).stream()
                                        .min(getOrder(item))
                                        .ifPresent(next -> ids.add(Integer.valueOf(next.id())));
        }
        return new Gear(left, ids);
    }

    /**
     * Check if a piece came back from a session.
     * 
     * @param back The piece that came back.
     * @param item The piece taken.
     * @return <code>true</code> if it is the same and can still be used, <code>false</code> else.
     */
    private static boolean isKept(GearItem back, GearItem item)
    {
        return back.id() == item.id() && !back.isGone();
    }

    /**
     * Get how far a model is from another of its kind.
     * 
     * @param model The model.
     * @param other The other one.
     * @return The distance, 0 for the same: by the paddling for the boards, which goes with their length, and by their
     *         order for the others.
     */
    private static double getDistance(GearModel model, GearModel other)
    {
        final double distance;
        if (model instanceof final Board board && other instanceof final Board next)
        {
            distance = next.getPaddle() - board.getPaddle();
        }
        else
        {
            distance = (double) other.ordinal() - model.ordinal();
        }
        return Math.abs(distance);
    }

    /**
     * Get the order in which other pieces take the place of one.
     * 
     * @param item The piece to replace.
     * @return The order, itself first, then the nearest models, then the best states.
     */
    private static Comparator<GearItem> getOrder(GearItem item)
    {
        return Comparator.comparing((GearItem other) -> Boolean.valueOf(other.id() != item.id()))
                         .thenComparingDouble(other -> getDistance(item.getModel(), other.getModel()))
                         .thenComparing(GearItem::state, Comparator.reverseOrder());
    }
}
