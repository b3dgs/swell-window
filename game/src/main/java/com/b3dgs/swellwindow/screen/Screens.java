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

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArt;

/**
 * The screens of the menu and of the preparation, over one {@link Flow}: the screen of the flow is shown, and the moves
 * the player asks are asked to the flow. During a session the last screen takes no input, and stays drawn until it is
 * hidden; once the flow is back, its screen is shown. They are drawn over what the frame already holds. To create,
 * use and close on the thread that runs the game, once its renderer is attached.
 */
public final class Screens implements AutoCloseable
{
    /** The flow. */
    private final Flow flow;
    /** What to draw with. */
    private final ScreenArt art;
    /** The input of the widgets. */
    private final ScreenInput input;
    /** The screen of the flow that is shown. */
    private FlowScreen shown;
    /** The screen drawn, <code>null</code> once hidden. */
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
        art = new ScreenArt(resources, textures, new ScreenTexts(strings, flow.getSettings()));
        show();
    }

    /**
     * Do what the player asks in a step. If the flow was moved by another, its screen is shown first.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        follow();
        quit = false;
        if (isShown() && view.update(input.read(), stepSeconds))
        {
            quit = view instanceof final MenuScreen menu && menu.isQuit();
            // the choices of a screen are not moves of the flow
            flow.save();
            show();
        }
    }

    /**
     * Show the screen of the flow if it was moved by another.
     */
    public void follow()
    {
        if (shown != flow.getScreen())
        {
            show();
        }
    }

    /**
     * Draw the screen over the frame, nothing once hidden.
     * 
     * @param commands The frame to fill, in the pixels of the logical frame.
     */
    public void render(CommandBuffer commands)
    {
        if (view != null)
        {
            view.render(commands);
        }
    }

    /**
     * Hide the last screen, once the session is shown.
     */
    public void hide()
    {
        closeView();
    }

    /**
     * Check if a screen is shown.
     * 
     * @return <code>true</code> if one is, <code>false</code> during a session, to play with {@link Flow#getSession()}
     *         and to end with {@link Flow#endSession(CareerCost)}.
     */
    public boolean isShown()
    {
        return shown != FlowScreen.SESSION;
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
     * Get what the screens are drawn with.
     * 
     * @return The art, closed with the screens.
     */
    public ScreenArt getArt()
    {
        return art;
    }

    /**
     * Get the screen drawn.
     * 
     * @return The screen, <code>null</code> once hidden.
     */
    public ScreenView getView()
    {
        return view;
    }

    /**
     * Show the screen of the flow as it is now. The focus stays on the same widget of the same screen if it can. A
     * session has none: the last one stays.
     */
    private void show()
    {
        final FlowScreen screen = flow.getScreen();
        final String focus = view != null && screen == shown ? view.getPage().getFocus().orElse("") : "";
        shown = screen;
        input.reset();
        if (isShown())
        {
            closeView();
            view = ScreenView.create(art, flow);
            view.open(focus);
        }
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
