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
 * The session to play, decided before it starts.
 * 
 * @param seed The seed of the game.
 * @param day The day index, from 0.
 * @param slot The slot.
 * @param board The board, with its factors.
 * @param suit The wetsuit.
 * @param tank The size of the energy tank, in points of energy.
 * @param energy The energy at the start, in points, the tank at most.
 * @param stroke The factor of the energy of each stroke, for the suit in the water of the slot.
 * @param cold The energy the cold takes, in points per simulated hour, for the suit in the water of the slot.
 */
public record CareerSession(long seed,
                            int day,
                            Slot slot,
                            Board board,
                            Wetsuit suit,
                            double tank,
                            double energy,
                            double stroke,
                            double cold)
{
    /**
     * Get the session of a character.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param board The board.
     * @param suit The wetsuit.
     * @param character The character on that day.
     * @param water The water temperature of the slot, in degrees Celsius.
     * @return The session.
     */
    static CareerSession of(long seed,
                            int day,
                            Slot slot,
                            Board board,
                            Wetsuit suit,
                            Character character,
                            double water)
    {
        final double tank = character.tank();
        return new CareerSession(seed,
                                 day,
                                 slot,
                                 board,
                                 suit,
                                 tank,
                                 tank * character.form(),
                                 suit.stroke(water),
                                 suit.cold(water));
    }

    /**
     * Get the quick session, without a game: the day and the slot of the first scene, with the character and the gear
     * of a new game.
     * 
     * @return The session.
     */
    static CareerSession quick()
    {
        final double water = new Weather(Tuning.VIEW_SEED).at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT).water();
        final Gear gear = Gear.initial();
        return of(Tuning.VIEW_SEED,
                  Tuning.VIEW_DAY,
                  Tuning.VIEW_SLOT,
                  gear.boards().get(0),
                  gear.suitFor(water),
                  Character.initial(),
                  water);
    }

    /**
     * Get the session of nobody in particular: the weather of the first scene, the default energy and the reference
     * board.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The session.
     */
    static CareerSession plain(int day, Slot slot)
    {
        return new CareerSession(Tuning.VIEW_SEED,
                                 day,
                                 slot,
                                 Board.SHORTBOARD,
                                 Wetsuit.SUIT_2_2,
                                 Tuning.ENERGY_TANK,
                                 Tuning.ENERGY_TANK * Tuning.ENERGY_FORM,
                                 1.0,
                                 0.0);
    }

    /**
     * Create the surfer on the dry sand in the middle of a beach, with its energy at the start of the session.
     * 
     * @param beach The beach of the day.
     * @param level The level of the tide, in meters.
     * @return The surfer.
     */
    Surfer createSurfer(Beach beach, double level)
    {
        final double middle = beach.getLength() / 2.0;
        return new Surfer(beach.getLength(),
                          middle,
                          beach.waterline(middle, level) - Tuning.PLAYER_START_SAND,
                          new Energy(tank, energy / tank));
    }
}
