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

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.input.DeviceEvents;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.sound.SoundTrack;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * A touch screen, that tells its fingers as the one of Android does: the first one is a mouse button too, and a
 * finger lifted keeps its place, out of the frame.
 */
public final class TouchScreen
{
    /** The inbox. */
    private final Inbox inbox = SoundTrack.createInbox();
    /** The device. */
    private final DeviceEvents device = new DeviceEvents(inbox);

    /**
     * Create a screen.
     * 
     * @param input The input it plays.
     */
    public TouchScreen(InputState input)
    {
        device.attach(input);
    }

    /**
     * Put a finger on the screen, or move it.
     * 
     * @param finger The finger.
     * @param x The column.
     * @param y The row.
     */
    public void touch(int finger, double x, double y)
    {
        device.move(finger, x, y);
        if (finger == 0)
        {
            device.press(PointerButton.LEFT);
        }
        inbox.deliverAll();
    }

    /**
     * Put a finger on a button.
     * 
     * @param finger The finger.
     * @param button The button.
     */
    public void touch(int finger, TouchButton button)
    {
        final ScreenArea area = button.getArea();
        touch(finger, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0);
    }

    /**
     * Lift a finger.
     * 
     * @param finger The finger.
     */
    public void lift(int finger)
    {
        device.exit(finger);
        if (finger == 0)
        {
            device.release(PointerButton.LEFT);
        }
        inbox.deliverAll();
    }
}
