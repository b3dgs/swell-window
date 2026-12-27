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

import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * What the interface tells the player in words, the most urgent first. Each shows once in a session, except those that
 * stay as long as they are true: the exhaustion, a board lost, the danger zone of the breath, the limits of the sea,
 * and the way to the sea of the first session.
 */
public enum HudHint
{
    /** No endurance left. */
    EXHAUSTED(null),
    /** The board is broken. */
    BROKEN(null),
    /** The board waits on the shore. */
    SWIM(null),
    /** The breath is in its danger zone. */
    BREATHLESS(null),
    /** The player is over the limit of the open sea, that brings it back. */
    OUT(null),
    /** The player is at an end of the beach. */
    END(null),
    /** A wave too strong comes. */
    BAIL(TouchButton.ACT),
    /** A wave to dive under comes. */
    DIVE(TouchButton.ACT),
    /** The breath gets short. */
    BREATH(null),
    /** The player paddles for a wave that is still to come. */
    TAP(TouchButton.PADDLE),
    /** The wave paddled for lifts the player. */
    TAKE_OFF(TouchButton.ACT, ScreenSheet.RIDE),
    /** Another surfer took the wave of the player: what to do behind it. */
    STOLEN(null, ScreenSheet.RIDE),
    /** The player took the wave of another surfer: what it costs. */
    ROBBED(null, ScreenSheet.RIDE),
    /** A manoeuvre was done with less burst than it costs. */
    WEAK(null),
    /** A section offers a manoeuvre. */
    MANOEUVRE(TouchButton.ACT, ScreenSheet.RIDE),
    /** The player rides. */
    RIDE(null, ScreenSheet.RIDE),
    /** The player rides in the foam. */
    FOAM_RIDE(null, ScreenSheet.RIDE),
    /** The player rides a swell that does not break. */
    SWELL_RIDE(null, ScreenSheet.RIDE),
    /** The other view of the ride. */
    VIEW(TouchButton.PADDLE),
    /** A swell passed under the player, whose board floats too little for it. */
    SMALL_BOARD(null, ScreenSheet.RIDE),
    /** A wave passed under the player that paddled for it. */
    UNDER(null, ScreenSheet.RIDE),
    /** A wave broke on the player that paddled for it. */
    BROKE(null, ScreenSheet.RIDE),
    /** The first wave ridden that closed at once. */
    CLOSED(null, ScreenSheet.RIDE),
    /** Another surfer has a better right to the wave that comes. */
    PRIORITY(null, ScreenSheet.RIDE),
    /** The player left its wave to another surfer: it makes peace. */
    GIVEN(null, ScreenSheet.RIDE),
    /** The moment to paddle for a wave. */
    CATCH(TouchButton.PADDLE),
    /** A swell comes that the board of the player can ride before it breaks. */
    SWELL(TouchButton.PADDLE),
    /** A foam too big to be ridden. */
    BIG_FOAM(null),
    /** The player is too cold. */
    COLD(null),
    /** The player is too hot. */
    HOT(null),
    /** The player is beyond the break. */
    LINEUP(null, ScreenSheet.RIDE),
    /** The marks of the other peaks show. */
    PEAKS(null, ScreenSheet.RIDE),
    /** The far view, for a player beyond the break. */
    LOOK(TouchButton.PADDLE),
    /** The same on a touch screen. */
    LOOK_TOUCH(null),
    /** The waves break farther out than the player can go. */
    FAR(null),
    /** No burst left. */
    WINDED(null),
    /** The player paddles. */
    SPRINT(TouchButton.PADDLE),
    /** A foam that can be ridden comes. */
    FOAM(TouchButton.PADDLE),
    /** Little endurance left. */
    REST(null),
    /** The mark of the endurance came down. */
    WORN(null),
    /** The spot seen from the sand. */
    LOOKOUT(TouchButton.PADDLE),
    /** The same on a touch screen. */
    LOOKOUT_TOUCH(TouchButton.PADDLE),
    /** How to look along the coast and to come back from there. */
    LOOKOUT_LEAVE(TouchButton.PADDLE),
    /** The same on a touch screen. */
    LOOKOUT_LEAVE_TOUCH(TouchButton.PADDLE),
    /** What the compass tells, in the first session of a game. */
    COMPASS(null),
    /** The player is on the sand for the first time in a game, with a keyboard. */
    WALK(null),
    /** The same on a touch screen. */
    WALK_TOUCH(null);

    /** The button to press, <code>null</code> for none. */
    private final TouchButton button;
    /** The sheet of its icon. */
    private final ScreenSheet sheet;

    /**
     * Create a hint whose icon is one of the screens.
     * 
     * @param button The button to press, <code>null</code> for none.
     */
    HudHint(TouchButton button)
    {
        this(button, ScreenSheet.ICONS);
    }

    /**
     * Create a hint.
     * 
     * @param button The button to press, <code>null</code> for none.
     * @param sheet The sheet of its icon.
     */
    HudHint(TouchButton button, ScreenSheet sheet)
    {
        this.button = button;
        this.sheet = sheet;
    }

    /**
     * Check if the hint is worth reading in a state of the player: on a wave, only what helps there is; elsewhere, not
     * what only a wave asks.
     * 
     * @param state The state.
     * @return <code>true</code> if so.
     */
    boolean isFor(SurferState state)
    {
        return switch (this)
        {
            case EXHAUSTED, BROKEN, SWIM, ROBBED -> true;
            case WALK, WALK_TOUCH, LOOKOUT, LOOKOUT_TOUCH, LOOKOUT_LEAVE, LOOKOUT_LEAVE_TOUCH -> !state.isInWater();
            case TAP, TAKE_OFF -> state == SurferState.CHASING;
            case RIDE, FOAM_RIDE, SWELL_RIDE, MANOEUVRE, WEAK, VIEW, STOLEN -> state == SurferState.RIDING;
            case CATCH, SWELL, BIG_FOAM, FOAM, LINEUP, PEAKS, LOOK, LOOK_TOUCH, FAR, GIVEN -> state.isAfloat();
            case PRIORITY -> state.isAfloat() || state == SurferState.CHASING;
            default -> !state.isOnWave();
        };
    }

    /**
     * Check if the hint helps in a ride.
     * 
     * @param kind What is ridden, a face out of any ride.
     * @return <code>true</code> if so, or if the hint is not of one of both.
     */
    boolean isForRide(RideKind kind)
    {
        return switch (this)
        {
            case RIDE, MANOEUVRE, WEAK -> kind == RideKind.FACE;
            case FOAM_RIDE -> kind == RideKind.FOAM;
            case SWELL_RIDE -> kind == RideKind.SWELL;
            default -> true;
        };
    }

    /**
     * Get the button to press.
     * 
     * @return The button, or the key that does the same, empty for none.
     */
    Optional<TouchButton> getButton()
    {
        return Optional.ofNullable(button);
    }

    /**
     * Check if a hint is told only to a player with a touch screen, the button of the screen in place of the key.
     * 
     * @return <code>true</code> if so.
     */
    boolean isTouch()
    {
        return this == LOOKOUT_TOUCH || this == LOOKOUT_LEAVE_TOUCH;
    }

    /**
     * Get the end of the key of the text of the key to press.
     * 
     * @return The name of what it does, for a hint with a button.
     */
    String getKey()
    {
        return ScreenTexts.id(switch (this)
        {
            case VIEW, LOOK -> this;
            // the key that changes the view of a ride changes the one of the beach
            case LOOKOUT, LOOKOUT_LEAVE -> VIEW;
            default -> button;
        });
    }

    /**
     * Get the sheet of its icon.
     * 
     * @return The sheet.
     */
    ScreenSheet getSheet()
    {
        return sheet;
    }

    /**
     * Get the name of its icon, the one of its button on a touch screen.
     * 
     * @return The name.
     */
    String getIcon()
    {
        final HudAction action = this == MANOEUVRE ? HudAction.BOTTOM_TURN : HudAction.TAKE_OFF;
        return sheet == ScreenSheet.RIDE ? action.getIcon() : getScreenIcon();
    }

    /**
     * Get the name of its icon among those of the screens.
     * 
     * @return The name.
     */
    private String getScreenIcon()
    {
        return switch (this)
        {
            case EXHAUSTED, REST, WORN, WINDED, WEAK, BREATH, BREATHLESS -> getBodyIcon();
            case BAIL, BROKEN, SWIM -> "bail";
            case DIVE -> "dive";
            case COLD, HOT -> "water-temperature";
            case BIG_FOAM, FAR -> "swell-height";
            case OUT -> "arrow-south";
            case VIEW, LOOK, LOOK_TOUCH, END -> "waves";
            case WALK, WALK_TOUCH, COMPASS, LOOKOUT, LOOKOUT_TOUCH, LOOKOUT_LEAVE, LOOKOUT_LEAVE_TOUCH -> getSandIcon();
            default -> HudStyle.PADDLE;
        };
    }

    /**
     * Get the name of the icon of a hint told on the sand.
     * 
     * @return The name of the cell.
     */
    private String getSandIcon()
    {
        return switch (this)
        {
            case WALK, WALK_TOUCH -> "arrow-north";
            case COMPASS -> "compass";
            default -> "look";
        };
    }

    /**
     * Get the name of the icon of a hint about the energies or the breath.
     * 
     * @return The name, the one of its bar.
     */
    private String getBodyIcon()
    {
        return switch (this)
        {
            case WINDED, WEAK -> "energy";
            case BREATH, BREATHLESS -> "breath";
            default -> "endurance";
        };
    }
}
