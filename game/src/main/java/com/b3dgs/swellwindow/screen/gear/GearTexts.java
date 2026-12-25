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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Cover;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearEffect;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.gear.Wax;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.settings.ScreenTexts;

/**
 * What the screens say of a piece of equipment: what it is, its state, and what it changes in the water, compared with
 * the usual equipment on a new shortboard.
 * 
 * @param texts The texts.
 * @param water The temperature of the water of the day, in degrees Celsius.
 */
public record GearTexts(ScreenTexts texts, double water)
{
    /** Start of the keys of what a piece changes. */
    private static final String TRAIT = "gear-trait.";
    /** End of the key of the speed of the paddling. */
    private static final String PADDLE = "paddle";
    /** End of the key of how fast a board turns. */
    private static final String TURN = "turn";
    /** End of the key of the speed on a wave. */
    private static final String SPEED = "speed";
    /** Between two of them in a sentence. */
    private static final String SEPARATOR = ", ";
    /** Decimals of the factors. */
    private static final int DECIMALS = 2;

    /**
     * Get what a piece is.
     * 
     * @param piece The piece.
     * @return Its name, then its material and its color if it is made in several.
     */
    public String getName(GearPiece piece)
    {
        final List<String> parts = getVariant(piece);
        parts.add(0, texts.gear(piece.model()));
        return String.join(SEPARATOR, parts);
    }

    /**
     * Get the material and the color of a piece.
     * 
     * @param piece The piece.
     * @return Their names, without what it is not made in several of, in a list to change.
     */
    public List<String> getVariant(GearPiece piece)
    {
        final List<String> parts = new ArrayList<>();
        if (piece.material() != GearMaterial.PLAIN)
        {
            parts.add(texts.get("material", piece.material()));
        }
        if (piece.color() != GearColor.PLAIN)
        {
            parts.add(texts.get("color", piece.color()));
        }
        return parts;
    }

    /**
     * Get the name of a kind that is not taken.
     * 
     * @param kind The kind.
     * @return The text.
     */
    public String getNone(GearKind kind)
    {
        return texts.get("gear-none", kind);
    }

    /**
     * Get what a new piece changes, in a sentence.
     * 
     * @param piece The piece.
     * @return The sentence.
     */
    public String getWorth(GearPiece piece)
    {
        return getWorth(new GearItem(0, piece, 1.0));
    }

    /**
     * Get what a piece changes, in a sentence.
     * 
     * @param item The piece.
     * @return The sentence.
     */
    public String getWorth(GearItem item)
    {
        return start(String.join(SEPARATOR, getTraits(item)));
    }

    /**
     * Get what a piece changes, in lines.
     * 
     * @param item The piece.
     * @return The lines.
     */
    public List<String> getLines(GearItem item)
    {
        final List<String> lines = new ArrayList<>();
        getTraits(item).forEach(trait -> lines.add(start(trait)));
        return lines;
    }

    /**
     * Start a text with a capital letter.
     * 
     * @param text The text, not empty.
     * @return The text as the start of a sentence.
     */
    private static String start(String text)
    {
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }

    /**
     * Get what a piece changes.
     * 
     * @param item The piece.
     * @return The changes, the most felt first.
     */
    private List<String> getTraits(GearItem item)
    {
        return switch (item.getKind())
        {
            case BOARD -> getBoard(item);
            case FINS -> getFins(item);
            case LEASH -> getLeash(item);
            case WAX -> getWax((Wax) item.getModel());
            case SUIT -> getSuit(item);
            case COVER -> List.of(texts.get(TRAIT + "cover", texts.percent(((Cover) item.getModel()).getPart())));
        };
    }

    /**
     * Get what the usual equipment changes with a piece in place of the one of its kind.
     * 
     * @param item The piece.
     * @return What it changes.
     */
    private GearEffect getEffect(GearItem item)
    {
        return GearEffect.of(GearSet.complete(Board.SHORTBOARD, Wetsuit.forWater(water), water).with(item), water);
    }

    /**
     * Get a change told by a factor.
     * 
     * @param name The end of its key.
     * @param factor The factor.
     * @return The text.
     */
    private String getFactor(String name, double factor)
    {
        return texts.get(TRAIT + name, texts.number(factor, DECIMALS));
    }

    /**
     * Get what a board changes.
     * 
     * @param item The board.
     * @return The changes.
     */
    private List<String> getBoard(GearItem item)
    {
        final GearEffect effect = getEffect(item);
        return List.of(getFactor(PADDLE, effect.paddle()),
                       getFactor(((Board) item.getModel()).isRolled() ? "roll" : "dive", effect.dive()),
                       getFactor(TURN, effect.turn()),
                       getFactor(SPEED, effect.speed()),
                       getFactor("damage", item.piece().material().getDamage()));
    }

    /**
     * Get what fins change.
     * 
     * @param item The fins.
     * @return The changes.
     */
    private List<String> getFins(GearItem item)
    {
        final GearEffect effect = getEffect(item);
        return List.of(getFactor(TURN, effect.turn()),
                       getFactor(SPEED, effect.speed()),
                       getFactor("hold", effect.hold()),
                       getFactor("loss", item.piece().material().getLoss()));
    }

    /**
     * Get what a leash changes.
     * 
     * @param item The leash.
     * @return The changes.
     */
    private List<String> getLeash(GearItem item)
    {
        final double height = ((Leash) item.getModel()).getHold(item.state()) * Tuning.PASS_HEIGHT_FULL;
        final double paddle = getEffect(item).paddle();
        final List<String> traits = new ArrayList<>();
        traits.add(texts.get(TRAIT + "leash", texts.height(height)));
        if (paddle < 1.0)
        {
            traits.add(getFactor(PADDLE, paddle));
        }
        return traits;
    }

    /**
     * Get what a wax changes.
     * 
     * @param wax The wax.
     * @return The changes.
     */
    private List<String> getWax(Wax wax)
    {
        return List.of(getRange(wax.getColdest(), wax.getWarmest()),
                       texts.get(TRAIT + "grip", texts.percent(wax.getGrip(water))));
    }

    /**
     * Get what a wetsuit changes.
     * 
     * @param item The wetsuit.
     * @return The changes.
     */
    private List<String> getSuit(GearItem item)
    {
        final Wetsuit suit = (Wetsuit) item.getModel();
        final boolean thickest = suit == Wetsuit.SUIT_5_4;
        return List.of(getRange(thickest ? Double.NEGATIVE_INFINITY : suit.getColdest(),
                                thickest ? Wetsuit.SUIT_4_3.getColdest() : Double.POSITIVE_INFINITY),
                       texts.get(TRAIT + "warmth",
                                 texts.percent(1.0 - Wetsuit.getLoss(item.state()) / Wetsuit.getLoss(0.0))));
    }

    /**
     * Get the water a piece is made for.
     * 
     * @param coldest The coldest water, in degrees Celsius, infinite without limit.
     * @param warmest The warmest water, in degrees Celsius, infinite without limit.
     * @return The text.
     */
    private String getRange(double coldest, double warmest)
    {
        final String text;
        if (Double.isInfinite(coldest))
        {
            text = texts.get(TRAIT + "water-under", texts.temperature(warmest));
        }
        else if (Double.isInfinite(warmest))
        {
            text = texts.get(TRAIT + "water-over", texts.temperature(coldest));
        }
        else
        {
            text = texts.get(TRAIT + "water-between", texts.temperature(coldest), texts.temperature(warmest));
        }
        return text;
    }
}
