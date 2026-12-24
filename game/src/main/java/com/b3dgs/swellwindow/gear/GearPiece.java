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
package com.b3dgs.swellwindow.gear;

import java.util.function.ToDoubleFunction;

/**
 * A piece of equipment as the surf shop sells it, whoever owns it and whatever its state.
 * 
 * @param model What it is.
 * @param material The material, one of those of the model.
 * @param color The color, one of those of the model: it changes nothing but the look.
 */
public record GearPiece(GearModel model, GearMaterial material, GearColor color)
{
    /**
     * Create a piece.
     * 
     * @throws IllegalArgumentException If the model is not made in the material or in the color.
     */
    public GearPiece
    {
        if (!model.getMaterials().contains(material) || !model.getColors().contains(color))
        {
            throw new IllegalArgumentException(model + " is not made in " + material + ", " + color);
        }
    }

    /**
     * Create a piece in the usual material and color of its model.
     * 
     * @param model What it is.
     * @return The piece.
     */
    public static GearPiece of(GearModel model)
    {
        return of(model, model.getMaterials().get(0));
    }

    /**
     * Create a piece in the usual color of its model.
     * 
     * @param model What it is.
     * @param material The material, one of those of the model.
     * @return The piece.
     * @throws IllegalArgumentException If the model is not made in the material.
     */
    public static GearPiece of(GearModel model, GearMaterial material)
    {
        return new GearPiece(model, material, model.getColors().get(0));
    }

    /**
     * Get another model as near to this piece as it is made.
     * 
     * @param other What it is.
     * @return The piece, in the same material and the same color, or in the usual ones if it is not made in them.
     */
    public GearPiece as(GearModel other)
    {
        return new GearPiece(other,
                             other.getMaterials().contains(material) ? material : other.getMaterials().get(0),
                             other.getColors().contains(color) ? color : other.getColors().get(0));
    }

    /**
     * Get the kind of equipment.
     * 
     * @return The kind.
     */
    public GearKind getKind()
    {
        return model.getKind();
    }

    /**
     * Get the price in the surf shop.
     * 
     * @return The price, in units of the currency of the game.
     */
    public int getPrice()
    {
        final double price = model.getPrice() * getRatio(GearMaterial::getPrice) / ShopTuning.PRICE_STEP;
        return (int) Math.round(price) * ShopTuning.PRICE_STEP;
    }

    /**
     * Compare its material with the usual one of its model, whose numbers are those of the model.
     * 
     * @param value What to compare.
     * @return The factor, exactly 1 in the usual material.
     */
    double getRatio(ToDoubleFunction<GearMaterial> value)
    {
        return value.applyAsDouble(material) / value.applyAsDouble(model.getMaterials().get(0));
    }
}
