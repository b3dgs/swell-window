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
package com.b3dgs.swellwindow.flow;

import java.util.Optional;

import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerPractice;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.career.CareerStart;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.career.QuickSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.settings.Settings;

/**
 * The flow of the game, without rendering: the screen shown and the moves allowed from it. From the menu to the
 * preparation (character, calendar, equipment, inventory and shop, log), from there to the session, then back to the
 * calendar the same day. The options and the quick session are beside, from the menu and back to it. The game in
 * progress is the one of the save when the application starts, and is saved as soon as it changes.
 */
public final class Flow
{
    /** What the player chose in the options. */
    private final Settings settings;
    /** Where the game in progress is saved. */
    private final SaveSlot saves;
    /** What the player set for the quick session, kept as long as the application lasts. */
    private final QuickSession quick = new QuickSession();
    /** What draws the year of the next new game. */
    private long year = Tuning.CAREER_SEED;
    /** The screen shown. */
    private FlowScreen screen = FlowScreen.MENU;
    /** The slot chosen for the session. */
    private Slot slot = Slot.DAWN;
    /** The game in progress, <code>null</code> before the first one. */
    private Career career;
    /** The session being played, <code>null</code> if none. */
    private CareerSession session;
    /** The piece of gear chosen in the surf shop, <code>null</code> for none. */
    private GearPiece piece;
    /** The piece owned chosen in the inventory, <code>null</code> for none. */
    private GearItem item;
    /** If the player is asked to confirm the sale of the piece chosen in the inventory. */
    private boolean selling;
    /** If the piece chosen was bought since: it has to be chosen again for another one. */
    private boolean bought;

    /**
     * Create the flow, on the menu and without a game, with settings by default that are not stored.
     */
    public Flow()
    {
        this(new Settings());
    }

    /**
     * Create the flow, on the menu and without a game, the next one not being stored.
     * 
     * @param settings What the player chose in the options.
     */
    public Flow(Settings settings)
    {
        this(settings, new SaveSlot());
    }

    /**
     * Create the flow, on the menu, with the saved game if there is one.
     * 
     * @param settings What the player chose in the options.
     * @param saves Where the game in progress is saved.
     */
    public Flow(Settings settings, SaveSlot saves)
    {
        super();
        this.settings = settings;
        this.saves = saves;
        career = saves.load().orElse(null);
        if (career != null)
        {
            slot = career.getBestSlot();
        }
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
        else if (move == FlowMove.CONTINUE && career == null)
        {
            refusal = Optional.of(saves.isUnread() ? FlowRefusal.UNREAD_GAME : FlowRefusal.NO_SAVED_GAME);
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
            save();
        }
        return refusal;
    }

    /**
     * Keep what the other surfers hold against the player, before the end of a session of a game: nobody remembers a
     * quick session.
     * 
     * @param held The grudges.
     */
    public void remember(Grudges held)
    {
        if (career != null && career.getSession().isPresent())
        {
            career.remember(held);
        }
    }

    /**
     * End the session being played, that left the equipment as it was.
     * 
     * @param cost What the session cost, without effect after a quick session.
     * @param count What was counted in it, for the log of the game, without effect after a quick session.
     * @return The reason of the refusal, or empty if the session is ended.
     */
    public Optional<FlowRefusal> endSession(CareerCost cost, LogCount count)
    {
        final CareerSession last = session;
        return last == null ? Optional.of(FlowRefusal.NOT_FROM_HERE)
                            : endSession(cost, count, last.gear(), CareerPractice.learn(last.skills(), count));
    }

    /**
     * End the session being played: back to the calendar of the same day, or to the menu after a quick session.
     * 
     * @param cost What the session cost, without effect after a quick session.
     * @param count What was counted in it, for the log of the game, without effect after a quick session.
     * @param back The pieces of the equipment taken, in their new state, without effect after a quick session.
     * @param learned The skills of the surfer after it, without effect after a quick session.
     * @return The reason of the refusal, or empty if the session is ended.
     */
    public Optional<FlowRefusal> endSession(CareerCost cost, LogCount count, GearSet back, Skills learned)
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
                career.endSession(cost, count, back, learned);
                save();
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
     * Choose the piece of gear to buy in the surf shop. Whether it can be bought is told by {@link
     * Career#buyRefusal(GearPiece)}.
     * 
     * @param piece The piece.
     */
    public void setPiece(GearPiece piece)
    {
        this.piece = piece;
        bought = false;
    }

    /**
     * Choose a piece of the inventory, to look at. It changes nothing of what is taken to the next session.
     * 
     * @param item The piece, owned.
     */
    public void setItem(GearItem item)
    {
        this.item = item;
        selling = false;
    }

    /**
     * Ask if the piece chosen in the inventory is to be sold: nothing is sold by a single press. Another choice forgets
     * the question.
     */
    public void askSale()
    {
        selling = item != null;
    }

    /**
     * Check if the player is asked to confirm the sale of the piece chosen in the inventory.
     * 
     * @return <code>true</code> if it is.
     */
    public boolean isSelling()
    {
        return selling;
    }

    /**
     * Get the piece chosen in the inventory.
     * 
     * @return The piece, or empty as long as none was chosen since the inventory was entered.
     */
    public Optional<GearItem> getItem()
    {
        return Optional.ofNullable(item);
    }

    /**
     * Tell why the piece chosen cannot be bought.
     * 
     * @return The reason, or empty if {@link #buy()} is allowed: {@link FlowRefusal#NOT_FROM_HERE} without a piece
     *         chosen since the last purchase.
     */
    public Optional<FlowRefusal> buyRefusal()
    {
        return piece == null || bought ? Optional.of(FlowRefusal.NOT_FROM_HERE) : career.buyRefusal(piece);
    }

    /**
     * Buy the piece chosen, once: pressing again buys nothing more.
     * 
     * @return The reason of the refusal, or empty if it is owned now.
     */
    public Optional<FlowRefusal> buy()
    {
        final Optional<FlowRefusal> refusal = buyRefusal();
        if (!refusal.isPresent())
        {
            career.buy(piece);
            bought = true;
        }
        return refusal;
    }

    /**
     * Get the piece of gear chosen in the surf shop.
     * 
     * @return The piece, or empty as long as none was chosen since the shop was entered.
     */
    public Optional<GearPiece> getPiece()
    {
        return Optional.ofNullable(piece);
    }

    /**
     * Save the game in progress if it changed: a move and the end of a session do it. To call after another change,
     * such as a choice of gear or a leave day.
     */
    public void save()
    {
        if (career != null)
        {
            saves.write(career);
        }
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
     * @return The slot, the best one on a new day.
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
     * Set what draws the years of the new games and the quick sessions at random. Without it they are always the same.
     * 
     * @param seed The seed.
     */
    public void seed(long seed)
    {
        year = seed;
        quick.seed(seed);
    }

    /**
     * Get what the player set for the quick session.
     * 
     * @return The quick session, to change on its screen.
     */
    public QuickSession getQuick()
    {
        return quick;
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
     * Start a new game, or ask first if it replaces the one in progress, or a saved one that could not be read.
     */
    private void askNewGame()
    {
        if (career == null && !saves.isAtRisk())
        {
            newGame();
        }
        else
        {
            screen = FlowScreen.CONFIRM;
        }
    }

    /**
     * Start a new game, on its calendar, in a year of its own.
     */
    private void newGame()
    {
        final CareerStart start = CareerStart.find(year);
        // the next one has another year
        year = CareerStart.getNext(start.seed());
        career = new Career(start.seed(), start.day());
        slot = career.getBestSlot();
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
            case CONTINUE -> screen = FlowScreen.CALENDAR;
            case NEW_GAME -> askNewGame();
            case REPLACE_GAME -> newGame();
            case QUICK_START ->
            {
                session = quick.create(settings.getDifficulty());
                screen = FlowScreen.SESSION;
            }
            case GO_SURFING ->
            {
                session = career.startSession(slot, settings.getDifficulty());
                screen = FlowScreen.SESSION;
            }
            case NEXT_DAY ->
            {
                career.nextDay();
                slot = career.getBestSlot();
                screen = FlowScreen.CALENDAR;
            }
            case INVENTORY ->
            {
                setItem(null);
                screen = FlowScreen.INVENTORY;
            }
            case SHOP ->
            {
                piece = null;
                screen = FlowScreen.SHOP;
            }
            // the other moves have the name of their screen
            default -> screen = FlowScreen.valueOf(move.name());
        }
    }
}
