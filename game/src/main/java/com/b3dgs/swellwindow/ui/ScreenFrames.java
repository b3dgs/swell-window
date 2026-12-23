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

import com.b3dgs.lionengine.graphics.BitmapFont;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.ui.Label;
import com.b3dgs.lionengine.ui.Page;
import com.b3dgs.lionengine.ui.UiScreen;
import com.b3dgs.lionengine.ui.UiTheme;
import com.b3dgs.lionengine.ui.WidgetState;

/**
 * Draws the frames of the screens at any size, and gives the buttons theirs. The engine stretches an image for a widget
 * only, so each frame is the one of an empty label, moved to the place asked.
 */
final class ScreenFrames implements AutoCloseable
{
    /** The images of the game. */
    private final ImageCache images;
    /** The textures of the renderer. */
    private final TextureStore textures;
    /** The theme of the widgets, a button in each of its states. */
    private final UiTheme theme;
    /** The label of each frame. */
    private final Map<ScreenFrame, Label> labels = new EnumMap<>(ScreenFrame.class);

    /**
     * Create the frames.
     * 
     * @param font The font of the widgets.
     * @param images The images of the game.
     * @param textures The textures of the renderer.
     */
    ScreenFrames(BitmapFont font, ImageCache images, TextureStore textures)
    {
        super();
        this.images = images;
        this.textures = textures;
        final UiTheme plain = new UiTheme(font).withScale(ScreenLayout.SCALE)
                                               .withFillColor(WidgetState.FOCUSED, UiTheme.NO_FILL)
                                               .withFillColor(WidgetState.PRESSED, UiTheme.NO_FILL);
        theme = plain.withImage(WidgetState.NORMAL, ScreenFrame.BUTTON.getSlice())
                     .withImage(WidgetState.FOCUSED, ScreenFrame.BUTTON_FOCUSED.getSlice())
                     .withImage(WidgetState.PRESSED, ScreenFrame.BUTTON_PRESSED.getSlice())
                     .withImage(WidgetState.DISABLED, ScreenFrame.BUTTON_DISABLED.getSlice());
        for (final ScreenFrame frame : ScreenFrame.values())
        {
            final UiScreen screen = new UiScreen(plain.withImage(WidgetState.NORMAL, frame.getSlice()),
                                                 images,
                                                 textures);
            final Page page = new Page(screen);
            final Label label = new Label(frame.name(), "");
            page.add(label);
            screen.open(page);
            labels.put(frame, label);
        }
    }

    /**
     * Create the widgets of a screen, to close with it.
     * 
     * @return The widgets, none yet.
     */
    UiScreen createWidgets()
    {
        return new UiScreen(theme, images, textures);
    }

    /**
     * Draw a frame.
     * 
     * @param commands The frame to fill.
     * @param layer The layer.
     * @param frame The frame to draw.
     * @param area Its place.
     */
    void draw(CommandBuffer commands, int layer, ScreenFrame frame, ScreenArea area)
    {
        final Label label = labels.get(frame);
        label.setBounds(area.x(), area.y(), area.width(), area.height());
        label.getPage().getScreen().render(commands, layer);
    }

    @Override
    public void close()
    {
        for (final Label label : labels.values())
        {
            label.getPage().getScreen().close();
        }
    }
}
