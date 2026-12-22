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

import java.util.function.BooleanSupplier;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.runtime.Scene;
import com.b3dgs.lionengine.runtime.SceneManager;

/**
 * The first scene in the loop: created when entered, on the thread of the loop, which owns its images; presented;
 * released when left.
 */
final class Stage implements Scene
{
    /** The logical width of the frame, in pixels. */
    private final int width;
    /** The logical height of the frame, in pixels. */
    private final int height;
    /** The renderer to present frames with. */
    private final RenderBackend renderer;
    /** The input of the player. */
    private final InputState input;
    /** Where the sounds go. */
    private final SoundOutput sound;
    /** The texts. */
    private final StringTable strings;
    /** Tells if the player has no keyboard. */
    private final BooleanSupplier touch;
    /** The scene, <code>null</code> outside the stage. */
    private FirstScene scene;

    /**
     * Create the stage.
     * 
     * @param width The logical width of the frame, in pixels.
     * @param height The logical height of the frame, in pixels.
     * @param renderer The renderer to present frames with.
     * @param input The input of the player, advanced before each update.
     * @param sound Where the sounds go, opened before the loop starts.
     * @param strings The texts.
     * @param touch Tells if the player has a touch screen and no keyboard, asked at each step.
     */
    Stage(int width,
          int height,
          RenderBackend renderer,
          InputState input,
          SoundOutput sound,
          StringTable strings,
          BooleanSupplier touch)
    {
        this.width = width;
        this.height = height;
        this.renderer = renderer;
        this.input = input;
        this.sound = sound;
        this.strings = strings;
        this.touch = touch;
    }

    /**
     * Create the scenes of the game, this one entered when the loop starts.
     * 
     * @return The scenes.
     */
    SceneManager open()
    {
        final SceneManager scenes = new SceneManager();
        scenes.switchTo(this);
        return scenes;
    }

    @Override
    public void enter()
    {
        final Resources resources = Game.createResources();
        final TextureStore textures = renderer.getTextureStore();
        scene = new FirstScene(width, height, resources, textures, input);
        scene.showInterface(resources, textures, strings, touch);
        sound.getAudio().ifPresent(audio -> scene.setSounds(new SoundScene(audio, resources)));
    }

    @Override
    public void update(double stepSeconds)
    {
        scene.update(stepSeconds);
    }

    @Override
    public void render(double alpha, double unscaledDeltaSeconds)
    {
        renderer.present(scene.render(alpha));
    }

    @Override
    public void exit()
    {
        scene.close();
        scene = null;
    }

    @Override
    public void dispose()
    {
        // All is released when left.
    }
}
