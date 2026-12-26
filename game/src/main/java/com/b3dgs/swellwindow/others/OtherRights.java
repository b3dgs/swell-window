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

import java.util.List;
import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.crowd.GrudgeTuning;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * What happens when two surfers are on the same side of a wave. The one it does not belong to is in the way: the one
 * behind cannot go faster and has no room to turn. The player that suffers it keeps its wave, slower, until the other
 * one leaves, with a chance of a fall if the boards touch. The one whose wave the player steals gives it up, and
 * remembers.
 */
final class OtherRights
{
    /** What the player and the others hold against each other. */
    private final OtherMemory memory;
    /** What draws the falls. */
    private final RandomSource random;
    /** The bubble over the player. */
    private final OtherBubble bubble = new OtherBubble();
    /** The place of the player alongshore at the last step, in meters. */
    private double lastX;
    /** The last wave the player tried, <code>null</code> before any. */
    private RideWave tried;
    /** The time left before a surfer may swear for an old grudge, in seconds. */
    private double quiet;
    /** The time left in which the player has no room for a manoeuvre, in seconds. */
    private double shame;

    /**
     * Create the rights of a session.
     * 
     * @param memory What the player and the others hold against each other.
     * @param random What draws the falls.
     */
    OtherRights(OtherMemory memory, RandomSource random)
    {
        super();
        this.memory = memory;
        this.random = random;
    }

    /**
     * Judge those of a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param peaks The peaks.
     * @param sea The sea.
     * @param surfer The player.
     * @param player The player as the others see it.
     */
    void update(double stepSeconds, List<OtherPeak> peaks, OtherSea sea, Surfer surfer, OtherPlayer player)
    {
        bubble.update(stepSeconds);
        quiet -= stepSeconds;
        shame -= stepSeconds;
        final Ride ride = player.take() == null ? null : surfer.getRides().getRide().orElse(null);
        if (ride != null && shame > 0.0)
        {
            ride.block(Double.POSITIVE_INFINITY);
        }
        final double speed = Math.abs(player.x() - lastX) / stepSeconds;
        lastX = player.x();
        tried = player.paddling() == null ? tried : player.paddling().getWave();
        for (final OtherPeak peak : peaks)
        {
            greet(peak, peak.isHere(sea, player), player);
            peak.getQueue()
                .stream()
                .filter(other -> other.getTake().filter(OtherTake::isUp).isPresent())
                .forEach(other ->
                {
                    final OtherRide its = other.getRide().orElseThrow();
                    judge(peak, other, its);
                    if (ride != null && player.take().isWith(its.getTake()))
                    {
                        meet(other, its, player.take(), ride, speed);
                    }
                });
        }
    }

    /**
     * Tell what those at a peak think of the player that waits there: a wave left, a grudge.
     * 
     * @param peak The peak.
     * @param here If the player is there.
     * @param player The player.
     */
    private void greet(OtherPeak peak, boolean here, OtherPlayer player)
    {
        for (final Other other : peak.getQueue())
        {
            final Optional<OtherRide> started = other.getRide().filter(OtherRide::takeStart);
            if (here && player.waiting())
            {
                started.ifPresent(its -> thank(other, its, player));
                grumble(other, player);
            }
        }
    }

    /**
     * Thank the player for a wave, or forget a little.
     * 
     * @param other The surfer that takes the wave.
     * @param its Its ride.
     * @param player The player.
     */
    private void thank(Other other, OtherRide its, OtherPlayer player)
    {
        final Regular regular = other.getRegular();
        final boolean missed = tried != null && OtherTake.isSame(tried, its.getWave());
        final double behind = its.getWay() * (its.getTake().start() - player.x());
        if (!missed && behind > 0.0 && behind <= OthersTuning.DROP_WAY)
        {
            final boolean relieved = memory.getGrudges().get(regular) > 0.0;
            memory.give(regular);
            if (relieved || random.nextDouble() < OthersTuning.THANKS)
            {
                other.getBubble().start(OtherCry.THANKS);
            }
        }
        else
        {
            memory.share(regular);
        }
    }

    /**
     * Swear at the player for an old grudge.
     * 
     * @param other The surfer.
     * @param player The player.
     */
    private void grumble(Other other, OtherPlayer player)
    {
        if (quiet <= 0.0
            && other.getState() == OtherState.WAITING
            && Math.abs(other.getX() - player.x()) <= OthersTuning.SWEAR_WAY
            && memory.getGrudges().get(other.getRegular()) >= GrudgeTuning.SWEAR)
        {
            quiet = OthersTuning.SWEAR_REST;
            other.getBubble().start(OtherCry.GRUMBLE);
        }
    }

    /**
     * Judge a surfer on a wave with the others of its peak: the one whose wave is stolen gives it up.
     * 
     * @param peak The peak.
     * @param other The surfer.
     * @param its Its ride.
     */
    private static void judge(OtherPeak peak, Other other, OtherRide its)
    {
        final OtherTake take = its.getTake();
        for (final Other each : peak.getQueue())
        {
            final OtherTake ahead = each == other ? null : each.getTake().filter(OtherTake::isUp).orElse(null);
            if (ahead != null && ahead.isWith(take) && take.getAhead(ahead) > 0.0)
            {
                hold(its, take.getAhead(ahead), each.getRide().orElseThrow().getSpeed());
                abandon(other, its, take.isFirst(ahead));
            }
        }
    }

    /**
     * Give a wave up to the surfer ahead.
     * 
     * @param other The surfer behind.
     * @param its Its ride.
     * @param robbed If the wave was its own.
     */
    private static void abandon(Other other, OtherRide its, boolean robbed)
    {
        if (robbed && !its.isGivingUp())
        {
            other.getBubble().start(OtherCry.SWEAR);
        }
        its.giveUp(OthersTuning.ROB_SECONDS, OtherEnd.OUT);
    }

    /**
     * Keep a surfer behind the one ahead of it.
     * 
     * @param its The ride of the one behind.
     * @param ahead The way to the one ahead, in meters.
     * @param speed The speed of the one ahead, in meters per second.
     */
    private static void hold(OtherRide its, double ahead, double speed)
    {
        if (ahead < OthersTuning.CUT_WAY)
        {
            its.hold(getMost(ahead, speed));
        }
    }

    /**
     * Get the largest speed behind another surfer.
     * 
     * @param ahead The way to it, in meters.
     * @param speed Its speed, in meters per second.
     * @return The speed, in meters per second.
     */
    static double getMost(double ahead, double speed)
    {
        return Math.max(0.0, speed + (ahead - OthersTuning.CUT_HOLD) * OthersTuning.CUT_CLOSER);
    }

    /**
     * Judge a surfer on the wave of the player.
     * 
     * @param other The surfer.
     * @param its Its ride.
     * @param take The wave of the player.
     * @param ride The ride of the player.
     * @param speed The speed of the player alongshore, in meters per second.
     */
    private void meet(Other other, OtherRide its, OtherTake take, Ride ride, double speed)
    {
        final double ahead = take.getAhead(its.getTake());
        final boolean first = take.isFirst(its.getTake());
        if (Math.abs(ahead) <= OthersTuning.ROB_WAY && its.takeSettling())
        {
            settle(other, its, first, ahead);
        }
        if (ahead < 0.0)
        {
            hold(its, -ahead, speed);
        }
        else if (ahead < OthersTuning.CUT_WAY)
        {
            ride.block(getMost(ahead, its.getSpeed()));
            if (ahead < OthersTuning.CUT_HIT)
            {
                its.hurry();
            }
            if (first && ahead < OthersTuning.CUT_HIT && its.takeBrush() && random.nextDouble() < getHit(its))
            {
                ride.hit();
                its.giveUp(0.0, OtherEnd.FALL);
            }
        }
    }

    /**
     * Get the risk of the player behind a surfer.
     * 
     * @param its The ride of the surfer.
     * @return The chance of a fall.
     */
    private static double getHit(OtherRide its)
    {
        return its.getReason() == null ? 0.0 : its.getReason().getHit();
    }

    /**
     * Tell whose wave it is, once for a ride.
     * 
     * @param other The surfer.
     * @param its Its ride.
     * @param first If the wave belongs to the player.
     * @param ahead How far ahead of the player the surfer is, negative for one behind, in meters.
     */
    private void settle(Other other, OtherRide its, boolean first, double ahead)
    {
        if (first && ahead > 0.0)
        {
            // without a reason it took the wave for a free one
            final DropReason reason = Optional.ofNullable(its.getReason()).orElse(DropReason.BLIND);
            its.setReason(reason);
            its.giveUp(random.nextDouble(reason.getLeast(), reason.getMost()), OtherEnd.OUT);
            memory.suffer(other.getRegular(), reason);
            bubble.start(OtherCry.SWEAR);
            reason.getCry().ifPresent(other.getBubble()::start);
        }
        else if (first)
        {
            // too late: the player was up long before
            its.giveUp(OthersTuning.ROB_SECONDS, OtherEnd.OUT);
        }
        else if (ahead < 0.0)
        {
            memory.rob(other.getRegular());
            shame = OthersTuning.ROB_SHAME;
            other.getBubble().start(OtherCry.SWEAR);
            its.giveUp(OthersTuning.ROB_SECONDS,
                       random.nextDouble() < OthersTuning.ROB_FALL ? OtherEnd.FALL : OtherEnd.OUT);
        }
        else
        {
            // up before the player but farther on the shoulder: it leaves the room to the deeper one
            its.giveUp(OthersTuning.ROB_SECONDS, OtherEnd.OUT);
        }
    }

    /**
     * Get how strongly a surfer is angry at the player.
     * 
     * @param regular The surfer.
     * @return From 0 for a first word to 1.
     */
    double getAnger(Regular regular)
    {
        return Curve.smooth(memory.getGrudges().get(regular));
    }

    /**
     * Get the bubble over the player.
     * 
     * @return The bubble.
     */
    OtherBubble getBubble()
    {
        return bubble;
    }
}
