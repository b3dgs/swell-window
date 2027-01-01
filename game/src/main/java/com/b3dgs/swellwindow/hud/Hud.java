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
package com.b3dgs.swellwindow.hud;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.input.ThumbStick;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.scene.Overlay;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;

/**
 * The interface of the session, while the player is in the water: the timed action of the wave that comes next to the
 * player, the gauges of its energies, of its breath and of its comfort at the bottom left, a hint the first time, and
 * the buttons of a touch screen. On the sand, only an arrow over the player at the start, and the way to the sea in the
 * first session of a game. The times of the session, the compass and, without a touch screen, the conditions are there
 * on both. It reads the scene after each step, and is composed again only when something on it changed.
 */
public final class Hud implements Overlay
{
    /** The drawing. */
    private final HudPainter painter;
    /** The timed action. */
    private final HudTimed timed = new HudTimed();
    /** The two energies. */
    private final HudEnergy energy = new HudEnergy();
    /** The breath. */
    private final HudBreath breath = new HudBreath();
    /** The comfort. */
    private final HudComfort comfort = new HudComfort();
    /** The hints. */
    private final HudHints hints = new HudHints();
    /** The gauge drawn, <code>null</code> for none. */
    private HudGauge gauge;
    /** What is told beside the player or at an edge, <code>null</code> for none. */
    private HudCue cue;
    /** If the stick under a thumb is drawn. */
    private boolean led;
    /** The column of its middle, in pixels. */
    private int stickX;
    /** The row of its middle, in pixels. */
    private int stickY;
    /** The ways to other peaks. */
    private List<HudCue> peaks = List.of();
    /** The other parts drawn, <code>null</code> for none. */
    private HudCorner corner;
    /** Gives the time of the device. */
    private Supplier<LocalTime> now = () -> LocalTime.MIDNIGHT;
    /** The time played, in seconds. */
    private double played;
    /** The times shown, <code>null</code> before the first step. */
    private HudClock clock;
    /** The compass shown, <code>null</code> before the first step. */
    private HudCompass compass;
    /** The conditions shown, <code>null</code> before the first step and on a touch screen, for its buttons. */
    private HudConditions conditions;

    /**
     * Create an interface that shows nothing yet.
     * 
     * @param art What to draw with, the one of the screens, not closed with the interface.
     */
    public Hud(ScreenArt art)
    {
        super();
        painter = new HudPainter(art);
    }

    /**
     * Tell the player the way to the sea and what the compass is: it is its first session in the game.
     */
    public void welcome()
    {
        hints.welcome();
    }

    @Override
    public void update(double stepSeconds, FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final HudGauge lastGauge = gauge;
        final HudCorner lastCorner = corner;
        final HudCue lastCue = cue;
        final List<HudCue> lastPeaks = peaks;
        played = scene.getTime();
        tell();
        tellSea(scene);
        lead(scene);
        timed.update(stepSeconds, surfer);
        hints.follow(stepSeconds, surfer.getRides());
        energy.update(stepSeconds, surfer);
        breath.update(stepSeconds, surfer);
        comfort.update(stepSeconds, surfer);
        gauge = null;
        cue = null;
        peaks = List.of();
        if (scene.isInWater())
        {
            hints.update(stepSeconds, scene);
            // a foam to ride is told before the dive under it, that a press for it puts aside
            gauge = HudCue.isFoamCalled(scene) ? null : timed.getGauge(place(scene)).orElse(null);
            // the gauge takes the same place, and tells more
            cue = gauge == null ? HudCue.of(scene) : null;
            peaks = HudCue.ofPeaks(scene, cue);
        }
        else
        {
            hints.land(stepSeconds, scene);
            cue = scene.getLookout().isOpen() ? null : HudCue.ofStart(scene);
        }
        corner = getCorner(scene, lastCorner);
        if (!Optional.ofNullable(corner).equals(Optional.ofNullable(lastCorner)))
        {
            painter.compose(corner);
        }
        if (!Optional.ofNullable(gauge).equals(Optional.ofNullable(lastGauge)))
        {
            painter.compose(gauge);
        }
        if (!Optional.ofNullable(cue).equals(Optional.ofNullable(lastCue)) || !peaks.equals(lastPeaks))
        {
            painter.compose(cue, peaks);
        }
    }

    /**
     * Set what gives the time of the device of the player.
     * 
     * @param now Gives the time, midnight for ever by default. It is only shown.
     */
    public void setTime(Supplier<LocalTime> now)
    {
        this.now = now;
    }

    /**
     * Follow the times. That of the device goes on in the pause too, where the beach does not.
     */
    private void tell()
    {
        final HudClock times = HudClock.of(played, now.get());
        if (!times.equals(clock))
        {
            clock = times;
            painter.compose(times);
        }
    }

    /**
     * Follow the wind, the waves and the tide.
     * 
     * @param scene The scene.
     */
    private void tellSea(FirstScene scene)
    {
        final HudCompass turned = HudCompass.of(scene);
        if (!turned.equals(compass))
        {
            compass = turned;
            painter.getSea().compose(compass);
        }
        // fingers need the room, but not for the spot seen from the sand, where they tell what is seen
        final boolean hidden = scene.getButtons().isTouch() && !scene.getLookout().isShown();
        final HudConditions told = hidden ? null : HudConditions.of(scene);
        if (!Optional.ofNullable(told).equals(Optional.ofNullable(conditions)))
        {
            conditions = told;
            painter.getSea().compose(conditions);
        }
    }

    /**
     * Follow the stick under the thumb that leads, which looks along the coast in the lookout instead.
     * 
     * @param scene The scene.
     */
    private void lead(FirstScene scene)
    {
        final ThumbStick stick = scene.getButtons().getStick();
        final boolean held = stick.isHeld() && !scene.getLookout().isOpen();
        final int x = (int) Math.round(stick.getX());
        final int y = (int) Math.round(stick.getY());
        if (held != led || held && (x != stickX || y != stickY))
        {
            led = held;
            stickX = x;
            stickY = y;
            painter.compose(held, x, y);
        }
    }

    @Override
    public void rewrite()
    {
        painter.getSea().compose(compass);
        painter.getSea().compose(conditions);
        painter.compose(corner);
        painter.compose(gauge);
        painter.compose(cue, peaks);
    }

    /**
     * Get the other parts to draw.
     * 
     * @param scene The scene.
     * @param last The parts drawn before, <code>null</code> for none.
     * @return The parts, <code>null</code> for none.
     */
    private HudCorner getCorner(FirstScene scene, HudCorner last)
    {
        final HudCorner next;
        // a ride in the foam ends on the sand: it is told there too
        if (scene.isInWater() || hints.getRide().isPresent())
        {
            next = HudCorner.of(energy, breath, comfort, hints, scene, last);
        }
        else
        {
            next = hints.getShown().map(HudCorner::alone).orElse(null);
        }
        return next;
    }

    /**
     * Get the place of the gauge.
     * 
     * @param scene The scene.
     * @return The place, next to the player.
     */
    private static ScreenArea place(FirstScene scene)
    {
        return HudGauge.place(scene);
    }

    @Override
    public void accept(CommandBuffer commands)
    {
        if (clock != null)
        {
            tell();
        }
        painter.render(commands);
    }

    /**
     * Get the gauge drawn.
     * 
     * @return The gauge, empty for none.
     */
    public Optional<HudGauge> getGauge()
    {
        return Optional.ofNullable(gauge);
    }

    /**
     * Get what is told beside the player or at an edge.
     * 
     * @return The cue, empty for none.
     */
    public Optional<HudCue> getCue()
    {
        return Optional.ofNullable(cue);
    }

    /**
     * Get the ways to other peaks that are told.
     * 
     * @return The ways, one on each side at most.
     */
    public List<HudCue> getPeaks()
    {
        return peaks;
    }

    /**
     * Get the other parts drawn.
     * 
     * @return The parts, empty for none.
     */
    public Optional<HudCorner> getCorner()
    {
        return Optional.ofNullable(corner);
    }

    /**
     * Get the times shown.
     * 
     * @return The times, empty before the first step.
     */
    public Optional<HudClock> getClock()
    {
        return Optional.ofNullable(clock);
    }

    /**
     * Get the compass shown.
     * 
     * @return The compass, empty before the first step.
     */
    Optional<HudCompass> getCompass()
    {
        return Optional.ofNullable(compass);
    }

    /**
     * Get the conditions shown.
     * 
     * @return The conditions, empty before the first step and on a touch screen.
     */
    Optional<HudConditions> getConditions()
    {
        return Optional.ofNullable(conditions);
    }

    /**
     * Get the drawing.
     * 
     * @return The drawing.
     */
    public HudPainter getPainter()
    {
        return painter;
    }
}
