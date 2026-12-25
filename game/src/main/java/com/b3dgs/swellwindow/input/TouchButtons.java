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
package com.b3dgs.swellwindow.input;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The fingers on the screen: those on a {@link TouchButton}, and the one that leads the player. A finger belongs to the
 * button it landed on until it is lifted, even if it slides out of it; any other one leads, the first landed as long as
 * it stays. The buttons are there only while the player is in the water, on a device without a keyboard. With one, the
 * pointer is a mouse, which leads while its button is held. On the sand, a small button in the upper right corner asks
 * to end the session, for the fingers and for the mouse.
 */
public final class TouchButtons
{
    /** No finger. */
    public static final int NONE = -1;
    /** The place of the button that ends the session. */
    public static final ScreenArea LEAVE =
            new ScreenArea(Tuning.VIEW_WIDTH - ScreenTuning.HUD_MARGIN - ScreenTuning.SCREEN_LEAVE_BUTTON,
                           ScreenTuning.HUD_MARGIN,
                           ScreenTuning.SCREEN_LEAVE_BUTTON,
                           ScreenTuning.SCREEN_LEAVE_BUTTON);
    /** The pointer of the mouse, and of the first finger, which is a button of the bindings too. */
    private static final int FIRST = 0;

    /** The input of the player. */
    private final InputState input;
    /** The finger on each button held. */
    private final Map<TouchButton, Integer> held = new EnumMap<>(TouchButton.class);
    /** The buttons pressed in the step. */
    private final Map<TouchButton, Integer> pressed = new EnumMap<>(TouchButton.class);
    /** The fingers on the screen at the last step. */
    private final boolean[] down = new boolean[InputState.POINTERS];
    /** Tells if the player has no key. */
    private BooleanSupplier touch = () -> false;
    /** If the player has a touch screen and no keyboard. */
    private boolean fingers;
    /** If the buttons are there. */
    private boolean shown;
    /** The finger that leads. */
    private int leader = NONE;
    /** If the session can be ended. */
    private boolean leavable;
    /** If the button that ends the session is there. */
    private boolean leaveShown;
    /** If the button that ends the session was pressed in the step. */
    private boolean leavePressed;
    /** The finger on the button that ends the session. */
    private int leaver = NONE;

    /**
     * Create the buttons, for a player with a keyboard.
     * 
     * @param input The input of the player, advanced at each step before {@link #update(boolean)}.
     */
    public TouchButtons(InputState input)
    {
        super();
        this.input = input;
    }

    /**
     * Set what tells if the player has no key.
     * 
     * @param touch <code>true</code> without a keyboard, asked at each step.
     */
    public void setTouch(BooleanSupplier touch)
    {
        this.touch = touch;
    }

    /**
     * Let the player end the session with a button on the sand. There is none before.
     */
    public void allowLeave()
    {
        leavable = true;
    }

    /**
     * Read the fingers of the step.
     * 
     * @param inWater <code>true</code> if the player is in the water.
     */
    public void update(boolean inWater)
    {
        fingers = touch.getAsBoolean();
        shown = fingers && inWater;
        leaveShown = leavable && !inWater;
        leavePressed = false;
        pressed.clear();
        for (int pointer = 0; pointer < down.length; pointer++)
        {
            final boolean landed = isLanded(pointer);
            down[pointer] = isOn(pointer);
            if (landed || !down[pointer])
            {
                forget(pointer);
            }
            if (landed)
            {
                press(pointer);
            }
        }
        if (fingers)
        {
            lead();
        }
        else
        {
            leader = isFree(FIRST) ? FIRST : NONE;
        }
    }

    /**
     * Check if a finger is on the screen. The first one, and the mouse, are known by their button too.
     * 
     * @param pointer The finger.
     * @return <code>true</code> if on the screen.
     */
    private boolean isOn(int pointer)
    {
        return input.isPointerInside(pointer) && (pointer != FIRST || input.isDown(Controls.POINT));
    }

    /**
     * Check if a finger landed in the step. The engine tells it for the first one, even if it is already lifted; for
     * the others, it is on the screen and was not.
     * 
     * @param pointer The finger.
     * @return <code>true</code> if landed.
     */
    private boolean isLanded(int pointer)
    {
        return pointer == FIRST ? input.wasPressed(Controls.POINT) : isOn(pointer) && !down[pointer];
    }

    /**
     * Take a finger off the buttons.
     * 
     * @param pointer The finger.
     */
    private void forget(int pointer)
    {
        held.values().remove(Integer.valueOf(pointer));
        if (leaver == pointer)
        {
            leaver = NONE;
        }
    }

    /**
     * Press what is there under a finger that landed.
     * 
     * @param pointer The finger.
     */
    private void press(int pointer)
    {
        if (shown)
        {
            pressButton(pointer);
        }
        else if (leaveShown)
        {
            pressLeave(pointer);
        }
    }

    /**
     * Press the button of the water under a finger that landed.
     * 
     * @param pointer The finger.
     */
    private void pressButton(int pointer)
    {
        for (final TouchButton button : TouchButton.values())
        {
            if (button.isAt(input.getPointerX(pointer), input.getPointerY(pointer)))
            {
                pressed.put(button, Integer.valueOf(pointer));
                if (down[pointer])
                {
                    held.put(button, Integer.valueOf(pointer));
                }
            }
        }
    }

    /**
     * Press the button that ends the session if it is under a finger that landed.
     * 
     * @param pointer The finger.
     */
    private void pressLeave(int pointer)
    {
        final ScreenArea near = LEAVE.inset(-ScreenTuning.HUD_BUTTON_GAP / 2);
        if (near.contains(input.getPointerX(pointer), input.getPointerY(pointer)))
        {
            leavePressed = true;
            leaver = down[pointer] ? pointer : NONE;
        }
    }

    /**
     * Find the finger that leads: the same one as long as it stays, else the first that is on no button.
     */
    private void lead()
    {
        if (leader == NONE || !isFree(leader))
        {
            leader = NONE;
            for (int pointer = down.length - 1; pointer >= 0; pointer--)
            {
                leader = isFree(pointer) ? pointer : leader;
            }
        }
    }

    /**
     * Check if a finger is on the screen and on no button.
     * 
     * @param pointer The finger.
     * @return <code>true</code> if it can lead.
     */
    private boolean isFree(int pointer)
    {
        return down[pointer] && pointer != leaver && !held.containsValue(Integer.valueOf(pointer));
    }

    /**
     * Check if the player leads with its fingers.
     * 
     * @return <code>true</code> on a device without a keyboard.
     */
    public boolean isTouch()
    {
        return fingers;
    }

    /**
     * Check if the buttons are there.
     * 
     * @return <code>true</code> if they can be pressed, and have to be drawn.
     */
    public boolean isShown()
    {
        return shown;
    }

    /**
     * Check if the button that ends the session is there.
     * 
     * @return <code>true</code> if it can be pressed, and has to be drawn.
     */
    public boolean isLeaveShown()
    {
        return leaveShown;
    }

    /**
     * Check if the button that ends the session went down in the step.
     * 
     * @return <code>true</code> if a finger or the mouse landed on it.
     */
    public boolean wasLeavePressed()
    {
        return leavePressed;
    }

    /**
     * Check if a button went down in the step.
     * 
     * @param button The button.
     * @return <code>true</code> if a finger landed on it.
     */
    public boolean wasPressed(TouchButton button)
    {
        return pressed.containsKey(button);
    }

    /**
     * Check if a button is held.
     * 
     * @param button The button.
     * @return <code>true</code> if a finger that landed on it is still on the screen.
     */
    public boolean isHeld(TouchButton button)
    {
        return held.containsKey(button);
    }

    /**
     * Get the pointer that leads the player.
     * 
     * @return The pointer of the input, {@link #NONE} if none.
     */
    public int getLeader()
    {
        return leader;
    }
}
