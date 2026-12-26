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

import com.b3dgs.swellwindow.others.OtherEvent;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * What the interface tells about the other surfers: whose wave it is, and what happened between them and the player.
 */
final class HudOthers
{
    /**
     * Get the hint to give now.
     * 
     * @param scene The scene.
     * @return The hint, empty for nothing to tell.
     */
    static Optional<HudHint> getHint(FirstScene scene)
    {
        final Others others = scene.getPlayer().getOthers();
        return others.getMemory()
                     .getLast(ScreenTuning.HUD_HINT_SECONDS)
                     .map(HudOthers::getHint)
                     .or(() -> others.getFirst().map(first -> HudHint.PRIORITY));
    }

    /**
     * Get the hint of an event.
     * 
     * @param event The event.
     * @return The hint.
     */
    private static HudHint getHint(OtherEvent event)
    {
        return switch (event)
        {
            case SUFFERED -> HudHint.STOLEN;
            case ROBBED -> HudHint.ROBBED;
            case GIVEN -> HudHint.GIVEN;
        };
    }

    /**
     * Check if the wave the player is about to be called for belongs to another surfer. A foam belongs to nobody.
     * 
     * @param scene The scene.
     * @return <code>true</code> if so.
     */
    static boolean isTaken(FirstScene scene)
    {
        final LineupSpot spot = scene.getPlayer().getSpot();
        return spot.isCalled() && scene.getPlayer().getOthers().getFirst().isPresent();
    }

    /**
     * Private constructor.
     */
    private HudOthers()
    {
        throw new UnsupportedOperationException();
    }
}
