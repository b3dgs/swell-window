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
package com.b3dgs.swellwindow.play;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.career.CareerSlot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.FinSetup;
import com.b3dgs.swellwindow.gear.GearEvent;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearWarning;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.gear.Wax;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * A simulated player that surfs each free day of its game for months, and looks after its equipment: before a session
 * it buys what the warnings ask for, in the usual material.
 */
final class GearSeason
{
    /** Endurance spent in a session, as a part of the tank: the player is rested on the next one. */
    private static final double SPENT = 0.2;

    /** The game. */
    private final Career career;
    /** The difficulty. */
    private final Difficulty difficulty;
    /** The part of its presses that are right. */
    private final double skill;
    /** The time of a session in the water, in seconds. */
    private final double seconds;
    /** The pieces bought, by kind. */
    private final Map<GearKind, Integer> bought = new EnumMap<>(GearKind.class);
    /** The money spent, by kind. */
    private final Map<GearKind, Integer> paid = new EnumMap<>(GearKind.class);
    /** What happened to the equipment. */
    private final Map<GearEvent, Integer> events = new EnumMap<>(GearEvent.class);
    /** The sessions played. */
    private int sessions;
    /** The days at work. */
    private int worked;
    /** The time in the water, in seconds. */
    private double water;

    /**
     * Create a new game.
     * 
     * @param difficulty The difficulty.
     * @param skill The part of its presses that are right, from 0 to 1.
     * @param minutes The time of a session in the water, in minutes.
     */
    GearSeason(Difficulty difficulty, double skill, double minutes)
    {
        super();
        career = new Career(Tuning.CAREER_SEED);
        this.difficulty = difficulty;
        this.skill = skill;
        seconds = 60.0 * minutes;
    }

    /**
     * Let the days pass, with a session on each free one whose waves are worth it and break within reach.
     * 
     * @param days The number of days.
     * @param least The lowest breaking height, in meters.
     * @param most The highest breaking height, in meters.
     */
    void play(int days, double least, double most)
    {
        for (int day = 0; day < days; day++)
        {
            final CareerSlot best = career.calendar().get(0).best();
            final double height = WaveMath.breakingHeight(best.forecast().swell().height(),
                                                          best.forecast().swell().period());
            worked += career.availability(career.getDay()) == Availability.WORK ? 1 : 0;
            if (height >= least && height <= most && career.sessionRefusal(best.slot()).isEmpty())
            {
                prepare();
                surf(career.startSession(best.slot(), difficulty));
            }
            career.nextDay();
        }
    }

    /**
     * Buy what is missing or worn, and choose the suit and the wax of the water.
     */
    private void prepare()
    {
        final double temperature = career.getWater();
        final Wetsuit suit = Wetsuit.forWater(temperature);
        final Wax wax = Wax.forWater(temperature);
        if (career.getGear().find(suit).isPresent())
        {
            career.choose(suit);
        }
        if (career.getGear().find(wax).isPresent())
        {
            career.choose(wax);
        }
        for (final GearWarning warning : GearWarning.of(career.getGear().getSet(), temperature))
        {
            switch (warning)
            {
                case NO_FINS, FIN_MISSING -> buy(GearPiece.of(FinSetup.THRUSTER));
                case NO_LEASH, LEASH_WORN -> buy(GearPiece.of(Leash.STANDARD));
                case NO_WAX, WAX_UNFIT -> buy(GearPiece.of(wax));
                case SUIT_THIN, SUIT_THICK, SUIT_WORN -> buy(GearPiece.of(suit));
                case NO_BOARD -> buy(GearPiece.of(Board.FUNBOARD));
                default -> replaceBoard();
            }
        }
    }

    /**
     * Buy another board once the damage of the one chosen is well felt.
     */
    private void replaceBoard()
    {
        final GearItem board = career.getGear().getSet().get(GearKind.BOARD).orElseThrow();
        if (board.state() < 0.4)
        {
            buy(board.piece());
        }
    }

    /**
     * Buy a piece if the money allows it.
     * 
     * @param piece The piece.
     */
    private void buy(GearPiece piece)
    {
        if (career.buy(piece).isEmpty())
        {
            bought.merge(piece.getKind(), Integer.valueOf(1), Integer::sum);
            paid.merge(piece.getKind(), Integer.valueOf(piece.getPrice()), Integer::sum);
        }
    }

    /**
     * Play a session.
     * 
     * @param session The session.
     */
    private void surf(CareerSession session)
    {
        final SessionPlayer player = new SessionPlayer(session, skill, session.day());
        player.play(seconds);
        final GearSet back = player.getSurfer().getGear().getSet();
        player.getSurfer().getGear().getEvents().forEach(event -> events.merge(event, Integer.valueOf(1), Integer::sum));
        career.endSession(new CareerCost(player.getWater(), SPENT), LogScript.count(player.getWater()), back);
        sessions++;
        water += player.getWater();
    }

    /**
     * Get the game.
     * 
     * @return The game.
     */
    Career getCareer()
    {
        return career;
    }

    /**
     * Get the number of sessions played.
     * 
     * @return The sessions.
     */
    int getSessions()
    {
        return sessions;
    }

    /**
     * Get the number of pieces bought.
     * 
     * @param kind The kind.
     * @return The number of pieces.
     */
    int getBought(GearKind kind)
    {
        return Optional.ofNullable(bought.get(kind)).orElse(0).intValue();
    }

    /**
     * Get the money spent.
     * 
     * @return The money.
     */
    int getPaid()
    {
        return paid.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Get the money earned at work.
     * 
     * @return The money.
     */
    int getEarned()
    {
        return worked * Tuning.CAREER_PAY;
    }

    @Override
    public String toString()
    {
        final StringBuilder text = new StringBuilder(difficulty.name());
        text.append(" sessions ").append(sessions).append(" minutes ").append(Math.round(water / 60.0));
        text.append(" bought ").append(bought).append(" paid ").append(paid).append(" = ").append(getPaid());
        text.append(" earned ").append(getEarned()).append(" events ").append(events).append(" left");
        career.getGear()
              .items()
              .forEach(item -> text.append(' ')
                                   .append(item.getModel())
                                   .append(':')
                                   .append(Math.round(100.0 * item.state())));
        return text.toString();
    }
}
