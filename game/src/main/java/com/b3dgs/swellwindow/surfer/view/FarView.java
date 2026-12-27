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

import com.b3dgs.swellwindow.common.Curve;

/**
 * How far the view is open on the open sea. Asked for, it opens, stays so for a few seconds and closes by itself, on a
 * curve that is slow at both ends. Asked for again, it stays for as long again.
 */
public final class FarView
{
    /** How open the view is, from 0 to 1. */
    private final ViewEase open = new ViewEase(0.0);
    /** Time left before it closes once it is open, in seconds. */
    private double left;

    /**
     * Create a closed view.
     */
    FarView()
    {
        super();
    }

    /**
     * Open the view, or keep it open for as long again.
     */
    void open()
    {
        open.go(1.0, FarTuning.FAR_OPEN_SECONDS);
        left = FarTuning.FAR_HOLD_SECONDS;
    }

    /**
     * Close the view. Nothing if it is closed, or closes already.
     * 
     * @param seconds The time it takes, in seconds.
     */
    void close(double seconds)
    {
        open.go(0.0, seconds);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        if (open.getValue() >= 1.0)
        {
            left -= stepSeconds;
            if (left <= 0.0)
            {
                close(FarTuning.FAR_CLOSE_SECONDS);
            }
        }
        open.update(stepSeconds);
    }

    /**
     * Get how open the view is.
     * 
     * @return The part of the way, from 0 for the view of every step to 1.
     */
    public double getPart()
    {
        return Curve.clamp(open.getValue(), 0.0, 1.0);
    }

    /**
     * Check if the view is asked for: it opens, or it is open.
     * 
     * @return <code>true</code> until it closes.
     */
    public boolean isAsked()
    {
        return open.getTarget() > 0.0;
    }
}
