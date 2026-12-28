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
package com.b3dgs.swellwindow.ui;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.lionengine.graphics.BitmapFont;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageAtlas;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGrid;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * What the screens are drawn with: the font, the frames, the sheets and the texts, and what they tell by a sound. It
 * owns its images.
 */
public final class ScreenArt implements AutoCloseable
{
    /** The textures of the renderer. */
    private final TextureStore textures;
    /** The sheets. */
    private final SheetGroup sheets;
    /** The atlas of the sheets. */
    private final ImageAtlas atlas;
    /** The font. */
    private final BitmapFont font;
    /** The frames. */
    private final ScreenFrames frames;
    /** The sheets by name. */
    private final Map<ScreenSheet, SpriteSheet> loaded = new EnumMap<>(ScreenSheet.class);
    /** The name of the game. */
    private final Image title;
    /** A white pixel. */
    private final int pixel;
    /** The texts. */
    private final ScreenTexts texts;
    /** What was told since it was last taken, <code>null</code> for nothing. */
    private ScreenCue cue;

    /**
     * Load what the screens are drawn with.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer.
     * @param texts The texts.
     */
    public ScreenArt(Resources resources, TextureStore textures, ScreenTexts texts)
    {
        super();
        this.textures = textures;
        this.texts = texts;
        final ImageCache images = new ImageCache(resources, textures);
        atlas = ScreenSheet.loadAtlas(resources, images);
        sheets = new SheetGroup(images);
        final ResourceKey fontKey = new ResourceKey("fonts/font.png");
        font = new BitmapFont(sheets.add(fontKey,
                                         fontKey,
                                         new SheetGrid(ScreenLayout.FONT_WIDTH, ScreenLayout.FONT_HEIGHT)),
                              Strings.FONT_CHARACTERS + Strings.NO_BREAK,
                              ScreenLayout.FONT_WIDTH);
        frames = new ScreenFrames(font, images, textures);
        for (final ScreenSheet sheet : ScreenSheet.values())
        {
            loaded.put(sheet, sheet.load(resources, sheets));
        }
        title = images.load(new ResourceKey("identity/title.png"));
        pixel = textures.create(1, 1, new int[]
        {
            0xFFFFFFFF
        });
    }

    @Override
    public void close()
    {
        textures.release(pixel);
        title.release();
        frames.close();
        sheets.release();
        atlas.release();
    }

    /**
     * Get the font.
     * 
     * @return The font.
     */
    BitmapFont getFont()
    {
        return font;
    }

    /**
     * Get the frames.
     * 
     * @return The frames.
     */
    ScreenFrames getFrames()
    {
        return frames;
    }

    /**
     * Get a sheet.
     * 
     * @param sheet The name of the sheet.
     * @return The sheet.
     */
    public SpriteSheet getSheet(ScreenSheet sheet)
    {
        return loaded.get(sheet);
    }

    /**
     * Get the name of the game.
     * 
     * @return The image.
     */
    public Image getTitle()
    {
        return title;
    }

    /**
     * Tell the player something by a sound. The strongest one since the last time they were taken wins.
     * 
     * @param told What is told.
     */
    public void tell(ScreenCue told)
    {
        if (cue == null || told.compareTo(cue) > 0)
        {
            cue = told;
        }
    }

    /**
     * Take what was told, once.
     * 
     * @return What was told, empty for nothing.
     */
    public Optional<ScreenCue> takeCue()
    {
        final Optional<ScreenCue> told = Optional.ofNullable(cue);
        cue = null;
        return told;
    }

    /**
     * Get a white pixel, for the plain areas.
     * 
     * @return The texture.
     */
    int getPixel()
    {
        return pixel;
    }

    /**
     * Get the texts.
     * 
     * @return The texts.
     */
    public ScreenTexts getTexts()
    {
        return texts;
    }
}
