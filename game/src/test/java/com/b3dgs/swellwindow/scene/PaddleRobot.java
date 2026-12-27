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
package com.b3dgs.swellwindow.scene;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.hud.Hud;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenArt;

/**
 * Plays a paddle-out in the scene with its interface, as a player that sees the gauge does: it goes toward the ocean,
 * and presses or not when a wave comes.
 */
public final class PaddleRobot implements AutoCloseable
{
    /** A day with a light wind and waves that can all be dived, whatever the day the game starts on. */
    public static final int CALM_DAY = 140;
    /** Its slot. */
    public static final Slot CALM_SLOT = Slot.MORNING;
    /** A day with waves that can be dived straight out, then one too strong, as they peel. */
    public static final int BIG_DAY = 116;
    /** Its slot. */
    public static final Slot BIG_SLOT = Slot.AFTERNOON;
    /** Duration of a step, in seconds. */
    public static final double STEP = 1.0 / Game.RATE;
    /** Longest run, in steps: ten minutes. */
    private static final int LONGEST = 600 * Game.RATE;
    /** Half of a step of the easiest gauge, as a part of it: the press the closest to the best moment. */
    private static final double HALF = STEP / 2.0 / Tuning.TIMED_SECONDS_EASY;
    /** Three steps of the hardest gauge, as a part of it: a wave too strong has no window after its best moment. */
    private static final double EARLY = 3.0 * STEP / Tuning.TIMED_SECONDS_HARD;

    /** The renderer. */
    private final RecordingBackend backend;
    /** The input. */
    private final InputState input = Controls.create(Game.createResources());
    /** The actions of a step. */
    private final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
    /** The results of the waves met. */
    private final List<PaddleResult> met = new ArrayList<>();
    /** The scene. */
    private final FirstScene scene;
    /** What the interface is drawn with. */
    private final ScreenArt art;
    /** The interface. */
    private final Hud hud;

    /**
     * Create the scene of the day with waves that can all be dived.
     */
    public PaddleRobot()
    {
        this(CALM_DAY, CALM_SLOT, Strings.REFERENCE, () -> false);
    }

    /**
     * Create a scene.
     * 
     * @param day The day.
     * @param slot The slot.
     * @param language The language.
     * @param touch Tells if the player has no keyboard.
     */
    public PaddleRobot(int day, Slot slot, String language, BooleanSupplier touch)
    {
        this(CareerSession.plain(day, slot), language, touch);
    }

    /**
     * Create the scene of a session.
     * 
     * @param session The session.
     * @param language The language.
     * @param touch Tells if the player has no keyboard.
     */
    public PaddleRobot(CareerSession session, String language, BooleanSupplier touch)
    {
        this(session, language, touch, new RecordingBackend());
    }

    /**
     * Create the scene of a session with a renderer.
     * 
     * @param session The session.
     * @param language The language.
     * @param touch Tells if the player has no keyboard.
     * @param backend The renderer.
     */
    private PaddleRobot(CareerSession session, String language, BooleanSupplier touch, RecordingBackend backend)
    {
        this(session, language, touch, backend, backend);
    }

    /**
     * Create the scene of a session for the textures of any renderer.
     * 
     * @param session The session.
     * @param language The language.
     * @param touch Tells if the player has no keyboard.
     * @param backend The renderer that records the frames.
     * @param textures The textures of the renderer that shows them.
     */
    PaddleRobot(CareerSession session,
                String language,
                BooleanSupplier touch,
                RecordingBackend backend,
                TextureStore textures)
    {
        super();
        this.backend = backend;
        scene = new FirstScene(Tuning.VIEW_WIDTH,
                               Tuning.VIEW_HEIGHT,
                               Game.createResources(),
                               textures,
                               input,
                               session);
        art = new ScreenArt(Game.createResources(),
                            textures,
                            new ScreenTexts(Strings.load(Game.createResources(), language), new Settings()));
        hud = new Hud(art);
        scene.getButtons().setTouch(touch);
        scene.setOverlay(hud);
    }

    /**
     * Create the scene of the day with larger waves.
     * 
     * @return The robot.
     */
    public static PaddleRobot big()
    {
        return new PaddleRobot(BIG_DAY, BIG_SLOT, Strings.REFERENCE, () -> false);
    }

    /**
     * Play a step.
     * 
     * @param out The move asked toward the ocean.
     * @param act If the timed press goes down.
     * @param paddle If the repeated press goes down.
     */
    public void step(double out, boolean act, boolean paddle)
    {
        step(0.0, out, act, paddle);
    }

    /**
     * Play a step.
     * 
     * @param along The move asked alongshore.
     * @param out The move asked toward the ocean.
     * @param act If the timed press goes down.
     * @param paddle If the repeated press goes down.
     */
    public void step(double along, double out, boolean act, boolean paddle)
    {
        actions.setValue(Controls.MOVE_X, along);
        actions.setValue(Controls.MOVE_Y, out);
        actions.setDigital(Controls.ACT, act, act, false);
        actions.setDigital(Controls.PADDLE, paddle, paddle, false);
        input.advance(actions);
        follow();
    }

    /**
     * Play a step with what the devices hold.
     */
    public void advance()
    {
        input.advance();
        follow();
    }

    /**
     * Update the scene.
     */
    private void follow()
    {
        final Optional<PaddleResult> before = getSurfer().getLastPass();
        scene.update(STEP);
        assertTrue(scene.getSteps() < LONGEST, "nothing more happens");
        final Optional<PaddleResult> after = getSurfer().getLastPass();
        if (!after.equals(before))
        {
            met.add(after.orElseThrow());
        }
    }

    /**
     * Play a step toward the ocean as the best player does.
     */
    public void playBest()
    {
        step(1.0, isBest(), false);
    }

    /**
     * Go toward the ocean without any press until a state.
     * 
     * @param state The state.
     */
    public void goUntil(SurferState state)
    {
        while (getSurfer().getState() != state)
        {
            step(1.0, false, false);
        }
    }

    /**
     * Go toward the ocean without any press until the gauge of a wave.
     * 
     * @return The gauge.
     */
    public TimedAction goToGauge()
    {
        while (getSurfer().getGauge().isEmpty())
        {
            step(1.0, false, false);
        }
        return getSurfer().getGauge().orElseThrow();
    }

    /**
     * Go on without any press until the cursor of a gauge is at a place, then press.
     * 
     * @param gauge The gauge.
     * @param cursor The place.
     */
    public void press(TimedAction gauge, double cursor)
    {
        while (gauge.getCursor() < cursor)
        {
            step(1.0, false, false);
        }
        step(1.0, true, false);
    }

    /**
     * Check if the cursor of the gauge is at its best moment.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isBest()
    {
        return isBest(getSurfer());
    }

    /**
     * Check if the cursor of the gauge of a broken wave is at its best moment.
     * 
     * @param surfer The player.
     * @return <code>true</code> if so.
     */
    static boolean isBest(Surfer surfer)
    {
        final double early = surfer.isWaveTooStrong() ? EARLY : HALF;
        return surfer.getGauge()
                     .filter(gauge -> gauge.getState() == TimedState.RUNNING)
                     .filter(gauge -> gauge.getCursor() >= gauge.getBest() - early)
                     .isPresent();
    }

    /**
     * Draw the scene.
     * 
     * @return The commands of the frame.
     */
    public List<RecordedCommand> draw()
    {
        SceneFrame.present(backend, scene);
        return backend.getLastFrame();
    }

    /**
     * Get the renderer.
     * 
     * @return The renderer.
     */
    public RecordingBackend getBackend()
    {
        return backend;
    }

    /**
     * Get the input.
     * 
     * @return The input.
     */
    public InputState getInput()
    {
        return input;
    }

    /**
     * Get the scene.
     * 
     * @return The scene.
     */
    public FirstScene getScene()
    {
        return scene;
    }

    /**
     * Get the interface.
     * 
     * @return The interface.
     */
    public Hud getHud()
    {
        return hud;
    }

    /**
     * Get the player.
     * 
     * @return The player.
     */
    public Surfer getSurfer()
    {
        return scene.getSurfer();
    }

    /**
     * Get the results of the waves met.
     * 
     * @return The results, in order.
     */
    public List<PaddleResult> getMet()
    {
        return met;
    }

    @Override
    public void close()
    {
        scene.close();
        art.close();
    }
}
