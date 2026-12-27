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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidTuning;
import com.b3dgs.swellwindow.solid.Solids;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Test what stands in the way of the player and of the other surfers in whole sessions: the bathers, their things and
 * the surfers themselves are never walked nor paddled over.
 */
final class SolidSceneTest
{
    /** A summer day with the most bathers and surfers at the town. */
    private static final int CROWDED = 537;
    /** How much closer than side by side two of them come for a moment, in meters. */
    private static final double CLOSER = 1.0;

    /**
     * Create the crowded session.
     * 
     * @return The player.
     */
    private static PaddleRobot create()
    {
        return new PaddleRobot(CareerSession.plain(CROWDED, Slot.AFTERNOON).with(Grudges.NONE),
                               Strings.REFERENCE,
                               () -> false);
    }

    /**
     * Get what stands in the way of a player.
     * 
     * @param robot The player.
     * @return What stands there.
     */
    private static Solids getSolids(PaddleRobot robot)
    {
        return robot.getScene().getLife().getSolids();
    }

    /**
     * Get the closest way from the player to some solids.
     * 
     * @param surfer The player.
     * @param solids The solids.
     * @return The way to their edge, in meters.
     */
    private static double getGap(Surfer surfer, List<Solid> solids)
    {
        return solids.stream()
                     .filter(solid -> solid != surfer.getPlace().getRoom())
                     .mapToDouble(solid -> solid.getGap(surfer.getX(), surfer.getY()))
                     .min()
                     .orElse(Double.MAX_VALUE);
    }

    /**
     * Test a walk among the bathers of a summer afternoon: never over somebody nor over a parasol, always on, at a pace
     * close to the one of an empty beach.
     */
    @Test
    void testBathers()
    {
        try (PaddleRobot robot = create())
        {
            final Surfer surfer = robot.getSurfer();
            int touched = 0;
            double way = 0.0;
            for (int step = 0; step < 24; step++)
            {
                // down to where they lie
                robot.step(0.0, 1.0, false, false);
            }
            for (int step = 0; step < 24 * Game.RATE; step++)
            {
                final double before = surfer.getX();
                final double move = step / (3 * Game.RATE) % 2 == 0 ? 1.0 : -1.0;
                robot.step(move, step % (3 * Game.RATE) < 4 ? -1.0 : 0.0, false, false);
                way += Math.abs(surfer.getX() - before);
                final double gap = getGap(surfer, getSolids(robot).getPeople());
                assertTrue(gap > SolidTuning.SURFER - CLOSER, "over somebody: " + gap);
                assertTrue(getGap(surfer, getSolids(robot).getThings(surfer.getX())) > SolidTuning.SURFER - 0.1);
                touched += gap < SolidTuning.SURFER + 0.1 ? 1 : 0;
            }
            assertTrue(touched > 10, "touched " + touched);
            assertTrue(way > 24.0 * 48.0 * 0.8, "way " + way);
        }
    }

    /**
     * Test the surfers of a crowded afternoon: two that do not ride are never over each other for long, the player
     * among them.
     */
    @Test
    void testSurfers()
    {
        try (PaddleRobot robot = create(); SurfRobot player = new SurfRobot(robot))
        {
            int most = 0;
            int over = 0;
            while (robot.getScene().getTime() < 200.0)
            {
                player.play();
                final List<Solid> surfers = getSolids(robot).getSurfers();
                most = Math.max(most, surfers.size());
                for (int rank = 1; rank < surfers.size(); rank++)
                {
                    final Solid last = surfers.get(rank);
                    over += surfers.subList(0, rank)
                                   .stream()
                                   .filter(each -> each.getGap(last.getX(), last.getY()) < SolidTuning.SURFER - CLOSER)
                                   .count();
                }
            }
            assertTrue(most > 5, "most " + most);
            assertTrue(over < Game.RATE, "over " + over);
        }
    }

    /**
     * Test that a session starts at a free place, whatever the slot and whoever is on the beach.
     * 
     * @param slot The slot.
     */
    @ParameterizedTest
    @EnumSource
    void testStart(Slot slot)
    {
        for (int day = 170; day < 200; day += 5)
        {
            final CareerSession session = CareerSession.plain(day, slot);
            try (PaddleRobot robot = new PaddleRobot(session, Strings.REFERENCE, () -> false))
            {
                robot.step(0.0, 0.0, false, false);
                final Surfer surfer = robot.getSurfer();
                assertEquals(Spot.TOWN.getStart(), surfer.getX(), 1.0);
                assertTrue(getGap(surfer, getSolids(robot).getThings(surfer.getX())) > SolidTuning.SURFER - 0.1);
                assertTrue(getGap(surfer, getSolids(robot).getPeople()) > SolidTuning.SURFER - CLOSER);
            }
        }
    }
}
