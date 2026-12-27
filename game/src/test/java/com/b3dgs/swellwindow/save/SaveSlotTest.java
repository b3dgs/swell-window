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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerProgress;
import com.b3dgs.swellwindow.career.CareerState;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Utility;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.FinSetup;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.log.LogTuning;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;

/**
 * Test {@link SaveSlot}, {@link SaveFile} and the moments {@link Flow} saves the game at.
 */
final class SaveSlotTest
{
    /** What the slot told. */
    private final List<String> told = new ArrayList<>();
    /** Where it tells it. */
    private final Log log = new Log((level, message, error) -> told.add(message.toString()));
    /** The storage. */
    private final CountingStorage storage = new CountingStorage();

    /**
     * Open the slot of the storage, as an application that starts.
     * 
     * @return The slot.
     */
    private SaveSlot open()
    {
        return SaveSlot.open(new SaveStore(storage, SaveSlot.READ_LIMIT), log);
    }

    /**
     * Start the game over the storage.
     * 
     * @return The flow, on its menu.
     */
    private Flow start()
    {
        return new Flow(new Settings(), open());
    }

    /**
     * Read a file of the storage.
     * 
     * @param key The file.
     * @return Its content.
     */
    private byte[] read(ResourceKey key)
    {
        try (InputStream input = storage.open(key))
        {
            return input.readAllBytes();
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Write a file in the storage.
     * 
     * @param key The file.
     * @param content Its content.
     */
    private void write(ResourceKey key, byte[] content)
    {
        try (OutputStream output = storage.openWrite(key))
        {
            output.write(content);
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Get the beach of the current day of a game.
     * 
     * @param career The game.
     * @return The depth of its bars and its shoreline, each few meters.
     */
    private static List<Double> getBeach(Career career)
    {
        final Beach beach = new Sandbanks(career.getWeather(),
                                          career.getSeed(),
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(career.getDay());
        final List<Double> values = new ArrayList<>();
        for (int x = 0; x < beach.getLength(); x += 25)
        {
            values.add(Double.valueOf(beach.barDepth(x)));
            values.add(Double.valueOf(beach.waterline(x, 0.0)));
        }
        return values;
    }

    /**
     * Assert that a game made before the coast had spots starts its sessions in front of the town, with the banks it knew
     * there: no file tells a place.
     * 
     * @param career The game.
     */
    private static void assertInTown(Career career)
    {
        final Beach coast = new Sandbanks(career.getWeather(),
                                          career.getSeed(),
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(career.getDay());
        final Beach before = new Sandbanks(career.getWeather(),
                                           career.getSeed(),
                                           Spot.TOWN.getBanks(),
                                           Tuning.BEACH_FACE_SLOPE).at(career.getDay());
        assertEquals(Optional.of(Spot.TOWN), Spot.at(coast.getStart()));
        assertEquals(before.getBanks(),
                     coast.getBanks().subList(Spot.TOWN.getFirst(), Spot.TOWN.getFirst() + Spot.TOWN.getBanks()));
    }

    /**
     * Test the constructors of what only has functions.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(SaveFile.class);
        Utility.assertConstructorPrivate(SaveLog.class);
        Utility.assertConstructorPrivate(SaveGear.class);
        Utility.assertConstructorPrivate(LogTuning.class);
    }

    /**
     * Test that a whole game comes back from its file: each value of a career of a year with leave days, sessions and
     * other gear, what its calendar shows, its beach, and what it becomes after that.
     */
    @Test
    void testKept()
    {
        final Career career = new Career(-987_654_321_012_345L,
                                         40,
                                         Gear.of(List.of(Board.values()), List.of(Wetsuit.values()), 18.0));
        for (int week = 0; week < 6; week++)
        {
            while (career.leaveRefusal().isPresent())
            {
                career.nextDay();
            }
            career.takeLeave();
            LogScript.play(career, week, 9);
        }
        career.buy(GearPiece.of(FinSetup.TWIN, GearMaterial.PLASTIC));
        career.buy(new GearPiece(Board.EGG, GearMaterial.WOOD, GearColor.BLUE));
        career.leave(GearKind.LEASH);
        career.choose(Board.LONGBOARD);
        career.choose(Wetsuit.SUIT_3_2);
        final CareerState state = career.getState();
        assertEquals(1, state.sessions());
        assertEquals(6, state.leaves().size());
        assertEquals(54, state.log().entries().size());
        assertNotEquals(0.0, state.fatigue());
        assertNotEquals(0.0, state.timeOfDay());
        assertTrue(state.character().skills().getLevel() > Tuning.CAREER_LEVEL);
        assertTrue(state.character().skills().get(Skill.ENDURANCE) > Tuning.CAREER_ENDURANCE);

        open().write(career);
        final Career loaded = open().load().orElseThrow();
        assertNotSame(career, loaded);
        assertEquals(state, loaded.getState());
        assertEquals(career.calendar(), loaded.calendar());
        assertEquals(getBeach(career), getBeach(loaded));
        for (int day = 0; day < 30; day++)
        {
            career.nextDay();
            loaded.nextDay();
            assertEquals(career.availability(career.getDay()), loaded.availability(loaded.getDay()));
        }
        assertEquals(career.getState(), loaded.getState());
        assertEquals(List.of(), told);
    }

    /**
     * Test that the seed of a year drawn from the clock comes back whole, whatever it is.
     * 
     * @param seed The seed.
     */
    @ParameterizedTest
    @ValueSource(longs =
    {
        Long.MIN_VALUE, Long.MAX_VALUE, -7_237_068_731_785_219_054L
    })
    void testSeed(long seed)
    {
        open().write(new Career(seed));
        assertEquals(seed, open().load().orElseThrow().getSeed());
        assertEquals(List.of(), told);
    }

    /**
     * Test each moment of the save, once each: a new game, a leave day, a choice of gear, the end of a session and a
     * change of day; and that nothing else writes, a session on its way included.
     */
    @Test
    void testMoments()
    {
        final Flow flow = start();
        assertEquals(0, storage.writes);
        flow.ask(FlowMove.OPTIONS);
        flow.ask(FlowMove.MENU);
        assertEquals(0, storage.writes);
        flow.ask(FlowMove.NEW_GAME);
        assertEquals(1, storage.writes);
        for (final FlowMove move : List.of(FlowMove.CHARACTER, FlowMove.EQUIPMENT, FlowMove.LOG, FlowMove.CALENDAR))
        {
            flow.ask(move);
        }
        flow.save();
        assertEquals(1, storage.writes);
        final Career career = flow.getCareer().orElseThrow();
        career.choose(Wetsuit.SUIT_3_2);
        flow.save();
        assertEquals(2, storage.writes);
        flow.ask(FlowMove.GO_SURFING);
        flow.save();
        assertEquals(2, storage.writes);
        flow.endSession(new CareerCost(600.0, 0.5), LogScript.count(300.0));
        assertEquals(3, storage.writes);
        flow.ask(FlowMove.NEXT_DAY);
        assertEquals(4, storage.writes);
        while (career.leaveRefusal().isPresent())
        {
            flow.ask(FlowMove.NEXT_DAY);
        }
        final int writes = storage.writes;
        career.takeLeave();
        flow.save();
        assertEquals(writes + 1, storage.writes);
        flow.ask(FlowMove.MENU);
        flow.ask(FlowMove.QUICK_SESSION);
        flow.ask(FlowMove.QUICK_START);
        assertEquals(FlowScreen.SESSION, flow.getScreen());
        flow.endSession(new CareerCost(600.0, 0.5), LogScript.count(600.0));
        flow.ask(FlowMove.CONTINUE);
        assertEquals(writes + 1, storage.writes);
    }

    /**
     * Test a restart: the game continues on its calendar the same day, its session done and its row there; and a new
     * game replaces it only once confirmed.
     */
    @Test
    void testRestart()
    {
        final Flow flow = start();
        assertEquals(Optional.of(FlowRefusal.NO_SAVED_GAME), flow.refusal(FlowMove.CONTINUE));
        flow.ask(FlowMove.NEW_GAME);
        flow.ask(FlowMove.GO_SURFING);
        flow.endSession(new CareerCost(600.0, 0.5), LogScript.count(300.0));
        final CareerState state = flow.getCareer().orElseThrow().getState();

        final Flow next = start();
        assertEquals(FlowScreen.MENU, next.getScreen());
        assertEquals(Optional.empty(), next.ask(FlowMove.CONTINUE));
        assertEquals(FlowScreen.CALENDAR, next.getScreen());
        assertEquals(state, next.getCareer().orElseThrow().getState());
        assertEquals(Optional.of(FlowRefusal.SESSION_DONE), next.refusal(FlowMove.GO_SURFING));

        next.ask(FlowMove.MENU);
        next.ask(FlowMove.NEW_GAME);
        next.ask(FlowMove.MENU);
        assertEquals(state, start().getCareer().orElseThrow().getState());
        next.ask(FlowMove.NEW_GAME);
        next.ask(FlowMove.REPLACE_GAME);
        assertEquals(new Career(Tuning.CAREER_SEED).getState(), start().getCareer().orElseThrow().getState());
    }

    /**
     * Test that a session left on its way by the end of the application was never started.
     */
    @Test
    void testSessionLost()
    {
        final Flow flow = start();
        flow.ask(FlowMove.NEW_GAME);
        flow.ask(FlowMove.GO_SURFING);
        final Career next = start().getCareer().orElseThrow();
        assertFalse(next.isSessionDone());
        assertEquals(Optional.empty(), next.getSession());
        assertEquals(LogBook.EMPTY, next.getLog());
    }

    /**
     * Test that a game saved before the choice of a difficulty is read, its sessions being of the real one, and that
     * the next ones keep theirs.
     */
    @Test
    void testOlder()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        LogScript.surf(career, Slot.DAWN, LogScript.count(300.0));
        final String old = getOlder(career, 1).replace("\"difficulty\":\"real\",", "");
        assertFalse(old.contains("difficulty"));
        write(SaveSlot.KEY, old.getBytes(StandardCharsets.UTF_8));
        final Flow flow = start();
        assertEquals(List.of(), told);
        final Career read = flow.getCareer().orElseThrow();
        assertInTown(read);
        // nothing tells what the last session of an older game taught
        assertEquals(career.getCharacter(), read.getCharacter());
        assertEquals(career.getLog(), read.getLog());
        assertEquals(List.of(), read.getProgress().orElseThrow().getRisen());
        assertEquals(Difficulty.REAL, read.getLog().getLast().orElseThrow().difficulty());

        flow.ask(FlowMove.CONTINUE);
        read.nextDay();
        flow.ask(FlowMove.GO_SURFING);
        flow.endSession(new CareerCost(60.0, 0.1), LogScript.count(60.0));
        assertEquals(Difficulty.ARCADE, read.getLog().getLast().orElseThrow().difficulty());
        assertEquals(Difficulty.ARCADE,
                     start().getCareer().orElseThrow().getLog().getLast().orElseThrow().difficulty());
    }

    /**
     * Test the files that no game of this version wrote: there is no game, the reason is given, the file is kept aside
     * once, and a new game is saved.
     * 
     * @param from What is replaced in a good file.
     * @param to What replaces it.
     */
    @ParameterizedTest
    @CsvSource(quoteCharacter = '`', value =
    {
        "`\"version\":5`, `\"version\":6`", "`\"grudges\":[]`, `\"grudge\":[]`", "`game.career`, `game.settings`", "`{`, `[`", "`}`, ``",
        "`:" + Tuning.CAREER_START_DAY + ",`, `:-1,`",
        "`:" + Tuning.CAREER_START_DAY + ",`, `:2000000000,`",
        "`\"funboard\"`, `\"plank\"`", "`\"state\":1`, `\"state\":2`", "`\"chosen\":[1,`, `\"chosen\":[`",
        "`\"chosen\":[1,`, `\"chosen\":[99,`", "`\"fiberglass\"`, `\"carbon-paper\"`", "`\"leash\"`, `\"rope\"`",
        "`\"dawn\"`, `\"noon\"`", "`\"real\"`, `\"hard\"`", "`\"energy\":0.5`, `\"energy\":5`", "`\"log\"`, `\"rows\"`",
        "`\"sessions\":1`, `\"sessions\":0`", "`\"timeOfDay\":`, `\"timeOfDay\":9`",
        "`\"day\":" + Tuning.CAREER_START_DAY + ",\"slot\"`, `\"day\":0,\"slot\"`"
    })
    void testDamaged(String from, String to)
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        LogScript.surf(career, Slot.DAWN, LogScript.count(300.0));
        final String good = new String(SaveFile.encode(career.getState()),
                                       StandardCharsets.UTF_8).replaceAll("\\s+", "");
        final byte[] bad = good.replace(from, to == null ? "" : to).getBytes(StandardCharsets.UTF_8);
        assertNotEquals(good, new String(bad, StandardCharsets.UTF_8));
        write(SaveSlot.KEY, bad);

        final Flow flow = start();
        assertEquals(Optional.of(FlowRefusal.UNREAD_GAME), flow.refusal(FlowMove.CONTINUE));
        assertEquals(Optional.empty(), flow.getCareer());
        assertEquals(1, told.size());
        assertArrayEquals(bad, read(SaveSlot.UNREAD_KEY));
        start();
        assertFalse(storage.has(new ResourceKey(SaveSlot.UNREAD_KEY.path() + SaveStore.BACKUP_SUFFIX)));

        assertEquals(Optional.empty(), flow.ask(FlowMove.NEW_GAME));
        assertEquals(FlowScreen.CALENDAR, flow.getScreen());
        assertTrue(start().getCareer().isPresent());
        assertArrayEquals(bad, read(SaveSlot.UNREAD_KEY));
    }

    /**
     * Test that the file written before takes the place of a damaged one, which is kept aside too.
     */
    @Test
    void testBackup()
    {
        final Flow flow = start();
        flow.ask(FlowMove.NEW_GAME);
        final CareerState first = flow.getCareer().orElseThrow().getState();
        flow.ask(FlowMove.NEXT_DAY);
        write(SaveSlot.KEY, new byte[] {'{'});
        assertEquals(first, start().getCareer().orElseThrow().getState());
        assertArrayEquals(new byte[] {'{'}, read(SaveSlot.UNREAD_KEY));
    }

    /**
     * Test that a storage that cannot be opened, or that refuses to read and to write, never stops the game, and that a
     * write refused is tried again.
     * 
     * @param folder A folder.
     * @throws IOException If the file that takes the place of the storage cannot be written.
     */
    @Test
    void testRefused(@TempDir Path folder) throws IOException
    {
        final Path file = Files.createFile(folder.resolve("not-a-folder"));
        final SaveStore off = SaveStore.openOrOff(file.toFile(), log, SaveSlot.READ_LIMIT);
        assertTrue(off.isOff());
        final Flow memory = new Flow(new Settings(), SaveSlot.open(off, log));
        memory.ask(FlowMove.NEW_GAME);
        memory.ask(FlowMove.MENU);
        assertEquals(Optional.empty(), memory.refusal(FlowMove.CONTINUE));
        assertEquals(1, told.size());

        storage.closed = true;
        final Flow flow = start();
        assertEquals(Optional.of(FlowRefusal.UNREAD_GAME), flow.refusal(FlowMove.CONTINUE));
        assertEquals(2, told.size());
        flow.ask(FlowMove.NEW_GAME);
        assertEquals(FlowScreen.CONFIRM, flow.getScreen());
        assertEquals(2, told.size());
        flow.ask(FlowMove.REPLACE_GAME);
        assertEquals(3, told.size());
        storage.closed = false;
        assertFalse(storage.has(SaveSlot.KEY));
        flow.ask(FlowMove.LOG);
        assertTrue(storage.has(SaveSlot.KEY));
    }

    /**
     * Test that the file of a long game is read, over the limit a storage has by default.
     */
    @Test
    void testLong()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final String spaces = " ".repeat(SaveStore.DEFAULT_READ_LIMIT);
        final String file = new String(SaveFile.encode(career.getState()), StandardCharsets.UTF_8) + spaces;
        write(SaveSlot.KEY, file.getBytes(StandardCharsets.UTF_8));
        assertEquals(career.getState(), start().getCareer().orElseThrow().getState());
        assertEquals(List.of(), told);
    }

    /**
     * Test that a saved game that is there but cannot be read now is replaced by a new one only once confirmed: its file
     * may be whole.
     */
    @Test
    void testUnreadKept()
    {
        final Flow flow = start();
        flow.ask(FlowMove.NEW_GAME);
        flow.ask(FlowMove.NEXT_DAY);
        final CareerState state = flow.getCareer().orElseThrow().getState();

        storage.closed = true;
        final Flow next = start();
        assertEquals(Optional.of(FlowRefusal.UNREAD_GAME), next.refusal(FlowMove.CONTINUE));
        storage.closed = false;
        next.ask(FlowMove.NEW_GAME);
        assertEquals(FlowScreen.CONFIRM, next.getScreen());
        next.ask(FlowMove.MENU);
        assertEquals(FlowScreen.MENU, next.getScreen());
        assertEquals(Optional.empty(), next.getCareer());
        assertEquals(state, start().getCareer().orElseThrow().getState());

        next.ask(FlowMove.NEW_GAME);
        next.ask(FlowMove.REPLACE_GAME);
        assertEquals(FlowScreen.CALENDAR, next.getScreen());
        assertNotEquals(state, start().getCareer().orElseThrow().getState());
        next.ask(FlowMove.MENU);
        next.ask(FlowMove.NEW_GAME);
        assertEquals(FlowScreen.CONFIRM, next.getScreen());
    }

    /**
     * Test that a damaged saved game that could not be kept aside is replaced by a new one only once confirmed.
     */
    @Test
    void testDamagedNotKept()
    {
        write(SaveSlot.KEY, new byte[] {'{'});
        storage.full = true;
        final Flow flow = start();
        assertEquals(Optional.of(FlowRefusal.UNREAD_GAME), flow.refusal(FlowMove.CONTINUE));
        assertFalse(storage.has(SaveSlot.UNREAD_KEY));
        flow.ask(FlowMove.NEW_GAME);
        assertEquals(FlowScreen.CONFIRM, flow.getScreen());
        assertArrayEquals(new byte[] {'{'}, read(SaveSlot.KEY));
    }

    /**
     * Test that the slot tells nothing below the level of the log.
     */
    @Test
    void testLogLevel()
    {
        log.setLevel(LogLevel.ERROR);
        storage.closed = true;
        final Flow flow = start();
        flow.ask(FlowMove.NEW_GAME);
        assertEquals(List.of(), told);
    }

    /**
     * Test that what is bought in the surf shop is written at once and still owned after a restart, the money gone.
     */
    @Test
    void testBought()
    {
        final Flow flow = start();
        flow.ask(FlowMove.NEW_GAME);
        flow.ask(FlowMove.SHOP);
        final Career career = flow.getCareer().orElseThrow();
        final int writes = storage.writes;
        career.buy(GearPiece.of(Board.SOFT_TOP));
        career.buy(GearPiece.of(Wetsuit.SUIT_2_2));
        flow.save();
        assertEquals(writes + 1, storage.writes);

        final Career read = start().getCareer().orElseThrow();
        assertEquals(career.getState(), read.getState());
        assertTrue(read.getGear().find(Board.SOFT_TOP).isPresent());
        assertTrue(read.getGear().find(Wetsuit.SUIT_2_2).isPresent());
        assertEquals(Board.SOFT_TOP, read.getGear().getSet().getBoard().orElseThrow());
        assertEquals(Tuning.CAREER_MONEY - Board.SOFT_TOP.getPrice() - Wetsuit.SUIT_2_2.getPrice(),
                     read.getCharacter().money());
        assertEquals(List.of(), told);
    }

    /**
     * Write a game as a version before the state of the pieces did: the names of the boards and of the suits.
     * 
     * @param career The game, with its boards and its suits as they are in a new game.
     * @param version The version, 1 or 2.
     * @return The content of the file.
     */
    private static String getOlder(Career career, int version)
    {
        final Gear gear = career.getGear();
        final GearSet set = gear.getSet();
        final String names = "\"boards\":"
                             + getNames(gear, GearKind.BOARD)
                             + ",\"suits\":"
                             + getNames(gear, GearKind.SUIT)
                             + ",\"board\":\""
                             + ScreenTexts.modelId(set.getBoard().orElseThrow())
                             + "\",\"suit\":\""
                             + ScreenTexts.modelId(set.getSuit().orElseThrow())
                             + "\"";
        final String written = new String(SaveFile.encode(career.getState()),
                                          StandardCharsets.UTF_8).replaceAll("\\s+", "");
        final String old = toLevel(written, career.getCharacter().skills()).replaceFirst("\"gear\":\\[[^\\]]*\\],\"chosen\":\\[[^\\]]*\\]", names)
                                  .replace("\"version\":5", "\"version\":" + version);
        assertNotEquals(written, old);
        assertFalse(old.contains("chosen"));
        return old;
    }

    /**
     * Write the skills of a game as a version before the skills by field did: a technical level and an endurance. It
     * had no grudges either.
     * 
     * @param written The content of the file, without any space.
     * @param skills The skills of the game.
     * @return The content of the older file, but for its version.
     */
    private static String toLevel(String written, Skills skills)
    {
        return written.replaceFirst("\"skillsBefore\":\\{[^}]*\\},", "")
                      .replaceFirst(",\"grudges\":\\[\\]", "")
                      .replaceFirst("\"skills\":\\{[^}]*\\}",
                                    "\"level\":"
                                                                    + skills.getLevel()
                                                                    + ",\"endurance\":"
                                                                    + skills.get(Skill.ENDURANCE));
    }

    /**
     * Test that a game of the version before the skills by field is read with skills worked out from what it holds: its
     * level is the one of the wave and of the manoeuvres it had opened, so that none is closed again; its endurance
     * stays; its log gives the paddling, the dive and the breath.
     */
    @Test
    void testOlderSkills()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        LogScript.play(career, 5L, 20);
        final Skills skills = Skills.INITIAL.with(Skill.ENDURANCE, 0.55);
        final String written = new String(SaveFile.encode(career.getState()),
                                          StandardCharsets.UTF_8).replaceAll("\\s+", "");
        final String old = toLevel(written, skills).replace("\"level\":0.1", "\"level\":0.3")
                                                   .replace("\"version\":5", "\"version\":3");
        assertFalse(old.contains("skill"));
        write(SaveSlot.KEY, old.getBytes(StandardCharsets.UTF_8));
        final Career read = start().getCareer().orElseThrow();
        assertEquals(List.of(), told);
        final Skills found = read.getCharacter().skills();
        assertEquals(0.3, found.getLevel());
        assertEquals(Optional.of(Manoeuvre.AERIAL), CareerProgress.getNext(found));
        assertEquals(0.3, found.get(Skill.TAKE_OFF));
        assertEquals(0.3, found.get(Skill.TUBE));
        assertEquals(Skill.AERIAL.getStart(), found.get(Skill.AERIAL));
        assertEquals(0.55, found.get(Skill.ENDURANCE));
        assertEquals(career.getCharacter().skills().get(Skill.PADDLING), found.get(Skill.PADDLING), 0.01);
        assertTrue(found.get(Skill.DUCK_DIVE) > Skill.DUCK_DIVE.getStart());
        assertTrue(found.get(Skill.BREATH) > Skill.BREATH.getStart());
        assertEquals(career.getCharacter().money(), read.getCharacter().money());
        assertEquals(career.getLog(), read.getLog());

        // written again, it is of this version
        read.nextDay();
        open().write(read);
        assertEquals(read.getState(), start().getCareer().orElseThrow().getState());
    }

    /**
     * Test that what the other surfers hold against the player is kept with the game, and that a game of the version
     * before them is read without any.
     */
    @Test
    void testGrudges()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final String none = new String(SaveFile.encode(career.getState()),
                                       StandardCharsets.UTF_8).replaceAll("\\s+", "");
        final Map<Integer, Double> held = Map.of(Integer.valueOf(3), Double.valueOf(0.5), Integer.valueOf(17), 1.0);
        career.remember(new Grudges(held));
        open().write(career);
        final Career read = start().getCareer().orElseThrow();
        assertEquals(new Grudges(held), read.getGrudges());
        assertEquals(career.getState(), read.getState());

        final String old = none.replace("\"version\":5", "\"version\":4").replaceFirst(",\"grudges\":\\[\\]", "");
        assertFalse(old.contains("grudge"));
        write(SaveSlot.KEY, old.getBytes(StandardCharsets.UTF_8));
        assertEquals(Grudges.NONE, start().getCareer().orElseThrow().getGrudges());
        assertEquals(List.of(), told);
    }

    /**
     * Get the names of the pieces of a kind, as an array of the file.
     * 
     * @param gear The equipment.
     * @param kind The kind.
     * @return The array.
     */
    private static String getNames(Gear gear, GearKind kind)
    {
        return gear.getItems(kind)
                   .stream()
                   .map(item -> "\"" + ScreenTexts.modelId(item.getModel()) + "\"")
                   .collect(Collectors.joining(",", "[", "]"));
    }

    /**
     * Test that a game of the versions before the shop, which gave the four suits, is read with all of them as
     * new, the ones it had chosen, and the fins, the leash and the wax of a new game.
     * 
     * @param version The version of its file.
     */
    @ParameterizedTest
    @ValueSource(ints =
    {
        1, 2
    })
    void testOlderGear(int version)
    {
        final double water = new Career(Tuning.CAREER_SEED).getWater();
        final Gear all = Gear.of(List.of(Board.FISH, Board.FUNBOARD), List.of(Wetsuit.values()), water);
        final Career career = new Career(Tuning.CAREER_SEED, Tuning.CAREER_START_DAY, all);
        career.choose(Board.FUNBOARD);
        career.choose(Wetsuit.SUIT_5_4);
        write(SaveSlot.KEY, getOlder(career, version).getBytes(StandardCharsets.UTF_8));
        final Career read = start().getCareer().orElseThrow();
        assertEquals(List.of(), told);
        assertEquals(career.getState(), read.getState());
        assertEquals(Optional.of(Board.FUNBOARD), read.getGear().getSet().getBoard());
        assertEquals(Optional.of(Wetsuit.SUIT_5_4), read.getGear().getSet().getSuit());
        assertTrue(read.getGear().items().stream().allMatch(item -> item.state() == 1.0));
        assertEquals(Optional.empty(), read.buy(GearPiece.of(Board.SOFT_TOP)));
    }
}
