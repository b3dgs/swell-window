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
package com.b3dgs.swellwindow.crowd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearMaterial;

/**
 * The surfers of the coast: the same {@link CrowdTuning#REGULARS} all along a game, drawn from its seed, each with a
 * spot it goes to most. A day at a spot brings those of its skill, first the ones that are at home there, with some
 * luck: the player meets the same faces again.
 */
public final class Regulars
{
    /** The boards of who learns. */
    private static final List<Board> FIRST_BOARDS = List.of(Board.SOFT_TOP, Board.FUNBOARD, Board.LONGBOARD);
    /** The boards of who knows how to surf. */
    private static final List<Board> BOARDS = List.of(Board.FUNBOARD,
                                                      Board.EGG,
                                                      Board.HYBRID,
                                                      Board.LONGBOARD,
                                                      Board.RETRO,
                                                      Board.FISH);
    /** The boards of the best ones. */
    private static final List<Board> LAST_BOARDS = List.of(Board.SHORTBOARD,
                                                           Board.SHORTBOARD,
                                                           Board.FISH,
                                                           Board.HYBRID,
                                                           Board.GUN);
    /** The materials of the boards, the usual one more often. */
    private static final List<GearMaterial> MATERIALS = List.of(GearMaterial.FIBERGLASS,
                                                                GearMaterial.FIBERGLASS,
                                                                GearMaterial.WOOD,
                                                                GearMaterial.CARBON);
    /** The colors of the boards. */
    private static final List<GearColor> COLORS = List.of(GearColor.WHITE,
                                                          GearColor.YELLOW,
                                                          GearColor.RED,
                                                          GearColor.BLUE,
                                                          GearColor.GREEN);
    /** The colors of the wetsuits, black as most of them. */
    private static final List<GearColor> SUITS = List.of(GearColor.BLACK,
                                                         GearColor.BLACK,
                                                         GearColor.BLACK,
                                                         GearColor.BLUE,
                                                         GearColor.RED,
                                                         GearColor.GREEN,
                                                         GearColor.YELLOW);

    /**
     * Get the surfers of the coast.
     * 
     * @param seed The seed of the game.
     * @return The surfers, by growing number.
     */
    public static List<Regular> of(long seed)
    {
        final List<Regular> regulars = new ArrayList<>();
        for (final Spot spot : Spot.values())
        {
            addHome(regulars, seed, spot);
        }
        return Collections.unmodifiableList(regulars);
    }

    /**
     * Add those at home at a spot: from who learns to who masters, so that every spot has some of each.
     * 
     * @param regulars Where to add them.
     * @param seed The seed of the game.
     * @param spot The spot.
     */
    private static void addHome(List<Regular> regulars, long seed, Spot spot)
    {
        final int count = getCount(spot);
        for (int rank = 0; rank < count; rank++)
        {
            final int id = regulars.size();
            final RandomSource random = Randomness.stream(seed, Use.REGULAR, id);
            regulars.add(create(id, spot, (rank + random.nextDouble()) / count, random));
        }
    }

    /**
     * Get the number of surfers at home at a spot.
     * 
     * @param spot The spot.
     * @return The number.
     */
    private static int getCount(Spot spot)
    {
        return Math.max(CrowdTuning.REGULARS_FAR, (int) Math.round(CrowdTuning.REGULARS_TOWN * spot.getFame()));
    }

    /**
     * Create a surfer.
     * 
     * @param id Its number.
     * @param home Its spot.
     * @param skill Its skill.
     * @param random What draws the rest.
     * @return The surfer.
     */
    private static Regular create(int id, Spot home, double skill, RandomSource random)
    {
        final Board board = draw(getBoards(skill), random);
        final GearMaterial material = draw(MATERIALS, random);
        return new Regular(id,
                           home,
                           skill,
                           random.nextDouble(),
                           board,
                           board == Board.SOFT_TOP ? GearMaterial.PLASTIC : material,
                           draw(COLORS, random),
                           draw(SUITS, random));
    }

    /**
     * Get the boards a skill goes with.
     * 
     * @param skill The skill, from 0 to 1.
     * @return The boards.
     */
    private static List<Board> getBoards(double skill)
    {
        final List<Board> known = skill < CrowdTuning.REGULARS_GOOD ? BOARDS : LAST_BOARDS;
        return skill < CrowdTuning.REGULARS_LEARNS ? FIRST_BOARDS : known;
    }

    /**
     * Draw a value.
     * 
     * @param <T> The type of the values.
     * @param values The values.
     * @param random What draws it.
     * @return The value.
     */
    private static <T> T draw(List<T> values, RandomSource random)
    {
        return values.get(random.nextInt(values.size()));
    }

    /**
     * Get who comes to a spot on a day, the first ones first: as many of them as the crowd counts are there.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @param crowd Who is at the spot.
     * @return All the surfers of the coast, in the order they come.
     */
    public static List<Regular> rank(long seed, int day, Crowd crowd)
    {
        final Spot spot = crowd.spot();
        final RandomSource luck = Randomness.stream(seed,
                                                    Use.REGULAR_DAY,
                                                    (long) day * Spot.values().length + spot.ordinal());
        final List<Regular> regulars = new ArrayList<>(of(seed));
        final double[] ranks = new double[regulars.size()];
        for (final Regular regular : regulars)
        {
            ranks[regular.id()] = Math.abs(regular.skill() - crowd.skill())
                                  + (regular.home() == spot ? 0.0 : CrowdTuning.REGULARS_AWAY)
                                  + CrowdTuning.REGULARS_LUCK * luck.nextDouble();
        }
        regulars.sort(Comparator.comparingDouble(regular -> ranks[regular.id()]));
        return regulars;
    }

    /**
     * Private constructor.
     */
    private Regulars()
    {
        throw new UnsupportedOperationException();
    }
}
