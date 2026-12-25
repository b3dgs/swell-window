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
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.screen.gear.GearBox;
import com.b3dgs.swellwindow.screen.gear.GearShelf;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenCue;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * The surf shop (REQ-11): a shelf for each kind of equipment, with the models it has, their prices, and those already
 * owned roped; under it the materials and the colors of the model. The player chooses a piece, then buys it with the
 * button: nothing is bought by a single press. What cannot be bought says why. Going back goes to the equipment.
 */
final class ShopScreen extends GearScreen
{
    /** Identifier of the button that buys the piece chosen. */
    static final String BUY = "buy";

    /** Rank of the row of the models, then that of each row of materials and that of the colors. */
    private static final int ROW_MODELS = ROW_GEAR + 1;
    /** Materials in a row. */
    private static final int MATERIAL_COLUMNS = 2;
    /** Space around the name in a small box. */
    private static final int NAME_MARGIN = 8;
    /** Space around a color in its box. */
    private static final int COLOR_MARGIN = 14;
    /** Space under a price. */
    private static final int PRICE_MARGIN = 5;
    /** Lines of what a piece changes. */
    private static final int WORTH_LINES = 4;
    /** Lines of what can be done. */
    private static final int OFFER_LINES = 2;

    /** The places of the kind offered. */
    private final GearShelf shelf;
    /** The piece offered: the one chosen, or else the first one that is not owned. */
    private final GearPiece offered;

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    ShopScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.SHOP);
        offered = flow.getPiece().orElseGet(this::getFirst);
        shelf = new GearShelf(offered.model());
        for (final GearKind kind : GearKind.values())
        {
            page.addCell(ROW_GEAR,
                         id(kind),
                         GearShelf.getKindArea(kind),
                         true,
                         () -> flow.setPiece(GearPiece.of(GearShelf.getUsual(kind, career.getWater()))));
        }
        for (final GearModel model : offered.getKind().getModels())
        {
            page.addCell(ROW_MODELS,
                         ScreenTexts.kindId(model),
                         GearShelf.getModelArea(model),
                         true,
                         () -> choose(offered.as(model)));
        }
        for (final GearMaterial material : shelf.getMaterials())
        {
            page.addCell(ROW_MODELS + 1 + shelf.getMaterials().indexOf(material) / MATERIAL_COLUMNS,
                         id(material),
                         shelf.getMaterialArea(material),
                         true,
                         () -> choose(new GearPiece(offered.model(), material, offered.color())));
        }
        for (final GearColor color : shelf.getColors())
        {
            page.addCell(ROW_BUTTONS - 1,
                         id(color),
                         shelf.getColorArea(color),
                         true,
                         () -> choose(new GearPiece(offered.model(), offered.material(), color)));
        }
        page.addButton(ROW_BUTTONS,
                       BUY,
                       OWN_BUTTON,
                       texts.get("action." + BUY),
                       !flow.buyRefusal().isPresent(),
                       this::buy);
    }

    /**
     * Choose a piece to buy. One over the money can be looked at, and is told so.
     * 
     * @param piece The piece.
     */
    private void choose(GearPiece piece)
    {
        flow.setPiece(piece);
        if (career.buyRefusal(piece).isPresent())
        {
            art.tell(ScreenCue.REFUSE);
        }
    }

    /**
     * Buy the piece chosen.
     */
    private void buy()
    {
        flow.buy();
        art.tell(ScreenCue.BUY);
    }

    /**
     * Get the identifier of the shelf of a kind.
     * 
     * @param kind The kind.
     * @return The identifier.
     */
    static String id(GearKind kind)
    {
        return "shelf-" + ScreenTexts.id(kind);
    }

    /**
     * Get the identifier of the box of a material.
     * 
     * @param material The material.
     * @return The identifier.
     */
    static String id(GearMaterial material)
    {
        return "material-" + ScreenTexts.id(material);
    }

    /**
     * Get the identifier of the box of a color.
     * 
     * @param color The color.
     * @return The identifier.
     */
    static String id(GearColor color)
    {
        return "color-" + ScreenTexts.id(color);
    }

    /**
     * Get the piece offered when the player comes to the shop.
     * 
     * @return The first board that is not owned.
     */
    private GearPiece getFirst()
    {
        final List<GearModel> boards = GearKind.BOARD.getModels();
        return GearPiece.of(boards.stream().filter(board -> getOwned(board) == 0).findFirst().orElse(boards.get(0)));
    }

    /**
     * Count the pieces owned of a model, in any material and color.
     * 
     * @param model The model.
     * @return The number of pieces.
     */
    private int getOwned(GearModel model)
    {
        return (int) career.getGear()
                           .getItems(model.getKind())
                           .stream()
                           .filter(item -> item.getModel() == model)
                           .count();
    }

    @Override
    String getFirstFocus()
    {
        return ScreenTexts.kindId(offered.model());
    }

    @Override
    void composeGear(ScreenCanvas target)
    {
        final GearPiece named = getNamed();
        for (final GearKind kind : GearKind.values())
        {
            composeName(target, GearShelf.getKindArea(kind), texts.get("gear-kind", kind), kind == offered.getKind());
        }
        for (final GearModel model : offered.getKind().getModels())
        {
            composeModel(target, offered.as(model));
        }
        for (final GearMaterial material : shelf.getMaterials())
        {
            composeName(target,
                        shelf.getMaterialArea(material),
                        texts.get("material", material),
                        material == offered.material());
        }
        for (final GearColor color : shelf.getColors())
        {
            composeColor(target, color);
        }
        composeOffer(target, named);
    }

    /**
     * Get the piece to speak of: the model that has the focus, else the piece offered.
     * 
     * @return The piece.
     */
    private GearPiece getNamed()
    {
        final String focus = page.getFocus().orElse("");
        return offered.getKind()
                    .getModels()
                    .stream()
                    .filter(model -> ScreenTexts.kindId(model).equals(focus))
                    .findFirst()
                    .map(offered::as)
                    .orElse(offered);
    }

    /**
     * Compose a small box with a name in it.
     * 
     * @param target What is shown.
     * @param area Its place.
     * @param name The name.
     * @param selected <code>true</code> if it is the one chosen.
     */
    private static void composeName(ScreenCanvas target, ScreenArea area, String name, boolean selected)
    {
        target.frame(selected ? ScreenFrame.SELECTED : ScreenFrame.BUTTON, area);
        target.text(name, area.inset(NAME_MARGIN), TextAlign.CENTER, ScreenLayout.INK);
    }

    /**
     * Compose a color, chosen or not.
     * 
     * @param target What is shown.
     * @param color The color.
     */
    private void composeColor(ScreenCanvas target, GearColor color)
    {
        final ScreenArea area = shelf.getColorArea(color);
        final ScreenArea inside = area.inset(COLOR_MARGIN);
        target.frame(color == offered.color() ? ScreenFrame.SELECTED : ScreenFrame.BUTTON, area);
        target.fill(inside, ScreenLayout.INK);
        target.fill(inside.inset(ScreenLayout.SCALE), color.getArgb());
    }

    /**
     * Compose a model, with its price under it: one already owned can be bought again.
     * 
     * @param target What is shown.
     * @param piece The model, in the material and the color offered.
     */
    private void composeModel(ScreenCanvas target, GearPiece piece)
    {
        final ScreenArea area = GearShelf.getModelArea(piece.model());
        final GearBox box = new GearBox(art, target);
        final int owned = getOwned(piece.model());
        final boolean chosen = flow.getPiece().filter(asked -> asked.model() == piece.model()).isPresent();
        target.frame(chosen ? ScreenFrame.SELECTED : ScreenFrame.BUTTON, area);
        if (owned > 0)
        {
            target.frame(ScreenFrame.OWNED, area);
        }
        box.large(piece, new ScreenArea(area.x(), area.y(), area.width(), area.height() - ScreenLayout.LINE));
        box.count(area, owned);
        composePrice(target, piece, area);
    }

    /**
     * Compose the price of a model, with a sign beside it when it is over the money.
     * 
     * @param target What is shown.
     * @param piece The model, in the material and the color offered.
     * @param area The place of the model.
     */
    private void composePrice(ScreenCanvas target, GearPiece piece, ScreenArea area)
    {
        final String price = Integer.toString(piece.getPrice());
        final int top = area.y() + area.height() - ScreenLayout.LINE - PRICE_MARGIN;
        target.text(price,
                    new ScreenArea(area.x(), top, area.width(), ScreenLayout.LINE),
                    TextAlign.CENTER,
                    ScreenLayout.INK);
        if (career.buyRefusal(piece).isPresent())
        {
            final int half = price.length() * ScreenLayout.FONT_WIDTH * ScreenLayout.SCALE / 2;
            target.picture(ScreenSheet.SMALL_ICONS,
                           "warning",
                           area.x() + area.width() / 2 - half - ScreenLayout.ICON_SMALL - PRICE_MARGIN,
                           top + (ScreenLayout.LINE - ScreenLayout.ICON_SMALL) / 2,
                           1.0);
        }
    }

    /**
     * Compose what a piece is, what it changes, its price, and what the player can do.
     * 
     * @param target What is shown.
     * @param piece The piece.
     */
    private void composeOffer(ScreenCanvas target, GearPiece piece)
    {
        final ScreenArea area = shelf.getOffer();
        final Optional<FlowRefusal> refusal = career.buyRefusal(piece);
        final int left = area.x() + ScreenLayout.PADDING;
        final int top = area.y() + ScreenLayout.PADDING;
        final int width = area.width() - 2 * ScreenLayout.PADDING;
        final int start = ScreenLayout.ICON + ScreenLayout.GAP;
        final int worth = top + 2 * ScreenLayout.LINE;
        target.frame(ScreenFrame.INSET, area);
        target.icon("money", left, top + (2 * ScreenLayout.LINE - ScreenLayout.ICON) / 2);
        target.text(texts.get("shop.price", pieces.getName(piece), Integer.toString(piece.getPrice())),
                    new ScreenArea(left + start, top, width - start, 2 * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(pieces.getWorth(piece),
                    new ScreenArea(left, worth, width, WORTH_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(refusal.map(this::getRefusal).orElseGet(() -> getOffer(piece)),
                    new ScreenArea(left,
                                   worth + WORTH_LINES * ScreenLayout.LINE,
                                   width,
                                   OFFER_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    refusal.isPresent() ? ScreenLayout.WARNING : ScreenLayout.INK);
    }

    /**
     * Get why a piece cannot be bought, and how the money comes.
     * 
     * @param refusal The reason.
     * @return The text.
     */
    private String getRefusal(FlowRefusal refusal)
    {
        return texts.get("refusal", refusal) + " " + texts.get("shop.pay", Integer.toString(Tuning.CAREER_PAY));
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
        if (!flow.buyRefusal().isPresent() && flow.getPiece().filter(chosen -> chosen.equals(piece)).isPresent())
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
