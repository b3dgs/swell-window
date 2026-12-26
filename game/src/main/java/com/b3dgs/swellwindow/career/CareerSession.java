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
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.others.Others;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.weather.ChosenWeather;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The session to play, decided before it starts.
 * 
 * @param seed The seed of the game.
 * @param day The day index, from 0.
 * @param slot The slot.
 * @param gear The equipment taken, with a board and a wetsuit.
 * @param wear How fast the equipment wears, 1 for the real difficulty, 0 for never.
 * @param tank The size of the endurance, in points of energy.
 * @param energy The endurance at the start, in points, the tank at most: its first mark.
 * @param water The water temperature, in degrees Celsius, for the suit.
 * @param skills The skills the surfer plays it with.
 * @param difficulty The difficulty, the same until the end of the session.
 * @param chosen The weather chosen by the player, <code>null</code> for the one of the seed.
 * @param grudges What the other surfers hold against the player, <code>null</code> for a beach without any of them.
 */
public record CareerSession(long seed,
                            int day,
                            Slot slot,
                            GearSet gear,
                            double wear,
                            double tank,
                            double energy,
                            double water,
                            Skills skills,
                            Difficulty difficulty,
                            ChosenWeather chosen,
                            Grudges grudges)
{
    /**
     * Get the session of a character in the real difficulty, to change with {@link #with(Difficulty)}.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param gear The equipment taken, with a board and a wetsuit.
     * @param character The character on that day.
     * @param water The water temperature of the slot, in degrees Celsius.
     * @return The session.
     */
    public static CareerSession of(long seed,
                                   int day,
                                   Slot slot,
                                   GearSet gear,
                                   Character character,
                                   double water)
    {
        final double tank = character.skills().getTank();
        return new CareerSession(seed,
                                 day,
                                 slot,
                                 gear,
                                 Difficulty.REAL.getWear(),
                                 tank,
                                 tank * character.form(),
                                 water,
                                 character.skills(),
                                 Difficulty.REAL,
                                 null,
                                 Grudges.NONE);
    }

    /**
     * Get the same session in a difficulty.
     * 
     * @param other The difficulty.
     * @return The session.
     */
    public CareerSession with(Difficulty other)
    {
        return new CareerSession(seed,
                                 day,
                                 slot,
                                 gear,
                                 other.getWear(),
                                 tank,
                                 energy,
                                 water,
                                 skills,
                                 other,
                                 chosen,
                                 grudges);
    }

    /**
     * Get the same session under a weather chosen by the player.
     * 
     * @param weather The weather.
     * @return The session.
     */
    CareerSession with(ChosenWeather weather)
    {
        return new CareerSession(seed,
                                 day,
                                 slot,
                                 gear,
                                 wear,
                                 tank,
                                 energy,
                                 water,
                                 skills,
                                 difficulty,
                                 weather,
                                 grudges);
    }

    /**
     * Get the same session with what the other surfers hold against the player.
     * 
     * @param held The grudges, <code>null</code> for a beach without any other surfer.
     * @return The session.
     */
    public CareerSession with(Grudges held)
    {
        return new CareerSession(seed,
                                 day,
                                 slot,
                                 gear,
                                 wear,
                                 tank,
                                 energy,
                                 water,
                                 skills,
                                 difficulty,
                                 chosen,
                                 held);
    }

    /**
     * Create the other surfers.
     * 
     * @param weather The weather of the session.
     * @return The others, nobody when the player is alone.
     */
    public Others createOthers(Weather weather)
    {
        return grudges == null ? Others.nobody() : Others.of(seed, weather, grudges);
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
     * scene, with the character and the equipment of a new game, new each time.
     * 
     * @param difficulty The difficulty.
     * @return The session.
     */
    public static CareerSession quick(Difficulty difficulty)
    {
        final double water = new Weather(Tuning.VIEW_SEED).at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT).water();
        return of(Tuning.VIEW_SEED,
                  Tuning.VIEW_DAY,
                  Tuning.VIEW_SLOT,
                  Gear.initial(water).getSet(),
                  Character.initial(),
                  water).with(difficulty);
    }

    /**
     * Get the session of nobody in particular: the weather of the first scene, the default energies, the reference
     * board with a complete equipment that never wears, the water of its suit, and the real difficulty.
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
                                 GearSet.complete(Board.SHORTBOARD, Wetsuit.SUIT_2_2, Wetsuit.WATER_2_2),
                                 0.0,
                                 EnergyTuning.ENERGY_TANK,
                                 EnergyTuning.ENERGY_TANK * EnergyTuning.ENERGY_FORM,
                                 Wetsuit.WATER_2_2,
                                 Skills.INITIAL,
                                 Difficulty.REAL,
                                 null,
                                 null);
    }

    /**
     * Create the surfer on the dry sand in the middle of a beach, with its equipment and its energies at the start of
     * the session.
     * 
     * @param beach The beach of the day.
     * @param tide The level of the tide, in meters.
     * @return The surfer.
     */
    public Surfer createSurfer(Beach beach, double tide)
    {
        final double start = beach.getStart();
        final GearItem suit = gear.get(GearKind.SUIT).orElseThrow();
        final long index = (long) day * Slot.values().length + slot.ordinal();
        return new Surfer(beach.getLength(),
                          start,
                          beach.waterline(start, tide) - Tuning.PLAYER_START_SAND,
                          new Energy(tank, energy / tank, difficulty, new Training(skills)),
                          new GearUse(gear, water, wear, Randomness.stream(seed, Use.GEAR, index)),
                          new Comfort((Wetsuit) suit.getModel(), suit.state(), water));
    }
}
