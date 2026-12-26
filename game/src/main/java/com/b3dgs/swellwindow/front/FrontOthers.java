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
package com.b3dgs.swellwindow.front;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.others.OtherRide;
import com.b3dgs.swellwindow.others.OtherState;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.ride.Ride;

/**
 * The other surfers on the wave of the player, seen from the front: those who go the same way.
 */
public final class FrontOthers implements AutoCloseable
{
    /** Time a surfer that fell is still seen, in seconds. */
    static final double FALL_SECONDS = 0.9;
    /** Height of a surfer on its feet over its board, in pixels of the picture. */
    private static final int TALL = 46;
    /** Way on both sides of the player in which a surfer is drawn, in meters. */
    private static final double NEAR = 2.0 * FrontTuning.WIDTH / FrontTuning.METER;

    /** The pieces of the pictures. */
    private final FrontPieces pieces;
    /** The surfers. */
    private final List<FrontOther> shown = new ArrayList<>();
    /** The ride of the player, <code>null</code> before any. */
    private Ride ride;

    /**
     * Create without anybody.
     * 
     * @param pieces The pieces of the pictures.
     */
    private FrontOthers(FrontPieces pieces)
    {
        super();
        this.pieces = pieces;
    }

    /**
     * Create without anybody.
     * 
     * @param pieces The pieces of the pictures.
     * @return The surfers.
     */
    static FrontOthers of(FrontPieces pieces)
    {
        return new FrontOthers(pieces);
    }

    /**
     * Start with a ride of the player.
     * 
     * @param started The ride.
     */
    public void start(Ride started)
    {
        ride = started;
        close();
    }

    /**
     * Follow the surfers for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param others The surfers.
     */
    public void update(double stepSeconds, Others others)
    {
        if (ride != null)
        {
            shown.removeIf(this::isLost);
            others.getAll()
                  .stream()
                  .filter(this::isSeen)
                  .filter(other -> shown.stream().noneMatch(each -> each.getOther() == other))
                  .forEach(other -> shown.add(new FrontOther(other, pieces)));
            shown.forEach(each -> each.update(stepSeconds, getAway(each.getOther())));
        }
    }

    /**
     * Get how far ahead of the player a surfer is.
     * 
     * @param other The surfer.
     * @return The way along the wave, negative behind, in meters.
     */
    private double getAway(Other other)
    {
        return FrontWave.getWay(ride) * (other.getX() - ride.getX());
    }

    /**
     * Check if a surfer is on the wave of the player, on its side and near enough.
     * 
     * @param other The surfer.
     * @return <code>true</code> if so.
     */
    private boolean isSeen(Other other)
    {
        return other.getRide().filter(this::isShared).isPresent() && Math.abs(getAway(other)) <= NEAR;
    }

    /**
     * Check if a surfer rides the wave of the player, or paddles for it on its face.
     * 
     * @param its Its ride.
     * @return <code>true</code> if so.
     */
    private boolean isShared(OtherRide its)
    {
        final boolean same = its.getWave().getBreaker() == ride.getWave().getBreaker();
        final double foot = its.getWave().getFront(its.getX()) - its.getWave().getFaceLength();
        return same && its.getWay() * FrontWave.getWay(ride) > 0.0 && (its.getUp() > 0.0 || its.getY() >= foot);
    }

    /**
     * Forget a surfer that has left the wave.
     * 
     * @param each The surfer.
     * @return <code>true</code> if so.
     */
    private boolean isLost(FrontOther each)
    {
        final Other other = each.getOther();
        final boolean falling = other.getState() == OtherState.FALLEN && other.getTime() < FALL_SECONDS;
        final boolean lost = !falling && !isSeen(other);
        if (lost)
        {
            each.close();
        }
        return lost;
    }

    /**
     * Draw the surfers.
     * 
     * @param pen What draws them.
     * @param shape The outline of the wave.
     * @param alpha The position between the last two steps, from 0 to 1.
     */
    void render(FrontPen pen, FrontShape shape, double alpha)
    {
        shown.forEach(each -> each.render(pen, shape, alpha));
    }

    /**
     * Give the place of the head of each surfer.
     * 
     * @param shape The outline of the wave.
     * @param left If the player goes to the left of the screen.
     * @param down How far down the picture is moved, in pixels of it.
     * @param target What takes them, in pixels of the frame.
     */
    void place(FrontShape shape, boolean left, double down, Consumer<Head> target)
    {
        for (final FrontOther each : shown)
        {
            final int column = Curve.clamp(each.getColumn(1.0), 0, FrontTuning.WIDTH);
            target.accept(new Head(each.getOther(),
                                   (double) (left ? FrontTuning.WIDTH - column : column) * FrontTuning.ZOOM,
                                   (each.getRow(shape, 1.0) + down - TALL) * FrontTuning.ZOOM));
        }
    }

    /**
     * Get the number of surfers on the wave.
     * 
     * @return The number.
     */
    public int count()
    {
        return shown.size();
    }

    @Override
    public void close()
    {
        shown.forEach(FrontOther::close);
        shown.clear();
    }

    /**
     * Where the head of a surfer is.
     * 
     * @param other The surfer.
     * @param x The column, in pixels of the frame.
     * @param y The row, in pixels of the frame.
     */
    public record Head(Other other, double x, double y)
    {
        // Values only.
    }
}
