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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.ProgressTuning;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.forecast.BreezeWindow;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogConditions;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEntry;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The game in progress: the date, the character, its leave days, its gear, the session of the day and the log. Each day
 * the player surfs or skips, and each session is a row of the log. The time of the day advances only by sessions: each
 * takes its slot, and the slots before it are then past. Everything comes from the seed and the calls: the same calls
 * give the same career.
 */
public final class Career
{
    /** Name of the day, for the messages. */
    private static final String DAY_NAME = "day";

    /** The seed of the game. */
    private final long seed;
    /** The weather of the game. */
    private final Weather weather;
    /** The agenda of the character. */
    private final Agenda agenda;
    /** The days taken as leave. */
    private final Set<Integer> leaves = new TreeSet<>();
    /** The equipment owned, and the one chosen. */
    private Gear gear;
    /** The character. */
    private Character character = Character.initial();
    /** The skills of the character before its last session. */
    private Skills before = character.skills();
    /** The day index, from 0. */
    private int day;
    /** The time of the day, in seconds from midnight. */
    private double timeOfDay;
    /** The sessions done today. */
    private int sessions;
    /** The fatigue of the sessions of today, as a part of the best form. */
    private double fatigue;
    /** The log of the sessions. */
    private LogBook log = LogBook.EMPTY;
    /** What the surfers of the coast hold against the player. */
    private Grudges grudges = Grudges.NONE;
    /** The session being played, <code>null</code> if none. */
    private CareerSession session;

    /**
     * Create a new game on its first day.
     * 
     * @param seed The seed of the game.
     */
    public Career(long seed)
    {
        this(seed, Tuning.CAREER_START_DAY);
    }

    /**
     * Create a new game on a day.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Career(long seed, int day)
    {
        this(seed, day, Gear.initial(getWater(new Weather(seed), Check.range(day, 0, Integer.MAX_VALUE, DAY_NAME))));
    }

    /**
     * Create a new game on a day with the equipment owned.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @param gear The equipment owned, and the one chosen.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Career(long seed, int day, Gear gear)
    {
        this.seed = seed;
        this.day = Check.range(day, 0, Integer.MAX_VALUE, DAY_NAME);
        this.gear = gear;
        weather = new Weather(seed);
        agenda = new Agenda(seed);
    }

    /**
     * Create the game of a save, the same as when it was written.
     * 
     * @param state The state of the game.
     */
    public Career(CareerState state)
    {
        super();
        seed = state.seed();
        day = state.day();
        timeOfDay = state.timeOfDay();
        sessions = state.sessions();
        fatigue = state.fatigue();
        character = state.character();
        before = state.before();
        leaves.addAll(state.leaves());
        gear = state.gear();
        log = state.log();
        grudges = state.grudges();
        weather = new Weather(seed);
        agenda = new Agenda(seed);
    }

    /**
     * Get the state of the game, for the save. A session being played is not in it.
     * 
     * @return The state.
     */
    public CareerState getState()
    {
        return new CareerState(seed,
                               day,
                               timeOfDay,
                               sessions,
                               fatigue,
                               character,
                               before,
                               leaves,
                               gear,
                               log,
                               grudges);
    }

    /**
     * Get the availability of the character on a day, the leave days taken included.
     * 
     * @param day The day index, from 0.
     * @return The availability.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Availability availability(int day)
    {
        return leaves.contains(Integer.valueOf(day)) ? Availability.LEAVE : agenda.at(day);
    }

    /**
     * Get the event that changes a day, for the player to know why. One a leave day was taken for changes nothing.
     * 
     * @param day The day index, from 0.
     * @return The event, empty for a day as the week has it.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Optional<AgendaEvent> getEvent(int day)
    {
        return leaves.contains(Integer.valueOf(day)) ? Optional.empty() : agenda.event(day);
    }

    /**
     * Get what the calendar shows: today, then each day ahead up to {@link Tuning#FORECAST_HORIZON}, with the forecasts
     * made today. It changes only with the career: to ask once, not at each frame.
     * 
     * @return The days, in order.
     */
    public List<CareerDay> calendar()
    {
        final List<CareerDay> days = new ArrayList<>();
        for (int lead = 0; lead <= Tuning.FORECAST_HORIZON; lead++)
        {
            days.add(show(day + lead));
        }
        return days;
    }

    /**
     * Tell why no leave can be taken today.
     * 
     * @return The reason, or empty if {@link #takeLeave()} is allowed.
     */
    public Optional<FlowRefusal> leaveRefusal()
    {
        final Availability today = availability(day);
        final Optional<FlowRefusal> refusal;
        if (today.isOpen())
        {
            refusal = Optional.of(FlowRefusal.ALREADY_FREE);
        }
        else if (today == Availability.BLOCKED)
        {
            refusal = Optional.of(FlowRefusal.BLOCKED_DAY);
        }
        else if (character.leaveDays() == 0)
        {
            refusal = Optional.of(FlowRefusal.NO_LEAVE_LEFT);
        }
        else
        {
            refusal = Optional.empty();
        }
        return refusal;
    }

    /**
     * Take a leave day today, on a work day, while some are left.
     * 
     * @return The reason of the refusal, or empty if the leave is taken.
     */
    public Optional<FlowRefusal> takeLeave()
    {
        final Optional<FlowRefusal> refusal = leaveRefusal();
        if (!refusal.isPresent())
        {
            leaves.add(Integer.valueOf(day));
            character = character.withLeaveDays(character.leaveDays() - 1);
        }
        return refusal;
    }

    /**
     * Choose a piece for the next sessions. It stays the one of its kind until another is chosen.
     * 
     * @param item The piece, owned.
     * @throws IllegalArgumentException If the piece is not owned.
     */
    public void choose(GearItem item)
    {
        gear = gear.choose(item);
    }

    /**
     * Choose the piece of a model for the next sessions, the newest one of those owned.
     * 
     * @param model The model.
     * @throws IllegalArgumentException If none is owned.
     */
    public void choose(GearModel model)
    {
        choose(gear.find(model).orElseThrow(() -> new IllegalArgumentException("not owned: " + model)));
    }

    /**
     * Take no piece of a kind to the next sessions.
     * 
     * @param kind The kind, neither the boards nor the wetsuits.
     * @throws IllegalArgumentException If a session needs one.
     */
    public void leave(GearKind kind)
    {
        gear = gear.leave(kind);
    }

    /**
     * Tell why a piece of equipment cannot be bought. The same one can be bought again.
     * 
     * @param piece The piece.
     * @return The reason, or empty if {@link #buy(GearPiece)} is allowed.
     */
    public Optional<FlowRefusal> buyRefusal(GearPiece piece)
    {
        final Optional<FlowRefusal> refusal;
        if (piece.getPrice() > character.money())
        {
            refusal = Optional.of(FlowRefusal.NOT_ENOUGH_MONEY);
        }
        else
        {
            refusal = Optional.empty();
        }
        return refusal;
    }

    /**
     * Buy a new piece of equipment with the money of the character. It is the one of the next sessions at once, but for
     * a suit or a wax that does not fit the water of the day better than the one chosen.
     * 
     * @param piece The piece.
     * @return The reason of the refusal, or empty if it is owned now.
     */
    public Optional<FlowRefusal> buy(GearPiece piece)
    {
        final Optional<FlowRefusal> refusal = buyRefusal(piece);
        if (!refusal.isPresent())
        {
            character = character.spent(piece.getPrice());
            gear = gear.with(piece, getWater());
        }
        return refusal;
    }

    /**
     * Tell why the surf shop cannot repair a piece owned.
     * 
     * @param item The piece.
     * @return The reason, empty if it can.
     */
    public Optional<FlowRefusal> repairRefusal(GearItem item)
    {
        final Optional<FlowRefusal> refusal;
        if (!item.isRepairable())
        {
            refusal = Optional.of(FlowRefusal.NO_REPAIR);
        }
        else if (item.getRepairPrice() > character.money())
        {
            refusal = Optional.of(FlowRefusal.NOT_ENOUGH_MONEY);
        }
        else
        {
            refusal = Optional.empty();
        }
        return refusal;
    }

    /**
     * Have a piece owned repaired, with the money of the character.
     * 
     * @param item The piece.
     * @return The reason if it is refused, empty once done.
     * @throws IllegalArgumentException If the piece is not owned.
     */
    public Optional<FlowRefusal> repair(GearItem item)
    {
        final Optional<FlowRefusal> refusal = repairRefusal(item);
        if (!refusal.isPresent())
        {
            gear = gear.repair(item);
            character = character.spent(item.getRepairPrice());
        }
        return refusal;
    }

    /**
     * Tell why a piece owned cannot be sold.
     * 
     * @param item The piece.
     * @return The reason, empty if it can.
     */
    public Optional<FlowRefusal> sellRefusal(GearItem item)
    {
        return gear.isLastNeeded(item) ? Optional.of(FlowRefusal.LAST_PIECE) : Optional.empty();
    }

    /**
     * Sell a piece owned to the surf shop. If it was the one of the next sessions, the nearest one left takes its
     * place.
     * 
     * @param item The piece.
     * @return The reason if it is refused, empty once done.
     * @throws IllegalArgumentException If the piece is not owned.
     */
    public Optional<FlowRefusal> sell(GearItem item)
    {
        final Optional<FlowRefusal> refusal = sellRefusal(item);
        if (!refusal.isPresent())
        {
            gear = gear.without(item);
            character = character.earned(item.getResalePrice());
        }
        return refusal;
    }

    /**
     * Tell why no session can start today in a slot.
     * 
     * @param slot The slot.
     * @return The reason, or empty if {@link #startSession(Slot, Difficulty)} is allowed.
     */
    public Optional<FlowRefusal> sessionRefusal(Slot slot)
    {
        final Availability today = availability(day);
        final Optional<FlowRefusal> refusal;
        if (session != null)
        {
            refusal = Optional.of(FlowRefusal.SESSION_RUNNING);
        }
        else if (!today.isOpen())
        {
            refusal = Optional.of(today == Availability.WORK ? FlowRefusal.WORK_DAY : FlowRefusal.BLOCKED_DAY);
        }
        else if (isSessionDone())
        {
            refusal = Optional.of(FlowRefusal.SESSION_DONE);
        }
        else if (isPast(slot))
        {
            refusal = Optional.of(FlowRefusal.SLOT_PAST);
        }
        else if (!gear.getSet().has(GearKind.BOARD))
        {
            refusal = Optional.of(FlowRefusal.NO_BOARD);
        }
        else
        {
            refusal = Optional.empty();
        }
        return refusal;
    }

    /**
     * Start the session of a slot of today.
     * 
     * @param slot The slot.
     * @param difficulty The difficulty, that changes no more until its end.
     * @return The session to play, to end with {@link #endSession(CareerCost, LogCount)}.
     * @throws IllegalStateException If {@link #sessionRefusal(Slot)} gives a reason.
     */
    public CareerSession startSession(Slot slot, Difficulty difficulty)
    {
        final Optional<FlowRefusal> refusal = sessionRefusal(slot);
        if (refusal.isPresent())
        {
            throw new IllegalStateException("no session: " + refusal.get());
        }
        session = CareerSession.of(seed,
                                   day,
                                   slot,
                                   gear.getSet(),
                                   character.tired(fatigue),
                                   weather.at(day, slot).water())
                               .with(difficulty)
                               .with(grudges);
        return session;
    }

    /**
     * End the session being played, that left the equipment as it was. Its slot is taken, its fatigue is felt the next
     * day, and it is a row of the log.
     * 
     * @param cost What the session cost.
     * @param count What was counted in it.
     * @throws IllegalStateException If no session is being played.
     */
    public void endSession(CareerCost cost, LogCount count)
    {
        endSession(cost, count, gear.getSet());
    }

    /**
     * End the session being played, with the equipment it left: the character learns from it. One too short to count
     * gives the day back: its slot is still open, it tires and teaches nobody and is no row of the log, and only what
     * it did to the equipment stays.
     * 
     * @param cost What the session cost.
     * @param count What was counted in it.
     * @param back The pieces taken, in their new state, without those lost or broken.
     * @throws IllegalStateException If no session is being played.
     */
    public void endSession(CareerCost cost, LogCount count, GearSet back)
    {
        endSession(cost, count, back, CareerPractice.learn(character.skills(), count));
    }

    /**
     * End the session being played, with what its practice taught.
     * 
     * @param cost What the session cost.
     * @param count What was counted in it.
     * @param back The pieces taken, in their new state, without those lost or broken.
     * @param learned The skills of the character after it, that one too short to count does not give.
     * @throws IllegalStateException If no session is being played.
     */
    public void endSession(CareerCost cost, LogCount count, GearSet back, Skills learned)
    {
        if (session == null)
        {
            throw new IllegalStateException("no session is being played");
        }
        gear = gear.after(back);
        if (!count.isShort())
        {
            before = character.skills();
            character = character.withSkills(learned);
            fatigue += cost.fatigue();
            timeOfDay = session.slot().getStart() + session.slot().getDuration();
            sessions++;
            log = log.with(new LogEntry(day,
                                        session.slot(),
                                        session.difficulty(),
                                        LogConditions.of(Forecast.of(seed, weather, day, day, session.slot())),
                                        count));
        }
        session = null;
    }

    /**
     * Let the day pass: a day at work pays, the form of tomorrow falls with the fatigue of the sessions or comes back
     * with a day without any, its skills fade after too many days without a session, and a new year renews the leave
     * days.
     * 
     * @throws IllegalStateException If a session is being played.
     */
    public void nextDay()
    {
        if (session != null)
        {
            throw new IllegalStateException("a session is being played");
        }
        if (availability(day) == Availability.WORK)
        {
            character = character.paid();
        }
        grudges = grudges.faded();
        character = sessions > 0 ? character.tired(fatigue) : character.rested();
        if (isFading())
        {
            character = character.faded();
        }
        day++;
        if (Calendar.dayOfYear(day) == 1)
        {
            character = character.withLeaveDays(Tuning.CAREER_LEAVE_YEAR);
        }
        timeOfDay = 0.0;
        sessions = 0;
        fatigue = 0.0;
    }

    /**
     * Get the days since the last session.
     * 
     * @return The days, 0 on its day or without any session yet.
     */
    public int getIdleDays()
    {
        return log.getLast().map(entry -> Integer.valueOf(day - entry.day())).orElse(Integer.valueOf(0)).intValue();
    }

    /**
     * Check if the skills of the character fade today, for lack of a session.
     * 
     * @return <code>true</code> if they do.
     */
    public boolean isFading()
    {
        return getIdleDays() > ProgressTuning.FADE_DAYS;
    }

    /**
     * Get what the last session of today changed in the skills of the character.
     * 
     * @return The progress, empty if there was none today.
     */
    public Optional<CareerProgress> getProgress()
    {
        return log.getLast()
                  .filter(entry -> sessions > 0)
                  .map(entry -> new CareerProgress(before, character.skills()));
    }

    /**
     * Get the seed of the game.
     * 
     * @return The seed.
     */
    public long getSeed()
    {
        return seed;
    }

    /**
     * Get the weather of the game.
     * 
     * @return The weather, that of the sessions and of the forecasts.
     */
    public Weather getWeather()
    {
        return weather;
    }

    /**
     * Get the current day.
     * 
     * @return The day index, from 0.
     */
    public int getDay()
    {
        return day;
    }

    /**
     * Get the time of the current day.
     * 
     * @return The end of the last session of the day, in seconds from midnight, 0 before any.
     */
    public double getTimeOfDay()
    {
        return timeOfDay;
    }

    /**
     * Get the character on the current day.
     * 
     * @return The character.
     */
    public Character getCharacter()
    {
        return character;
    }

    /**
     * Get the equipment owned.
     * 
     * @return The equipment, with the pieces chosen for the next session.
     */
    public Gear getGear()
    {
        return gear;
    }

    /**
     * Get the water temperature of a day.
     * 
     * @param weather The weather.
     * @param day The day index, from 0.
     * @return The temperature in the morning, in degrees Celsius.
     */
    private static double getWater(Weather weather, int day)
    {
        return weather.at(day, Slot.MORNING).water();
    }

    /**
     * Get the water temperature of the current day, which has no change worth a suit from slot to slot.
     * 
     * @return The temperature in the morning, in degrees Celsius.
     */
    public double getWater()
    {
        return getWater(weather, day);
    }

    /**
     * Check if the session of the day is done.
     * 
     * @return <code>true</code> if no other can start today.
     */
    public boolean isSessionDone()
    {
        return sessions >= Tuning.CAREER_SESSIONS;
    }

    /**
     * Get the log of the sessions.
     * 
     * @return The log.
     */
    public LogBook getLog()
    {
        return log;
    }

    /**
     * Keep what the other surfers hold against the player at the end of the session, before {@link #endSession}: a
     * session too short to count does not make them forget.
     * 
     * @param held The grudges.
     */
    public void remember(Grudges held)
    {
        grudges = held;
    }

    /**
     * Get what the surfers of the coast hold against the player.
     * 
     * @return The grudges.
     */
    public Grudges getGrudges()
    {
        return grudges;
    }

    /**
     * Get the session being played.
     * 
     * @return The session, or empty if none.
     */
    public Optional<CareerSession> getSession()
    {
        return Optional.ofNullable(session);
    }

    /**
     * Check if a slot of today is past.
     * 
     * @param slot The slot.
     * @return <code>true</code> if it started before the time of the day.
     */
    private boolean isPast(Slot slot)
    {
        return slot.getStart() < timeOfDay;
    }

    /**
     * Get the slot of today to go to first: the best one still open.
     * 
     * @return The slot, the first one when all are past.
     */
    public Slot getBestSlot()
    {
        return show(day).bestLeft().map(CareerSlot::slot).orElse(Slot.DAWN);
    }

    /**
     * Show a day of the calendar.
     * 
     * @param target The day index, today or later.
     * @return The day.
     */
    private CareerDay show(int target)
    {
        final boolean today = target == day;
        final List<CareerSlot> slots = new ArrayList<>();
        for (final Slot slot : Slot.values())
        {
            final Forecast forecast = Forecast.of(seed, weather, day, target, slot);
            slots.add(new CareerSlot(forecast,
                                     today && isPast(slot),
                                     today && !sessionRefusal(slot).isPresent(),
                                     CareerReach.isOut(forecast)));
        }
        return new CareerDay(target,
                             availability(target),
                             slots,
                             BreezeWindow.of(seed, weather, day, target).orElse(null));
    }
}
