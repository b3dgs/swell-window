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
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

import com.b3dgs.lionengine.editor.PlaytestProbe;
import com.b3dgs.lionengine.editor.PlaytestRun;
import com.b3dgs.lionengine.editor.PlaytestValues;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.Career;
import com.b3dgs.swellwindow.Energy;
import com.b3dgs.swellwindow.FirstScene;
import com.b3dgs.swellwindow.Flow;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.LogBook;
import com.b3dgs.swellwindow.LogTotal;
import com.b3dgs.swellwindow.PaddleResult;
import com.b3dgs.swellwindow.Play;
import com.b3dgs.swellwindow.Ride;
import com.b3dgs.swellwindow.RideRecord;
import com.b3dgs.swellwindow.Sky;
import com.b3dgs.swellwindow.Surfer;
import com.b3dgs.swellwindow.SurferRides;
import com.b3dgs.swellwindow.TakeOff;
import com.b3dgs.swellwindow.TimedAction;
import com.b3dgs.swellwindow.Units;

/**
 * A run of the game: the probes of the beach read the one shown, behind the screens or of the session. When the player
 * leaves the game the run ends, or the game starts again over the same storage if the run has one.
 */
final class FirstSceneRun implements PlaytestRun
{
    /** The cursor without any timed action. */
    private static final Double NO_GAUGE = Double.valueOf(-1.0);
    /** The time and the way without any ride. */
    private static final Double NO_RIDE = Double.valueOf(0.0);
    /** The day without a game in progress. */
    private static final Integer NO_DAY = Integer.valueOf(-1);

    /** The probes to give. */
    private final List<PlaytestProbe> probes;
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
     * @param probes The probes to give.
     * @param start Starts the game, on its first screen.
     * @param input The input of its player.
     * @param backend The renderer of the pictures.
     * @param storage The storage of the game when it starts again, closed with this, <code>null</code> for a run that
     *            ends when the player leaves the game.
     */
    FirstSceneRun(List<PlaytestProbe> probes,
                  Supplier<Play> start,
                  InputState input,
                  RenderBackend backend,
                  PlaytestStorage storage)
    {
        this.probes = probes;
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
        for (final PlaytestProbe probe : probes)
        {
            final String name = probe.name();
            final Object value = getValue(name);
            switch (value)
            {
                case final Number number -> values.number(name, number.doubleValue());
                case final Boolean flag -> values.flag(name, flag.booleanValue());
                default -> values.text(name, value.toString());
            }
        }
    }

    /**
     * Get the value of a probe.
     * 
     * @param probe The name of the probe.
     * @return The value: a number, a boolean or a text, as the probe is declared.
     */
    private Object getValue(String probe)
    {
        final FirstScene scene = play.getScene();
        return switch (probe)
        {
            case FirstScenePlaytest.STEPS -> Long.valueOf(scene.getSteps());
            case FirstScenePlaytest.TIME -> Double.valueOf(scene.getTime());
            case FirstScenePlaytest.TIDE -> Double.valueOf(scene.getTide());
            case FirstScenePlaytest.SWELL_LINES -> Integer.valueOf(scene.getSwellLines());
            case FirstScenePlaytest.BREAKING -> Integer.valueOf(scene.getBreaking());
            case FirstScenePlaytest.GULLS, FirstScenePlaytest.BIRDS, FirstScenePlaytest.DOLPHINS,
                 FirstScenePlaytest.SKY, FirstScenePlaytest.FOG, FirstScenePlaytest.HAZE_SEA,
                 FirstScenePlaytest.HAZE_LAND, FirstScenePlaytest.RAIN -> getAmbianceValue(probe);
            case FirstScenePlaytest.ZOOM -> Double.valueOf(scene.getZoom());
            case FirstScenePlaytest.PASSES -> Integer.valueOf(passes);
            case FirstScenePlaytest.SCREEN, FirstScenePlaytest.DAY, FirstScenePlaytest.SURFED,
                 FirstScenePlaytest.QUESTION, FirstScenePlaytest.UNITS, FirstScenePlaytest.DIFFICULTY,
                 FirstScenePlaytest.LOG_ROWS, FirstScenePlaytest.LOG_WAVES -> getFlowValue(probe);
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
     * Get the value of a probe of the sky or of the life of the beach.
     * 
     * @param probe The name of the probe, one of the sky or of the life.
     * @return The name of the sky, a strength from 0 to 1, or the number of animals in the view.
     */
    private Object getAmbianceValue(String probe)
    {
        final Sky sky = play.getSky();
        return switch (probe)
        {
            case FirstScenePlaytest.SKY -> sky.kind().name().toLowerCase(Locale.ROOT);
            case FirstScenePlaytest.FOG -> Double.valueOf(sky.fog());
            case FirstScenePlaytest.HAZE_SEA -> Double.valueOf(sky.seaHaze());
            case FirstScenePlaytest.HAZE_LAND -> Double.valueOf(sky.landHaze());
            case FirstScenePlaytest.RAIN -> Double.valueOf(sky.rain());
            default -> Integer.valueOf(getLifeValue(probe));
        };
    }

    /**
     * Get the value of a probe of the energies.
     * 
     * @param probe The name of the probe, one of the energies.
     * @return The energy, in points.
     */
    private double getEnergyValue(String probe)
    {
        final Energy energy = play.getScene().getSurfer().getEnergy();
        return switch (probe)
        {
            case FirstScenePlaytest.PLAYER_ENERGY -> energy.getEndurance().getLevel();
            case FirstScenePlaytest.PLAYER_MARK -> energy.getEndurance().getMark();
            case FirstScenePlaytest.PLAYER_BURST -> energy.getBurst().getLevel();
            default -> energy.getBurst().getMark();
        };
    }

    /**
     * Get the value of a probe of the rides.
     * 
     * @param probe The name of the probe, one of the rides.
     * @return The value.
     */
    private Object getRideValue(String probe)
    {
        final Optional<Ride> ride = play.getScene().getSurfer().getRides().getRide();
        final List<RideRecord> rides = play.getScene().getSurfer().getRides().getRecords();
        final Optional<RideRecord> over = rides.isEmpty() ? Optional.empty() : Optional.of(rides.getLast());
        return switch (probe)
        {
            case FirstScenePlaytest.RIDES -> Integer.valueOf(rides.size());
            case FirstScenePlaytest.RIDE_VIEW -> play.getScene().isFront() ? "front" : "above";
            case FirstScenePlaytest.RIDE_SECONDS -> ride.map(Ride::getTime)
                                                        .or(() -> over.map(RideRecord::duration))
                                                        .orElse(NO_RIDE);
            default -> ride.map(Ride::getLength).or(() -> over.map(RideRecord::length)).orElse(NO_RIDE);
        };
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
            case FirstScenePlaytest.DIFFICULTY ->
                flow.getSettings().getDifficulty().name().toLowerCase(Locale.ROOT);
            case FirstScenePlaytest.LOG_ROWS -> Integer.valueOf(getTotal(flow).sessions());
            case FirstScenePlaytest.LOG_WAVES -> Integer.valueOf(getTotal(flow).waves().count());
            default -> Boolean.valueOf(play.isQuestionAsked());
        };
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
            case FirstScenePlaytest.PLAYER_ENERGY, FirstScenePlaytest.PLAYER_MARK, FirstScenePlaytest.PLAYER_BURST,
                 FirstScenePlaytest.PLAYER_BURST_MARK ->
                Double.valueOf(getEnergyValue(probe));
            case FirstScenePlaytest.PLAYER_COMFORT -> Double.valueOf(surfer.getComfort().getValue());
            case FirstScenePlaytest.RIDES, FirstScenePlaytest.RIDE_SECONDS, FirstScenePlaytest.RIDE_LENGTH,
                 FirstScenePlaytest.RIDE_VIEW ->
                getRideValue(probe);
            case FirstScenePlaytest.GAUGE -> getGauge(surfer).map(TimedAction::getCursor).orElse(NO_GAUGE);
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
        if (storage != null)
        {
            storage.close();
        }
    }
}
