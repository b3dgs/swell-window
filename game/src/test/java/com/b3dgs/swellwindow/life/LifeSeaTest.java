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
package com.b3dgs.swellwindow.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * Test {@link LifeBirds}, {@link LifeDolphins} and {@link LifeDolphin}.
 */
final class LifeSeaTest
{
    /** Slots looked at to count. */
    private static final int MANY = 1000;
    /** Half of the wide view alongshore, in meters. */
    private static final double HALF = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE;
    /** Time played in a slot, in seconds. */
    private static final double LONG = 180.0;

    /** The beach. */
    private final LifeBeach beach = new LifeBeach(Tuning.VIEW_SEED);

    /**
     * Take the next slot where the dolphins come and have room.
     * 
     * @param rank The rank of the first slot to look at, since day 0.
     * @return The rank of the slot taken.
     */
    private int enterDolphins(int rank)
    {
        int next = rank - 1;
        do
        {
            next++;
            beach.enter(next);
        }
        while (!beach.getLife().getDolphins().isThere()
               || beach.getLife().getShoreline().getBreak(LifeBeach.getMiddle())
                  + LifeTuning.DOLPHIN_GAP > LifeTuning.DOLPHIN_FAR);
        return next;
    }

    /**
     * Get the dolphins that show.
     * 
     * @return The dolphins.
     */
    private List<LifeDolphin> getShown()
    {
        final LifeDolphins dolphins = beach.getLife().getDolphins();
        final List<LifeDolphin> shown = new ArrayList<>();
        for (int rank = 0; rank < dolphins.getCount(); rank++)
        {
            if (dolphins.getDolphin(rank).getShown() > 0.0)
            {
                shown.add(dolphins.getDolphin(rank));
            }
        }
        return shown;
    }

    /**
     * Release the images.
     */
    @AfterEach
    void close()
    {
        beach.close();
    }

    /**
     * Test how many slots have birds over the sea and dolphins.
     */
    @Test
    void testChances()
    {
        int birds = 0;
        int dolphins = 0;
        for (int rank = 0; rank < MANY; rank++)
        {
            beach.enter(rank);
            birds += beach.getLife().getBirds().isThere() ? 1 : 0;
            dolphins += beach.getLife().getDolphins().isThere() ? 1 : 0;
        }
        assertEquals(LifeTuning.BIRD_CHANCE, birds / (double) MANY, 0.05);
        assertEquals(LifeTuning.DOLPHIN_CHANCE, dolphins / (double) MANY, 0.04);
    }

    /**
     * Test that the birds start out of the view, cross it over the sea without stopping, and are let go out of it, and
     * that other ones come later.
     */
    @Test
    void testBirds()
    {
        final LifeBirds birds = beach.getLife().getBirds();
        final Set<Integer> sizes = new TreeSet<>();
        int passages = 0;
        for (int rank = 0; rank < 12; rank++)
        {
            beach.enter(rank);
            int last = 0;
            boolean seen = false;
            for (int step = 0; step < LONG * Game.RATE; step++)
            {
                beach.step();
                final int count = birds.getCount();
                assertTrue(birds.isThere() || count == 0);
                for (int bird = 0; bird < count; bird++)
                {
                    final LifeBody body = birds.getBird(bird);
                    final double away = Math.abs(body.getX() - LifeBeach.getMiddle());
                    assertTrue(last > 0 || away > HALF);
                    assertEquals(last > 0 ? LifeTuning.BIRD_SPEED / Game.RATE : 0.0,
                                 body.getDistance(body.getX(0.0), body.getY(0.0)),
                                 1.0E-6);
                    seen |= away < 50.0;
                }
                if (last > 0 && count == 0)
                {
                    assertTrue(seen);
                    passages++;
                    seen = false;
                }
                sizes.add(Integer.valueOf(count));
                last = count;
            }
        }
        assertTrue(passages > 12, "passages " + passages);
        assertEquals(Set.of(0, 1, 2, 3, 4, 5), sizes);
    }

    /**
     * Test that the dolphins that show are beyond the break of the slot, show their back and their fin, and are let go
     * once past the view.
     */
    @Test
    void testDolphins()
    {
        int rank = 0;
        for (int slot = 0; slot < 6; slot++)
        {
            rank = enterDolphins(rank + 1);
            final LifeDolphins dolphins = beach.getLife().getDolphins();
            final Swell swell = beach.getWeather().at(rank / LifeBeach.SLOTS, Slot.values()[rank % LifeBeach.SLOTS])
                                     .primary();
            final double depth = WaveMath.breakingDepth(WaveMath.breakingHeight(swell.height(), swell.period()));
            int splashes = -getSplashes();
            boolean seen = false;
            boolean fin = false;
            boolean over = false;
            for (int step = 0; step < LONG * Game.RATE && !over; step++)
            {
                beach.step();
                for (final LifeDolphin dolphin : getShown())
                {
                    final LifeBody body = dolphin.getBody();
                    final double line = beach.getBeach(rank / LifeBeach.SLOTS)
                                             .breakLine(body.getX(), depth, beach.getShore().level());
                    assertTrue(body.getY() > line + LifeTuning.DOLPHIN_GAP / 2.0, "slot " + rank);
                    assertTrue(body.getY() > LifeTuning.DOLPHIN_NEAR / 2.0, "slot " + rank);
                    fin |= dolphin.getShown() < 1.0;
                    seen = true;
                }
                over = seen && dolphins.getCount() == 0;
            }
            splashes += getSplashes();
            assertTrue(over, "slot " + rank);
            assertTrue(fin, "slot " + rank);
            assertTrue(splashes > 0, "slot " + rank);
        }
    }

    /**
     * Get the number of splashes of all the dolphins.
     * 
     * @return The number.
     */
    private int getSplashes()
    {
        int splashes = 0;
        for (int rank = 0; rank < LifeTuning.DOLPHIN_MAX; rank++)
        {
            splashes += beach.getLife().getDolphins().getDolphin(rank).getSplashes();
        }
        return splashes;
    }

    /**
     * Test that no dolphin shows close to a player that paddles toward the pod as fast as it can.
     */
    @Test
    void testPlayer()
    {
        int rank = 0;
        for (int slot = 0; slot < 6; slot++)
        {
            rank = enterDolphins(rank + 1);
            double x = LifeBeach.getMiddle();
            double y = 150.0;
            for (int step = 0; step < LONG * Game.RATE; step++)
            {
                beach.putPlayer(x, y);
                beach.step();
                for (final LifeDolphin dolphin : getShown())
                {
                    final LifeBody body = dolphin.getBody();
                    assertTrue(body.getDistance(x, y) > LifeTuning.DOLPHIN_AWAY, "slot " + rank);
                }
                if (beach.getLife().getDolphins().getCount() > 0)
                {
                    final LifeBody body = beach.getLife().getDolphins().getDolphin(0).getBody();
                    final double way = StrictMath.atan2(body.getY() - y, body.getX() - x);
                    final double speed = Tuning.PLAYER_PADDLE_SPEED * Tuning.SPRINT_FACTOR / Game.RATE;
                    x += speed * StrictMath.cos(way);
                    y = Math.min(240.0, y + speed * StrictMath.sin(way));
                }
            }
        }
    }

    /**
     * Test that the sea a player reaches far out has its birds and its dolphins, never out of the water that is drawn.
     */
    @Test
    void testFar()
    {
        int birds = 0;
        int dolphins = 0;
        for (int rank = 0; rank < 40; rank++)
        {
            beach.enter(rank);
            beach.putPlayer(LifeBeach.getMiddle(), SeaTuning.SEA_LIMIT);
            for (int step = 0; step < 60 * Game.RATE; step++)
            {
                beach.step();
                final LifeBirds flying = beach.getLife().getBirds();
                birds += flying.getCount() > 0 && flying.getBird(0).getY() > SeaTuning.SEA_LIMIT - 60.0 ? 1 : 0;
                for (final LifeDolphin dolphin : getShown())
                {
                    assertTrue(dolphin.getBody().getY() < SeaTuning.SEA_OUT, "slot " + rank);
                    dolphins += dolphin.getBody().getY() > SeaTuning.SEA_LIMIT ? 1 : 0;
                }
            }
        }
        assertTrue(birds > 0, "no bird");
        assertTrue(dolphins > 0, "no dolphin");
    }

    /**
     * Test that the dolphins wait while the waves break too far for them to be seen beyond.
     */
    @Test
    void testNoRoom()
    {
        int rank = 0;
        beach.enter(rank);
        while (!beach.getLife().getDolphins().isThere()
               || beach.getLife().getShoreline().getBreak(LifeBeach.getMiddle()) < LifeTuning.DOLPHIN_FAR + 20.0)
        {
            rank++;
            beach.enter(rank);
        }
        for (int step = 0; step < 90 * Game.RATE; step++)
        {
            beach.step();
            assertEquals(0, beach.getLife().getDolphins().getCount());
        }
    }
}
