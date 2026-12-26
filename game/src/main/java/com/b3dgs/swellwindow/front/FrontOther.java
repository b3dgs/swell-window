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

import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.others.OtherEnd;
import com.b3dgs.swellwindow.others.OtherRide;
import com.b3dgs.swellwindow.others.OtherState;
import com.b3dgs.swellwindow.surfer.view.BoardLook;

/**
 * Another surfer on the wave of the player, seen from the front: its pose, its place and its colors.
 */
final class FrontOther implements AutoCloseable
{
    /** The fins of all: a thruster. */
    private static final int FINS = 3;
    /** Pixels for a meter between two surfers: closer than it is, so that both are seen, as from above. */
    private static final double METER = FrontTuning.METER / 2.0;
    /** Time to get up, in seconds. */
    private static final double UP_SECONDS = 0.8;
    /** Height on the face where a fall goes to. */
    private static final double LOW = 0.1;
    /** Speed of it, per second. */
    private static final double LOW_SPEED = 1.2;
    /** Part of the end of a ride from which the surfer that leaves goes behind the lip. */
    private static final double FADE = 0.4;

    /** The surfer. */
    private final Other other;
    /** The pieces of the pictures. */
    private final FrontPieces pieces;
    /** Its board. */
    private final FrontBoard board;
    /** Its column over the one of the player, along the wave. */
    private final FrontValue column = new FrontValue();
    /** Its height on the face. */
    private final FrontValue height = new FrontValue();
    /** Its pose. */
    private FrontPose pose = FrontPose.POPUP;
    /** The time since then, in seconds. */
    private double poseTime;
    /** If its place is known. */
    private boolean placed;

    /**
     * Create a surfer.
     * 
     * @param other The surfer.
     * @param pieces The pieces of the pictures.
     */
    FrontOther(Other other, FrontPieces pieces)
    {
        super();
        this.other = other;
        this.pieces = pieces;
        final Regular regular = other.getRegular();
        board = pieces.createBoard(new BoardLook(regular.board(), regular.material(), regular.color()),
                                   new GearLook(regular.suit(), GearColor.BLACK, FINS));
    }

    /**
     * Follow the surfer for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param away How far ahead of the player it is along the wave, negative behind, in meters.
     */
    void update(double stepSeconds, double away)
    {
        poseTime += stepSeconds;
        final double next = away * METER;
        final double line = other.getRide().map(FrontOther::getHeight).orElse(height.get());
        if (placed)
        {
            column.move(next);
            height.move(isFallen() ? Math.max(LOW, height.get() - LOW_SPEED * stepSeconds) : line);
        }
        else
        {
            placed = true;
            column.set(next);
            height.set(line);
        }
        final FrontPose wanted = getWanted();
        if (wanted != pose && (poseTime >= FrontTuning.POSE_SECONDS || wanted == FrontPose.FALL))
        {
            pose = wanted;
            poseTime = 0.0;
        }
    }

    /**
     * Get the height of a surfer on the face.
     * 
     * @param ride Its ride.
     * @return The height, from 0 at the foot to 1 at the lip.
     */
    private static Double getHeight(OtherRide ride)
    {
        final double front = ride.getWave().getFront(ride.getX());
        final double paddled = 1.0 - (front - ride.getY()) / ride.getWave().getFaceLength();
        return Double.valueOf(Curve.clamp(ride.getUp() > 0.0 ? ride.getHeight() : paddled, 0.0, 1.0));
    }

    /**
     * Check if the surfer fell.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isFallen()
    {
        return other.getState() == OtherState.FALLEN;
    }

    /**
     * Get the pose of what the surfer does.
     * 
     * @return The pose.
     */
    private FrontPose getWanted()
    {
        final OtherRide ride = other.getRide().orElse(null);
        final FrontPose found;
        if (ride == null)
        {
            found = FrontPose.FALL;
        }
        else if (ride.getUp() < UP_SECONDS)
        {
            found = FrontPose.POPUP;
        }
        else if (Math.abs(ride.getClimb()) < FrontTuning.POSE_CLIMB)
        {
            found = FrontPose.TRIM;
        }
        else
        {
            found = ride.getClimb() > 0.0 ? FrontPose.CLIMB : FrontPose.PUMP;
        }
        return found;
    }

    /**
     * Get the cell to show.
     * 
     * @param left If the surfer goes to the left of the screen.
     * @return The cell of the sheet of the surfer.
     */
    private int getCell(boolean left)
    {
        final FrontPiece piece = pieces.get(pose);
        final double time;
        if (pose == FrontPose.POPUP)
        {
            final double part = other.getRide().map(OtherRide::getUp).orElse(UP_SECONDS)
                                / UP_SECONDS;
            time = Math.min(1.0, part) * piece.getSeconds();
        }
        else
        {
            time = poseTime;
        }
        return piece.getCell(time, left);
    }

    /**
     * Get its column in the picture, along the way the player goes.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The column.
     */
    int getColumn(double alpha)
    {
        return FrontTuning.SURFER + (int) Math.rint(column.get(alpha));
    }

    /**
     * Get the row of its board.
     * 
     * @param shape The outline of the wave.
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The row.
     */
    double getRow(FrontShape shape, double alpha)
    {
        return Math.rint(shape.getSpot(getColumn(alpha), height.get(alpha)) * FrontTuning.ZOOM) / FrontTuning.ZOOM;
    }

    /**
     * Draw the surfer.
     * 
     * @param pen What draws it.
     * @param shape The outline of the wave.
     * @param alpha The position between the last two steps, from 0 to 1.
     */
    void render(FrontPen pen, FrontShape shape, double alpha)
    {
        final SpriteSheet sheet = pieces.get(pose).sheet();
        final int cell = getCell(pen.isMirrored());
        final int x = getColumn(alpha);
        final double row = getRow(shape, alpha);
        final int left = x - (int) sheet.getPivotX();
        final GearColor suit = other.getRegular().suit();
        pen.setAlpha(getOpacity());
        pen.take(sheet, cell);
        pen.lay(left, row - sheet.getPivotY());
        if (suit != GearColor.BLACK)
        {
            pen.take(sheet, cell, pieces.getSuit(), suit.getArgb());
            pen.lay(left, row - sheet.getPivotY());
        }
        board.render(pen, cell, x, row);
        pen.setAlpha(1.0);
    }

    /**
     * Get how much of the surfer is seen: one that leaves goes behind the lip, one that fell under the foam.
     * 
     * @return The opacity, from 0 to 1.
     */
    private double getOpacity()
    {
        final double left;
        if (isFallen())
        {
            left = 1.0 - other.getTime() / FrontOthers.FALL_SECONDS;
        }
        else
        {
            left = other.getRide()
                        .filter(ride -> ride.getEnd() == OtherEnd.OUT)
                        .map(ride -> Double.valueOf((1.0 + FADE - ride.getHeight()) / FADE))
                        .orElse(1.0)
                        .doubleValue();
        }
        return Curve.clamp(left, 0.0, 1.0);
    }

    /**
     * Get the surfer.
     * 
     * @return The surfer.
     */
    Other getOther()
    {
        return other;
    }

    @Override
    public void close()
    {
        board.close();
    }
}
