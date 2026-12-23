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

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The question asked before a new game replaces the one in progress, over the beach. The focus is on the button that
 * keeps the game, and going back does the same: only the other button replaces it.
 */
final class ConfirmScreen extends ScreenView
{
    /** Identifier of the button that keeps the game in progress. */
    static final String CANCEL = "cancel";
    /** Identifier of the button that starts a new game. */
    static final String START = "start";

    /** Start of the keys of the texts. */
    private static final String GROUP = "confirm.";
    /** The panel. */
    private static final ScreenArea PANEL = new ScreenArea(300, 252, 680, 232);
    /** Space between the panel and what it holds. */
    private static final int MARGIN = 24;
    /** Left of what the panel holds. */
    private static final int LEFT = PANEL.x() + MARGIN;
    /** Width of what the panel holds. */
    private static final int WIDTH = PANEL.width() - 2 * MARGIN;
    /** The question. */
    private static final ScreenArea TITLE = new ScreenArea(LEFT,
                                                           PANEL.y() + MARGIN,
                                                           WIDTH,
                                                           ScreenLayout.TITLE_HEIGHT);
    /** What the player loses. */
    private static final ScreenArea REASON = new ScreenArea(LEFT, TITLE.y() + 46, WIDTH, 2 * ScreenLayout.LINE + 8);
    /** Top of the buttons. */
    private static final int BUTTON_TOP = REASON.y() + REASON.height() + MARGIN - 2;
    /** Height of the buttons. */
    private static final int BUTTON_HEIGHT = 56;
    /** Width of the buttons. */
    private static final int BUTTON_WIDTH = (WIDTH - MARGIN) / 2;

    /**
     * Create the question.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     */
    ConfirmScreen(ScreenArt art, Flow flow)
    {
        super(art, flow);
        page.addButton(0,
                       CANCEL,
                       new ScreenArea(LEFT, BUTTON_TOP, BUTTON_WIDTH, BUTTON_HEIGHT),
                       texts.get(GROUP + CANCEL),
                       true,
                       this::back);
        page.addButton(0,
                       START,
                       new ScreenArea(LEFT + WIDTH - BUTTON_WIDTH, BUTTON_TOP, BUTTON_WIDTH, BUTTON_HEIGHT),
                       texts.get(GROUP + START),
                       true,
                       () -> flow.ask(FlowMove.REPLACE_GAME));
    }

    @Override
    String getFirstFocus()
    {
        return CANCEL;
    }

    @Override
    String getOtherFocus()
    {
        return START;
    }

    @Override
    void compose(ScreenCanvas target)
    {
        target.shade();
        target.panel(PANEL);
        target.frame(ScreenFrame.TITLE, TITLE);
        target.text(texts.get(GROUP + "title"), TITLE, TextAlign.CENTER, ScreenLayout.LIGHT);
        target.text(texts.get(GROUP + "reason"), REASON, TextAlign.CENTER, ScreenLayout.INK);
    }

    @Override
    void back()
    {
        flow.ask(FlowMove.MENU);
    }
}
