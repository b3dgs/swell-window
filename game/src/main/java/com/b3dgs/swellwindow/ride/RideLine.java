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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * The line of a surfer in the frame of its wave: the place along the crest, the height on the face, the speed, and the
 * part of the speed that goes along the crest, with the peel, or back toward the foam in a turn only. The wave gives
 * its speed to the surfer, the most in the pocket and from the middle of the face up; going down the face gives some
 * more, going up takes it back. The pocket holds the surfer just ahead of the foam: only as much of its speed goes
 * along the crest as it takes to stay there. The pumping alone gives more, and lets it run ahead.
 */
final class RideLine implements RidePace
{
    /** The lowest speed the fall down the face is counted with, in meters per second. */
    private static final double SPEED_LOWEST = 3.0;
    /** Steps in which the way of a manoeuvre is looked at before it. */
    private static final int LOOKS = 28;
    /** Part of the way back of a manoeuvre from a try to the next one, narrower. */
    private static final double NARROWER = 0.05;
    /** The move back toward the foam from which the surfer is seen to slow down. */
    private static final double SLOW_MOVE = -0.3;

    /** The wave. */
    private final RideWave wave;
    /** The surfer. */
    private final Rider rider;
    /** The way of the peel: 1 toward the positive {@code x}, -1 toward the negative one. */
    private final double way;
    /** The pumping. */
    private final RidePump pump;
    /** The place alongshore, in meters. */
    private double x;
    /** The height on the face, from 0 at the bottom to 1 at the lip. */
    private double height;
    /** The speed, in meters per second. */
    private double speed;
    /** The part of the speed that goes along the crest, positive with the peel. */
    private double heading = RideTuning.RIDE_TRIM;
    /** The change of the height in the last step, per second. */
    private double climb;
    /** The speed to a side in the foam or on a swell, in meters per second, positive toward the positive {@code x}. */
    private double side;
    /** The line of the manoeuvre. */
    private final ManoeuvreLine turn = new ManoeuvreLine();
    /** The change of the part of the speed along the crest, per second. */
    private double veer;
    /** The speed still to come from the pushes, or to lose, in meters per second. */
    private double pushed;
    /** The speed at the start of the manoeuvre, in meters per second. */
    private double startSpeed;
    /** The speed the manoeuvre gathers, in meters per second. */
    private double drive;
    /** How strong the manoeuvre is, from 0 without any burst to 1 with all it costs. */
    private double strength = 1.0;
    /** The burst the pumping took since it was taken, in points. */
    private double burst;
    /** If the surfer slows down for the foam. */
    private boolean slowing;

    /**
     * Start the line of a take-off.
     * 
     * @param wave The wave.
     * @param rider The surfer.
     * @param x The place alongshore, in meters.
     * @param way The way of the peel, 1 or -1.
     * @param quality The quality of the take-off, from 0 to 1.
     */
    RideLine(RideWave wave, Rider rider, double x, double way, double quality)
    {
        this.wave = wave;
        this.rider = rider;
        this.x = x;
        this.way = way;
        height = Ride.isFoam(wave, x) ? RideTuning.FOAM_LOW
                                      : Values.lerp(RideTuning.RIDE_START_LOW, RideTuning.RIDE_START_HIGH, quality);
        speed = getHeldSpeed() * Values.lerp(RideTuning.RIDE_START_POOR, RideTuning.RIDE_START_BEST, quality);
        pump = new RidePump(height);
    }

    /**
     * Steer for a step. The surfer stays in the pocket, or goes back to it. A move with the peel changes nothing of it:
     * it gives no speed. One back toward the foam slows the surfer down and never takes it backward. A move up or down
     * goes on the face, and quick ones, one after the other, give speed.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     */
    void steer(double stepSeconds, RideInput input)
    {
        final double along = input.moveX() * way;
        slowing = along <= SLOW_MOVE;
        turn(stepSeconds, getHeading(along));

        final double before = height;
        climb(stepSeconds, input.moveY());
        final double fall = WaveMath.GRAVITY * wave.getHeight() * (before - height) / Math.max(SPEED_LOWEST, speed);
        final double middle = Math.min(1.0, 2.0 * height);
        final double given = getHeldSpeed()
                             * wave.getFace(x).steepness()
                             * Values.lerp(RideTuning.RIDE_SPEED_BOTTOM, 1.0, middle);
        setSpeed(speed + fall + (given - speed) * Math.min(1.0, stepSeconds / RideTuning.RIDE_SPEED_SECONDS));
        push(pump.update(stepSeconds, height, input.aid().getWindow()), input.burst());
        final double part = pushed * Math.min(1.0, stepSeconds / RideTuning.RIDE_PUSH_SECONDS);
        pushed -= part;
        setSpeed(speed + part);
        x += getAlong() * stepSeconds;
    }

    /**
     * Go up or down the face for a step: the board takes the speed of the move in some time, and slows down before the
     * bottom and the lip.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param move The move, from -1 down to 1 up.
     */
    private void climb(double stepSeconds, double move)
    {
        final double most = RideTuning.RIDE_CLIMB * rider.getTurn();
        final double hard = most / rider.getEase();
        final double asked = Curve.clamp(most * move - rider.getSlip(),
                                         -getStopping(hard, height),
                                         getStopping(hard, 1.0 - height));
        final double before = height;
        climb = Values.approach(climb, asked, hard * stepSeconds);
        height = Curve.clamp(before + climb * stepSeconds, 0.0, 1.0);
        climb = (height - before) / stepSeconds;
    }

    /**
     * Get the fastest speed that still stops in some way.
     * 
     * @param hard How fast the speed changes, per second.
     * @param way The way left.
     * @return The speed, per second.
     */
    private static double getStopping(double hard, double way)
    {
        return Math.sqrt(2.0 * hard * Math.max(0.0, way));
    }

    /**
     * Get the part of the speed that goes along the crest for a move.
     * 
     * @param along The move asked along the crest, from -1 back toward the foam to 1 with the peel.
     * @return The part, from 0 to 1.
     */
    private double getHeading(double along)
    {
        final double peel = getPeel();
        final double late = (LineTuning.POCKET_SECONDS - getLead()) / LineTuning.POCKET_BACK;
        final double held = getPart(peel * Math.max(LineTuning.POCKET_WAIT, 1.0 + late));
        final double free = Values.lerp(held, 1.0, pump.getRun());
        // slowed down it never goes faster than the foam, so that the foam comes
        final double braked = (1.0 - LineTuning.BRAKE) * Math.min(free, getPart(peel));
        return Values.lerp(free, braked, Math.max(0.0, -along));
    }

    /**
     * Get the part of the speed that goes at some speed along the crest.
     * 
     * @param along The speed along the crest, in meters per second.
     * @return The part, from 0 to 1 for one the surfer does not have.
     */
    private double getPart(double along)
    {
        return along < speed ? along / speed : 1.0;
    }

    /**
     * Get how fast the wave breaks along the crest beside the surfer.
     * 
     * @return The speed of the foam, in meters per second, {@link LineTuning#POCKET_FASTEST} at most.
     */
    private double getPeel()
    {
        final double later = wave.getBreakIn(getX(LineTuning.POCKET_LOOK)) - wave.getBreakIn(x);
        return LineTuning.POCKET_LOOK / Math.max(LineTuning.POCKET_LOOK / LineTuning.POCKET_FASTEST, later);
    }

    /**
     * Get how far ahead of the foam the surfer is, once the faster sections to come are passed.
     * 
     * @return The time left before the wave breaks on it, in seconds, here or ahead where it goes with the speed it
     *         holds.
     */
    private double getLead()
    {
        final double held = getHeldSpeed();
        double lead = wave.getBreakIn(x);
        for (double ahead = LineTuning.POCKET_LOOK; ahead <= LineTuning.POCKET_AHEAD; ahead += LineTuning.POCKET_LOOK)
        {
            lead = Math.min(lead, wave.getBreakIn(getX(ahead)) - ahead / held);
        }
        return lead;
    }

    /**
     * Take the push of a stroke of the pumping: some speed, and a run ahead of the pocket. Without the burst it costs
     * it is weaker.
     * 
     * @param stroke The push, from 0 to 1, 0 without any.
     * @param ready The burst left, in points.
     */
    private void push(double stroke, double ready)
    {
        if (stroke > 0.0)
        {
            final double cost = LineTuning.PUMP_BURST * stroke;
            final double spent = Math.min(cost, ready);
            burst += spent;
            final double push = stroke * Values.lerp(LineTuning.PUMP_WEAK, 1.0, spent / cost);
            pump.add(push);
            final double held = getHeldSpeed();
            final double room = Math.max(0.0, LineTuning.PUMP_MOST * held - speed);
            pushed = Math.min(pushed + LineTuning.PUMP_PUSH * held * push, room);
        }
    }

    /**
     * Take the burst the pumping cost since the last call.
     * 
     * @return The energy in the real difficulty, in points.
     */
    double takeBurst()
    {
        final double spent = burst;
        burst = 0.0;
        return spent;
    }

    @Override
    public int getPushes()
    {
        return pump.getPushes();
    }

    @Override
    public double getRun()
    {
        return pump.getRun();
    }

    @Override
    public boolean isSlowing()
    {
        return slowing;
    }

    /**
     * Go on for a step in the foam: straight to the shore with it, and to a side as asked, without leaving it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moveX The move asked alongshore, from -1 to 1, positive toward the positive {@code x}.
     */
    void drift(double stepSeconds, double moveX)
    {
        final double reach = RideTuning.FOAM_SIDE * rider.getSide();
        final double change = reach * stepSeconds / RideTuning.FOAM_SIDE_SECONDS;
        side += Curve.clamp(moveX * reach - side, -change, change);
        final double next = x + side * stepSeconds;
        if (wave.isFoam(next) || !wave.isFoam(x))
        {
            x = next;
        }
        else
        {
            side = 0.0;
        }
        climb = 0.0;
        height = RideTuning.FOAM_LOW;
        setSpeed(wave.getSpeed(x));
    }

    /**
     * Start on a swell that does not break.
     * 
     * @param push The push of the swell, from 0 to 1.
     */
    void sit(double push)
    {
        height = getHeight(push);
        speed = wave.getSpeed(x);
    }

    /**
     * Get the height on a swell.
     * 
     * @param push The push of the swell, from 0 to 1.
     * @return The height, from 0 at its foot to 1 at its crest.
     */
    private static double getHeight(double push)
    {
        return Values.lerp(SwellTuning.SWELL_HIGH, SwellTuning.SWELL_LOW, Curve.smooth(2.0 * push));
    }

    /**
     * Go on for a step on a swell that does not break: with it, and to a side as asked. The board goes up to its crest
     * as the swell leaves it behind.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moveX The move alongshore, from -1 to 1.
     * @param push The push of the swell, from 0 to 1.
     */
    void glide(double stepSeconds, double moveX, double push)
    {
        final double reach = getMostSide();
        final double change = reach * stepSeconds / SwellTuning.SWELL_SIDE_SECONDS;
        side += Curve.clamp(moveX * reach - side, -change, change);
        x += side * stepSeconds;
        final double before = height;
        height = getHeight(push);
        climb = (height - before) / stepSeconds;
        setSpeed(wave.getSpeed(x));
    }

    /**
     * Get the largest speed to a side on a swell.
     * 
     * @return The speed, in meters per second.
     */
    private double getMostSide()
    {
        return SwellTuning.SWELL_SIDE * rider.getSide();
    }

    /**
     * Get the part of the largest speed to a side on a swell.
     * 
     * @return The part, from -1 to 1.
     */
    double getSidePart()
    {
        return side / getMostSide();
    }

    /**
     * Get the speed to a side in the foam or on a swell.
     * 
     * @return The speed, in meters per second, positive toward the positive {@code x}, 0 on a face.
     */
    double getSide()
    {
        return side;
    }

    /**
     * Start a manoeuvre: it turns back as far as the board does and the foam leaves room to, never into it. A surfer
     * short of burst turns narrower and gathers less speed.
     * 
     * @param manoeuvre The manoeuvre.
     * @param quality The quality of its press, from 0 to 1.
     * @param part The part of its burst the surfer has, from 0 to 1.
     * @return The time it lasts, in seconds.
     */
    double start(Manoeuvre manoeuvre, double quality, double part)
    {
        strength = part;
        final ManoeuvreLine.Start from = new ManoeuvreLine.Start(height, climb, heading);
        startSpeed = speed;
        pushed = 0.0;
        veer = 0.0;
        drive = Values.lerp(speed, Math.max(speed, manoeuvre.getDrive() * getHeldSpeed()), getWeak());
        final double face = rider.getWidth(manoeuvre) * getWeak();
        double width = face;
        turn.start(manoeuvre, from, face, width, rider.getQuick());
        while (width > 0.0 && !isRoom(manoeuvre, quality))
        {
            width = Math.max(0.0, width - NARROWER);
            turn.start(manoeuvre, from, face, width, rider.getQuick());
        }
        return turn.getSeconds();
    }

    /**
     * Get what the burst leaves of a manoeuvre.
     * 
     * @return The part of its width and of the speed it gathers, 1 with all the burst it costs.
     */
    private double getWeak()
    {
        return Values.lerp(RideTuning.MANOEUVRE_WEAK, 1.0, strength);
    }

    /**
     * Check if the foam leaves room for the manoeuvre as wide as it is.
     * 
     * @param manoeuvre The manoeuvre.
     * @param quality The quality of its press, from 0 to 1.
     * @return <code>true</code> if the wave breaks behind the surfer all along, and some time after its end.
     */
    private boolean isRoom(Manoeuvre manoeuvre, double quality)
    {
        final double step = turn.getSeconds() / LOOKS;
        double place = x;
        double left = RideTuning.MANOEUVRE_CLOSE;
        int look = 0;
        while (look < LOOKS && left >= RideTuning.MANOEUVRE_CLOSE)
        {
            look++;
            final double time = look * step;
            place += way * turn.getHeading(time) * getSpeed(manoeuvre, turn.getPart(time), quality) * step;
            left = wave.getBreakIn(place) - look * step;
        }
        return look == LOOKS && left >= RideTuning.MANOEUVRE_LEFT;
    }

    /**
     * Get the speed during the manoeuvre: the turn gathers some, then leaves what its press is worth.
     * 
     * @param manoeuvre The manoeuvre.
     * @param part The part of it done, from 0 to 1.
     * @param quality The quality of its press, from 0 to 1.
     * @return The speed, in meters per second.
     */
    private double getSpeed(Manoeuvre manoeuvre, double part, double quality)
    {
        return Values.lerp(startSpeed, drive, Curve.smooth(part / RideTuning.MANOEUVRE_DRIVE_PART))
               * Values.lerp(1.0,
                             manoeuvre.getSpeed(quality) * Values.lerp(RideTuning.MANOEUVRE_WEAK_SPEED, 1.0, strength),
                             part);
    }

    /**
     * Follow a manoeuvre for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param manoeuvre The manoeuvre.
     * @param time The time since its start, in seconds.
     * @param quality The quality of its press, from 0 to 1.
     */
    void follow(double stepSeconds, Manoeuvre manoeuvre, double time, double quality)
    {
        heading = turn.getHeading(time);
        final double before = height;
        height = turn.getHeight(time);
        climb = (height - before) / stepSeconds;
        setSpeed(getSpeed(manoeuvre, turn.getPart(time), quality));
        x += getAlong() * stepSeconds;
        pump.reset(height);
        slowing = false;
    }

    /**
     * Get the part done of the manoeuvre, by the places of its line.
     * 
     * @param time The time since its start, in seconds.
     * @return The part, from 0 to 1.
     */
    double getDone(double time)
    {
        return turn.getPart(time);
    }

    /**
     * Lose some speed, in a short time.
     * 
     * @param factor The part left.
     */
    void slow(double factor)
    {
        pushed = (factor - 1.0) * speed;
    }

    /**
     * Go no faster than something ahead on the wave.
     * 
     * @param along The largest speed along the wave, in meters per second.
     */
    void hold(double along)
    {
        if (heading > 0.0 && heading * speed > along)
        {
            setSpeed(Math.max(0.0, along) / heading);
        }
    }

    /**
     * Turn toward a part of the speed along the crest: the turn starts and ends softly.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param target The part.
     */
    private void turn(double stepSeconds, double target)
    {
        final double most = RideTuning.RIDE_TURN * rider.getTurn();
        final double hard = most / rider.getEase();
        final double left = target - heading;
        final double asked = Math.min(most, Math.min(getStopping(hard, Math.abs(left)), Math.abs(left) / stepSeconds));
        veer = Values.approach(veer, Math.copySign(asked, left), hard * stepSeconds);
        heading = Curve.clamp(heading + veer * stepSeconds, 0.0, 1.0);
    }

    /**
     * Set the speed.
     * 
     * @param newSpeed The speed, in meters per second, brought back to its range.
     */
    private void setSpeed(double newSpeed)
    {
        speed = Curve.clamp(newSpeed, 0.0, RideTuning.RIDE_SPEED_MAX);
    }

    /**
     * Get the steepness under which the face does not carry the surfer.
     * 
     * @return The steepness, from 0 to 1.
     */
    double getFlat()
    {
        return rider.getFlat();
    }

    /**
     * Get the speed the surfer holds in the pocket.
     * 
     * @return The speed, in meters per second.
     */
    double getHeldSpeed()
    {
        return rider.getHeldSpeed(wave.getHeight(), wave.getWind().quality());
    }

    /**
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return x;
    }

    /**
     * Get the place alongshore at some way ahead along the crest.
     * 
     * @param ahead The way, in meters, negative toward the foam.
     * @return The place, in meters.
     */
    double getX(double ahead)
    {
        return x + way * ahead;
    }

    /**
     * Get the way of the peel.
     * 
     * @return 1 toward the positive {@code x}, -1 toward the negative one.
     */
    double getWay()
    {
        return way;
    }

    /**
     * Get the distance from the shoreline.
     * 
     * @return The distance, in meters: the crest at the lip, before it lower on the face.
     */
    double getY()
    {
        return wave.getFront(x) - (1.0 - height) * wave.getFaceLength();
    }

    /**
     * Get the height on the face.
     * 
     * @return The height, from 0 at the bottom to 1 at the lip, over 1 in the air.
     */
    double getHeight()
    {
        return height;
    }

    /**
     * Get the change of the height on the face in the last step.
     * 
     * @return The change, per second, positive up.
     */
    double getClimb()
    {
        return climb;
    }

    /**
     * Get the speed given by the wave.
     * 
     * @return The speed, in meters per second.
     */
    double getSpeed()
    {
        return speed;
    }

    /**
     * Get the part of the speed that goes along the crest.
     * 
     * @return The part, from -1 back toward the foam, under 0 in a turn only, to 1 with the peel.
     */
    double getHeading()
    {
        return heading;
    }

    /**
     * Get the speed alongshore.
     * 
     * @return The speed, in meters per second, positive toward the positive {@code x}.
     */
    double getAlong()
    {
        return way * heading * speed;
    }
}
