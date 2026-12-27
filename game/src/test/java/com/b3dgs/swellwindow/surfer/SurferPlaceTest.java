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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.paddle.RideFoam;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.Rider;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;
import com.b3dgs.swellwindow.solid.SolidTuning;
import com.b3dgs.swellwindow.solid.Solids;

/**
 * Test {@link SurferPlace}: the unbroken waves that lift the player and bring it back, and the things that stop it.
 */
final class SurferPlaceTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = RideSea.STEP;
    /** Farthest a wave moves a board on each side of its place, in meters. */
    private static final double FARTHEST = 1.6;
    /** The board of the surfer. */
    private static final Board BOARD = Board.SHORTBOARD;

    /** The sea. */
    private final RideSea sea = RideSea.open(PeelSide.LEFT);
    /** The waves met. */
    private final PaddleWaves waves = new RideFoam(sea.getField(), RideSea.GLASSY);
    /** The depth of the water, in meters. */
    private double depth = 3.0;
    /** The surfer. */
    private Surfer surfer;

    /**
     * Get the best take-off to come, in another sea that is the same.
     * 
     * @return The take-off, before its start.
     */
    private TakeOff find()
    {
        final RideSea later = RideSea.open(PeelSide.LEFT);
        later.advance(sea.getField().getPlayed() + 5.0);
        return later.paddle(new Rider(Tuning.CAREER_LEVEL, BOARD, 0.0), 0.0, 0.0);
    }

    /**
     * Put the surfer somewhere from where the waves break.
     * 
     * @param out The way toward the ocean, in meters.
     */
    private void put(double out)
    {
        final TakeOff place = find();
        surfer = new Surfer(place.getX() + 400.0,
                            place.getX(),
                            place.getY() + out,
                            new Energy(),
                            BOARD,
                            new Comfort());
    }

    /**
     * Go on for a step.
     * 
     * @param moveY The move asked toward the ocean.
     * @param act If the timed press goes down.
     * @param paddle If the repeated press goes down.
     */
    private void step(double moveY, boolean act, boolean paddle)
    {
        sea.advance(STEP);
        surfer.update(STEP,
                      new PaddleInput(0.0, moveY, act, paddle, waves, sea.getField().getPlayed(), 1.0),
                      new Water());
    }

    /**
     * Test that who waits outside is lifted by each wave and let down behind it, moved out before the crest and in
     * after it, and is where it was once they have passed.
     */
    @Test
    void testWait()
    {
        put(60.0);
        final double start = surfer.getY();
        double high = 0.0;
        double low = 0.0;
        double out = 0.0;
        double in = 0.0;
        int rests = 0;
        for (int step = 0; step < 90 * Game.RATE; step++)
        {
            step(0.0, false, false);
            final SurferPlace place = surfer.getPlace();
            high = Math.max(high, place.getLift());
            low = Math.min(low, place.getLift());
            out = Math.max(out, place.getSway());
            in = Math.min(in, place.getSway());
            // the spot held is the same for the rules
            assertEquals(start, surfer.getY());
            rests += place.getSway() == 0.0 && place.getLift() == 0.0 ? 1 : 0;
        }
        assertTrue(high > 0.5 && low < -0.2, high + " " + low);
        assertTrue(out > 0.4 && out <= FARTHEST && in < -0.4 && in >= -FARTHEST,
                   out + " " + in);
        assertTrue(rests > 0, "never at rest");
    }

    /**
     * Test that the waves paddled over cost no way.
     */
    @Test
    void testPaddle()
    {
        put(60.0);
        final double start = surfer.getY();
        final double seconds = 40.0;
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            step(1.0, false, false);
        }
        final double way = surfer.getY() - start;
        surfer = new Surfer(surfer.getX() + 400.0, surfer.getX(), start, new Energy(), BOARD, new Comfort());
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            surfer.update(STEP,
                          new PaddleInput(0.0, 1.0, false, false, PaddleWaves.NONE, step * STEP, 1.0),
                          new Water());
        }
        assertEquals(surfer.getY() - start, way, 1.0);
    }

    /**
     * Test that the waves do nothing to who is on its feet.
     */
    @Test
    void testOnFeet()
    {
        put(60.0);
        depth = 0.1;
        final double start = surfer.getY();
        for (int step = 0; step < 30 * Game.RATE; step++)
        {
            step(0.0, false, false);
            assertEquals(0.0, surfer.getPlace().getLift());
        }
        assertEquals(start, surfer.getY());
    }

    /**
     * Test that rocks stop who paddles, that a player never starts in them, and that a ride led into them ends without
     * a fall.
     */
    @Test
    void testRocks()
    {
        final TakeOff best = find();
        final double wave = best.getWave().getBreaker().getWave().played();
        final double x = best.getX();
        final double y = best.getY();
        final double edge = y - 40.0;
        final Solid rocks = Solid.box(SolidKind.THING, x, edge - 5.0, new Solid.Size(200.0, 5.0, 1.0));
        final Solids solids = new Solids(List.of(rocks), new double[0]);
        surfer = new Surfer(x + 400.0, x, edge - 2.0, new Energy(), BOARD, new Comfort());
        surfer.getPlace().enter(solids, x, edge - 2.0);
        step(0.0, false, false);
        assertTrue(rocks.getGap(surfer.getX(), surfer.getY()) >= SolidTuning.SURFER - 0.01);

        surfer = new Surfer(x + 400.0, x, y, new Energy(), BOARD, new Comfort());
        surfer.getPlace().enter(solids, x, y);
        assertEquals(y, surfer.getY());
        final Rider rider = new Rider(Tuning.CAREER_LEVEL, BOARD, 0.0);
        while (surfer.getState() != SurferState.FLOATING)
        {
            step(0.0, false, false);
        }
        while (waves.lineup(x, y)
                    .filter(near -> near.wave().getBreaker().getWave().played() == wave)
                    .filter(near -> near.getStartIn(rider) <= STEP)
                    .isEmpty())
        {
            step(0.0, false, false);
        }
        step(-1.0, false, true);
        assertSame(SurferState.CHASING, surfer.getState());
        for (int count = 1; surfer.getState() == SurferState.CHASING; count++)
        {
            final boolean now = surfer.getRides()
                                       .getTakeOff()
                                       .flatMap(TakeOff::getGauge)
                                       .filter(gauge -> gauge.getLeft() <= STEP)
                                       .isPresent();
            step(-1.0, now, count % 12 == 0);
        }
        assertSame(SurferState.RIDING, surfer.getState());
        while (surfer.getState() == SurferState.RIDING)
        {
            step(-1.0, false, false);
            assertTrue(rocks.getGap(surfer.getX(), surfer.getY()) >= SolidTuning.SURFER - 0.01);
        }
        assertEquals(edge + SolidTuning.SURFER, surfer.getY(), 1.0);
        assertNotEquals(SurferState.TUMBLING, surfer.getState());
        assertFalse(surfer.getPlace().isAtWall());
    }

    /**
     * Water of the same depth everywhere, without any current.
     */
    private final class Water implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return depth;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }
}
