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
package com.b3dgs.swellwindow.editor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.b3dgs.lionengine.editor.EditorLauncher;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link Editor} on the data of the game.
 */
final class EditorTest
{
    /** The data folder of the game. */
    private static final Path DATA = Path.of("..", "game", "src", "main", "resources");
    /** The folder of the playtest scripts. */
    private static final Path PLAYTESTS = DATA.resolve(Game.RESOURCES).resolve("playtests");
    /** The playtest script of the initial scene. */
    private static final Path SCRIPT = PLAYTESTS.resolve("first-scene.json");

    /**
     * Run a command of the editor of the game.
     * 
     * @param args The command and its arguments.
     * @return The exit code, then the standard output and error.
     */
    private static String[] launch(String... args)
    {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final int code;
        try (PrintStream stream = new PrintStream(out, true, StandardCharsets.UTF_8))
        {
            code = EditorLauncher.launch(args, stream, stream, new Editor());
        }
        return new String[]
        {
            String.valueOf(code), out.toString(StandardCharsets.UTF_8)
        };
    }

    /**
     * Run the agent server of the editor of the game on its data, as the root {@code .mcp.json} starts it.
     *
     * @param requests The JSON-RPC messages, one per line.
     * @return The exit code, then the standard output (the answers), then the standard error (the log).
     */
    private static String[] serve(String requests)
    {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final ByteArrayOutputStream err = new ByteArrayOutputStream();
        final int code;
        try (PrintStream outStream = new PrintStream(out, true, StandardCharsets.UTF_8);
             PrintStream errStream = new PrintStream(err, true, StandardCharsets.UTF_8))
        {
            code = EditorLauncher.launch(new String[]
            {
                "serve", DATA.toString()
            },
                                         new ByteArrayInputStream(requests.getBytes(StandardCharsets.UTF_8)),
                                         outStream,
                                         errStream,
                                         new Editor());
        }
        return new String[]
        {
            String.valueOf(code), out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8)
        };
    }

    /**
     * Test that the agent server answers on the data of the game: its initialization, its tools with the playtest
     * ones of the hook, and the check of every data file.
     */
    @Test
    void testServe()
    {
        final String[] result = serve("""
            {"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18"}}
            {"jsonrpc":"2.0","method":"notifications/initialized"}
            {"jsonrpc":"2.0","id":2,"method":"tools/list"}
            {"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"validate","arguments":{}}}
            """);

        assertEquals("0", result[0], result[2]);
        final String[] answers = result[1].strip().split("\n");
        assertEquals(3, answers.length, result[1]);
        assertTrue(answers[0].contains("lionengine-editor"), answers[0]);
        assertTrue(answers[1].contains("playtest_probes"), answers[1]);
        assertTrue(answers[2].contains("\"id\":3"), answers[2]);
        assertFalse(answers[2].contains("\"isError\":true"), answers[2]);
    }

    /**
     * Test that every data file of the game is valid.
     */
    @Test
    void testValidate()
    {
        final String[] result = launch("validate", DATA.toString());

        assertEquals("0", result[0], result[1]);
        assertTrue(result[1].contains(" 0 with errors"), result[1]);
    }

    /**
     * Test the playtest script of the initial scene, without input, through the hook of the game, which gives the editor
     * the update rate of the game.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytest(@TempDir Path folder) throws IOException
    {
        assertPasses(SCRIPT, folder);
    }

    /**
     * Test the playtest script of the walk: along the sand, in the sea until paddling, then back to the sand.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestWalk(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("beach-walk.json"), folder);
    }

    /**
     * Test the playtest script of the paddle-out: a broken wave passed by a press at the right time, then a sprint to
     * the outer limit.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestPaddle(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("paddle-out.json"), folder);
    }

    /**
     * Test the playtest script of the ride: the wait beside the peak, the take-off at the right time, a ride of a wave
     * with its manoeuvres, then the foam that carries the player inside.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestRide(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("ride.json"), folder);
    }

    /**
     * Test the playtest script of the same ride seen from the front, switched in it: the ride is the same.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestRideFront(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("ride-front.json"), folder);
    }

    /**
     * Test the playtest script of the foam: a wave already broken taken as a beginner does, straight to the sand with
     * a move to both sides, from above then from the front.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestFoam(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("foam-ride.json"), folder);
    }

    /**
     * Test the playtest script of the swell: a longboard chosen for a quick session, taken far beyond the break on a
     * swell that does not break, seen from the front, without any manoeuvre nor foam, until the ride ends by itself.
     * 
     * @param folder The folder of the reports.
     * @throws IOException If the script cannot be read.
     */
    @Test
    void testPlaytestSwell(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("swell-ride.json"), folder);
    }

    /**
     * Test the playtest script of the whole game: from the menu to the calendar, a session, then the next day.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestMenu(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("menu-to-session.json"), folder);
    }

    /**
     * Test the playtest script of the way out by the dune: a session left on foot, then its sum-up.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestDune(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("leave-by-dune.json"), folder);
    }

    /**
     * Test the playtest script of the log and of the save: a session played gives a row, and the game left then started
     * again goes on with it the next day.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestSave(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("log-and-save.json"), folder);
    }

    /**
     * Test the playtest script of the options: the units changed, and still there in the calendar.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestOptions(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("options-units.json"), folder);
    }

    /**
     * Test the playtest script of the quick session: its sky set, still there once back from the menu, and played.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestQuick(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("quick-session.json"), folder);
    }

    /**
     * Test the playtest script of the surf shop: a board chosen then bought, still there once back from the menu.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestShop(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("surf-shop.json"), folder);
    }

    /**
     * Test the playtest script of the equipment: a leash left then taken again, a cover bought, left and taken in the
     * inventory, then a session with all of it.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestEquipment(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("equipment.json"), folder);
    }

    /**
     * Test the playtest script of the skies: the fog of the first dawn of a new game, then the rain of a free day
     * later.
     * 
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    @Test
    void testPlaytestSkies(@TempDir Path folder) throws IOException
    {
        assertPasses(PLAYTESTS.resolve("skies.json"), folder);
    }

    /**
     * Test that a script can leave the game from its menu, which ends the run.
     * 
     * @param folder The folder of the script and of the report.
     * @throws IOException If the script cannot be written.
     */
    @Test
    void testPlaytestLeave(@TempDir Path folder) throws IOException
    {
        final Path script = folder.resolve("leave.json");
        Files.writeString(script, """
            {
              "format": "lionengine.playtest",
              "version": 1,
              "level": "menu",
              "steps": 60,
              "input": [{"step": 10, "action": "quit", "tap": true}],
              "expect": [
                {"probe": "ended", "equals": false, "at": 9},
                {"probe": "ended", "equals": true, "by": 11}
              ]
            }
            """);

        final String[] result = launch("playtest", script.toString(), folder.toString());

        assertEquals("0", result[0], result[1]);
    }

    /**
     * Assert that a playtest script passes, at the update rate of the game.
     * 
     * @param script The script.
     * @param folder The folder of the report.
     * @throws IOException If the report cannot be read.
     */
    private static void assertPasses(Path script, Path folder) throws IOException
    {
        final Path report = folder.resolve("report.json");

        final String[] result = launch("playtest", script.toString(), "--report", report.toString(), DATA.toString());

        assertEquals("0", result[0], result[1]);
        final String content = Files.readString(report);
        assertTrue(content.contains("\"result\": \"passed\""), content);
        assertTrue(content.contains("\"rate\": " + Game.RATE), content);
    }

    /**
     * Test that the hook refuses a level other than the initial scene.
     * 
     * @param folder The folder of the changed script.
     * @throws IOException If the script cannot be copied.
     */
    @Test
    void testPlaytestRefusesOtherLevel(@TempDir Path folder) throws IOException
    {
        final Path script = folder.resolve("other.json");
        Files.writeString(script,
                          Files.readString(SCRIPT).replace("\"" + FirstScenePlaytest.LEVEL + "\"", "\"other\""));

        final String[] result = launch("playtest", script.toString(), folder.toString());

        assertEquals("2", result[0], result[1]);
        assertTrue(result[1].contains(FirstScenePlaytest.LEVEL), result[1]);
    }
}
