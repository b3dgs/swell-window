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
package com.b3dgs.swellwindow.front;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideKind;

/**
 * The wave of a ride as the picture from the front shows it: how far the foam is behind the surfer and ahead of it, the
 * height of the face and its kind, the tube, and the way of the surfer along it. It follows the rules and has none;
 * what the rules change at once, it changes in a short time.
 */
public final class FrontWave
{
    /** Way between two looks at the crest, in meters. */
    private static final double LOOK = 1.0;
    /** Looks between a place that is broken and one that is not. */
    private static final int CLOSER = 6;
    /** Way through the foam where the surfer in it still finds its edge, in meters. */
    private static final double INSIDE = 4.0;
    /** Way the foam goes over the surfer it takes, or over another foam, in meters. */
    private static final double OVER = 2.5;

    /** The way of the surfer along the wave, in pixels. */
    private final FrontValue scroll = new FrontValue();
    /** The way from the edge of the foam behind to the surfer, in meters. */
    private final FrontValue behind = new FrontValue();
    /** The way from the surfer to the foam ahead, in meters. */
    private final FrontValue ahead = new FrontValue();
    /** How much a section ahead is about to close, from 0 to 1. */
    private final FrontValue closing = new FrontValue();
    /** The height of the face, in pixels. */
    private final FrontValue wall = new FrontValue();
    /** How much the tube is open, from 0 to 1. */
    private final FrontValue tube = new FrontValue();
    /** The part shown of the present kind over the one before, from 0 to 1. */
    private final FrontValue turned = new FrontValue();
    /** The height of the face for the height of the wave, in pixels. */
    private double size;
    /** The time of the lumps of the foam of a ride in it, in seconds. */
    private final FrontValue roll = new FrontValue();
    /** What is ridden: the foam and a swell are all the picture shows of the wave. */
    private RideKind ridden = RideKind.FACE;
    /** The kind of the face. */
    private FrontKind kind = FrontKind.STEEP;
    /** The kind of the face before the present one. */
    private FrontKind lastKind = FrontKind.STEEP;
    /** The time the face under the surfer has been of another kind, in seconds. */
    private double otherKind;
    /** The speed of the surfer along the wave, in meters per second, positive with the peel. */
    private double speed;

    /**
     * Create without any wave.
     */
    public FrontWave()
    {
        super();
    }

    /**
     * Get the way on the wave where the foam starts.
     * 
     * @param ride The ride.
     * @param sense 1 to look ahead of the surfer, -1 to look behind it.
     * @param from The way from the surfer where the look starts, in meters.
     * @param to The way where it ends, in meters.
     * @param broken <code>true</code> to look for a place that is broken, <code>false</code> for one that is not.
     * @return The way, in meters, the last one looked at without any such place.
     */
    private static double find(Ride ride, double sense, double from, double to, boolean broken)
    {
        double far = from;
        while (far < to && isBroken(ride, sense * far) != broken)
        {
            far += LOOK;
        }
        double near = Math.max(from, far - LOOK);
        if (far < to)
        {
            for (int look = 0; look < CLOSER; look++)
            {
                final double middle = (near + far) / 2.0;
                if (isBroken(ride, sense * middle) == broken)
                {
                    far = middle;
                }
                else
                {
                    near = middle;
                }
            }
        }
        return Math.min(far, to);
    }

    /**
     * Get the way on the wave to the foam to come: the places about to break have it nearer and nearer until then.
     * 
     * @param ride The ride.
     * @param sense 1 to look ahead of the surfer, -1 to look behind it.
     * @param before The time left before a place breaks under which it counts, in seconds.
     * @return The way, in meters, {@link FrontTuning#FOAM_AWAY} at most.
     */
    private static double findNext(Ride ride, double sense, double before)
    {
        double away = FrontTuning.FOAM_AWAY;
        for (double far = 0.0; far < away; far += LOOK)
        {
            final double breakIn = ride.getWave().getBreakIn(ride.getX() + getWay(ride) * sense * far);
            if (breakIn < before)
            {
                away = Math.min(away, far + FrontTuning.FOAM_RUN * Math.max(0.0, breakIn));
            }
        }
        return away;
    }

    /**
     * Get how high the face is under the surfer: a face too flat to ride is seen to be.
     * 
     * @param ride The ride.
     * @return The part of the height of the wave, from {@link FrontTuning#END_FADED} to 1.
     */
    private static double getLift(Ride ride)
    {
        final double steep = ride.getFace().steepness() - ride.getFlat();
        return Values.lerp(FrontTuning.END_FADED,
                           1.0,
                           Curve.smooth(steep / (FrontTuning.FLAT_FROM - ride.getFlat())));
    }

    /**
     * Check if the wave is broken beside the surfer.
     * 
     * @param ride The ride.
     * @param away The way from the surfer, in meters, positive with the peel.
     * @return <code>true</code> if broken.
     */
    private static boolean isBroken(Ride ride, double away)
    {
        return ride.getWave().isBroken(ride.getX() + getWay(ride) * away);
    }

    /**
     * Get the way of a ride alongshore.
     * 
     * @param ride The ride.
     * @return 1 toward the positive {@code x}, -1 toward the negative one.
     */
    public static double getWay(Ride ride)
    {
        return ride.getSide() == PeelSide.LEFT ? 1.0 : -1.0;
    }

    /**
     * Get the way of a ride from the foam behind it.
     * 
     * @param ride The ride.
     * @return The way, in meters, negative with the surfer in the foam.
     */
    private static double findBehind(Ride ride)
    {
        final double away;
        if (isBroken(ride, 0.0))
        {
            away = -find(ride, 1.0, 0.0, INSIDE, false);
        }
        else
        {
            away = Math.min(find(ride, -1.0, 0.0, FrontTuning.FOAM_AWAY, true),
                            findNext(ride, -1.0, Double.POSITIVE_INFINITY));
        }
        return away;
    }

    /**
     * Get the way of a ride to a section already broken ahead of it.
     * 
     * @param ride The ride.
     * @param last The way from the foam behind, in meters.
     * @return The way, in meters, {@link FrontTuning#FOAM_AWAY} without any.
     */
    private static double findAhead(Ride ride, double last)
    {
        final double from = Math.max(0.0, -last);
        // with foam on both sides of the surfer, one goes over the other, and over the surfer that runs in this one
        return isBroken(ride, from) ? -OVER
                                    : Math.min(find(ride, 1.0, from, FrontTuning.FOAM_AWAY, true),
                                               findNext(ride, 1.0, ride.getBreakIn()));
    }

    /**
     * Get the height of the face the closest to the one of a wave among those a tube is drawn for.
     * 
     * @param height The height of the face, in pixels.
     * @return Its rank in {@link FrontTuning#TUBE_WALLS}.
     */
    static int getTubeRank(double height)
    {
        int best = 0;
        for (int rank = 1; rank < FrontTuning.TUBE_WALLS.size(); rank++)
        {
            final double away = Math.abs(FrontTuning.TUBE_WALLS.get(rank).intValue() - height);
            if (away < Math.abs(FrontTuning.TUBE_WALLS.get(best).intValue() - height))
            {
                best = rank;
            }
        }
        return best;
    }

    /**
     * Get the height of the wall of water of a ride.
     * 
     * @param ride The ride.
     * @return The height, in pixels: the one of the foam as it is now for a ride in it, lower and lower, and
     *         the one of a swell, lower as it leaves the surfer behind.
     */
    private static double getSize(Ride ride)
    {
        final double tall = switch (ride.getKind())
        {
            case FACE -> FrontTuning.WALL_BASE + FrontTuning.WALL_METER * ride.getWave().getHeight();
            case FOAM -> FrontTuning.FOAM_WALL_BASE + FrontTuning.FOAM_WALL_METER * ride.getFace().height();
            case SWELL -> (FrontTuning.SWELL_WALL_BASE + FrontTuning.SWELL_WALL_METER * ride.getFace().height())
                          * Values.lerp(FrontTuning.SWELL_WALL_WEAK, 1.0, ride.getPush());
        };
        return Math.min(FrontTuning.WALL_MAX, tall);
    }

    /**
     * Show the wave of a ride, as it is.
     * 
     * @param ride The ride.
     */
    public void start(Ride ride)
    {
        ridden = ride.getKind();
        roll.set(0.0);
        size = getSize(ride);
        kind = isOnFace() ? FrontKind.of(ride.getFace().hollow()) : FrontKind.SOFT;
        lastKind = kind;
        otherKind = 0.0;
        speed = 0.0;
        scroll.set(getPlace(ride));
        behind.set(findBehind(ride));
        ahead.set(findAhead(ride, behind.get()));
        closing.set(0.0);
        wall.set(isOnFace() ? size * getLift(ride) : size);
        tube.set(0.0);
        turned.set(1.0);
    }

    /**
     * Get the place of the surfer along the wave.
     * 
     * @param ride The ride.
     * @return The place, in pixels, that grows with the peel.
     */
    private static double getPlace(Ride ride)
    {
        return getWay(ride) * ride.getX() * FrontTuning.METER;
    }

    /**
     * Follow the ride for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param ride The ride, not over before the step.
     */
    public void update(double stepSeconds, Ride ride)
    {
        final double place = getPlace(ride);
        speed = (place - scroll.get()) / FrontTuning.METER / stepSeconds;
        scroll.move(place);
        if (isOnFace())
        {
            follow(stepSeconds, ride);
        }
        else
        {
            size = getSize(ride);
            wall.move(size);
            roll.move(roll.get() + stepSeconds);
        }
    }

    /**
     * Follow the face of the wave for a step, and the foam on both sides of it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param ride The ride.
     */
    private void follow(double stepSeconds, Ride ride)
    {
        final double most = FrontTuning.FOAM_SPEED * stepSeconds;
        final double last = findBehind(ride);
        behind.approach(last, most);
        ahead.approach(findAhead(ride, last), most);
        closing.approach(ride.isClosing() ? 1.0 : 0.0, stepSeconds / FrontTuning.CLOSING_SECONDS);

        final boolean on = ride.getManoeuvre().filter(Manoeuvre.TUBE::equals).isPresent();
        final boolean tubes = on || tube.get() > 0.0 || ride.getOffer().filter(Manoeuvre.TUBE::equals).isPresent();
        tube.approach(on ? 1.0 : 0.0,
                      stepSeconds / (on ? FrontTuning.TUBE_SECONDS : FrontTuning.TUBE_CLOSE_SECONDS));
        // the tubes are drawn for a few faces only: the face takes the height of one as soon as the tube is offered
        wall.approach(tubes ? FrontTuning.TUBE_WALLS.get(getTubeRank(size)).doubleValue() : size * getLift(ride),
                      Math.max(FrontTuning.WALL_SPEED, size / FrontTuning.FLAT_SECONDS) * stepSeconds);
        turn(stepSeconds, tubes ? FrontKind.HOLLOW : FrontKind.of(ride.getFace().hollow()), tubes);
    }

    /**
     * Turn the face to the kind it has under the surfer, once it lasts.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param next The kind under the surfer.
     * @param now <code>true</code> to turn to it without waiting.
     */
    private void turn(double stepSeconds, FrontKind next, boolean now)
    {
        otherKind = next == kind ? 0.0 : otherKind + stepSeconds;
        turned.approach(1.0, stepSeconds / FrontTuning.KIND_SECONDS);
        if (next != kind && turned.get() >= 1.0 && (now || otherKind >= FrontTuning.KIND_AFTER))
        {
            lastKind = kind;
            kind = next;
            otherKind = 0.0;
            turned.set(0.0);
        }
    }

    /**
     * Go on for a step once the ride is over: the surfer slows down, its foam takes it or its wave goes away.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param end The end of the ride.
     * @param left The part left of the end, from 1 to 0.
     */
    public void finish(double stepSeconds, RideEnd end, double left)
    {
        final double most = FrontTuning.END_FOAM * stepSeconds;
        scroll.move(scroll.get() + speed * left * FrontTuning.METER * stepSeconds);
        behind.approach(end.isInFoam() ? -OVER : behind.get(), most);
        ahead.approach(end == RideEnd.CLOSED ? -OVER : ahead.get(), most);
        closing.move(closing.get());
        tube.approach(0.0, stepSeconds / FrontTuning.TUBE_CLOSE_SECONDS);
        roll.move(roll.get() + stepSeconds);
        final boolean flat = end == RideEnd.FADED
                             || end == RideEnd.BEHIND
                             || end == RideEnd.SHORE
                             || end.isOnSwell();
        wall.approach(flat ? FrontTuning.END_FADED * size : wall.get(),
                      size * stepSeconds / FrontTuning.END_SECONDS);
        turned.approach(1.0, stepSeconds / FrontTuning.KIND_SECONDS);
    }

    /**
     * Get the way of the surfer along the wave.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The way, in pixels, that grows with the peel.
     */
    public double getScroll(double alpha)
    {
        return scroll.get(alpha);
    }

    /**
     * Get the speed of the surfer along the wave.
     * 
     * @return The speed in the last step of the ride, in meters per second, positive with the peel.
     */
    public double getSpeed()
    {
        return speed;
    }

    /**
     * Get the column of the edge of the foam behind the surfer. In a tube, the foam is as close as the picture of the
     * tube asks.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The column, in pixels.
     */
    public double getEdge(double alpha)
    {
        return switch (ridden)
        {
            case FACE -> FrontTuning.SURFER
                         - Values.lerp(toPixels(behind.get(alpha)),
                                       FrontTuning.TUBE_PLACE * wall.get(alpha),
                                       getTube(alpha));
            case FOAM -> FrontTuning.FOAM_WHOLE;
            case SWELL -> -FrontTuning.FOAM_WHOLE;
        };
    }

    /**
     * Check if the ride is in the foam.
     * 
     * @return <code>true</code> if the picture shows nothing of the wave but its foam.
     */
    public boolean isInFoam()
    {
        return ridden == RideKind.FOAM;
    }

    /**
     * Check if the ride is on the face of a wave that breaks, with its lip and its foam.
     * 
     * @return <code>true</code> if so, <code>false</code> in the foam and on a swell.
     */
    boolean isOnFace()
    {
        return ridden == RideKind.FACE;
    }

    /**
     * Get what is ridden.
     * 
     * @return The kind.
     */
    RideKind getRidden()
    {
        return ridden;
    }

    /**
     * Get the time of the lumps of the foam, or of the hollows of a swell.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The time, in seconds.
     */
    double getRoll(double alpha)
    {
        return roll.get(alpha);
    }

    /**
     * Get the column of the edge of the foam ahead of the surfer.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The column, in pixels, out of the picture without any.
     */
    double getEdgeAhead(double alpha)
    {
        // the foam of a ride in it is all on the same side, and a swell has none
        return isOnFace() ? FrontTuning.SURFER + toPixels(ahead.get(alpha)) : 2.0 * FrontTuning.FOAM_WHOLE;
    }

    /**
     * Get how much of a section already broken ahead of the surfer is there, so that it never raises the face at once.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The part, from 0 without any to 1.
     */
    double getPresence(double alpha)
    {
        return Curve.smooth((FrontTuning.FOAM_AWAY - ahead.get(alpha)) / FrontTuning.FOAM_COMES);
    }

    /**
     * Get the way from the surfer to the foam in the picture: the true one close to it, shorter and shorter far away.
     * 
     * @param away The way, in meters, negative with the surfer in the foam.
     * @return The way, in pixels.
     */
    public static double toPixels(double away)
    {
        final double pixels = away * FrontTuning.METER;
        return pixels / (1.0 + Math.abs(pixels) / FrontTuning.FOAM_CLOSER);
    }

    /**
     * Get how much a section ahead is about to close.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The part, from 0 to 1.
     */
    double getClosing(double alpha)
    {
        return closing.get(alpha);
    }

    /**
     * Get the height of the face, where it is the highest.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The height, in pixels.
     */
    double getWall(double alpha)
    {
        return wall.get(alpha);
    }

    /**
     * Get how much the tube is open.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The part, from 0 without any tube to 1.
     */
    double getTube(double alpha)
    {
        return Curve.smooth(tube.get(alpha));
    }

    /**
     * Get the kind of the face.
     * 
     * @return The kind.
     */
    public FrontKind getKind()
    {
        return kind;
    }

    /**
     * Get the kind of the face before the present one.
     * 
     * @return The kind.
     */
    FrontKind getLastKind()
    {
        return lastKind;
    }

    /**
     * Get the part shown of the present kind over the one before.
     * 
     * @param alpha The part of the last step, from 0 to 1.
     * @return The part, from 0 to 1.
     */
    public double getTurned(double alpha)
    {
        return turned.get(alpha);
    }
}
