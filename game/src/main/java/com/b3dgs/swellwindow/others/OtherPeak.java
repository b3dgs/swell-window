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
package com.b3dgs.swellwindow.others;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupPeak;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.sea.Breaker;

/**
 * A peak of the spot and those who wait there: the waves that come to it, and the place of each surfer. The one whose
 * turn it is sits on the peak itself, the others along the shoulder. Once one of them has taken a wave, the peak is
 * left free for some time, longer with the player there: so the player that waits in its ring has its turn.
 */
final class OtherPeak
{
    /** Time after a wave broke in which it is forgotten, in seconds. */
    private static final double PAST = -8.0;
    /** Different ways aside of the common line. */
    private static final int ASIDE = 5;

    /** The unit of the beach of the peak. */
    private final int unit;
    /** The surfers of the peak, the next one to have its turn first. */
    private final List<Other> queue = new ArrayList<>();
    /** The waves that come, the first one first. */
    private final List<Coming> waves = new ArrayList<>();
    /** The place of the peak alongshore, in meters. */
    private double x;
    /** The side it opens to. */
    private PeelSide side = PeelSide.BOTH;
    /** Time left before the next look, in seconds. */
    private double look;
    /** Time left before the turn of the next one, in seconds. */
    private double turn;

    /**
     * Create a peak without anybody.
     * 
     * @param unit The unit of the beach.
     * @param shoal The place of its shoal alongshore, in meters.
     */
    OtherPeak(int unit, double shoal)
    {
        super();
        this.unit = unit;
        x = shoal;
    }

    /**
     * Go on for a step: look at the waves from time to time, and give everybody a place.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param sea The sea.
     * @param player The player.
     * @param spiteful Who wants to spoil a wave of the player.
     */
    void update(double stepSeconds, OtherSea sea, OtherPlayer player, Predicate<Other> spiteful)
    {
        look -= stepSeconds;
        turn -= stepSeconds;
        if (look <= 0.0)
        {
            look = OthersTuning.LOOK_SECONDS;
            read(sea);
            seat(sea, player, spiteful);
        }
    }

    /**
     * Look at the waves that come.
     * 
     * @param sea The sea.
     */
    private void read(OtherSea sea)
    {
        waves.removeIf(coming -> !sea.isFollowed(x) || coming.wave().getBreakIn(coming.peak().x()) < PAST);
        final double shoal = sea.beach().shoal(unit);
        for (final Breaker breaker : sea.waves().getField().getBreakers())
        {
            final RideWave wave = sea.read(breaker);
            if (sea.isFollowed(shoal) && isSeen(sea, wave, wave.getBreakIn(shoal)))
            {
                waves.add(new Coming(wave,
                                     Lineup.read(sea.waves().getField(),
                                                 breaker,
                                                 sea.waves().getConditions().wind(),
                                                 shoal,
                                                 sea.getLine(shoal))
                                           .peak()));
            }
        }
        waves.stream().filter(coming -> coming.wave().getBreakIn(x) > 0.0).findFirst().ifPresent(coming ->
        {
            x = coming.peak().x();
            side = coming.peak().side();
        });
    }

    /**
     * Check if a wave comes into sight.
     * 
     * @param sea The sea.
     * @param wave The wave.
     * @param seconds The time before it breaks, in seconds.
     * @return <code>true</code> for a new one high enough.
     */
    private boolean isSeen(OtherSea sea, RideWave wave, double seconds)
    {
        return seconds > 0.0
               && seconds <= OthersTuning.MARK_SECONDS + RideTuning.TAKEOFF_LOOK_SECONDS
               && wave.getHeight() >= OthersTuning.WISH_LOW * sea.waves().getBreakingHeight()
               && waves.stream().noneMatch(coming -> OtherTake.isSame(coming.wave(), wave));
    }

    /**
     * Give a place to those who wait or come.
     * 
     * @param sea The sea.
     * @param player The player.
     * @param spiteful Who wants to spoil a wave of the player: it sits right beside it.
     */
    private void seat(OtherSea sea, OtherPlayer player, Predicate<Other> spiteful)
    {
        final List<Other> free = new ArrayList<>(queue.stream().filter(other -> other.getRide().isEmpty()).toList());
        final boolean here = isHere(sea, player);
        final double own = getWay(player.x());
        if (here && !player.waiting())
        {
            // the player takes a wave: its turn is over
            turn = Math.min(turn, OthersTuning.TURN_SECONDS);
        }
        final boolean taken = here && own * (player.x() - x) < 0.0;
        if (turn <= 0.0 && !taken)
        {
            free.stream().filter(other -> !here || !spiteful.test(other)).findFirst().ifPresent(first ->
            {
                // a peak that opens to both sides has a wave for the player and one for the other
                sit(sea, first, here && side == PeelSide.BOTH ? -own : own, OthersTuning.SEAT_DEEP);
                free.remove(first);
            });
        }
        if (here)
        {
            free.sort((one, other) -> Boolean.compare(spiteful.test(other), spiteful.test(one)));
        }
        sitAside(sea, player, free, own);
    }

    /**
     * Give a place along the shoulder.
     * 
     * @param sea The sea.
     * @param player The player.
     * @param free Those who have none, the closest to the peak first.
     * @param own The side of the player.
     */
    private void sitAside(OtherSea sea, OtherPlayer player, List<Other> free, double own)
    {
        final int ways = side == PeelSide.BOTH ? 2 : 1;
        for (int index = 0; index < free.size(); index++)
        {
            final double way = index % ways == 0 ? own : -own;
            final int rank = index / ways;
            double depth = OthersTuning.SEAT_FIRST + OthersTuning.SEAT_STEP * rank;
            if (player.waiting() && Math.abs(x + way * depth - player.x()) < OthersTuning.SEAT_CLEAR)
            {
                depth += OthersTuning.SEAT_CLEAR;
            }
            sit(sea, free.get(index), way, depth);
        }
    }

    /**
     * Give a place to a surfer, unless a wave is about to lift it.
     * 
     * @param sea The sea.
     * @param other The surfer.
     * @param way The side of the peak.
     * @param depth The way from the peak toward the shoulder, in meters.
     */
    private void sit(OtherSea sea, Other other, double way, double depth)
    {
        final Optional<RideWave> next = getNext(other.getX(), other.getY());
        final boolean soon = next.filter(wave -> wave.getArrival(other.getX(),
                                                                 other.getY()) < 2.0 * OthersTuning.CHASE_SECONDS)
                                 .isPresent();
        final boolean settled = other.getState() == OtherState.WAITING
                                && sea.waves().isOutside(other.getX(), other.getY());
        if (!soon || !settled)
        {
            final double place = x + way * depth;
            final double line = next.map(wave -> wave.getBreakPlace(place, RideTuning.LINEUP_EARLY)
                                                 + RideTuning.LINEUP_RUN)
                                    .orElseGet(() -> sea.getLine(place));
            final double aside = 2.0 * (other.getRegular().id() % ASIDE) / (ASIDE - 1) - 1.0;
            other.setWay(way);
            other.send(place, line + OthersTuning.SEAT_ASIDE * aside);
        }
    }

    /**
     * Get the side a surfer goes to from a place.
     * 
     * @param from The place alongshore, in meters.
     * @return 1 to the positive x, -1 to the negative one.
     */
    double getWay(double from)
    {
        return switch (side)
        {
            case LEFT -> 1.0;
            case RIGHT -> -1.0;
            case BOTH -> from >= x ? 1.0 : -1.0;
        };
    }

    /**
     * Get the wave that comes to a place.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return The wave, empty without any in sight.
     */
    Optional<RideWave> getNext(double placeX, double placeY)
    {
        return getComing(placeX, placeY).map(Coming::wave);
    }

    /**
     * Get the wave that comes to a place, with its peak.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return The wave, empty without any in sight.
     */
    Optional<Coming> getComing(double placeX, double placeY)
    {
        return waves.stream().filter(coming -> coming.wave().getArrival(placeX, placeY) > 0.0).findFirst();
    }

    /**
     * Check if the player waits at this peak, at a place that gives it a right to the waves, or takes one of them.
     * 
     * @param sea The sea.
     * @param player The player.
     * @return <code>true</code> if so.
     */
    boolean isHere(OtherSea sea, OtherPlayer player)
    {
        final boolean surfs = player.waiting() || player.paddling() != null || player.take() != null;
        return surfs
               && sea.beach().unit(player.x()) == unit
               && (!player.waiting() || Priority.isPlaced(getWay(player.x()) * (player.x() - x)));
    }

    /**
     * Take a surfer.
     * 
     * @param other The surfer.
     */
    void add(Other other)
    {
        queue.add(other);
    }

    /**
     * Let a surfer go.
     * 
     * @param other The surfer.
     */
    void remove(Other other)
    {
        queue.removeIf(each -> each == other);
    }

    /**
     * Tell that a surfer takes a wave: the turn goes to the others.
     * 
     * @param other The surfer.
     * @param seconds How long the peak is left free, in seconds.
     */
    void pass(Other other, double seconds)
    {
        queue.removeIf(each -> each == other);
        queue.add(other);
        turn = seconds;
    }

    /**
     * Get those who are at the peak.
     * 
     * @return The surfers, those on a wave too.
     */
    List<Other> getQueue()
    {
        return Collections.unmodifiableList(queue);
    }

    /**
     * Get the place of the peak.
     * 
     * @return The place alongshore, in meters.
     */
    double getX()
    {
        return x;
    }

    /**
     * Get the unit of the beach.
     * 
     * @return The unit.
     */
    int getUnit()
    {
        return unit;
    }

    /**
     * A wave that comes to the peak.
     * 
     * @param wave The wave.
     * @param peak Where it breaks first.
     */
    record Coming(RideWave wave, LineupPeak peak)
    {
        // Values only.
    }
}
