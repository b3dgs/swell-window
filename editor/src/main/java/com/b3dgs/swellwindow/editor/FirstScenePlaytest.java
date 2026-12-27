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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.editor.PlaytestContext;
import com.b3dgs.lionengine.editor.PlaytestGame;
import com.b3dgs.lionengine.editor.PlaytestProbe;
import com.b3dgs.lionengine.editor.PlaytestRun;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.play.Play;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.Units;

/**
 * The playtest hook of the game, run by the editor at the update rate of the game, one update of {@link Game#RATE} per
 * step of a script. The game has no level file: a script names {@value #LEVEL}, the beach of a quick session from its
 * first step, {@value #MENU}, the whole game from its menu, or {@value #RESTART}, the same that starts again over its
 * storage when the player leaves it. Replace the first with the play scene of the game at a
 * level file when the game has levels.
 */
final class FirstScenePlaytest implements PlaytestGame
{
    /** The level key of the beach of a quick session in a script. */
    static final String LEVEL = "first-scene";
    /** The level key of the whole game from its menu in a script. */
    static final String MENU = "menu";
    /** The level key of the whole game that starts again when the player leaves it in a script. */
    static final String RESTART = "restart";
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
    /** The probe of the name of the sky. */
    static final String SKY = "sky";
    /** The probe of the fog. */
    static final String FOG = "fog";
    /** The probe of the haze over the sea. */
    static final String HAZE_SEA = "haze_sea";
    /** The probe of the haze over the land. */
    static final String HAZE_LAND = "haze_land";
    /** The probe of the rain. */
    static final String RAIN = "rain";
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
    /** The probe of the endurance of the player. */
    static final String PLAYER_ENERGY = "player_energy";
    /** The probe of the highest value of the moment of its endurance. */
    static final String PLAYER_MARK = "player_mark";
    /** The probe of the burst of the player. */
    static final String PLAYER_BURST = "player_burst";
    /** The probe of the highest value of the moment of its burst. */
    static final String PLAYER_BURST_MARK = "player_burst_mark";
    /** The probe of the breath of the player. */
    static final String PLAYER_BREATH = "player_breath";
    /** The probe of the technical level of the player. */
    static final String SURF_LEVEL = "surf_level";
    /** The probe of the comfort of the player. */
    static final String PLAYER_COMFORT = "player_comfort";
    /** The probe of the broken waves passed. */
    static final String PASSES = "passes";
    /** The probe of the rides over. */
    static final String RIDES = "rides";
    /** The probe of the time of the ride. */
    static final String RIDE_SECONDS = "ride_seconds";
    /** The probe of the way of the ride. */
    static final String RIDE_LENGTH = "ride_length";
    /** The probe of a ride in the foam. */
    static final String RIDE_FOAM = "ride_foam";
    /** The probe of a ride on a swell that does not break. */
    static final String RIDE_SWELL = "ride_swell";
    /** The probe of the end of the last ride, the name of a {@link RideEnd}. */
    static final String RIDE_END = "ride_end";
    /** The probe of the manoeuvres of the last ride. */
    static final String RIDE_MOVES = "ride_moves";
    /** The probe of the view of the ride. */
    static final String RIDE_VIEW = "ride_view";
    /** The probe of the lookout. */
    static final String LOOKOUT = "lookout";
    /** The probe of the way of the eye of the lookout along the coast. */
    static final String LOOKOUT_SIDE = "lookout_side";
    /** The probe of the timed action of the wave that comes. */
    static final String GAUGE = "gauge";
    /** The probe of the screen shown, the name of a {@link FlowScreen}. */
    static final String SCREEN = "screen";
    /** The probe of the day of the game in progress. */
    static final String DAY = "day";
    /** The probe of the session of the day. */
    static final String SURFED = "surfed";
    /** The probe of the money of the game in progress. */
    static final String MONEY = "money";
    /** The probe of the board chosen in the game in progress, the name of a {@link Board}. */
    static final String BOARD = "board";
    /** The probe of the board the player has, lost or broken else. */
    static final String HAS_BOARD = "has_board";
    /** The probe of the clock shown while a day passes. */
    static final String CLOCK = "clock";
    /** The probe of the sum-up of a session just over. */
    static final String SUM_UP = "sum_up";
    /** The probe of the pause of a session. */
    static final String PAUSED = "paused";

    /** The probe of the units chosen in the options, the names of those of its {@link Units}. */
    static final String UNITS = "units";
    /** The probe of the aids, of the volume and of the language chosen in the options, the names of each. */
    static final String AIDS = "aids";
    /** The probe of the difficulty chosen in the options, the name of a {@link Difficulty}. */
    static final String DIFFICULTY = "difficulty";
    /** The probe of the sessions of the log. */
    static final String LOG_ROWS = "log_rows";
    /** The probe of the waves caught in the sessions of the log. */
    static final String LOG_WAVES = "log_waves";

    /** The unit of the times. */
    private static final String SECONDS = "s";
    /** The unit of the places. */
    private static final String METERS = "m";
    /** The probes of the game. */
    private static final List<PlaytestProbe> COMMON = List.of(PlaytestProbe.number(STEPS, "", "Update steps run."),
                                                              PlaytestProbe.number(TIME, SECONDS, "Played time."),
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
                                                              PlaytestProbe.text(SKY,
                                                                                 "Sky of the beach shown: clear,"
                                                                                     + " fog, haze_sea, haze_land,"
                                                                                     + " haze_both, rain_light or"
                                                                                     + " rain_steady."),
                                                              PlaytestProbe.number(FOG,
                                                                                   "",
                                                                                   "Fog, from 0 to 1."),
                                                              PlaytestProbe.number(HAZE_SEA,
                                                                                   "",
                                                                                   "Haze over the sea, from 0 to 1."),
                                                              PlaytestProbe.number(HAZE_LAND,
                                                                                   "",
                                                                                   "Haze over the land, from 0 to 1."),
                                                              PlaytestProbe.number(RAIN,
                                                                                   "",
                                                                                   "Rain, from 0 to 1."),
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
                                                                                       + " 7 tumbling, 8 bailing,"
                                                                                       + " 9 paddling for a wave,"
                                                                                       + " 10 riding."),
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
                                                                                       + " in the water, 1 there too"
                                                                                       + " once the far view is open."),
                                                              PlaytestProbe.number(PLAYER_ENERGY,
                                                                                   "",
                                                                                   "Endurance of the player, in"
                                                                                       + " points from 0 to its mark."),
                                                              PlaytestProbe.number(PLAYER_MARK,
                                                                                   "",
                                                                                   "Highest value of the moment of the"
                                                                                       + " endurance, in points, that"
                                                                                       + " only goes down."),
                                                              PlaytestProbe.number(PLAYER_BURST,
                                                                                   "",
                                                                                   "Burst of the player, for the"
                                                                                       + " sprint, in points from 0 to"
                                                                                       + " its mark."),
                                                              PlaytestProbe.number(PLAYER_BURST_MARK,
                                                                                   "",
                                                                                   "The same mark for the burst, in"
                                                                                       + " points."),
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
                                                              PlaytestProbe.number(RIDES,
                                                                                   "",
                                                                                   "Rides of the session that are"
                                                                                       + " over."),
                                                              PlaytestProbe.number(RIDE_SECONDS,
                                                                                   SECONDS,
                                                                                   "Time of the ride that is on, or"
                                                                                        + " else of the last one."),
                                                              PlaytestProbe.number(RIDE_LENGTH,
                                                                                   METERS,
                                                                                   "Way over the ground of the ride"
                                                                                           + " that is on, or else of"
                                                                                           + " the last one."),
                                                              PlaytestProbe.bool(RIDE_FOAM,
                                                                                 "If the ride is in the foam."),
                                                              PlaytestProbe.bool(RIDE_SWELL,
                                                                                 "If the ride is on a swell that does"
                                                                                             + " not break."),
                                                              PlaytestProbe.text(RIDE_END,
                                                                                 "End of the last ride:"
                                                                                           + " caught, missed, closed,"
                                                                                           + " behind, faded, left,"
                                                                                           + " shore, weak, slow, steep"
                                                                                           + " or none."),
                                                              PlaytestProbe.number(RIDE_MOVES,
                                                                                   "",
                                                                                   "Manoeuvres of the last ride."),
                                                              PlaytestProbe.text(RIDE_VIEW,
                                                                                 "View of the ride: above with the"
                                                                                            + " beach, or front, in a"
                                                                                            + " ride only."),
                                                              PlaytestProbe.bool(LOOKOUT,
                                                                                 "The spot is seen from the sand."),
                                                              PlaytestProbe.number(LOOKOUT_SIDE,
                                                                                   METERS,
                                                                                   "Way of the eye of the lookout"
                                                                                           + " along the coast from the"
                                                                                           + " player."),
                                                              PlaytestProbe.number(GAUGE,
                                                                                   "",
                                                                                   "Cursor of the timed action of the"
                                                                                       + " wave that comes, of the"
                                                                                       + " take-off or of the"
                                                                                       + " manoeuvre offered, from 0"
                                                                                       + " to 1, -1 without any."),
                                                              PlaytestProbe.text(SCREEN,
                                                                                 "Screen shown: menu, options,"
                                                                                         + " quick_session, character,"
                                                                                         + " skills, calendar,"
                                                                                         + " equipment, inventory,"
                                                                                         + " shop, log, confirm or"
                                                                                         + " session of the beach."),
                                                              PlaytestProbe.number(DAY,
                                                                                   "",
                                                                                   "Day of the game in progress, from"
                                                                                       + " 0, -1 without a game."),
                                                              PlaytestProbe.bool(SURFED,
                                                                                 "If the session of the day of the game"
                                                                                         + " in progress is done."),
                                                              PlaytestProbe.number(MONEY,
                                                                                   "",
                                                                                   "Money of the game in progress, -1"
                                                                                       + " without a game."),
                                                              PlaytestProbe.text(BOARD,
                                                                                 "Board chosen in the game in progress,"
                                                                                        + " none without a game."),
                                                              PlaytestProbe.bool(CLOCK,
                                                                                 "If the clock of the day that passes"
                                                                                        + " is shown."),
                                                              PlaytestProbe.bool(SUM_UP,
                                                                                 "If the sum-up of the session just"
                                                                                         + " over is shown."),
                                                              PlaytestProbe.bool(PAUSED,
                                                                                 "If the session is paused, on its"
                                                                                         + " panel, its keys or its"
                                                                                         + " options."),
                                                              PlaytestProbe.text(AIDS,
                                                                                 "Aids, volume and language chosen in"
                                                                                       + " the options: timing,"
                                                                                       + " paddle, volume, language."),
                                                              PlaytestProbe.text(UNITS,
                                                                                 "Units chosen in the options: wind,"
                                                                                        + " heights, temperatures."),
                                                              PlaytestProbe.text(DIFFICULTY,
                                                                                 "Difficulty chosen in the options,"
                                                                                                 + " of the next"
                                                                                                 + " session: arcade"
                                                                                                 + " or real."),
                                                              PlaytestProbe.number(LOG_ROWS,
                                                                                   "",
                                                                                   "Sessions in the log of the game in"
                                                                                       + " progress."),
                                                              PlaytestProbe.number(LOG_WAVES,
                                                                                   "",
                                                                                   "Waves caught in the sessions of the"
                                                                                       + " log."));

    /** The probes of a run. */
    private static final List<PlaytestProbe> PROBES = createProbes();

    /**
     * Get the name of the probe of the state of a kind of equipment.
     * 
     * @param kind The kind.
     * @return The name.
     */
    static String getGearProbe(GearKind kind)
    {
        return kind.name().toLowerCase(Locale.ROOT) + "_state";
    }

    /**
     * Get the name of the probe of a skill.
     * 
     * @param skill The skill.
     * @return The name.
     */
    static String getSkillProbe(Skill skill)
    {
        return "skill_" + skill.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Add the probes of the equipment and of the skills to those of the game.
     * 
     * @return The probes.
     */
    private static List<PlaytestProbe> createProbes()
    {
        final List<PlaytestProbe> probes = new ArrayList<>(COMMON);
        for (final GearKind kind : GearKind.values())
        {
            probes.add(PlaytestProbe.number(getGearProbe(kind),
                                            "",
                                            "State of the "
                                                + kind.name().toLowerCase(Locale.ROOT)
                                                + " of the player, in the session or chosen"
                                                + " for the next one, from 0 to 1, -1 without one."));
        }
        for (final Skill skill : Skill.values())
        {
            probes.add(PlaytestProbe.number(getSkillProbe(skill),
                                            "",
                                            "Skill of the player in "
                                                + skill.name().toLowerCase(Locale.ROOT)
                                                + ", learned so far in the session or of the game in progress, from 0"
                                                + " to 1."));
        }
        probes.add(PlaytestProbe.number(SURF_LEVEL,
                                        "",
                                        "Technical level of the same skills, that opens the manoeuvres, from 0 to 1."));
        probes.add(PlaytestProbe.number(PLAYER_BREATH, "", "Breath of the player, in points."));
        probes.add(PlaytestProbe.bool(HAS_BOARD, "If the player has its board, or else swims."));
        return List.copyOf(probes);
    }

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
        final String level = context.level().path();
        if (!LEVEL.equals(level) && !MENU.equals(level) && !RESTART.equals(level))
        {
            throw new IllegalArgumentException("The game plays only " + LEVEL + ", " + MENU + " and " + RESTART + ": "
                                               + level);
        }
        final Resources resources = Game.createResources();
        final InputState input = Controls.create(resources);
        final PlaytestStorage storage = RESTART.equals(level) ? new PlaytestStorage() : null;
        return new FirstSceneRun(() -> new Play(resources,
                                                context.backend().getTextureStore(),
                                                Strings.load(resources, Strings.REFERENCE),
                                                input,
                                                createFlow(level, storage)),
                                 input,
                                 new FirstScenePicture(context.backend()),
                                 storage);
    }

    /**
     * Create the flow of a level.
     * 
     * @param level The level key.
     * @param storage The storage of the game, <code>null</code> without any.
     * @return The flow.
     */
    private static Flow createFlow(String level, PlaytestStorage storage)
    {
        final Log log = new Log();
        final Flow flow;
        if (storage == null)
        {
            flow = new Flow();
        }
        else
        {
            final SaveStore store = new SaveStore(storage.open(), SaveSlot.READ_LIMIT);
            flow = new Flow(Settings.open(store, log), SaveSlot.open(store, log));
        }
        if (LEVEL.equals(level))
        {
            flow.ask(FlowMove.QUICK_SESSION);
            flow.ask(FlowMove.QUICK_START);
        }
        return flow;
    }
}
