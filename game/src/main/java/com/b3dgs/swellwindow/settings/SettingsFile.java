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
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.JsonWriter;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.SaveCodec;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.TimingAid;

/**
 * The file of the settings: how the choices are written and read. A file of an older version gives the default for what
 * it does not have.
 */
final class SettingsFile implements SaveCodec<SettingsChoices>
{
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

    /**
     * Create the format.
     */
    SettingsFile()
    {
        super();
    }

    @Override
    public byte[] encode(SettingsChoices choices)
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

    @Override
    public SettingsChoices decode(ResourceKey key, byte[] data)
    {
        final Configuration file = new Configuration(new JsonReader().read(data, key.path()).asObject());
        final int version = file.checkFormat(FORMAT, VERSION);
        final Units chosen = new Units(Settings.getChoice(file, WIND, WindUnit.values()),
                                       Settings.getChoice(file, HEIGHT, HeightUnit.values()),
                                       Settings.getChoice(file, TEMPERATURE, TemperatureUnit.values()));
        SettingsChoices read = SettingsChoices.DEFAULT.with(chosen);
        if (version >= RIDE_VIEW_VERSION)
        {
            read = read.with(Settings.getChoice(file, RIDE_VIEW, FrontOption.values()));
        }
        if (version >= DIFFICULTY_VERSION)
        {
            read = read.with(Settings.getChoice(file, DIFFICULTY, Difficulty.values()));
        }
        if (version >= AIDS_VERSION)
        {
            read = read.with(Settings.getChoice(file, TIMING, TimingAid.values()))
                       .with(Settings.getChoice(file, PADDLE, PaddleOption.values()))
                       .with(Settings.getChoice(file, VOLUME, SoundVolume.values()))
                       .with(Settings.getChoice(file, LANGUAGE, Language.values()));
        }
        file.checkAllRead();
        return read;
    }
}
