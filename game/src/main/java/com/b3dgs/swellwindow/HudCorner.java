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

/**
 * The parts of the interface that stay at their place, as they are drawn: the energy, the comfort and the
 * sprint in the corner, the hint, and the buttons of the touch screen.
 * 
 * @param bar The energy.
 * @param warmth The comfort.
 * @param rate The marks lit of the rate of the sprint, {@link #NO_SPRINT} when the player does not paddle.
 * @param note The hint, <code>null</code> for none.
 * @param summary The last ride, in the place of the hint, <code>null</code> for none.
 * @param touch The buttons of the touch screen, <code>null</code> with a keyboard.
 */
record HudCorner(Bar bar, Warmth warmth, int rate, Note note, Summary summary, Touch touch)
{
    /** The rate of a player that does not paddle. */
    static final int NO_SPRINT = -1;
    /** Marks of the rate of the sprint. */
    static final int MARKS = 5;

    /**
     * Get what to draw.
     * 
     * @param energy The energy.
     * @param comfort The comfort.
     * @param hints The hints, and the last ride.
     * @param scene The scene.
     * @param last The parts drawn before, <code>null</code> for none.
     * @return The parts.
     */
    static HudCorner of(HudEnergy energy,
                        HudComfort comfort,
                        HudHints hints,
                        FirstScene scene,
                        HudCorner last)
    {
        final Surfer surfer = scene.getSurfer();
        final boolean paddling = surfer.getState() == SurferState.PADDLING;
        final long marks = Math.round(surfer.getSprintRate() / Tuning.SPRINT_RATE * MARKS);
        final double row = scene.getView().toScreenY(surfer.getY(), 1.0);
        // from the front the gauge is at the bottom, so the hint is at the top
        final boolean front = scene.isFront();
        final Note before = last == null || front ? null : last.note();
        final double hintRow = front ? (double) Tuning.VIEW_HEIGHT : row;
        final Summary told = last == null ? null : last.summary();
        return new HudCorner(Bar.of(energy),
                             new Warmth(Warmth.toBar(comfort.getValue()), comfort.isLit()),
                             paddling ? (int) marks : NO_SPRINT,
                             hints.getShown().map(hint -> Note.of(hint, hintRow, before)).orElse(null),
                             hints.getRide().map(ride -> Summary.of(ride, row, told)).orElse(null),
                             scene.getButtons().isShown() ? Touch.of(scene) : null);
    }

    /**
     * The bar of the energy.
     * 
     * @param width The width of the energy left, in pixels.
     * @param cost The width of what the last wave cost, after it, in pixels, 0 for none.
     * @param lit <code>true</code> if that cost is lit, <code>false</code> between two flashes.
     * @param low <code>true</code> if little energy is left.
     */
    record Bar(int width, int cost, boolean lit, boolean low)
    {
        /**
         * Get the bar.
         * 
         * @param energy The energy.
         * @return The bar.
         */
        private static Bar of(HudEnergy energy)
        {
            final int width = toBar(energy.getLevel());
            return new Bar(width,
                           Math.min(Tuning.HUD_ENERGY_WIDTH - width, toBar(energy.getCost())),
                           energy.isLit(),
                           energy.getLevel() < Tuning.HUD_ENERGY_LOW);
        }

        /**
         * Get the width of a part of the tank.
         * 
         * @param part The part, from 0 to 1.
         * @return The width, in pixels, 1 at least for a tank that is not empty.
         */
        private static int toBar(double part)
        {
            return (int) Math.ceil(part * Tuning.HUD_ENERGY_WIDTH);
        }
    }

    /**
     * The bar of the comfort.
     * 
     * @param cursor The cursor on the bar, in pixels.
     * @param lit <code>true</code> if the end the cursor is in is lit.
     */
    record Warmth(int cursor, boolean lit)
    {
        /** The end of the cold on the bar, in pixels. */
        static final int COLD = toBar(-PaceTuning.COMFORT_BAND);
        /** The start of the heat on the bar, in pixels. */
        static final int HOT = toBar(PaceTuning.COMFORT_BAND);

        /**
         * Get the place of a comfort on the bar.
         * 
         * @param value The comfort, from -1 to 1.
         * @return The place, in pixels.
         */
        static int toBar(double value)
        {
            return (int) Math.round((value + 1.0) / 2.0 * Tuning.HUD_ENERGY_WIDTH);
        }
    }

    /**
     * A hint at its place.
     * 
     * @param hint The hint.
     * @param bottom <code>true</code> at the bottom of the frame, when the player is under its place at the top.
     */
    record Note(HudHint hint, boolean bottom)
    {
        /**
         * Get a hint at its place. Once at the bottom it stays there, wherever a wave takes the player.
         * 
         * @param hint The hint.
         * @param row The row of the player in the frame, in pixels.
         * @param before The hint drawn before, <code>null</code> for none.
         * @return The hint.
         */
        private static Note of(HudHint hint, double row, Note before)
        {
            final boolean stays = before != null && before.bottom() && before.hint() == hint;
            return new Note(hint, stays || row < Tuning.HUD_HINT_CLEAR);
        }
    }

    /**
     * The summary of a ride at its place.
     * 
     * @param ride The ride.
     * @param bottom <code>true</code> at the bottom of the frame, as a hint.
     */
    record Summary(RideRecord ride, boolean bottom)
    {
        /**
         * Get a summary at its place, where it stays.
         * 
         * @param ride The ride.
         * @param row The row of the player in the frame, in pixels.
         * @param before The one drawn before, <code>null</code> for none.
         * @return The summary.
         */
        private static Summary of(RideRecord ride, double row, Summary before)
        {
            final boolean same = before != null && ride.equals(before.ride());
            return same ? before : new Summary(ride, row < Tuning.HUD_HINT_CLEAR);
        }
    }

    /**
     * The buttons of the touch screen.
     * 
     * @param act <code>true</code> if the one of the timed press is held.
     * @param paddle <code>true</code> if the one of the repeated press is held.
     * @param action What the timed press does.
     * @param view <code>true</code> if the repeated press switches the view of the ride.
     */
    record Touch(boolean act, boolean paddle, HudAction action, boolean view)
    {
        /**
         * Get the buttons.
         * 
         * @param scene The scene.
         * @return The buttons.
         */
        private static Touch of(FirstScene scene)
        {
            final TouchButtons buttons = scene.getButtons();
            return new Touch(buttons.isHeld(TouchButton.ACT),
                             buttons.isHeld(TouchButton.PADDLE),
                             HudAction.of(scene.getSurfer()),
                             scene.getSurfer().getState() == SurferState.RIDING);
        }

        /**
         * Check if a button is held.
         * 
         * @param button The button.
         * @return <code>true</code> if held.
         */
        boolean isHeld(TouchButton button)
        {
            return button == TouchButton.ACT ? act : paddle;
        }
    }
}
