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

import java.util.Optional;

/**
 * The flow of the game, without rendering: the screen shown and the moves allowed from it. From the menu to the
 * preparation (character, calendar, equipment), from there to the session, then back to the calendar the same day. The
 * options are beside, from the menu and back to it.
 */
public final class Flow
{
    /** What the player chose in the options. */
    private final Settings settings;
    /** The screen shown. */
    private FlowScreen screen = FlowScreen.MENU;
    /** The slot chosen for the session. */
    private Slot slot = Slot.DAWN;
    /** <code>true</code> if the game in progress is saved. */
    private boolean saved;
    /** The game in progress, <code>null</code> before the first one. */
    private Career career;
    /** The session being played, <code>null</code> if none. */
    private CareerSession session;

    /**
     * Create the flow, on the menu and without a game, with settings by default that are not stored.
     */
    public Flow()
    {
        this(new Settings());
    }

    /**
     * Create the flow, on the menu and without a game.
     * 
     * @param settings What the player chose in the options.
     */
    public Flow(Settings settings)
    {
        super();
        this.settings = settings;
    }

    /**
     * Tell why a move is refused now, for the screens to disable it and to say why.
     * 
     * @param move The move.
     * @return The reason, or empty if the move is allowed.
     */
    public Optional<FlowRefusal> refusal(FlowMove move)
    {
        final Optional<FlowRefusal> refusal;
        if (!move.isFrom(screen))
        {
            refusal = Optional.of(FlowRefusal.NOT_FROM_HERE);
        }
        else if (move == FlowMove.CONTINUE && (!saved || career == null))
        {
            refusal = Optional.of(FlowRefusal.NO_SAVED_GAME);
        }
        else if (move == FlowMove.GO_SURFING)
        {
            refusal = career.sessionRefusal(slot);
        }
        else
        {
            refusal = Optional.empty();
        }
        return refusal;
    }

    /**
     * Ask for a move, done if it is allowed.
     * 
     * @param move The move.
     * @return The reason of the refusal, nothing being changed, or empty if the move is done.
     */
    public Optional<FlowRefusal> ask(FlowMove move)
    {
        final Optional<FlowRefusal> refusal = refusal(move);
        if (!refusal.isPresent())
        {
            apply(move);
        }
        return refusal;
    }

    /**
     * End the session being played: back to the calendar of the same day, or to the menu after a quick session.
     * 
     * @param cost What the session cost, without effect after a quick session.
     * @return The reason of the refusal, or empty if the session is ended.
     */
    public Optional<FlowRefusal> endSession(CareerCost cost)
    {
        final Optional<FlowRefusal> refusal;
        if (screen != FlowScreen.SESSION)
        {
            refusal = Optional.of(FlowRefusal.NOT_FROM_HERE);
        }
        else
        {
            refusal = Optional.empty();
            session = null;
            if (career != null && career.getSession().isPresent())
            {
                career.endSession(cost);
                screen = FlowScreen.CALENDAR;
            }
            else
            {
                screen = FlowScreen.MENU;
            }
        }
        return refusal;
    }

    /**
     * Choose the slot of the next session. Whether a session can start in it is told by the refusal of {@link
     * FlowMove#GO_SURFING}.
     * 
     * @param slot The slot.
     */
    public void setSlot(Slot slot)
    {
        this.slot = slot;
    }

    /**
     * Tell if the game in progress is saved, so that {@link FlowMove#CONTINUE} can resume it. It is for the save, which
     * does not exist yet.
     * 
     * @param saved <code>true</code> if saved.
     */
    public void setSaved(boolean saved)
    {
        this.saved = saved;
    }

    /**
     * Get what the player chose in the options.
     * 
     * @return The settings.
     */
    public Settings getSettings()
    {
        return settings;
    }

    /**
     * Get the screen shown.
     * 
     * @return The screen.
     */
    public FlowScreen getScreen()
    {
        return screen;
    }

    /**
     * Get the slot chosen for the session.
     * 
     * @return The slot, the first one on a new day.
     */
    public Slot getSlot()
    {
        return slot;
    }

    /**
     * Get the game in progress.
     * 
     * @return The game, always there in the preparation, or empty before the first one.
     */
    public Optional<Career> getCareer()
    {
        return Optional.ofNullable(career);
    }

    /**
     * Get the session being played.
     * 
     * @return The session, always there on its screen, or empty on the others.
     */
    public Optional<CareerSession> getSession()
    {
        return Optional.ofNullable(session);
    }

    /**
     * Start a new game, on its calendar.
     */
    private void newGame()
    {
        career = new Career(Tuning.CAREER_SEED);
        saved = false;
        slot = Slot.DAWN;
        screen = FlowScreen.CALENDAR;
    }

    /**
     * Do an allowed move.
     * 
     * @param move The move.
     */
    private void apply(FlowMove move)
    {
        switch (move)
        {
            case NEW_GAME -> newGame();
            case QUICK_SESSION ->
            {
                session = CareerSession.quick();
                screen = FlowScreen.SESSION;
            }
            case GO_SURFING ->
            {
                session = career.startSession(slot);
                screen = FlowScreen.SESSION;
            }
            case NEXT_DAY ->
            {
                career.nextDay();
                slot = Slot.DAWN;
                screen = FlowScreen.CALENDAR;
            }
            case OPTIONS -> screen = FlowScreen.OPTIONS;
            case CHARACTER -> screen = FlowScreen.CHARACTER;
            case EQUIPMENT -> screen = FlowScreen.EQUIPMENT;
            case MENU -> screen = FlowScreen.MENU;
            default -> screen = FlowScreen.CALENDAR;
        }
    }
}
