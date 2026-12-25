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
package com.b3dgs.swellwindow.screen;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;

/**
 * The options over a session that waits, until the player goes back to it. They are the ones of the menu, without the
 * difficulty.
 */
public final class SessionOptions implements AutoCloseable
{
    /** What to draw with. */
    private final ScreenArt art;
    /** The flow. */
    private final Flow flow;
    /** The input of the widgets. */
    private final ScreenInput input;
    /** The options, in the language chosen. */
    private OptionsScreen view;

    /**
     * Open the options.
     * 
     * @param art What to draw with.
     * @param flow The flow, on a session.
     * @param input The input of the widgets.
     */
    public SessionOptions(ScreenArt art, Flow flow, ScreenInput input)
    {
        super();
        this.art = art;
        this.flow = flow;
        this.input = input;
        open("");
    }

    /**
     * Show the options.
     * 
     * @param focus The widget that takes the focus, empty for the first one.
     */
    private void open(String focus)
    {
        input.reset();
        view = new OptionsScreen(art, flow, ScreenCanvas.LAYERS, true);
        view.open(focus);
    }

    /**
     * Read the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        view.update(input.read(), stepSeconds);
        if (art.getTexts().follow())
        {
            final String focus = view.getPage().getFocus().orElse("");
            view.close();
            open(focus);
        }
    }

    /**
     * Draw the options.
     * 
     * @param commands The frame to fill.
     */
    public void render(CommandBuffer commands)
    {
        view.render(commands);
    }

    /**
     * Get the screen of the options.
     * 
     * @return The screen, to read only.
     */
    public ScreenView getView()
    {
        return view;
    }

    /**
     * Check if the player went back.
     * 
     * @return <code>true</code> once asked.
     */
    public boolean isClosed()
    {
        return view.isClosed();
    }

    @Override
    public void close()
    {
        view.close();
    }
}
