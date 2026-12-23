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
package com.b3dgs.swellwindow.career;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Wetsuit;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.weather.ChosenWeather;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The session to play, decided before it starts.
 * 
 * @param seed The seed of the game.
 * @param day The day index, from 0.
 * @param slot The slot.
 * @param board The board, with its factors.
 * @param suit The wetsuit.
 * @param tank The size of the endurance, in points of energy.
 * @param energy The endurance at the start, in points, the tank at most: its first mark.
 * @param water The water temperature, in degrees Celsius, for the suit.
 * @param level The technical level, from 0 to 1, for the waves it rides.
 * @param difficulty The difficulty, the same until the end of the session.
 * @param chosen The weather chosen by the player, <code>null</code> for the one of the seed.
 */
public record CareerSession(long seed,
                            int day,
                            Slot slot,
                            Board board,
                            Wetsuit suit,
                            double tank,
                            double energy,
                            double water,
                            double level,
                            Difficulty difficulty,
                            ChosenWeather chosen)
{
    /**
     * Create the session of the weather of the seed.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param board The board, with its factors.
     * @param suit The wetsuit.
     * @param tank The size of the endurance, in points of energy.
     * @param energy The endurance at the start, in points.
     * @param water The water temperature, in degrees Celsius.
     * @param level The technical level, from 0 to 1.
     * @param difficulty The difficulty.
     */
    public CareerSession(long seed,
                         int day,
                         Slot slot,
                         Board board,
                         Wetsuit suit,
                         double tank,
                         double energy,
                         double water,
                         double level,
                         Difficulty difficulty)
    {
        this(seed, day, slot, board, suit, tank, energy, water, level, difficulty, null);
    }

    /**
     * Get the session of a character in the real difficulty, to change with {@link #with(Difficulty)}.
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
    public static CareerSession of(long seed,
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
                                 character.level(),
                                 Difficulty.REAL);
    }

    /**
     * Get the same session in a difficulty.
     * 
     * @param other The difficulty.
     * @return The session.
     */
    public CareerSession with(Difficulty other)
    {
        return new CareerSession(seed, day, slot, board, suit, tank, energy, water, level, other, chosen);
    }

    /**
     * Get the same session under a weather chosen by the player.
     * 
     * @param weather The weather.
     * @return The session.
     */
    CareerSession with(ChosenWeather weather)
    {
        return new CareerSession(seed, day, slot, board, suit, tank, energy, water, level, difficulty, weather);
    }

    /**
     * Create the weather of the session.
     * 
     * @return The weather, the one of its seed unless another was chosen.
     */
    public Weather createWeather()
    {
        return new Weather(seed, chosen);
    }

    /**
     * Get the quick session as it is before the player changes it, without a game: the day and the slot of the first
     * scene, with the character and the gear of a new game.
     * 
     * @param difficulty The difficulty.
     * @return The session.
     */
    public static CareerSession quick(Difficulty difficulty)
    {
        final double water = new Weather(Tuning.VIEW_SEED).at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT).water();
        final Gear gear = Gear.initial();
        return of(Tuning.VIEW_SEED,
                  Tuning.VIEW_DAY,
                  Tuning.VIEW_SLOT,
                  gear.boards().get(0),
                  gear.suitFor(water),
                  Character.initial(),
                  water).with(difficulty);
    }

    /**
     * Get the session of nobody in particular: the weather of the first scene, the default energies, the reference
     * board, the water of its suit, and the real difficulty.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The session.
     */
    public static CareerSession plain(int day, Slot slot)
    {
        return new CareerSession(Tuning.VIEW_SEED,
                                 day,
                                 slot,
                                 Board.SHORTBOARD,
                                 Wetsuit.SUIT_2_2,
                                 EnergyTuning.ENERGY_TANK,
                                 EnergyTuning.ENERGY_TANK * EnergyTuning.ENERGY_FORM,
                                 Wetsuit.WATER_2_2,
                                 Tuning.CAREER_LEVEL,
                                 Difficulty.REAL);
    }

    /**
     * Create the surfer on the dry sand in the middle of a beach, with its gear and its energies at the start of the
     * session.
     * 
     * @param beach The beach of the day.
     * @param tide The level of the tide, in meters.
     * @return The surfer.
     */
    public Surfer createSurfer(Beach beach, double tide)
    {
        final double middle = beach.getLength() / 2.0;
        return new Surfer(beach.getLength(),
                          middle,
                          beach.waterline(middle, tide) - Tuning.PLAYER_START_SAND,
                          new Energy(tank, energy / tank, difficulty),
                          board,
                          new Comfort(suit, water),
                          level);
    }
}
