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

import java.util.Optional;

import com.b3dgs.lionengine.editor.PlaytestRun;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.FirstScene;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.PaddleResult;
import com.b3dgs.swellwindow.Surfer;
import com.b3dgs.swellwindow.TimedAction;

/**
 * A run of the initial scene.
 */
final class FirstSceneRun implements PlaytestRun
{
    /** The cursor without any timed action. */
    private static final Double NO_GAUGE = Double.valueOf(-1.0);

    /** The scene. */
    private final FirstScene scene;
    /** The input of the player. */
    private final InputState input;
    /** The renderer of the pictures. */
    private final RenderBackend backend;
    /** The last wave met. */
    private Optional<PaddleResult> last = Optional.empty();
    /** The waves passed. */
    private int passes;

    /**
     * Create a run.
     * 
     * @param scene The scene in its initial state.
     * @param input The input of its player.
     * @param backend The renderer of the pictures.
     */
    FirstSceneRun(FirstScene scene, InputState input, RenderBackend backend)
    {
        this.scene = scene;
        this.input = input;
        this.backend = backend;
    }

    @Override
    public void step(ActionFrame actions)
    {
        input.advance(actions);
        scene.update(1.0 / Game.RATE);
        final Optional<PaddleResult> pass = scene.getSurfer().getLastPass();
        if (!pass.equals(last) && pass.filter(PaddleResult::isPassed).isPresent())
        {
            passes++;
        }
        last = pass;
    }

    @Override
    public Object getValue(String probe)
    {
        return switch (probe)
        {
            case FirstScenePlaytest.STEPS -> Long.valueOf(scene.getSteps());
            case FirstScenePlaytest.TIME -> Double.valueOf(scene.getTime());
            case FirstScenePlaytest.TIDE -> Double.valueOf(scene.getTide());
            case FirstScenePlaytest.SWELL_LINES -> Integer.valueOf(scene.getSwellLines());
            case FirstScenePlaytest.BREAKING -> Integer.valueOf(scene.getBreaking());
            case FirstScenePlaytest.ZOOM -> Double.valueOf(scene.getZoom());
            case FirstScenePlaytest.PASSES -> Integer.valueOf(passes);
            default -> getPlayerValue(probe);
        };
    }

    /**
     * Get the value of a probe of the player.
     * 
     * @param probe The name of the probe.
     * @return The value.
     * @throws IllegalArgumentException If the probe is unknown.
     */
    private Object getPlayerValue(String probe)
    {
        final Surfer surfer = scene.getSurfer();
        return switch (probe)
        {
            case FirstScenePlaytest.PLAYER_X -> Double.valueOf(surfer.getX());
            case FirstScenePlaytest.PLAYER_Y -> Double.valueOf(surfer.getY());
            case FirstScenePlaytest.PLAYER_STATE -> Integer.valueOf(surfer.getState().ordinal());
            case FirstScenePlaytest.PLAYER_FACING -> Integer.valueOf(surfer.getFacing().ordinal());
            case FirstScenePlaytest.PLAYER_ENERGY -> Double.valueOf(surfer.getEnergy().getLevel());
            case FirstScenePlaytest.GAUGE -> surfer.getGauge().map(TimedAction::getCursor).orElse(NO_GAUGE);
            default -> throw new IllegalArgumentException("Unknown probe: " + probe);
        };
    }

    @Override
    public boolean isEnded()
    {
        return false;
    }

    @Override
    public void draw()
    {
        backend.present(scene.render());
    }

    @Override
    public void close()
    {
        scene.close();
    }
}
