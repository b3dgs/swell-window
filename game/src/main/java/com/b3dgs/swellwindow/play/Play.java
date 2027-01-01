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

import java.time.LocalTime;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Supplier;

import com.b3dgs.lionengine.Easing;
import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.ScreenFlash;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.hud.Hud;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.LightEffects;
import com.b3dgs.swellwindow.scene.SceneImages;
import com.b3dgs.swellwindow.scene.SoundObserver;
import com.b3dgs.swellwindow.screen.Screens;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenCue;
import com.b3dgs.swellwindow.ui.ScreenTuning;
import com.b3dgs.swellwindow.weather.Sky;

/**
 * The whole game over one {@link Flow}, without a window: the screens over the living beach of a fine day, with nobody
 * on it, and the sessions they start, whose sum-up comes before the next screen. Between both, the picture goes dark
 * and comes back. One beach is there at a time: each session has a new one, that keeps nothing of the last. The action
 * {@link Controls#QUIT} is read by what is shown: the menu leaves the game, a screen of the preparation goes back to
 * the menu, a session pauses, and its pause goes on with it. To create, use and close on the thread that runs the game,
 * once its renderer is attached.
 */
public final class Play implements AutoCloseable
{
    /** Color of the picture between the screens and a session, without its opacity. */
    private static final int DARK = 0x0F2C50;
    /** Layer of the dark, over the two canvases of a session. */
    private static final int LAYER_DARK = 2 * ScreenCanvas.LAYERS;

    /** Drawing commands of a frame at first: it takes more when it needs to. */
    private static final int COMMANDS = 6144;

    /**
     * Create a frame to draw the game in, for who presents it without a launcher.
     * 
     * @return The frame, empty.
     */
    public static CommandBuffer createFrame()
    {
        return new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, COMMANDS);
    }

    /** The resources of the game. */
    private final Resources resources;
    /** The textures of the renderer. */
    private final TextureStore textures;
    /** The images of the beaches: the next one has those of the last one. */
    private final ImageCache images;
    /** The input of the player. */
    private final InputState input;
    /** The flow. */
    private final Flow flow;
    /** Tells if the player has no keyboard. */
    private final BooleanSupplier touch;
    /** Creates what plays the sounds of a beach, from its volume. */
    private final DoubleFunction<SoundObserver> sounds;
    /** Told what the interface tells by a sound. */
    private Consumer<ScreenCue> cues = cue ->
    {
        // Nobody to play them.
    };
    /** Gives the time of the device, only shown. */
    private Supplier<LocalTime> time = () -> LocalTime.MIDNIGHT;
    /** The screens. */
    private final Screens screens;
    /** The dark between the screens and a session. */
    private final ScreenFlash fade;
    /** What the renderer does to the world drawn. */
    private LightEffects effects = LightEffects.NONE;
    /** The beach behind the screens, <code>null</code> during a session. */
    private FirstScene back;
    /** The session shown, <code>null</code> out of one. */
    private PlaySession session;
    /** If the picture goes dark, before what is shown changes. */
    private boolean leaving;
    /** If the player asked to leave the game. */
    private boolean quit;

    /**
     * Create the game where its flow is, without sound and for a player with a keyboard.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     * @param strings The texts, of {@link Strings#load(Resources, String)}.
     * @param input The input of the player, with the actions of {@link Controls}, advanced before each update.
     * @param flow The flow, moved by the game alone from there on.
     */
    public Play(Resources resources, TextureStore textures, StringTable strings, InputState input, Flow flow)
    {
        this(resources, textures, strings, input, flow, () -> false, volume -> SoundObserver.NONE);
    }

    /**
     * Create the game where its flow is.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     * @param strings The texts, of {@link Strings#load(Resources, String)}.
     * @param input The input of the player, with the actions of {@link Controls}, advanced before each update.
     * @param flow The flow, moved by the game alone from there on.
     * @param touch Tells if the player has a touch screen and no keyboard, asked at each step.
     * @param sounds Creates what plays the sounds of a beach, from its volume, 1 for the one of a session.
     */
    public Play(Resources resources,
                TextureStore textures,
                StringTable strings,
                InputState input,
                Flow flow,
                BooleanSupplier touch,
                DoubleFunction<SoundObserver> sounds)
    {
        super();
        this.resources = resources;
        this.textures = textures;
        images = new ImageCache(resources, textures);
        this.input = input;
        this.flow = flow;
        this.touch = touch;
        this.sounds = sounds;
        screens = new Screens(resources, textures, strings, input, flow);
        fade = new ScreenFlash(textures);
        open();
    }

    /**
     * Set what the renderer does to the world drawn, for the beach shown and for the next ones.
     * 
     * @param effects The effects of the renderer that presents the frames.
     */
    public void setEffects(LightEffects effects)
    {
        this.effects = effects;
        getScene().getLight().setEffects(effects);
    }

    /**
     * Set what plays the sounds of the interface.
     * 
     * @param cues Told each cue of the interface, one at most for each step.
     */
    public void setCues(Consumer<ScreenCue> cues)
    {
        this.cues = cues;
    }

    /**
     * Set what gives the time of the device, that the player reads during a session.
     * 
     * @param time Gives the time, midnight for ever by default: a run without a player is always the same. No rule
     *            follows it.
     */
    public void setTime(Supplier<LocalTime> time)
    {
        this.time = time;
    }

    /**
     * Play a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        fade.update(stepSeconds);
        if (leaving)
        {
            leave(stepSeconds);
        }
        else if (session == null)
        {
            updateScreens(stepSeconds);
        }
        else
        {
            updateSession(stepSeconds);
        }
        screens.getArt().takeCue().ifPresent(cues);
    }

    /**
     * Go on with the picture that goes dark: the sea behind the screens goes on, a session that is over does not.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void leave(double stepSeconds)
    {
        if (fade.getOpacity() >= 1.0)
        {
            change();
        }
        else if (session == null)
        {
            back.update(stepSeconds);
        }
    }

    /**
     * Play a step of the screens.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void updateScreens(double stepSeconds)
    {
        back.update(stepSeconds);
        screens.update(stepSeconds);
        quit = screens.isQuitAsked();
        if (!screens.isShown())
        {
            leave();
        }
    }

    /**
     * Play a step of the session. Once over, the flow goes back to the screen it came from, with the session in the log
     * of the game in progress.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void updateSession(double stepSeconds)
    {
        session.update(stepSeconds);
        if (session.isEnded())
        {
            // the view chosen in the last ride is the one of the next session
            flow.getSettings().setRideView(getScene().getPlayer().getFront().getOption());
            flow.getSettings().save();
            screens.tell(session.finish());
            leave();
        }
    }

    /**
     * Let the picture go dark, to change what is shown.
     */
    private void leave()
    {
        leaving = true;
        fade.start(DARK, ScreenTuning.SCREEN_FADE_SECONDS, 0.0, 1.0, Easing.LINEAR);
    }

    /**
     * Change what is shown while the picture is dark, then let it come back. The last beach is closed before the next
     * one is there, so that there is never the memory of two, and the images both need are held meanwhile.
     */
    private void change()
    {
        leaving = false;
        try (SceneImages kept = SceneImages.hold(resources, images))
        {
            close(back, session);
            back = null;
            session = null;
            open();
        }
        fade.start(DARK, ScreenTuning.SCREEN_FADE_SECONDS, 1.0, 0.0, Easing.LINEAR);
    }

    /**
     * Open the beach of the session, or the one behind the screens.
     */
    private void open()
    {
        final Optional<CareerSession> next = flow.getSession();
        if (next.isPresent())
        {
            screens.hide();
            session = createSession(next.get());
        }
        else
        {
            back = createBack();
            // the screen of the flow is there with the beach
            screens.follow();
        }
    }

    /**
     * Create a session at its start.
     * 
     * @param start The session.
     * @return The session to play.
     */
    private PlaySession createSession(CareerSession start)
    {
        final FirstScene scene = new FirstScene(Tuning.VIEW_WIDTH,
                                                Tuning.VIEW_HEIGHT,
                                                resources,
                                                textures,
                                                images,
                                                input,
                                                start);
        scene.getLight().setEffects(effects);
        scene.getButtons().setTouch(touch);
        scene.getPlayer().follow(flow.getSettings());
        final Hud hud = new Hud(screens.getArt());
        // asked again each time: it can be set after a session has started
        hud.setTime(() -> time.get());
        if (isNew())
        {
            hud.welcome();
        }
        scene.setOverlay(hud);
        scene.setSounds(sounds.apply(1.0));
        final boolean once = Tuning.CAREER_SESSIONS == 1
                             && flow.getCareer().flatMap(Career::getSession).isPresent();
        return new PlaySession(scene, start, flow, screens.getArt(), input, once);
    }

    /**
     * Check if the player has not surfed yet: no session in its game, or no game.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isNew()
    {
        return flow.getCareer().filter(career -> !career.getLog().entries().isEmpty()).isEmpty();
    }

    /**
     * Create the beach behind the screens: nobody on it, and nobody to lead.
     * 
     * @return The beach.
     */
    private FirstScene createBack()
    {
        final FirstScene scene = new FirstScene(Tuning.VIEW_WIDTH,
                                                Tuning.VIEW_HEIGHT,
                                                resources,
                                                textures,
                                                images,
                                                Controls.create(resources),
                                                CareerSession.plain(Tuning.VIEW_DAY, Tuning.VIEW_SLOT));
        scene.getLight().setEffects(effects);
        scene.leaveEmpty();
        scene.setSounds(sounds.apply(ScreenTuning.SCREEN_SOUND));
        return scene;
    }

    /**
     * Draw the game.
     * 
     * @param frame The frame to fill, empty.
     * @param alpha The part of the last step to draw, from 0 to 1, 1 for the current state.
     */
    public void render(CommandBuffer frame, double alpha)
    {
        if (session == null)
        {
            back.render(frame, alpha);
            screens.render(frame);
        }
        else
        {
            session.render(frame, alpha);
        }
        fade.render(frame, Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LAYER_DARK);
    }

    /**
     * Check if the player asked to leave the game.
     * 
     * @return <code>true</code> if asked in the last update.
     */
    public boolean isQuitAsked()
    {
        return quit;
    }

    /**
     * Check if the session is paused.
     * 
     * @return <code>true</code> while its panel, its keys or its options are there.
     */
    public boolean isPaused()
    {
        return getSession().flatMap(PlaySession::getPause).isPresent();
    }

    /**
     * Pause the session, for a player who looks elsewhere. Nothing without one, or if it is on its way to the screens.
     */
    public void pause()
    {
        if (session != null && !leaving)
        {
            session.pause();
        }
    }

    /**
     * Check if the player points at something with the mouse: in the menu, in a screen and in the pause of a session.
     * While it plays, only for a moment after a press of the mouse, for who plays with it.
     * 
     * @return <code>true</code> if the pointer is to be shown.
     */
    public boolean isPointing()
    {
        return session == null || isPaused() || getScene().getPlayer().isMouse();
    }

    /**
     * Get the flow.
     * 
     * @return The flow, to read only. It goes to its next screen when the picture starts to go dark.
     */
    public Flow getFlow()
    {
        return flow;
    }

    /**
     * Get the beach shown.
     * 
     * @return The beach of the session, or the one behind the screens, to read only.
     */
    public FirstScene getScene()
    {
        return session == null ? back : session.getScene();
    }

    /**
     * Get the sky over the beach shown.
     * 
     * @return The sky, between those of two slots while it changes.
     */
    public Sky getSky()
    {
        return getScene().getLight().getAir().getShown();
    }

    /**
     * Get the session shown.
     * 
     * @return The session, empty out of one.
     */
    Optional<PlaySession> getSession()
    {
        return Optional.ofNullable(session);
    }

    /**
     * Get the screens.
     * 
     * @return The screens.
     */
    public Screens getScreens()
    {
        return screens;
    }

    /**
     * Check if a screen is shown: the menu, a page of the game in progress, the options, the sum-up of a session. Not
     * so in a session, its pause included, nor once the picture goes dark for one.
     * 
     * @return <code>true</code> while the screens are there, which is when their music plays.
     */
    public boolean isOnScreens()
    {
        return session == null && !leaving;
    }

    /**
     * Check if the picture is on its way between the screens and a session.
     * 
     * @return <code>true</code> until what is next is shown.
     */
    boolean isLeaving()
    {
        return leaving;
    }

    /**
     * Release the images and the sounds, which must not be used any more.
     */
    @Override
    public void close()
    {
        close(back, session);
        fade.close();
        screens.close();
    }

    /**
     * Close the beach shown until now.
     * 
     * @param back The beach behind the screens, <code>null</code> for the one of a session.
     * @param session The session, <code>null</code> out of one.
     */
    private static void close(FirstScene back, PlaySession session)
    {
        if (session == null)
        {
            back.close();
        }
        else
        {
            session.close();
        }
    }
}
