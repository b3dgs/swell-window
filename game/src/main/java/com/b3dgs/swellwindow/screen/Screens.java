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

import java.util.Optional;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.ui.UiInput;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerReport;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.screen.report.SumUp;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.DayClock;
import com.b3dgs.swellwindow.ui.ScreenArt;

/**
 * The screens of the menu and of the preparation, over one {@link Flow}: the screen of the flow is shown, and the
 * moves the player asks are asked to the flow. During a session the last screen takes no input, and stays drawn until
 * it is hidden; once the flow is back, its screen is shown. After the move to the next day, already done, a clock
 * shows the time that passes before the calendar of the new day, until it ends or the player presses. After a session,
 * its sum-up is there before the screen of the flow, until the player goes on. They are drawn over what the frame
 * already holds. To create, use and close on the thread that runs the game, once its renderer is attached.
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
    /** The clock of the day that passes, <code>null</code> for none. */
    private DayClock clock;
    /** The sum-up of the session just over, <code>null</code> for none. */
    private SumUp sumUp;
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
        art = new ScreenArt(resources, textures, createTexts(resources, strings, flow));
        show();
    }

    /**
     * Create the texts, in the language the player chooses.
     * 
     * @param resources The resources of the game.
     * @param strings The strings of the language of the system.
     * @param flow The flow.
     * @return The texts.
     */
    private static ScreenTexts createTexts(Resources resources, StringTable strings, Flow flow)
    {
        return new ScreenTexts(strings, flow.getSettings(), code -> Strings.load(resources, code));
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
        final int day = getDay();
        final boolean prepared = shown.isPreparation();
        if (sumUp != null)
        {
            read(input.read(), stepSeconds);
        }
        else if (clock != null)
        {
            pass(input.read(), stepSeconds);
        }
        else if (isShown() && view.update(input.read(), stepSeconds))
        {
            quit = view instanceof final MenuScreen menu && menu.isQuit();
            // the choices of a screen are not moves of the flow
            flow.save();
            show();
            if (prepared && getDay() == day + 1)
            {
                clock = new DayClock(art, getDay());
            }
        }
        else if (isShown() && art.getTexts().follow())
        {
            // the same screen, in the language just chosen
            show();
        }
    }

    /**
     * Get the day of the game in progress.
     * 
     * @return The day index, -1 without a game.
     */
    private int getDay()
    {
        return flow.getCareer().map(Career::getDay).orElse(Integer.valueOf(-1)).intValue();
    }

    /**
     * Go on with the clock of the day that passes, until its end or a press.
     * 
     * @param pressed The input of the player.
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void pass(UiInput pressed, double stepSeconds)
    {
        if (isPressed(pressed))
        {
            clock.skip();
        }
        else
        {
            clock.update(stepSeconds);
        }
        if (clock.isOver())
        {
            clock = null;
            input.reset();
        }
    }

    /**
     * Check if the player presses, whatever it is.
     * 
     * @param pressed The input of the player.
     * @return <code>true</code> if so.
     */
    private static boolean isPressed(UiInput pressed)
    {
        return pressed.isConfirmPressed() || pressed.isBackPressed() || pressed.isPrimaryPressed();
    }

    /**
     * Go on with the sum-up of the session, until the player has read it.
     * 
     * @param pressed The input of the player.
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void read(UiInput pressed, double stepSeconds)
    {
        sumUp.update(stepSeconds);
        if (isPressed(pressed))
        {
            sumUp.press();
        }
        if (sumUp.isOver())
        {
            sumUp = null;
            input.reset();
        }
    }

    /**
     * Tell the player what a session just over was, before the screen of the flow.
     * 
     * @param report The session.
     */
    public void tell(CareerReport report)
    {
        sumUp = new SumUp(art, report);
    }

    /**
     * Get the sum-up of the session just over.
     * 
     * @return The sum-up, empty once read.
     */
    public Optional<SumUp> getSumUp()
    {
        return Optional.ofNullable(sumUp);
    }

    /**
     * Get the clock of the day that passes.
     * 
     * @return The clock, empty when a screen is shown.
     */
    public Optional<DayClock> getClock()
    {
        return Optional.ofNullable(clock);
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
        if (sumUp != null)
        {
            sumUp.render(commands);
        }
        else if (clock != null)
        {
            clock.render(commands);
        }
        else if (view != null)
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
     *         and to end with {@link Flow#endSession(CareerCost, LogCount)}.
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
