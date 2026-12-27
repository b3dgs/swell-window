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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.ride.RideWave;

/**
 * A wave another surfer takes, from the first stroke to the end of the ride. It is far simpler than the one of the
 * player: the skill gives the chance to get up, the speed and the turns, and the surfer keeps itself near the foam.
 */
public final class OtherRide
{
    /** Middle of the face. */
    private static final double MIDDLE = 0.5;
    /** Height on the face at the take-off. */
    private static final double HIGH = 0.8;

    /** The wave. */
    private final RideWave wave;
    /** The surfer. */
    private final Regular regular;
    /** What draws its luck. */
    private final RandomSource random;
    /** The side it goes to: 1 to the positive x, -1 to the negative one. */
    private final double way;
    /** The place where it takes the wave, alongshore, in meters. */
    private final double start;
    /** Longest ride, in seconds. */
    private final double longest;
    /** Why it takes a wave that is not its own, <code>null</code> for its own. */
    private DropReason reason;
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;
    /** How far it was from its line at the take-off, in meters. */
    private double startAway;
    /** The height on the face, from 0 to 1, more over the lip. */
    private double height = HIGH;
    /** How fast the height changes, per second. */
    private double climb;
    /** The speed along the wave, in meters per second. */
    private double speed;
    /** The largest speed in the next step, in meters per second. */
    private double most = Double.POSITIVE_INFINITY;
    /** The speed it goes at least in the next step, in meters per second. */
    private double least;
    /** The time since it is on its feet, in seconds, 0 until then. */
    private double up;
    /** The time left before it gives up, in seconds. */
    private double left = Double.POSITIVE_INFINITY;
    /** How it gives up. */
    private OtherEnd givenUp = OtherEnd.OUT;
    /** If the others have seen it on its feet. */
    private boolean seen;
    /** If it is told between the player and it whose wave it is. */
    private boolean settled;
    /** If its board had its chance to touch the one of the player. */
    private boolean brushed;
    /** How it ends, <code>null</code> until then. */
    private OtherEnd end;
    /** The time since the end, in seconds. */
    private double ending;

    /**
     * Start to paddle for a wave.
     * 
     * @param take The wave and the place.
     * @param y The distance from the shoreline, in meters.
     * @param reason Why it takes a wave that is not its own, <code>null</code> for its own.
     * @param regular The surfer.
     * @param random What draws its luck.
     */
    OtherRide(OtherTake take, double y, DropReason reason, Regular regular, RandomSource random)
    {
        super();
        wave = take.wave();
        way = take.way();
        start = take.start();
        x = start;
        this.y = y;
        this.reason = reason;
        this.regular = regular;
        this.random = random;
        longest = OthersTuning.RIDE_LEAST
                  + OthersTuning.RIDE_SKILL * regular.skill() * random.nextDouble(MIDDLE, 1.0 + MIDDLE);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        if (end != null)
        {
            finish(stepSeconds);
        }
        else if (up > 0.0)
        {
            ride(stepSeconds);
        }
        else
        {
            paddle(stepSeconds);
        }
    }

    /**
     * Paddle down the line of the wave, up to the moment to get up.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void paddle(double stepSeconds)
    {
        final double before = reason == null ? OthersTuning.STAND_BEFORE : OthersTuning.STAND_AHEAD;
        final double time = wave.getBreakIn(x) - before;
        if (time > stepSeconds)
        {
            y += (wave.getBreakPlace(x, before) - y) * stepSeconds / time;
        }
        else if (random.nextDouble() < getStandChance(regular.skill(), wave.getHeight()))
        {
            up = stepSeconds;
            startAway = y - getLine();
            speed = getBestSpeed();
        }
        else
        {
            end = random.nextDouble() < OthersTuning.STAND_FALL ? OtherEnd.FALL : OtherEnd.OUT;
            // a wave that passes under is over at once
            ending = OthersTuning.RIDE_OUT;
        }
    }

    /**
     * Get the chance to get up on a wave.
     * 
     * @param skill The skill of the surfer, from 0 to 1.
     * @param size The height of the wave, in meters.
     * @return The chance, from 0 to 1.
     */
    static double getStandChance(double skill, double size)
    {
        final double fear = OthersTuning.STAND_HEIGHT * Math.max(0.0, size - 1.0 - MIDDLE) * (1.0 - skill);
        return Math.max(0.0, Values.lerp(OthersTuning.STAND_LEARNS, OthersTuning.STAND_MASTERS, skill) - fear);
    }

    /**
     * Get the speed the surfer holds in the pocket.
     * 
     * @return The speed, in meters per second.
     */
    private double getBestSpeed()
    {
        final double skill = Values.lerp(OthersTuning.RIDE_LEARNS, OthersTuning.RIDE_MASTERS, regular.skill());
        return Tuning.SURFER_SPEED * skill * (reason == null ? 1.0 : reason.getPace());
    }

    /**
     * Ride for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void ride(double stepSeconds)
    {
        up += stepSeconds;
        left -= stepSeconds;
        final double pocket = reason == null ? OthersTuning.RIDE_POCKET : OthersTuning.RIDE_POCKET_AHEAD;
        final double away = (wave.getBreakIn(x) - pocket) / OthersTuning.RIDE_SHOULDER;
        final double part = Values.lerp(1.0, OthersTuning.RIDE_WAIT, Curve.smooth(away));
        final double fast = Math.max(least, getBestSpeed() * part);
        final double wanted = fast > most ? most : fast;
        speed += (wanted - speed) * Math.min(1.0, stepSeconds / OthersTuning.RIDE_SPEED_SECONDS);
        most = Double.POSITIVE_INFINITY;
        least = 0.0;
        x += way * speed * stepSeconds;
        climb(stepSeconds, getTurn());
        end = findEnd();
    }

    /**
     * Get the height of the line: up and down the face, wider and faster for a better surfer.
     * 
     * @return The height, from 0 to 1.
     */
    private double getTurn()
    {
        final double skill = regular.skill();
        final double turn = Values.lerp(OthersTuning.RIDE_TURN_SLOW, OthersTuning.RIDE_TURN_FAST, skill);
        final double size = Values.lerp(OthersTuning.RIDE_TURN_SMALL, OthersTuning.RIDE_TURN_LARGE, skill);
        final double line = MIDDLE + size * StrictMath.cos(2.0 * StrictMath.PI * up / turn);
        return Values.lerp(HIGH, line, Curve.smooth(up / OthersTuning.RIDE_START));
    }

    /**
     * Go to a height on the face.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param next The height.
     */
    private void climb(double stepSeconds, double next)
    {
        climb = (next - height) / stepSeconds;
        height = next;
        y = getLine() + startAway * Math.max(0.0, 1.0 - up / OthersTuning.RIDE_START);
    }

    /**
     * Get the place of the line on the face.
     * 
     * @return The distance from the shoreline, in meters.
     */
    private double getLine()
    {
        return wave.getFront(x) - (1.0 - height) * wave.getFaceLength();
    }

    /**
     * Find how the ride ends at this step.
     * 
     * @return The end, <code>null</code> while it goes on.
     */
    private OtherEnd findEnd()
    {
        final double breakIn = wave.getBreakIn(x);
        final OtherEnd found;
        if (left <= 0.0)
        {
            found = givenUp;
        }
        else if (breakIn <= 0.0)
        {
            found = regular.skill() >= OthersTuning.RIDE_STRAIGHT ? OtherEnd.INSIDE : OtherEnd.FALL;
        }
        else if (up >= longest || breakIn > OthersTuning.FLAT_SECONDS)
        {
            found = OtherEnd.OUT;
        }
        else
        {
            found = null;
        }
        return found;
    }

    /**
     * End the ride for a step: over the lip, or straight with the foam.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void finish(double stepSeconds)
    {
        ending += stepSeconds;
        if (end == OtherEnd.INSIDE)
        {
            climb = 0.0;
            y -= wave.getSpeed(x) * stepSeconds;
        }
        else if (end == OtherEnd.OUT && up > 0.0)
        {
            x += way * speed * stepSeconds;
            climb(stepSeconds, height + (1.0 + OthersTuning.RIDE_OVER - height) * stepSeconds / OthersTuning.RIDE_OUT);
        }
    }

    /**
     * Go no faster than something ahead, in the next step.
     * 
     * @param along The largest speed, in meters per second.
     */
    void hold(double along)
    {
        most = Math.min(most, along);
    }

    /**
     * Get out of the way of somebody right behind it, in the next step.
     */
    void hurry()
    {
        least = Tuning.SURFER_SPEED * OthersTuning.RIDE_HURRY;
    }

    /**
     * Give the wave up soon, unless it does so sooner.
     * 
     * @param seconds The time until then, in seconds.
     * @param how How it ends.
     */
    void giveUp(double seconds, OtherEnd how)
    {
        if (seconds < left)
        {
            left = seconds;
            givenUp = how;
        }
    }

    /**
     * Check if it gives the wave up already.
     * 
     * @return <code>true</code> if so.
     */
    boolean isGivingUp()
    {
        return left < Double.POSITIVE_INFINITY;
    }

    /**
     * Take the news of a surfer on its feet.
     * 
     * @return <code>true</code> the first time, once it is on its feet.
     */
    boolean takeStart()
    {
        final boolean first = !seen && up > 0.0;
        seen = seen || first;
        return first;
    }

    /**
     * Take the moment to tell whose wave it is, with the player on it too.
     * 
     * @return <code>true</code> the first time.
     */
    boolean takeSettling()
    {
        final boolean first = !settled;
        settled = true;
        return first;
    }

    /**
     * Take the moment its board and the one of the player may touch.
     * 
     * @return <code>true</code> the first time.
     */
    boolean takeBrush()
    {
        final boolean first = !brushed;
        brushed = true;
        return first;
    }

    /**
     * Get the surfer on the wave as the others see it.
     * 
     * @return The surfer.
     */
    OtherTake getTake()
    {
        return new OtherTake(wave, way, start, x, up);
    }

    /**
     * Get why the surfer takes a wave that is not its own.
     * 
     * @return The reason, <code>null</code> for its own.
     */
    DropReason getReason()
    {
        return reason;
    }

    /**
     * Tell why the surfer is on the wave of another one.
     * 
     * @param why The reason.
     */
    void setReason(DropReason why)
    {
        reason = why;
    }

    /**
     * Check if the surfer still takes part in the wave.
     * 
     * @return <code>true</code> until its end.
     */
    boolean isOn()
    {
        return end == null;
    }

    /**
     * Get how it ends.
     * 
     * @return The end, <code>null</code> until then.
     */
    public OtherEnd getEnd()
    {
        return end;
    }

    /**
     * Check if the end is over too.
     * 
     * @return <code>true</code> once the surfer has left the wave.
     */
    boolean isOver()
    {
        final double seconds = switch (end)
        {
            case OUT -> OthersTuning.RIDE_OUT;
            case INSIDE -> OthersTuning.RIDE_INSIDE;
            case FALL -> 0.0;
            case null -> Double.POSITIVE_INFINITY;
        };
        return ending >= seconds;
    }

    /**
     * Get the wave.
     * 
     * @return The wave.
     */
    public RideWave getWave()
    {
        return wave;
    }

    /**
     * Get the side it goes to.
     * 
     * @return 1 to the positive x, -1 to the negative one.
     */
    public double getWay()
    {
        return way;
    }

    /**
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return x;
    }

    /**
     * Get the distance from the shoreline.
     * 
     * @return The distance, in meters.
     */
    public double getY()
    {
        return y;
    }

    /**
     * Get the height on the face.
     * 
     * @return The height, from 0 at its bottom to 1 at its top, more over the lip.
     */
    public double getHeight()
    {
        return height;
    }

    /**
     * Get how fast it goes up the face.
     * 
     * @return The change of the height, per second.
     */
    public double getClimb()
    {
        return climb;
    }

    /**
     * Get the speed along the wave.
     * 
     * @return The speed, in meters per second.
     */
    public double getSpeed()
    {
        return speed;
    }

    /**
     * Get the speed over the ground, along the wave and with it to the shore, as the one of a {@link
     * com.b3dgs.swellwindow.ride.Ride}. Straight with the foam, it goes to the shore only.
     * 
     * @return The speed, in meters per second.
     */
    public double getGroundSpeed()
    {
        return StrictMath.hypot(end == OtherEnd.INSIDE ? 0.0 : speed, wave.getSpeed(x));
    }

    /**
     * Get the time since the surfer is on its feet.
     * 
     * @return The time, in seconds, 0 as long as it paddles.
     */
    public double getUp()
    {
        return up;
    }
}
