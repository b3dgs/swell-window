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

import com.b3dgs.lionengine.graphics.TextAlign;

/**
 * What the screens of the preparation share: the tabs, the money and the leave days, the line that says what the
 * session is or why it is refused, and the buttons. Going back from one goes to the menu.
 */
abstract class PreparationScreen extends ScreenView
{
    /** Rank of the first row of widgets of a screen, under the tabs. */
    protected static final int ROW_CONTENT = 1;
    /** Rank of the row of the buttons, under the widgets of a screen. */
    protected static final int ROW_BUTTONS = 100;
    /** Identifier of the button that lets the day pass, never refused. */
    protected static final String NEXT_DAY = "next-day";

    /** Between two sentences. */
    private static final String SPACE = " ";
    /** Group of the texts of the refusals. */
    private static final String REFUSAL = "refusal";
    /** The panel. */
    private static final ScreenArea PANEL = new ScreenArea(18, 57, 1244, 654);
    /** Left of the first tab. */
    private static final int TAB_LEFT = 24;
    /** Top of the tabs. */
    private static final int TAB_TOP = 9;
    /** Width of a tab. */
    private static final int TAB_WIDTH = 304;
    /** Height of a tab. */
    private static final int TAB_HEIGHT = 48;
    /** Space from a tab to the next. */
    private static final int TAB_PITCH = 312;
    /** Left of the text in a tab. */
    private static final int TAB_TEXT = 52;
    /** How much lower the text of a tab not selected is. */
    private static final int TAB_LOWER = 4;
    /** Top of the money and of the leave days. */
    private static final int HEADER_TOP = 16;
    /** Left of the money. */
    private static final int MONEY_LEFT = 980;
    /** Left of the leave days. */
    private static final int LEAVE_LEFT = 1140;
    /** Width of the number of the money or of the leave days. */
    private static final int HEADER_WIDTH = 96;
    /** The button that goes to the menu. */
    private static final ScreenArea MENU = button(40, 192);
    /** The button that starts the session. */
    private static final ScreenArea SURF = button(584, 320);
    /** The button that lets the day pass. */
    private static final ScreenArea NEXT = button(920, 320);

    /** The game in progress. */
    protected final Career career;
    /** The screen of the flow this one shows. */
    private final FlowScreen shown;

    /**
     * Create a screen with the tabs and the buttons.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     * @param shown The screen of the flow this one shows.
     */
    PreparationScreen(ScreenArt art, Flow flow, FlowScreen shown)
    {
        super(art, flow);
        this.shown = shown;
        career = flow.getCareer().orElseThrow(IllegalStateException::new);
        addTab(0, FlowMove.CHARACTER);
        addTab(1, FlowMove.CALENDAR);
        addTab(2, FlowMove.EQUIPMENT);
        addMove("menu", MENU, FlowMove.MENU);
        addMove("go-surfing", SURF, FlowMove.GO_SURFING);
        addMove(NEXT_DAY, NEXT, FlowMove.NEXT_DAY);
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
     * @return The text.
     */
    String getSessionText()
    {
        return texts.get("session.slot", texts.get("slot", flow.getSlot()))
               + SPACE
               + texts.get("session.gear", texts.get("board", career.getBoard()), texts.suit(career.getSuit()));
    }

    @Override
    String getOtherFocus()
    {
        return NEXT_DAY;
    }

    @Override
    final void compose(ScreenCanvas target)
    {
        target.sea();
        target.panel(PANEL);
        composeTab(target, 0, FlowScreen.CHARACTER);
        composeTab(target, 1, FlowScreen.CALENDAR);
        composeTab(target, 2, FlowScreen.EQUIPMENT);
        composeCount(target, "money", MONEY_LEFT, career.getCharacter().money());
        composeCount(target, "leave-days", LEAVE_LEFT, career.getCharacter().leaveDays());
        composeContent(target);
        composeSession(target);
    }

    @Override
    final void back()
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
    private void addMove(String id, ScreenArea area, FlowMove move)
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
                                    TAB_WIDTH,
                                    TAB_HEIGHT - ScreenLayout.FOCUS_MARGIN),
                     true,
                     () -> flow.ask(move));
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
        target.picture(ScreenSheet.TABS, ScreenTexts.id(screen) + (selected ? "-selected" : ""), left, TAB_TOP, 1.0F);
        target.text(texts.get("tab", screen),
                    new ScreenArea(left + TAB_TEXT,
                                   TAB_TOP + (selected ? 0 : TAB_LOWER),
                                   TAB_WIDTH - TAB_TEXT - ScreenLayout.PADDING,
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
     * @param count The number.
     */
    private static void composeCount(ScreenCanvas target, String icon, int left, int count)
    {
        target.icon(icon, left, HEADER_TOP);
        target.text(Integer.toString(count),
                    new ScreenArea(left + ScreenLayout.ICON + ScreenLayout.GAP,
                                   HEADER_TOP,
                                   HEADER_WIDTH,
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
            composeLine(target, ScreenLayout.STATUS_TOP, "day-blocked", getRefusalText(refusal.get()));
        }
        else
        {
            composeLine(target,
                        ScreenLayout.STATUS_TOP,
                        "slot-" + ScreenTexts.id(flow.getSlot()),
                        getSessionText());
        }
    }

    /**
     * Get the text of a refused session. On a work day, it also says if a leave day would free it.
     * 
     * @param refusal The reason.
     * @return The text.
     */
    private String getRefusalText(FlowRefusal refusal)
    {
        String text = texts.get(REFUSAL, refusal);
        if (refusal == FlowRefusal.WORK_DAY)
        {
            text += SPACE + career.leaveRefusal()
                                .map(reason -> texts.get(REFUSAL, reason))
                                .orElseGet(() -> texts.get("session.take-leave"));
        }
        return text;
    }
}
