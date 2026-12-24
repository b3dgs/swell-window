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

import java.util.List;

import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The places of the surf shop: the kinds in a row, under them the models of one, then the materials and the colors of
 * the model shown on the left, and what is said of it on the right. A model made in one material and one color leaves
 * them the whole width.
 * 
 * @param model The model shown.
 */
public record GearShelf(GearModel model)
{
    /** Space between two boxes. */
    private static final int SPACE = 6;
    /** Top of the kinds. */
    private static final int KIND_TOP = 130;
    /** Height of a kind. */
    private static final int KIND_HEIGHT = 42;
    /** Top of the models. */
    private static final int MODEL_TOP = 178;
    /** Height of a model. */
    private static final int MODEL_HEIGHT = 180;
    /** Top of what is under the models. */
    private static final int UNDER_TOP = 364;
    /** Height of what is under the models. */
    private static final int UNDER_HEIGHT = 214;
    /** Width of the materials and of the colors. */
    private static final int VARIANT_WIDTH = 594;
    /** Materials in a row. */
    private static final int MATERIAL_COLUMNS = 2;
    /** Height of a material, and of the colors. */
    private static final int VARIANT_HEIGHT = 67;

    /**
     * Get the place of a kind.
     * 
     * @param kind The kind.
     * @return The place.
     */
    public static ScreenArea getKindArea(GearKind kind)
    {
        return cell(ScreenLayout.WIDTH, KIND_TOP, KIND_HEIGHT, GearKind.values().length, kind.ordinal());
    }

    /**
     * Get the place of a box in a row of boxes of the same width, from the left.
     * 
     * @param width The width of the row.
     * @param top The top of the row.
     * @param height The height of the row.
     * @param count The number of boxes in the row.
     * @param rank The rank of the box.
     * @return The place.
     */
    private static ScreenArea cell(int width, int top, int height, int count, int rank)
    {
        final int left = rank * (width + SPACE) / count;
        final int right = (rank + 1) * (width + SPACE) / count - SPACE;
        return new ScreenArea(ScreenLayout.LEFT + left, top, right - left, height);
    }

    /**
     * Get the model shown first of a kind.
     * 
     * @param kind The kind.
     * @param water The temperature of the water of the day, in degrees Celsius.
     * @return The one most surfers take in this water, or else the first one.
     */
    public static GearModel getUsual(GearKind kind, double water)
    {
        return GearSet.complete(Board.SHORTBOARD, Wetsuit.forWater(water), water)
                      .get(kind)
                      .map(GearItem::getModel)
                      .orElse(kind.getModels().get(0));
    }

    /**
     * Get the place of a model of the kind shown.
     * 
     * @param other The model.
     * @return The place.
     */
    public static ScreenArea getModelArea(GearModel other)
    {
        return cell(ScreenLayout.WIDTH,
                    MODEL_TOP,
                    MODEL_HEIGHT,
                    other.getKind().getModels().size(),
                    other.ordinal());
    }

    /**
     * Get the materials to choose among.
     * 
     * @return The materials, none if there is no choice.
     */
    public List<GearMaterial> getMaterials()
    {
        return model.getMaterials().contains(GearMaterial.PLAIN) ? List.of() : model.getMaterials();
    }

    /**
     * Get the colors to choose among.
     * 
     * @return The colors, none if there is no choice.
     */
    public List<GearColor> getColors()
    {
        return model.getColors().contains(GearColor.PLAIN) ? List.of() : model.getColors();
    }

    /**
     * Get the place of a material.
     * 
     * @param material The material, one of those to choose among.
     * @return The place.
     */
    public ScreenArea getMaterialArea(GearMaterial material)
    {
        final int rank = getMaterials().indexOf(material);
        return cell(VARIANT_WIDTH,
                    UNDER_TOP + rank / MATERIAL_COLUMNS * (VARIANT_HEIGHT + SPACE),
                    VARIANT_HEIGHT,
                    MATERIAL_COLUMNS,
                    rank % MATERIAL_COLUMNS);
    }

    /**
     * Get the place of a color.
     * 
     * @param color The color, one of those to choose among.
     * @return The place, under the materials.
     */
    public ScreenArea getColorArea(GearColor color)
    {
        final int rows = (getMaterials().size() + MATERIAL_COLUMNS - 1) / MATERIAL_COLUMNS;
        return cell(VARIANT_WIDTH,
                    UNDER_TOP + rows * (VARIANT_HEIGHT + SPACE),
                    VARIANT_HEIGHT,
                    getColors().size(),
                    getColors().indexOf(color));
    }

    /**
     * Get the place of what is said of the model shown.
     * 
     * @return The place.
     */
    public ScreenArea getOffer()
    {
        final int left = getColors().isEmpty() ? 0 : VARIANT_WIDTH + 2 * SPACE;
        return new ScreenArea(ScreenLayout.LEFT + left, UNDER_TOP, ScreenLayout.WIDTH - left, UNDER_HEIGHT);
    }
}
