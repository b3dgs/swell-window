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

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.surfer.view.BoardLook;

/**
 * The surfer seen from the front: its place in the picture, its pose and the colors of its equipment. The take-off,
 * the turns and the flights show the part of them the ride has done; the other poses play their animation, and stay
 * long enough to be seen.
 */
public final class FrontSurfer
{
    /** Part of the end in which a surfer that leaves the wave goes over the lip. */
    private static final double OVER = 0.4;
    /** Part of the end from which the foam covers a surfer that ends in it. */
    private static final double COVERED = 0.3;
    /** Height on the face a surfer that ends in the foam goes to. */
    private static final double DOWN = 0.1;
    /** Way to the height of the end in a second. */
    private static final double DOWN_SPEED = 0.8;
    /** The color of the wetsuit in the sheet. */
    private static final GearColor SUIT_PLAIN = GearColor.BLACK;

    /** The images. */
    private final FrontPieces pieces;
    /** The animation of the pose. */
    private final Animator animator = new Animator();
    /** The height on the face. */
    private final FrontValue height = new FrontValue();
    /** The rows the surfer has sunk behind the wave, in pixels. */
    private final FrontValue sunk = new FrontValue();
    /** If the surfer goes to the left of the picture. */
    private boolean left;
    /** The pose. */
    private FrontPose pose = FrontPose.TRIM;
    /** The part of the pose done, from 0 to 1. */
    private double progress;
    /** The steps of the pose its animation has not followed yet, in seconds: it only does when it is drawn. */
    private final List<Double> steps = new ArrayList<>();
    /** If the animation has not started the pose yet. */
    private boolean fresh;
    /** If the foam covers the surfer. */
    private boolean foamed;
    /** The time in the pose, in seconds. */
    private double poseTime;
    /** The color of the wetsuit. */
    private GearColor suit = SUIT_PLAIN;
    /** The spray of the turns. */
    private final FrontSpray spray = new FrontSpray();

    /**
     * Create without any ride.
     * 
     * @param pieces The images.
     */
    public FrontSurfer(FrontPieces pieces)
    {
        super();
        this.pieces = pieces;
    }

    /**
     * Take the look of an equipment.
     * 
     * @param board What the board shows.
     * @param shown What the rest shows.
     */
    public void setLook(BoardLook board, GearLook shown)
    {
        suit = shown.suit();
        pieces.setSuited(suit != SUIT_PLAIN);
        pieces.getBoard().setLook(board, shown);
    }

    /**
     * Show the surfer of a ride, as it is.
     * 
     * @param ride The ride.
     * @param toLeft <code>true</code> if it goes to the left of the picture.
     */
    public void start(Ride ride, boolean toLeft)
    {
        left = toLeft;
        height.set(ride.getHeight());
        sunk.set(0.0);
        foamed = false;
        spray.start(ride.getPace().getPushes());
        play(FrontPose.of(ride));
        show(0.0, getDone(ride));
    }

    /**
     * Follow the ride for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param ride The ride.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    public void update(double stepSeconds, Ride ride, double scroll)
    {
        height.move(ride.getHeight());
        // a surfer that lies on its board or gets up from it keeps its side
        if (ride.getKind() != RideKind.FACE && pose != FrontPose.POPUP)
        {
            turn(ride.getSideSpeed());
        }
        final FrontPose next = FrontPose.of(ride);
        final boolean free = ride.getManoeuvre().isPresent() || pose.isTimed();
        if (next != pose && (free || poseTime >= FrontTuning.POSE_SECONDS))
        {
            play(next);
        }
        show(stepSeconds, getDone(ride));
        spray.update(stepSeconds, pose, ride, scroll);
    }

    /**
     * Get the part done of the pose the ride owns the time of.
     * 
     * @param ride The ride.
     * @return The part of the take-off, or else of the manoeuvre, from 0 to 1.
     */
    private double getDone(Ride ride)
    {
        return pose == FrontPose.POPUP ? Math.min(1.0, ride.getTime() / FrontTuning.POPUP_SECONDS) : ride.getProgress();
    }

    /**
     * Turn to the side the surfer goes to in the foam or on a swell, where it can go to both.
     * 
     * @param speed The speed to a side, in meters per second, positive to the right of the picture.
     */
    private void turn(double speed)
    {
        final boolean toLeft = speed < 0.0;
        if (toLeft != left && Math.abs(speed) >= FrontTuning.FOAM_TURN)
        {
            left = toLeft;
            play(pose);
        }
    }

    /**
     * Go on for a step once the ride is over.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param end The end of the ride.
     * @param part The part done of the end, from 0 to 1.
     */
    public void finish(double stepSeconds, RideEnd end, double part)
    {
        final FrontPose next = FrontPose.of(end);
        if (next != pose)
        {
            play(next);
        }
        show(stepSeconds, part);
        spray.finish(stepSeconds);
        foamed = end.isInFoam() && part >= COVERED;
        if (isLeaving(end))
        {
            height.approach(1.0, stepSeconds / (OVER * FrontTuning.END_SECONDS));
            sunk.move(FrontTuning.END_SINK * Math.max(0.0, part - OVER) / (1.0 - OVER));
        }
        else
        {
            height.approach(DOWN, DOWN_SPEED * stepSeconds);
        }
    }

    /**
     * Check if a ride ends with the surfer behind the wave.
     * 
     * @param end The end.
     * @return <code>true</code> if so.
     */
    private static boolean isLeaving(RideEnd end)
    {
        return end == RideEnd.BEHIND || end == RideEnd.LEFT || end.isOnSwell();
    }

    /**
     * Take a pose, from its start.
     * 
     * @param next The pose.
     */
    private void play(FrontPose next)
    {
        pose = next;
        poseTime = 0.0;
        fresh = true;
        steps.clear();
    }

    /**
     * Go on with the pose. Its cell is only looked for when it is drawn: a ride seen from above needs no image of this
     * view.
     * 
     * @param stepSeconds The duration of the step, in seconds, 0 for none.
     * @param done The part done of the take-off or of the manoeuvre, from 0 to 1.
     */
    private void show(double stepSeconds, double done)
    {
        poseTime += stepSeconds;
        progress = done;
        if (stepSeconds > 0.0 && !pose.isTimed())
        {
            steps.add(Double.valueOf(stepSeconds));
        }
    }

    /**
     * Bring the animation of the pose to its time, by the same steps as the ride.
     * 
     * @param cells The animation.
     */
    private void follow(Animation cells)
    {
        if (fresh)
        {
            fresh = false;
            animator.play(cells);
        }
        for (final Double step : steps)
        {
            animator.update(step.doubleValue());
        }
        steps.clear();
    }

    /**
     * Get the pose.
     * 
     * @return The pose.
     */
    public FrontPose getPose()
    {
        return pose;
    }

    /**
     * Get the height on the face.
     * 
     * @return The height at the end of the last step, from 0 at the bottom to 1 at the lip, over 1 in the air.
     */
    public double getHeight()
    {
        return height.get();
    }

    /**
     * Get the cell of the sheet shown, which loads the sheet.
     * 
     * @return The cell.
     */
    int getCell()
    {
        final int cell;
        if (pose == FrontPose.CUTBACK)
        {
            final FrontCell shown = FrontCell.getCutback(progress);
            cell = pieces.get(shown.pose()).getAnimation(left != shown.back()).getFrame(shown.index());
        }
        else
        {
            cell = getCell(pieces.get(pose).getAnimation(left));
        }
        return cell;
    }

    /**
     * Get the cell of the pose shown.
     * 
     * @param cells The animation of the pose.
     * @return The cell.
     */
    private int getCell(Animation cells)
    {
        final int cell;
        if (pose.isTimed())
        {
            final int count = cells.getFrameCount();
            cell = cells.getFrame(Math.min(count - 1, (int) (progress * count)));
        }
        else
        {
            follow(cells);
            cell = animator.getFrame();
        }
        return cell;
    }

    /**
     * Check if the surfer is behind the wave, so drawn before it.
     * 
     * @return <code>true</code> once over the lip.
     */
    boolean isBehind()
    {
        return sunk.get() > 0.0;
    }

    /**
     * Check if the ride left the surfer in the foam, that goes over its legs.
     * 
     * @return <code>true</code> if so.
     */
    boolean isInFoam()
    {
        return foamed;
    }

    /**
     * Get the row of the middle of the board.
     * 
     * @param shape The lines of the wave.
     * @param alpha The part of the last step, from 0 to 1.
     * @return The row, in pixels, on a pixel of the frame.
     */
    double getRow(FrontShape shape, double alpha)
    {
        final double row = shape.getSpot(FrontTuning.SURFER, height.get(alpha)) + sunk.get(alpha);
        // as finely as the frame
        return Math.rint(row * FrontTuning.ZOOM) / FrontTuning.ZOOM;
    }

    /**
     * Get the spray of the turns.
     * 
     * @return The spray.
     */
    FrontSpray getSpray()
    {
        return spray;
    }

    /**
     * Draw the surfer with its board.
     * 
     * @param pen What lays the pieces.
     * @param row The row of the middle of the board, in pixels.
     */
    void render(FrontPen pen, double row)
    {
        final SpriteSheet sheet = pieces.get(pose).sheet();
        final int cell = getCell();
        pen.take(sheet, cell);
        lay(pen, sheet, row);
        if (suit != SUIT_PLAIN)
        {
            pen.take(sheet, cell, pieces.getSuit(), suit.getArgb());
            lay(pen, sheet, row);
        }
        pieces.renderBoard(pen, cell, row);
    }

    /**
     * Lay the cell taken at the place of the surfer.
     * 
     * @param pen What lays the pieces.
     * @param sheet The sheet of the surfer.
     * @param row The row of the middle of the board, in pixels.
     */
    private static void lay(FrontPen pen, SpriteSheet sheet, double row)
    {
        pen.lay(FrontTuning.SURFER - (int) sheet.getPivotX(), row - sheet.getPivotY());
    }
}
