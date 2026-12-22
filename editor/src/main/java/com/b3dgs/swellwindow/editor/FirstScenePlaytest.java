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
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.Controls;
import com.b3dgs.swellwindow.Facing;
import com.b3dgs.swellwindow.Flow;
import com.b3dgs.swellwindow.FlowMove;
import com.b3dgs.swellwindow.FlowScreen;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.Play;
import com.b3dgs.swellwindow.Strings;
import com.b3dgs.swellwindow.SurferState;
import com.b3dgs.swellwindow.Units;

/**
 * The playtest hook of the game, run by the editor at the update rate of the game, one update of {@link Game#RATE} per
 * step of a script. The game has no level file: a script names {@value #LEVEL}, the beach of a quick session from its
 * first step, or {@value #MENU}, the whole game from its menu. Replace the first with the play scene of the game at a
 * level file when the game has levels.
 */
final class FirstScenePlaytest implements PlaytestGame
{
    /** The level key of the beach of a quick session in a script. */
    static final String LEVEL = "first-scene";
    /** The level key of the whole game from its menu in a script. */
    static final String MENU = "menu";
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
    /** The probe of the gulls in the view. */
    static final String GULLS = "gulls";
    /** The probe of the birds over the sea in the view. */
    static final String BIRDS = "birds";
    /** The probe of the dolphins that show in the view. */
    static final String DOLPHINS = "dolphins";
    /** The probe of the place of the player alongshore. */
    static final String PLAYER_X = "player_x";
    /** The probe of the distance of the player from the shoreline. */
    static final String PLAYER_Y = "player_y";
    /** The probe of the state of the player, the rank of a {@link SurferState}. */
    static final String PLAYER_STATE = "player_state";
    /** The probe of the direction the player faces, the rank of a {@link Facing}. */
    static final String PLAYER_FACING = "player_facing";
    /** The probe of the zoom of the view. */
    static final String ZOOM = "zoom";
    /** The probe of the energy of the player. */
    static final String PLAYER_ENERGY = "player_energy";
    /** The probe of the comfort of the player. */
    static final String PLAYER_COMFORT = "player_comfort";
    /** The probe of the broken waves passed. */
    static final String PASSES = "passes";
    /** The probe of the timed action of the wave that comes. */
    static final String GAUGE = "gauge";
    /** The probe of the screen shown, the name of a {@link FlowScreen}. */
    static final String SCREEN = "screen";
    /** The probe of the day of the game in progress. */
    static final String DAY = "day";
    /** The probe of the session of the day. */
    static final String SURFED = "surfed";
    /** The probe of the question asked before the end of a session. */
    static final String QUESTION = "question";

    /** The probe of the units chosen in the options, the names of those of its {@link Units}. */
    static final String UNITS = "units";

    /** The unit of the places. */
    private static final String METERS = "m";
    /** The probes of the game. */
    private static final List<PlaytestProbe> PROBES = List.of(PlaytestProbe.number(STEPS, "", "Update steps run."),
                                                              PlaytestProbe.number(TIME, "s", "Played time."),
                                                              PlaytestProbe.number(TIDE,
                                                                                   METERS,
                                                                                   "Level of the tide over the mean sea"
                                                                                        + " level."),
                                                              PlaytestProbe.number(SWELL_LINES,
                                                                                   "",
                                                                                   "Waves in the view with a part"
                                                                                       + " without foam."),
                                                              PlaytestProbe.number(BREAKING,
                                                                                   "",
                                                                                   "Waves in the view with a broken"
                                                                                       + " part."),
                                                              PlaytestProbe.number(GULLS,
                                                                                   "",
                                                                                   "Gulls in the view, on the sand or"
                                                                                       + " in the air."),
                                                              PlaytestProbe.number(BIRDS,
                                                                                   "",
                                                                                   "Birds over the sea in the view."),
                                                              PlaytestProbe.number(DOLPHINS,
                                                                                   "",
                                                                                   "Dolphins in the view, those under"
                                                                                       + " water left out."),
                                                              PlaytestProbe.number(PLAYER_X,
                                                                                   METERS,
                                                                                   "Place of the player alongshore."),
                                                              PlaytestProbe.number(PLAYER_Y,
                                                                                   METERS,
                                                                                   "Distance of the player from the"
                                                                                        + " shoreline, positive toward"
                                                                                        + " the ocean."),
                                                              PlaytestProbe.number(PLAYER_STATE,
                                                                                   "",
                                                                                   "State of the player: 0 standing,"
                                                                                       + " 1 walking, 2 entering,"
                                                                                       + " 3 floating, 4 paddling,"
                                                                                       + " 5 exiting, 6 diving,"
                                                                                       + " 7 tumbling, 8 bailing."),
                                                              PlaytestProbe.number(PLAYER_FACING,
                                                                                   "",
                                                                                   "Direction the player faces, by"
                                                                                       + " eighths of a turn"
                                                                                       + " counter-clockwise: 0 right,"
                                                                                       + " 2 toward the ocean, 4 left,"
                                                                                       + " 6 toward the land."),
                                                              PlaytestProbe.number(ZOOM,
                                                                                   "",
                                                                                   "Zoom of the view: 1 on the sand, 2"
                                                                                       + " in the water."),
                                                              PlaytestProbe.number(PLAYER_ENERGY,
                                                                                   "",
                                                                                   "Energy of the player, in points"
                                                                                       + " from 0 to its tank."),
                                                              PlaytestProbe.number(PLAYER_COMFORT,
                                                                                   "",
                                                                                   "Comfort of the player, from -1 for"
                                                                                       + " the coldest to 1 for the"
                                                                                       + " hottest."),
                                                              PlaytestProbe.number(PASSES,
                                                                                   "",
                                                                                   "Broken waves passed, by a duck"
                                                                                       + " dive or a board thrown"
                                                                                       + " away."),
                                                              PlaytestProbe.number(GAUGE,
                                                                                   "",
                                                                                   "Cursor of the timed action of the"
                                                                                       + " wave that comes, from 0 to"
                                                                                       + " 1, -1 without any."),
                                                              PlaytestProbe.text(SCREEN,
                                                                                 "Screen shown: menu, options,"
                                                                                         + " character, calendar,"
                                                                                         + " equipment or session of"
                                                                                         + " the beach."),
                                                              PlaytestProbe.number(DAY,
                                                                                   "",
                                                                                   "Day of the game in progress, from"
                                                                                       + " 0, -1 without a game."),
                                                              PlaytestProbe.bool(SURFED,
                                                                                 "If the session of the day of the game"
                                                                                         + " in progress is done."),
                                                              PlaytestProbe.bool(QUESTION,
                                                                                 "If the player is asked to confirm"
                                                                                           + " the end of the"
                                                                                           + " session."),
                                                              PlaytestProbe.text(UNITS,
                                                                                 "Units chosen in the options: wind,"
                                                                                        + " heights, temperatures."));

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
        final Flow flow = new Flow();
        final String level = context.level().path();
        if (LEVEL.equals(level))
        {
            flow.ask(FlowMove.QUICK_SESSION);
        }
        else if (!MENU.equals(level))
        {
            throw new IllegalArgumentException("The game plays only " + LEVEL + " and " + MENU + ": " + level);
        }
        final Resources resources = Game.createResources();
        final InputState input = Controls.create(resources);
        final Play play = new Play(resources,
                                   context.backend().getTextureStore(),
                                   Strings.load(resources, Strings.REFERENCE),
                                   input,
                                   flow);
        return new FirstSceneRun(play, input, context.backend());
    }
}
