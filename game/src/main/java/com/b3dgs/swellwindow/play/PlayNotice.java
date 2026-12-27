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
 * what happened to the equipment, or the way out by the dune, over the player that walks to it.
 */
final class PlayNotice
{
    /** The panel of the line, over the player in the water. */
    static final ScreenArea PANEL = new ScreenArea(290, 180, 700, 76);
    /** The panel of the way out, over the player at the bottom of the beach. */
    static final ScreenArea WAY_OUT = new ScreenArea(270, 420, 740, 136);
    /** Height of each of its two texts, on two lines. */
    private static final int TEXT_HEIGHT = 2 * ScreenLayout.LINE;
    /** Space over them. */
    private static final int TEXT_TOP = 8;
    /** Height of the bar that fills while the player leaves. */
    private static final int BAR_HEIGHT = 14;
    /** Width of that bar. */
    private static final int BAR_WIDTH = WAY_OUT.width() - 2 * ScreenLayout.PADDING;
    /** Color of the text that says what the end changes, and of the bar. */
    private static final int GOLD = 0xFFFFCF4D;
    /** Color of the empty bar. */
    private static final int EMPTY = 0xFF0F2C50;
    /** Scale of the icon of the button. */
    private static final int BUTTON_SCALE = 2;

    /** The texts. */
    private final ScreenTexts texts;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** If the button that looks at the sea from the sand is there. */
    private boolean eye;
    /** What is shown now. */
    private Look look = new Look(false, false, "", null);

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
     * Take if the button that looks at the sea from the sand is there, from the next line on.
     * 
     * @param there <code>true</code> if it can be pressed.
     */
    void setEye(boolean there)
    {
        eye = there;
    }

    /**
     * Show the button and a line.
     * 
     * @param button <code>true</code> for the button that pauses.
     * @param key The key of the text of the line, empty for none.
     */
    void show(boolean button, String key)
    {
        show(new Look(button, eye, key, null));
    }

    /**
     * Show the button and the way out by the dune.
     * 
     * @param button <code>true</code> for the button that pauses.
     * @param reason The end of the key of the text that says what the end of the session changes.
     * @param part How far the way out is, 0 before the dune, 1 at the end.
     */
    void showLeaving(boolean button, String reason, double part)
    {
        show(new Look(button, eye, "", new Leaving(reason, (int) Math.round(part * BAR_WIDTH))));
    }

    /**
     * Show what has to be.
     * 
     * @param next What to show.
     */
    private void show(Look next)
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
            composeButton(TouchButtons.PAUSE, "pause");
        }
        if (look.eye())
        {
            composeButton(TouchButtons.LOOK, "look");
        }
        if (!look.key().isEmpty())
        {
            canvas.frame(ScreenFrame.TITLE, PANEL);
            canvas.text(texts.get(look.key()),
                        PANEL.inset(ScreenLayout.PADDING),
                        TextAlign.CENTER,
                        ScreenLayout.LIGHT);
        }
        if (look.leaving() != null)
        {
            composeLeaving(look.leaving());
        }
    }

    /**
     * Compose the way out: what the player does, what the end of the session changes, and how far it is.
     * 
     * @param leaving The way out.
     */
    private void composeLeaving(Leaving leaving)
    {
        final int left = WAY_OUT.x() + ScreenLayout.PADDING;
        final int top = WAY_OUT.y() + TEXT_TOP;
        canvas.frame(ScreenFrame.TITLE, WAY_OUT);
        canvas.text(texts.get(leaving.filled() == 0 ? "leave.near" : "leave.now"),
                    new ScreenArea(left, top, BAR_WIDTH, TEXT_HEIGHT),
                    TextAlign.CENTER,
                    ScreenLayout.LIGHT);
        canvas.text(texts.get("pause." + leaving.reason()),
                    new ScreenArea(left, top + TEXT_HEIGHT, BAR_WIDTH, TEXT_HEIGHT),
                    TextAlign.CENTER,
                    GOLD);
        final int bar = top + 2 * TEXT_HEIGHT + 2;
        canvas.fill(new ScreenArea(left, bar, BAR_WIDTH, BAR_HEIGHT), EMPTY);
        canvas.fill(new ScreenArea(left, bar, leaving.filled(), BAR_HEIGHT), GOLD);
    }

    /**
     * Compose a button beside the compass.
     * 
     * @param area Its place.
     * @param icon Its icon.
     */
    private void composeButton(ScreenArea area, String icon)
    {
        final int margin = (area.width() - ScreenLayout.ICON * BUTTON_SCALE) / 2;
        canvas.frame(ScreenFrame.BUTTON, area);
        canvas.picture(ScreenSheet.ICONS, icon, area.x() + margin, area.y() + margin, 1.0, BUTTON_SCALE);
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
     * @param eye <code>true</code> for the button that looks at the sea.
     * @param key The key of the text of the line, empty for none.
     * @param leaving The way out by the dune, <code>null</code> away from it.
     */
    private record Look(boolean button, boolean eye, String key, Leaving leaving)
    {
        // Only values.
    }

    /**
     * The way out by the dune.
     * 
     * @param reason The end of the key of the text that says what the end of the session changes.
     * @param filled The width of the bar filled, in pixels, 0 before the dune.
     */
    private record Leaving(String reason, int filled)
    {
        // Only values.
    }
}
