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

import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * What a timed press does, as the interface names it: its icon and its text.
 */
public enum HudAction
{
    /** A dive under a broken wave. */
    DIVE(ScreenSheet.ICONS),
    /** A roll under a broken wave, with a board too long to dive: the same rules under another name. */
    TURTLE_ROLL(ScreenSheet.ICONS),
    /** A dive under a broken wave, without any board. */
    SWIM(ScreenSheet.ICONS),
    /** The board thrown away under a wave too strong. */
    BAIL(ScreenSheet.ICONS),
    /** The strokes for a wave, before it can lift the surfer. */
    PADDLE(ScreenSheet.ICONS),
    /** Getting to the feet. */
    TAKE_OFF(ScreenSheet.RIDE),
    /** {@link Manoeuvre#BOTTOM_TURN}. */
    BOTTOM_TURN,
    /** {@link Manoeuvre#CUTBACK}. */
    CUTBACK,
    /** {@link Manoeuvre#CARVE}. */
    CARVE,
    /** {@link Manoeuvre#SNAP}. */
    SNAP,
    /** {@link Manoeuvre#FLOATER}. */
    FLOATER,
    /** {@link Manoeuvre#TUBE}. */
    TUBE,
    /** {@link Manoeuvre#AERIAL}. */
    AERIAL;

    /** The sheet of its icon. */
    private final ScreenSheet sheet;
    /** The key of its text, without its name. */
    private final String group;

    /**
     * Create a manoeuvre.
     */
    HudAction()
    {
        sheet = ScreenSheet.RIDE;
        group = "manoeuvre.";
    }

    /**
     * Create the action of a wave that comes.
     * 
     * @param sheet The sheet of its icon.
     */
    HudAction(ScreenSheet sheet)
    {
        this.sheet = sheet;
        group = "gauge.";
    }

    /**
     * Get what the timed press does under the broken wave that comes to a player, by its board.
     * 
     * @param surfer The player.
     * @return The action.
     */
    static HudAction ofPass(Surfer surfer)
    {
        final GearUse gear = surfer.getGear();
        final HudAction action;
        if (!gear.hasBoard())
        {
            action = SWIM;
        }
        else if (surfer.isWaveTooStrong())
        {
            action = BAIL;
        }
        else
        {
            action = gear.getSet().getBoard().filter(Board::isRolled).isPresent() ? TURTLE_ROLL : DIVE;
        }
        return action;
    }

    /**
     * Get the action of a manoeuvre.
     * 
     * @param manoeuvre The manoeuvre.
     * @return The action of the same name.
     */
    public static HudAction of(Manoeuvre manoeuvre)
    {
        return valueOf(manoeuvre.name());
    }

    /**
     * Get what the timed press does for a player now.
     * 
     * @param surfer The player.
     * @return The action: the one of the wave it is on, or else the one of the broken wave.
     */
    public static HudAction of(Surfer surfer)
    {
        final HudAction action;
        if (surfer.getState().isOnWave())
        {
            action = surfer.getRides().getRide().flatMap(Ride::getOffer).map(HudAction::of).orElse(TAKE_OFF);
        }
        else
        {
            action = ofPass(surfer);
        }
        return action;
    }

    /**
     * Get the sheet of its icon.
     * 
     * @return The sheet.
     */
    public ScreenSheet getSheet()
    {
        return sheet;
    }

    /**
     * Get the name of its icon in the sheet.
     * 
     * @return The name.
     */
    public String getIcon()
    {
        // there is one drawing for every way under a wave
        return ScreenTexts.id(this == TURTLE_ROLL || this == SWIM ? DIVE : this);
    }

    /**
     * Get the key of its text.
     * 
     * @return The key.
     */
    public String getKey()
    {
        return group + ScreenTexts.id(this);
    }

    /**
     * Check if the press throws the board away, which is told in another color.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isStrong()
    {
        return this == BAIL;
    }
}
