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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.paddle.FoamReading;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.surfer.LineupMark;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * What the interface tells the player in a small panel, in the lineup and on a wave: the way to the place to wait when
 * it is out of the view, the moment to paddle, a foam too big, a section that closes. Or who the player is, at the
 * start on the sand.
 * 
 * @param kind What it tells.
 * @param panel The place of its panel in the frame, in pixels.
 * @param way The direction to go, <code>null</code> unless it tells one.
 * @param meters How far, in meters, 0 unless it tells a way.
 * @param keyed <code>true</code> if it shows the key to press, <code>false</code> for an icon alone.
 */
public record HudCue(Kind kind, ScreenArea panel, Facing way, int meters, boolean keyed)
{
    /** Width of the panel of a way. */
    static final int WAY_WIDTH = 184;
    /** Width of the panel of a word. */
    static final int WORD_WIDTH = 336;
    /** Height of a panel. */
    static final int HEIGHT = 52;
    /** Side of the arrow over the player. */
    static final int HERE = 64;
    /** Space between the arrow and the middle of the player, at the lowest. */
    private static final double HERE_AWAY = 28.0;
    /** How much higher the arrow goes. */
    private static final double HERE_MOVE = 16.0;
    /** Room of the surfer on each side of its middle, that a way never covers, in pixels. */
    private static final int SURFER = 32;
    /** Meters a distance is told by. */
    private static final int ROUND = 5;

    /**
     * Get what to tell the player.
     * 
     * @param scene The scene, whose player is in the water.
     * @return What to tell, <code>null</code> for nothing.
     */
    static HudCue of(FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final LineupSpot spot = scene.getPlayer().getSpot();
        final BeachView view = scene.getView();
        final double column = view.toScreenX(spot.getX());
        final double row = view.toScreenY(spot.getY());
        final boolean closing = surfer.getRides().getRide().filter(Ride::isClosing).isPresent();
        HudCue cue = null;
        if (closing)
        {
            cue = word(Kind.CLOSING, scene);
        }
        else if (surfer.isFoamRefused())
        {
            cue = word(Kind.BIG_FOAM, scene);
        }
        else if (surfer.getState().isAfloat() && isCalled(scene))
        {
            cue = word(HudOthers.isTaken(scene) ? Kind.TAKEN : Kind.PADDLE, scene);
        }
        else if (spot.getPeak().isPresent() && isOut(column, row))
        {
            cue = way(Kind.WAY, spot.getMark(), scene);
        }
        return cue;
    }

    /**
     * Get the ways to the closest peaks out of the view, one on each side, for a player beyond the break: it chooses
     * where to wait.
     * 
     * @param scene The scene.
     * @param told What else is told, <code>null</code> for nothing: a way under it is not told.
     * @return The ways, none on a side without any peak.
     */
    static List<HudCue> ofPeaks(FirstScene scene, HudCue told)
    {
        final List<HudCue> ways = new ArrayList<>();
        final LineupSpot spot = scene.getPlayer().getSpot();
        if (spot.isOutside() && !scene.isFront())
        {
            for (final double side : List.of(-1.0, 1.0))
            {
                findPeak(scene, side).map(mark -> way(Kind.PEAK, mark, scene))
                                     .filter(way -> told == null || !told.panel().overlaps(way.panel()))
                                     .ifPresent(ways::add);
            }
        }
        return ways;
    }

    /**
     * Find the closest peak out of the view on a side.
     * 
     * @param scene The scene.
     * @param side The side: 1 toward the positive {@code x}, -1 toward the negative one.
     * @return The mark of the peak, empty without any.
     */
    private static Optional<LineupMark> findPeak(FirstScene scene, double side)
    {
        final double from = scene.getSurfer().getX();
        final BeachView view = scene.getView();
        return scene.getPlayer()
                    .getSpot()
                    .getMarks()
                    .getSeen()
                    .stream()
                    .filter(mark -> (mark.getX() - from) * side > 0.0)
                    .filter(mark -> isOut(view.toScreenX(mark.getX()), view.toScreenY(mark.getY())))
                    .min(Comparator.comparingDouble(mark -> Math.abs(mark.getX() - from)));
    }

    /**
     * Check if the player is to start to paddle: for the wave of its place, for a foam or for a swell.
     * 
     * @param scene The scene, whose player is afloat.
     * @return <code>true</code> if so.
     */
    private static boolean isCalled(FirstScene scene)
    {
        final LineupSpot spot = scene.getPlayer().getSpot();
        return spot.isCalled()
               || isFoamCalled(scene)
               || spot.isSwellCalled() && scene.getSurfer().isTurnedToShore();
    }

    /**
     * Check if a player turned to the shore is to start to paddle for a foam it can ride.
     * 
     * @param scene The scene.
     * @return <code>true</code> if so.
     */
    static boolean isFoamCalled(FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        return surfer.getState().isAfloat()
               && surfer.isTurnedToShore()
               && scene.getPlayer()
                       .getSpot()
                       .getFoam()
                       .filter(FoamReading::isTime)
                       .filter(foam -> !foam.isTooBig())
                       .isPresent();
    }

    /**
     * Check if a place of the frame is out of it, or so near of its edge that it does not show.
     * 
     * @param column The column.
     * @param row The row.
     * @return <code>true</code> if so.
     */
    private static boolean isOut(double column, double row)
    {
        final double margin = ScreenTuning.HUD_MARGIN;
        final boolean aside = column < margin || column > Tuning.VIEW_WIDTH - margin;
        return aside || row < margin || row > Tuning.VIEW_HEIGHT - margin;
    }

    /**
     * Get a word beside the player.
     * 
     * @param kind What it tells.
     * @param scene The scene.
     * @return The panel, over the place of the gauge.
     */
    private static HudCue word(Kind kind, FirstScene scene)
    {
        final ScreenArea gauge = HudGauge.place(scene);
        final int left = gauge.x() + (gauge.width() - WORD_WIDTH) / 2;
        final boolean keyed = kind == Kind.PADDLE && !scene.getButtons().isTouch();
        return new HudCue(kind, new ScreenArea(left, gauge.y(), WORD_WIDTH, HEIGHT), null, 0, keyed);
    }

    /**
     * Get the arrow over the player at the start of a session, that goes up and down.
     * 
     * @param scene The scene, whose player is on the sand.
     * @return The arrow, <code>null</code> once the player had the time to see it.
     */
    static HudCue ofStart(FirstScene scene)
    {
        HudCue cue = null;
        if (scene.getTime() < ScreenTuning.HUD_HERE_SECONDS)
        {
            final Surfer surfer = scene.getSurfer();
            final BeachView view = scene.getView();
            final double turn = scene.getTime() / ScreenTuning.HUD_HERE_PULSE;
            final double up = HERE_AWAY + HERE_MOVE * Math.abs(StrictMath.sin(Math.PI * turn));
            cue = new HudCue(Kind.HERE,
                             new ScreenArea((int) Math.round(view.toScreenX(surfer.getX()) - HERE / 2.0),
                                            (int) Math.round(view.toScreenY(surfer.getY()) - up - HERE),
                                            HERE,
                                            HERE),
                             null,
                             0,
                             false);
        }
        return cue;
    }

    /**
     * Get the way to a place to wait, at the edge of the frame on its side, and beside the surfer that is there.
     * 
     * @param kind What the place is.
     * @param mark The mark of the place.
     * @param scene The scene.
     * @return The way.
     */
    private static HudCue way(Kind kind, LineupMark mark, FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final BeachView view = scene.getView();
        final double along = mark.getX() - surfer.getX();
        final double out = mark.getY() - surfer.getY();
        final double margin = ScreenTuning.HUD_MARGIN;
        final double right = Tuning.VIEW_WIDTH - margin - WAY_WIDTH;
        // under the compass, the lowest of the panels at the top
        final double top = ScreenPlaces.COMPASS.y() + ScreenPlaces.COMPASS.height() + (double) HudStyle.TOP;
        // and over a hint that is at the bottom, with the player at the top
        final boolean low = view.toScreenY(surfer.getY()) < ScreenTuning.HUD_HINT_CLEAR;
        final double hint = Tuning.VIEW_HEIGHT - margin - (low ? HudCornerPainter.HINT_HEIGHT + margin : 0.0);
        // and over what is always at the bottom: the gauges, with the conditions or the buttons of the fingers
        final boolean buttons = scene.getButtons().isShown();
        final ScreenArea always = buttons ? TouchButton.ACT.getArea() : ScreenPlaces.CONDITIONS;
        final double bottom = Math.min(hint, (double) always.y() - HudStyle.TOP) - HEIGHT;
        final double column = view.toScreenX(mark.getX()) - WAY_WIDTH / 2.0;
        final double row = view.toScreenY(mark.getY()) - HEIGHT / 2.0;
        final ScreenArea panel = clear(new ScreenArea((int) Math.round(Curve.clamp(column, margin, right)),
                                                      (int) Math.round(Curve.clamp(row, top, bottom)),
                                                      WAY_WIDTH,
                                                      HEIGHT),
                                       (int) Math.round(view.toScreenX(surfer.getX())),
                                       (int) Math.round(view.toScreenY(surfer.getY())),
                                       along < 0.0);
        final long steps = Math.round(StrictMath.hypot(along, out) / ROUND);
        return new HudCue(kind, panel, Facing.of(along, out), (int) steps * ROUND, false);
    }

    /**
     * Get a panel moved beside the surfer if it covers it.
     * 
     * @param panel The panel.
     * @param x The column of the surfer, in pixels.
     * @param y The row of the surfer, in pixels.
     * @param before <code>true</code> to move it to the left of the surfer if there is room, <code>false</code> to its
     *            right.
     * @return The panel, where the surfer is seen.
     */
    private static ScreenArea clear(ScreenArea panel, int x, int y, boolean before)
    {
        final ScreenArea surfer = new ScreenArea(x - SURFER, y - SURFER, 2 * SURFER, 2 * SURFER);
        final ScreenArea clear;
        if (panel.overlaps(surfer))
        {
            final int left = surfer.x() - panel.width();
            final int right = surfer.x() + surfer.width();
            final boolean toLeft = before && left >= 0 || right + panel.width() > Tuning.VIEW_WIDTH;
            clear = new ScreenArea(toLeft ? left : right, panel.y(), panel.width(), panel.height());
        }
        else
        {
            clear = panel;
        }
        return clear;
    }

    /**
     * What a panel tells.
     */
    public enum Kind
    {
        /** The way to the place to wait for the next wave. */
        WAY,
        /** The way to another peak. */
        PEAK,
        /** The moment to paddle for the wave. */
        PADDLE,
        /** The wave that comes belongs to another surfer. */
        TAKEN,
        /** A foam too big to be ridden. */
        BIG_FOAM,
        /** A section ahead closes. */
        CLOSING,
        /** Where the player is. */
        HERE
    }
}
