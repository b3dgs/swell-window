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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * What the board leaves on the water in a ride: the pieces of its trail, laid one after the other and fading where they
 * are, and the sprays of its turns. The names are those of the animations of {@code ride/wake.json}.
 */
final class RideWake
{
    /** Way from a piece of the trail to the next one along a main direction, in pixels. */
    private static final double STEP = 16.0;
    /** Way from a piece to the next one on each axis of a diagonal, in pixels. */
    private static final double STEP_DIAGONAL = 12.0;
    /** Way from the middle of the board to the last piece, in pixels, on each axis. */
    private static final double BEHIND = 12.0;
    /** Way from the middle of the board to the middle of a spray, in pixels: its foot is on the rail. */
    private static final double SPRAY = 12.0;
    /** Time a piece stays, in seconds: the one of its animation. */
    static final double TRAIL_SECONDS = 1.4;
    /** Time a spray stays, in seconds: the one of its animation. */
    static final double SPRAY_SECONDS = 0.32;

    /** What is on the water, the oldest first: no ArrayDeque, its removeIf reads past its end in a page (TeaVM). */
    private final List<Piece> pieces = new ArrayList<>();
    /** The way since the last piece of the trail, in meters. */
    private double way = STEP;
    /** If the next piece is the second one of the two. */
    private boolean second;
    /** The stance of the last step, <code>null</code> for none. */
    private RideStance last;
    /** The time since the last spray, in seconds. */
    private double sprayed;
    /** The time since the start, in seconds. */
    private double time;

    /**
     * Create without anything on the water.
     */
    RideWake()
    {
        super();
    }

    /**
     * Get the side of the screen a stance throws its spray to: the one it does not lean to.
     * 
     * @param stance The stance.
     * @param facing The direction the board goes.
     * @return The side, <code>null</code> without any spray.
     */
    static Facing getSpray(RideStance stance, Facing facing)
    {
        final double angle = Math.toRadians(facing.getAngle());
        // to the left of the way it goes
        final double x = -StrictMath.sin(angle);
        final double y = StrictMath.cos(angle);
        return switch (stance)
        {
            case TOP -> Facing.UP;
            case LEAN_IN -> toMain(x, y);
            case LEAN_OUT -> toMain(-x, -y);
            default -> null;
        };
    }

    /**
     * Get the main direction the closest to a vector, up or down for a diagonal.
     * 
     * @param x The part alongshore.
     * @param y The part toward the ocean.
     * @return The direction.
     */
    private static Facing toMain(double x, double y)
    {
        final Facing main;
        if (Math.abs(y) > 1.0 / 2.0)
        {
            main = y > 0.0 ? Facing.UP : Facing.DOWN;
        }
        else
        {
            main = x > 0.0 ? Facing.RIGHT : Facing.LEFT;
        }
        return main;
    }

    /**
     * Follow the board for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The surfer.
     * @param facing The direction shown.
     * @param stance The stance shown, <code>null</code> for none.
     */
    void update(double stepSeconds, Surfer surfer, Facing facing, RideStance stance)
    {
        final boolean riding = surfer.getState() == SurferState.RIDING;
        update(stepSeconds, new Foot(surfer.getX(), surfer.getY(), surfer.getSpeed()), facing, riding ? stance : null);
    }

    /**
     * Follow any surfer.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param foot Where it is.
     * @param facing The direction shown.
     * @param stance The stance shown, <code>null</code> for one that does not ride.
     */
    void update(double stepSeconds, Foot foot, Facing facing, RideStance stance)
    {
        time += stepSeconds;
        pieces.removeIf(piece -> getAge(piece) >= piece.seconds());
        if (stance != null && stance != RideStance.AIR)
        {
            way += foot.speed() * stepSeconds;
            lay(foot, facing);
            throwSpray(stepSeconds, foot, facing, stance);
        }
        else
        {
            way = STEP;
        }
        last = stance;
    }

    /**
     * Lay a piece of the trail when the board has gone far enough from the last one.
     * 
     * @param foot Where the surfer is.
     * @param facing The direction shown.
     */
    private void lay(Foot foot, Facing facing)
    {
        final int ahead = getSign(StrictMath.cos(Math.toRadians(facing.getAngle())));
        final int up = getSign(StrictMath.sin(Math.toRadians(facing.getAngle())));
        final double step = ahead != 0 && up != 0 ? STEP_DIAGONAL * Math.sqrt(2.0) : STEP;
        if (way * Tuning.VIEW_SCALE >= step)
        {
            way = 0.0;
            pieces.add(new Piece((second ? "trail-2_" : "trail-1_") + facing.name().toLowerCase(Locale.ROOT),
                                 foot.x() - ahead * BEHIND / Tuning.VIEW_SCALE,
                                 foot.y() - up * BEHIND / Tuning.VIEW_SCALE,
                                 TRAIL_SECONDS,
                                 time));
            second = !second;
        }
    }

    /**
     * Get the sign of a part of a direction.
     * 
     * @param part The part, from -1 to 1.
     * @return -1, 0 or 1.
     */
    private static int getSign(double part)
    {
        return (int) Math.round(part);
    }

    /**
     * Throw the spray of a turn when it starts, and again as long as it lasts.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param foot Where the surfer is.
     * @param facing The direction shown.
     * @param stance The stance shown.
     */
    private void throwSpray(double stepSeconds, Foot foot, Facing facing, RideStance stance)
    {
        sprayed += stepSeconds;
        final Facing side = getSpray(stance, facing);
        if (side != null && (stance != last || sprayed >= RideTuning.VIEW_SPRAY_SECONDS))
        {
            sprayed = 0.0;
            final double angle = Math.toRadians(side.getAngle());
            pieces.add(new Piece("spray_" + side.name().toLowerCase(Locale.ROOT),
                                 foot.x() + StrictMath.cos(angle) * SPRAY / Tuning.VIEW_SCALE,
                                 foot.y() + StrictMath.sin(angle) * SPRAY / Tuning.VIEW_SCALE,
                                 SPRAY_SECONDS,
                                 time));
        }
    }

    /**
     * Get the age of a piece.
     * 
     * @param piece The piece.
     * @return The time since it was laid, in seconds.
     */
    double getAge(Piece piece)
    {
        return time - piece.birth();
    }

    /**
     * Get what is on the water.
     * 
     * @return The pieces, the oldest first, to read only.
     */
    Collection<Piece> getPieces()
    {
        return Collections.unmodifiableCollection(pieces);
    }

    /**
     * Where a surfer is on the water.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param speed The speed, in meters per second.
     */
    record Foot(double x, double y, double speed)
    {
        // Values only.
    }

    /**
     * A piece of the trail or a spray, that stays where it is.
     * 
     * @param name The name of its animation in the sheet of the wake.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param seconds The time it stays, in seconds.
     * @param birth The time of the wake it was laid at, in seconds.
     */
    record Piece(String name, double x, double y, double seconds, double birth)
    {
        // Values only.
    }
}
