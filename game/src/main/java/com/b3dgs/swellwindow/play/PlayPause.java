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
import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.screen.SessionOptions;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.SettingsChoices;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;

/**
 * The pause of a session, over the beach and the interface of the session: go on, look at the skills, read the keys,
 * change the options, or end it. The focus is on the button that goes on, and going back does the same: only the last
 * button ends it, under the line that says what it changes.
 */
final class PlayPause implements AutoCloseable
{
    /** Identifier of the button that goes on with the session. */
    static final String KEEP = "keep";
    /** Identifier of the button that shows the keys. */
    static final String KEYS_PAGE = "keys";
    /** Identifier of the button that opens the options. */
    static final String OPTIONS_PAGE = "options";
    /** Identifier of the button that shows the skills. */
    static final String SKILLS_PAGE = "skills";
    /** Identifier of the button that ends the session. */
    static final String END = "end";

    /** Start of the keys of the texts. */
    private static final String GROUP = "pause.";
    /** Left of the panel. */
    private static final int PANEL_LEFT = 330;
    /** Space between the panel and what it holds. */
    private static final int MARGIN = 24;
    /** Left of what the panel holds. */
    private static final int LEFT = PANEL_LEFT + MARGIN;
    /** Width of what the panel holds. */
    private static final int WIDTH = Tuning.VIEW_WIDTH - 2 * LEFT;
    /** Height of the buttons. */
    private static final int BUTTON_HEIGHT = 56;
    /** Space between two parts, room for the cursor. */
    private static final int SPACE = 14;
    /** Height of the line that says what the end changes, on two lines of text. */
    private static final int REASON_HEIGHT = 56;

    /** What to draw with. */
    private final ScreenArt art;
    /** The texts. */
    private final ScreenTexts texts;
    /** The flow, on the session. */
    private final Flow flow;
    /** The skills of the surfer. */
    private final Training training;
    /** The input of the widgets. */
    private final ScreenInput input;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** The end of the key of the text that says what the end changes. */
    private final String reason;
    /** The buttons, from the top. */
    private final List<String> buttons;
    /** The widgets. */
    private ScreenPage page;
    /** The keys, <code>null</code> when they are not shown. */
    private PlayKeys keys;
    /** The skills, <code>null</code> when they are not shown. */
    private PlaySkills skills;
    /** The options, <code>null</code> when they are not shown. */
    private SessionOptions options;
    /** If an option changed since they were taken. */
    private boolean chosen;
    /** If the player answered. */
    private boolean answered;
    /** If the player ends the session. */
    private boolean ending;

    /**
     * Pause a session.
     * 
     * @param art What to draw with.
     * @param flow The flow, on the session.
     * @param input The input of the widgets.
     * @param training The skills of the surfer, and what they learned.
     * @param reason The end of the key of the text that says what the end of the session changes.
     * @param keyboard <code>true</code> if there are keys to show, <code>false</code> on a touch screen alone.
     */
    PlayPause(ScreenArt art, Flow flow, ScreenInput input, Training training, String reason, boolean keyboard)
    {
        super();
        this.art = art;
        this.flow = flow;
        this.input = input;
        this.training = training;
        this.reason = reason;
        texts = art.getTexts();
        buttons = keyboard ? List.of(KEEP, SKILLS_PAGE, KEYS_PAGE, OPTIONS_PAGE, END)
                           : List.of(KEEP, SKILLS_PAGE, OPTIONS_PAGE, END);
        canvas = new ScreenCanvas(art, ScreenCanvas.LAYERS);
        open(KEEP);
    }

    /**
     * Show the panel.
     * 
     * @param focus The button that takes the focus.
     */
    private void open(String focus)
    {
        input.reset();
        page = new ScreenPage(art);
        for (final String id : buttons)
        {
            final int rank = buttons.indexOf(id);
            page.addButton(rank, id, getButton(rank), texts.get(GROUP + id), true, () -> press(id));
        }
        page.open(focus);
        compose();
    }

    /**
     * Do what a button does.
     * 
     * @param id Its identifier.
     */
    private void press(String id)
    {
        switch (id)
        {
            case SKILLS_PAGE -> skills = new PlaySkills(art, input, training, isKept());
            case KEYS_PAGE -> keys = new PlayKeys(art, input);
            case OPTIONS_PAGE -> options = new SessionOptions(art, flow, input);
            default -> answer(END.equals(id));
        }
    }

    /**
     * Check if the character keeps what it learns.
     * 
     * @return <code>true</code> in a game, <code>false</code> in a quick session.
     */
    private boolean isKept()
    {
        return flow.getCareer().flatMap(Career::getSession).isPresent();
    }

    /**
     * Take the answer.
     * 
     * @param end <code>true</code> to end the session.
     */
    private void answer(boolean end)
    {
        answered = true;
        ending = end;
    }

    /**
     * Get the height of all that the panel holds.
     * 
     * @return The height, in pixels.
     */
    private int getHeight()
    {
        return ScreenLayout.TITLE_HEIGHT + SPACE + buttons.size() * (BUTTON_HEIGHT + SPACE) + REASON_HEIGHT;
    }

    /**
     * Get the top of the title, for the panel to be in the middle of the frame.
     * 
     * @return The top.
     */
    private int getTop()
    {
        return (Tuning.VIEW_HEIGHT - getHeight()) / 2;
    }

    /**
     * Get the place of a button: the last one is under the line that says what it changes.
     * 
     * @param rank Its rank.
     * @return The place.
     */
    private ScreenArea getButton(int rank)
    {
        final int first = getTop() + ScreenLayout.TITLE_HEIGHT + SPACE;
        final int under = rank == buttons.size() - 1 ? REASON_HEIGHT : 0;
        return new ScreenArea(LEFT, first + rank * (BUTTON_HEIGHT + SPACE) + under, WIDTH, BUTTON_HEIGHT);
    }

    /**
     * Read the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        if (options != null)
        {
            final SettingsChoices before = flow.getSettings().getChoices();
            options.update(stepSeconds);
            chosen = chosen || !flow.getSettings().getChoices().equals(before);
            if (options.isClosed())
            {
                options.close();
                options = null;
                reopen(OPTIONS_PAGE);
            }
        }
        else if (skills != null)
        {
            skills.update(stepSeconds);
            if (skills.isClosed())
            {
                skills.close();
                skills = null;
                reopen(SKILLS_PAGE);
            }
        }
        else if (keys != null)
        {
            keys.update(stepSeconds);
            if (keys.isClosed())
            {
                keys.close();
                keys = null;
                reopen(KEYS_PAGE);
            }
        }
        else
        {
            updatePanel(stepSeconds);
        }
    }

    /**
     * Show the panel again, in the language chosen.
     * 
     * @param focus The button that takes the focus.
     */
    private void reopen(String focus)
    {
        page.close();
        open(focus);
    }

    /**
     * Read the player for a step of the panel.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void updatePanel(double stepSeconds)
    {
        page.update(input.read(), stepSeconds);
        page.takeAction().ifPresent(Runnable::run);
        if (page.takeBack())
        {
            answer(false);
        }
        if (page.takeChange())
        {
            compose();
        }
    }

    /**
     * Compose the panel.
     */
    private void compose()
    {
        final int top = getTop();
        final ScreenArea title = new ScreenArea(LEFT, top, WIDTH, ScreenLayout.TITLE_HEIGHT);
        final ScreenArea end = getButton(buttons.size() - 1);
        canvas.clear();
        canvas.shade();
        canvas.panel(new ScreenArea(PANEL_LEFT, top - MARGIN, WIDTH + 2 * MARGIN, getHeight() - SPACE + 2 * MARGIN));
        canvas.frame(ScreenFrame.TITLE, title);
        canvas.text(texts.get(GROUP + "title"), title, TextAlign.CENTER, ScreenLayout.LIGHT);
        canvas.text(texts.get(GROUP + reason),
                    new ScreenArea(LEFT, end.y() - REASON_HEIGHT - SPACE / 2, WIDTH, REASON_HEIGHT),
                    TextAlign.CENTER,
                    ScreenLayout.INK);
        page.compose(canvas);
    }

    /**
     * Draw the pause.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        if (options != null)
        {
            options.render(commands);
        }
        else if (skills != null)
        {
            skills.render(commands);
        }
        else if (keys != null)
        {
            keys.render(commands);
        }
        else
        {
            page.render(commands, canvas.getWidgetsLayer());
            canvas.render(commands);
        }
    }

    /**
     * Take the change of the options, once.
     * 
     * @return <code>true</code> if the player changed one.
     */
    boolean takeChosen()
    {
        final boolean taken = chosen;
        chosen = false;
        return taken;
    }

    /**
     * Check if the player answered.
     * 
     * @return <code>true</code> once answered.
     */
    boolean isAnswered()
    {
        return answered;
    }

    /**
     * Check if the player ends the session.
     * 
     * @return <code>true</code> if the session ends, <code>false</code> without an answer or if it goes on.
     */
    boolean isEnding()
    {
        return ending;
    }

    /**
     * Get the widgets of the panel.
     * 
     * @return The widgets.
     */
    ScreenPage getPage()
    {
        return page;
    }

    /**
     * Get what the panel shows.
     * 
     * @return What is shown.
     */
    ScreenCanvas getCanvas()
    {
        return canvas;
    }

    /**
     * Get the keys.
     * 
     * @return The keys, empty when they are not shown.
     */
    Optional<PlayKeys> getKeys()
    {
        return Optional.ofNullable(keys);
    }

    /**
     * Get the skills.
     * 
     * @return The skills, empty when they are not shown.
     */
    Optional<PlaySkills> getSkills()
    {
        return Optional.ofNullable(skills);
    }

    /**
     * Get the options.
     * 
     * @return The options, empty when they are not shown.
     */
    Optional<SessionOptions> getOptions()
    {
        return Optional.ofNullable(options);
    }

    @Override
    public void close()
    {
        page.close();
        getKeys().ifPresent(PlayKeys::close);
        getSkills().ifPresent(PlaySkills::close);
        getOptions().ifPresent(SessionOptions::close);
    }
}
