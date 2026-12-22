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

import java.util.Optional;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The screens of the menu and of the preparation, over one {@link Flow}: the screen of the flow is shown, and the moves
 * the player asks are asked to the flow. During a session nothing is shown; once the flow is back from it, its screen
 * is. To create, use and close on the thread that runs the game, once its renderer is attached.
 */
public final class Screens implements AutoCloseable
{
    /** Drawing commands expected in a frame. */
    private static final int COMMAND_CAPACITY = 2048;

    /** The flow. */
    private final Flow flow;
    /** What to draw with. */
    private final ScreenArt art;
    /** The input of the widgets. */
    private final ScreenInput input;
    /** The frame, filled again at each rendering. */
    private final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, COMMAND_CAPACITY);
    /** The screen of the flow that is shown. */
    private FlowScreen shown;
    /** The screen shown, <code>null</code> during a session. */
    private ScreenView view;
    /** <code>true</code> if the player asked to leave the game. */
    private boolean quit;

    /**
     * Create the screens and show the one of the flow.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer that presents the frames.
     * @param strings The texts, of {@link Strings#load(Resources, String)}.
     * @param input The input of the player, with the actions of {@link Controls}, advanced before each update.
     * @param flow The flow.
     */
    public Screens(Resources resources, TextureStore textures, StringTable strings, InputState input, Flow flow)
    {
        super();
        this.flow = flow;
        this.input = new ScreenInput(input);
        art = new ScreenArt(resources, textures, new ScreenTexts(strings));
        show();
    }

    /**
     * Do what the player asks in a step. If the flow was moved by another, its screen is shown first.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        if (shown != flow.getScreen())
        {
            show();
        }
        quit = false;
        if (view != null && view.update(input.read(), stepSeconds))
        {
            quit = view instanceof final MenuScreen menu && menu.isQuit();
            show();
        }
    }

    /**
     * Fill the frame with the screen shown.
     * 
     * @return The frame to present, empty during a session.
     */
    public CommandBuffer render()
    {
        frame.clear();
        if (view != null)
        {
            view.render(frame);
        }
        return frame;
    }

    /**
     * Check if a screen is shown.
     * 
     * @return <code>true</code> if one is, <code>false</code> during a session, to play with {@link Flow#getSession()}
     *         and to end with {@link Flow#endSession(CareerCost)}.
     */
    public boolean isShown()
    {
        return view != null;
    }

    /**
     * Check if the player asked to leave the game, going back from the menu.
     * 
     * @return <code>true</code> if asked in the last update.
     */
    public boolean isQuitAsked()
    {
        return quit;
    }

    /**
     * Release the images of the screens, which must not be used any more.
     */
    @Override
    public void close()
    {
        closeView();
        art.close();
    }

    /**
     * Get the screen shown.
     * 
     * @return The screen, <code>null</code> during a session.
     */
    ScreenView getView()
    {
        return view;
    }

    /**
     * Show the screen of the flow as it is now. The focus stays on the same widget of the same screen if it can.
     */
    private void show()
    {
        final FlowScreen screen = flow.getScreen();
        final String focus = view != null && screen == shown ? view.getPage().getFocus().orElse("") : "";
        closeView();
        shown = screen;
        input.reset();
        view = ScreenView.create(art, flow);
        // no screen during a session
        Optional.ofNullable(view).ifPresent(next -> next.open(focus));
    }

    /**
     * Close the screen shown.
     */
    private void closeView()
    {
        if (view != null)
        {
            view.close();
            view = null;
        }
    }
}
