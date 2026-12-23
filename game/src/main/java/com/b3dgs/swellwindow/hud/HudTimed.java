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
package com.b3dgs.swellwindow.hud;

import java.util.Optional;

import com.b3dgs.swellwindow.hud.action.HudPass;
import com.b3dgs.swellwindow.hud.action.HudRide;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * The timed action the interface shows: the one of the wave the player is on, or else the one of the broken wave that
 * comes.
 */
final class HudTimed
{
    /** The broken wave. */
    private final HudPass pass = new HudPass();
    /** The wave the player is on. */
    private final HudRide ride = new HudRide();

    /**
     * Create without any gauge.
     */
    HudTimed()
    {
        super();
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The player.
     */
    void update(double stepSeconds, Surfer surfer)
    {
        pass.update(stepSeconds, surfer);
        ride.update(stepSeconds, surfer.getRides());
    }

    /**
     * Get the gauge to draw.
     * 
     * @param panel The place of its panel.
     * @return The gauge, empty for none.
     */
    Optional<HudGauge> getGauge(ScreenArea panel)
    {
        return ride.getAction()
                   .map(action -> HudGauge.of(panel, ride))
                   .or(() -> pass.getGauge().map(shown -> HudGauge.of(panel, pass, shown)));
    }
}
