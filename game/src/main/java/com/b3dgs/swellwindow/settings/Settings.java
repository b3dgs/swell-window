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
package com.b3dgs.swellwindow.settings;

import java.util.function.Supplier;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.DefinitionException;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.JsonWriter;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.resources.ResourceException;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.ResourceProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.TimingAid;

/**
 * What the player chose in the options, whatever the game in progress. With a storage it is read once at the start and
 * written by {@link #save()}, to call when the player changes it, never during play; without one it lasts as long as
 * the application. To use on the thread that runs the game.
 */
public final class Settings
{
    /** The file, in the storage of the game. */
    static final ResourceKey KEY = new ResourceKey("settings.json");
    /** Kind of the file. */
    private static final String FORMAT = "game.settings";
    /** Newest version of the file: 1 has no view of the ride, 2 no difficulty, 3 no aid nor sound nor language. */
    private static final int VERSION = 4;
    /** First version of the file with the view of the ride. */
    private static final int RIDE_VIEW_VERSION = 2;
    /** First version of the file with the difficulty. */
    private static final int DIFFICULTY_VERSION = 3;
    /** First version of the file with the aids, the volume and the language. */
    private static final int AIDS_VERSION = 4;
    /** Member of the unit of the wind. */
    private static final String WIND = "wind";
    /** Member of the unit of the heights. */
    private static final String HEIGHT = "height";
    /** Member of the unit of the temperatures. */
    private static final String TEMPERATURE = "temperature";
    /** Member of the view of the ride. */
    private static final String RIDE_VIEW = "ride-view";
    /** Member of the difficulty. */
    private static final String DIFFICULTY = "difficulty";
    /** Member of the help for the timed actions. */
    private static final String TIMING = "timing";
    /** Member of the way to paddle. */
    private static final String PADDLE = "paddle";
    /** Member of the volume. */
    private static final String VOLUME = "volume";
    /** Member of the language. */
    private static final String LANGUAGE = "language";

    /** The storage, <code>null</code> without any. */
    private final SaveStore store;
    /** Where to tell what the storage refuses, <code>null</code> without storage. */
    private final Log log;
    /** The choices. */
    private SettingsChoices choices = SettingsChoices.DEFAULT;
    /** The choices as the storage has them. */
    private SettingsChoices saved = SettingsChoices.DEFAULT;

    /**
     * Create the settings by default, kept as long as the application runs.
     */
    public Settings()
    {
        this(null, null);
    }

    /**
     * Create the settings by default.
     * 
     * @param store The storage, <code>null</code> without any.
     * @param log Where to tell what the storage refuses.
     */
    private Settings(SaveStore store, Log log)
    {
        super();
        this.store = store;
        this.log = log;
    }

    /**
     * Read the settings of the last run. The game always starts: a file missing, as on the first run, damaged or newer
     * gives the settings by default, and so does a storage that cannot be opened.
     * 
     * @param storage Opens the storage of the game, with an {@link IllegalArgumentException} if it cannot.
     * @param log Where to tell what the storage refuses.
     * @return The settings.
     */
    public static Settings open(Supplier<? extends ResourceProvider> storage, Log log)
    {
        SaveStore opened = null;
        try
        {
            opened = new SaveStore(storage.get());
        }
        catch (final IllegalArgumentException exception)
        {
            log.log(LogLevel.WARNING, "No storage, the settings are not kept", exception);
        }
        final Settings settings = new Settings(opened, log);
        settings.load();
        return settings;
    }

    /**
     * Read the file.
     */
    private void load()
    {
        if (store != null)
        {
            try
            {
                choices = store.read(KEY, Settings::decode);
                saved = choices;
            }
            catch (final ResourceException exception)
            {
                // the first run has no file
                if (exception.getReason() != ResourceException.Reason.MISSING)
                {
                    warn("Settings not read, defaults used", exception);
                }
            }
            catch (final DefinitionException exception)
            {
                warn("Settings damaged, defaults used", exception);
            }
        }
    }

    /**
     * Write the settings if they changed since they were read or written. One that fails is told, and tried again the
     * next time.
     */
    public void save()
    {
        if (store != null && !choices.equals(saved))
        {
            try
            {
                store.write(KEY, encode(choices));
                saved = choices;
            }
            catch (final ResourceException exception)
            {
                warn("Settings not saved", exception);
            }
        }
    }

    /**
     * Get all the choices, to tell if one changed.
     * 
     * @return The choices.
     */
    public SettingsChoices getChoices()
    {
        return choices;
    }

    /**
     * Get the units.
     * 
     * @return The units the measures are shown in.
     */
    public Units getUnits()
    {
        return choices.units();
    }

    /**
     * Set the units.
     * 
     * @param units The units to show the measures in.
     */
    public void setUnits(Units units)
    {
        choices = choices.with(units);
    }

    /**
     * Get how a ride is seen.
     * 
     * @return The view.
     */
    public FrontOption getRideView()
    {
        return choices.rideView();
    }

    /**
     * Set how a ride is seen.
     * 
     * @param rideView The view.
     */
    public void setRideView(FrontOption rideView)
    {
        choices = choices.with(rideView);
    }

    /**
     * Get the difficulty of the next session.
     * 
     * @return The difficulty.
     */
    public Difficulty getDifficulty()
    {
        return choices.difficulty();
    }

    /**
     * Set the difficulty. A session already started keeps its own.
     * 
     * @param difficulty The difficulty of the next session.
     */
    public void setDifficulty(Difficulty difficulty)
    {
        choices = choices.with(difficulty);
    }

    /**
     * Get the help for the timed actions.
     * 
     * @return The help.
     */
    public TimingAid getTiming()
    {
        return choices.timing();
    }

    /**
     * Set the help for the timed actions.
     * 
     * @param timing The help.
     */
    public void setTiming(TimingAid timing)
    {
        choices = choices.with(timing);
    }

    /**
     * Get how the player paddles.
     * 
     * @return The way.
     */
    public PaddleOption getPaddle()
    {
        return choices.paddle();
    }

    /**
     * Set how the player paddles.
     * 
     * @param paddle The way.
     */
    public void setPaddle(PaddleOption paddle)
    {
        choices = choices.with(paddle);
    }

    /**
     * Get how loud the game is.
     * 
     * @return The volume.
     */
    public SoundVolume getVolume()
    {
        return choices.volume();
    }

    /**
     * Set how loud the game is.
     * 
     * @param volume The volume.
     */
    public void setVolume(SoundVolume volume)
    {
        choices = choices.with(volume);
    }

    /**
     * Get the language of the texts.
     * 
     * @return The language.
     */
    public Language getLanguage()
    {
        return choices.language();
    }

    /**
     * Set the language of the texts.
     * 
     * @param language The language.
     */
    public void setLanguage(Language language)
    {
        choices = choices.with(language);
    }

    /**
     * Tell what the storage refuses.
     * 
     * @param message The message.
     * @param exception The reason.
     */
    private void warn(String message, RuntimeException exception)
    {
        log.log(LogLevel.WARNING, message, exception);
    }

    /**
     * Write the choices as a file.
     * 
     * @param choices The choices.
     * @return The content of the file.
     */
    private static byte[] encode(SettingsChoices choices)
    {
        final Units units = choices.units();
        return new JsonWriter().beginObject()
                               .name(Configuration.FORMAT)
                               .value(FORMAT)
                               .name(Configuration.VERSION)
                               .value(VERSION)
                               .name(WIND)
                               .value(ScreenTexts.id(units.wind()))
                               .name(HEIGHT)
                               .value(ScreenTexts.id(units.height()))
                               .name(TEMPERATURE)
                               .value(ScreenTexts.id(units.temperature()))
                               .name(RIDE_VIEW)
                               .value(ScreenTexts.id(choices.rideView()))
                               .name(DIFFICULTY)
                               .value(ScreenTexts.id(choices.difficulty()))
                               .name(TIMING)
                               .value(ScreenTexts.id(choices.timing()))
                               .name(PADDLE)
                               .value(ScreenTexts.id(choices.paddle()))
                               .name(VOLUME)
                               .value(ScreenTexts.id(choices.volume()))
                               .name(LANGUAGE)
                               .value(ScreenTexts.id(choices.language()))
                               .endObject()
                               .toBytes();
    }

    /**
     * Read the choices of a file.
     * 
     * @param key The file.
     * @param data Its content.
     * @return The choices, those by default for what an older file does not have.
     * @throws DefinitionException If the content is not the one of a file of this version.
     */
    private static SettingsChoices decode(ResourceKey key, byte[] data)
    {
        final Configuration file = new Configuration(new JsonReader().read(data, key.path()).asObject());
        final int version = file.checkFormat(FORMAT, VERSION);
        final Units chosen = new Units(getChoice(file, WIND, WindUnit.values()),
                                       getChoice(file, HEIGHT, HeightUnit.values()),
                                       getChoice(file, TEMPERATURE, TemperatureUnit.values()));
        SettingsChoices read = SettingsChoices.DEFAULT.with(chosen);
        if (version >= RIDE_VIEW_VERSION)
        {
            read = read.with(getChoice(file, RIDE_VIEW, FrontOption.values()));
        }
        if (version >= DIFFICULTY_VERSION)
        {
            read = read.with(getChoice(file, DIFFICULTY, Difficulty.values()));
        }
        if (version >= AIDS_VERSION)
        {
            read = read.with(getChoice(file, TIMING, TimingAid.values()))
                       .with(getChoice(file, PADDLE, PaddleOption.values()))
                       .with(getChoice(file, VOLUME, SoundVolume.values()))
                       .with(getChoice(file, LANGUAGE, Language.values()));
        }
        file.checkAllRead();
        return read;
    }

    /**
     * Read a choice of a file.
     * 
     * @param <E> The type of the choice.
     * @param file The file.
     * @param name The member.
     * @param choices What can be chosen.
     * @return The choice.
     * @throws DefinitionException If the member is missing or is none of the choices.
     */
    public static <E extends Enum<E>> E getChoice(Configuration file, String name, E[] choices)
    {
        final String id = file.getString(name);
        for (final E choice : choices)
        {
            if (ScreenTexts.id(choice).equals(id))
            {
                return choice;
            }
        }
        throw file.createError(name, "Unknown choice: " + id);
    }
}
