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

import java.util.List;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;

/**
 * The keys of a session, shown from its pause: a line for each action, with its keys then its button of the mouse. They
 * are those of the file {@code input/controls.json}.
 */
final class PlayKeys implements AutoCloseable
{
    /** Identifier of the button that goes back to the pause. */
    static final String BACK = "back";

    /** The actions, from the top, by the end of the keys of their texts. */
    private static final List<String> ACTIONS = List.of("move", "act", "paddle", "far", "view", "lookout", "pause");
    /** The devices, by the end of the keys of their texts. */
    private static final List<String> DEVICES = List.of("keyboard", "mouse");
    /** Start of the keys of the texts. */
    private static final String GROUP = "keys.";
    /** Left of the panel. */
    private static final int PANEL_LEFT = 100;
    /** Space between the panel and what it holds. */
    private static final int MARGIN = 24;
    /** Left of what the panel holds. */
    private static final int LEFT = PANEL_LEFT + MARGIN;
    /** Width of what the panel holds. */
    private static final int WIDTH = Tuning.VIEW_WIDTH - 2 * LEFT;
    /** Width of the name of an action. */
    private static final int NAME_WIDTH = 320;
    /** Width of the keys of a device. */
    private static final int DEVICE_WIDTH = (WIDTH - NAME_WIDTH) / 2;
    /** Height of a line. */
    private static final int LINE_HEIGHT = 60;
    /** Space between two parts. */
    private static final int SPACE = 10;
    /** Height of the button. */
    private static final int BUTTON_HEIGHT = 56;
    /** Width of the button. */
    private static final int BUTTON_WIDTH = 240;
    /** Height of all that the panel holds. */
    private static final int HEIGHT = ScreenLayout.TITLE_HEIGHT
                                      + ScreenLayout.LINE
                                      + 2 * SPACE
                                      + ACTIONS.size() * (LINE_HEIGHT + SPACE)
                                      + BUTTON_HEIGHT;
    /** Top of the title. */
    private static final int TOP = (Tuning.VIEW_HEIGHT - HEIGHT) / 2;
    /** Top of the names of the devices. */
    private static final int DEVICE_TOP = TOP + ScreenLayout.TITLE_HEIGHT + SPACE;
    /** Top of the first line. */
    private static final int LINE_TOP = DEVICE_TOP + ScreenLayout.LINE + SPACE;

    /** The texts. */
    private final ScreenTexts texts;
    /** The input of the widgets. */
    private final ScreenInput input;
    /** The widgets. */
    private final ScreenPage page;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** If the player went back. */
    private boolean closed;

    /**
     * Show the keys.
     * 
     * @param art What to draw with.
     * @param input The input of the widgets.
     */
    PlayKeys(ScreenArt art, ScreenInput input)
    {
        super();
        this.input = input;
        texts = art.getTexts();
        canvas = new ScreenCanvas(art, ScreenCanvas.LAYERS);
        page = new ScreenPage(art);
        page.addButton(0,
                       BACK,
                       new ScreenArea((Tuning.VIEW_WIDTH - BUTTON_WIDTH) / 2,
                                      LINE_TOP + ACTIONS.size() * (LINE_HEIGHT + SPACE),
                                      BUTTON_WIDTH,
                                      BUTTON_HEIGHT),
                       texts.get("action." + BACK),
                       true,
                       () -> closed = true);
        input.reset();
        page.open(BACK);
        compose();
    }

    /**
     * Read the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        page.update(input.read(), stepSeconds);
        page.takeAction().ifPresent(Runnable::run);
        closed = closed || page.takeBack();
        if (page.takeChange())
        {
            compose();
        }
    }

    /**
     * Compose what is shown.
     */
    private void compose()
    {
        final ScreenArea title = new ScreenArea(LEFT, TOP, WIDTH, ScreenLayout.TITLE_HEIGHT);
        canvas.clear();
        canvas.shade();
        canvas.panel(new ScreenArea(PANEL_LEFT, TOP - MARGIN, WIDTH + 2 * MARGIN, HEIGHT + 2 * MARGIN));
        canvas.frame(ScreenFrame.TITLE, title);
        canvas.text(texts.get(GROUP + "title"), title, TextAlign.CENTER, ScreenLayout.LIGHT);
        for (final String device : DEVICES)
        {
            canvas.text(texts.get(GROUP + device),
                        new ScreenArea(getLeft(device), DEVICE_TOP, DEVICE_WIDTH - SPACE, ScreenLayout.LINE),
                        TextAlign.LEFT,
                        ScreenLayout.INK);
        }
        for (final String action : ACTIONS)
        {
            composeAction(action, LINE_TOP + ACTIONS.indexOf(action) * (LINE_HEIGHT + SPACE));
        }
        page.compose(canvas);
    }

    /**
     * Compose the line of an action.
     * 
     * @param action The action.
     * @param top The top of the line.
     */
    private void composeAction(String action, int top)
    {
        canvas.frame(ScreenFrame.INSET, new ScreenArea(LEFT, top, WIDTH, LINE_HEIGHT));
        canvas.text(texts.get(GROUP + action),
                    new ScreenArea(LEFT + ScreenLayout.PADDING,
                                   top,
                                   NAME_WIDTH - ScreenLayout.PADDING - SPACE,
                                   LINE_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        for (final String device : DEVICES)
        {
            canvas.text(texts.get(GROUP + action + "-" + device),
                        new ScreenArea(getLeft(device), top, DEVICE_WIDTH - SPACE, LINE_HEIGHT),
                        TextAlign.LEFT,
                        ScreenLayout.INK);
        }
    }

    /**
     * Get the left of the keys of a device.
     * 
     * @param device The device.
     * @return The left.
     */
    private static int getLeft(String device)
    {
        return LEFT + NAME_WIDTH + DEVICES.indexOf(device) * DEVICE_WIDTH;
    }

    /**
     * Draw the keys.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        page.render(commands, canvas.getWidgetsLayer());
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
     * Check if the player went back.
     * 
     * @return <code>true</code> once asked.
     */
    boolean isClosed()
    {
        return closed;
    }

    @Override
    public void close()
    {
        page.close();
    }
}
