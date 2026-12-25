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

import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearWarning;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * What the screens of the preparation share: the tabs, the money and the leave days, the line that says what the
 * session is or why it is refused, and the buttons. Going back from one goes to the menu, but from the skills,
 * which go back to the character, and from the inventory and the surf shop, which go back to the equipment.
 */
abstract class PreparationScreen extends ScreenView
{
    /** Rank of the first row of widgets of a screen, under the tabs. */
    protected static final int ROW_CONTENT = 1;
    /** Rank of the row of the buttons, under the widgets of a screen. */
    protected static final int ROW_BUTTONS = 100;
    /** Identifier of the button that lets the day pass, never refused. */
    protected static final String NEXT_DAY = "next-day";

    /** The button of a screen of its own, between those that all have. */
    protected static final ScreenArea OWN_BUTTON = button(248, 320);

    /** Between two sentences. */
    private static final String SPACE = " ";
    /** Icon of what is refused or to be looked at. */
    private static final String WARNING = "warning";
    /** Group of the texts of the refusals. */
    private static final String REFUSAL = "refusal";
    /** The panel. */
    private static final ScreenArea PANEL = new ScreenArea(18, 57, 1244, 654);
    /** Left of the first tab. */
    private static final int TAB_LEFT = 24;
    /** Top of the tabs. */
    private static final int TAB_TOP = 9;
    /** Width of a tab. */
    private static final int TAB_WIDTH = 262;
    /** Width of the last tab, whose name is short in every language. */
    private static final int TAB_LAST_WIDTH = 184;
    /** Width of the edge at the right of a tab, that is drawn whole. */
    private static final int TAB_EDGE = 12;
    /** Height of a tab. */
    private static final int TAB_HEIGHT = 48;
    /** Space from a tab to the next. */
    private static final int TAB_PITCH = 268;
    /** Rank of the last tab. */
    private static final int TAB_LAST = 3;
    /** Left of the text in a tab. */
    private static final int TAB_TEXT = 52;
    /** How much lower the text of a tab not selected is. */
    private static final int TAB_LOWER = 4;
    /** Top of the money and of the leave days. */
    private static final int HEADER_TOP = 16;
    /** Left of the money. */
    private static final int MONEY_LEFT = 1026;
    /** Left of the leave days. */
    private static final int LEAVE_LEFT = 1168;
    /** Width of the number of the money. */
    private static final int MONEY_WIDTH = 98;
    /** Width of the number of the leave days. */
    private static final int LEAVE_WIDTH = 50;
    /** The button that goes to the menu. */
    private static final ScreenArea MENU = button(40, 192);
    /** The button that starts the session. */
    private static final ScreenArea SURF = button(584, 320);
    /** The button that lets the day pass. */
    private static final ScreenArea NEXT = button(920, 320);

    /** The game in progress. */
    protected final Career career;
    /** The screen of the flow whose tab is the one of this screen. */
    private final FlowScreen shown;
    /** The names of the columns told in turn. */
    private ScreenNames turn = ScreenNames.of(0);

    /**
     * Create a screen with the tabs and the buttons.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     * @param shown The screen of the flow whose tab is the one of this screen.
     */
    PreparationScreen(ScreenArt art, Flow flow, FlowScreen shown)
    {
        super(art, flow);
        this.shown = shown;
        career = flow.getCareer().orElseThrow(IllegalStateException::new);
        addTab(0, FlowMove.CHARACTER);
        addTab(1, FlowMove.CALENDAR);
        addTab(2, FlowMove.EQUIPMENT);
        addTab(TAB_LAST, FlowMove.LOG);
        addMove("menu", MENU, FlowMove.MENU);
        addMove("go-surfing", SURF, FlowMove.GO_SURFING);
        addMove(NEXT_DAY, NEXT, FlowMove.NEXT_DAY);
    }

    /**
     * Create the screen of a flow in the preparation, to open.
     * 
     * @param art What to draw with.
     * @param flow The flow, on a screen of the preparation.
     * @return The screen.
     */
    static ScreenView createTab(ScreenArt art, Flow flow)
    {
        return switch (flow.getScreen())
        {
            case CHARACTER, SKILLS -> CharacterScreen.create(art, flow, flow.getScreen());
            case EQUIPMENT -> new EquipmentScreen(art, flow);
            case INVENTORY -> new InventoryScreen(art, flow);
            case SHOP -> new ShopScreen(art, flow);
            case LOG -> new LogScreen(art, flow);
            default -> new CalendarScreen(art, flow);
        };
    }

    /**
     * Get the place of a button of the last row.
     * 
     * @param left The left.
     * @param width The width.
     * @return The place.
     */
    protected static final ScreenArea button(int left, int width)
    {
        return new ScreenArea(left, ScreenLayout.BUTTON_TOP, width, ScreenLayout.BUTTON_HEIGHT);
    }

    /**
     * Get the identifier of a tab.
     * 
     * @param screen Its screen.
     * @return The identifier.
     */
    protected static final String tab(FlowScreen screen)
    {
        return "tab-" + ScreenTexts.id(screen);
    }

    /**
     * Compose what the screen shows in the panel.
     * 
     * @param target What is shown.
     */
    abstract void composeContent(ScreenCanvas target);

    /**
     * Get the text of a session allowed.
     * 
     * @param right <code>true</code> if the equipment taken has nothing missing nor unfit.
     * @return The slot, then the equipment, or that it is to be looked at.
     */
    private String getSessionText(boolean right)
    {
        final GearSet gear = career.getGear().getSet();
        return texts.get("session.slot", texts.get("slot", flow.getSlot()))
               + SPACE
               + (right ? texts.get("session.gear",
                                    gear.getBoard().map(texts::gear).orElseThrow(),
                                    gear.getSuit().map(texts::gear).orElseThrow())
                        : texts.get("session.check"));
    }

    /**
     * Tell the names of columns in turn, as long as the game is new.
     * 
     * @param count The number of columns.
     */
    protected final void tellNames(int count)
    {
        if (career.getLog().entries().size() < ScreenTuning.SCREEN_NAMES_SESSIONS)
        {
            turn = ScreenNames.of(count);
        }
    }

    /**
     * Get the column whose name is told now, without any pointer.
     * 
     * @return Its rank, under 0 for none.
     */
    protected final int getTold()
    {
        return turn.getRank();
    }

    @Override
    final boolean follow(double stepSeconds, boolean moved)
    {
        if (moved)
        {
            turn.reset();
        }
        return turn.update(stepSeconds);
    }

    @Override
    String getOtherFocus()
    {
        return NEXT_DAY;
    }

    @Override
    final void compose(ScreenCanvas target)
    {
        target.shade();
        target.panel(PANEL);
        composeTab(target, 0, FlowScreen.CHARACTER);
        composeTab(target, 1, FlowScreen.CALENDAR);
        composeTab(target, 2, FlowScreen.EQUIPMENT);
        composeTab(target, TAB_LAST, FlowScreen.LOG);
        composeCount(target, "money", MONEY_LEFT, MONEY_WIDTH, career.getCharacter().money());
        composeCount(target, "leave-days", LEAVE_LEFT, LEAVE_WIDTH, career.getCharacter().leaveDays());
        composeContent(target);
        composeSession(target);
    }

    @Override
    void back()
    {
        flow.ask(FlowMove.MENU);
    }

    /**
     * Add a line of information: an icon and a text.
     * 
     * @param target What is shown.
     * @param top The top of the line.
     * @param icon The name of the icon.
     * @param text The text.
     */
    protected static final void composeLine(ScreenCanvas target, int top, String icon, String text)
    {
        final int left = ScreenLayout.LEFT + ScreenLayout.PADDING;
        final int start = left + ScreenLayout.ICON + ScreenLayout.GAP;
        target.frame(ScreenFrame.INSET,
                     new ScreenArea(ScreenLayout.LEFT, top, ScreenLayout.WIDTH, ScreenLayout.STATUS_HEIGHT));
        target.icon(icon, left, top + (ScreenLayout.STATUS_HEIGHT - ScreenLayout.ICON) / 2);
        target.text(text,
                    new ScreenArea(start,
                                   top,
                                   ScreenLayout.RIGHT - ScreenLayout.PADDING - start,
                                   ScreenLayout.STATUS_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
    }

    /**
     * Add a title.
     * 
     * @param target What is shown.
     * @param top The top of the title.
     * @param text The text.
     */
    protected static final void composeTitle(ScreenCanvas target, int top, String text)
    {
        target.frame(ScreenFrame.TITLE,
                     new ScreenArea(ScreenLayout.LEFT, top, ScreenLayout.WIDTH, ScreenLayout.TITLE_HEIGHT));
        target.text(text,
                    new ScreenArea(ScreenLayout.LEFT + ScreenLayout.PADDING,
                                   top,
                                   ScreenLayout.WIDTH - 2 * ScreenLayout.PADDING,
                                   ScreenLayout.TITLE_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.LIGHT);
    }

    /**
     * Add the button of a move.
     * 
     * @param id The identifier, the end of the key of its text.
     * @param area The place.
     * @param move The move.
     */
    protected final void addMove(String id, ScreenArea area, FlowMove move)
    {
        page.addButton(ROW_BUTTONS,
                       id,
                       area,
                       texts.get("action." + id),
                       !flow.refusal(move).isPresent(),
                       () -> flow.ask(move));
    }

    /**
     * Add a tab.
     * 
     * @param rank The rank of the tab.
     * @param move The move to its screen.
     */
    private void addTab(int rank, FlowMove move)
    {
        page.addCell(0,
                     tab(FlowScreen.valueOf(move.name())),
                     new ScreenArea(TAB_LEFT + rank * TAB_PITCH,
                                    TAB_TOP + ScreenLayout.FOCUS_MARGIN,
                                    getTabWidth(rank),
                                    TAB_HEIGHT - ScreenLayout.FOCUS_MARGIN),
                     true,
                     () -> flow.ask(move));
    }

    /**
     * Get the width of a tab.
     * 
     * @param rank The rank of the tab.
     * @return The width.
     */
    private static int getTabWidth(int rank)
    {
        return rank == TAB_LAST ? TAB_LAST_WIDTH : TAB_WIDTH;
    }

    /**
     * Compose a tab.
     * 
     * @param target What is shown.
     * @param rank The rank of the tab.
     * @param screen Its screen.
     */
    private void composeTab(ScreenCanvas target, int rank, FlowScreen screen)
    {
        final int left = TAB_LEFT + rank * TAB_PITCH;
        final boolean selected = screen == shown;
        final int width = getTabWidth(rank);
        target.narrow(ScreenSheet.TABS,
                      ScreenTexts.id(screen) + (selected ? "-selected" : ""),
                      new ScreenArea(left, TAB_TOP, width, TAB_HEIGHT),
                      TAB_EDGE);
        target.text(texts.get("tab", screen),
                    new ScreenArea(left + TAB_TEXT,
                                   TAB_TOP + (selected ? 0 : TAB_LOWER),
                                   width - TAB_TEXT - ScreenLayout.PADDING,
                                   TAB_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
    }

    /**
     * Compose a number of the header.
     * 
     * @param target What is shown.
     * @param icon The name of the icon.
     * @param left The left.
     * @param width The width of the number.
     * @param count The number.
     */
    private static void composeCount(ScreenCanvas target, String icon, int left, int width, int count)
    {
        target.icon(icon, left, HEADER_TOP);
        target.text(Integer.toString(count),
                    new ScreenArea(left + ScreenLayout.ICON + ScreenLayout.GAP,
                                   HEADER_TOP,
                                   width,
                                   ScreenLayout.ICON),
                    TextAlign.LEFT,
                    ScreenLayout.LIGHT);
    }

    /**
     * Compose the line of the session: what it is, or why it is refused.
     * 
     * @param target What is shown.
     */
    private void composeSession(ScreenCanvas target)
    {
        final Optional<FlowRefusal> refusal = flow.refusal(FlowMove.GO_SURFING);
        if (refusal.isPresent())
        {
            composeLine(target, ScreenLayout.STATUS_TOP, WARNING, getRefusalText(refusal.get()));
        }
        else
        {
            final boolean right = GearWarning.of(career.getGear().getSet(), career.getWater()).isEmpty();
            composeLine(target,
                        ScreenLayout.STATUS_TOP,
                        right ? "slot-" + ScreenTexts.id(flow.getSlot()) : WARNING,
                        getSessionText(right));
        }
    }

    /**
     * Get what the character can do with a day, or the event that changes it.
     * 
     * @param day The day index.
     * @return The text.
     */
    protected final String getAvailabilityText(int day)
    {
        return career.getEvent(day)
                     .map(event -> texts.get("event", event))
                     .orElseGet(() -> texts.get("availability", career.availability(day)));
    }

    /**
     * Get the text of a refused session. On a work day, it also says if a leave day would free it, and on a blocked one
     * the event that blocks it.
     * 
     * @param refusal The reason.
     * @return The text.
     */
    private String getRefusalText(FlowRefusal refusal)
    {
        String text = refusal == FlowRefusal.BLOCKED_DAY ? getAvailabilityText(career.getDay())
                                                         : texts.get(REFUSAL, refusal);
        if (refusal == FlowRefusal.WORK_DAY)
        {
            text += SPACE + career.leaveRefusal()
                                .map(reason -> texts.get(REFUSAL, reason))
                                .orElseGet(() -> texts.get("session.take-leave"));
        }
        return text;
    }
}
