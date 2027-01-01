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
package com.b3dgs.swellwindow.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SoundObserver;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Plays the whole game without a window, as a player does with the keys, the mouse or a finger.
 */
public final class PlayRobot implements AutoCloseable
{
    /** Duration of a step, in seconds. */
    public static final double STEP = 1.0 / Game.RATE;
    /** Part of a move from which its key is held, so that eight ways can be asked. */
    private static final double HELD = 0.38;
    /** Longest wait, in steps. */
    private static final int LONGEST = 120 * Game.RATE;
    /** Distance from the shoreline where the player runs out of energy, in meters. */
    private static final double OFFSHORE = 80.0;
    /** Textures looked at, more than the game creates in a test. */
    private static final int TEXTURES = 2000;

    /** The renderer. */
    final RecordingBackend backend = new RecordingBackend();
    /** The input of the player. */
    public final InputState input;
    /** The flow. */
    public final Flow flow;
    /** If the player has a touch screen and no keyboard. */
    final AtomicBoolean touch = new AtomicBoolean();
    /** The volumes of the beaches created. */
    final List<Double> volumes = new ArrayList<>();
    /** What to do when a beach has just been created. */
    Runnable onBeach = () ->
    {
        // nothing unless a test asks
    };
    /** The game. */
    public final Play play;

    /**
     * Create the game, on its menu.
     */
    public PlayRobot()
    {
        this(Strings.REFERENCE, new Flow());
    }

    /**
     * Create the game.
     * 
     * @param language The language.
     * @param flow The flow.
     */
    public PlayRobot(String language, Flow flow)
    {
        super();
        this.flow = flow;
        final Resources resources = Game.createResources();
        input = Controls.create(resources);
        play = new Play(resources, backend, Strings.load(resources, language), input, flow, touch::get, volume ->
        {
            volumes.add(Double.valueOf(volume));
            onBeach.run();
            return SoundObserver.NONE;
        });
    }

    /**
     * Run steps.
     * 
     * @param steps The number of steps.
     */
    public void step(int steps)
    {
        for (int step = 0; step < steps; step++)
        {
            input.advance();
            play.update(STEP);
        }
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
            step(1);
            input.release(key);
            step(1);
        }
    }

    /**
     * Skip the clock of the day that passes with a press.
     */
    public void skipClock()
    {
        assertTrue(play.getScreens().getClock().isPresent(), "no clock");
        press(Key.SPACE);
        assertFalse(play.getScreens().getClock().isPresent(), "the clock goes on");
    }

    /**
     * Hold a key.
     * 
     * @param key The key.
     * @param steps The number of steps.
     */
    public void hold(int key, int steps)
    {
        input.press(key);
        step(steps);
        input.release(key);
        step(1);
    }

    /**
     * Play a step in the water, with the keys held as asked.
     * 
     * @param along The move alongshore, from -1 to 1.
     * @param out The move toward the ocean, from -1 to 1.
     * @param act If the key of the timed press is down.
     * @param paddle If the key of the repeated press is down.
     */
    public void play(double along, double out, boolean act, boolean paddle)
    {
        set(Key.RIGHT, along > HELD);
        set(Key.LEFT, along < -HELD);
        set(Key.UP, out > HELD);
        set(Key.DOWN, out < -HELD);
        set(Key.SPACE, act);
        set(Key.F, paddle);
        step(1);
    }

    /**
     * Hold a key or let it go.
     * 
     * @param key The key.
     * @param down If it is held.
     */
    private void set(int key, boolean down)
    {
        if (down)
        {
            input.press(key);
        }
        else
        {
            input.release(key);
        }
    }

    /**
     * Press and release the pointer in the middle of a place.
     * 
     * @param area The place.
     */
    void click(ScreenArea area)
    {
        input.setPointer(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0, true);
        input.press(PointerButton.LEFT);
        step(1);
        input.release(PointerButton.LEFT);
        step(1);
    }

    /**
     * Put the pointer in the middle of a widget of the screen shown.
     * 
     * @param id The identifier of the widget.
     */
    public void point(String id)
    {
        final ScreenArea area = play.getScreens().getView().getPage().getArea(id).orElseThrow();
        input.setPointer(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0, true);
    }

    /**
     * Click a widget of the screen shown. The clock of the day that passes, if it comes, is skipped.
     * 
     * @param id The identifier of the widget.
     */
    public void click(String id)
    {
        click(play.getScreens().getView().getPage().getArea(id).orElseThrow());
        if (play.getScreens().getClock().isPresent())
        {
            skipClock();
        }
    }

    /**
     * Wait for what is next to be shown.
     */
    void arrive()
    {
        int steps = 0;
        while (play.isLeaving())
        {
            step(1);
            steps++;
            assertTrue(steps < Game.RATE, "nothing comes");
        }
    }

    /**
     * Start a new game and go surfing.
     * 
     * @param slot The slot.
     */
    public void surf(Slot slot)
    {
        if (flow.getScreen() == FlowScreen.MENU)
        {
            click("new-game");
        }
        assertEquals(FlowScreen.CALENDAR, flow.getScreen());
        click("slot-" + slot.ordinal());
        click("go-surfing");
        arrive();
    }

    /**
     * Start the quick session from the menu, as it is set.
     */
    void quick()
    {
        click("quick-session");
        assertEquals(FlowScreen.QUICK_SESSION, flow.getScreen());
        click("go-surfing");
        arrive();
    }

    /**
     * End the session as the player asks, and go on from its sum-up.
     */
    public void end()
    {
        ask();
        arrive();
        skipSumUp();
    }

    /**
     * Ask the end of the session in the pause.
     */
    void ask()
    {
        press(Key.ESCAPE, Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN, Key.ENTER);
    }

    /**
     * Go on from the sum-up of the session: a press shows it all, the next one leaves it.
     */
    public void skipSumUp()
    {
        if (!play.getScreens().getSumUp().orElseThrow().isReady())
        {
            press(Key.SPACE);
        }
        assertTrue(play.getScreens().getSumUp().orElseThrow().isReady(), "the sum-up is not complete");
        press(Key.SPACE);
        assertFalse(play.getScreens().getSumUp().isPresent(), "the sum-up goes on");
    }

    /**
     * Paddle out until the session is long enough to count.
     */
    public void stay()
    {
        input.press(Key.UP);
        while (getSession().getCount().isShort())
        {
            step(1);
        }
        input.release(Key.UP);
        step(1);
    }

    /**
     * Go in the water, away from the sand, where the last of the endurance goes. The paddling alone would take minutes.
     */
    public void exhaust()
    {
        final Energy energy = getScene().getSurfer().getEnergy();
        input.press(Key.UP);
        int steps = 0;
        while (!getScene().getSurfer().getState().isAfloat() || getScene().getSurfer().getY() < OFFSHORE)
        {
            step(1);
            steps++;
            assertTrue(steps < LONGEST, "never far enough");
        }
        while (!getScene().isExhausted())
        {
            energy.spend(EnergyTuning.ENERGY_TANK);
            step(1);
        }
        input.release(Key.UP);
    }

    /**
     * Get the session shown.
     * 
     * @return The session.
     */
    public PlaySession getSession()
    {
        return play.getSession().orElseThrow();
    }

    /**
     * Get the beach shown.
     * 
     * @return The beach.
     */
    public FirstScene getScene()
    {
        return play.getScene();
    }

    /**
     * Draw a frame between two steps.
     * 
     * @return What each of its commands draws.
     */
    List<List<Number>> draw()
    {
        final CommandBuffer frame = Play.createFrame();
        play.render(frame, 0.5);
        backend.present(frame);
        return backend.getLastFrame().stream().map(this::toList).toList();
    }

    /**
     * Get what a command draws.
     * 
     * @param command The command.
     * @return The numbers.
     */
    private List<Number> toList(RecordedCommand command)
    {
        return List.of(PackedSprites.getSourceX(backend, command),
                       PackedSprites.getSourceY(backend, command),
                       command.getX(),
                       command.getY(),
                       command.getScaleX(),
                       command.getTint(),
                       command.getAlpha(),
                       command.getLayer());
    }

    /**
     * Count the textures held.
     * 
     * @return The number of textures.
     */
    int count()
    {
        int alive = 0;
        for (int texture = 0; texture < TEXTURES; texture++)
        {
            if (backend.isAlive(texture))
            {
                alive++;
            }
        }
        return alive;
    }

    @Override
    public void close()
    {
        play.close();
    }
}
