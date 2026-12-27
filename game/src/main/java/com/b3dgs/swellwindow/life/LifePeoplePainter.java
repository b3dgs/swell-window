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
package com.b3dgs.swellwindow.life;

import java.util.List;

import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * Draws the people of the beach in the pixels of the beach: the towels, what is beside them, the bathers, the parasols
 * over them, then the photographers. All the bathers and their things are of one sheet.
 */
final class LifePeoplePainter
{
    /** Way from the middle of a group to its things toward the ocean, in meters. */
    private static final double BAG_AHEAD = 3.0;
    /** Way from the middle of a group with children to their castle toward the ocean, in meters. */
    private static final double CASTLE_AHEAD = 20.0;
    /** Way from a towel to what is beside it, or to the parasol, in meters. */
    private static final double BESIDE = 7.0;
    /** Way from the middle of a group to its parasol toward the land, in meters. */
    private static final double PARASOL_BEHIND = 5.0;
    /** Way from a photographer to its bag alongshore, in meters. */
    private static final double CASE_RIGHT = 11.0;
    /** Way from a photographer to its bag toward the land, in meters. */
    private static final double CASE_BEHIND = 3.0;

    /** The place of the beach in the view. */
    private final LifeWindow window;
    /** The people and their things. */
    private final Sprite person;
    /** The photographers at work. */
    private final Sprite camera;
    /** The bag of a photographer. */
    private final int bag;
    /** The cells of the photographers at work: by look, state, then way. */
    private final int[][][] cameras;

    /**
     * Create a painter.
     * 
     * @param sheets The sheets.
     * @param window The place of the beach in the view.
     */
    LifePeoplePainter(LifePeopleSheets sheets, LifeWindow window)
    {
        super();
        this.window = window;
        person = new Sprite(sheets.getPeople());
        camera = new Sprite(sheets.getCameras());
        bag = sheets.getCell("case");
        final LifePhotographerState[] states = LifePhotographerState.values();
        cameras = new int[LifePeopleSheets.PHOTOGRAPHERS][states.length][];
        for (int look = 0; look < cameras.length; look++)
        {
            for (final LifePhotographerState state : states)
            {
                cameras[look][state.ordinal()] = state.isAtWork() ? sheets.findCamera(look, state.getFrame())
                                                                  : new int[0];
            }
        }
    }

    /**
     * Draw a cell of the people, if any of it shows.
     * 
     * @param commands The frame to fill.
     * @param cell The cell.
     * @param shown How much it shows, from 0 to 1.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    private void draw(CommandBuffer commands, int cell, double shown, double x, double y)
    {
        if (shown > 0.0)
        {
            person.setFrame(cell);
            person.setAlpha(shown);
            window.draw(commands, person, x, y);
        }
    }

    /**
     * Draw the bathers and their things.
     * 
     * @param commands The frame to fill.
     * @param bathers The bathers.
     */
    void renderBathers(CommandBuffer commands, LifeBathers bathers)
    {
        final List<LifeBather> all = bathers.getBathers();
        for (int rank = 0; rank < all.size(); rank++)
        {
            final LifeBather bather = all.get(rank);
            draw(commands,
                 bather.getKind().towel(),
                 bather.getTowelShown(),
                 bather.getTowelX(),
                 bather.getTowelY());
        }
        final List<LifeFamily> families = bathers.getFamilies();
        for (int rank = 0; rank < families.size(); rank++)
        {
            renderThings(commands, families.get(rank));
        }
        for (int rank = 0; rank < all.size(); rank++)
        {
            if (all.get(rank).isThere())
            {
                person.setFrame(all.get(rank).getBody().getCell());
                person.setAlpha(all.get(rank).getShown());
                window.draw(commands, person, all.get(rank).getBody(), all.get(rank).getRoom());
            }
        }
        for (int rank = 0; rank < families.size(); rank++)
        {
            renderParasol(commands, families.get(rank));
        }
    }

    /**
     * Get where the things beside the towels of a group are: between two of them, or beside a single one.
     * 
     * @param family The group.
     * @return The way from its middle to the right, in meters.
     */
    private static double getBeside(LifeFamily family)
    {
        return family.getKind().adults() > 1 ? 0.0 : BESIDE;
    }

    /**
     * Draw what a group has beside its towels, or the castle of its children ahead of them.
     * 
     * @param commands The frame to fill.
     * @param family The group.
     */
    private void renderThings(CommandBuffer commands, LifeFamily family)
    {
        final boolean castle = family.getKind().children() > 0;
        draw(commands,
             family.getKind().bag(),
             family.getShown(),
             family.getX() + (castle ? -BAG_AHEAD : getBeside(family)),
             family.getLaidY() + (castle ? CASTLE_AHEAD : BAG_AHEAD));
    }

    /**
     * Draw the parasol of a group, if it has one.
     * 
     * @param commands The frame to fill.
     * @param family The group.
     */
    private void renderParasol(CommandBuffer commands, LifeFamily family)
    {
        if (family.getKind().parasol() >= 0)
        {
            draw(commands,
                 family.getKind().parasol(),
                 family.getShown(),
                 family.getX() + getBeside(family),
                 family.getLaidY() - PARASOL_BEHIND);
        }
    }

    /**
     * Draw the photographers.
     * 
     * @param commands The frame to fill.
     * @param photographers The photographers.
     */
    void renderPhotographers(CommandBuffer commands, LifePhotographers photographers)
    {
        final List<LifePhotographer> all = photographers.getAll();
        for (int rank = 0; rank < all.size(); rank++)
        {
            final LifePhotographer each = all.get(rank);
            final LifeBody body = each.getBody();
            if (each.getState().isAtWork())
            {
                draw(commands, bag, each.getBag(), body.getX() + CASE_RIGHT, body.getY() - CASE_BEHIND);
                camera.setFrame(cameras[each.getLook()][each.getState().ordinal()][each.getTurn()]);
                window.draw(commands, camera, body);
            }
            else if (each.getState() == LifePhotographerState.WALKING)
            {
                person.setFrame(body.getCell());
                person.setAlpha(each.getShown());
                window.draw(commands, person, body, each.getRoom());
            }
        }
    }
}
