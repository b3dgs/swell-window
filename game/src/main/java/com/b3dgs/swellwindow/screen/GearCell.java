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
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * The cell of a piece of gear, at the same place in the equipment and in the surf shop: the boards in a row, the suits
 * in another under it.
 * 
 * @param id The identifier of the widget.
 * @param area The place.
 * @param sheet The sheet of the picture.
 * @param name The name of the picture.
 */
record GearCell(String id, ScreenArea area, ScreenSheet sheet, String name)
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
    /** The place at the right of the suits, for what is said of a piece. */
    static final ScreenArea INFORMATION = new ScreenArea(704, SUIT_TOP, 536, SUIT_HEIGHT);

    /**
     * Get the cell of a board.
     * 
     * @param board The board.
     * @return The cell.
     */
    static GearCell of(Board board)
    {
        final String name = ScreenTexts.id(board);
        return new GearCell("board-" + name,
                            new ScreenArea(LEFT + board.ordinal() * BOARD_PITCH, BOARD_TOP, BOARD_WIDTH, BOARD_HEIGHT),
                            ScreenSheet.BOARDS,
                            name);
    }

    /**
     * Get the cell of a suit.
     * 
     * @param suit The suit.
     * @return The cell.
     */
    static GearCell of(Wetsuit suit)
    {
        final String name = "wetsuit-" + suit.getBody() + "-" + suit.getLimbs();
        return new GearCell(name,
                            new ScreenArea(LEFT + suit.ordinal() * SUIT_PITCH, SUIT_TOP, SUIT_WIDTH, SUIT_HEIGHT),
                            ScreenSheet.SUITS,
                            name);
    }

    /**
     * Get the cell of what a piece is.
     * 
     * @param model The model, a board or a suit.
     * @return The cell.
     */
    static GearCell of(GearModel model)
    {
        return model instanceof final Board board ? of(board) : of((Wetsuit) model);
    }

    /**
     * Compose the cell, its picture in the middle.
     * 
     * @param target What is shown.
     * @param art What to draw with.
     * @param frame The frame behind it.
     * @param alpha The opacity of the picture, from 0 to 1.
     */
    void compose(ScreenCanvas target, ScreenArt art, ScreenFrame frame, double alpha)
    {
        target.frame(frame, area);
        final SpriteSheet cells = art.getSheet(sheet);
        target.picture(sheet,
                       name,
                       area.x() + (area.width() - cells.getCellWidth()) / 2,
                       area.y() + (area.height() - cells.getCellHeight()) / 2,
                       alpha);
    }

    /**
     * Compose the rope around a piece owned.
     * 
     * @param target What is shown.
     */
    void composeOwned(ScreenCanvas target)
    {
        target.frame(ScreenFrame.OWNED, area);
    }

    /**
     * Compose the mark of the piece chosen.
     * 
     * @param target What is shown.
     */
    void composeChosen(ScreenCanvas target)
    {
        target.icon("chosen",
                    area.x() + area.width() - ScreenLayout.ICON - MARK_MARGIN,
                    area.y() + area.height() - ScreenLayout.ICON - MARK_MARGIN);
    }
}
