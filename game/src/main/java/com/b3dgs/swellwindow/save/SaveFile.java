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
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.JsonWriter;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.career.CareerState;
import com.b3dgs.swellwindow.career.Gear;
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.Wetsuit;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;

/**
 * The file of a saved game (REQ-19): a {@link CareerState} in JSON, with the version of its content. A member more, or
 * another meaning, is a new version, and the reader then keeps the older ones.
 */
final class SaveFile
{
    /** Kind of the file. */
    private static final String FORMAT = "game.career";
    /** Newest version of the file: 1 has no difficulty in the rows of the log. */
    private static final int VERSION = 2;
    /** Most values one inside the other. */
    private static final int DEPTH = 16;
    /** Longest text, in characters. */
    private static final int TEXT = 256;

    /** Member of the seed. */
    private static final String SEED = "seed";
    /** Member of a day index. */
    private static final String DAY = "day";
    /** Member of the time of the day. */
    private static final String TIME_OF_DAY = "timeOfDay";
    /** Member of the sessions done in the day. */
    private static final String SESSIONS = "sessions";
    /** Member of their fatigue. */
    private static final String FATIGUE = "fatigue";
    /** Member of the character. */
    private static final String CHARACTER = "character";
    /** Member of a height. */
    private static final String HEIGHT = "height";
    /** Member of the weight. */
    private static final String WEIGHT = "weight";
    /** Member of the technical level. */
    private static final String LEVEL = "level";
    /** Member of the endurance. */
    private static final String ENDURANCE = "endurance";
    /** Member of the form. */
    private static final String FORM = "form";
    /** Member of the money. */
    private static final String MONEY = "money";
    /** Member of the leave days left. */
    private static final String LEAVE_DAYS = "leaveDays";
    /** Member of the days taken as leave. */
    private static final String LEAVES = "leaves";
    /** Member of the boards owned. */
    private static final String BOARDS = "boards";
    /** Member of the suits owned. */
    private static final String SUITS = "suits";
    /** Member of the board chosen. */
    private static final String BOARD = "board";
    /** Member of the suit chosen. */
    private static final String SUIT = "suit";
    /** Member of the log. */
    private static final String LOG = "log";

    /**
     * Write a game as a file.
     * 
     * @param state The game.
     * @return The content of the file.
     */
    static byte[] encode(CareerState state)
    {
        final JsonWriter file = new JsonWriter().beginObject();
        write(file, Configuration.FORMAT, FORMAT);
        write(file, Configuration.VERSION, VERSION);
        write(file, SEED, state.seed());
        write(file, DAY, state.day());
        write(file, TIME_OF_DAY, state.timeOfDay());
        write(file, SESSIONS, state.sessions());
        write(file, FATIGUE, state.fatigue());
        write(file, CHARACTER, state.character());
        file.name(LEAVES).beginArray();
        state.leaves().forEach(file::value);
        file.endArray();
        write(file, BOARDS, state.gear().boards());
        write(file, SUITS, state.gear().suits());
        write(file, BOARD, ScreenTexts.id(state.board()));
        write(file, SUIT, ScreenTexts.id(state.suit()));
        file.name(LOG).beginArray();
        state.log().entries().forEach(entry -> SaveLog.write(file, entry));
        return file.endArray().endObject().toBytes();
    }

    /**
     * Write a whole number.
     * 
     * @param file The file.
     * @param name The member.
     * @param value The number.
     */
    static void write(JsonWriter file, String name, long value)
    {
        file.name(name).value(value);
    }

    /**
     * Write a number.
     * 
     * @param file The file.
     * @param name The member.
     * @param value The number.
     */
    static void write(JsonWriter file, String name, double value)
    {
        file.name(name).value(value);
    }

    /**
     * Write a text.
     * 
     * @param file The file.
     * @param name The member.
     * @param value The text.
     */
    static void write(JsonWriter file, String name, String value)
    {
        file.name(name).value(value);
    }

    /**
     * Write constants.
     * 
     * @param file The file.
     * @param name The member.
     * @param values The constants.
     */
    private static void write(JsonWriter file, String name, List<? extends Enum<?>> values)
    {
        file.name(name).beginArray();
        values.forEach(value -> file.value(ScreenTexts.id(value)));
        file.endArray();
    }

    /**
     * Write a character.
     * 
     * @param file The file.
     * @param name The member.
     * @param character The character.
     */
    private static void write(JsonWriter file, String name, Character character)
    {
        file.name(name).beginObject();
        write(file, HEIGHT, character.height());
        write(file, WEIGHT, character.weight());
        write(file, LEVEL, character.level());
        write(file, ENDURANCE, character.endurance());
        write(file, FORM, character.form());
        write(file, MONEY, character.money());
        write(file, LEAVE_DAYS, character.leaveDays());
        file.endObject();
    }

    /**
     * Read the game of a file.
     * 
     * @param key The file.
     * @param data Its content.
     * @return The game.
     * @throws DefinitionException If the content is not the one of a file of this version.
     * @throws IllegalArgumentException If a value is none a game can have.
     */
    static CareerState decode(ResourceKey key, byte[] data)
    {
        final JsonReader reader = new JsonReader(SaveStore.MAX_READ_LIMIT, DEPTH, TEXT);
        final Configuration file = new Configuration(reader.read(data, key.path()).asObject());
        final int version = file.checkFormat(FORMAT, VERSION);
        final Set<Integer> leaves = new TreeSet<>();
        final JsonArray days = file.getArray(LEAVES);
        for (int index = 0; index < days.size(); index++)
        {
            leaves.add(Integer.valueOf(days.get(index).asInt()));
        }
        final CareerState state = new CareerState(file.getLong(SEED),
                                                  file.getInt(DAY),
                                                  file.getDouble(TIME_OF_DAY),
                                                  file.getInt(SESSIONS),
                                                  file.getDouble(FATIGUE),
                                                  readCharacter(file.getObject(CHARACTER)),
                                                  leaves,
                                                  new Gear(readAll(file, BOARDS, Board.values()),
                                                           readAll(file, SUITS, Wetsuit.values())),
                                                  Settings.getChoice(file, BOARD, Board.values()),
                                                  Settings.getChoice(file, SUIT, Wetsuit.values()),
                                                  SaveLog.read(file.getArray(LOG), version));
        file.checkAllRead();
        return state;
    }

    /**
     * Read constants.
     * 
     * @param <E> The type of the constants.
     * @param file The file.
     * @param name The member.
     * @param values All the constants.
     * @return The constants.
     * @throws DefinitionException If one is unknown.
     */
    private static <E extends Enum<E>> List<E> readAll(Configuration file, String name, E[] values)
    {
        final List<E> read = new ArrayList<>();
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
     * Read a character.
     * 
     * @param object Its object.
     * @return The character.
     */
    private static Character readCharacter(Configuration object)
    {
        return new Character(object.getDouble(HEIGHT),
                             object.getDouble(WEIGHT),
                             object.getDouble(LEVEL),
                             object.getDouble(ENDURANCE),
                             object.getDouble(FORM),
                             object.getInt(MONEY),
                             object.getInt(LEAVE_DAYS));
    }

    /**
     * Private constructor.
     */
    private SaveFile()
    {
        throw new UnsupportedOperationException();
    }
}
