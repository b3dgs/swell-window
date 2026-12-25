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

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * What a session shows over the beach: the small button that pauses it, and the line that says why it ends or
 * what happened to the equipment.
 */
final class PlayNotice
{
    /** The panel of the line, over the player in the water. */
    private static final ScreenArea PANEL = new ScreenArea(290, 180, 700, 76);
    /** Scale of the icon of the button. */
    private static final int BUTTON_SCALE = 2;

    /** The texts. */
    private final ScreenTexts texts;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** What is shown now. */
    private Look look = new Look(false, "");

    /**
     * Create a notice of nothing yet.
     * 
     * @param art What to draw with.
     */
    PlayNotice(ScreenArt art)
    {
        super();
        texts = art.getTexts();
        canvas = new ScreenCanvas(art, ScreenCanvas.LAYERS);
    }

    /**
     * Show what has to be.
     * 
     * @param next What to show.
     */
    void show(Look next)
    {
        if (!next.equals(look))
        {
            look = next;
            rewrite();
        }
    }

    /**
     * Write again what is shown.
     */
    void rewrite()
    {
        canvas.clear();
        if (look.button())
        {
            composeButton();
        }
        if (!look.key().isEmpty())
        {
            canvas.frame(ScreenFrame.TITLE, PANEL);
            canvas.text(texts.get(look.key()),
                        PANEL.inset(ScreenLayout.PADDING),
                        TextAlign.CENTER,
                        ScreenLayout.LIGHT);
        }
    }

    /**
     * Compose the button.
     */
    private void composeButton()
    {
        final ScreenArea area = TouchButtons.PAUSE;
        final int margin = (area.width() - ScreenLayout.ICON * BUTTON_SCALE) / 2;
        canvas.frame(ScreenFrame.BUTTON, area);
        canvas.picture(ScreenSheet.ICONS, "pause", area.x() + margin, area.y() + margin, 1.0, BUTTON_SCALE);
    }

    /**
     * Draw what is shown.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        canvas.render(commands);
    }

    /**
     * Get what is shown.
     * 
     * @return What is shown.
     */
    ScreenCanvas getCanvas()
    {
        return canvas;
    }

    /**
     * What is shown.
     * 
     * @param button <code>true</code> for the button that pauses.
     * @param key The key of the text of the line, empty for none.
     */
    record Look(boolean button, String key)
    {
        // Only values.
    }
}
