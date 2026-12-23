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
 * @param water The water temperature, in degrees Celsius, for the suit.
 * @param level The technical level, from 0 to 1, for the waves it rides.
 */
public record CareerSession(long seed,
                            int day,
                            Slot slot,
                            Board board,
                            Wetsuit suit,
                            double tank,
                            double energy,
                            double water,
                            double level)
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
                                 water,
                                 character.level());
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
     * Get the session of nobody in particular: the weather of the first scene, the default energy, the reference
     * board, and the water of its suit.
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
                                 Wetsuit.WATER_2_2,
                                 Tuning.CAREER_LEVEL);
    }

    /**
     * Create the surfer on the dry sand in the middle of a beach, with its gear and its energy at the start of the
     * session.
     * 
     * @param beach The beach of the day.
     * @param tide The level of the tide, in meters.
     * @return The surfer.
     */
    Surfer createSurfer(Beach beach, double tide)
    {
        final double middle = beach.getLength() / 2.0;
        return new Surfer(beach.getLength(),
                          middle,
                          beach.waterline(middle, tide) - Tuning.PLAYER_START_SAND,
                          new Energy(tank, energy / tank),
                          board,
                          new Comfort(suit, water),
                          level);
    }
}
