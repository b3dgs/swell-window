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

import java.util.Locale;
import java.util.Optional;

import com.b3dgs.lionengine.editor.PlaytestRun;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.Career;
import com.b3dgs.swellwindow.FirstScene;
import com.b3dgs.swellwindow.Flow;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.PaddleResult;
import com.b3dgs.swellwindow.Play;
import com.b3dgs.swellwindow.Surfer;
import com.b3dgs.swellwindow.TimedAction;
import com.b3dgs.swellwindow.Units;

/**
 * A run of the game: the probes of the beach read the one shown, behind the screens or of the session.
 */
final class FirstSceneRun implements PlaytestRun
{
    /** The cursor without any timed action. */
    private static final Double NO_GAUGE = Double.valueOf(-1.0);
    /** The day without a game in progress. */
    private static final Integer NO_DAY = Integer.valueOf(-1);

    /** The game. */
    private final Play play;
    /** The input of the player. */
    private final InputState input;
    /** The renderer of the pictures. */
    private final RenderBackend backend;
    /** The last wave met. */
    private Optional<PaddleResult> last = Optional.empty();
    /** The waves passed. */
    private int passes;
    /** If the player left the game. */
    private boolean ended;

    /**
     * Create a run.
     * 
     * @param play The game in its initial state.
     * @param input The input of its player.
     * @param backend The renderer of the pictures.
     */
    FirstSceneRun(Play play, InputState input, RenderBackend backend)
    {
        this.play = play;
        this.input = input;
        this.backend = backend;
    }

    @Override
    public void step(ActionFrame actions)
    {
        input.advance(actions);
        play.update(1.0 / Game.RATE);
        ended = ended || play.isQuitAsked();
        final Optional<PaddleResult> pass = play.getScene().getSurfer().getLastPass();
        if (!pass.equals(last) && pass.filter(PaddleResult::isPassed).isPresent())
        {
            passes++;
        }
        last = pass;
    }

    @Override
    public Object getValue(String probe)
    {
        final FirstScene scene = play.getScene();
        return switch (probe)
        {
            case FirstScenePlaytest.STEPS -> Long.valueOf(scene.getSteps());
            case FirstScenePlaytest.TIME -> Double.valueOf(scene.getTime());
            case FirstScenePlaytest.TIDE -> Double.valueOf(scene.getTide());
            case FirstScenePlaytest.SWELL_LINES -> Integer.valueOf(scene.getSwellLines());
            case FirstScenePlaytest.BREAKING -> Integer.valueOf(scene.getBreaking());
            case FirstScenePlaytest.GULLS, FirstScenePlaytest.BIRDS, FirstScenePlaytest.DOLPHINS ->
                Integer.valueOf(getLifeValue(probe));
            case FirstScenePlaytest.ZOOM -> Double.valueOf(scene.getZoom());
            case FirstScenePlaytest.PASSES -> Integer.valueOf(passes);
            case FirstScenePlaytest.SCREEN, FirstScenePlaytest.DAY, FirstScenePlaytest.SURFED,
                 FirstScenePlaytest.QUESTION, FirstScenePlaytest.UNITS -> getFlowValue(probe);
            default -> getPlayerValue(probe);
        };
    }

    /**
     * Get the value of a probe of the life of the beach.
     * 
     * @param probe The name of the probe, one of the life.
     * @return The number of animals in the view.
     */
    private int getLifeValue(String probe)
    {
        final FirstScene scene = play.getScene();
        return switch (probe)
        {
            case FirstScenePlaytest.GULLS -> scene.getGulls();
            case FirstScenePlaytest.BIRDS -> scene.getBirds();
            default -> scene.getDolphins();
        };
    }

    /**
     * Get the value of a probe of the flow of the game.
     * 
     * @param probe The name of the probe, one of the flow.
     * @return The value.
     */
    private Object getFlowValue(String probe)
    {
        final Flow flow = play.getFlow();
        return switch (probe)
        {
            case FirstScenePlaytest.SCREEN -> flow.getScreen().name().toLowerCase(Locale.ROOT);
            case FirstScenePlaytest.DAY -> flow.getCareer().map(Career::getDay).orElse(NO_DAY);
            case FirstScenePlaytest.SURFED -> flow.getCareer().map(Career::isSessionDone).orElse(Boolean.FALSE);
            case FirstScenePlaytest.UNITS -> getUnits(flow.getSettings().getUnits());
            default -> Boolean.valueOf(play.isQuestionAsked());
        };
    }

    /**
     * Get the names of units.
     * 
     * @param units The units.
     * @return The names, in lower case.
     */
    private static String getUnits(Units units)
    {
        return String.join(" ", units.wind().name(), units.height().name(), units.temperature().name())
                     .toLowerCase(Locale.ROOT);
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
        final Surfer surfer = play.getScene().getSurfer();
        return switch (probe)
        {
            case FirstScenePlaytest.PLAYER_X -> Double.valueOf(surfer.getX());
            case FirstScenePlaytest.PLAYER_Y -> Double.valueOf(surfer.getY());
            case FirstScenePlaytest.PLAYER_STATE -> Integer.valueOf(surfer.getState().ordinal());
            case FirstScenePlaytest.PLAYER_FACING -> Integer.valueOf(surfer.getFacing().ordinal());
            case FirstScenePlaytest.PLAYER_ENERGY -> Double.valueOf(surfer.getEnergy().getLevel());
            case FirstScenePlaytest.PLAYER_COMFORT -> Double.valueOf(surfer.getComfort().getValue());
            case FirstScenePlaytest.GAUGE -> surfer.getGauge().map(TimedAction::getCursor).orElse(NO_GAUGE);
            default -> throw new IllegalArgumentException("Unknown probe: " + probe);
        };
    }

    @Override
    public boolean isEnded()
    {
        return ended;
    }

    @Override
    public void draw()
    {
        backend.present(play.render(1.0));
    }

    @Override
    public void close()
    {
        play.close();
    }
}
