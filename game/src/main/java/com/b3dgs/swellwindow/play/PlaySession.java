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

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.PaceTuning;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerReport;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.gear.GearEvent;
import com.b3dgs.swellwindow.gear.GearTuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.log.LogTally;
import com.b3dgs.swellwindow.others.OtherMemory;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.Overlay;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCue;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * A session being played (REQ-17), from the sand to its end. The player asks to end it, which is confirmed while the
 * beach waits, or leaves the beach by the dune; or its energy runs out or its board breaks: it can then come back to
 * the sand, for a time that follows its distance, where a line says why the session ends. Rest does not take that end
 * back.
 */
public final class PlaySession implements AutoCloseable
{
    /** Time under which nothing is left, over the rounding, in seconds. */
    private static final double SHORT = 1.0E-6;

    /** The beach. */
    private final FirstScene scene;
    /** What the session was at its start. */
    private final CareerSession start;
    /** The flow, for the options. */
    private final Flow flow;
    /** What to draw with. */
    private final ScreenArt art;
    /** The input of the player. */
    private final InputState input;
    /** If the session is the only one of the day. */
    private final boolean once;
    /** The button and the line of the end. */
    private final PlayNotice notice;
    /** What the log keeps of the session. */
    private final LogTally tally = new LogTally();
    /** The way out by the dune. */
    private final PlayDune dune = new PlayDune();
    /** The number of rides counted for the log. */
    private int counted;
    /** The pause, <code>null</code> while the session plays. */
    private PlayPause pause;
    /** Time left to a player who cannot go on to come back to the sand, in seconds. */
    private double way = ScreenTuning.SCREEN_TIRED_SECONDS;
    /** Time left to the line that says why the session ends, in seconds. */
    private double line = ScreenTuning.SCREEN_END_SECONDS;
    /** Why the session ends: the player asks for it, unless it cannot go on. */
    private LogEnd end = LogEnd.ASKED;
    /** The number of events of the equipment the player was told. */
    private int told;
    /** Time left to the last one, in seconds. */
    private double telling;
    /** If the session is over. */
    private boolean ended;

    /**
     * Start to play a session.
     * 
     * @param scene The beach of the session at its start, closed with this.
     * @param start The session.
     * @param flow The flow, whose options the player can change in the pause.
     * @param art What to draw with, not closed with this.
     * @param input The input of the player, advanced before each update.
     * @param once <code>true</code> if there is no other session in the day.
     */
    PlaySession(FirstScene scene, CareerSession start, Flow flow, ScreenArt art, InputState input, boolean once)
    {
        super();
        this.scene = scene;
        this.start = start;
        this.flow = flow;
        this.art = art;
        this.input = input;
        this.once = once;
        notice = new PlayNotice(art);
        scene.getButtons().allowPause();
        if (getKept().filter(career -> career.getLog().entries().isEmpty()).isPresent())
        {
            scene.getPlayer().getOthers().getMemory().welcome();
        }
    }

    /**
     * Get the game the session belongs to.
     * 
     * @return The game, empty for a quick session.
     */
    private Optional<Career> getKept()
    {
        return flow.getCareer().filter(career -> career.getSession().isPresent());
    }

    /**
     * Play a step, until the session is over. The beach waits during the pause.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        if (pause != null)
        {
            pause.update(stepSeconds);
            choose();
            answer();
        }
        else if (input.wasPressed(Controls.QUIT))
        {
            ask();
        }
        else
        {
            scene.update(stepSeconds);
            tally.update(scene.isInWater() ? stepSeconds : 0.0, scene.getSurfer().getLastPass());
            countRides();
            tire(stepSeconds);
            walkOut(stepSeconds);
            show(stepSeconds);
            if (scene.getButtons().wasPausePressed())
            {
                ask();
            }
        }
    }

    /**
     * Add the rides just over to the log (REQ-18), each once.
     */
    private void countRides()
    {
        final List<RideRecord> rides = scene.getSurfer().getRides().getRecords();
        rides.subList(counted, rides.size()).forEach(tally::add);
        counted = rides.size();
    }

    /**
     * Follow the way out by the dune, that ends the session as the player asks in the pause.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void walkOut(double stepSeconds)
    {
        dune.update(stepSeconds, scene.getSurfer(), scene.getLookout().isOpen());
        if (dune.isLeft() && !isOver())
        {
            art.tell(ScreenCue.CHOOSE);
            ended = true;
        }
    }

    /**
     * Show what is over the beach. The way out hides the other lines, that wait for the player to walk back.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void show(double stepSeconds)
    {
        final boolean button = scene.getButtons().isPauseShown();
        notice.setEye(scene.getButtons().isLookShown());
        if (dune.isNear() && !isOver())
        {
            notice.showLeaving(button, getReason(), dune.getPart());
        }
        else
        {
            notice.show(button, getLine(stepSeconds));
        }
    }

    /**
     * Pause the session, or end it at once if the line already says so.
     */
    private void ask()
    {
        if (isOver())
        {
            ended = true;
        }
        else
        {
            art.tell(ScreenCue.CHOOSE);
            pause();
        }
    }

    /**
     * Pause the session, for the player or because it looks elsewhere. One that is paused or over stays as it is. The
     * options of the pause show the view of the last ride.
     */
    void pause()
    {
        if (!isWaiting() && !isOver())
        {
            flow.getSettings().setRideView(scene.getPlayer().getFront().getOption());
            final boolean keyboard = !scene.getButtons().isTouch();
            pause = new PlayPause(art,
                                  flow,
                                  new ScreenInput(input),
                                  scene.getSurfer().getEnergy().getTraining(),
                                  getReason(),
                                  keyboard);
            scene.pause();
        }
    }

    /**
     * Take the options the player changed in the pause.
     */
    private void choose()
    {
        if (pause.takeChosen())
        {
            scene.getPlayer().follow(flow.getSettings());
            scene.rewrite();
            notice.rewrite();
        }
    }

    /**
     * Get what the end of the session changes.
     * 
     * @return The end of the key of its text.
     */
    private String getReason()
    {
        final String only = getCount().isShort() ? "short" : "once";
        return once ? only : "menu";
    }

    /**
     * Do what the player answers, if it does.
     */
    private void answer()
    {
        if (pause.isAnswered())
        {
            ended = pause.isEnding();
            pause.close();
            pause = null;
        }
    }

    /**
     * Follow the endurance: once out of it, the way back to the sand, then the line.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void tire(double stepSeconds)
    {
        final LogEnd found = scene.isExhausted() ? LogEnd.EXHAUSTED : getGearEnd();
        if (end == LogEnd.ASKED && found != LogEnd.ASKED)
        {
            end = found;
            final Surfer surfer = scene.getSurfer();
            way = getWayBack(surfer, scene.getBeach().waterline(surfer.getX(), scene.getTide()));
        }
        if (isOver())
        {
            line -= stepSeconds;
            ended = line <= 0.0;
        }
        else if (end != LogEnd.ASKED)
        {
            final boolean ashore = scene.getSurfer().getState().isOnFeet();
            way = ashore ? 0.0 : way - stepSeconds;
            if (isOver() && !ashore)
            {
                // its hint to come back to the sand is out of date
                scene.setOverlay(Overlay.NONE);
            }
        }
    }

    /**
     * Get why the equipment ends the session.
     * 
     * @return The end, {@link LogEnd#ASKED} if it does not.
     */
    private LogEnd getGearEnd()
    {
        return scene.getSurfer().getGear().isBroken() ? LogEnd.BROKEN : LogEnd.ASKED;
    }

    /**
     * Get the line to show: why the session ends, or what happened to the equipment, one event after the other.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @return The key of its text, empty for none.
     */
    private String getLine(double stepSeconds)
    {
        final List<GearEvent> events = scene.getSurfer().getGear().getEvents();
        telling = Math.max(0.0, telling - stepSeconds);
        if (telling < SHORT && told < events.size())
        {
            told++;
            telling = GearTuning.TOLD_SECONDS;
        }
        String key = "";
        if (isOver())
        {
            key = "session." + ScreenTexts.id(end);
        }
        else if (telling >= SHORT)
        {
            key = "gear-event." + ScreenTexts.id(events.get(told - 1));
        }
        return key;
    }

    /**
     * Get the time an exhausted player has to come back to the sand: the one of the straight way at its speed, with a
     * margin.
     * 
     * @param surfer The player.
     * @param sand The distance of the edge of the water from the shoreline in front of it, in meters.
     * @return The time, in seconds.
     */
    static double getWayBack(Surfer surfer, double sand)
    {
        final double speed = surfer.getPaddleSpeed() * EnergyTuning.ENERGY_EXHAUSTED_SPEED;
        return Curve.clamp(PaceTuning.SCREEN_TIRED_MARGIN * (surfer.getY() - sand) / speed,
                           ScreenTuning.SCREEN_TIRED_SECONDS,
                           PaceTuning.SCREEN_TIRED_SECONDS_MAX);
    }

    /**
     * Check if the line that says why the session ends is there.
     * 
     * @return <code>true</code> for a player who cannot go on, on the sand or too late for it.
     */
    private boolean isOver()
    {
        return way <= 0.0;
    }

    /**
     * Draw the session.
     * 
     * @param frame The frame to fill, empty.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    void render(CommandBuffer frame, double alpha)
    {
        // the beach that waits stays as it is
        scene.render(frame, isWaiting() ? 1.0 : alpha);
        if (pause == null)
        {
            notice.render(frame);
        }
        else
        {
            pause.render(frame);
        }
    }

    /**
     * Check if the beach waits.
     * 
     * @return <code>true</code> during the pause and once the session is over.
     */
    private boolean isWaiting()
    {
        return ended || pause != null;
    }

    /**
     * Check if the session is over.
     * 
     * @return <code>true</code> if over.
     */
    boolean isEnded()
    {
        return ended;
    }

    /**
     * End the session in the flow, which saves it.
     * 
     * @return What to tell the player of it.
     */
    CareerReport finish()
    {
        final Optional<Career> kept = getKept();
        final LogCount count = getCount();
        final Map<Manoeuvre, Integer> moves = tally.getMoves();
        final Surfer surfer = scene.getSurfer();
        final OtherMemory memory = scene.getPlayer().getOthers().getMemory();
        flow.remember(memory.getGrudges());
        flow.endSession(getCost(), count, surfer.getGear().getSet(), surfer.getEnergy().getTraining().getLearned());
        return kept.map(career -> CareerReport.of(career, count, moves))
                   .orElseGet(() -> CareerReport.ofQuick(count, moves))
                   .with(memory.getManners());
    }

    /**
     * Get what the session cost so far.
     * 
     * @return The time played, and the endurance spent less what came back, as a part of the tank.
     */
    CareerCost getCost()
    {
        final double spent = start.energy() - scene.getSurfer().getEnergy().getEndurance().getLevel();
        return new CareerCost(scene.getTime(), Curve.clamp(spent / start.tank(), 0.0, 1.0));
    }

    /**
     * Get what the log keeps of the session so far.
     * 
     * @return The count.
     */
    public LogCount getCount()
    {
        final double left = scene.getSurfer().getEnergy().getEndurance().getLevel() / start.tank();
        return tally.count(Curve.clamp(left, 0.0, 1.0), end);
    }

    /**
     * Get what counts the session for the log, for what plays a ride to add it.
     * 
     * @return The tally.
     */
    public LogTally getTally()
    {
        return tally;
    }

    /**
     * Get the beach.
     * 
     * @return The beach.
     */
    FirstScene getScene()
    {
        return scene;
    }

    /**
     * Get the pause.
     * 
     * @return The pause, empty while the session plays.
     */
    Optional<PlayPause> getPause()
    {
        return Optional.ofNullable(pause);
    }

    /**
     * Get the button and the line of the end.
     * 
     * @return The notice.
     */
    PlayNotice getNotice()
    {
        return notice;
    }

    @Override
    public void close()
    {
        if (pause != null)
        {
            pause.close();
        }
        scene.close();
    }
}
