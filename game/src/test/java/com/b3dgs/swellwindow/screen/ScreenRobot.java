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
package com.b3dgs.swellwindow.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Plays the {@link Screens} without a window, with the keys and the pointer of a player, and reads what they show.
 */
public final class ScreenRobot implements AutoCloseable
{
    /** Duration of a step, in seconds. */
    static final double STEP = 1.0 / Game.RATE;
    /** Layer of the texts of the screens. */
    private static final int TEXT_LAYER = 8;

    /** The renderer. */
    final RecordingBackend backend = new RecordingBackend();
    /** The input of the player. */
    public final InputState input;
    /** The flow. */
    public final Flow flow;
    /** The screens. */
    public final Screens screens;
    /** The frame. */
    private final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);

    /**
     * Create the screens, on the menu.
     * 
     * @param language The language.
     */
    public ScreenRobot(String language)
    {
        this(language, new SaveSlot());
    }

    /**
     * Create the screens, on the menu, with a saved game.
     * 
     * @param language The language.
     * @param saves Where the game is saved.
     */
    ScreenRobot(String language, SaveSlot saves)
    {
        super();
        flow = new Flow(new Settings(), saves);
        final Resources resources = Game.createResources();
        input = Controls.create(resources);
        screens = new Screens(resources, backend.getTextureStore(), Strings.load(resources, language), input, flow);
    }

    /**
     * Run a step.
     */
    public void step()
    {
        input.advance();
        screens.update(STEP);
    }

    /**
     * Press and release keys, one after the other.
     * 
     * @param keys The keys.
     */
    public void press(int... keys)
    {
        for (final int key : keys)
        {
            input.press(key);
            step();
            input.release(key);
            step();
        }
    }

    /**
     * Skip the clock of the day that passes with a press.
     */
    public void skipClock()
    {
        assertTrue(screens.getClock().isPresent(), "no clock");
        press(Key.SPACE);
        assertFalse(screens.getClock().isPresent(), "the clock goes on");
    }

    /**
     * Press a key several times.
     * 
     * @param key The key.
     * @param times The number of times.
     */
    void repeat(int key, int times)
    {
        for (int time = 0; time < times; time++)
        {
            press(key);
        }
    }

    /**
     * Start a new game from the menu.
     */
    public void newGame()
    {
        click("new-game");
        assertEquals(FlowScreen.CALENDAR, flow.getScreen());
    }

    /**
     * Let days pass until the character can or cannot do something.
     * 
     * @param availability The availability to reach.
     */
    void reach(Availability availability)
    {
        final Career career = flow.getCareer().orElseThrow();
        while (career.availability(career.getDay()) != availability)
        {
            click("next-day");
        }
    }

    /**
     * Put the pointer in the middle of a widget.
     * 
     * @param id The identifier of the widget.
     */
    public void point(String id)
    {
        final ScreenArea area = screens.getView().getPage().getArea(id).orElseThrow();
        input.setPointer(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0, true);
    }

    /**
     * Press and release a widget with a finger. The clock of the day that passes, if it comes, is skipped.
     * 
     * @param id The identifier of the widget.
     */
    public void click(String id)
    {
        point(id);
        input.press(PointerButton.LEFT);
        step();
        input.release(PointerButton.LEFT);
        step();
        if (screens.getClock().isPresent())
        {
            skipClock();
        }
    }

    /**
     * Get the widget that has the focus.
     * 
     * @return Its identifier.
     */
    public String getFocus()
    {
        return screens.getView().getPage().getFocus().orElseThrow();
    }

    /**
     * Get the texts shown.
     * 
     * @return The texts.
     */
    List<String> getTexts()
    {
        return screens.getView().getCanvas().getTexts();
    }

    /**
     * Draw a frame.
     * 
     * @return Its commands.
     */
    List<RecordedCommand> draw()
    {
        frame.clear();
        screens.render(frame);
        backend.present(frame);
        return backend.getLastFrame();
    }

    /**
     * Get what a frame shows, to compare it with another.
     * 
     * @return A line for each command.
     */
    List<String> describe()
    {
        final List<String> lines = new ArrayList<>();
        for (final RecordedCommand command : draw())
        {
            lines.add(command.getTexture()
                      + " "
                      + command.getSourceX()
                      + " "
                      + command.getSourceY()
                      + " "
                      + command.getX()
                      + " "
                      + command.getY()
                      + " "
                      + command.getScaleX()
                      + " "
                      + command.getTint()
                      + " "
                      + command.getLayer());
        }
        return lines;
    }

    /**
     * Assert that the screen is drawn, each text whole in its place, and no letter over another.
     * 
     * @param name The name of the screen, for the message.
     */
    public void assertReadable(String name)
    {
        assertEquals(List.of(), screens.getView().getCanvas().getCut(), name);
        final List<RecordedCommand> letters = new ArrayList<>();
        for (final RecordedCommand command : draw())
        {
            if (command.getLayer() == TEXT_LAYER)
            {
                letters.add(command);
            }
        }
        final long expected = String.join("", getTexts()).chars().filter(letter -> letter > ' ').count();
        assertEquals(expected, letters.size(), name);
        final boolean[] taken = new boolean[Tuning.VIEW_WIDTH * Tuning.VIEW_HEIGHT];
        for (final RecordedCommand letter : letters)
        {
            take(taken, letter, name);
        }
    }

    /**
     * Take the pixels of the cell of a letter.
     * 
     * @param taken The pixels taken.
     * @param letter The letter.
     * @param name The name of the screen, for the message.
     */
    private static void take(boolean[] taken, RecordedCommand letter, String name)
    {
        final int width = (int) (letter.getSourceWidth() * letter.getScaleX());
        final int height = (int) (letter.getSourceHeight() * letter.getScaleY());
        for (int index = 0; index < width * height; index++)
        {
            final int x = (int) letter.getX() + index % width;
            final int y = (int) letter.getY() + index / width;
            assertTrue(x >= 0 && x < Tuning.VIEW_WIDTH && y >= 0 && y < Tuning.VIEW_HEIGHT, name);
            final int place = y * Tuning.VIEW_WIDTH + x;
            assertTrue(!taken[place], () -> name + " letters over each other at " + x + ", " + y);
            taken[place] = true;
        }
    }

    /**
     * Go to the tabs from the slot chosen in the calendar.
     */
    public void goToTabs()
    {
        while (getFocus().startsWith("slot-"))
        {
            press(Key.UP);
        }
        assertEquals("tab-character", getFocus());
    }

    /**
     * Go to the days of the calendar from the slot chosen.
     */
    public void goToDays()
    {
        while (getFocus().startsWith("slot-"))
        {
            press(Key.DOWN);
        }
        assertEquals("day-0", getFocus());
    }

    @Override
    public void close()
    {
        screens.close();
    }
}
