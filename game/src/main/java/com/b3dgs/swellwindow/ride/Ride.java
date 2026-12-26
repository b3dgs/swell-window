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
package com.b3dgs.swellwindow.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.TimedAction;

/**
 * A ride (REQ-15): the surfer on its feet on a wave of the field while its break runs along the crest. The move steers
 * in the frame of the wave: up or down the face, which gives speed when it is quick, and back along the crest, slower
 * to let the foam come, never backward. Without it the wave holds the surfer just ahead of the foam. The sections offer
 * the manoeuvres, each a timed action: only a turn takes the surfer back toward the foam. All is a function of the
 * start, the waves and the inputs, so the same inputs give the same ride again (REQ-16). A ride started in the foam
 * stays in it: straight to the shore, to a side as asked, without any manoeuvre. So does one started on a swell that
 * does not break, that ends before it does.
 */
public final class Ride
{
    /** Way between two looks at the crest, in meters. */
    private static final double LOOK = 2.0;
    /** Way on both sides of the take-off looked at for the side the wave opens to, in meters. */
    private static final double LOOK_SIDE = 25.0;

    /** The wave. */
    private final RideWave wave;
    /** The surfer. */
    private final Rider rider;
    /** The line. */
    private final RideLine line;
    /** The manoeuvres. */
    private final ManoeuvreRun run = new ManoeuvreRun();
    /** What ends the ride. */
    private final RideWatch watch;
    /** The manoeuvres done. */
    private final List<RideMove> moves = new ArrayList<>();
    /** What is ridden. */
    private final RideKind kind;
    /** The height of the wave ridden, in meters: the present one where it took the surfer, but on a face. */
    private final double height;
    /** The way across the shore from the face to the place of the take-off, in meters. */
    private final double startAway;
    /** The time since the take-off, in seconds. */
    private double time;
    /** The way over the ground, in meters. */
    private double length;
    /** The distance from the shoreline, in meters. */
    private double y;
    /** The speed alongshore over the last step, in meters per second. */
    private double along;
    /** The speed toward the ocean over the last step, in meters per second. */
    private double out;
    /** The speed over the ground of the last step, without the way up and down the face, in meters per second. */
    private double speed;
    /** The largest speed over the ground, in meters per second. */
    private double topSpeed;
    /** The energy spent since it was taken, in points. */
    private double energy;
    /** The burst spent since it was taken, in points. */
    private double burst;
    /** The manoeuvre tried since it was taken, <code>null</code> for none. */
    private RideTry tried;
    /** If the last manoeuvre had less burst than it costs. */
    private boolean weak;
    /** How it ended, <code>null</code> until then. */
    private RideEnd end;
    /** The place of the take-off alongshore, in meters. */
    private final double startX;
    /** The largest speed along the wave in the next step, infinite when nobody is in the way, in meters per second. */
    private double most = Double.POSITIVE_INFINITY;

    /**
     * Start a ride on a wave that breaks, on its face or in its foam.
     * 
     * @param wave The wave.
     * @param rider The surfer.
     * @param start The start.
     */
    public Ride(RideWave wave, Rider rider, Start start)
    {
        this(wave, rider, start, isFoam(wave, start.x) ? RideKind.FOAM : RideKind.FACE);
    }

    /**
     * Start a ride.
     * 
     * @param wave The wave.
     * @param rider The surfer.
     * @param start The start.
     * @param kind What is ridden.
     */
    public Ride(RideWave wave, Rider rider, Start start, RideKind kind)
    {
        this.wave = wave;
        this.rider = rider;
        this.kind = kind;
        watch = new RideWatch(start.quality);
        line = new RideLine(wave, rider, start.x, getWay(wave, start), start.quality);
        height = kind == RideKind.FACE ? wave.getHeight() : wave.getPresentHeight(start.x);
        if (kind == RideKind.SWELL)
        {
            line.sit(watch.getPush());
        }
        startX = start.x;
        startAway = start.y - getLineY();
        y = start.y;
    }

    /**
     * Check if a wave is already broken for a surfer that gets to its feet on it.
     * 
     * @param wave The wave.
     * @param x The place alongshore, in meters.
     * @return <code>true</code> if it is ridden in the foam, <code>false</code> on the face.
     */
    public static boolean isFoam(RideWave wave, double x)
    {
        return wave.getBreakIn(x) < RideTuning.TAKEOFF_INSIDE_SECONDS;
    }

    /**
     * Get the way of a ride.
     * 
     * @param wave The wave.
     * @param start The start.
     * @return The side asked, or else the one that breaks the latest: 1 toward the positive {@code x}, -1 toward the
     *         negative one.
     */
    private static double getWay(RideWave wave, Start start)
    {
        final double way;
        if (Math.abs(start.moveX) > 0.0)
        {
            way = Math.signum(start.moveX);
        }
        else
        {
            final double left = wave.getBreakIn(start.x + LOOK_SIDE);
            way = left >= wave.getBreakIn(start.x - LOOK_SIDE) ? 1.0 : -1.0;
        }
        return way;
    }

    /**
     * Go on for a step, once the waves have. Nothing changes once it is over.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     * @throws IllegalArgumentException If the step is not over zero.
     */
    public void update(double stepSeconds, RideInput input)
    {
        Check.strictlyPositive(stepSeconds, "stepSeconds");
        if (end == null)
        {
            time += stepSeconds;
            energy += RideTuning.RIDE_ENERGY * stepSeconds;
            if (kind == RideKind.FACE)
            {
                surf(stepSeconds, input);
            }
            else
            {
                final double lastX = line.getX();
                end = drift(stepSeconds, input.moveX());
                measure(stepSeconds, lastX);
            }
        }
    }

    /**
     * Go on for a step in the foam or on a swell, that lead the surfer.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moveX The move alongshore, from -1 to 1.
     * @return How the ride ends, <code>null</code> if it goes on.
     */
    private RideEnd drift(double stepSeconds, double moveX)
    {
        final RideEnd found;
        if (kind == RideKind.FOAM)
        {
            line.drift(stepSeconds, moveX);
            found = watch.findInFoam(stepSeconds, wave, line);
        }
        else
        {
            line.glide(stepSeconds, moveX, watch.getPush());
            found = watch.findOnSwell(stepSeconds, wave, rider, line);
        }
        return found;
    }

    /**
     * Go on for a step on the face.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     */
    private void surf(double stepSeconds, RideInput input)
    {
        final double lastX = line.getX();
        final ManoeuvreEvent event = run.update(stepSeconds, input.act());
        if (event == ManoeuvreEvent.STARTED)
        {
            start(run.getCurrent().orElseThrow(), input.burst());
        }
        else if (event == ManoeuvreEvent.MISSED)
        {
            line.slow(RideTuning.MANOEUVRE_MISS_SPEED);
        }
        event.getTry(run.getLast()).ifPresent(last -> tried = last);
        move(stepSeconds, input);
        line.hold(most);
        measure(stepSeconds, lastX);
        final RideEnd found = watch.find(stepSeconds, wave, line, run.getCurrent(), input.moveY());
        end = event == ManoeuvreEvent.FELL ? RideEnd.MISSED : found;
        if (most < Double.POSITIVE_INFINITY)
        {
            run.cancel();
            most = Double.POSITIVE_INFINITY;
        }
        else if (end == null)
        {
            run.offer(getSection(), rider, wave, input.aid());
        }
    }

    /**
     * Start a manoeuvre: with less burst than it costs it takes all there is, and is weaker.
     * 
     * @param manoeuvre The manoeuvre.
     * @param ready The burst left, in points.
     */
    private void start(Manoeuvre manoeuvre, double ready)
    {
        final double cost = getBurst(manoeuvre);
        energy += RideTuning.MANOEUVRE_ENERGY;
        burst += Math.min(cost, ready);
        weak = ready < cost;
        line.start(manoeuvre, run.getQuality(), Math.min(1.0, ready / cost));
        moves.add(new RideMove(manoeuvre, time, run.getQuality()));
    }

    /**
     * Get the distance from the shoreline the line of the surfer gives.
     * 
     * @return The distance, in meters: on the face, or just before the front of the foam.
     */
    private double getLineY()
    {
        return isInFoam() ? wave.getFront(line.getX()) - RideTuning.FOAM_AHEAD : line.getY();
    }

    /**
     * Move on the wave: the manoeuvre that is on leads the line, or else the player.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     */
    private void move(double stepSeconds, RideInput input)
    {
        final Optional<Manoeuvre> manoeuvre = run.getCurrent();
        if (manoeuvre.isPresent())
        {
            line.follow(stepSeconds, manoeuvre.get(), run.getProgress(), run.getQuality());
        }
        else
        {
            line.steer(stepSeconds, input);
            burst += line.takeBurst();
        }
    }

    /**
     * Measure the way of a step over the ground.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param lastX The place alongshore before it, in meters.
     */
    private void measure(double stepSeconds, double lastX)
    {
        final double lastY = y;
        // from the place of the take-off to the one on the face
        y = getLineY() + startAway * Math.max(0.0, 1.0 - time / RideTuning.RIDE_START_SECONDS);
        along = (line.getX() - lastX) / stepSeconds;
        out = (y - lastY) / stepSeconds;
        speed = StrictMath.hypot(along, wave.getSpeed(line.getX()));
        length += speed * stepSeconds;
        topSpeed = Math.max(topSpeed, speed);
    }

    /**
     * Get the section the surfer is on.
     * 
     * @return The section.
     */
    private ManoeuvreSection getSection()
    {
        return new ManoeuvreSection(line.getHeight(),
                                    wave.getBreakIn(line.getX()),
                                    line.getSpeed() / line.getHeldSpeed(),
                                    getFace(),
                                    isClosing());
    }

    /**
     * Check if a section ahead closes: it breaks soon, and much sooner than the surfer can pass it.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isClosing()
    {
        final double here = Math.max(0.0, getBreakIn());
        // all of it is closed around a surfer in the foam, and nothing is on a swell: there is nothing to warn of
        final double reach = kind == RideKind.FACE ? RideTuning.RIDE_AHEAD : 0.0;
        boolean closing = false;
        for (double ahead = RideTuning.RIDE_CLOSE_WIDTH; ahead <= reach && !closing; ahead += LOOK)
        {
            final double left = wave.getBreakIn(line.getX(ahead));
            closing = left < RideTuning.RIDE_AHEAD_SECONDS && left - here < ahead / (2.0 * line.getHeldSpeed());
        }
        return closing;
    }

    /**
     * Get the time left before the wave breaks on the surfer.
     * 
     * @return The time, in seconds, negative in the foam.
     */
    public double getBreakIn()
    {
        return wave.getBreakIn(line.getX());
    }

    /**
     * Get the face under the surfer.
     * 
     * @return The face.
     */
    public RideFace getFace()
    {
        return wave.getFace(line.getX());
    }

    /**
     * Check if the ride is in the foam of a wave already broken: straight to the shore, without any manoeuvre.
     * 
     * @return <code>true</code> in the foam, <code>false</code> on the face or on a swell.
     */
    public boolean isInFoam()
    {
        return kind == RideKind.FOAM;
    }

    /**
     * Check if the ride is on a swell that does not break: a glide with it, without any manoeuvre nor foam.
     * 
     * @return <code>true</code> on a swell, <code>false</code> on the face or in the foam.
     */
    public boolean isOnSwell()
    {
        return kind == RideKind.SWELL;
    }

    /**
     * Get what is ridden, the same for the whole ride.
     * 
     * @return The kind.
     */
    public RideKind getKind()
    {
        return kind;
    }

    /**
     * Get the push of a swell.
     * 
     * @return The push, from 0 where it leaves the board behind to 1, of no use but on a swell.
     */
    public double getPush()
    {
        return watch.getPush();
    }

    /**
     * Get the speed to a side in the foam or on a swell.
     * 
     * @return The speed, in meters per second, positive toward the positive {@code x}, 0 on the face.
     */
    public double getSideSpeed()
    {
        return line.getSide();
    }

    /**
     * Get the steepness under which the face does not carry the surfer, so that the wave leaves it behind.
     * 
     * @return The steepness, from 0 to 1, lower for a longer board.
     */
    public double getFlat()
    {
        return line.getFlat();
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
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return line.getX();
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
     * @return The height: 0 at the bottom, under it on the flat water, 1 at the lip, over it in the air.
     */
    public double getHeight()
    {
        return line.getHeight();
    }

    /**
     * Get the change of the height on the face in the last step.
     * 
     * @return The change, per second, positive up.
     */
    public double getClimb()
    {
        return line.getClimb();
    }

    /**
     * Get the side ridden.
     * 
     * @return Left or right.
     */
    public PeelSide getSide()
    {
        return line.getWay() > 0.0 ? PeelSide.LEFT : PeelSide.RIGHT;
    }

    /**
     * Get the part of the speed that goes along the crest.
     * 
     * @return The part, from -1 back toward the foam, under 0 in a turn only, to 1 with the peel. In the foam, where
     *         there is no peel to follow, the one of a surfer that asks nothing.
     */
    public double getHeading()
    {
        return line.getHeading();
    }

    /**
     * Get the number of good pushes of the pumping, to show and sound each one.
     * 
     * @return The number since the start of the ride.
     */
    public int getPushes()
    {
        return line.getPushes();
    }

    /**
     * Get how much the surfer runs ahead of the pocket by its pumping.
     * 
     * @return The part, from 0 held by the foam to 1.
     */
    public double getRun()
    {
        return line.getRun();
    }

    /**
     * Check if the surfer slows down to let the foam come.
     * 
     * @return <code>true</code> with a move back toward the foam, on a face.
     */
    public boolean isSlowing()
    {
        return line.isSlowing();
    }

    /**
     * Get the speed over the ground in the last step: the one along the crest and the one of the wave, without the way
     * up and down the face, that is drawn larger than true.
     * 
     * @return The speed, in meters per second.
     */
    public double getSpeed()
    {
        return speed;
    }

    /**
     * Get the direction faced over the ground, seen from above.
     * 
     * @return The direction of the last step, toward the shore before the first one.
     */
    public Facing getFacing()
    {
        return Facing.isZero(along, out) ? Facing.DOWN : Facing.of(along, out);
    }

    /**
     * Get the manoeuvre offered.
     * 
     * @return The manoeuvre, empty without an offer.
     */
    public Optional<Manoeuvre> getOffer()
    {
        return run.getOffer();
    }

    /**
     * Get the gauge of the manoeuvre offered.
     * 
     * @return The gauge, empty without an offer.
     */
    public Optional<TimedAction> getGauge()
    {
        return run.getGauge();
    }

    /**
     * Get the manoeuvre that is on.
     * 
     * @return The manoeuvre, empty without one.
     */
    public Optional<Manoeuvre> getManoeuvre()
    {
        return run.getCurrent();
    }

    /**
     * Get the part done of the manoeuvre that is on.
     * 
     * @return The part, from 0 to 1, 0 without one.
     */
    public double getProgress()
    {
        return run.getProgress();
    }

    /**
     * Get the time since the take-off.
     * 
     * @return The time, in seconds.
     */
    public double getTime()
    {
        return time;
    }

    /**
     * Take the energy spent since the last call, without the one of a fall.
     * 
     * @return The energy, in points.
     */
    public double takeEnergy()
    {
        final double spent = energy;
        energy = 0.0;
        return spent;
    }

    /**
     * Take the burst spent by the manoeuvres since the last call.
     * 
     * @return The energy in the real difficulty, in points.
     */
    public double takeBurst()
    {
        final double spent = burst;
        burst = 0.0;
        return spent;
    }

    /**
     * Get the burst a manoeuvre costs the surfer.
     * 
     * @param manoeuvre The manoeuvre.
     * @return The energy in the real difficulty, in points.
     */
    public double getBurst(Manoeuvre manoeuvre)
    {
        return rider.getBurst(manoeuvre);
    }

    /**
     * Take the manoeuvre tried since the last call: a press for it, in its window or not.
     * 
     * @return The try, empty without a press.
     */
    public Optional<RideTry> takeTry()
    {
        final Optional<RideTry> last = Optional.ofNullable(tried);
        tried = null;
        return last;
    }

    /**
     * Check if the last manoeuvre had less burst than it costs, which made it narrower and slower.
     * 
     * @return <code>true</code> if so, <code>false</code> before the first one.
     */
    public boolean isWeak()
    {
        return weak;
    }

    /**
     * Tell that another surfer is in the way ahead on the face: in the next step the line goes no faster than it, and
     * there is no room for a manoeuvre.
     * 
     * @param along The largest speed along the wave, in meters per second, infinite for a wave without room for a
     *            manoeuvre only.
     */
    public void block(double along)
    {
        most = Math.min(Double.MAX_VALUE, along);
    }

    /**
     * Fall on the board of another surfer, if the ride is not over yet.
     */
    public void hit()
    {
        if (end == null)
        {
            end = RideEnd.CUT;
        }
    }

    /**
     * Get the place where the surfer got to its feet.
     * 
     * @return The place alongshore, in meters.
     */
    public double getStartX()
    {
        return startX;
    }

    /**
     * End the ride where the beach or the wave ends for the surfer, if it is not over yet.
     */
    public void stop()
    {
        if (end == null)
        {
            end = RideEnd.FADED;
        }
    }

    /**
     * Get the way ridden over the ground.
     * 
     * @return The way, in meters.
     */
    public double getLength()
    {
        return length;
    }

    /**
     * Check if the ride is over.
     * 
     * @return <code>true</code> if over, <code>false</code> else.
     */
    public boolean isOver()
    {
        return end != null;
    }

    /**
     * Get the foam the ride ends in, for what a failed pass already does.
     * 
     * @return The fall, empty if the ride goes on or left the surfer out of the foam.
     */
    public Optional<RideFall> getFall()
    {
        return Optional.ofNullable(end)
                       .filter(RideEnd::isInFoam)
                       .map(last -> new RideFall(wave.toFoam(line.getX()), !last.isFall()));
    }

    /**
     * Get the record of the ride.
     * 
     * @return The record, empty until it is over.
     */
    public Optional<RideRecord> getRecord()
    {
        return Optional.ofNullable(end)
                       .map(last -> new RideRecord(height, getSide(), time, length, topSpeed, moves, last));
    }

    /**
     * The start of a ride.
     * 
     * @param x The place of the take-off alongshore, in meters.
     * @param y Its distance from the shoreline, in meters.
     * @param moveX The move asked alongshore, whose side is the one of the ride, 0 for the side the wave opens to.
     * @param quality The quality of the take-off, from 0 to 1.
     */
    public record Start(double x, double y, double moveX, double quality)
    {
        // Values only.
    }
}
