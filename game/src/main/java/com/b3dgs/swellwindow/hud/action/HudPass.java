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
package com.b3dgs.swellwindow.hud.action;

import java.util.Optional;

import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The timed action the interface shows: the one of the wave that comes, then how it ended for {@link
 * ScreenTuning#HUD_RESULT_SECONDS}, its cursor where it was pressed.
 */
public final class HudPass
{
    /** The gauge shown, <code>null</code> for none. */
    private TimedAction gauge;
    /** If its wave is too strong for a duck dive. */
    private boolean strong;
    /** How it ended, <code>null</code> while it runs. */
    private HudResult result;
    /** Time left to show it, in seconds. */
    private double left;
    /** The last wave met. */
    private Optional<PaddleResult> last = Optional.empty();

    /**
     * Create without any gauge.
     */
    public HudPass()
    {
        super();
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The player.
     */
    public void update(double stepSeconds, Surfer surfer)
    {
        final Optional<TimedAction> running = surfer.getGauge();
        final Optional<PaddleResult> pass = surfer.getLastPass();
        final boolean open = gauge != null && (result == null || result == HudResult.TOO_EARLY);
        left -= stepSeconds;
        if (running.isPresent())
        {
            gauge = running.get();
            strong = surfer.isWaveTooStrong();
            result = gauge.getState() == TimedState.FAILED ? HudResult.TOO_EARLY : null;
            left = ScreenTuning.HUD_RESULT_SECONDS;
        }
        else if (open && !pass.equals(last))
        {
            end(pass.filter(PaddleResult::isPassed).isPresent());
        }
        else if (result == null || left <= 0.0)
        {
            // the wave did not come broken after all, or the player had the time to read
            gauge = null;
            result = null;
        }
        last = pass;
    }

    /**
     * Tell how the action ended.
     * 
     * @param passed <code>true</code> if the wave is passed.
     */
    private void end(boolean passed)
    {
        left = ScreenTuning.HUD_RESULT_SECONDS;
        if (passed)
        {
            result = HudResult.of(gauge, strong);
        }
        else if (result == null)
        {
            result = HudResult.MISSED;
        }
    }

    /**
     * Get the gauge to show.
     * 
     * @return The gauge, empty for none.
     */
    public Optional<TimedAction> getGauge()
    {
        return Optional.ofNullable(gauge);
    }

    /**
     * Check if the wave is too strong for a duck dive.
     * 
     * @return <code>true</code> if the press throws the board away.
     */
    public boolean isStrong()
    {
        return strong;
    }

    /**
     * Get how the action ended.
     * 
     * @return The result, empty while a press can still pass the wave.
     */
    public Optional<HudResult> getResult()
    {
        return Optional.ofNullable(result);
    }
}
