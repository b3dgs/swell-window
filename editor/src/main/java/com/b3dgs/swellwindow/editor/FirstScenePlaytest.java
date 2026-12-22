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

import java.util.List;

import com.b3dgs.lionengine.editor.PlaytestContext;
import com.b3dgs.lionengine.editor.PlaytestGame;
import com.b3dgs.lionengine.editor.PlaytestProbe;
import com.b3dgs.lionengine.editor.PlaytestRun;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.FirstScene;
import com.b3dgs.swellwindow.Game;

/**
 * The playtest hook of the game: the initial scene run by the editor at the update rate of the game, one update of
 * {@link Game#RATE} per step of a script. The initial scene has no level file: a script names it {@value #LEVEL}.
 * Replace it with the play scene of the game at a level file when the game has levels.
 */
final class FirstScenePlaytest implements PlaytestGame
{
    /** The level key of the initial scene in a script. */
    static final String LEVEL = "first-scene";
    /** The probe of the update count. */
    static final String STEPS = "steps";
    /** The probe of the simulated time. */
    static final String TIME = "time";
    /** The probe of the level of the tide. */
    static final String TIDE = "tide";
    /** The probe of the swell lines. */
    static final String SWELL_LINES = "swell_lines";
    /** The probe of the breaking waves. */
    static final String BREAKING = "breaking";

    /** The probes of the game. */
    private static final List<PlaytestProbe> PROBES = List.of(PlaytestProbe.number(STEPS, "", "Update steps run."),
                                                              PlaytestProbe.number(TIME, "s", "Played time."),
                                                              PlaytestProbe.number(TIDE,
                                                                                   "m",
                                                                                   "Level of the tide over the mean sea"
                                                                                        + " level."),
                                                              PlaytestProbe.number(SWELL_LINES,
                                                                                   "",
                                                                                   "Waves in the view with a part"
                                                                                       + " without foam."),
                                                              PlaytestProbe.number(BREAKING,
                                                                                   "",
                                                                                   "Waves in the view with a broken"
                                                                                       + " part."));

    /**
     * Create the hook.
     */
    FirstScenePlaytest()
    {
        super();
    }

    @Override
    public int getUpdateRate()
    {
        return Game.RATE;
    }

    @Override
    public List<PlaytestProbe> getProbes()
    {
        return PROBES;
    }

    @Override
    public PlaytestRun start(PlaytestContext context)
    {
        if (!LEVEL.equals(context.level().path()))
        {
            throw new IllegalArgumentException("The game plays only the level " + LEVEL + ": " + context.level());
        }
        return new Run(new FirstScene(context.platform().getLogicalWidth(),
                                      context.platform().getLogicalHeight(),
                                      Game.createResources(),
                                      context.backend().getTextureStore()),
                       context.backend());
    }

    /**
     * A run of the initial scene.
     */
    private static final class Run implements PlaytestRun
    {
        /** The scene. */
        private final FirstScene scene;
        /** The renderer of the pictures. */
        private final RenderBackend backend;

        /**
         * Create a run.
         * 
         * @param scene The scene in its initial state.
         * @param backend The renderer of the pictures.
         */
        Run(FirstScene scene, RenderBackend backend)
        {
            this.scene = scene;
            this.backend = backend;
        }

        @Override
        public void step(ActionFrame input)
        {
            scene.update(1.0 / Game.RATE);
        }

        @Override
        public Object getValue(String probe)
        {
            return switch (probe)
            {
                case STEPS -> Long.valueOf(scene.getSteps());
                case TIME -> Double.valueOf(scene.getTime());
                case TIDE -> Double.valueOf(scene.getTide());
                case SWELL_LINES -> Integer.valueOf(scene.getSwellLines());
                case BREAKING -> Integer.valueOf(scene.getBreaking());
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
}
