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

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.life.Life;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The scene of the beach: the player on the beach of a day seen from above, from the day and the slot of a session, by
 * default {@link Tuning#VIEW_DAY} and {@link Tuning#VIEW_SLOT}, with its waves. The player walks, goes in the water and
 * paddles as its input asks, passes the broken waves or is taken by them, and the view follows, closer in the water.
 * The waves come at real speed; the {@link SlotWaves} give the time of the session, which moves the tide and the wind
 * as fast as the clock in a set and {@link Tuning#CALENDAR_COMPRESSION} times faster in a lull. The waves that came
 * before a slot are in the water when it starts. The scene goes on from slot to slot, then to the dawn of the next day
 * with the beach of that day; the player stays where it is. Its state changes only in {@link #update(double)}, at the
 * fixed rate of {@code Game.RATE}, and {@link #render()} reads it. To create, use and close on the thread that runs the
 * game, once its renderer is attached.
 */
public final class FirstScene implements AutoCloseable
{
    /** Drawing commands expected in a frame: chunks and animated cells of the beach, pieces of the waves, player. */
    private static final int COMMAND_CAPACITY = 6144;

    /** The weather of the game. */
    private final Weather weather;
    /** The beach of each day. */
    private final Sandbanks sandbanks;
    /** The frame, filled again at each rendering. */
    private final CommandBuffer frame;
    /** The beach and its waves drawn from above. */
    private final ShoreStage map;
    /** The waves of the slot, and its clock. */
    private final SlotWaves waves;
    /** The player, and the view that follows it. */
    private final Player player;
    /** What lives on the beach, and what the sea has left on it. */
    private final Life life;
    /** The light of the hour, and the wind on the sea. */
    private final LightScene light;
    /** The spot seen from the sand. */
    private final LookoutStage lookout;
    /** What is drawn over the world. */
    private Overlay overlay = Overlay.NONE;
    /** What plays the sounds. */
    private SoundObserver sounds = SoundObserver.NONE;
    /** Number of update steps since the start. */
    private long steps;
    /** Played time since the start, in seconds. */
    private double time;
    /** The day, from 0. */
    private int day;
    /** The slot. */
    private Slot slot;
    /** The beach of the day. */
    private Beach beach;
    /** The shore drawn. */
    private Shore shore;
    /** If there is somebody on the beach. */
    private boolean inhabited = true;

    /**
     * Create the scene in its initial state, its beach ready to draw, the waves of its slot in the water and the player
     * on the dry sand in the middle of the beach.
     * 
     * @param width The logical width of the frame, in pixels.
     * @param height The logical height of the frame, in pixels.
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     * @param input The input of the player, with the actions of {@link Controls}, advanced before each update.
     */
    public FirstScene(int width, int height, Resources resources, TextureStore textures, InputState input)
    {
        this(width, height, resources, textures, input, Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
    }

    /**
     * Create the scene at the start of a slot, with the default energy and the reference board.
     * 
     * @param width The logical width of the frame, in pixels.
     * @param height The logical height of the frame, in pixels.
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     * @param input The input of the player, with the actions of {@link Controls}, advanced before each update.
     * @param day The day index, from 0.
     * @param slot The slot.
     */
    public FirstScene(int width,
                      int height,
                      Resources resources,
                      TextureStore textures,
                      InputState input,
                      int day,
                      Slot slot)
    {
        this(width, height, resources, textures, input, CareerSession.plain(day, slot));
    }

    /**
     * Create the scene of a session: its day, its slot, the energy and the board of its player.
     * 
     * @param width The logical width of the frame, in pixels.
     * @param height The logical height of the frame, in pixels.
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     * @param input The input of the player, with the actions of {@link Controls}, advanced before each update.
     * @param session The session.
     */
    public FirstScene(int width,
                      int height,
                      Resources resources,
                      TextureStore textures,
                      InputState input,
                      CareerSession session)
    {
        this(width, height, resources, textures, new ImageCache(resources, textures), input, session);
    }

    /**
     * Create the scene of a session with images that other scenes may share, not loaded again while one of them has
     * them.
     * 
     * @param width The logical width of the frame, in pixels.
     * @param height The logical height of the frame, in pixels.
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     * @param images The images of the game, of the same resources and the same textures.
     * @param input The input of the player, with the actions of {@link Controls}, advanced before each update.
     * @param session The session.
     */
    public FirstScene(int width,
                      int height,
                      Resources resources,
                      TextureStore textures,
                      ImageCache images,
                      InputState input,
                      CareerSession session)
    {
        super();
        day = session.day();
        slot = session.slot();
        weather = session.createWeather();
        sandbanks = new Sandbanks(weather, session.seed(), Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        frame = new CommandBuffer(width, height, COMMAND_CAPACITY);
        final double length = sandbanks.at(day).getLength();
        waves = SlotWaves.of(session.seed(), weather, length);
        map = ShoreStage.of(width, resources, textures, images, waves.getField(), session.seed());
        life = Life.of(resources, images, weather, session.seed(), length);
        enterSlot();
        light = LightScene.of(resources, images, weather, waves);
        player = new Player(width,
                            height,
                            resources,
                            images,
                            input,
                            session.createSurfer(beach, shore.level()),
                            session.createOthers(weather));
        player.getOthers().enter(life.getSolids());
        final Surfer surfer = player.getSurfer();
        surfer.getPlace().enter(life.getSolids(), surfer.getX(), surfer.getY());
        player.getFront().setFar(light.getAir()::renderFar);
        lookout = LookoutStage.of(resources, textures, images, input, this);
    }

    /**
     * Advance the state by one fixed step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        steps++;
        time += stepSeconds;
        waves.advance(stepSeconds);
        map.update(stepSeconds);
        if (waves.getSessionTime() >= slot.getDuration())
        {
            nextSlot();
            enterSlot();
        }
        else
        {
            follow();
        }
        player.setStill(lookout.isOpen());
        player.update(stepSeconds, waves, beach);
        final Surfer surfer = player.getSurfer();
        life.follow(getDate());
        life.update(stepSeconds, getViewX(), inhabited ? surfer.getX() : Life.NOBODY, surfer.getY());
        light.update(stepSeconds);
        lookout.update(stepSeconds, this);
        overlay.update(stepSeconds, this);
        sounds.update(stepSeconds, this);
    }

    /**
     * Follow the tide and the wind, then the waves.
     */
    private void follow()
    {
        final Shore current = Shore.at(waves.getTideDate(), waves.getBreakingHeight());
        if (current.isAway(shore))
        {
            show(current);
        }
        waves.follow();
    }

    /**
     * Go to the next slot, the dawn of the next day after the evening.
     */
    private void nextSlot()
    {
        final Slot[] slots = Slot.values();
        final int next = slot.ordinal() + 1;
        if (next == slots.length)
        {
            day++;
        }
        slot = slots[next % slots.length];
    }

    /**
     * Take the waves of the slot, and show the beach of its day.
     */
    private void enterSlot()
    {
        beach = sandbanks.at(day);
        waves.enter(beach, day, slot);
        final Shore current = Shore.at(waves.getTideDate(), waves.getBreakingHeight());
        life.enter(beach, day, slot, current);
        show(current);
    }

    /**
     * Show the beach of the day.
     * 
     * @param current The shore.
     */
    private void show(Shore current)
    {
        shore = current;
        map.show(beach, current);
        life.follow(current);
    }

    /**
     * Fill the frame with the current state.
     * 
     * @return The frame to present.
     */
    public CommandBuffer render()
    {
        return render(1.0);
    }

    /**
     * Fill the frame with the current state, the player and the view on their way from the state before the last step:
     * the world at the zoom of the view, then the interface over it at the size of the frame. The player is over the
     * waves, unless it dives under one, over what lies on the sand and under what flies. A ride seen from the front
     * or the spot seen from the sand takes the place of the world, in the same light.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1, 1 for the current state.
     * @return The frame to present.
     */
    public CommandBuffer render(double alpha)
    {
        final ViewWindow window = player.getView().look(alpha);
        frame.clear();
        if (isFront())
        {
            player.renderFront(frame, alpha);
            player.renderMist(frame, alpha);
            light.renderTone(frame);
            player.renderBubbles(frame, alpha);
        }
        else if (lookout.isShown())
        {
            lookout.render(frame, alpha);
            lookout.renderMist(frame, alpha);
            light.renderTone(frame);
        }
        else
        {
            renderBeach(window, alpha);
            player.renderMist(frame, alpha);
            lookout.renderMist(frame, alpha);
            light.renderLight(frame, window);
            renderMark(window);
            player.renderBubbles(frame, alpha);
        }
        overlay.render(frame);
        return frame;
    }

    /**
     * Draw the beach from above.
     * 
     * @param window The part of the beach in view.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    private void renderBeach(ViewWindow window, double alpha)
    {
        frame.setViewport(window.getViewport());
        map.renderGround(frame, window);
        light.renderWater(frame, window);
        life.renderUnder(frame, window, alpha);
        if (inhabited)
        {
            player.renderUnder(frame, alpha);
        }
        map.renderWaves(frame, window);
        light.renderSpray(frame, window);
        life.renderGround(frame, window, alpha);
        if (inhabited)
        {
            player.renderOver(frame, alpha);
        }
        life.renderSky(frame, window, alpha);
        light.renderRain(frame, window);
        // the interface keeps its size whatever the zoom
        frame.resetViewport();
    }

    /**
     * Draw the place to wait for a wave over the light, so that it is as yellow at dawn as in the day.
     * 
     * @param window The part of the beach in view.
     */
    private void renderMark(ViewWindow window)
    {
        if (inhabited)
        {
            frame.setViewport(window.getViewport());
            player.renderMark(frame);
            frame.resetViewport();
        }
    }

    /**
     * Check if a ride is seen from the front, in place of the beach.
     * 
     * @return <code>true</code> if so, <code>false</code> for the beach from above.
     */
    public boolean isFront()
    {
        return player.getFront().isShown();
    }

    /**
     * Get the spot seen from the sand.
     * 
     * @return The lookout, open when the player looks.
     */
    public LookoutStage getLookout()
    {
        return lookout;
    }

    /**
     * Leave the beach empty: nobody is drawn on it. For a scene without any input, whose view does not move.
     */
    public void leaveEmpty()
    {
        inhabited = false;
    }

    /**
     * Set what is drawn over the world, at the size of the logical frame whatever the zoom. The one before is closed.
     * 
     * @param overlay The interface, closed with the scene, {@link Overlay#NONE} for nothing.
     */
    public void setOverlay(Overlay overlay)
    {
        this.overlay.close();
        this.overlay = overlay;
    }

    /**
     * Write again the interface, after a change of the language or of the units.
     */
    public void rewrite()
    {
        overlay.rewrite();
    }

    /**
     * Set what plays the sounds of the scene, from the next step on.
     * 
     * @param sounds The sounds, closed with the scene, {@link SoundObserver#NONE} for none.
     */
    public void setSounds(SoundObserver sounds)
    {
        this.sounds = sounds;
    }

    /**
     * Stop what is heard of a player that moves, for a scene that waits until its next step.
     */
    public void pause()
    {
        sounds.pause();
    }

    /**
     * Get the waves on their way.
     * 
     * @return The waves, to read only.
     */
    public WaveField getField()
    {
        return waves.getField();
    }

    /**
     * Get what lives on the beach.
     * 
     * @return The gulls, the birds, the dolphins and what the sea has left, to read only.
     */
    public Life getLife()
    {
        return life;
    }

    /**
     * Get the light of the hour and the wind on the sea.
     * 
     * @return The light and the wind, whose effects depend on the renderer.
     */
    public LightScene getLight()
    {
        return light;
    }

    /**
     * Get the waves of the slot.
     * 
     * @return The waves and their clock, to read only.
     */
    public SlotWaves getWaves()
    {
        return waves;
    }

    /**
     * Get the view of the player.
     * 
     * @return The view, to read only.
     */
    public BeachView getView()
    {
        return player.getView();
    }

    /**
     * Get the fingers on the screen.
     * 
     * @return The fingers and the buttons, to read only.
     */
    public TouchButtons getButtons()
    {
        return player.getButtons();
    }

    /**
     * Get the beach of the day.
     * 
     * @return The beach.
     */
    public Beach getBeach()
    {
        return beach;
    }

    /**
     * Get what the tide and the waves have done to the shore.
     * 
     * @return The shore drawn.
     */
    public Shore getShore()
    {
        return shore;
    }

    /**
     * Release the textures and the sounds of the scene, which must not be used any more.
     */
    @Override
    public void close()
    {
        sounds.close();
        overlay.close();
        lookout.close();
        player.close();
        life.close();
        light.close();
        map.close();
    }

    /**
     * Get the number of update steps since the start.
     * 
     * @return The number of steps.
     */
    public long getSteps()
    {
        return steps;
    }

    /**
     * Get the played time since the start.
     * 
     * @return The time, in seconds.
     */
    public double getTime()
    {
        return time;
    }

    /**
     * Get the day shown.
     * 
     * @return The day index, from 0.
     */
    public int getDay()
    {
        return day;
    }

    /**
     * Get the slot shown.
     * 
     * @return The slot.
     */
    public Slot getSlot()
    {
        return slot;
    }

    /**
     * Get the simulated time.
     * 
     * @return The time of the {@link Calendar}, in seconds.
     */
    public double getDate()
    {
        return waves.getDate();
    }

    /**
     * Get the level of the tide.
     * 
     * @return The level relative to mean sea level, in meters.
     */
    public double getTide()
    {
        return Tide.level(waves.getTideDate());
    }

    /**
     * Get the number of waves that show a swell line, without foam, in the view.
     * 
     * @return The number of waves.
     */
    public int getSwellLines()
    {
        return map.countLines(player.getView().look(1.0));
    }

    /**
     * Get the number of waves that have a broken part in the view.
     * 
     * @return The number of waves.
     */
    public int getBreaking()
    {
        return map.countBroken(player.getView().look(1.0));
    }

    /**
     * Get the number of gulls in the view, on the sand or in the air.
     * 
     * @return The number of gulls.
     */
    public int getGulls()
    {
        return life.countGulls(player.getView().look(1.0));
    }

    /**
     * Get the number of birds that cross the sea in the view.
     * 
     * @return The number of birds.
     */
    public int getBirds()
    {
        return life.countBirds(player.getView().look(1.0));
    }

    /**
     * Get the number of dolphins that show in the view.
     * 
     * @return The number of dolphins, those under water left out.
     */
    public int getDolphins()
    {
        return life.countDolphins(player.getView().look(1.0));
    }

    /**
     * Get the player, to read only.
     * 
     * @return The player.
     */
    public Surfer getSurfer()
    {
        return player.getSurfer();
    }

    /**
     * Get what plays the player: its place to wait in the lineup (REQ-14) and its drawing among it.
     * 
     * @return The player and what follows it, to read only.
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * Check if the player has no energy left, which ends a session (REQ-17). The scene goes on: what plays it decides
     * the end.
     * 
     * @return <code>true</code> from an empty tank until the player has rested to {@link EnergyTuning#ENERGY_BACK} of
     *             it.
     */
    public boolean isExhausted()
    {
        return player.getSurfer().getEnergy().isExhausted();
    }

    /**
     * Check if the player is in the water, on its board or beside it: when the interface shows.
     * 
     * @return <code>true</code> if afloat, in a broken wave or on a wave, <code>false</code> on its feet.
     */
    public boolean isInWater()
    {
        return player.isInWater();
    }

    /**
     * Get the place alongshore of the middle of the view.
     * 
     * @return The place, in meters.
     */
    public double getViewX()
    {
        return player.getView().getX();
    }

    /**
     * Get the distance from the shoreline of the middle of the view.
     * 
     * @return The distance, in meters, positive toward the ocean.
     */
    public double getViewY()
    {
        return player.getView().getY();
    }

    /**
     * Get how many times larger than from the sand the world is drawn.
     * 
     * @return The zoom, 1 on the sand, {@link Tuning#VIEW_WATER_ZOOM} in the water, between both during a change.
     */
    public double getZoom()
    {
        return player.getView().getZoom();
    }
}
