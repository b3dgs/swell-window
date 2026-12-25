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
package com.b3dgs.swellwindow.scene;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.paddle.FoamReading;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;

/**
 * Surfs the scene through the actions, as a player that reads the interface does: it goes out through the broken waves,
 * waits in the mark of the lineup, paddles when it is told to, presses near the best moments, and holds a line ahead of
 * the foam with a manoeuvre when one is offered. Or it waits inside of the break and rides the foam, as a beginner does.
 */
public final class SurfRobot implements AutoCloseable
{
    /** Way to the mark under which the robot waits, in meters. */
    private static final double NEAR = 2.0;
    /** Way to the mark from which it goes to it again, in meters. */
    private static final double AWAY = 5.0;
    /** Steps from a press of the sprint to the next one. */
    private static final int PRESS = 12;
    /** Way inside of the break where the robot waits for the foam first, in meters. */
    private static final double FOAM = 90.0;
    /** Way beyond the break where the robot waits for a swell, in meters. */
    private static final double SWELL = 110.0;
    /** Way it goes nearer to the shore each time a foam is too big there, in meters. */
    private static final double FOAM_NEARER = 0.1;
    /** Time from a line on the face to the next one, in seconds. */
    private static final double LINE_SECONDS = 2.5;

    /** The scene. */
    private final FirstScene scene;
    /** What plays a step of it. */
    private final Driver driver;
    /** The player of the scene, <code>null</code> when something else plays it. */
    private final PaddleRobot robot;
    /** The steps played. */
    private int steps;
    /** Way inside of the break where the robot waits for the foam, in meters. */
    private double inside = FOAM;
    /** If the robot goes to the mark. */
    private boolean going;

    /**
     * Create a surfer on the sand.
     * 
     * @param robot The player of the scene, closed with this.
     */
    public SurfRobot(PaddleRobot robot)
    {
        super();
        this.robot = robot;
        scene = robot.getScene();
        driver = robot::step;
    }

    /**
     * Create a surfer in a scene that something else plays and closes.
     * 
     * @param scene The scene.
     * @param driver What plays a step.
     */
    public SurfRobot(FirstScene scene, Driver driver)
    {
        super();
        robot = null;
        this.scene = scene;
        this.driver = driver;
    }

    /**
     * Get the player.
     * 
     * @return The player.
     */
    private Surfer getSurfer()
    {
        return scene.getSurfer();
    }

    /**
     * Check if a gauge is at its best moment.
     * 
     * @param gauge The gauge.
     * @return <code>true</code> if so.
     */
    private static boolean isBest(Optional<TimedAction> gauge)
    {
        return gauge.filter(action -> action.getState() == TimedState.RUNNING)
                    .filter(action -> action.getLeft() <= PaddleRobot.STEP)
                    .isPresent();
    }

    /**
     * Play a step the best way.
     */
    public void play()
    {
        steps++;
        final SurferRides rides = getSurfer().getRides();
        if (rides.getRide().isPresent())
        {
            ride(rides.getRide().get());
        }
        else if (rides.getTakeOff().isPresent())
        {
            driver.step(0.0, -1.0, isBest(rides.getTakeOff().get().getGauge()), steps % PRESS == 0);
        }
        else
        {
            place();
        }
    }

    /**
     * Play a step of a surfer that rides the foam: it goes out up to some way inside of the break, waits for a foam
     * small enough, nearer to the shore when they are too big, turns to the shore and paddles for it.
     * 
     * @param along The move asked alongshore once on its feet.
     */
    public void playFoam(double along)
    {
        steps++;
        final SurferRides rides = getSurfer().getRides();
        final Optional<FoamReading> foam = scene.getPlayer().getSpot().getFoam();
        final boolean big = foam.filter(FoamReading::isTooBig).isPresent();
        inside += big ? FOAM_NEARER : 0.0;
        if (rides.getRide().isPresent())
        {
            driver.step(along, 0.0, false, false);
        }
        else if (rides.getTakeOff().isPresent())
        {
            driver.step(0.0, -1.0, isBest(rides.getTakeOff().get().getGauge()), steps % PRESS == 0);
        }
        else if (!big && foam.filter(FoamReading::isTime).isPresent())
        {
            driver.step(0.0, -1.0, false, steps % PRESS == 0);
        }
        else
        {
            final double way = scene.getWaves().getBreakLine(getSurfer().getX()) - inside - getSurfer().getY();
            driver.step(0.0,
                        Math.abs(way) < NEAR ? 0.0 : Math.signum(way),
                        PaddleRobot.isBest(getSurfer()),
                        false);
        }
    }

    /**
     * Play for a step to ride a swell before it breaks: go out beyond the lineup, wait for one that carries the board,
     * paddle for it when told to, then ride to its end.
     * 
     * @param along The move alongshore on the swell.
     */
    public void playSwell(double along)
    {
        steps++;
        final SurferRides rides = getSurfer().getRides();
        final boolean turned = getSurfer().isTurnedToShore();
        final double line = scene.getWaves().getBreakLine(getSurfer().getX());
        final boolean away = getSurfer().getY() >= line + SWELL - (turned ? AWAY : 0.0);
        if (rides.getRide().isPresent())
        {
            driver.step(along, 0.0, false, false);
        }
        else if (rides.getTakeOff().isPresent())
        {
            driver.step(0.0, -1.0, isBest(rides.getTakeOff().get().getGauge()), steps % PRESS == 0);
        }
        else if (away && scene.getPlayer().getSpot().isSwellCalled())
        {
            driver.step(0.0, -1.0, false, true);
        }
        else
        {
            // it waits turned to the beach
            final double out = away ? 0.0 : 1.0;
            driver.step(0.0, away && !turned ? -1.0 : out, PaddleRobot.isBest(getSurfer()), false);
        }
    }

    /**
     * Go out, then to the mark of the lineup, and paddle for the wave when it comes.
     */
    private void place()
    {
        final LineupSpot spot = scene.getPlayer().getSpot();
        if (spot.isCalled())
        {
            driver.step(0.0, -1.0, false, steps % PRESS == 0);
        }
        else if (spot.getReading().isPresent())
        {
            final double along = spot.getX() - getSurfer().getX();
            final double out = spot.getY() - getSurfer().getY();
            final double way = Math.hypot(along, out);
            going = way > (going ? NEAR : AWAY);
            driver.step(going ? along / way : 0.0, going ? out / way : 0.0, PaddleRobot.isBest(getSurfer()), false);
        }
        else
        {
            driver.step(0.0, spot.isOutside() ? 0.0 : 1.0, PaddleRobot.isBest(getSurfer()), false);
        }
    }

    /**
     * Hold a line ahead of the foam, going down then up the face, and press the manoeuvres offered.
     * 
     * @param ride The ride.
     */
    private void ride(Ride ride)
    {
        final double way = ride.getSide() == PeelSide.LEFT ? 1.0 : -1.0;
        final double breakIn = ride.getBreakIn();
        double along = 0.0;
        if (breakIn < 1.0)
        {
            along = 1.0;
        }
        else if (breakIn > 3.0)
        {
            along = -0.5;
        }
        final boolean low = (int) (ride.getTime() / LINE_SECONDS) % 2 == 0;
        final double up = (low ? 0.2 : 0.8) - ride.getHeight();
        driver.step(way * along, Curve.clamp(4.0 * up, -1.0, 1.0), isBest(ride.getGauge()), false);
    }

    /**
     * Play until a number of rides are over.
     * 
     * @param count The number of rides.
     * @param seconds The longest time, in seconds.
     */
    public void playRides(int count, double seconds)
    {
        while (getSurfer().getRides().getRecords().size() < count)
        {
            play();
            assertTrue(scene.getTime() < seconds, "no ride");
        }
    }

    /**
     * Get the player of the scene.
     * 
     * @return The player, <code>null</code> when something else plays the scene.
     */
    public PaddleRobot getRobot()
    {
        return robot;
    }

    @Override
    public void close()
    {
        if (robot != null)
        {
            robot.close();
        }
    }

    /**
     * What plays a step of the scene.
     */
    @FunctionalInterface
    public interface Driver
    {
        /**
         * Play a step.
         * 
         * @param along The move asked alongshore.
         * @param out The move asked toward the ocean.
         * @param act If the timed press goes down.
         * @param paddle If the repeated press goes down.
         */
        void step(double along, double out, boolean act, boolean paddle);
    }
}
