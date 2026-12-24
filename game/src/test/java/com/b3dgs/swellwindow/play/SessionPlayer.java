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
package com.b3dgs.swellwindow.play;

import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.SurferSea;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * A simulated player in the first session of a new game, over the rules of the game without its drawing: it goes to the
 * lineup, waits for a wave at the mark, paddles for it, rides it and starts again. It rests when it is tired. Its
 * presses are right as often as it is good.
 */
final class SessionPlayer
{
    /** Way to the mark under which it waits, in meters. */
    private static final double NEAR = 2.0;
    /** Way to the mark from which it goes to it again, in meters. */
    private static final double AWAY = 5.0;
    /** Steps from a press of the paddle to the next one. */
    private static final int PRESS = 12;
    /** Part of the endurance under which it rests beyond the break. */
    private static final double TIRED = 0.35;
    /** Part of the endurance from which it stops to rest, when its mark allows it. */
    private static final double RESTED = 0.7;
    /** Place of a gauge that is never reached: no press. */
    private static final double NEVER = 9.0;
    /** Press for a wave too strong, before its best moment. */
    private static final double EARLY = 0.6;
    /** Time from a line on the face to the next one, in seconds. */
    private static final double LINE_SECONDS = 2.5;

    /** The waves. */
    private final SlotWaves waves;
    /** The beach. */
    private final Beach beach;
    /** The surfer. */
    private final Surfer surfer;
    /** The place to wait. */
    private final LineupSpot spot = new LineupSpot();
    /** The errors. */
    private final RandomSource random;
    /** Part of the presses that are right. */
    private final double skill;
    /** The last gauge seen. */
    private TimedAction seen;
    /** Where it presses in this gauge. */
    private double aim = NEVER;
    /** The steps played. */
    private int steps;
    /** The time in the water, in seconds. */
    private double water;
    /** The times it got beyond the break. */
    private int outs;
    /** If it is inside of the break. */
    private boolean inside = true;
    /** If it goes to the mark. */
    private boolean going;
    /** If it rests. */
    private boolean resting;

    /**
     * Create a player on the sand, with the character and the gear of a new game.
     * 
     * @param day The day.
     * @param slot The slot.
     * @param difficulty The difficulty.
     * @param skill The part of its presses that are right, from 0 to 1.
     */
    SessionPlayer(int day, Slot slot, Difficulty difficulty, double skill)
    {
        this(create(day, slot, difficulty), skill, 3L);
    }

    /**
     * Create a player on the sand.
     * 
     * @param session The session to play.
     * @param skill The part of its presses that are right, from 0 to 1.
     * @param seed The seed of its errors.
     */
    SessionPlayer(CareerSession session, double skill, long seed)
    {
        super();
        this.skill = skill;
        random = new RandomSource(seed);
        final Weather weather = session.createWeather();
        beach = new Sandbanks(weather,
                              session.seed(),
                              Tuning.BEACH_UNITS,
                              Tuning.BEACH_FACE_SLOPE).at(session.day());
        waves = SlotWaves.of(session.seed(), weather, beach.getLength());
        waves.enter(beach, session.day(), session.slot());
        surfer = session.createSurfer(beach, Shore.at(waves.getDate(), waves.getBreakingHeight()).level());
    }

    /**
     * Create the session of a new game.
     * 
     * @param day The day.
     * @param slot The slot.
     * @param difficulty The difficulty.
     * @return The session, with a new equipment.
     */
    private static CareerSession create(int day, Slot slot, Difficulty difficulty)
    {
        final double temperature = new Weather(Tuning.CAREER_SEED).at(day, slot).water();
        return CareerSession.of(Tuning.CAREER_SEED,
                                day,
                                slot,
                                Gear.initial(temperature).getSet(),
                                Character.initial(),
                                temperature)
                            .with(difficulty);
    }

    /**
     * Play until a time in the water, or until the player is exhausted or its board breaks.
     * 
     * @param seconds The time in the water, in seconds.
     */
    void play(double seconds)
    {
        while (water < seconds && !surfer.getEnergy().isExhausted() && !surfer.getGear().isBroken())
        {
            waves.advance(PlayRobot.STEP);
            waves.follow();
            step(choose());
        }
    }

    /**
     * Play a step.
     * 
     * @param input What the player does.
     */
    private void step(RideInput input)
    {
        steps++;
        surfer.update(PlayRobot.STEP,
                      new PaddleInput(input.moveX(),
                                      input.moveY(),
                                      input.act(),
                                      input.paddle(),
                                      waves.getBroken(),
                                      waves.getPlayed(),
                                      surfer.getGear().getEffect().dive()),
                      new SurferSea(beach, waves.getDate(), waves.getConditions()));
        spot.update(PlayRobot.STEP, waves, surfer);
        if (surfer.getState().isInWater())
        {
            water += PlayRobot.STEP;
        }
        if (spot.isOutside())
        {
            outs += inside ? 1 : 0;
            inside = false;
        }
        else if (surfer.getState().isAfloat() && waves.getBreakLine(surfer.getX()) - surfer.getY() > Tuning.VIEW_SCALE)
        {
            inside = true;
        }
    }

    /**
     * Choose what to do.
     * 
     * @return The moves and the presses.
     */
    private RideInput choose()
    {
        final SurferRides rides = surfer.getRides();
        final boolean act = isTime();
        final Optional<Ride> ride = rides.getRide();
        final RideInput input;
        if (ride.isPresent())
        {
            input = steer(ride.get(), act);
        }
        else if (!surfer.getGear().hasBoard())
        {
            // it swims in to its board
            input = new RideInput(0.0, -1.0, act, false);
        }
        else if (rides.getTakeOff().isPresent() || !isTired() && spot.isCalled())
        {
            input = new RideInput(0.0, -1.0, act, steps % PRESS == 0);
        }
        else if (resting)
        {
            input = new RideInput(0.0, 0.0, act, false);
        }
        else
        {
            input = go(act);
        }
        return input;
    }

    /**
     * Go to the mark, or toward the ocean without one.
     * 
     * @param act If a press is due.
     * @return The moves and the presses.
     */
    private RideInput go(boolean act)
    {
        final double along = spot.getX() - surfer.getX();
        final double out = spot.getY() - surfer.getY();
        final double way = StrictMath.hypot(along, out);
        going = way > (going ? NEAR : AWAY);
        final RideInput input;
        if (spot.getReading().isEmpty())
        {
            input = new RideInput(0.0, spot.isOutside() ? 0.0 : 1.0, act, false);
        }
        else if (going)
        {
            input = new RideInput(along / way, out / way, act, false);
        }
        else
        {
            input = new RideInput(0.0, 0.0, act, false);
        }
        return input;
    }

    /**
     * Follow a line up and down on the face, ahead of the foam.
     * 
     * @param ride The ride.
     * @param act If a press is due.
     * @return The moves and the presses.
     */
    private static RideInput steer(Ride ride, boolean act)
    {
        final double way = ride.getSide() == PeelSide.LEFT ? 1.0 : -1.0;
        final double line = (int) (ride.getTime() / LINE_SECONDS) % 2 == 0 ? 0.2 : 0.8;
        return new RideInput(ride.getBreakIn() < 1.0 ? way : 0.0,
                             Curve.clamp(4.0 * (line - ride.getHeight()), -1.0, 1.0),
                             act,
                             false);
    }

    /**
     * See if the player has to rest, beyond the break only.
     * 
     * @return <code>true</code> if it rests.
     */
    private boolean isTired()
    {
        final EnergyTank endurance = surfer.getEnergy().getEndurance();
        final double level = endurance.getLevel() / endurance.getSize();
        final double most = 0.95 * endurance.getMark() / endurance.getSize();
        resting = spot.isOutside() && (resting ? level < Math.min(RESTED, most) : level < TIRED);
        return resting;
    }

    /**
     * See if a press is due in the gauge that runs, decided when it starts.
     * 
     * @return <code>true</code> to press.
     */
    private boolean isTime()
    {
        final SurferRides rides = surfer.getRides();
        final TimedAction gauge = rides.getTakeOff()
                                       .flatMap(TakeOff::getGauge)
                                       .or(() -> rides.getRide().flatMap(Ride::getGauge))
                                       .or(surfer::getGauge)
                                       .filter(action -> action.getState() == TimedState.RUNNING)
                                       .orElse(null);
        if (gauge != null && !gauge.equals(seen))
        {
            seen = gauge;
            final boolean right = random.nextDouble() < skill;
            final double best = surfer.isWaveTooStrong() ? EARLY : gauge.getBest();
            aim = right ? best : NEVER;
        }
        return gauge != null && gauge.getCursor() >= aim;
    }

    /**
     * Get the surfer.
     * 
     * @return The surfer.
     */
    Surfer getSurfer()
    {
        return surfer;
    }

    /**
     * Get the time in the water.
     * 
     * @return The time, in seconds.
     */
    double getWater()
    {
        return water;
    }

    /**
     * Get the times the player got beyond the break.
     * 
     * @return The number of times.
     */
    int getOuts()
    {
        return outs;
    }
}
