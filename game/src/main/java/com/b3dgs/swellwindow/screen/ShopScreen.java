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
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.GearPiece;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Wetsuit;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The surf shop (REQ-11): the boards and the suits at the places they have in the equipment, with their prices, those
 * already owned roped. The player chooses a piece, then buys it with the button: nothing is bought by a single press.
 * What cannot be bought says why. Going back goes to the equipment.
 */
final class ShopScreen extends PreparationScreen
{
    /** Identifier of the button that buys the piece chosen. */
    static final String BUY = "buy";

    /** Top of the prices of the boards. */
    private static final int BOARD_PRICE_TOP = 303;
    /** Top of the line that says what the piece is worth. */
    private static final int LINE_TOP = 326;
    /** Top of the title of the suits. */
    private static final int SUIT_TITLE_TOP = 372;
    /** Top of the prices of the suits. */
    private static final int SUIT_PRICE_TOP = 548;
    /** Lines of the text on what can be done. */
    private static final int STATUS_LINES = 3;
    /** Decimals of the factors of a board. */
    private static final int DECIMALS = 2;

    /** The pieces sold, the boards then the suits. */
    private final List<GearPiece> pieces = new ArrayList<>();

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    ShopScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.SHOP);
        for (final Board board : Board.values())
        {
            addPiece(ROW_CONTENT, board);
        }
        for (final Wetsuit suit : Wetsuit.values())
        {
            addPiece(ROW_CONTENT + 1, suit);
        }
        final Optional<GearPiece> chosen = flow.getPiece();
        page.addButton(ROW_BUTTONS,
                       BUY,
                       OWN_BUTTON,
                       texts.get("action." + BUY),
                       chosen.filter(piece -> !career.buyRefusal(piece).isPresent()).isPresent(),
                       () -> chosen.ifPresent(career::buy));
    }

    /**
     * Add the cell of a piece, which chooses it.
     * 
     * @param row The rank of its row.
     * @param piece The piece.
     */
    private void addPiece(int row, GearPiece piece)
    {
        final GearCell cell = GearCell.of(piece);
        pieces.add(piece);
        page.addCell(row, cell.id(), cell.area(), true, () -> flow.setPiece(piece));
    }

    @Override
    String getFirstFocus()
    {
        final GearPiece first = flow.getPiece()
                                    .orElseGet(() -> pieces.stream()
                                                           .filter(piece -> !career.getGear().owns(piece))
                                                           .findFirst()
                                                           .orElse(career.getBoard()));
        return GearCell.of(first).id();
    }

    @Override
    void back()
    {
        flow.ask(FlowMove.EQUIPMENT);
    }

    @Override
    void composeContent(ScreenCanvas target)
    {
        composeTitle(target, ScreenLayout.TITLE_TOP, texts.get("shop.title"));
        composeTitle(target, SUIT_TITLE_TOP, texts.get("equipment.suits"));
        for (final GearPiece piece : pieces)
        {
            composePiece(target, piece);
        }
        final GearPiece named = getNamed();
        composeLine(target, LINE_TOP, "equipment", getWorth(named));
        composeOffer(target, named);
    }

    /**
     * Get the piece to speak of: the one that has the focus, else the one chosen.
     * 
     * @return The piece.
     */
    private GearPiece getNamed()
    {
        final String focus = page.getFocus().orElse("");
        return pieces.stream()
                     .filter(piece -> GearCell.of(piece).id().equals(focus))
                     .findFirst()
                     .or(flow::getPiece)
                     .orElse(career.getBoard());
    }

    /**
     * Compose a piece, with its price under it when it is not owned.
     * 
     * @param target What is shown.
     * @param piece The piece.
     */
    private void composePiece(ScreenCanvas target, GearPiece piece)
    {
        final GearCell cell = GearCell.of(piece);
        final boolean chosen = flow.getPiece().filter(piece::equals).isPresent();
        cell.compose(target, art, chosen ? ScreenFrame.SELECTED : ScreenFrame.BUTTON, 1.0);
        if (career.getGear().owns(piece))
        {
            cell.composeOwned(target);
        }
        else
        {
            final int top = piece instanceof Board ? BOARD_PRICE_TOP : SUIT_PRICE_TOP;
            target.text(Integer.toString(piece.getPrice()),
                        new ScreenArea(cell.area().x(), top, cell.area().width(), ScreenLayout.LINE),
                        TextAlign.CENTER,
                        career.buyRefusal(piece).isPresent() ? ScreenLayout.WARNING : ScreenLayout.INK);
        }
        if (chosen)
        {
            cell.composeChosen(target);
        }
    }

    /**
     * Get what a piece is worth in the water.
     * 
     * @param piece The piece.
     * @return The text.
     */
    private String getWorth(GearPiece piece)
    {
        final String text;
        if (piece instanceof final Board board)
        {
            text = texts.get("equipment.board",
                             getName(board),
                             texts.number(board.getPaddle(), DECIMALS),
                             texts.number(board.getDive(), DECIMALS));
        }
        else
        {
            text = getSuitWorth((Wetsuit) piece);
        }
        return text;
    }

    /**
     * Get what a suit is worth in the water.
     * 
     * @param suit The suit.
     * @return The text: the coldest water it is made for, or under which water the warmest one is for.
     */
    private String getSuitWorth(Wetsuit suit)
    {
        final boolean warmest = suit == Wetsuit.SUIT_5_4;
        final Wetsuit told = warmest ? Wetsuit.SUIT_4_3 : suit;
        return texts.get(warmest ? "shop.suit-cold" : "shop.suit", getName(suit), texts.temperature(told.getColdest()));
    }

    /**
     * Get the name of a piece.
     * 
     * @param piece The piece.
     * @return The name of the board, or the thickness of the suit.
     */
    private String getName(GearPiece piece)
    {
        return piece instanceof final Board board ? texts.get("board", board) : texts.suit((Wetsuit) piece);
    }

    /**
     * Compose the price of a piece, and what the player can do.
     * 
     * @param target What is shown.
     * @param piece The piece.
     */
    private void composeOffer(ScreenCanvas target, GearPiece piece)
    {
        final Optional<FlowRefusal> refusal = career.buyRefusal(piece);
        final int left = GearCell.INFORMATION.x() + ScreenLayout.PADDING;
        final int top = GearCell.INFORMATION.y() + ScreenLayout.PADDING;
        final int width = GearCell.INFORMATION.width() - 2 * ScreenLayout.PADDING;
        final int start = ScreenLayout.ICON + ScreenLayout.GAP;
        target.frame(ScreenFrame.INSET, GearCell.INFORMATION);
        target.icon("money", left, top);
        target.text(texts.get("shop.price", getName(piece), Integer.toString(piece.getPrice())),
                    new ScreenArea(left + start, top, width - start, ScreenLayout.ICON),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(refusal.map(this::getRefusal).orElseGet(() -> getOffer(piece)),
                    new ScreenArea(left, top + ScreenLayout.ICON, width, STATUS_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    refusal.filter(reason -> reason == FlowRefusal.NOT_ENOUGH_MONEY).isPresent() ? ScreenLayout.WARNING
                                                                                                 : ScreenLayout.INK);
    }

    /**
     * Get why a piece cannot be bought, and how the money comes.
     * 
     * @param refusal The reason.
     * @return The text.
     */
    private String getRefusal(FlowRefusal refusal)
    {
        final String text = texts.get("refusal", refusal);
        return refusal == FlowRefusal.NOT_ENOUGH_MONEY ? text
                                                         + " "
                                                         + texts.get("shop.pay", Integer.toString(Tuning.CAREER_PAY))
                                                       : text;
    }

    /**
     * Get what a piece that can be bought asks for: to be chosen, then paid.
     * 
     * @param piece The piece.
     * @return The text.
     */
    private String getOffer(GearPiece piece)
    {
        final String text;
        if (flow.getPiece().filter(piece::equals).isPresent())
        {
            text = texts.get("shop.left", Integer.toString(career.getCharacter().money() - piece.getPrice()));
        }
        else
        {
            text = texts.get("shop.choose");
        }
        return text;
    }
}
