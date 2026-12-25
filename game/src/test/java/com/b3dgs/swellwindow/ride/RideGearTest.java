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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.FinSetup;
import com.b3dgs.swellwindow.gear.GearEffect;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Wax;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test what the equipment changes on the waves (REQ-11, REQ-15): the wax, the fins and the state of the board.
 */
final class RideGearTest
{
    /** Water of the equipment, in degrees Celsius. */
    private static final double WATER = 15.0;
    /** A usual equipment. */
    private static final GearSet SET = GearSet.complete(Board.FUNBOARD, Wetsuit.SUIT_4_3, WATER);
    /** Time surfed in each slot, in seconds. */
    private static final double SECONDS = 150.0;
    /** Part of the waves of a year that a surfer may catch more by chance of the days alone. */
    private static final double SAME = 0.03;
    /** Days from a slot surfed to the next. */
    private static final int DAYS = 12;

    /**
     * Surf slots all over a year.
     * 
     * @param set The equipment.
     * @return What was ridden.
     */
    private static Year surf(GearSet set)
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Sandbanks banks = new Sandbanks(weather,
                                              Tuning.VIEW_SEED,
                                              Tuning.BEACH_UNITS,
                                              Tuning.BEACH_FACE_SLOPE);
        final List<RideRecord> rides = new ArrayList<>();
        int paddled = 0;
        for (final int day : RideRobot.days(DAYS))
        {
            final RideRobot robot = new RideRobot(weather,
                                                  banks.at(day),
                                                  day,
                                                  Slot.MORNING,
                                                  Tuning.CAREER_LEVEL,
                                                  GearEffect.of(set, WATER));
            robot.surf(SECONDS);
            paddled += robot.getTakeOffs().size();
            rides.addAll(robot.getRides());
        }
        return new Year(rides.size() / (double) paddled,
                        rides.stream().mapToDouble(RideRecord::length).average().orElse(0.0),
                        rides.stream().mapToInt(ride -> ride.manoeuvres().size()).average().orElse(0.0));
    }

    /**
     * Get the rider of an equipment.
     * 
     * @param set The equipment.
     * @return The rider.
     */
    private static Rider rider(GearSet set)
    {
        return new Rider(Tuning.CAREER_LEVEL, GearEffect.of(set, WATER), 0.0);
    }

    /**
     * Get the usual equipment with another piece.
     * 
     * @param piece The piece.
     * @param state Its state.
     * @return The equipment.
     */
    private static GearSet with(GearPiece piece, double state)
    {
        return SET.with(new GearItem(9, piece, state));
    }

    /**
     * Create a wave.
     * 
     * @param height The height of the swell, in meters.
     * @return The wave.
     */
    private static RideWave wave(double height)
    {
        final RideSea sea = new RideSea(0.9, PeelSide.LEFT, new Swell(height, 11.0, 0.0));
        sea.advance(1.0);
        return new RideWave(sea.getField(), sea.getField().getBreakers().get(0), RideSea.GLASSY);
    }

    /**
     * Test the wax over a year: the take-offs and the manoeuvres fail more without any, and a little with a wrong one.
     */
    @Test
    void testWax()
    {
        final Year right = surf(SET);
        final Year wrong = surf(with(GearPiece.of(Wax.TROPICAL), 1.0));
        final Year none = surf(SET.without(GearKind.WAX));
        final String told = right + " " + wrong + " " + none;
        assertTrue(none.caught() < 0.95 * right.caught(), told);
        assertTrue(none.manoeuvres() < right.manoeuvres(), told);
        assertTrue(none.caught() < wrong.caught() && wrong.caught() <= right.caught() + SAME, told);
        assertTrue(none.caught() > 0.2, told);
    }

    /**
     * Test the fins over a year: without any the rides are much shorter.
     */
    @Test
    void testNoFins()
    {
        final Year three = surf(SET);
        final Year none = surf(SET.without(GearKind.FINS));
        assertTrue(none.length() < 0.8 * three.length(), three + " " + none);
        assertTrue(none.manoeuvres() < three.manoeuvres(), three + " " + none);
    }

    /**
     * Test that the setups trade the hold, the speed and the turns: two fins are easier on a small wave than on a big
     * one, four the reverse, and only a board that lost its hold slips down the face.
     */
    @Test
    void testSetups()
    {
        final RideWave big = wave(2.4);
        final double base = rider(SET).getDifficulty(Skill.CARVE, 0.3, big);
        final Rider twin = rider(with(GearPiece.of(FinSetup.TWIN), 1.0));
        final Rider quad = rider(with(GearPiece.of(FinSetup.QUAD), 1.0));
        assertTrue(twin.getDifficulty(Skill.CARVE, 0.3, big) > base);
        assertTrue(quad.getDifficulty(Skill.CARVE, 0.3, big) < base);
        assertTrue(twin.getTurn() > rider(SET).getTurn());
        assertTrue(quad.getHeldSpeed(1.5, 1.0) > rider(SET).getHeldSpeed(1.5, 1.0));
        assertEquals(0.0, twin.getSlip());
        assertEquals(0.0, rider(SET).getSlip());
        assertEquals(RideTuning.RIDE_SLIP, rider(SET.without(GearKind.FINS)).getSlip());
    }

    /**
     * Test that a damaged board paddles, turns and goes less.
     */
    @Test
    void testDamaged()
    {
        final Rider damaged = rider(with(GearPiece.of(Board.FUNBOARD), 0.2));
        final Rider sound = rider(SET);
        assertTrue(damaged.getPaddle(3.0) < sound.getPaddle(3.0));
        assertTrue(damaged.getTurn() < sound.getTurn());
        assertTrue(damaged.getHeldSpeed(1.5, 1.0) < sound.getHeldSpeed(1.5, 1.0));
    }

    /**
     * What was ridden in a year.
     * 
     * @param caught The part of the waves paddled for that were ridden.
     * @param length The mean length of a ride, in meters.
     * @param manoeuvres The mean number of manoeuvres of a ride.
     */
    private record Year(double caught, double length, double manoeuvres)
    {
        // Values only
    }
}
