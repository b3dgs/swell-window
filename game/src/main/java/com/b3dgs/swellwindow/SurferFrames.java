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
import java.util.Map;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.SpriteSheet;

/**
 * The cell of the sheet that shows the player: the animation of the state, or the frame of the passage between the feet
 * and the board at its progress, forward when entering and backward when exiting. The one place that knows the
 * animations of the sheet.
 */
final class SurferFrames
{
    /** The animation from the feet to the board. */
    private static final String ENTER = "enter";

    /** The animation of each state out of a transition. */
    private final Map<SurferState, Animation> animations = new EnumMap<>(SurferState.class);
    /** The frames from the feet to the board. */
    private final Animation entry;
    /** The animation played. */
    private final Animator animator = new Animator();
    /** The state shown. */
    private SurferState state = SurferState.STANDING;
    /** The cell to draw. */
    private int cell;

    /**
     * Create the frames, standing.
     * 
     * @param sheet The sheet, with its animations.
     */
    SurferFrames(SpriteSheet sheet)
    {
        super();
        animations.put(SurferState.STANDING, sheet.getAnimation("stand"));
        animations.put(SurferState.WALKING, sheet.getAnimation("walk"));
        animations.put(SurferState.FLOATING, sheet.getAnimation("float"));
        animations.put(SurferState.PADDLING, sheet.getAnimation("paddle"));
        entry = sheet.getAnimation(ENTER);
        animator.play(animations.get(state));
        cell = animator.getFrame();
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param next The state of the player.
     * @param progress The part done of its transition, from 0 to 1, growing when exiting too.
     * @param speed Its speed, in meters per second.
     */
    void update(double stepSeconds, SurferState next, double progress, double speed)
    {
        if (next.isTransition())
        {
            final int last = entry.getFrameCount() - 1;
            final int index = Math.min(last, (int) (progress * entry.getFrameCount()));
            cell = entry.getFrame(next == SurferState.ENTERING ? index : last - index);
        }
        else
        {
            if (next == state)
            {
                animator.update(stepSeconds * getPace(next, speed));
            }
            else
            {
                animator.play(animations.get(next));
            }
            cell = animator.getFrame();
        }
        state = next;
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
