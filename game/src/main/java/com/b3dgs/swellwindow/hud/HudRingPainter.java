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
package com.b3dgs.swellwindow.hud;

import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.ui.ScreenSheet;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Draws the four round gauges of the body at the bottom left of the frame: the endurance, the burst, the breath and the
 * comfort. Each ring fills clockwise from its lower left, with its icon inside. What the color of a gauge tells, its
 * shape or a place tells too: a notch for a mark or for the end of the danger zone, a flash, and a warning sign in the
 * gap at the bottom of a ring that asks for something.
 */
final class HudRingPainter
{
    /** Color of the cold. */
    private static final int COLD = 0xFF5AA9F5;
    /** Color of the endurance. */
    private static final int FRESH = 0xFF8FE3D3;
    /** Color of the breath. */
    private static final int AIR = 0xFFA9C4FF;
    /** Color of the danger zone of the breath, empty. */
    private static final int DANGER = 0xFF6E2836;
    /** Color of the part of a ring over its mark, that nothing fills any more. */
    private static final int WORN = 0xFF5B4A5E;
    /** Icon of the endurance. */
    private static final String ENDURANCE = "endurance";
    /** Icon of the burst. */
    private static final String BURST = "energy";
    /** Icon of the breath. */
    private static final String BREATH = "breath";
    /** Icon of the comfort. */
    private static final String COMFORT = "water-temperature";
    /** Start of the names of the first steps of a ring. */
    private static final String ARC = "arc-";
    /** Start of the names of the marks. */
    private static final String NOTCH = "notch-";
    /** Start of the names of the marks of the presses. */
    private static final String RATE = "rate-";
    /** Left of an icon in its gauge. */
    private static final int ICON_LEFT = 20;
    /** Top of an icon in its gauge. */
    private static final int ICON_TOP = 21;
    /** Left of a warning sign in its gauge. */
    private static final int SIGN_LEFT = 28;
    /** Top of a warning sign in its gauge. */
    private static final int SIGN_TOP = 54;

    /** What is drawn. */
    private final ScreenCanvas canvas;

    /**
     * Create a painter.
     * 
     * @param canvas What is drawn, shared with the other parts that stay at their place.
     */
    HudRingPainter(ScreenCanvas canvas)
    {
        super();
        this.canvas = canvas;
    }

    /**
     * Compose the gauges.
     * 
     * @param corner The parts, with the gauges.
     */
    void compose(HudCorner corner)
    {
        int left = ScreenPlaces.RINGS_AREA.x();
        composeEndurance(corner.bar(), left);
        left += ScreenPlaces.RING_PITCH;
        composeBurst(corner.burst(), left);
        left += ScreenPlaces.RING_PITCH;
        composeBreath(corner.air(), left);
        left += ScreenPlaces.RING_PITCH;
        composeComfort(corner.warmth(), left);
    }

    /**
     * Compose a part of a gauge in a color.
     * 
     * @param part The name of the part.
     * @param left The left of the gauge.
     * @param color The color.
     */
    private void compose(String part, int left, int color)
    {
        canvas.tinted(ScreenSheet.RINGS, part, left, ScreenPlaces.RINGS_AREA.y(), color);
    }

    /**
     * Compose the first steps of a ring.
     * 
     * @param steps The number of steps, nothing for 0.
     * @param left The left of the gauge.
     * @param color The color.
     */
    private void composeArc(int steps, int left, int color)
    {
        if (steps > 0)
        {
            compose(ARC + steps, left, color);
        }
    }

    /**
     * Compose the ground of a gauge.
     * 
     * @param left The left of the gauge.
     */
    private void composeGround(int left)
    {
        canvas.picture(ScreenSheet.RINGS, "ground", left, ScreenPlaces.RINGS_AREA.y(), 1.0);
    }

    /**
     * Compose what is inside a gauge: its icon, and a sign under it.
     * 
     * @param icon The name of the icon.
     * @param left The left of the gauge.
     * @param warning <code>true</code> for the sign that warns.
     */
    private void composeInside(String icon, int left, boolean warning)
    {
        canvas.icon(icon, left + ICON_LEFT, ScreenPlaces.RINGS_AREA.y() + ICON_TOP);
        if (warning)
        {
            canvas.picture(ScreenSheet.SMALL_ICONS,
                           "warning",
                           left + SIGN_LEFT,
                           ScreenPlaces.RINGS_AREA.y() + SIGN_TOP,
                           1.0);
        }
    }

    /**
     * Compose the ground of an energy: the part beyond its highest value of the moment is out of use.
     * 
     * @param mark The place of that value.
     * @param left The left of the gauge.
     */
    private void composeWorn(int mark, int left)
    {
        composeGround(left);
        composeArc(ScreenTuning.HUD_RING_STEPS, left, WORN);
        composeArc(mark, left, HudStyle.EMPTY);
    }

    /**
     * Compose the endurance, with what the last wave cost while it is shown.
     * 
     * @param endurance The endurance.
     * @param left The left of the gauge.
     */
    private void composeEndurance(HudCorner.Bar endurance, int left)
    {
        composeWorn(endurance.mark(), left);
        if (endurance.cost() > 0)
        {
            composeArc(endurance.level() + endurance.cost(), left, endurance.lit() ? HudStyle.BRIGHT : HudStyle.BAD);
        }
        composeArc(endurance.level(), left, endurance.low() ? HudStyle.BAD : FRESH);
        compose(NOTCH + endurance.mark(), left, HudStyle.BRIGHT);
        composeInside(ENDURANCE, left, endurance.low());
    }

    /**
     * Compose the burst, and inside its ring the marks of the rate of the presses while the player paddles.
     * 
     * @param burst The burst.
     * @param left The left of the gauge.
     */
    private void composeBurst(HudCorner.Burst burst, int left)
    {
        composeWorn(burst.mark(), left);
        composeArc(burst.level(), left, burst.empty() ? HudStyle.BAD : HudStyle.BEST);
        compose(NOTCH + burst.mark(), left, HudStyle.BRIGHT);
        if (burst.rate() != HudCorner.Burst.NO_SPRINT)
        {
            compose(RATE + HudCorner.Burst.MARKS, left, HudStyle.EMPTY);
        }
        if (burst.rate() > 0)
        {
            compose(RATE + Math.min(burst.rate(), HudCorner.Burst.MARKS), left, HudStyle.BRIGHT);
        }
        composeInside(BURST, left, burst.empty());
    }

    /**
     * Compose the breath over its danger zone, whose end is marked.
     * 
     * @param air The breath.
     * @param left The left of the gauge.
     */
    private void composeBreath(HudCorner.Air air, int left)
    {
        final int warning = air.danger() ? HudStyle.BAD : HudStyle.STRONG;
        final int plain = air.low() ? warning : AIR;
        final boolean alarm = air.danger() && air.lit();
        composeGround(left);
        composeArc(HudCorner.Air.DANGER_END, left, alarm ? HudStyle.BAD : DANGER);
        composeArc(air.level(), left, air.lit() ? HudStyle.BRIGHT : plain);
        compose(NOTCH + HudCorner.Air.DANGER_END, left, HudStyle.BAD);
        composeInside(BREATH, left, air.danger());
    }

    /**
     * Compose the comfort: the cold at the start of the ring, the heat at its end, the band between them at the top,
     * and the cursor.
     * 
     * @param warmth The comfort.
     * @param left The left of the gauge.
     */
    private void composeComfort(HudCorner.Warmth warmth, int left)
    {
        final boolean cold = warmth.cursor() < HudCorner.Warmth.COLD;
        final boolean hot = warmth.cursor() > HudCorner.Warmth.HOT;
        composeGround(left);
        composeArc(ScreenTuning.HUD_RING_STEPS, left, warmth.lit() && !cold ? HudStyle.BRIGHT : HudStyle.STRONG);
        composeArc(HudCorner.Warmth.HOT, left, HudStyle.GOOD);
        composeArc(HudCorner.Warmth.COLD, left, warmth.lit() && cold ? HudStyle.BRIGHT : COLD);
        canvas.picture(ScreenSheet.RINGS, "cursor-" + warmth.cursor(), left, ScreenPlaces.RINGS_AREA.y(), 1.0);
        composeInside(COMFORT, left, cold || hot);
    }
}
