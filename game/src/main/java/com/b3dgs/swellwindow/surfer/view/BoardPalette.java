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
package com.b3dgs.swellwindow.surfer.view;

import com.b3dgs.lionengine.graphics.ColorMapping;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.gear.GearColor;

/**
 * The colors of a board. The sheets show a red board of fiber glass where each part has a color of its own, the keys
 * here: the ones of another board take their place once, when it is loaded. A board of fiber glass or of plastic is
 * painted whole, the second one dotted, with bands in another color; the wood and the carbon fiber show, between edges
 * and bands painted in the color of the board.
 */
final class BoardPalette
{
    /** The edge in the light. */
    static final int EDGE_LIT = 0xFFFA8870;
    /** The edge. */
    static final int EDGE = 0xFFEC5C46;
    /** The edge in the shade. */
    static final int EDGE_DARK = 0xFFC43E3C;
    /** The ground. */
    static final int GROUND = 0xFFEC5C47;
    /** The lines between the planks of the ground. */
    static final int PLANK = 0xFFEC5D46;
    /** The threads of the weave of the ground. */
    static final int WEAVE = 0xFFEB5C46;
    /** Where a thread goes over a line. */
    static final int CROSS = 0xFFEB5D46;
    /** The bands, that tell the shape. */
    static final int BAND = 0xFFE8EAE2;
    /** The stringer, in the middle. */
    static final int STRINGER = 0xFFFFF0CE;

    /** The ground of a board of wood, plain then in its lines. */
    private static final int[] WOOD = {0xFFCC9C62, 0xFFA87444};
    /** The ground of a board of carbon fiber, plain then in its threads. */
    private static final int[] CARBON = {0xFF363844, 0xFF4E525E};
    /** An opaque white. */
    private static final int WHITE = 0xFFFFFFFF;
    /** An opaque black. */
    private static final int BLACK = 0xFF000000;
    /** Bits of a component. */
    private static final int BITS = 8;
    /** Highest component. */
    private static final int FULL = 255;
    /** Bits of the components without the opacity. */
    private static final int COLOR_BITS = 24;

    /**
     * Private constructor.
     */
    private BoardPalette()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * Get the colors of a board.
     * 
     * @param look What the board shows.
     * @return The color of each key.
     */
    static ColorMapping of(BoardLook look)
    {
        final int plain = look.color().getArgb();
        final int lit = mix(plain, WHITE, BoardTuning.EDGE_LIGHT);
        final ColorMapping edges = ColorMapping.NONE.with(EDGE_LIT, lit)
                                                    .with(EDGE, plain)
                                                    .with(EDGE_DARK, mix(plain, BLACK, BoardTuning.EDGE_SHADE));
        final int second = getSecond(look.color()).getArgb();
        return switch (look.material())
        {
            case WOOD -> cover(edges, WOOD[0], WOOD[1], WOOD[0], WOOD[1]).with(BAND, plain);
            case CARBON -> cover(edges, CARBON[0], CARBON[0], CARBON[1], CARBON[0]).with(BAND, plain);
            case PLASTIC -> cover(edges, plain, plain, lit, plain).with(BAND, second);
            case PLAIN, FIBERGLASS -> cover(edges, plain, plain, plain, STRINGER).with(BAND, second);
        };
    }

    /**
     * Get the colors of a ground.
     * 
     * @param edges The colors of the edges.
     * @param ground The color of the ground.
     * @param plank The color of the lines between its planks.
     * @param weave The color of its threads.
     * @param stringer The color of its middle.
     * @return The colors of the edges and of the ground.
     */
    private static ColorMapping cover(ColorMapping edges, int ground, int plank, int weave, int stringer)
    {
        return edges.with(GROUND, ground)
                    .with(PLANK, plank)
                    .with(WEAVE, weave)
                    .with(CROSS, weave == ground ? plank : weave)
                    .with(STRINGER, stringer);
    }

    /**
     * Get the color of the bands on a board, as in the shop.
     * 
     * @param color The color of the board.
     * @return A color that shows on it.
     */
    private static GearColor getSecond(GearColor color)
    {
        return switch (color)
        {
            case PLAIN, WHITE -> GearColor.BLUE;
            case YELLOW -> GearColor.BLACK;
            case RED, BLUE, GREEN -> GearColor.WHITE;
            case BLACK -> GearColor.RED;
        };
    }

    /**
     * Mix two opaque colors.
     * 
     * @param color The color.
     * @param other The other color.
     * @param part The part of the other one, from 0 to 1.
     * @return The color between both, opaque.
     */
    private static int mix(int color, int other, double part)
    {
        int mixed = FULL << COLOR_BITS;
        for (int shift = 0; shift < COLOR_BITS; shift += BITS)
        {
            mixed |= (int) Math.round(Curve.mix(color >> shift & FULL, other >> shift & FULL, part)) << shift;
        }
        return mixed;
    }
}
