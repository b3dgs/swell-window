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

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.DefinitionException;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.composition.SavedDocument;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.ResourceKey;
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

    /** The choices and their file. */
    private final SavedDocument<SettingsChoices> document;

    /**
     * Create the settings by default, kept as long as the application runs.
     */
    public Settings()
    {
        this(new SaveStore(new MemoryProvider()), new Log((level, message, error) ->
        {
            // Without storage there is nothing to tell.
        }));
    }

    /**
     * Create the settings, read from their file.
     * 
     * @param store The storage of the game.
     * @param log Where to tell what the storage refuses.
     */
    private Settings(SaveStore store, Log log)
    {
        super();
        document = new SavedDocument<>(store, KEY, new SettingsFile(), SettingsChoices.DEFAULT, log);
    }

    /**
     * Read the settings of the last run. The game always starts: a file missing, as on the first run, damaged or newer
     * gives the settings by default, and so does a storage that is off.
     * 
     * @param store The storage of the game.
     * @param log Where to tell what the storage refuses.
     * @return The settings.
     */
    public static Settings open(SaveStore store, Log log)
    {
        return new Settings(store, log);
    }

    /**
     * Write the settings if they changed since they were read or written. One that fails is told, and tried again the
     * next time.
     */
    public void save()
    {
        document.save();
    }

    /**
     * Get all the choices, to tell if one changed.
     * 
     * @return The choices.
     */
    public SettingsChoices getChoices()
    {
        return document.get();
    }

    /**
     * Get the units.
     * 
     * @return The units the measures are shown in.
     */
    public Units getUnits()
    {
        return getChoices().units();
    }

    /**
     * Set the units.
     * 
     * @param units The units to show the measures in.
     */
    public void setUnits(Units units)
    {
        document.set(getChoices().with(units));
    }

    /**
     * Get how a ride is seen.
     * 
     * @return The view.
     */
    public FrontOption getRideView()
    {
        return getChoices().rideView();
    }

    /**
     * Set how a ride is seen.
     * 
     * @param rideView The view.
     */
    public void setRideView(FrontOption rideView)
    {
        document.set(getChoices().with(rideView));
    }

    /**
     * Get the difficulty of the next session.
     * 
     * @return The difficulty.
     */
    public Difficulty getDifficulty()
    {
        return getChoices().difficulty();
    }

    /**
     * Set the difficulty. A session already started keeps its own.
     * 
     * @param difficulty The difficulty of the next session.
     */
    public void setDifficulty(Difficulty difficulty)
    {
        document.set(getChoices().with(difficulty));
    }

    /**
     * Get the help for the timed actions.
     * 
     * @return The help.
     */
    public TimingAid getTiming()
    {
        return getChoices().timing();
    }

    /**
     * Set the help for the timed actions.
     * 
     * @param timing The help.
     */
    public void setTiming(TimingAid timing)
    {
        document.set(getChoices().with(timing));
    }

    /**
     * Get how the player paddles.
     * 
     * @return The way.
     */
    public PaddleOption getPaddle()
    {
        return getChoices().paddle();
    }

    /**
     * Set how the player paddles.
     * 
     * @param paddle The way.
     */
    public void setPaddle(PaddleOption paddle)
    {
        document.set(getChoices().with(paddle));
    }

    /**
     * Get how loud the game is.
     * 
     * @return The volume.
     */
    public SoundVolume getVolume()
    {
        return getChoices().volume();
    }

    /**
     * Set how loud the game is.
     * 
     * @param volume The volume.
     */
    public void setVolume(SoundVolume volume)
    {
        document.set(getChoices().with(volume));
    }

    /**
     * Get the language of the texts.
     * 
     * @return The language.
     */
    public Language getLanguage()
    {
        return getChoices().language();
    }

    /**
     * Set the language of the texts.
     * 
     * @param language The language.
     */
    public void setLanguage(Language language)
    {
        document.set(getChoices().with(language));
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
