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
import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The menu: the name of the game, a game to continue or to start, a session at once, or the options. Going back
 * from it asks to leave the game.
 */
final class MenuScreen extends ScreenView
{
    /** The moves of the buttons, from the top. */
    private static final List<FlowMove> MOVES = List.of(FlowMove.CONTINUE,
                                                        FlowMove.NEW_GAME,
                                                        FlowMove.QUICK_SESSION,
                                                        FlowMove.OPTIONS);
    /** Identifier of the button that leaves the game, under those of the moves. */
    private static final String EXIT = "exit";
    /** Left of the name of the game: its words are centered, its wave goes further to the right. */
    private static final int NAME_LEFT = Tuning.VIEW_WIDTH / 2 - 248;
    /** Top of the name of the game. */
    private static final int NAME_TOP = 70;
    /** The panel of the buttons. */
    private static final ScreenArea PANEL = new ScreenArea(424, 256, 432, 372);
    /** Left of the buttons. */
    private static final int BUTTON_LEFT = 456;
    /** Width of the buttons. */
    private static final int BUTTON_WIDTH = 368;
    /** Height of the buttons. */
    private static final int BUTTON_HEIGHT = 52;
    /** Top of the first button. */
    private static final int BUTTON_TOP = 288;
    /** Space from a button to the next. */
    private static final int BUTTON_PITCH = 64;
    /** The line that says why the game cannot continue. */
    private static final ScreenArea REASON = new ScreenArea(360, 638, 560, ScreenLayout.TITLE_HEIGHT);

    /** <code>true</code> once the player asked to leave the game. */
    private boolean quit;

    /**
     * Create the menu.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     */
    MenuScreen(ScreenArt art, Flow flow)
    {
        super(art, flow);
        for (int row = 0; row < MOVES.size(); row++)
        {
            addMove(row, MOVES.get(row));
        }
        page.addButton(MOVES.size(), EXIT, getButton(MOVES.size()), texts.get("menu." + EXIT), true, this::back);
    }

    @Override
    String getFirstFocus()
    {
        return ScreenTexts.id(FlowMove.CONTINUE);
    }

    @Override
    String getOtherFocus()
    {
        return ScreenTexts.id(FlowMove.NEW_GAME);
    }

    @Override
    void compose(ScreenCanvas target)
    {
        target.image(art.getTitle(), NAME_LEFT, NAME_TOP);
        target.panel(PANEL);
        final Optional<FlowRefusal> refusal = flow.refusal(FlowMove.CONTINUE);
        if (refusal.isPresent())
        {
            target.frame(ScreenFrame.TITLE, REASON);
            target.text(texts.get("refusal", refusal.get()), REASON, TextAlign.CENTER, ScreenLayout.LIGHT);
        }
    }

    @Override
    void back()
    {
        quit = true;
    }

    /**
     * Check if the player asked to leave the game.
     * 
     * @return <code>true</code> if asked.
     */
    boolean isQuit()
    {
        return quit;
    }

    /**
     * Get the place of a button.
     * 
     * @param row The rank of the button.
     * @return The place.
     */
    private static ScreenArea getButton(int row)
    {
        return new ScreenArea(BUTTON_LEFT, BUTTON_TOP + row * BUTTON_PITCH, BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    /**
     * Add the button of a move.
     * 
     * @param row The rank of the button.
     * @param move The move.
     */
    private void addMove(int row, FlowMove move)
    {
        page.addButton(row,
                       ScreenTexts.id(move),
                       getButton(row),
                       texts.get("menu", move),
                       !flow.refusal(move).isPresent(),
                       () -> flow.ask(move));
    }
}
