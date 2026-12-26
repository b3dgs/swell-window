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
package com.b3dgs.swellwindow.ui;

/**
 * The numbers of the interface: those of the session, {@code HUD_}, and those of the screens, {@code SCREEN_}.
 */
public final class ScreenTuning
{
    /**
     * Space between the interface and the edges of the frame, in pixels (REQ-13; added by the paddle-out run,
     * PROPOSED).
     */
    public static final int HUD_MARGIN = 16;
    /**
     * Steps of the ring of a gauge of the body from empty to full, the drawings of ui/rings (REQ-17; added by the coast
     * run, PROPOSED).
     */
    public static final int HUD_RING_STEPS = 70;
    /**
     * Part of the tank under which the gauge of the energy warns, from 0 to 1 (REQ-17; added by the paddle-out run,
     * PROPOSED). Over {@code EnergyTuning.ENERGY_BACK}, so that a surfer that just came back from exhaustion is still
     * warned.
     */
    public static final double HUD_ENERGY_LOW = 0.3;
    /**
     * Time the gauge of the energy flashes after a wave, with what it cost, in seconds (REQ-17; added by the paddle-out
     * run, PROPOSED).
     */
    public static final double HUD_FLASH_SECONDS = 1.0;
    /** Time of a flash, lit then not, in seconds (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final double HUD_BLINK_SECONDS = 0.25;
    /** Width of the bar of a timed action, in pixels (REQ-16; added by the paddle-out run, PROPOSED). */
    public static final int HUD_GAUGE_WIDTH = 336;
    /**
     * Space between the middle of the surfer and the gauge under it, in pixels (REQ-16; added by the paddle-out run,
     * PROPOSED). The surfer is 96 pixels tall in the water.
     */
    public static final int HUD_GAUGE_AWAY = 60;
    /** Time the result of a timed action stays, in seconds (REQ-16; added by the paddle-out run, PROPOSED). */
    public static final double HUD_RESULT_SECONDS = 1.2;
    /**
     * Quality from which a press is said good, early or late under it, from 0 to 1 (REQ-16; added by the paddle-out
     * run, PROPOSED).
     */
    public static final double HUD_GOOD = 0.55;
    /**
     * Width of a hint, in pixels (REQ-13; added by the paddle-out run, PROPOSED). At the bottom of the frame it leaves
     * the buttons of the touch screen free.
     */
    public static final int HUD_HINT_WIDTH = 608;
    /**
     * Row of the player in the frame above which a hint goes to the bottom, in pixels (REQ-13; added by the paddle-out
     * run, PROPOSED). Near the outer limit the player is at the top of the view.
     */
    public static final double HUD_HINT_CLEAR = 200.0;
    /**
     * Time a hint stays, in seconds (REQ-13; added by the paddle-out run, PROPOSED). With {@link #HUD_HINT_AHEAD}, that
     * of the first wave is still there at the best moment of its gauge.
     */
    public static final double HUD_HINT_SECONDS = 8.0;
    /**
     * Time before the first broken wave reaches the surfer from which its hint shows, in seconds (REQ-13; added by the
     * paddle-out run, PROPOSED). The gauge alone leaves no time to read.
     */
    public static final double HUD_HINT_AHEAD = 5.0;
    /**
     * Time an arrow stays over the player at the start of a session, in seconds (REQ-12; added by the polish run,
     * PROPOSED).
     */
    public static final double HUD_HERE_SECONDS = 3.0;
    /** Time the arrow takes to go up and down, in seconds (REQ-12; added by the polish run, PROPOSED). */
    public static final double HUD_HERE_PULSE = 0.6;
    /** Side of a button of the touch screen, in pixels (REQ-16; added by the paddle-out run, PROPOSED). */
    public static final int HUD_BUTTON = 136;
    /**
     * Space between the buttons of the touch screen, and around them, in pixels (REQ-16; added by the paddle-out run,
     * PROPOSED). A finger in the half of it beside a button presses it too.
     */
    public static final int HUD_BUTTON_GAP = 24;
    /**
     * Sessions in the log under which the names of the columns are told in turn, without any pointer (REQ-10, REQ-18;
     * added by the polish run, PROPOSED).
     */
    public static final int SCREEN_NAMES_SESSIONS = 3;
    /** Time before the first name, in seconds: the line itself is read (REQ-10; added by the polish run, PROPOSED). */
    public static final double SCREEN_NAMES_WAIT = 6.0;
    /** Time from a name to the next one, in seconds (REQ-10; added by the polish run, PROPOSED). */
    public static final double SCREEN_NAMES_SECONDS = 2.5;
    /**
     * Opacity of the picture of a piece of gear not owned and of the icons of a slot past, from 0 to 1 (REQ-11; added
     * by the calendar run, PROPOSED).
     */
    public static final double SCREEN_FAINT = 0.4;
    /**
     * Opacity of the shade over the beach behind the preparation and behind a question, from 0 to 1 (REQ-03; added by
     * the calendar run, PROPOSED).
     */
    public static final double SCREEN_SHADE = 0.6;
    /**
     * Time the picture takes to go dark between the screens and the beach, and as much to come back, in seconds
     * (REQ-03; added by the calendar run, PROPOSED).
     */
    public static final double SCREEN_FADE_SECONDS = 0.35;
    /**
     * Volume of the beach behind the screens, 1 being the one of a session, from 0 to 1 (REQ-02; added by the calendar
     * run, PROPOSED).
     */
    public static final double SCREEN_SOUND = 0.4;
    /**
     * Shortest time an exhausted surfer has to come back to the sand before the session ends, in seconds (REQ-17; added
     * by the calendar run, PROPOSED).
     */
    public static final double SCREEN_TIRED_SECONDS = 30.0;
    /**
     * Time the line that says why a session ends stays, in seconds (REQ-17; added by the calendar run, PROPOSED).
     */
    public static final double SCREEN_END_SECONDS = 3.0;
    /**
     * Time after a press of the mouse in a session during which its pointer and the button that pauses show, in seconds
     * (REQ-16; added by the review run, PROPOSED).
     */
    public static final double MOUSE_SECONDS = 3.0;
    /**
     * Side of the button that pauses the session, in pixels (REQ-17; added by the calendar run, PROPOSED).
     */
    public static final int SCREEN_PAUSE_BUTTON = 72;

    /**
     * Private constructor.
     */
    private ScreenTuning()
    {
        throw new UnsupportedOperationException();
    }
}
