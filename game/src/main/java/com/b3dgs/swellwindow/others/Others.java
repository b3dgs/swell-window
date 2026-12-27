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
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.Crowd;
import com.b3dgs.swellwindow.crowd.CrowdRule;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.crowd.Regulars;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.Solids;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The other surfers of a session: those the {@link CrowdRule} gives at the spot of the player, who come and go. All
 * they do is drawn from the seed, the day and the spot, and from what the player does.
 */
public final class Others
{
    /** Way alongshore between where a surfer walks and its peak, at most, in meters. */
    private static final double WALK_ASIDE = 30.0;

    /** The seed of the game. */
    private final long seed;
    /** The weather, <code>null</code> when nobody ever comes. */
    private final Weather weather;
    /** What the player and the others hold against each other. */
    private final OtherMemory memory;
    /** The surfers. */
    private final List<Other> all = new ArrayList<>();
    /** The peaks of the spot. */
    private final List<OtherPeak> peaks = new ArrayList<>();
    /** The numbers of those who went home. */
    private final Set<Integer> gone = new HashSet<>();
    /** What draws all they do. */
    private RandomSource random;
    /** How they choose their waves. */
    private OtherChoice choice;
    /** What happens on a wave they share. */
    private OtherRights rights;
    /** What stands in their way. */
    private Solids solids = new Solids();
    /** The spot, <code>null</code> before the first step of a slot. */
    private Spot spot;
    /** The played time of the last step, in seconds. */
    private double played;
    /** Time left before the next count, in seconds. */
    private double count;
    /** Time left before the next one may come, in seconds. */
    private double coming;
    /** The surfer the next wave belongs to rather than to the player, <code>null</code> for none. */
    private Other first;

    /**
     * Create the others of a session.
     * 
     * @param seed The seed of the game.
     * @param weather The weather, <code>null</code> when nobody ever comes.
     * @param grudges What the surfers hold against the player.
     */
    private Others(long seed, Weather weather, Grudges grudges)
    {
        super();
        this.seed = seed;
        this.weather = weather;
        memory = new OtherMemory(grudges);
        reseed(0);
    }

    /**
     * Create the others of a session.
     * 
     * @param seed The seed of the game.
     * @param weather The weather.
     * @param grudges What the surfers hold against the player.
     * @return The others, who come at the first step.
     */
    public static Others of(long seed, Weather weather, Grudges grudges)
    {
        return new Others(seed, weather, grudges);
    }

    /**
     * Create nobody: the player is alone.
     * 
     * @return The others, empty for ever.
     */
    public static Others nobody()
    {
        return new Others(0L, null, Grudges.NONE);
    }

    /**
     * Draw all from a new source.
     * 
     * @param index What tells it from the other ones.
     */
    private void reseed(long index)
    {
        random = Randomness.stream(seed, Use.OTHERS, index);
        choice = new OtherChoice(memory, random);
        rights = new OtherRights(memory, random);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves of the slot.
     * @param beach The beach.
     * @param surfer The player.
     */
    public void update(double stepSeconds, SlotWaves waves, Beach beach, Surfer surfer)
    {
        if (weather != null && beach.isCoast())
        {
            final OtherSea sea = OtherSea.of(waves, beach, solids);
            final OtherPlayer player = OtherPlayer.of(waves, surfer);
            memory.update(stepSeconds);
            if (waves.getPlayed() < played)
            {
                // another slot, with its own waves: those the others waited for or rode are no more there
                spot = null;
            }
            played = waves.getPlayed();
            count(stepSeconds, sea, player);
            for (final OtherPeak peak : peaks)
            {
                peak.update(stepSeconds, sea, player, this::isSpiteful);
                choice.update(peak, sea, player);
            }
            all.forEach(other -> other.update(stepSeconds, sea));
            rights.update(stepSeconds, peaks, sea, surfer, player);
            first = findFirst(sea, player).orElse(null);
            goHome();
            stand(stepSeconds, surfer);
        }
    }

    /**
     * Take what stands on the coast, that they go round from the next step on.
     * 
     * @param newSolids What stands there, followed as it changes.
     */
    public void enter(Solids newSolids)
    {
        solids = newSolids;
    }

    /**
     * Write the room of the surfers, the player among them. On a wave its rules are the only ones.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The player.
     */
    private void stand(double stepSeconds, Surfer surfer)
    {
        final List<Solid> surfers = solids.getSurfers();
        surfers.clear();
        if (!surfer.getState().isOnWave())
        {
            surfers.add(surfer.getPlace().getRoom());
        }
        all.forEach(other -> other.stand(stepSeconds, surfers));
    }

    /**
     * Check if a surfer may spoil the wave of the player on purpose.
     * 
     * @param other The surfer.
     * @return <code>true</code> if so.
     */
    private boolean isSpiteful(Other other)
    {
        return memory.getGrudges().getSpoilChance(other.getRegular()) > 0.0;
    }

    /**
     * Count who should be there, and let one come or go.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param sea The sea.
     * @param player The player.
     */
    private void count(double stepSeconds, OtherSea sea, OtherPlayer player)
    {
        count -= stepSeconds;
        coming -= stepSeconds;
        final Spot now = Spot.nearest(player.x());
        if (now != spot || count <= 0.0)
        {
            count = OthersTuning.COUNT_SECONDS;
            final double date = sea.waves().getDate();
            final Crowd crowd = CrowdRule.at(seed, weather, sea.beach(), now, date);
            final List<Regular> ranking = Regulars.rank(seed, Calendar.day(date), crowd);
            if (now == spot)
            {
                change(sea, crowd, ranking);
            }
            else
            {
                settle(sea, crowd, ranking);
            }
        }
    }

    /**
     * Fill a spot the player comes to, or the one it is at when a slot starts.
     * 
     * @param sea The sea.
     * @param crowd Who is there.
     * @param ranking The surfers in the order they come.
     */
    private void settle(OtherSea sea, Crowd crowd, List<Regular> ranking)
    {
        spot = crowd.spot();
        all.clear();
        peaks.clear();
        gone.clear();
        final int day = Calendar.day(sea.waves().getDate());
        reseed((long) day * Spot.values().length + spot.ordinal());
        for (int bank = 0; bank < spot.getBanks(); bank++)
        {
            final int unit = spot.getFirst() + bank;
            if (sea.beach().hasPeak(unit))
            {
                peaks.add(new OtherPeak(unit, sea.beach().shoal(unit)));
            }
        }
        final int late = crowd.surfers() >= OthersTuning.LATE_FROM ? 1 : 0;
        for (int index = 0; index < crowd.surfers() && !peaks.isEmpty(); index++)
        {
            come(sea, ranking.get(index), index < crowd.surfers() - late);
        }
        coming = OthersTuning.COME_SECONDS;
    }

    /**
     * Let one come, or go, when the count has changed.
     * 
     * @param sea The sea.
     * @param crowd Who should be there.
     * @param ranking The surfers in the order they come.
     */
    private void change(OtherSea sea, Crowd crowd, List<Regular> ranking)
    {
        final List<Other> staying = all.stream().filter(other -> !other.isLeaving()).toList();
        if (staying.size() > crowd.surfers())
        {
            staying.stream().min(Comparator.comparingDouble(Other::getStay)).ifPresent(Other::leave);
        }
        else if (all.size() < crowd.surfers() && coming <= 0.0 && !peaks.isEmpty())
        {
            coming = OthersTuning.COME_SECONDS;
            ranking.stream()
                   .filter(regular -> !gone.contains(Integer.valueOf(regular.id())))
                   .filter(regular -> all.stream().noneMatch(other -> other.getRegular().id() == regular.id()))
                   .findFirst()
                   .ifPresent(regular -> come(sea, regular, false));
        }
    }

    /**
     * Let a surfer come.
     * 
     * @param sea The sea.
     * @param regular The surfer.
     * @param there <code>true</code> if it is in the water already, <code>false</code> if it walks down the beach.
     */
    private void come(OtherSea sea, Regular regular, boolean there)
    {
        final OtherPeak peak = choose(sea);
        final double along = peak.getX() + OthersTuning.SEAT_FIRST + OthersTuning.SEAT_STEP * peak.getQueue().size();
        final double stay = random.nextDouble(OthersTuning.STAY_LEAST, OthersTuning.STAY_MOST);
        final Other other = there ? new Other(regular, along, sea.getLine(along), stay)
                                  : new Other(regular,
                                              solids.getDoor(peak.getX()
                                                             + random.nextDouble(-WALK_ASIDE, WALK_ASIDE)),
                                              getHome(),
                                              stay);
        all.add(other);
        peak.add(other);
    }

    /**
     * Get where the surfers come from.
     * 
     * @return The distance from the shoreline, negative on the sand, in meters.
     */
    private static double getHome()
    {
        return Surfer.limitAcross(-Tuning.BEACH_UNIT_WIDTH) + OthersTuning.HOME;
    }

    /**
     * Choose the peak of a surfer: more often one with good waves, close to the middle of the spot.
     * 
     * @param sea The sea.
     * @return The peak.
     */
    private OtherPeak choose(OtherSea sea)
    {
        final double[] parts = new double[peaks.size()];
        double total = 0.0;
        for (int index = 0; index < parts.length; index++)
        {
            parts[index] = rate(sea, peaks.get(index));
            total += parts[index];
        }
        double drawn = random.nextDouble() * total;
        int chosen = 0;
        while (chosen < parts.length - 1 && drawn >= parts[chosen])
        {
            drawn -= parts[chosen];
            chosen++;
        }
        return peaks.get(chosen);
    }

    /**
     * Tell how much a peak draws a surfer.
     * 
     * @param sea The sea.
     * @param peak The peak.
     * @return The rating, over 0.
     */
    private double rate(OtherSea sea, OtherPeak peak)
    {
        final double rating = sea.beach()
                                 .report(peak.getUnit(),
                                         sea.waves().getConditions().primary(),
                                         sea.level(),
                                         sea.waves().getConditions().wind(),
                                         Tuning.SURFER_SPEED)
                                 .rating();
        final double away = (peak.getX() - spot.getStart()) / OthersTuning.PEAK_AWAY;
        // a full peak draws nobody but when all are
        final double room = peak.getQueue().size() < OthersTuning.PEAK_MOST ? 1.0 : OthersTuning.PEAK_LEAST;
        return (OthersTuning.PEAK_LEAST + rating) * room / (1.0 + away * away);
    }

    /**
     * Send home those whose time is over, and forget those who are there.
     */
    private void goHome()
    {
        for (final OtherPeak peak : peaks)
        {
            peak.getQueue()
                .stream()
                .filter(other -> other.isLeaving() && other.getRide().isEmpty())
                .toList()
                .forEach(other ->
                {
                    peak.remove(other);
                    other.send(solids.getDoor(other.getX()), getHome());
                });
        }
        all.removeIf(this::isGone);
    }

    /**
     * Check if a surfer is home, and remember it.
     * 
     * @param other The surfer.
     * @return <code>true</code> if so.
     */
    private boolean isGone(Other other)
    {
        final boolean home = other.isLeaving()
                             && other.isThere()
                             && other.getRide().isEmpty()
                             && other.getY() <= getHome() + OthersTuning.HOME;
        if (home)
        {
            gone.add(Integer.valueOf(other.getRegular().id()));
        }
        return home;
    }

    /**
     * Find who has the priority over the player on the wave that comes, or on the one it paddles for.
     * 
     * @param sea The sea.
     * @param player The player.
     * @return The surfer, empty when the wave is for the player or without any.
     */
    private Optional<Other> findFirst(OtherSea sea, OtherPlayer player)
    {
        return peaks.stream()
                    .filter(peak -> peak.isHere(sea, player))
                    .findFirst()
                    .flatMap(peak -> getWave(peak, player)
                                         .flatMap(wave -> peak.getQueue()
                                                              .stream()
                                                              .filter(other -> isBefore(other, wave, peak, player))
                                                              .findFirst()));
    }

    /**
     * Get the wave the player is about to take: until it is up, it can still leave it.
     * 
     * @param peak The peak.
     * @param player The player.
     * @return The wave it paddles for, else the next one if it waits, else empty.
     */
    private static Optional<RideWave> getWave(OtherPeak peak, OtherPlayer player)
    {
        final Optional<RideWave> tried = Optional.ofNullable(player.paddling()).map(TakeOff::getWave);
        return player.waiting() ? tried.or(() -> peak.getNext(player.x(), player.y())) : tried;
    }

    /**
     * Check if a surfer has the priority over the player on a wave.
     * 
     * @param other The surfer.
     * @param wave The wave.
     * @param peak The peak.
     * @param player The player.
     * @return <code>true</code> if so.
     */
    private static boolean isBefore(Other other, RideWave wave, OtherPeak peak, OtherPlayer player)
    {
        final double way = peak.getWay(player.x());
        return OtherChoice.isClaiming(other, wave, way, way * player.x());
    }

    /**
     * Get those who are there.
     * 
     * @return The surfers, on the sand and in the water.
     */
    public List<Other> getAll()
    {
        return Collections.unmodifiableList(all);
    }

    /**
     * Get who has the priority over the player on the wave that comes to it.
     * 
     * @return The surfer, empty when the wave is for the player.
     */
    public Optional<Other> getFirst()
    {
        return Optional.ofNullable(first);
    }

    /**
     * Get what the player and the others did to each other.
     * 
     * @return The memory of the session.
     */
    public OtherMemory getMemory()
    {
        return memory;
    }

    /**
     * Get the bubble over the player.
     * 
     * @return The bubble.
     */
    public OtherBubble getBubble()
    {
        return rights.getBubble();
    }

    /**
     * Get how angry a surfer is at the player.
     * 
     * @param other The surfer.
     * @return From 0 for a first word to 1.
     */
    public double getAnger(Other other)
    {
        return rights.getAnger(other.getRegular());
    }
}
