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

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.DefinitionException;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.JsonWriter;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.career.CareerPractice;
import com.b3dgs.swellwindow.career.CareerState;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The file of a saved game (REQ-19): a {@link CareerState} in JSON, with the version of its content. A member more, or
 * another meaning, is a new version, and the reader then keeps the older ones.
 */
final class SaveFile
{
    /** Kind of the file. */
    private static final String FORMAT = "game.career";
    /**
     * Newest version of the file: 1 has no difficulty in the rows of the log, 2 no state of the equipment, 3 a
     * technical level and an endurance in place of the skills by field.
     */
    private static final int VERSION = 5;
    /** First version with the state of each piece of the equipment. */
    private static final int GEAR_VERSION = 3;
    /** First version with the skills by field. */
    private static final int SKILLS_VERSION = 4;
    /** First version with the grudges of the other surfers. */
    private static final int GRUDGES_VERSION = 5;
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
    /** Member of the technical level, before the skills by field. */
    private static final String LEVEL = "level";
    /** Member of the endurance, before the skills by field. */
    private static final String ENDURANCE = "endurance";
    /** Member of the skills. */
    private static final String SKILLS = "skills";
    /** Member of the skills before the last session. */
    private static final String BEFORE = "skillsBefore";
    /** Member of the form. */
    private static final String FORM = "form";
    /** Member of the money. */
    private static final String MONEY = "money";
    /** Member of the leave days left. */
    private static final String LEAVE_DAYS = "leaveDays";
    /** Member of the days taken as leave. */
    private static final String LEAVES = "leaves";
    /** Member of the log. */
    private static final String LOG = "log";
    /** What the surfers of the coast hold against the player. */
    private static final String GRUDGES = "grudges";
    /** The number of one of them. */
    private static final String SURFER = "surfer";
    /** What it holds. */
    private static final String GRUDGE = "grudge";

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
        write(file, BEFORE, state.before());
        file.name(LEAVES).beginArray();
        state.leaves().forEach(file::value);
        file.endArray();
        SaveGear.write(file, state.gear());
        file.name(LOG).beginArray();
        state.log().entries().forEach(entry -> SaveLog.write(file, entry));
        file.endArray();
        file.name(GRUDGES).beginArray();
        state.grudges().values().forEach((surfer, grudge) ->
        {
            file.beginObject();
            write(file, SURFER, surfer.longValue());
            write(file, GRUDGE, grudge.doubleValue());
            file.endObject();
        });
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
        write(file, SKILLS, character.skills());
        write(file, FORM, character.form());
        write(file, MONEY, character.money());
        write(file, LEAVE_DAYS, character.leaveDays());
        file.endObject();
    }

    /**
     * Write skills.
     * 
     * @param file The file.
     * @param name The member.
     * @param skills The skills.
     */
    private static void write(JsonWriter file, String name, Skills skills)
    {
        file.name(name).beginObject();
        skills.values().forEach((skill, value) -> write(file, ScreenTexts.id(skill), value.doubleValue()));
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
        final LogBook log = SaveLog.read(file.getArray(LOG), version);
        final Character character = readCharacter(file.getObject(CHARACTER), version, log);
        final CareerState state = new CareerState(file.getLong(SEED),
                                                  file.getInt(DAY),
                                                  file.getDouble(TIME_OF_DAY),
                                                  file.getInt(SESSIONS),
                                                  file.getDouble(FATIGUE),
                                                  character,
                                                  version < SKILLS_VERSION ? character.skills()
                                                                           : readSkills(file.getObject(BEFORE)),
                                                  leaves,
                                                  readGear(file, version),
                                                  log,
                                                  version < GRUDGES_VERSION ? Grudges.NONE : readGrudges(file));
        file.checkAllRead();
        return state;
    }

    /**
     * Read the equipment. The one of an older file is in a new state, completed for the water of its day.
     * 
     * @param file The file.
     * @param version The version of the file.
     * @return The equipment.
     * @throws DefinitionException If it is not valid.
     */
    private static Gear readGear(Configuration file, int version)
    {
        final Gear gear;
        if (version < GEAR_VERSION)
        {
            final double water = new Weather(file.getLong(SEED)).at(file.getInt(DAY), Slot.MORNING).water();
            gear = SaveGear.readOlder(file, water);
        }
        else
        {
            gear = SaveGear.read(file);
        }
        return gear;
    }

    /**
     * Read a character.
     * 
     * @param object Its object.
     * @param version The version of the file.
     * @param log The log of the game, that tells the skills of an older file.
     * @return The character.
     */
    private static Character readCharacter(Configuration object, int version, LogBook log)
    {
        return new Character(object.getDouble(HEIGHT),
                             object.getDouble(WEIGHT),
                             version < SKILLS_VERSION ? CareerPractice.deduce(object.getDouble(LEVEL),
                                                                              object.getDouble(ENDURANCE),
                                                                              log)
                                                      : readSkills(object.getObject(SKILLS)),
                             object.getDouble(FORM),
                             object.getInt(MONEY),
                             object.getInt(LEAVE_DAYS));
    }

    /**
     * Read skills.
     * 
     * @param object Their object.
     * @return The skills.
     */
    private static Skills readSkills(Configuration object)
    {
        return Skills.create(skill -> object.getDouble(ScreenTexts.id(skill)));
    }

    /**
     * Read what the surfers of the coast hold against the player.
     * 
     * @param file The file.
     * @return The grudges.
     */
    private static Grudges readGrudges(Configuration file)
    {
        final JsonArray surfers = file.getArray(GRUDGES);
        final Map<Integer, Double> grudges = new TreeMap<>();
        for (int index = 0; index < surfers.size(); index++)
        {
            final Configuration surfer = new Configuration(surfers.get(index).asObject());
            grudges.put(Integer.valueOf(surfer.getInt(SURFER)), Double.valueOf(surfer.getDouble(GRUDGE)));
            surfer.checkAllRead();
        }
        return new Grudges(grudges);
    }

    /**
     * Private constructor.
     */
    private SaveFile()
    {
        throw new UnsupportedOperationException();
    }
}
