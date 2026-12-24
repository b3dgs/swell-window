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
package com.b3dgs.swellwindow.save;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.DefinitionException;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonWriter;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;

/**
 * The equipment in the file of the saved game: every piece with its state, and those chosen.
 */
final class SaveGear
{
    /** Member of the pieces owned. */
    private static final String GEAR = "gear";
    /** Member of the numbers of those chosen. */
    private static final String CHOSEN = "chosen";
    /** Member of the number of a piece. */
    private static final String ID = "id";
    /** Member of the kind of a piece. */
    private static final String KIND = "kind";
    /** Member of what a piece is. */
    private static final String MODEL = "model";
    /** Member of the material of a piece. */
    private static final String MATERIAL = "material";
    /** Member of the color of a piece. */
    private static final String COLOR = "color";
    /** Member of the state of a piece. */
    private static final String STATE = "state";

    /** Member of the boards owned, before the state of the pieces. */
    private static final String BOARDS = "boards";
    /** Member of the suits owned, before the state of the pieces. */
    private static final String SUITS = "suits";
    /** Member of the board chosen, before the state of the pieces. */
    private static final String BOARD = "board";
    /** Member of the suit chosen, before the state of the pieces. */
    private static final String SUIT = "suit";

    /**
     * Write the equipment.
     * 
     * @param file The file, in the object of the game.
     * @param gear The equipment.
     */
    static void write(JsonWriter file, Gear gear)
    {
        file.name(GEAR).beginArray();
        gear.items().forEach(item -> write(file, item));
        file.endArray();
        file.name(CHOSEN).beginArray();
        gear.chosen().forEach(file::value);
        file.endArray();
    }

    /**
     * Write a piece.
     * 
     * @param file The file, in the array of the pieces.
     * @param item The piece.
     */
    private static void write(JsonWriter file, GearItem item)
    {
        file.beginObject();
        SaveFile.write(file, ID, item.id());
        SaveFile.write(file, KIND, ScreenTexts.id(item.getKind()));
        SaveFile.write(file, MODEL, ScreenTexts.modelId(item.getModel()));
        SaveFile.write(file, MATERIAL, ScreenTexts.id(item.piece().material()));
        SaveFile.write(file, COLOR, ScreenTexts.id(item.piece().color()));
        SaveFile.write(file, STATE, item.state());
        file.endObject();
    }

    /**
     * Read the equipment.
     * 
     * @param file The game.
     * @return The equipment.
     * @throws DefinitionException If a member is missing or not valid.
     * @throws IllegalArgumentException If the pieces are none a game can have.
     */
    static Gear read(Configuration file)
    {
        final List<GearItem> items = new ArrayList<>();
        final JsonArray pieces = file.getArray(GEAR);
        for (int index = 0; index < pieces.size(); index++)
        {
            items.add(readItem(new Configuration(pieces.get(index).asObject())));
        }
        final Set<Integer> chosen = new TreeSet<>();
        final JsonArray ids = file.getArray(CHOSEN);
        for (int index = 0; index < ids.size(); index++)
        {
            chosen.add(Integer.valueOf(ids.get(index).asInt()));
        }
        return new Gear(items, chosen);
    }

    /**
     * Read a piece.
     * 
     * @param object The piece.
     * @return The piece.
     * @throws DefinitionException If a member is missing or not valid.
     */
    private static GearItem readItem(Configuration object)
    {
        final GearKind kind = Settings.getChoice(object, KIND, GearKind.values());
        final GearPiece piece = new GearPiece(readModel(object, kind),
                                              Settings.getChoice(object, MATERIAL, GearMaterial.values()),
                                              Settings.getChoice(object, COLOR, GearColor.values()));
        return new GearItem(object.getInt(ID), piece, object.getDouble(STATE));
    }

    /**
     * Read what a piece is.
     * 
     * @param object The piece.
     * @param kind The kind of the piece.
     * @return The model.
     * @throws DefinitionException If the member is missing or is no model of the kind.
     */
    private static GearModel readModel(Configuration object, GearKind kind)
    {
        final String id = object.getString(MODEL);
        return kind.getModels()
                   .stream()
                   .filter(model -> ScreenTexts.modelId(model).equals(id))
                   .findFirst()
                   .orElseThrow(() -> object.createError(MODEL, "Unknown model: " + id));
    }

    /**
     * Read the equipment of a game from before the state of the pieces: its boards and its suits are as new, with the
     * fins, the leash and the wax of a new game, and the same board and suit are chosen.
     * 
     * @param file The game.
     * @param water The water temperature of the day of the game, in degrees Celsius.
     * @return The equipment.
     * @throws DefinitionException If a member is missing or not valid.
     * @throws IllegalArgumentException If the board or the suit chosen is not owned.
     */
    static Gear readOlder(Configuration file, double water)
    {
        final Gear gear = Gear.of(readAll(file, BOARDS, Board.values()),
                                  readAll(file, SUITS, Wetsuit.values()),
                                  water);
        return choose(choose(gear, Settings.getChoice(file, BOARD, Board.values())),
                      Settings.getChoice(file, SUIT, Wetsuit.values()));
    }

    /**
     * Choose the piece of a model.
     * 
     * @param gear The equipment.
     * @param model The model.
     * @return The equipment with this choice.
     * @throws IllegalArgumentException If none is owned.
     */
    private static Gear choose(Gear gear, GearModel model)
    {
        return gear.choose(gear.find(model)
                               .orElseThrow(() -> new IllegalArgumentException("chosen but not owned: " + model)));
    }

    /**
     * Read the names of constants.
     * 
     * @param <E> The type of the constants.
     * @param file The file.
     * @param name The member.
     * @param values The constants.
     * @return Those named.
     * @throws DefinitionException If the member is missing or a name is unknown.
     */
    private static <E extends Enum<E>> Set<E> readAll(Configuration file, String name, E[] values)
    {
        final Set<E> read = new TreeSet<>();
        final JsonArray ids = file.getArray(name);
        for (int index = 0; index < ids.size(); index++)
        {
            final String id = ids.get(index).asString();
            read.add(List.of(values)
                         .stream()
                         .filter(value -> ScreenTexts.id(value).equals(id))
                         .findFirst()
                         .orElseThrow(() -> file.createError(name, "Unknown name: " + id)));
        }
        return read;
    }

    /**
     * Private constructor.
     */
    private SaveGear()
    {
        throw new UnsupportedOperationException();
    }
}
