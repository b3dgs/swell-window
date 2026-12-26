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
package com.b3dgs.swellwindow.surfer;

import java.util.Optional;

import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupPeak;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.paddle.FoamReading;
import com.b3dgs.swellwindow.ride.RideSwell;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.Rider;

/**
 * The place to wait for the next wave worth it, as the player is shown it (REQ-14): beside its peak, on the side it
 * opens to. It shows while the player is afloat beyond the break, or a little inside of it to lead the player back out,
 * always whole until the player is there, comes back once it drifted away, and is gone on a wave. The other peaks of
 * the beach have their own marks, paler.
 */
public final class LineupSpot
{
    /** The mark at the place of the wave that comes to the player, whose peak is <code>null</code> for none. */
    private final LineupMark mark = new LineupMark();
    /** The marks of all the peaks. */
    private final LineupMarks marks = new LineupMarks();
    /** The reading of the wave from the place of the player, <code>null</code> without one. */
    private LineupReading reading;
    /**
     * The next swell a board that floats enough can take before it breaks, <code>null</code> without any or with
     * another board.
     */
    private LineupReading swell;
    /** The time left before the best moment to start to paddle for it, in seconds. */
    private double swellIn = Double.POSITIVE_INFINITY;
    /** The next foam that comes to the player, <code>null</code> without any or if the player cannot take one. */
    private FoamReading foam;
    /** The time left before the best moment to start to paddle, in seconds. */
    private double startIn = Double.POSITIVE_INFINITY;
    /** The time left before the next look at the waves, in seconds. */
    private double look;
    /** If the player is afloat beyond the break. */
    private boolean outside;
    /** If the waves break farther out than the player can go. */
    private boolean tooFar;
    /** If the player is at the place of the wave, which has nothing to lead it to any more. */
    private boolean there;
    /** The time since the start, in seconds. */
    private double time;

    /**
     * Create without any wave.
     */
    public LineupSpot()
    {
        super();
    }

    /**
     * Follow the player and the waves for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves of the slot.
     * @param surfer The player.
     */
    public void update(double stepSeconds, SlotWaves waves, Surfer surfer)
    {
        time += stepSeconds;
        look -= stepSeconds;
        startIn -= stepSeconds;
        swellIn -= stepSeconds;
        waves.watch(surfer.getX());
        if (look <= 0.0)
        {
            look = RideTuning.LINEUP_LOOK_SECONDS;
            read(waves, surfer);
        }
        mark.update(stepSeconds, there ? 0.0 : 1.0);
        final boolean choosing = surfer.getState().isOnFeet() || isWaiting(surfer);
        marks.update(stepSeconds, choosing, mark, there);
    }

    /**
     * Check if a surfer can wait for a wave.
     * 
     * @param surfer The surfer.
     * @return <code>true</code> afloat on its board, <code>false</code> else: there is no wave for one that swims.
     */
    private static boolean isWaiting(Surfer surfer)
    {
        return surfer.getState().isAfloat() && surfer.getGear().hasBoard();
    }

    /**
     * Look at the waves.
     * 
     * @param waves The waves of the slot.
     * @param surfer The player.
     */
    private void read(SlotWaves waves, Surfer surfer)
    {
        final boolean afloat = isWaiting(surfer);
        outside = afloat && waves.isOutside(surfer.getX(), surfer.getY());
        tooFar = afloat && !outside && waves.isTooFar(surfer.getX(), surfer.getY());
        final double line = waves.getBreakLine(surfer.getX()) + RideTuning.LINEUP_RUN;
        final double place = outside ? surfer.getY() : line;
        final boolean guided = afloat && place - surfer.getY() <= RideTuning.LINEUP_GUIDE;
        final Optional<LineupReading> next = guided && !tooFar ? Lineup.look(waves.getField(),
                                                                                 waves.getConditions().wind(),
                                                                                 surfer.getX(),
                                                                                 place,
                                                                                 waves.getBreakingHeight())
                                                               : Optional.empty();
        next.ifPresentOrElse(wave -> mark.aim(wave.peak(), surfer.getX() + wave.moveX(), place + wave.moveY()),
                             mark::clear);
        marks.look(waves, surfer.getX());
        // from inside, the wave would break before the player: there is nothing to paddle for yet
        reading = outside ? next.orElse(null) : null;
        foam = readFoam(waves, surfer).orElse(null);
        there = isThere();
        startIn = getStartIn(reading, surfer);
        swell = readSwell(waves, surfer).orElse(null);
        swellIn = getStartIn(swell, surfer);
    }

    /**
     * Get the time left before the best moment to start to paddle for a wave.
     * 
     * @param next The reading of the wave, <code>null</code> without one.
     * @param surfer The player.
     * @return The time, in seconds, infinite without a wave.
     */
    private static double getStartIn(LineupReading next, Surfer surfer)
    {
        return next == null ? Double.POSITIVE_INFINITY : next.getStartIn(surfer.getRider());
    }

    /**
     * Read the next swell from the place of the player, out of the way of the waves that break.
     * 
     * @param waves The waves of the slot.
     * @param surfer The player.
     * @return The reading, empty without any that carries the board of the player there before it breaks.
     */
    private Optional<LineupReading> readSwell(SlotWaves waves, Surfer surfer)
    {
        final Rider rider = surfer.getRider();
        Optional<LineupReading> next = Optional.empty();
        if (outside && rider.isFloating())
        {
            final double y = surfer.getY() - RideTuning.LINEUP_RUN;
            next = Lineup.next(waves.getField(), waves.getConditions().wind(), surfer.getX(), surfer.getY())
                         .filter(near -> RideSwell.isCarrying(near.wave(), rider, surfer.getX(), y));
        }
        return next;
    }

    /**
     * Check if the player is at the place of the wave. It stays there as long as it drifts only a little away, so that
     * the mark does not blink.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isThere()
    {
        final double least = there ? RideTuning.LINEUP_NEAR : RideTuning.LINEUP_THERE;
        return reading != null && reading.getAlignment() >= least;
    }

    /**
     * Read the next foam from the place of the player, inside of the break.
     * 
     * @param waves The waves of the slot.
     * @param surfer The player.
     * @return The reading, empty without any in the time to paddle for it.
     */
    private Optional<FoamReading> readFoam(SlotWaves waves, Surfer surfer)
    {
        return waves.getBroken()
                    .foam(surfer.getX(), surfer.getY(), waves.getPlayed())
                    .filter(FoamReading::isNear)
                    .filter(near -> !outside && isWaiting(surfer));
    }

    /**
     * Check if the player is to start to paddle for the wave now: it is well placed, and the best moment is there.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isCalled()
    {
        return isComing(RideTuning.LINEUP_CALL_SECONDS) && reading.isNear();
    }

    /**
     * Check if the best moment to start to paddle for the wave comes soon, with the player near enough to its place.
     * 
     * @param seconds The time before it, in seconds.
     * @return <code>true</code> if so.
     */
    public boolean isComing(double seconds)
    {
        return startIn <= seconds
               && getReading().filter(LineupReading::isOutside)
                              .filter(next -> next.getAlignment() > 0.0)
                              .filter(LineupReading::isInTime)
                              .isPresent();
    }

    /**
     * Get the swell that comes to the player and can carry its board without breaking.
     * 
     * @return The reading of the last look, empty without any.
     */
    public Optional<LineupReading> getSwell()
    {
        return Optional.ofNullable(swell);
    }

    /**
     * Check if the player is to start to paddle for that swell now.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isSwellCalled()
    {
        return swellIn <= RideTuning.LINEUP_CALL_SECONDS
               && getSwell().filter(LineupReading::isNear).filter(LineupReading::isInTime).isPresent();
    }

    /**
     * Get the foam that comes to the player, inside of the break.
     * 
     * @return The reading of the last look, empty without any in the time to paddle for it.
     */
    public Optional<FoamReading> getFoam()
    {
        return Optional.ofNullable(foam);
    }

    /**
     * Check if the player is afloat beyond the break.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isOutside()
    {
        return outside;
    }

    /**
     * Check if the waves break farther out than the player can go, once it is as far as it can.
     * 
     * @return <code>true</code> if there is no lineup today.
     */
    public boolean isTooFar()
    {
        return tooFar;
    }

    /**
     * Get the peak of the wave whose place is shown.
     * 
     * @return The peak, empty when no place is shown.
     */
    public Optional<LineupPeak> getPeak()
    {
        return mark.getPeak();
    }

    /**
     * Get the reading of the wave from the place of the player.
     * 
     * @return The reading of the last look, empty without a wave or inside of its break.
     */
    public Optional<LineupReading> getReading()
    {
        return Optional.ofNullable(reading);
    }

    /**
     * Get the mark at the place of the wave that comes to the player.
     * 
     * @return The mark.
     */
    public LineupMark getMark()
    {
        return mark;
    }

    /**
     * Get the marks of the other peaks, where the player can choose to go.
     * 
     * @return The marks.
     */
    public LineupMarks getMarks()
    {
        return marks;
    }

    /**
     * Get the place shown alongshore.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return mark.getX();
    }

    /**
     * Get the distance of the place shown from the shoreline.
     * 
     * @return The distance, in meters.
     */
    public double getY()
    {
        return mark.getY();
    }

    /**
     * Get the opacity of the mark.
     * 
     * @return The opacity, from 0 when the player is there or without a wave to 1.
     */
    public double getOpacity()
    {
        return mark.getOpacity();
    }

    /**
     * Get the time since the start, for its animation.
     * 
     * @return The time, in seconds.
     */
    public double getTime()
    {
        return time;
    }
}
