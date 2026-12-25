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
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The place to wait for the next wave worth it, as the player is shown it (REQ-14): beside its peak, on the side it
 * opens to. It shows while the player is afloat beyond the break, or a little inside of it to lead the player back out,
 * always whole until the player is there, comes back once it drifted away, and is gone on a wave.
 */
public final class LineupSpot
{
    /** Way to a new place from which the mark goes there at once instead of sliding, in meters. */
    private static final double FAR = 2.0 * RideTuning.LINEUP_ALONG;

    /** The peak of the wave whose place is shown, <code>null</code> for none. */
    private LineupPeak peak;
    /** The reading of the wave from the place of the player, <code>null</code> without one. */
    private LineupReading reading;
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
    /** The place of the wave alongshore, in meters. */
    private double targetX;
    /** The distance of the place of the wave from the shoreline, in meters. */
    private double targetY;
    /** The place shown alongshore, in meters. */
    private double x;
    /** The distance of the place shown from the shoreline, in meters. */
    private double y;
    /** The opacity of the mark, from 0 to 1. */
    private double opacity;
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
        if (look <= 0.0)
        {
            look = RideTuning.LINEUP_LOOK_SECONDS;
            read(waves, surfer);
        }
        final double part = Math.min(1.0, stepSeconds / RideTuning.LINEUP_MARK_SECONDS);
        if (StrictMath.hypot(targetX - x, targetY - y) > FAR)
        {
            x = targetX;
            y = targetY;
            opacity = 0.0;
        }
        x += (targetX - x) * part;
        y += (targetY - y) * part;
        opacity += (getTarget() - opacity) * part;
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
        final Optional<LineupReading> next = guided && !tooFar ? look(waves, surfer.getX(), place)
                                                               : Optional.empty();
        next.ifPresent(wave ->
        {
            targetX = surfer.getX() + wave.moveX();
            targetY = place + wave.moveY();
        });
        peak = next.map(LineupReading::peak).orElse(null);
        // from inside, the wave would break before the player: there is nothing to paddle for yet
        reading = outside ? next.orElse(null) : null;
        foam = readFoam(waves, surfer).orElse(null);
        there = isThere();
        startIn = reading == null ? Double.POSITIVE_INFINITY : reading.getStartIn(surfer.getRider());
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
     * Read the next wave worth it from a place: one that opens if any comes, even a little smaller, as a surfer lets
     * those that close out go.
     * 
     * @param waves The waves of the slot.
     * @param fromX The place alongshore, in meters.
     * @param fromY The distance from the shoreline, in meters.
     * @return The reading, empty without a wave.
     */
    private static Optional<LineupReading> look(SlotWaves waves, double fromX, double fromY)
    {
        final WaveField field = waves.getField();
        final Wind wind = waves.getConditions().wind();
        final double height = waves.getBreakingHeight();
        return Lineup.next(field, wind, fromX, fromY, RideTuning.LINEUP_WORTH * height)
                     .map(next -> next.peak().open() ? next
                                                     : Lineup.nextOpen(field,
                                                                       wind,
                                                                       fromX,
                                                                       fromY,
                                                                       RideTuning.LINEUP_WORTH_OPEN * height)
                                                             .orElse(next));
    }

    /**
     * Get the opacity the mark goes to.
     * 
     * @return The opacity, from 0 to 1.
     */
    private double getTarget()
    {
        return peak == null || there ? 0.0 : 1.0;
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
        return Optional.ofNullable(peak);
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
     * Get the place shown alongshore.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return x;
    }

    /**
     * Get the distance of the place shown from the shoreline.
     * 
     * @return The distance, in meters.
     */
    public double getY()
    {
        return y;
    }

    /**
     * Get the opacity of the mark.
     * 
     * @return The opacity, from 0 when the player is there or without a wave to 1.
     */
    public double getOpacity()
    {
        return opacity;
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
