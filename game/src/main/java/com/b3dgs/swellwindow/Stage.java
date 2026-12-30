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
package com.b3dgs.swellwindow;

import java.time.LocalTime;
import java.util.function.BooleanSupplier;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.platform.SystemCursor;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.runtime.Scene;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.play.Play;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.scene.LightEffects;
import com.b3dgs.swellwindow.scene.SoundObserver;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.sound.SoundCues;
import com.b3dgs.swellwindow.sound.SoundMusic;
import com.b3dgs.swellwindow.sound.SoundOutput;
import com.b3dgs.swellwindow.sound.SoundScene;

/**
 * The game in the loop: created when entered, on the thread of the loop, which owns its images; drawn in the frame of
 * the launcher until the player leaves the game; released when left.
 */
final class Stage implements Scene
{
    /** What the launcher gives the game. */
    private final GameContext context;
    /** The resources of the game. */
    private final Resources resources;
    /** What the renderer does to the world drawn. */
    private final LightEffects effects;
    /** The input of the player. */
    private final InputState input;
    /** Where the sounds go. */
    private final SoundOutput sound;
    /** The texts. */
    private final StringTable strings;
    /** What the player chose in the options. */
    private final Settings settings;
    /** Where the game in progress is saved. */
    private final SaveSlot save;
    /** Tells if the player has no keyboard. */
    private final BooleanSupplier touch;
    /** The pointer of the system over the window, <code>null</code> where there is none. */
    private final SystemCursor cursor;
    /** The sounds of the interface, <code>null</code> outside the stage. */
    private SoundCues cues;
    /** The music of the screens, <code>null</code> outside the stage. */
    private SoundMusic music;
    /** The game, <code>null</code> outside the stage. */
    private Play play;

    /**
     * Create the stage.
     * 
     * @param context What the launcher gives the game: its renderer, its window and its loop.
     * @param resources The resources of the game.
     * @param input The input of the player, advanced before each update.
     * @param sound Where the sounds go.
     * @param strings The texts.
     * @param settings What the player chose in the options.
     * @param save Where the game in progress is saved.
     * @param touch Tells if the player has a touch screen and no keyboard, asked at each step.
     */
    Stage(GameContext context,
          Resources resources,
          InputState input,
          SoundOutput sound,
          StringTable strings,
          Settings settings,
          SaveSlot save,
          BooleanSupplier touch)
    {
        this.context = context;
        this.resources = resources;
        effects = LightEffects.of(context.getRenderer());
        this.input = input;
        this.sound = sound;
        this.strings = strings;
        this.settings = settings;
        this.save = save;
        this.touch = touch;
        cursor = context.getPlatform().getCapability(SystemCursor.class);
    }

    /**
     * Show the pointer of the system, or hide it: the game hides it while a session plays.
     * 
     * @param shown <code>true</code> to show it.
     */
    private void show(boolean shown)
    {
        if (cursor != null && cursor.isVisible() != shown)
        {
            cursor.setVisible(shown);
        }
    }

    /**
     * Follow the attention of the player: a session does not go on without it.
     * 
     * @param present <code>true</code> if the game has the focus or is in the foreground, <code>false</code> if it lost
     *            it.
     */
    void attend(boolean present)
    {
        if (!present && play != null)
        {
            play.pause();
        }
    }

    /**
     * Create what plays the sounds of a beach.
     * 
     * @param volume The volume, 1 for the one of a session.
     * @return What plays them.
     */
    private SoundObserver createSounds(double volume)
    {
        sound.setScene(volume);
        return new SoundScene(sound.getAudio(), resources);
    }

    @Override
    public void enter()
    {
        effects.prepare();
        sound.setVolume(settings.getVolume().getPart());
        final Flow flow = new Flow(settings, save);
        // the only things the player gets that are not the same from a start to the next
        flow.seed(System.currentTimeMillis() ^ System.nanoTime());
        play = new Play(resources,
                        context.getRenderer().getTextureStore(),
                        strings,
                        input,
                        flow,
                        touch,
                        this::createSounds);
        play.setEffects(effects);
        play.setTime(LocalTime::now);
        cues = new SoundCues(sound.getAudio(), resources);
        play.setCues(cues);
        music = new SoundMusic(sound.getAudio(), resources, context.getOptions().log());
        music.update(play.isOnScreens());
    }

    @Override
    public void update(double stepSeconds)
    {
        play.update(stepSeconds);
        sound.setVolume(settings.getVolume().getPart());
        music.update(play.isOnScreens());
        show(play.isPointing());
        if (play.isQuitAsked())
        {
            context.getWiring().stop();
        }
    }

    @Override
    public void render(double alpha, double unscaledDeltaSeconds)
    {
        play.render(context.getWiring().getCommands(), alpha);
    }

    @Override
    public void exit()
    {
        // also called when the entry failed
        if (play != null)
        {
            play.close();
            play = null;
            show(true);
        }
        if (music != null)
        {
            music.close();
            music = null;
        }
        if (cues != null)
        {
            cues.close();
            cues = null;
        }
    }
}
