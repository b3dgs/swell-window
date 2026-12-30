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
package trailer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;
import java.util.function.Consumer;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.InboxEvent;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.mixer.SoftwareMixer;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.platform.Platform;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.FrameSource;
import com.b3dgs.lionengine.render.awt.AwtRenderBackend;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.take.TakeFormat;
import com.b3dgs.lionengine.testsupport.take.TakeRecorder;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.play.Play;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.LightEffects;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.sound.SoundCues;
import com.b3dgs.swellwindow.sound.SoundOutput;
import com.b3dgs.swellwindow.sound.SoundScene;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * The rig of a take: the whole game (screens, session, light of the hour, sounds) stepped at its fixed rate without a
 * window, each step drawn at the logical size of the game and mixed for 1/60 second of sound. A window of steps is
 * recorded: the frames, the sound and what happens go to the TakeRecorder of the engine.
 */
public final class Rig implements AutoCloseable
{
    /** Width of the logical frame. */
    public static final int WIDTH = 1280;
    /** Height of the logical frame. */
    public static final int HEIGHT = 720;
    /** Step of the game, in seconds. */
    public static final double STEP = 1.0 / Game.RATE;
    /** Rate of the sound. */
    public static final int AUDIO_RATE = 48_000;
    /** Frames of sound of a step. */
    private static final int AUDIO_FRAMES = AUDIO_RATE / Game.RATE;

    /** The platform. */
    private final Platform platform;
    /** The renderer. */
    private final AwtRenderBackend backend;
    /** The mixer. */
    private final SoftwareMixer mixer;
    /** The events of the sound. */
    private final Queue<InboxEvent> posted = new ArrayDeque<>();
    /** The sound cues of the screens. */
    private final SoundCues cues;
    /** The frame. */
    private final CommandBuffer frame = Play.createFrame();
    /** The pixels of a frame. */
    private final int[] pixels = new int[WIDTH * HEIGHT];
    /** The sound of a step. */
    private final byte[] sound;
    /** The actions of a step played by values. */
    private final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
    /** The input. */
    public final InputState input;
    /** The flow. */
    public final Flow flow;
    /** The game. */
    public final Play play;
    /** What follows each step, to write events. */
    private final Watch watch;
    /** The recorder of the engine: the frames, the sound and the marks of the take. */
    private final TakeRecorder recorder;
    /** First step recorded. */
    private final long from;
    /** Step after the last one recorded. */
    private final long to;
    /** The file of a take, without its extension, <code>null</code> to record nothing. */
    private final Path take;
    /** Steps between two small pictures of a scouting run, 0 for none. */
    private final int thumbs;
    /** Steps played. */
    private long steps;
    /** Offset of the hour shown by the clock of the interface, in seconds. */
    private double clock;

    /**
     * Create the rig.
     *
     * @param settings The options of the player.
     * @param setup What is asked to the flow before the game opens.
     * @param take The file of the take, without extension, <code>null</code> for a scouting run.
     * @param from The first step recorded.
     * @param to The step after the last one recorded.
     * @param files The files of the take, without extension: the marks alone for a scouting run.
     * @param thumbs Steps between two small pictures, 0 for none.
     * @throws IOException If a file cannot be written.
     */
    public Rig(Settings settings, Consumer<Flow> setup, Path take, long from, long to, Path files, int thumbs)
            throws IOException
    {
        this.take = take;
        this.from = from;
        this.to = to;
        this.thumbs = thumbs;
        final Log log = new Log();
        platform = Platforms.create(WIDTH, HEIGHT, log);
        backend = new AwtRenderBackend(platform);
        platform.attach(backend);
        final LightEffects effects = LightEffects.of(backend);
        effects.prepare();

        final Inbox inbox = new Inbox()
        {
            @Override
            public boolean post(InboxEvent event)
            {
                synchronized (posted)
                {
                    posted.add(event);
                }
                return true;
            }

            @Override
            public void deliverAll()
            {
                while (true)
                {
                    final InboxEvent event;
                    synchronized (posted)
                    {
                        event = posted.poll();
                    }
                    if (event == null)
                    {
                        return;
                    }
                    event.deliver();
                }
            }

            @Override
            public long getDroppedCount()
            {
                return 0;
            }
        };
        mixer = new SoftwareMixer(inbox, Audio.DEFAULT_MAX_VOICES, AUDIO_RATE, AUDIO_FRAMES);
        sound = new byte[mixer.getBufferBytes()];
        final Audio out = new Audio(mixer);
        final SoundOutput output = new SoundOutput(out);
        output.setVolume(settings.getVolume().getPart());

        final Resources resources = Game.createResources();
        input = Controls.create(resources);
        flow = new Flow(settings);
        setup.accept(flow);
        play = new Play(resources,
                        backend.getTextureStore(),
                        Strings.load(resources, "en"),
                        input,
                        flow,
                        () -> false,
                        volume ->
                        {
                            output.setScene(volume);
                            return new SoundScene(output.getAudio(), resources);
                        });
        play.setEffects(effects);
        play.setTime(this::getClock);
        cues = new SoundCues(out, resources);
        play.setCues(cues);
        this.inbox = inbox;
        recorder = new TakeRecorder(new TakeFormat(WIDTH, HEIGHT, Game.RATE, AUDIO_RATE), files);
        watch = new Watch(this);
    }

    /** The inbox of the sound. */
    private final Inbox inbox;

    /**
     * Get the hour the interface shows: the one of the session.
     *
     * @return The hour.
     */
    private LocalTime getClock()
    {
        final double date = play.getScene().getDate() + clock;
        final long second = (long) Math.floor(date % 86_400.0);
        return LocalTime.ofSecondOfDay(Math.floorMod(second, 86_400L));
    }

    /**
     * Get the scene shown.
     *
     * @return The scene.
     */
    public FirstScene scene()
    {
        return play.getScene();
    }

    /**
     * Get the steps played.
     *
     * @return The steps.
     */
    public long steps()
    {
        return steps;
    }

    /**
     * Check if the last step to record is played.
     *
     * @return <code>true</code> if so.
     */
    public boolean isDone()
    {
        return take != null && steps >= to;
    }

    /**
     * Write an event.
     *
     * @param name Its name.
     * @param detail What it tells.
     */
    public void event(String name, String detail)
    {
        try
        {
            recorder.mark(steps, name, detail);
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Play a step with the keys and the pointer as they are.
     *
     * @throws IOException If the take cannot be written.
     */
    public void tick() throws IOException
    {
        input.advance();
        follow();
    }

    /**
     * Play steps with the keys and the pointer as they are.
     *
     * @param count The steps.
     * @throws IOException If the take cannot be written.
     */
    public void wait(int count) throws IOException
    {
        for (int i = 0; i < count; i++)
        {
            tick();
        }
    }

    /**
     * Play a step of a session by the values of the actions, as a stick and buttons give them.
     *
     * @param along The move alongshore.
     * @param out The move toward the ocean.
     * @param act If the timed press goes down.
     * @param paddle If the repeated press goes down.
     */
    public void surf(double along, double out, boolean act, boolean paddle)
    {
        surf(along, out, act, paddle, false, false, false);
    }

    /** The buttons held at the last step, to tell a press from a hold. */
    private boolean actHeld;
    /** The paddle held at the last step. */
    private boolean paddleHeld;
    /** The view held at the last step. */
    private boolean viewHeld;
    /** The far view held at the last step. */
    private boolean farHeld;
    /** The near view held at the last step. */
    private boolean nearHeld;

    /**
     * Play a step of a session by the values of the actions.
     *
     * @param along The move alongshore.
     * @param out The move toward the ocean.
     * @param act If the timed press is down.
     * @param paddle If the repeated press is down.
     * @param view If the change of view is down.
     * @param far If the far view is down.
     * @param near If the near view is down.
     */
    public void surf(double along, double out, boolean act, boolean paddle, boolean view, boolean far, boolean near)
    {
        actions.clear();
        actions.setValue(Controls.MOVE_X, along);
        actions.setValue(Controls.MOVE_Y, out);
        actions.setDigital(Controls.ACT, act, act && !actHeld, !act && actHeld);
        actions.setDigital(Controls.PADDLE, paddle, paddle && !paddleHeld, !paddle && paddleHeld);
        actions.setDigital(Controls.VIEW, view, view && !viewHeld, !view && viewHeld);
        actions.setDigital(Controls.FAR, far, far && !farHeld, !far && farHeld);
        actions.setDigital(Controls.NEAR, near, near && !nearHeld, !near && nearHeld);
        actHeld = act;
        paddleHeld = paddle;
        viewHeld = view;
        farHeld = far;
        nearHeld = near;
        input.advance(actions);
        try
        {
            follow();
        }
        catch (final IOException exception)
        {
            throw new java.io.UncheckedIOException(exception);
        }
    }

    /**
     * Press keys one after the other, a step down and a step up each.
     *
     * @param keys The keys.
     * @throws IOException If the take cannot be written.
     */
    public void press(int... keys) throws IOException
    {
        for (final int key : keys)
        {
            input.press(key);
            tick();
            input.release(key);
            tick();
        }
    }

    /**
     * Hold a key.
     *
     * @param key The key.
     * @param count The steps.
     * @throws IOException If the take cannot be written.
     */
    public void hold(int key, int count) throws IOException
    {
        input.press(key);
        wait(count);
        input.release(key);
        tick();
    }

    /**
     * Get an area of the page shown.
     *
     * @param id Its name.
     * @return The area.
     */
    public Optional<ScreenArea> area(String id)
    {
        return play.getScreens().getView().getPage().getArea(id);
    }

    /**
     * Move the pointer to an area of the page shown.
     *
     * @param id Its name.
     */
    public void point(String id)
    {
        final ScreenArea area = area(id).orElseThrow(() -> new IllegalStateException("no area " + id));
        input.setPointer(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0, true);
    }

    /**
     * Click an area of the page shown.
     *
     * @param id Its name.
     * @throws IOException If the take cannot be written.
     */
    public void click(String id) throws IOException
    {
        point(id);
        tick();
        input.press(PointerButton.LEFT);
        tick();
        input.release(PointerButton.LEFT);
        tick();
    }

    /**
     * Do what follows a step of input: the game, the sound, the picture.
     *
     * @throws IOException If the take cannot be written.
     */
    private void follow() throws IOException
    {
        play.update(STEP);
        inbox.deliverAll();
        mixer.mix(sound);
        watch.follow();
        final boolean recorded = take != null && steps >= from && steps < to;
        if (recorded)
        {
            draw();
            recorder.addFrame(pixels);
            recorder.addSound(sound, sound.length);
        }
        else if (thumbs > 0 && steps % thumbs == 0)
        {
            draw();
            Thumbs.add(pixels, steps);
        }
        steps++;
    }

    /**
     * Draw the game and read the frame.
     */
    private void draw()
    {
        frame.clear();
        play.render(frame, 1.0);
        backend.present(frame);
        backend.capture(FrameSource.LOGICAL, pixels);
    }

    /**
     * Get the last pixels drawn.
     *
     * @return The pixels.
     */
    public int[] snap()
    {
        draw();
        return pixels;
    }

    @Override
    public void close() throws IOException
    {
        recorder.close();
        play.close();
        cues.close();
        mixer.close();
    }
}
