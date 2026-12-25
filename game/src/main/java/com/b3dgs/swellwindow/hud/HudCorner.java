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

import com.b3dgs.swellwindow.body.BreathTuning;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.PaceTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The parts of the interface that stay at their place, as they are drawn: the two energies, the breath and the
 * comfort in the corner, the hint, and the buttons of the touch screen.
 * 
 * @param bar The endurance, <code>null</code> with a hint alone.
 * @param burst The burst, <code>null</code> with a hint alone.
 * @param air The breath, <code>null</code> with a hint alone.
 * @param warmth The comfort, <code>null</code> with a hint alone.
 * @param note The hint, <code>null</code> for none.
 * @param summary The last ride, in the place of the hint, <code>null</code> for none.
 * @param touch The buttons of the touch screen, <code>null</code> with a keyboard.
 */
public record HudCorner(Bar bar, Burst burst, Air air, Warmth warmth, Note note, Summary summary, Touch touch)
{
    /**
     * Get what to draw.
     * 
     * @param energy The energies.
     * @param breath The breath.
     * @param comfort The comfort.
     * @param hints The hints, and the last ride.
     * @param scene The scene.
     * @param last The parts drawn before, <code>null</code> for none.
     * @return The parts.
     */
    static HudCorner of(HudEnergy energy,
                        HudBreath breath,
                        HudComfort comfort,
                        HudHints hints,
                        FirstScene scene,
                        HudCorner last)
    {
        final Surfer surfer = scene.getSurfer();
        final double row = scene.getView().toScreenY(surfer.getY());
        // from the front the gauge is at the bottom, so the hint is at the top
        final boolean front = scene.isFront();
        final Note before = last == null || front ? null : last.note();
        final double hintRow = front ? (double) Tuning.VIEW_HEIGHT : row;
        final Summary told = last == null ? null : last.summary();
        return new HudCorner(Bar.of(energy),
                             Burst.of(energy.getBurst(), surfer),
                             Air.of(breath),
                             new Warmth(Warmth.toBar(comfort.getValue()), comfort.isLit()),
                             hints.getShown().map(hint -> Note.of(hint, hintRow, before)).orElse(null),
                             hints.getRide().map(ride -> Summary.of(ride, row, told)).orElse(null),
                             scene.getButtons().isShown() ? Touch.of(scene) : null);
    }

    /**
     * Get a hint alone, for a player on the sand.
     * 
     * @param hint The hint.
     * @return The hint, at the top of the frame.
     */
    static HudCorner alone(HudHint hint)
    {
        return new HudCorner(null, null, null, null, new Note(hint, false), null, null);
    }

    /**
     * Get the width of a part of a bar.
     * 
     * @param points The energy, in points.
     * @param tank Its tank.
     * @return The width, in pixels, 1 at least for some energy.
     */
    private static int toBar(double points, EnergyTank tank)
    {
        return (int) Math.ceil(points / tank.getSize() * ScreenTuning.HUD_ENERGY_WIDTH);
    }

    /**
     * The bar of the endurance.
     * 
     * @param width The width of what is left, in pixels.
     * @param mark The place of the highest value of the moment, in pixels.
     * @param cost The width of what the last wave cost, after what is left, in pixels, 0 for none.
     * @param lit <code>true</code> if that cost is lit, <code>false</code> between two flashes.
     * @param low <code>true</code> if little is left.
     */
    record Bar(int width, int mark, int cost, boolean lit, boolean low)
    {
        /**
         * Get the bar.
         * 
         * @param energy The energies.
         * @return The bar.
         */
        private static Bar of(HudEnergy energy)
        {
            final EnergyTank tank = energy.getEndurance();
            final int width = toBar(tank.getLevel(), tank);
            final int lost = (int) Math.ceil(energy.getCost() * ScreenTuning.HUD_ENERGY_WIDTH);
            return new Bar(width,
                           toBar(tank.getMark(), tank),
                           Math.min(ScreenTuning.HUD_ENERGY_WIDTH - width, lost),
                           energy.isLit(),
                           tank.getLevel() < ScreenTuning.HUD_ENERGY_LOW * tank.getSize());
        }
    }

    /**
     * The bar of the burst.
     * 
     * @param width The width of what is left, in pixels.
     * @param mark The place of the highest value of the moment, in pixels.
     * @param empty <code>true</code> if the presses do nothing until some is back, or if the manoeuvre offered costs
     *            more than what is left.
     * @param rate The marks lit of the rate of the presses, {@link #NO_SPRINT} when the player does not paddle.
     */
    public record Burst(int width, int mark, boolean empty, int rate)
    {
        /** The rate of a player that does not paddle. */
        static final int NO_SPRINT = -1;
        /** Marks of the rate of the sprint. */
        static final int MARKS = 5;

        /**
         * Get the bar.
         * 
         * @param tank The burst.
         * @param surfer The player.
         * @return The bar.
         */
        private static Burst of(EnergyTank tank, Surfer surfer)
        {
            final boolean paddling = surfer.getState() == SurferState.PADDLING;
            final long marks = Math.round(surfer.getSprintRate() / Tuning.SPRINT_RATE * MARKS);
            return new Burst(toBar(tank.getLevel(), tank),
                             toBar(tank.getMark(), tank),
                             tank.isEmpty() || isShort(surfer),
                             paddling ? (int) marks : NO_SPRINT);
        }

        /**
         * Check if the manoeuvre offered costs more than what is left: it would be weaker.
         * 
         * @param surfer The player.
         * @return <code>true</code> if so.
         */
        private static boolean isShort(Surfer surfer)
        {
            final double ready = surfer.getEnergy().getReady();
            return surfer.getRides()
                         .getRide()
                         .flatMap(Ride::getOffer)
                         .filter(offer -> offer.getBurst() > ready)
                         .isPresent();
        }
    }

    /**
     * The bar of the breath.
     * 
     * @param width The width of what is left, in pixels.
     * @param low <code>true</code> if it is short.
     * @param danger <code>true</code> if it is in the danger zone.
     * @param lit <code>true</code> if the bar is lit, <code>false</code> between two flashes.
     */
    record Air(int width, boolean low, boolean danger, boolean lit)
    {
        /** The end of the danger zone on the bar, in pixels. */
        static final int DANGER_END = (int) Math.round(BreathTuning.BREATH_DANGER * ScreenTuning.HUD_ENERGY_WIDTH);

        /**
         * Get the bar.
         * 
         * @param breath The breath.
         * @return The bar.
         */
        private static Air of(HudBreath breath)
        {
            return new Air((int) Math.ceil(breath.getLevel() * ScreenTuning.HUD_ENERGY_WIDTH),
                           breath.isLow(),
                           breath.isDanger(),
                           breath.isLit());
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
            return (int) Math.round((value + 1.0) / 2.0 * ScreenTuning.HUD_ENERGY_WIDTH);
        }
    }

    /**
     * A hint at its place.
     * 
     * @param hint The hint.
     * @param bottom <code>true</code> at the bottom of the frame, when the player is under its place at the top.
     */
    public record Note(HudHint hint, boolean bottom)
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
            return new Note(hint, stays || row < ScreenTuning.HUD_HINT_CLEAR);
        }
    }

    /**
     * The summary of a ride at its place.
     * 
     * @param ride The ride.
     * @param bottom <code>true</code> at the bottom of the frame, as a hint.
     */
    public record Summary(RideRecord ride, boolean bottom)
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
            return same ? before : new Summary(ride, row < ScreenTuning.HUD_HINT_CLEAR);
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
    public record Touch(boolean act, boolean paddle, HudAction action, boolean view)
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
        public boolean isHeld(TouchButton button)
        {
            return button == TouchButton.ACT ? act : paddle;
        }
    }
}
