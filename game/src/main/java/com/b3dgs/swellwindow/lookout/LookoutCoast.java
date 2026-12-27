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
package com.b3dgs.swellwindow.lookout;

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.scenery.Scenery;
import com.b3dgs.swellwindow.scenery.SceneryPlan;
import com.b3dgs.swellwindow.scenery.SceneryThing;

/**
 * Puts what stands on the coast in the picture, so that one knows which spot it is: the huts, the posts and their
 * flags, the boats, the rocks of the groynes, wet or dry, the bunkers and the signs.
 */
final class LookoutCoast
{
    /** The name of the bunkers. */
    private static final String BUNKER = "bunker";
    /** Pictures of the rocks. */
    private static final int ROCKS = 2;
    /** The things drawn, by the start of their name. */
    private static final List<String> DRAWN = List.of("hut-", "post", "boat", "rack", "sign", BUNKER);

    /** Where they are put. */
    private final LookoutCast cast;
    /** What stands there. */
    private final List<Piece> pieces = new ArrayList<>();
    /** The flags of the bathing, in the order of their names below. */
    private final Animation[] flags;
    /** The names of the flags. */
    private final List<String> names = List.of("green", "yellow", "red");
    /** The places of the flags alongshore, in meters. */
    private final double[] masts = SceneryPlan.getFlags();

    /**
     * Create the coast.
     * 
     * @param things The things.
     * @param cast Where they are put.
     */
    LookoutCoast(LookoutThings things, LookoutCast cast)
    {
        super();
        this.cast = cast;
        for (final SceneryThing thing : new SceneryPlan().getThings())
        {
            final String name = thing.name();
            if (name.startsWith(SceneryThing.ROCK))
            {
                final int rank = (name.charAt(name.length() - 1) - '0') % ROCKS + 1;
                pieces.add(new Piece(thing.x(), thing.y(), things.find("rock-" + rank), things.find("wet-" + rank)));
            }
            else if (DRAWN.stream().anyMatch(name::startsWith))
            {
                final Animation dry = things.find(name.startsWith(BUNKER) ? BUNKER : name);
                pieces.add(new Piece(thing.x(), thing.y(), dry, dry));
            }
        }
        flags = names.stream().map(name -> things.find("flag-" + name)).toArray(Animation[]::new);
    }

    /**
     * Put them.
     * 
     * @param world The session.
     * @param ground What tells the edge of the water.
     * @param time The time in the picture, in seconds.
     */
    void add(LookoutWorld world, LookoutGround ground, double time)
    {
        for (int rank = 0; rank < pieces.size(); rank++)
        {
            final Piece piece = pieces.get(rank);
            final boolean wet = piece.y > ground.getEdge(piece.x);
            cast.add(wet ? piece.wet : piece.dry, time, piece.x, piece.y, 0.0, 0.0, 1.0);
        }
        final Animation flag = flags[names.indexOf(Scenery.getFlag(world.waves().getBreakingHeight()))];
        for (int rank = 0; rank < masts.length; rank++)
        {
            cast.add(flag, time + rank, masts[rank], SceneryPlan.getFlagY(), 0.0, 0.0, 1.0);
        }
    }

    /**
     * Something that stands there.
     * 
     * @param x Its place alongshore, in meters.
     * @param y Its distance from the shoreline, in meters.
     * @param dry Its frames on the sand.
     * @param wet Its frames in the water.
     */
    private record Piece(double x, double y, Animation dry, Animation wet)
    {
        // Values only.
    }
}
