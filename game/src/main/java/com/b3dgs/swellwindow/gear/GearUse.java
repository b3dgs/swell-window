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
import java.util.Collections;
import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The equipment during a session: what it changes, and how it wears. The same tumbles with the same randomness always
 * do the same to it.
 */
public final class GearUse
{
    /** Seconds in a minute. */
    private static final double SECONDS_PER_MINUTE = 60.0;

    /** Water temperature, in degrees Celsius. */
    private final double water;
    /** How fast it wears, 0 for never. */
    private final double wear;
    /** Source of the chances. */
    private final RandomSource random;
    /** What happened to it, in order. */
    private final List<GearEvent> events = new ArrayList<>();
    /** The pieces, in their state. */
    private GearSet set;
    /** What it changes now. */
    private GearEffect effect;
    /** Time in the water the suit has not lost its state for yet, in seconds. */
    private double soaked;
    /** The number of times a wave hit it. */
    private int hits;
    /** Whether the wax was put on the board. */
    private boolean waxed;
    /** Whether the board went to the shore alone. */
    private boolean away;
    /** Whether the board is broken. */
    private boolean broken;

    /**
     * Take an equipment to the beach: the board takes the knocks of the way, less in its cover.
     * 
     * @param set The equipment.
     * @param water The water temperature, in degrees Celsius.
     * @param wear How fast it wears, 1 for the real difficulty, 0 for never.
     * @param random The source of the chances.
     * @throws IllegalArgumentException If a number is not finite or the wear is negative.
     */
    public GearUse(GearSet set, double water, double wear, RandomSource random)
    {
        super();
        this.set = set;
        this.water = Check.finite(water, "water");
        this.wear = Check.positive(wear, "wear");
        this.random = random;
        carry();
        effect = GearEffect.of(this.set, water);
    }

    /**
     * Create a complete equipment that never wears.
     * 
     * @param board The board.
     * @return The equipment.
     */
    public static GearUse of(Board board)
    {
        final double water = Wetsuit.WATER_2_2;
        return new GearUse(GearSet.complete(board, Wetsuit.SUIT_2_2, water), water, 0.0, new RandomSource(0L));
    }

    /**
     * Carry the board to the beach and back.
     */
    private void carry()
    {
        final double kept = set.getModel(GearKind.COVER, Cover.class).map(Cover::getPart).orElse(0.0).doubleValue();
        knock(GearTuning.BOARD_WAY * random.nextDouble() * (1.0 - kept));
    }

    /**
     * Damage the board without breaking it.
     * 
     * @param damage The state lost by a board of fiber glass, from 0 to 1.
     */
    private void knock(double damage)
    {
        set.get(GearKind.BOARD).ifPresent(board ->
        {
            final double most = Math.max(0.0, board.state() - GearTuning.BOARD_WAY_LEAST);
            set = set.with(board.worn(Math.min(most, wear * board.piece().material().getDamage() * damage)));
        });
    }

    /**
     * Spend some time in the water: the suit wears, and the wax is on the board from the first moment. The state of the
     * suit is worked out when it is asked, not at each step.
     * 
     * @param seconds The time, in seconds.
     * @throws IllegalArgumentException If the time is not positive.
     */
    public void soak(double seconds)
    {
        soaked += Check.positive(seconds, "seconds");
        if (wear > 0.0)
        {
            if (!waxed)
            {
                // a bar is used the same in both difficulties: it is counted in sessions
                waxed = true;
                set.get(GearKind.WAX).ifPresent(wax -> set = set.with(wax.worn(1.0 / GearTuning.WAX_SESSIONS)));
            }
        }
    }

    /**
     * Tumble in a wave with the board.
     * 
     * @param strength The strength of the wave, from 0 to 1, 1 for 2.5 meters.
     * @param depth The depth of the water, in meters.
     * @throws IllegalArgumentException If a number is not finite or the strength is negative.
     */
    public void tumble(double strength, double depth)
    {
        hit(1.0, strength, depth);
    }

    /**
     * Throw the board away under a wave: it takes a part of a tumble.
     * 
     * @param strength The strength of the wave, from 0 to 1, 1 for 2.5 meters.
     * @param depth The depth of the water, in meters.
     * @throws IllegalArgumentException If a number is not finite or the strength is negative.
     */
    public void bail(double strength, double depth)
    {
        hit(GearTuning.THROWN_PART, strength, depth);
    }

    /**
     * Hit the equipment with a wave.
     * 
     * @param part The part of the wave it takes, from 0 to 1.
     * @param strength The strength of the wave.
     * @param depth The depth of the water, in meters.
     * @throws IllegalArgumentException If a number is not finite or the strength is negative.
     */
    private void hit(double part, double strength, double depth)
    {
        final double pull = part * Check.positive(strength, "strength");
        final double shore = Curve.clamp(1.0 - Check.finite(depth, "depth") / GearTuning.BOARD_SHORE_DEPTH, 0.0, 1.0);
        if (wear > 0.0 && hasBoard())
        {
            // all drawn each time, so that a piece changes nothing to the luck of the others
            final double breaks = random.nextDouble();
            final double loses = random.nextDouble();
            final double snaps = random.nextDouble();
            set.get(GearKind.BOARD).ifPresent(board -> hitBoard(board, pull, shore, breaks));
            if (!broken)
            {
                set.get(GearKind.FINS).ifPresent(fins -> hitFins(fins, pull, shore, loses));
                hitLeash(pull, snaps);
            }
            effect = GearEffect.of(hasBoard() ? set : set.without(GearKind.BOARD), water);
            hits++;
        }
    }

    /**
     * Get how much a wave is over the one a board can take.
     * 
     * @param pull The strength of the wave on it.
     * @param safe The strength it can take.
     * @return The part, 0 up to it, 1 for the strongest wave.
     */
    private static double getOver(double pull, double safe)
    {
        return Math.max(0.0, pull - safe) / (1.0 - safe);
    }

    /**
     * Hit the board.
     * 
     * @param board The board.
     * @param pull The strength of the wave on it.
     * @param shore How much it hits the sand, from 0 to 1.
     * @param drawn The number drawn, from 0 to 1.
     */
    private void hitBoard(GearItem board, double pull, double shore, double drawn)
    {
        final double blow = getOver(pull, GearTuning.BOARD_SAFE)
                            + GearTuning.BOARD_SHORE * shore * getOver(pull, GearTuning.BOARD_SHORE_SAFE);
        final double weak = wear * board.piece().material().getDamage();
        final double old = Curve.mix(GearTuning.BOARD_BREAK_OLD, 1.0, board.state());
        final double damage = weak * GearTuning.BOARD_DAMAGE * blow;
        final GearItem left = board.worn(damage);
        if (left.isGone() || drawn < weak * GearTuning.BOARD_BREAK * old * blow * blow)
        {
            broken = true;
            set = set.without(GearKind.BOARD);
            events.add(GearEvent.BOARD_BROKEN);
        }
        else
        {
            set = set.with(left);
            if (damage >= GearTuning.BOARD_TOLD)
            {
                events.add(GearEvent.BOARD_DAMAGED);
            }
        }
    }

    /**
     * Hit the fins.
     * 
     * @param fins The fins.
     * @param pull The strength of the wave on them.
     * @param shore How much they hit the sand, from 0 to 1.
     * @param drawn The number drawn, from 0 to 1.
     */
    private void hitFins(GearItem fins, double pull, double shore, double drawn)
    {
        final double chance = GearTuning.FIN_LOSS * pull * pull + GearTuning.FIN_LOSS_SHORE * shore * pull;
        if (drawn < wear * fins.piece().material().getLoss() * chance)
        {
            final GearItem left = fins.worn(1.0 / ((FinSetup) fins.getModel()).getCount());
            set = left.isGone() ? set.without(GearKind.FINS) : set.with(left);
            events.add(GearEvent.FIN_LOST);
        }
    }

    /**
     * Pull on the leash, or lose the board without one.
     * 
     * @param pull The strength of the wave on it.
     * @param drawn The number drawn, from 0 to 1.
     */
    private void hitLeash(double pull, double drawn)
    {
        final GearItem leash = set.get(GearKind.LEASH).orElse(null);
        if (leash == null)
        {
            lose(GearEvent.BOARD_GONE);
        }
        else
        {
            final double over = pull - ((Leash) leash.getModel()).getHold(leash.state());
            final GearItem left = leash.worn(wear * GearTuning.LEASH_WEAR * pull);
            if (left.isGone() || drawn < wear * GearTuning.LEASH_SNAP * over)
            {
                set = set.without(GearKind.LEASH);
                lose(GearEvent.LEASH_SNAPPED);
            }
            else
            {
                set = set.with(left);
            }
        }
    }

    /**
     * Let the board go to the shore alone.
     * 
     * @param event How it went.
     */
    private void lose(GearEvent event)
    {
        away = true;
        knock(GearTuning.BOARD_WASHED);
        events.add(event);
    }

    /**
     * Be on the sand: the board that went to the shore is there.
     */
    public void land()
    {
        if (away)
        {
            away = false;
            effect = GearEffect.of(set, water);
            events.add(GearEvent.BOARD_BACK);
        }
    }

    /**
     * Check if the surfer has its board.
     * 
     * @return <code>true</code> with it, <code>false</code> if it swims.
     */
    public boolean hasBoard()
    {
        return !away && set.has(GearKind.BOARD);
    }

    /**
     * Check if the board broke during the session.
     * 
     * @return <code>true</code> if broken: the session ends once the surfer is back on the sand.
     */
    public boolean isBroken()
    {
        return broken;
    }

    /**
     * Get what it changes now.
     * 
     * @return What it changes, a surfer that swims without its board.
     */
    public GearEffect getEffect()
    {
        return effect;
    }

    /**
     * Get the pieces in their state of the moment. What was lost or broke is not there any more.
     * 
     * @return The equipment, with the board that waits on the shore.
     */
    public GearSet getSet()
    {
        if (soaked > 0.0)
        {
            final double worn = wear * GearTuning.SUIT_WEAR * soaked / SECONDS_PER_MINUTE;
            soaked = 0.0;
            set.get(GearKind.SUIT).ifPresent(suit -> set = set.with(suit.worn(worn)));
        }
        return set;
    }

    /**
     * Get the number of times a wave hit it. Between two of them, no piece is lost and none looks different.
     * 
     * @return The number of times.
     */
    public int getHits()
    {
        return hits;
    }

    /**
     * Get what happened to it.
     * 
     * @return The events, in order, as a view that follows them.
     */
    public List<GearEvent> getEvents()
    {
        return Collections.unmodifiableList(events);
    }
}
