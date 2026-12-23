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

import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Wetsuit;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * The equipment: the boards and the suits, those not owned faint, those owned roped, those chosen marked, and the suit
 * the water of the day asks for.
 */
final class EquipmentScreen extends PreparationScreen
{
    /** Left of the first cell of a row. */
    private static final int LEFT = 44;
    /** Top of the boards. */
    private static final int BOARD_TOP = 128;
    /** Space from a board to the next. */
    private static final int BOARD_PITCH = 133;
    /** Width of the place of a board. */
    private static final int BOARD_WIDTH = 128;
    /** Height of the place of a board. */
    private static final int BOARD_HEIGHT = 172;
    /** Top of the line that names a board. */
    private static final int BOARD_LINE_TOP = 308;
    /** Top of the title of the suits. */
    private static final int SUIT_TITLE_TOP = 366;
    /** Top of the suits. */
    private static final int SUIT_TOP = 414;
    /** Space from a suit to the next. */
    private static final int SUIT_PITCH = 164;
    /** Width of the place of a suit. */
    private static final int SUIT_WIDTH = 156;
    /** Height of the place of a suit. */
    private static final int SUIT_HEIGHT = 128;
    /** Space between the mark of what is chosen and the corner of its place. */
    private static final int MARK_MARGIN = 6;
    /** What the water of the day asks for. */
    private static final ScreenArea WATER = new ScreenArea(704, SUIT_TOP, 536, SUIT_HEIGHT);
    /** Lines of the text on the suit chosen. */
    private static final int FIT_LINES = 3;
    /** Decimals of the factors of a board. */
    private static final int DECIMALS = 2;

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    EquipmentScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.EQUIPMENT);
        for (final Board board : Board.values())
        {
            page.addCell(ROW_CONTENT,
                         id(board),
                         area(board),
                         career.getGear().boards().contains(board),
                         () -> career.choose(board));
        }
        for (final Wetsuit suit : Wetsuit.values())
        {
            page.addCell(ROW_CONTENT + 1,
                         id(suit),
                         area(suit),
                         career.getGear().suits().contains(suit),
                         () -> career.choose(suit));
        }
    }

    /**
     * Get the identifier of a board.
     * 
     * @param board The board.
     * @return The identifier.
     */
    private static String id(Board board)
    {
        return "board-" + ScreenTexts.id(board);
    }

    /**
     * Get the identifier of a suit, the name of its picture.
     * 
     * @param suit The suit.
     * @return The identifier.
     */
    private static String id(Wetsuit suit)
    {
        return "wetsuit-" + suit.getBody() + "-" + suit.getLimbs();
    }

    /**
     * Get the place of a board.
     * 
     * @param board The board.
     * @return The place.
     */
    private static ScreenArea area(Board board)
    {
        return new ScreenArea(LEFT + board.ordinal() * BOARD_PITCH, BOARD_TOP, BOARD_WIDTH, BOARD_HEIGHT);
    }

    /**
     * Get the place of a suit.
     * 
     * @param suit The suit.
     * @return The place.
     */
    private static ScreenArea area(Wetsuit suit)
    {
        return new ScreenArea(LEFT + suit.ordinal() * SUIT_PITCH, SUIT_TOP, SUIT_WIDTH, SUIT_HEIGHT);
    }

    @Override
    String getFirstFocus()
    {
        return id(career.getBoard());
    }

    @Override
    String getSessionText()
    {
        // the gear chosen is already marked above
        return texts.get("session.slot", texts.get("slot", flow.getSlot()));
    }

    @Override
    void composeContent(ScreenCanvas target)
    {
        composeTitle(target, ScreenLayout.TITLE_TOP, texts.get("equipment.boards"));
        for (final Board board : Board.values())
        {
            composeGear(target,
                        area(board),
                        ScreenSheet.BOARDS,
                        ScreenTexts.id(board),
                        career.getGear().boards().contains(board),
                        board == career.getBoard());
        }
        final Board named = getNamedBoard();
        composeLine(target,
                    BOARD_LINE_TOP,
                    "equipment",
                    texts.get("equipment.board",
                              texts.get("board", named),
                              texts.number(named.getPaddle(), DECIMALS),
                              texts.number(named.getDive(), DECIMALS)));
        composeTitle(target, SUIT_TITLE_TOP, texts.get("equipment.suits"));
        for (final Wetsuit suit : Wetsuit.values())
        {
            composeGear(target,
                        area(suit),
                        ScreenSheet.SUITS,
                        id(suit),
                        career.getGear().suits().contains(suit),
                        suit == career.getSuit());
        }
        composeWater(target);
    }

    /**
     * Get the board to name: the one that has the focus, else the one chosen.
     * 
     * @return The board.
     */
    private Board getNamedBoard()
    {
        final String focus = page.getFocus().orElse("");
        Board named = career.getBoard();
        for (final Board board : career.getGear().boards())
        {
            if (id(board).equals(focus))
            {
                named = board;
            }
        }
        return named;
    }

    /**
     * Compose a piece of gear.
     * 
     * @param target What is shown.
     * @param area The place.
     * @param sheet The sheet of its picture.
     * @param name The name of its picture.
     * @param owned <code>true</code> if owned.
     * @param chosen <code>true</code> if chosen.
     */
    private void composeGear(ScreenCanvas target,
                             ScreenArea area,
                             ScreenSheet sheet,
                             String name,
                             boolean owned,
                             boolean chosen)
    {
        final ScreenFrame back = owned ? ScreenFrame.BUTTON : ScreenFrame.BUTTON_DISABLED;
        target.frame(chosen ? ScreenFrame.SELECTED : back, area);
        if (owned)
        {
            target.frame(ScreenFrame.OWNED, area);
        }
        final SpriteSheet cells = art.getSheet(sheet);
        target.picture(sheet,
                       name,
                       area.x() + (area.width() - cells.getCellWidth()) / 2,
                       area.y() + (area.height() - cells.getCellHeight()) / 2,
                       owned ? 1.0F : Tuning.SCREEN_FAINT);
        if (chosen)
        {
            target.icon("chosen",
                        area.x() + area.width() - ScreenLayout.ICON - MARK_MARGIN,
                        area.y() + area.height() - ScreenLayout.ICON - MARK_MARGIN);
        }
    }

    /**
     * Compose what the water of the day asks for, and what the suit chosen is worth in it.
     * 
     * @param target What is shown.
     */
    private void composeWater(ScreenCanvas target)
    {
        final double water = career.getWater();
        final int steps = career.getSuit().stepsTo(water);
        final int left = WATER.x() + ScreenLayout.PADDING;
        final int top = WATER.y() + ScreenLayout.PADDING;
        final int width = WATER.width() - 2 * ScreenLayout.PADDING;
        final int start = ScreenLayout.ICON + ScreenLayout.GAP;
        target.frame(ScreenFrame.INSET, WATER);
        target.icon("water-temperature", left, top);
        target.text(texts.get("equipment.water",
                              texts.temperature(water),
                              texts.suit(Wetsuit.forWater(water))),
                    new ScreenArea(left + start, top, width - start, ScreenLayout.ICON),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        final int fit = top + ScreenLayout.ICON;
        final int shift = steps == 0 ? 0 : start;
        if (steps != 0)
        {
            target.icon("warning", left, fit + (FIT_LINES * ScreenLayout.LINE - ScreenLayout.ICON) / 2);
        }
        target.text(texts.get(getFitKey(steps)),
                    new ScreenArea(left + shift, fit, width - shift, FIT_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    steps == 0 ? ScreenLayout.INK : ScreenLayout.WARNING);
    }

    /**
     * Get the key of what a suit is worth.
     * 
     * @param steps The steps from the suit to the one of the water.
     * @return The key.
     */
    private static String getFitKey(int steps)
    {
        final String key;
        if (steps > 0)
        {
            key = "equipment.thin";
        }
        else if (steps < 0)
        {
            key = "equipment.thick";
        }
        else
        {
            key = "equipment.right";
        }
        return key;
    }
}
