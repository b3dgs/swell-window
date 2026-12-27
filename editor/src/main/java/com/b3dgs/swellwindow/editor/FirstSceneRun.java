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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.b3dgs.lionengine.editor.PlaytestRun;
import com.b3dgs.lionengine.editor.PlaytestValues;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogTotal;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.play.Play;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.weather.Sky;

/**
 * A run of the game: the probes of the beach read the one shown, behind the screens or of the session. When the player
 * leaves the game the run ends, or the game starts again over the same storage if the run has one.
 */
final class FirstSceneRun implements PlaytestRun
{
    /** Name without anything to name. */
    private static final String NONE = "none";
    /** State of a piece of equipment the player does not have. */
    private static final Double NO_GEAR = Double.valueOf(-1.0);
    /** The cursor without any timed action. */
    private static final Double NO_GAUGE = Double.valueOf(-1.0);
    /** The time and the way without any ride. */
    private static final Double NO_RIDE = Double.valueOf(0.0);
    /** The manoeuvres without any ride. */
    private static final Integer NO_MOVE = Integer.valueOf(0);
    /** The day without a game in progress. */
    private static final Integer NO_DAY = Integer.valueOf(-1);

    /** Starts the game, on its first screen. */
    private final Supplier<Play> start;
    /** The storage of the game when it starts again, <code>null</code> for a run that ends. */
    private final PlaytestStorage storage;
    /** The input of the player. */
    private final InputState input;
    /** The renderer of the pictures. */
    private final RenderBackend backend;
    /** The game. */
    private Play play;
    /** The last wave met. */
    private Optional<PaddleResult> last = Optional.empty();
    /** The waves passed. */
    private int passes;
    /** If the player left the game. */
    private boolean ended;

    /**
     * Create a run.
     * 
     * @param start Starts the game, on its first screen.
     * @param input The input of its player.
     * @param backend The renderer of the pictures.
     * @param storage The storage of the game when it starts again, closed with this, <code>null</code> for a run that
     *            ends when the player leaves the game.
     */
    FirstSceneRun(Supplier<Play> start,
                  InputState input,
                  RenderBackend backend,
                  PlaytestStorage storage)
    {
        this.start = start;
        this.storage = storage;
        play = start.get();
        this.input = input;
        this.backend = backend;
    }

    @Override
    public void step(ActionFrame actions)
    {
        input.advance(actions);
        play.update(1.0 / Game.RATE);
        if (play.isQuitAsked())
        {
            leave();
        }
        final Optional<PaddleResult> pass = play.getScene().getSurfer().getLastPass();
        if (!pass.equals(last) && pass.filter(PaddleResult::isPassed).isPresent())
        {
            passes++;
        }
        last = pass;
    }

    /**
     * Do what the player asks when it leaves the game.
     */
    private void leave()
    {
        if (storage == null)
        {
            ended = true;
        }
        else
        {
            play.close();
            play = start.get();
        }
    }

    @Override
    public void read(PlaytestValues values)
    {
        final FirstScene scene = play.getScene();
        values.number(FirstScenePlaytest.STEPS, (double) scene.getSteps());
        values.number(FirstScenePlaytest.TIME, scene.getTime());
        values.number(FirstScenePlaytest.TIDE, scene.getTide());
        values.number(FirstScenePlaytest.SWELL_LINES, scene.getSwellLines());
        values.number(FirstScenePlaytest.BREAKING, scene.getBreaking());
        values.number(FirstScenePlaytest.GULLS, scene.getGulls());
        values.number(FirstScenePlaytest.BIRDS, scene.getBirds());
        values.number(FirstScenePlaytest.DOLPHINS, scene.getDolphins());
        values.number(FirstScenePlaytest.ZOOM, scene.getZoom());
        values.number(FirstScenePlaytest.PASSES, passes);
        readPlayer(values, scene.getSurfer());
        readGear(values, scene.getSurfer().getGear());
        readSkills(values, scene.getSurfer().getEnergy().getTraining());
        readRides(values, scene);
        readFlow(values);
        readSky(values, play.getSky());
    }

    /**
     * Write the probes of the sky.
     * 
     * @param values The values to write.
     * @param sky The sky shown.
     */
    private static void readSky(PlaytestValues values, Sky sky)
    {
        values.text(FirstScenePlaytest.SKY, sky.kind().name().toLowerCase(Locale.ROOT));
        values.number(FirstScenePlaytest.FOG, sky.fog());
        values.number(FirstScenePlaytest.HAZE_SEA, sky.seaHaze());
        values.number(FirstScenePlaytest.HAZE_LAND, sky.landHaze());
        values.number(FirstScenePlaytest.RAIN, sky.rain());
    }

    /**
     * Write the probes of the player.
     * 
     * @param values The values to write.
     * @param surfer The player.
     */
    private static void readPlayer(PlaytestValues values, Surfer surfer)
    {
        final Energy energy = surfer.getEnergy();
        values.number(FirstScenePlaytest.PLAYER_X, surfer.getX());
        values.number(FirstScenePlaytest.PLAYER_Y, surfer.getY());
        values.number(FirstScenePlaytest.PLAYER_STATE, surfer.getState().ordinal());
        values.number(FirstScenePlaytest.PLAYER_FACING, surfer.getFacing().ordinal());
        values.number(FirstScenePlaytest.PLAYER_ENERGY, energy.getEndurance().getLevel());
        values.number(FirstScenePlaytest.PLAYER_MARK, energy.getEndurance().getMark());
        values.number(FirstScenePlaytest.PLAYER_BURST, energy.getBurst().getLevel());
        values.number(FirstScenePlaytest.PLAYER_BURST_MARK, energy.getBurst().getMark());
        values.number(FirstScenePlaytest.PLAYER_BREATH, energy.getBreath().getLevel());
        values.number(FirstScenePlaytest.PLAYER_COMFORT, surfer.getComfort().getValue());
        values.number(FirstScenePlaytest.GAUGE,
                      getGauge(surfer).map(TimedAction::getCursor).orElse(NO_GAUGE).doubleValue());
    }

    /**
     * Write the probes of the equipment.
     * 
     * @param values The values to write.
     * @param gear The equipment of the player on the beach shown.
     */
    private void readGear(PlaytestValues values, GearUse gear)
    {
        final GearSet set = play.getFlow().getSession().isPresent() ? gear.getSet() : getOwned().orElse(gear.getSet());
        for (final GearKind kind : GearKind.values())
        {
            values.number(FirstScenePlaytest.getGearProbe(kind),
                          set.get(kind).map(GearItem::state).orElse(NO_GEAR).doubleValue());
        }
        values.flag(FirstScenePlaytest.HAS_BOARD, gear.hasBoard());
    }

    /**
     * Write the probes of the skills.
     * 
     * @param values The values to write.
     * @param training The skills of the player on the beach shown.
     */
    private void readSkills(PlaytestValues values, Training training)
    {
        final Flow flow = play.getFlow();
        final Skills learned = training.getLearned();
        final Skills skills = flow.getSession().isPresent() ? learned
                                                            : flow.getCareer()
                                                                  .map(career -> career.getCharacter().skills())
                                                                  .orElse(learned);
        for (final Skill skill : Skill.values())
        {
            values.number(FirstScenePlaytest.getSkillProbe(skill), skills.get(skill));
        }
        values.number(FirstScenePlaytest.SURF_LEVEL, skills.getLevel());
    }

    /**
     * Get the equipment chosen in the game in progress.
     * 
     * @return The equipment, empty without a game.
     */
    private Optional<GearSet> getOwned()
    {
        return play.getFlow().getCareer().map(career -> career.getGear().getSet());
    }

    /**
     * Write the probes of the rides.
     * 
     * @param values The values to write.
     * @param scene The beach.
     */
    private static void readRides(PlaytestValues values, FirstScene scene)
    {
        final Optional<Ride> ride = scene.getSurfer().getRides().getRide();
        final List<RideRecord> rides = scene.getSurfer().getRides().getRecords();
        final Optional<RideRecord> over = rides.isEmpty() ? Optional.empty() : Optional.of(rides.getLast());
        values.number(FirstScenePlaytest.RIDES, rides.size());
        values.number(FirstScenePlaytest.RIDE_SECONDS,
                      ride.map(Ride::getTime)
                          .or(() -> over.map(RideRecord::duration))
                          .orElse(NO_RIDE)
                          .doubleValue());
        values.number(FirstScenePlaytest.RIDE_LENGTH,
                      ride.map(Ride::getLength)
                          .or(() -> over.map(RideRecord::length))
                          .orElse(NO_RIDE)
                          .doubleValue());
        values.flag(FirstScenePlaytest.RIDE_FOAM, ride.filter(Ride::isInFoam).isPresent());
        values.flag(FirstScenePlaytest.RIDE_SWELL, ride.filter(Ride::isOnSwell).isPresent());
        values.text(FirstScenePlaytest.RIDE_END,
                    over.map(done -> done.end().name().toLowerCase(Locale.ROOT)).orElse(NONE));
        values.number(FirstScenePlaytest.RIDE_MOVES,
                      over.map(done -> Integer.valueOf(done.manoeuvres().size())).orElse(NO_MOVE).intValue());
        values.text(FirstScenePlaytest.RIDE_VIEW, scene.isFront() ? "front" : "above");
        values.flag(FirstScenePlaytest.LOOKOUT, scene.getLookout().isShown());
        values.number(FirstScenePlaytest.LOOKOUT_SIDE, scene.getLookout().getSide());
    }

    /**
     * Get the gauge the interface shows.
     * 
     * @param surfer The player.
     * @return The gauge of the wave it is on, or else of the one that comes, empty without any.
     */
    private static Optional<TimedAction> getGauge(Surfer surfer)
    {
        final SurferRides rides = surfer.getRides();
        return rides.getTakeOff()
                    .flatMap(TakeOff::getGauge)
                    .or(() -> rides.getRide().flatMap(Ride::getGauge))
                    .or(surfer::getGauge);
    }

    /**
     * Write the probes of the flow of the game.
     * 
     * @param values The values to write.
     */
    private void readFlow(PlaytestValues values)
    {
        final Flow flow = play.getFlow();
        final LogTotal total = getTotal(flow);
        values.text(FirstScenePlaytest.SCREEN, flow.getScreen().name().toLowerCase(Locale.ROOT));
        values.number(FirstScenePlaytest.DAY, flow.getCareer().map(Career::getDay).orElse(NO_DAY).intValue());
        values.flag(FirstScenePlaytest.SURFED, flow.getCareer().filter(Career::isSessionDone).isPresent());
        values.number(FirstScenePlaytest.MONEY,
                      flow.getCareer().map(career -> career.getCharacter().money()).orElse(NO_DAY).intValue());
        values.text(FirstScenePlaytest.BOARD,
                    flow.getCareer().map(career -> getBoard(career.getGear())).orElse(NONE));
        values.flag(FirstScenePlaytest.CLOCK, play.getScreens().getClock().isPresent());
        values.flag(FirstScenePlaytest.SUM_UP, play.getScreens().getSumUp().isPresent());
        values.flag(FirstScenePlaytest.PAUSED, play.isPaused());
        values.text(FirstScenePlaytest.AIDS, getAids(flow.getSettings()));
        values.text(FirstScenePlaytest.UNITS, getUnits(flow.getSettings().getUnits()));
        values.text(FirstScenePlaytest.DIFFICULTY,
                    flow.getSettings().getDifficulty().name().toLowerCase(Locale.ROOT));
        values.number(FirstScenePlaytest.LOG_ROWS, total.sessions());
        values.number(FirstScenePlaytest.LOG_WAVES, total.waves().count());
    }

    /**
     * Get the name of the board chosen.
     * 
     * @param gear The equipment.
     * @return The name, or that there is none.
     */
    private static String getBoard(Gear gear)
    {
        return gear.getSet().getBoard().map(board -> board.name().toLowerCase(Locale.ROOT)).orElse(NONE);
    }

    /**
     * Get the totals of the log.
     * 
     * @param flow The flow of the game.
     * @return The totals of the game in progress, or of an empty log without one.
     */
    private static LogTotal getTotal(Flow flow)
    {
        return flow.getCareer().map(Career::getLog).orElse(LogBook.EMPTY).getTotal();
    }

    /**
     * Get the names of choices.
     * 
     * @param choices The choices.
     * @return The names, in lower case, one after the other.
     */
    private static String join(Enum<?>... choices)
    {
        return Arrays.stream(choices)
                     .map(choice -> choice.name().toLowerCase(Locale.ROOT))
                     .collect(Collectors.joining(" "));
    }

    /**
     * Get the names of the aids, of the volume and of the language.
     * 
     * @param settings What is chosen in the options.
     * @return The names, in lower case.
     */
    private static String getAids(Settings settings)
    {
        return join(settings.getTiming(), settings.getPaddle(), settings.getVolume(), settings.getLanguage());
    }

    /**
     * Get the names of units.
     * 
     * @param units The units.
     * @return The names, in lower case.
     */
    private static String getUnits(Units units)
    {
        return join(units.wind(), units.height(), units.temperature());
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
        if (storage != null)
        {
            storage.close();
        }
    }
}
