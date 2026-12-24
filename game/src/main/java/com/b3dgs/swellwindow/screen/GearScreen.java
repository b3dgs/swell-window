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

import java.util.List;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.screen.gear.GearTexts;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * What the three screens of the equipment share, under the same tab: a row of sheets that goes from one to another,
 * what is taken to the next session, all that is owned, and the surf shop.
 */
abstract class GearScreen extends PreparationScreen
{
    /** Rank of the first row of widgets of a screen, under the sheets. */
    protected static final int ROW_GEAR = ROW_CONTENT + 1;
    /** Top of what a screen shows, under the sheets. */
    protected static final int GEAR_TOP = 130;

    /** The sheets, in the order of their screens. */
    private static final List<Sheet> SHEETS = List.of(new Sheet(FlowScreen.EQUIPMENT, "session"),
                                                      new Sheet(FlowScreen.INVENTORY, "equipment"),
                                                      new Sheet(FlowScreen.SHOP, "money"));
    /** Top of the sheets. */
    private static final int SHEET_TOP = 78;
    /** Height of a sheet. */
    private static final int SHEET_HEIGHT = 46;
    /** Space from a sheet to the next. */
    private static final int SHEET_PITCH = 402;
    /** Width of a sheet. */
    private static final int SHEET_WIDTH = 396;

    /** What is said of the pieces. */
    protected final GearTexts pieces;
    /** The screen of the flow this one shows. */
    private final FlowScreen current;

    /**
     * Create a screen with the sheets.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     * @param sheet The screen of the flow this one shows.
     */
    GearScreen(ScreenArt art, Flow flow, FlowScreen sheet)
    {
        super(art, flow, FlowScreen.EQUIPMENT);
        current = sheet;
        pieces = new GearTexts(texts, career.getWater());
        for (final Sheet each : SHEETS)
        {
            page.addCell(ROW_CONTENT,
                         getId(each.screen()),
                         each.area(),
                         true,
                         () -> flow.ask(FlowMove.valueOf(each.screen().name())));
        }
    }

    @Override
    void back()
    {
        // the first sheet has the way back of its tab
        if (current == FlowScreen.EQUIPMENT)
        {
            super.back();
        }
        else
        {
            flow.ask(FlowMove.EQUIPMENT);
        }
    }

    /**
     * Get the identifier of a sheet.
     * 
     * @param screen Its screen.
     * @return The identifier.
     */
    static String getId(FlowScreen screen)
    {
        return "sheet-" + ScreenTexts.id(screen);
    }

    /**
     * Compose what the screen shows under the sheets.
     * 
     * @param target What is shown.
     */
    abstract void composeGear(ScreenCanvas target);

    @Override
    final void composeContent(ScreenCanvas target)
    {
        for (final Sheet each : SHEETS)
        {
            final ScreenArea area = each.area();
            final int left = area.x() + ScreenLayout.PADDING;
            final int start = left + ScreenLayout.ICON + ScreenLayout.GAP;
            target.frame(each.screen() == current ? ScreenFrame.SELECTED : ScreenFrame.BUTTON, area);
            target.icon(each.icon(), left, area.y() + (area.height() - ScreenLayout.ICON) / 2);
            target.text(texts.get("gear-sheet", each.screen()),
                        new ScreenArea(start,
                                       area.y(),
                                       area.x() + area.width() - ScreenLayout.PADDING - start,
                                       area.height()),
                        TextAlign.LEFT,
                        ScreenLayout.INK);
        }
        composeGear(target);
    }

    /**
     * A sheet.
     * 
     * @param screen Its screen.
     * @param icon The name of its icon.
     */
    private record Sheet(FlowScreen screen, String icon)
    {
        /**
         * Get the place.
         * 
         * @return The place.
         */
        private ScreenArea area()
        {
            return new ScreenArea(ScreenLayout.LEFT + SHEETS.indexOf(this) * SHEET_PITCH,
                                  SHEET_TOP,
                                  SHEET_WIDTH,
                                  SHEET_HEIGHT);
        }
    }
}
