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
import java.util.stream.Stream;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The equipment: the boards and the suits, those not owned faint, those owned roped, those chosen marked, the suit the
 * water of the day asks for, and the way to the surf shop, where the others are sold.
 */
final class EquipmentScreen extends PreparationScreen
{
    /** Top of the line that names a board. */
    private static final int BOARD_LINE_TOP = 308;
    /** Top of the title of the suits. */
    private static final int SUIT_TITLE_TOP = 366;
    /** What the water of the day asks for. */
    private static final ScreenArea WATER = GearCell.INFORMATION;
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
                         GearCell.of(board).id(),
                         GearCell.of(board).area(),
                         career.getGear().find(board).isPresent(),
                         () -> career.choose(board));
        }
        for (final Wetsuit suit : Wetsuit.values())
        {
            page.addCell(ROW_CONTENT + 1,
                         GearCell.of(suit).id(),
                         GearCell.of(suit).area(),
                         career.getGear().find(suit).isPresent(),
                         () -> career.choose(suit));
        }
        addMove("shop", OWN_BUTTON, FlowMove.SHOP);
    }

    @Override
    String getFirstFocus()
    {
        final GearSet set = career.getGear().getSet();
        return GearCell.of(set.get(GearKind.BOARD).or(() -> set.get(GearKind.SUIT)).orElseThrow().getModel()).id();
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
        final GearSet chosen = career.getGear().getSet();
        composeTitle(target, ScreenLayout.TITLE_TOP, texts.get("equipment.boards"));
        for (final Board board : Board.values())
        {
            composeGear(target, board, board == chosen.getBoard().orElse(null));
        }
        composeLine(target,
                    BOARD_LINE_TOP,
                    "equipment",
                    getNamedBoard().map(this::getWorth).orElseGet(() -> texts.get("refusal", FlowRefusal.NO_BOARD)));
        composeTitle(target, SUIT_TITLE_TOP, texts.get("equipment.suits"));
        for (final Wetsuit suit : Wetsuit.values())
        {
            composeGear(target, suit, suit == chosen.getSuit().orElse(null));
        }
        composeWater(target);
    }

    /**
     * Get the board to name: the one that has the focus, else the one chosen.
     * 
     * @return The board.
     */
    private Optional<Board> getNamedBoard()
    {
        final String focus = page.getFocus().orElse("");
        return Stream.of(Board.values())
                     .filter(board -> career.getGear().find(board).isPresent())
                     .filter(board -> GearCell.of(board).id().equals(focus))
                     .findFirst()
                     .or(() -> career.getGear().getSet().getBoard());
    }

    /**
     * Get what a board is worth in the water.
     * 
     * @param board The board.
     * @return The text.
     */
    private String getWorth(Board board)
    {
        return texts.get("equipment.board",
                         texts.gear(board),
                         texts.number(board.getPaddle(), DECIMALS),
                         texts.number(board.getDive(), DECIMALS));
    }

    /**
     * Compose a piece of gear.
     * 
     * @param target What is shown.
     * @param model What it is.
     * @param chosen <code>true</code> if chosen.
     */
    private void composeGear(ScreenCanvas target, GearModel model, boolean chosen)
    {
        final GearCell cell = GearCell.of(model);
        final boolean owned = career.getGear().find(model).isPresent();
        final ScreenFrame back = owned ? ScreenFrame.BUTTON : ScreenFrame.BUTTON_DISABLED;
        cell.compose(target, art, chosen ? ScreenFrame.SELECTED : back, owned ? 1.0 : Tuning.SCREEN_FAINT);
        if (owned)
        {
            cell.composeOwned(target);
        }
        if (chosen)
        {
            cell.composeChosen(target);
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
        final int steps = career.getGear().getSet().getSuit().orElseThrow().stepsTo(water);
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
