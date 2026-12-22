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
package com.b3dgs.swellwindow;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.SpriteSheet;

/**
 * The cell of the sheet that shows the player: the animation of its state in the direction it is shown in, or the frame
 * of the passage between the feet and the board at its progress, forward when entering and backward when exiting. The
 * one place that knows the animations of the sheet.
 */
final class SurferFrames
{
    /** The frame of a dive that is under water. */
    private static final int UNDER = 1;

    /** The animations of each state, by direction. */
    private final Map<SurferState, Map<Facing, Animation>> animations = new EnumMap<>(SurferState.class);
    /** The animation played. */
    private final Animator animator = new Animator();
    /** The state shown. */
    private SurferState state = SurferState.STANDING;
    /** The cell to draw. */
    private int cell;
    /** If that cell is under water. */
    private boolean submerged;

    /**
     * Create the frames, standing.
     * 
     * @param sheet The sheet, with its animations.
     * @param facing The direction shown.
     */
    SurferFrames(SpriteSheet sheet, Facing facing)
    {
        super();
        for (final SurferState each : SurferState.values())
        {
            final Map<Facing, Animation> directions = new EnumMap<>(Facing.class);
            for (final Facing direction : Facing.values())
            {
                directions.put(direction, sheet.getAnimation(getName(each, direction)));
            }
            animations.put(each, directions);
        }
        animator.play(animations.get(state).get(facing));
        cell = animator.getFrame();
    }

    /**
     * Get the name of the animation of a state.
     * 
     * @param state The state.
     * @param facing The direction shown.
     * @return The name in the sheet.
     */
    static String getName(SurferState state, Facing facing)
    {
        final String name = switch (state)
        {
            case STANDING -> "stand";
            case WALKING -> "walk";
            case ENTERING, EXITING -> "enter";
            case FLOATING -> "float";
            case PADDLING -> "paddle";
            case DIVING -> "dive";
            case TUMBLING -> "tumble";
            case BAILING -> "bail";
        };
        // rolled by the wave, the player has no direction
        return state == SurferState.TUMBLING ? name : name + '_' + facing.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param next The state of the player.
     * @param facing The direction shown.
     * @param progress The part done of its transition, from 0 to 1, growing when exiting too.
     * @param speed Its speed, in meters per second.
     * @param under <code>true</code> to stay under water once there in a dive.
     */
    void update(double stepSeconds, SurferState next, Facing facing, double progress, double speed, boolean under)
    {
        final Animation animation = animations.get(next).get(facing);
        if (next.isTransition())
        {
            final int last = animation.getFrameCount() - 1;
            final int index = Math.min(last, (int) (progress * animation.getFrameCount()));
            cell = animation.getFrame(next == SurferState.ENTERING ? index : last - index);
        }
        else
        {
            if (next == state)
            {
                // a turn goes on with the same frame, in the other direction
                animator.replace(animation);
                animator.update(under && isUnder() ? 0.0 : stepSeconds * getPace(next, speed));
            }
            else
            {
                animator.play(animation);
            }
            cell = animator.getFrame();
        }
        state = next;
        submerged = next == SurferState.DIVING && cell == animation.getFrame(UNDER);
    }

    /**
     * Check if the cell shows the player under water.
     * 
     * @return <code>true</code> in the middle of a dive.
     */
    boolean isUnder()
    {
        return submerged;
    }

    /**
     * Get the pace of the animation of a state. The steps follow the sand, so the feet do not slide, and a move against
     * a limit makes none.
     * 
     * @param state The state.
     * @param speed The speed, in meters per second.
     * @return The part of the time of the step to play, from 0 to 1.
     */
    private static double getPace(SurferState state, double speed)
    {
        double pace = 1.0;
        if (state == SurferState.WALKING)
        {
            pace = Math.min(1.0, speed / Tuning.PLAYER_WALK_SPEED);
        }
        else if (state == SurferState.PADDLING && speed <= 0.0)
        {
            pace = 0.0;
        }
        return pace;
    }

    /**
     * Get the cell to draw.
     * 
     * @return The cell of the sheet.
     */
    int getCell()
    {
        return cell;
    }
}
