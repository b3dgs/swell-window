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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;

/**
 * Test that {@link Game} keeps the settings from a run to the next, over one storage.
 */
final class GameSettingsTest
{
    /** Lines of the options before the one of the wind. */
    private static final int WIND = 6;
    /** The storage, the same for all the runs of a test. */
    private final MemoryProvider storage = new MemoryProvider();

    /**
     * Start the game and go to its options.
     * 
     * @return The game.
     */
    private GameRobot start()
    {
        final GameRobot robot = new GameRobot(storage);
        robot.start();
        open(robot);
        return robot;
    }

    /**
     * Go from the menu to the line of the wind in the options, under those that are no unit.
     * 
     * @param robot The game.
     */
    private static void open(GameRobot robot)
    {
        robot.press(Key.DOWN, Key.DOWN, Key.ENTER);
        for (int line = 0; line < WIND; line++)
        {
            robot.press(Key.DOWN);
        }
    }

    /**
     * Read the units of the storage, as the next run does.
     * 
     * @return The units.
     */
    private Units read()
    {
        return Settings.open(new SaveStore(storage), new Log()).getUnits();
    }

    /**
     * Test that a choice is there in the next run, and that nothing is written before the first one.
     */
    @Test
    void testKept()
    {
        try (GameRobot robot = start())
        {
            robot.press(Key.ESCAPE);
            open(robot);
            assertEquals(List.of(), storage.list(""));
            robot.press(Key.RIGHT, Key.ESCAPE);
        }
        assertEquals(Units.DEFAULT.with(WindUnit.KILOMETERS), read());
        try (GameRobot robot = start())
        {
            robot.press(Key.RIGHT, Key.ESCAPE);
        }
        assertEquals(Units.DEFAULT.with(WindUnit.BEAUFORT), read());
    }

    /**
     * Test that a choice is kept as soon as it is made: the system may end the application on the options without
     * telling it.
     */
    @Test
    void testEnded()
    {
        try (GameRobot robot = start())
        {
            robot.press(Key.DOWN, Key.RIGHT);
            assertEquals(Units.DEFAULT.with(HeightUnit.FEET), read());
            robot.press(Key.DOWN, Key.LEFT);
            assertEquals(Units.DEFAULT.with(HeightUnit.FEET).with(TemperatureUnit.FAHRENHEIT), read());
        }
    }
}
