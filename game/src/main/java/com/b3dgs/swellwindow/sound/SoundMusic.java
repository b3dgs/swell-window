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
package com.b3dgs.swellwindow.sound;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.AudioDecoders;
import com.b3dgs.lionengine.audio.AudioDecodingException;
import com.b3dgs.lionengine.audio.LongSound;
import com.b3dgs.lionengine.audio.LongSoundLoader;
import com.b3dgs.lionengine.audio.MixerGroup;
import com.b3dgs.lionengine.audio.codec.mp3.Mp3Decoder;
import com.b3dgs.lionengine.resources.ResourceException;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The music of the screens: one piece that loops while a screen is shown, from the menu to the sum-up of a session, and
 * that is silent on the beach of a session, its lookout and its pause included, where only the place is heard. It plays
 * in the group {@link MixerGroup#MUSIC}: the beach behind the screens is lowered, the music is not, and it follows the
 * volume the player chose.
 */
public final class SoundMusic implements AutoCloseable
{
    /** The music, streamed from the resources of the game. */
    static final ResourceKey KEY = new ResourceKey("music/menu.mp3");
    /** The extension of its format. */
    private static final String MP3 = "mp3";

    /** The audio. */
    private final Audio audio;
    /** The music. */
    private final LongSound music;
    /** Where a failure is told. */
    private final Log log;
    /** If the screens are shown, as the last step told. */
    private boolean shown;
    /** If the music could not be played: the game goes on without it. */
    private boolean failed;

    /**
     * Create the music, silent until a screen is shown.
     * 
     * @param audio The audio.
     * @param resources The resources of the game.
     * @param log Where a music that cannot be played is told.
     */
    public SoundMusic(Audio audio, Resources resources, Log log)
    {
        super();
        this.audio = audio;
        this.log = log;
        final AudioDecoders decoders = new AudioDecoders();
        decoders.set(MP3, new Mp3Decoder());
        music = new LongSoundLoader(resources, decoders).stream(KEY);
        music.setLooping(true);
        music.setGain(SoundTuning.SOUND_MUSIC);
    }

    /**
     * Follow what is shown: the music starts from its beginning with the screens, and fades as the picture goes dark
     * for a session.
     * 
     * @param screens <code>true</code> if a screen is shown, <code>false</code> for a session or on the way to one.
     */
    public void update(boolean screens)
    {
        if (screens != shown)
        {
            shown = screens;
            if (screens)
            {
                start();
            }
            else if (music.isPlaying())
            {
                music.fadeOut(SoundTuning.SOUND_MUSIC_FADE);
            }
        }
    }

    /**
     * Start the music from its beginning. A file that cannot be read or decoded leaves the screens without music.
     */
    private void start()
    {
        if (!failed)
        {
            try
            {
                // a fade that is not over would stop the music that starts
                music.stop();
                music.setGain(SoundTuning.SOUND_MUSIC);
                audio.play(music);
            }
            catch (final ResourceException | AudioDecodingException exception)
            {
                failed = true;
                log.log(LogLevel.WARNING, "No music on the screens", exception);
            }
        }
    }

    /**
     * Check if the music plays.
     * 
     * @return <code>true</code> if it is heard, a fade included.
     */
    public boolean isPlaying()
    {
        return music.isPlaying();
    }

    /**
     * Check if the music could not be played.
     * 
     * @return <code>true</code> if its file could not be read or decoded.
     */
    public boolean isFailed()
    {
        return failed;
    }

    /**
     * Stop and release the music. The audio stays open.
     */
    @Override
    public void close()
    {
        music.release();
    }
}
