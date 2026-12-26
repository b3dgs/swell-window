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

import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.others.OtherPeak.Coming;
import com.b3dgs.swellwindow.ride.RideWave;

/**
 * How those who wait at a peak choose their waves. Each makes up its mind when a wave comes into sight, then takes it
 * at the last moment if nobody deeper does. With the player deeper, it waits a little more to see what the player does:
 * a wave left is not lost.
 */
final class OtherChoice
{
    /** What the player and the others hold against each other. */
    private final OtherMemory memory;
    /** What draws the choices. */
    private final RandomSource random;

    /**
     * Create the choices.
     * 
     * @param memory What the player and the others hold against each other.
     * @param random What draws the choices.
     */
    OtherChoice(OtherMemory memory, RandomSource random)
    {
        super();
        this.memory = memory;
        this.random = random;
    }

    /**
     * Let those who wait at a peak choose, for a step.
     * 
     * @param peak The peak.
     * @param sea The sea.
     * @param player The player.
     */
    void update(OtherPeak peak, OtherSea sea, OtherPlayer player)
    {
        final boolean here = peak.isHere(sea, player);
        Other taker = null;
        for (final Other other : peak.getQueue())
        {
            if (other.getState() == OtherState.WAITING && taker == null)
            {
                peak.getComing(other.getX(), other.getY()).ifPresent(coming -> think(coming, other, player, here, sea));
                if (isTaking(peak, other, player, here))
                {
                    taker = other;
                }
            }
        }
        if (taker != null)
        {
            final boolean shared = here && peak.getWay(player.x()) * taker.getWay() > 0.0;
            peak.pass(taker, shared ? OthersTuning.TURN_PLAYER : OthersTuning.TURN_SECONDS);
        }
    }

    /**
     * Make up the mind of a surfer on the wave that comes, once.
     * 
     * @param coming The wave.
     * @param other The surfer.
     * @param player The player.
     * @param here If the player is at the peak.
     * @param sea The sea.
     */
    private void think(Coming coming, Other other, OtherPlayer player, boolean here, OtherSea sea)
    {
        final RideWave wave = coming.wave();
        final double number = OtherTake.getNumber(wave);
        final boolean known = other.getWish().filter(last -> Double.compare(last.number(), number) == 0).isPresent();
        if (!known && wave.getArrival(other.getX(), other.getY()) <= OthersTuning.MARK_SECONDS)
        {
            final Regular regular = other.getRegular();
            final double away = other.getWay() * (other.getX() - player.x());
            final boolean near = here && away > 0.0 && away <= OthersTuning.DROP_WAY;
            final double often = near ? memory.getDropRate() : OthersTuning.DROP_OTHERS;
            final double spoil = near ? memory.getGrudges().getSpoilChance(regular) : 0.0;
            final double way = near ? away : OthersTuning.SEAT_STEP;
            final double size = wave.getHeight() / sea.waves().getBreakingHeight();
            final boolean wanted = !isLeft(player, here)
                                   && isWanted(regular.skill(), wave.getHeight(), coming.peak().open());
            other.setWish(new OtherWish(number,
                                        wave,
                                        other.getWay(),
                                        wanted && size >= OthersTuning.WISH_LOW,
                                        DropRule.draw(regular, way, spoil, often, random).orElse(null)));
        }
    }

    /**
     * Check if the waves are left to the player, a newcomer.
     * 
     * @param player The player.
     * @param here If it is at the same peak.
     * @return <code>true</code> if so.
     */
    private boolean isLeft(OtherPlayer player, boolean here)
    {
        return here && player.waiting() && memory.isWelcoming();
    }

    /**
     * Draw if a wave is worth it to a surfer.
     * 
     * @param skill The skill of the surfer, from 0 to 1.
     * @param height The height of the wave, in meters.
     * @param open If it opens.
     * @return <code>true</code> if so.
     */
    private boolean isWanted(double skill, double height, boolean open)
    {
        final double chance = open ? OthersTuning.WISH : Curve.mix(OthersTuning.WISH_CLOSED, 0.0, skill);
        return random.nextDouble() < chance && height <= getHighest(skill);
    }

    /**
     * Get the highest wave a surfer takes.
     * 
     * @param skill Its skill, from 0 to 1.
     * @return The height, in meters.
     */
    static double getHighest(double skill)
    {
        return OthersTuning.WISH_HEIGHT + OthersTuning.WISH_SKILL * skill;
    }

    /**
     * Let a surfer go for its wave if it is time and if nobody has a better right to it, or if it does not mind.
     * 
     * @param peak The peak.
     * @param other The surfer.
     * @param player The player.
     * @param here If the player is at the peak.
     * @return <code>true</code> if it goes.
     */
    private boolean isTaking(OtherPeak peak, Other other, OtherPlayer player, boolean here)
    {
        final Optional<OtherWish> wish = other.getWish().filter(mind -> isTime(mind.wave(), other, player, here));
        final boolean first = wish.isPresent() && !isTaken(peak, other, wish.get(), player);
        final boolean spoiled = wish.filter(mind -> isSpoiled(peak, mind)).isPresent();
        final DropReason drop = first || spoiled ? null : wish.map(OtherWish::drop).orElse(null);
        final boolean taking = drop != null || first && wish.get().wanted();
        if (taking)
        {
            other.take(drop, random);
        }
        return taking;
    }

    /**
     * Check if somebody already takes a wave that is not its own: one is enough.
     * 
     * @param peak The peak.
     * @param wish The wave.
     * @return <code>true</code> if so.
     */
    private static boolean isSpoiled(OtherPeak peak, OtherWish wish)
    {
        return peak.getQueue()
                   .stream()
                   .flatMap(other -> other.getRide().stream())
                   .anyMatch(ride -> ride.getReason() != null && ride.getTake().isOn(wish.wave(), wish.way()));
    }

    /**
     * Check if it is the moment to paddle for a wave.
     * 
     * @param wave The wave.
     * @param other The surfer.
     * @param player The player.
     * @param here If the player is at the peak.
     * @return <code>true</code> if so.
     */
    private static boolean isTime(RideWave wave, Other other, OtherPlayer player, boolean here)
    {
        final double arrival = wave.getArrival(other.getX(), other.getY());
        final boolean behind = here
                               && player.waiting()
                               && other.getWay() * (other.getX() - player.x()) > 0.0
                               && player.getTake(other.getWay()).isEmpty();
        return arrival <= (behind ? OthersTuning.CHASE_AFTER : OthersTuning.CHASE_SECONDS)
               && arrival >= OthersTuning.CHASE_LATE
               && isSteep(wave.getBreakIn(other.getX()) - arrival);
    }

    /**
     * Check if a wave can lift a surfer to its feet.
     * 
     * @param left The time left before it breaks once it comes, in seconds.
     * @return <code>true</code> if so, <code>false</code> for one that is broken already or still flat.
     */
    private static boolean isSteep(double left)
    {
        return left >= OthersTuning.STAND_BEFORE && left <= OthersTuning.FLAT_SECONDS;
    }

    /**
     * Check if a wave belongs to somebody deeper that takes it.
     * 
     * @param peak The peak.
     * @param other The surfer that asks.
     * @param wish The wave.
     * @param player The player.
     * @return <code>true</code> if so.
     */
    private static boolean isTaken(OtherPeak peak, Other other, OtherWish wish, OtherPlayer player)
    {
        final double place = wish.way() * other.getX();
        final boolean byPlayer = player.getTake(wish.way())
                                       .filter(take -> take.isOn(wish.wave(), wish.way()))
                                       .filter(take -> wish.way() * take.start() < place)
                                       .isPresent();
        return byPlayer
               || peak.getQueue()
                      .stream()
                      .filter(each -> each != other)
                      .anyMatch(each -> isClaiming(each, wish.wave(), wish.way(), place));
    }

    /**
     * Check if a surfer takes a wave, or is about to, from a place deeper than another one.
     * 
     * @param other The surfer.
     * @param wave The wave.
     * @param way The side.
     * @param place The place of the other one, along the side, in meters.
     * @return <code>true</code> if so.
     */
    static boolean isClaiming(Other other, RideWave wave, double way, double place)
    {
        final boolean taking = other.getTake()
                                    .filter(take -> take.isOn(wave, way) && way * take.start() < place)
                                    .isPresent();
        final boolean placed = way * other.getX() < place && other.getWay() * way > 0.0;
        return taking || placed && isAboutTo(other, wave);
    }

    /**
     * Check if a surfer waits for a wave it wants, and can still take it.
     * 
     * @param other The surfer.
     * @param wave The wave.
     * @return <code>true</code> if so.
     */
    private static boolean isAboutTo(Other other, RideWave wave)
    {
        return other.getState() == OtherState.WAITING
               && wave.getArrival(other.getX(), other.getY()) >= OthersTuning.CHASE_LATE
               && other.getWish()
                       .filter(OtherWish::wanted)
                       .filter(wish -> OtherTake.isSame(wish.wave(), wave))
                       .isPresent();
    }
}
