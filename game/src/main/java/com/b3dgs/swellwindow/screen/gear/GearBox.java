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
package com.b3dgs.swellwindow.screen.gear;

import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * Draws pieces of equipment in their boxes: a picture, how many there are, their state, and the mark of what is chosen.
 * 
 * @param art What to draw with.
 * @param target What is shown.
 */
public record GearBox(ScreenArt art, ScreenCanvas target)
{
    /** Height of the gauge of a state. */
    public static final int GAUGE_HEIGHT = 12;
    /** Space between the corner of a box and what is in it. */
    private static final int MARGIN = 6;

    /**
     * Draw a box.
     * 
     * @param area Its place.
     * @param selected <code>true</code> if it is the one the player looks at.
     * @param owned <code>true</code> to put a rope around it.
     */
    public void frame(ScreenArea area, boolean selected, boolean owned)
    {
        target.frame(selected ? ScreenFrame.SELECTED : ScreenFrame.BUTTON, area);
        if (owned)
        {
            target.frame(ScreenFrame.OWNED, area);
        }
    }

    /**
     * Draw the small picture of a piece, in the middle of a place.
     * 
     * @param piece The piece.
     * @param area The place.
     * @param scale The scale, whole.
     */
    public void picture(GearPiece piece, ScreenArea area, int scale)
    {
        picture(ScreenSheet.GEAR, piece, area, scale, 1.0);
    }

    /**
     * Draw the small picture of a piece that is not there, faint, in the middle of a place.
     * 
     * @param piece The piece.
     * @param area The place.
     */
    public void missing(GearPiece piece, ScreenArea area)
    {
        picture(ScreenSheet.GEAR, piece, area, 1, Tuning.SCREEN_FAINT);
    }

    /**
     * Draw the large picture of a piece, in the middle of a place.
     * 
     * @param piece The piece.
     * @param area The place.
     */
    public void large(GearPiece piece, ScreenArea area)
    {
        if (piece.getKind() == GearKind.BOARD)
        {
            picture(ScreenSheet.BOARDS, piece, area, 1, 1.0);
        }
        else
        {
            picture(ScreenSheet.GEAR, piece, area, ScreenLayout.SCALE, 1.0);
        }
    }

    /**
     * Draw a picture of a piece, in the middle of a place.
     * 
     * @param sheet The sheet.
     * @param piece The piece.
     * @param area The place.
     * @param scale The scale, whole.
     * @param alpha The opacity, from 0 to 1.
     */
    private void picture(ScreenSheet sheet, GearPiece piece, ScreenArea area, int scale, double alpha)
    {
        final SpriteSheet cells = art.getSheet(sheet);
        target.picture(sheet,
                       ScreenTexts.pieceId(piece),
                       area.x() + (area.width() - scale * cells.getCellWidth()) / 2,
                       area.y() + (area.height() - scale * cells.getCellHeight()) / 2,
                       alpha,
                       scale);
    }

    /**
     * Write how many pieces there are, in the corner of a box at the top right, unless there is one.
     * 
     * @param area The place of the box.
     * @param count The number of pieces.
     */
    public void count(ScreenArea area, int count)
    {
        if (count > 1)
        {
            final String text = art.getTexts().get("gear.count", Integer.toString(count));
            final int width = text.length() * ScreenLayout.SCALE * ScreenLayout.FONT_WIDTH;
            final ScreenArea place = new ScreenArea(area.x() + area.width() - width - MARGIN,
                                                    area.y() + MARGIN,
                                                    width,
                                                    ScreenLayout.LINE);
            // a plate, for the picture not to show through
            target.fill(place, ScreenLayout.LIGHT);
            target.text(text, place, TextAlign.CENTER, ScreenLayout.INK);
        }
    }

    /**
     * Draw the gauge of the state of a piece, nothing for a kind that does not wear.
     * 
     * @param area The place of the gauge.
     * @param item The piece.
     */
    public void state(ScreenArea area, GearItem item)
    {
        if (item.getKind() != GearKind.COVER)
        {
            target.gauge(area, item.state());
        }
    }

    /**
     * Mark a box as the one of a piece chosen for the next session.
     * 
     * @param area The place of the box.
     */
    public void chosen(ScreenArea area)
    {
        target.icon("chosen", area.x() + MARGIN, area.y() + MARGIN);
    }
}
