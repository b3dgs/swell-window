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
package com.b3dgs.swellwindow.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearStack;
import com.b3dgs.swellwindow.screen.gear.GearBox;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenCue;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * All that the player owns (REQ-11): a box for each piece, the same ones in one box with their number, their state
 * under them, those taken to the next session marked. A press on a box chooses it, to know what it is worth and to
 * take it or to leave it with the button, or with a second press. The surf shop repairs it, or buys it once the player
 * confirmed.
 */
final class InventoryScreen extends GearScreen
{
    /** Identifier of the button that takes the piece chosen to the next session, or leaves it. */
    static final String TAKE = "take";
    /** Identifier of the box that goes to the next page. */
    static final String MORE = "more";

    /** Identifier of the button that has the piece chosen repaired. */
    static final String REPAIR = "repair";
    /** Identifier of the button that asks if the piece chosen is to be sold. */
    static final String SELL = "sell";
    /** Identifier of the answer that keeps the piece. */
    static final String KEEP = "keep-it";
    /** Identifier of the answer that sells the piece. */
    static final String SOLD = "sold";
    /** Rank of the first of the two rows of the buttons of the surf shop. */
    private static final int ROW_TRADE = ROW_BUTTONS - 2;
    /** Boxes in a row. */
    private static final int COLUMNS = 12;
    /** Boxes in a page, that of the next page among them. */
    static final int BOXES = 3 * COLUMNS;
    /** Space from a box to the next. */
    private static final int PITCH = 100;
    /** Height of a row. */
    private static final int ROW_PITCH = 106;
    /** Width of a box. */
    private static final int BOX_WIDTH = 96;
    /** Height of a box. */
    private static final int BOX_HEIGHT = 102;
    /** Height of the picture in a box. */
    private static final int PICTURE_HEIGHT = 82;
    /** Space between a box and the gauge in it. */
    private static final int GAUGE_MARGIN = 8;
    /** Width of the buttons of the surf shop. */
    private static final int TRADE_WIDTH = 270;
    /** Space between these buttons and what is around them. */
    private static final int TRADE_SPACE = 8;
    /** Height of these buttons. */
    private static final int TRADE_HEIGHT = 60;
    /** What is said of a piece. */
    private static final ScreenArea PIECE = new ScreenArea(ScreenLayout.LEFT,
                                                           450,
                                                           ScreenLayout.WIDTH - TRADE_WIDTH - TRADE_SPACE,
                                                           2 * TRADE_HEIGHT + TRADE_SPACE);
    /** The first button of the surf shop. */
    private static final ScreenArea FIRST_TRADE = new ScreenArea(ScreenLayout.RIGHT - TRADE_WIDTH,
                                                                 PIECE.y(),
                                                                 TRADE_WIDTH,
                                                                 TRADE_HEIGHT);
    /** The second button of the surf shop. */
    private static final ScreenArea SECOND_TRADE = new ScreenArea(FIRST_TRADE.x(),
                                                                  PIECE.y() + TRADE_HEIGHT + TRADE_SPACE,
                                                                  TRADE_WIDTH,
                                                                  TRADE_HEIGHT);
    /** Width of what it is. */
    private static final int NAME_WIDTH = 500;
    /** Lines of what it is, and of what is said of it. */
    private static final int LINES = 5;
    /** Lines of its name. */
    private static final int NAME_LINES = 2;

    /** The boxes, the kinds one after the other. */
    private final List<GearStack> stacks = new ArrayList<>();
    /** The rank of the first box of the page. */
    private final int first;
    /** The box chosen. */
    private final GearStack chosen;

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    InventoryScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.INVENTORY);
        final Gear gear = career.getGear();
        for (final GearKind kind : GearKind.values())
        {
            stacks.addAll(gear.getStacks(kind));
        }
        chosen = getChosen();
        first = stacks.indexOf(chosen) / getPageSize() * getPageSize();
        for (int rank = first; rank < getEnd(); rank++)
        {
            final GearStack stack = stacks.get(rank);
            page.addCell(getRow(rank), id(stack.item()), area(rank - first), true, () -> press(stack));
        }
        if (isPaged())
        {
            page.addCell(getRow(first + BOXES - 1), MORE, area(BOXES - 1), true, this::turn);
        }
        addTrade();
        final boolean taken = gear.isChosen(chosen.item());
        page.addButton(ROW_BUTTONS,
                       TAKE,
                       OWN_BUTTON,
                       texts.get(taken && !chosen.item().getKind().isNeeded() ? "action.leave-it" : "action.take"),
                       !taken || !chosen.item().getKind().isNeeded(),
                       this::toggle);
    }

    /**
     * Add the buttons of the surf shop for the piece chosen: its repair and its sale, or the answers to the question
     * asked before the sale.
     */
    private void addTrade()
    {
        final GearItem item = chosen.item();
        final String sale = texts.get("action.sell", Integer.toString(item.getResalePrice()));
        if (flow.isSelling())
        {
            page.addButton(ROW_TRADE, KEEP, FIRST_TRADE, texts.get("action.keep-it"), true, () -> flow.setItem(item));
            page.addButton(ROW_TRADE + 1, SOLD, SECOND_TRADE, sale, true, this::sell);
        }
        else
        {
            page.addButton(ROW_TRADE,
                           REPAIR,
                           FIRST_TRADE,
                           item.isRepairable() ? texts.get("action.repair", Integer.toString(item.getRepairPrice()))
                                               : texts.get("action.no-repair"),
                           !career.repairRefusal(item).isPresent(),
                           this::repair);
            page.addButton(ROW_TRADE + 1,
                           SELL,
                           SECOND_TRADE,
                           sale,
                           !career.sellRefusal(item).isPresent(),
                           this::askSale);
        }
    }

    /**
     * Have the piece chosen repaired.
     */
    private void repair()
    {
        final GearItem item = chosen.item();
        career.repair(item);
        art.tell(ScreenCue.BUY);
        flow.setItem(item.repaired());
    }

    /**
     * Ask if the piece chosen is to be sold.
     */
    private void askSale()
    {
        flow.setItem(chosen.item());
        flow.askSale();
    }

    /**
     * Sell the piece chosen, once confirmed.
     */
    private void sell()
    {
        career.sell(chosen.item());
        art.tell(ScreenCue.BUY);
        flow.setItem(null);
    }

    /**
     * Get the identifier of a box.
     * 
     * @param item The piece in it.
     * @return The identifier.
     */
    static String id(GearItem item)
    {
        return "item-" + item.id();
    }

    /**
     * Get the box to speak of first: the one the player chose, or else the first one, the board taken as a rule.
     * 
     * @return The box.
     */
    private GearStack getChosen()
    {
        final Optional<GearItem> asked = flow.getItem();
        final Gear gear = career.getGear();
        return stacks.stream()
                     .filter(stack -> asked.filter(stack::isSame).isPresent())
                     .findFirst()
                     .or(() -> stacks.stream().filter(stack -> gear.isChosen(stack.item())).findFirst())
                     .orElse(stacks.get(0));
    }

    /**
     * Check if there are more boxes than a page has.
     * 
     * @return <code>true</code> if a box goes to the next page.
     */
    private boolean isPaged()
    {
        return stacks.size() > BOXES;
    }

    /**
     * Get the number of pieces in a page.
     * 
     * @return The number of boxes.
     */
    private int getPageSize()
    {
        return isPaged() ? BOXES - 1 : BOXES;
    }

    /**
     * Get the rank after the last box of the page.
     * 
     * @return The rank.
     */
    private int getEnd()
    {
        return Math.min(stacks.size(), first + getPageSize());
    }

    /**
     * Get the row of a box, for the keys.
     * 
     * @param rank The rank of the box.
     * @return The rank of its row.
     */
    private int getRow(int rank)
    {
        return ROW_GEAR + (rank - first) / COLUMNS;
    }

    /**
     * Get the place of a box.
     * 
     * @param rank Its rank in the page.
     * @return The place.
     */
    private static ScreenArea area(int rank)
    {
        return new ScreenArea(ScreenLayout.LEFT + rank % COLUMNS * PITCH,
                              GEAR_TOP + rank / COLUMNS * ROW_PITCH,
                              BOX_WIDTH,
                              BOX_HEIGHT);
    }

    /**
     * Choose a box, or take what is in it if it was chosen already.
     * 
     * @param stack The box.
     */
    private void press(GearStack stack)
    {
        if (stack.equals(chosen) && flow.getItem().isPresent())
        {
            toggle();
        }
        else
        {
            flow.setItem(stack.item());
        }
    }

    /**
     * Take the piece chosen to the next session, or leave it if it is taken and is not needed.
     */
    private void toggle()
    {
        final GearItem item = chosen.item();
        if (!career.getGear().isChosen(item))
        {
            career.choose(item);
        }
        else if (!item.getKind().isNeeded())
        {
            career.leave(item.getKind());
        }
        flow.setItem(item);
    }

    /**
     * Go to the next page, or to the first one after the last.
     */
    private void turn()
    {
        flow.setItem(stacks.get(getEnd() % stacks.size()).item());
    }

    @Override
    String getFirstFocus()
    {
        // the answer that sells nothing
        return flow.isSelling() ? KEEP : id(chosen.item());
    }

    @Override
    void composeGear(ScreenCanvas target)
    {
        for (int rank = 0; rank < BOXES; rank++)
        {
            if (first + rank < getEnd())
            {
                composeBox(target, stacks.get(first + rank), area(rank));
            }
            else if (rank == BOXES - 1 && isPaged())
            {
                composeMore(target, area(rank));
            }
            else
            {
                target.frame(ScreenFrame.BUTTON_DISABLED, area(rank));
            }
        }
        composePiece(target, getNamed());
    }

    /**
     * Get the box to speak of: the one that has the focus, else the one chosen.
     * 
     * @return The box.
     */
    private GearStack getNamed()
    {
        final String focus = page.getFocus().orElse("");
        return stacks.stream().filter(stack -> id(stack.item()).equals(focus)).findFirst().orElse(chosen);
    }

    /**
     * Compose a box.
     * 
     * @param target What is shown.
     * @param stack What is in it.
     * @param area Its place.
     */
    private void composeBox(ScreenCanvas target, GearStack stack, ScreenArea area)
    {
        final GearBox box = new GearBox(art, target);
        target.frame(stack.equals(chosen) ? ScreenFrame.SELECTED : ScreenFrame.BUTTON, area);
        box.picture(stack.item().piece(),
                    new ScreenArea(area.x(), area.y() + 2, area.width(), PICTURE_HEIGHT),
                    1);
        box.count(area, stack.count());
        box.state(new ScreenArea(area.x() + GAUGE_MARGIN,
                                 area.y() + area.height() - GAUGE_MARGIN - GearBox.GAUGE_HEIGHT,
                                 area.width() - 2 * GAUGE_MARGIN,
                                 GearBox.GAUGE_HEIGHT),
                  stack.item());
        if (career.getGear().isChosen(stack.item()))
        {
            box.chosen(area);
        }
    }

    /**
     * Compose the box that goes to the next page.
     * 
     * @param target What is shown.
     * @param area Its place.
     */
    private void composeMore(ScreenCanvas target, ScreenArea area)
    {
        final int pages = (stacks.size() + getPageSize() - 1) / getPageSize();
        target.frame(ScreenFrame.BUTTON, area);
        target.icon("next", area.x() + (area.width() - ScreenLayout.ICON) / 2, area.y() + ScreenLayout.PADDING);
        target.text(first / getPageSize() + 1 + "/" + pages,
                    new ScreenArea(area.x(), area.y() + area.height() / 2, area.width(), ScreenLayout.ICON),
                    TextAlign.CENTER,
                    ScreenLayout.INK);
    }

    /**
     * Compose what a piece is, its state, then what it changes.
     * 
     * @param target What is shown.
     * @param stack The box.
     */
    private void composePiece(ScreenCanvas target, GearStack stack)
    {
        final GearItem item = stack.item();
        final int left = PIECE.x() + ScreenLayout.PADDING;
        final int top = PIECE.y() + (PIECE.height() - LINES * ScreenLayout.LINE) / 2;
        final int worth = left + NAME_WIDTH + ScreenLayout.PADDING;
        final StringBuilder state = new StringBuilder(texts.get("gear.owned", Integer.toString(stack.count())));
        if (item.getKind() != GearKind.COVER)
        {
            state.insert(0, texts.get("gear.state", texts.percent(item.state())) + ". ");
        }
        target.frame(ScreenFrame.INSET, PIECE);
        target.text(pieces.getName(item.piece()),
                    new ScreenArea(left, top, NAME_WIDTH, NAME_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(state.toString(),
                    new ScreenArea(left, top + NAME_LINES * ScreenLayout.LINE, NAME_WIDTH, ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(texts.get(career.getGear().isChosen(item) ? "gear.taken" : "gear.left"),
                    new ScreenArea(left,
                                   top + (NAME_LINES + 1) * ScreenLayout.LINE,
                                   NAME_WIDTH,
                                   ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(getTradeText(item),
                    new ScreenArea(left,
                                   top + (LINES - 1) * ScreenLayout.LINE,
                                   NAME_WIDTH,
                                   ScreenLayout.LINE),
                    TextAlign.LEFT,
                    flow.isSelling() ? ScreenLayout.WARNING : ScreenLayout.INK);
        target.text(pieces.getWorth(item),
                    new ScreenArea(worth,
                                   top,
                                   PIECE.x() + PIECE.width() - ScreenLayout.PADDING - worth,
                                   LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
    }

    /**
     * Get what is said of the repair and of the sale of a piece: the question asked, or why the shop refuses.
     * 
     * @param item The piece.
     * @return The text, empty for nothing to say.
     */
    private String getTradeText(GearItem item)
    {
        final Optional<FlowRefusal> repair = career.repairRefusal(item).filter(why -> why != FlowRefusal.NO_REPAIR);
        final String text;
        if (flow.isSelling())
        {
            text = texts.get("gear.sell-it");
        }
        else
        {
            text = repair.or(() -> career.sellRefusal(item)).map(why -> texts.get("refusal", why)).orElse("");
        }
        return text;
    }
}
