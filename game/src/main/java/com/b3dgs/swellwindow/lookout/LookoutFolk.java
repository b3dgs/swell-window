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

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * All that stands, floats or flies in the picture: what stands on the coast, the surfers and what lives on the beach,
 * drawn with the waves between them.
 */
final class LookoutFolk
{
    /** What draws them. */
    private final LookoutThings things;
    /** What is in the picture. */
    private final LookoutCast cast;
    /** What puts the surfers in it. */
    private final LookoutSurfers surfers;
    /** What puts in it what stands on the coast. */
    private final LookoutCoast coast;
    /** The spray off a wave. */
    private final Animation spray;

    /**
     * Create it.
     * 
     * @param sheet The things, loaded.
     * @param eye The eye.
     */
    private LookoutFolk(SpriteSheet sheet, LookoutEye eye)
    {
        super();
        things = new LookoutThings(sheet);
        cast = new LookoutCast(things, eye);
        surfers = new LookoutSurfers(things, cast, eye);
        coast = new LookoutCoast(things, cast);
        spray = things.find("spray");
    }

    /**
     * Create it.
     * 
     * @param sheet The things, loaded.
     * @param eye The eye.
     * @return What draws them.
     */
    static LookoutFolk of(SpriteSheet sheet, LookoutEye eye)
    {
        return new LookoutFolk(sheet, eye);
    }

    /**
     * Start a frame.
     * 
     * @param commands The frame to fill.
     * @return What draws the things.
     */
    LookoutThings start(CommandBuffer commands)
    {
        things.start(commands);
        return things;
    }

    /**
     * Draw the waves and all that stands or floats, from the farthest to the closest.
     * 
     * @param commands The frame to fill, the one started.
     * @param world The session.
     * @param waves The waves.
     * @param ground What tells the edge of the water.
     * @param moment The time and the place of the eye.
     */
    void render(CommandBuffer commands,
                LookoutWorld world,
                LookoutWaves waves,
                LookoutGround ground,
                LookoutMoment moment)
    {
        cast.start(moment.time());
        coast.add(world, ground, moment.time());
        surfers.add(world.others(), world.surfer(), moment.alpha(), moment.time());
        world.life().tell(cast, moment.alpha());
        waves.start(moment.time(), moment.side());
        final double strength = world.air().getBreeze().getSpray();
        final int count = waves.count();
        for (int index = 0; index < count; index++)
        {
            cast.renderBehind(waves.trace(index));
            waves.render(commands, index);
            waves.renderSpray(things, spray, strength, index);
        }
        cast.renderLeft();
    }

    /**
     * Get what stood or floated in the last frame.
     * 
     * @return The cast.
     */
    LookoutCast getCast()
    {
        return cast;
    }
}
