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
import com.b3dgs.lionengine.ui.UiInput;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenPage;

/**
 * A screen, made for the state of the {@link Flow} when it opens: after a move, another is made. It has no rule of its
 * own.
 */
public abstract class ScreenView implements AutoCloseable
{
    /** What to draw with. */
    protected final ScreenArt art;
    /** The texts. */
    protected final ScreenTexts texts;
    /** The flow. */
    protected final Flow flow;
    /** The widgets. */
    protected final ScreenPage page;
    /** What is shown. */
    private final ScreenCanvas canvas;

    /**
     * Create a screen, to open once its widgets are added.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     */
    ScreenView(ScreenArt art, Flow flow)
    {
        this(art, flow, 0);
    }

    /**
     * Create a screen over what is already drawn, to open once its widgets are added.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     * @param base The first layer.
     */
    ScreenView(ScreenArt art, Flow flow, int base)
    {
        super();
        this.art = art;
        this.flow = flow;
        texts = art.getTexts();
        page = new ScreenPage(art);
        canvas = new ScreenCanvas(art, base);
    }

    /**
     * Create the screen of a flow, to open.
     * 
     * @param art What to draw with.
     * @param flow The flow, not on a session.
     * @return The screen.
     */
    static ScreenView create(ScreenArt art, Flow flow)
    {
        return switch (flow.getScreen())
        {
            case CONFIRM -> new ConfirmScreen(art, flow);
            case OPTIONS -> new OptionsScreen(art, flow);
            case QUICK_SESSION -> new QuickScreen(art, flow);
            case MENU -> new MenuScreen(art, flow);
            default -> PreparationScreen.createTab(art, flow);
        };
    }

    /**
     * Get the widget that takes the focus when the player comes to the screen.
     * 
     * @return Its identifier.
     */
    abstract String getFirstFocus();

    /**
     * Get the widget that takes the focus when the first one cannot.
     * 
     * @return Its identifier.
     */
    abstract String getOtherFocus();

    /**
     * Compose what is shown, without the texts of the buttons.
     * 
     * @param target What is shown, empty.
     */
    abstract void compose(ScreenCanvas target);

    /**
     * Follow the pointer out of the widgets.
     * 
     * @param input The input of the widgets.
     * @return <code>true</code> if what is shown changed.
     */
    boolean point(UiInput input)
    {
        return false;
    }

    /**
     * Follow the time, for what changes without the player.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moved <code>true</code> if the player changed something in the step, such as the focus.
     * @return <code>true</code> if what is shown changes.
     */
    boolean follow(double stepSeconds, boolean moved)
    {
        return false;
    }

    /**
     * Go back from the screen.
     */
    abstract void back();

    /**
     * Open the screen.
     * 
     * @param focus The widget that keeps the focus if it can, empty for none.
     */
    final void open(String focus)
    {
        page.open(focus, getFirstFocus(), getOtherFocus());
        refresh();
    }

    /**
     * Do what the player asks.
     * 
     * @param input The input of the widgets.
     * @param stepSeconds The duration of the step, in seconds.
     * @return <code>true</code> if a move was asked, so that the screen may be out of date.
     */
    final boolean update(UiInput input, double stepSeconds)
    {
        page.update(input, stepSeconds);
        final boolean moved = page.takeChange();
        final boolean pointed = point(input);
        final boolean followed = follow(stepSeconds, moved);
        final boolean changed = moved || pointed || followed;
        final Runnable action = page.takeBack() ? this::back : page.takeAction().orElse(null);
        if (action != null)
        {
            action.run();
        }
        else if (changed)
        {
            refresh();
        }
        return action != null;
    }

    /**
     * Draw the screen.
     * 
     * @param commands The frame to fill.
     */
    final void render(CommandBuffer commands)
    {
        page.render(commands, canvas.getWidgetsLayer());
        canvas.render(commands);
    }

    /**
     * Get the widgets.
     * 
     * @return The widgets.
     */
    public final ScreenPage getPage()
    {
        return page;
    }

    /**
     * Get what is shown.
     * 
     * @return What is shown.
     */
    public final ScreenCanvas getCanvas()
    {
        return canvas;
    }

    @Override
    public final void close()
    {
        page.close();
    }

    /**
     * Compose again what is shown.
     */
    private void refresh()
    {
        canvas.clear();
        compose(canvas);
        page.compose(canvas);
    }
}
