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
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.screen.skill.SkillGrid;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;

/**
 * The skills of the surfer, shown from the pause of its session (REQ-04): what it learned since the start of it, that
 * counts from the next one, and what each skill gives now.
 */
final class PlaySkills implements AutoCloseable
{
    /** Identifier of the button that goes back to the pause. */
    static final String BACK = "back";

    /** Space between the panel and what it holds. */
    private static final int MARGIN = 20;
    /** The title. */
    private static final ScreenArea TITLE = new ScreenArea(ScreenLayout.LEFT,
                                                           ScreenLayout.TITLE_TOP,
                                                           ScreenLayout.WIDTH,
                                                           ScreenLayout.TITLE_HEIGHT);
    /** Width of the button. */
    private static final int BUTTON_WIDTH = 240;
    /** The button. */
    private static final ScreenArea BUTTON = new ScreenArea((Tuning.VIEW_WIDTH - BUTTON_WIDTH) / 2,
                                                            594,
                                                            BUTTON_WIDTH,
                                                            ScreenLayout.BUTTON_HEIGHT);
    /** The panel. */
    private static final ScreenArea PANEL = new ScreenArea(TITLE.x() - MARGIN,
                                                           TITLE.y() - MARGIN,
                                                           TITLE.width() + 2 * MARGIN,
                                                           BUTTON.y() + BUTTON.height() - TITLE.y() + 2 * MARGIN);

    /** The texts. */
    private final ScreenTexts texts;
    /** The input of the widgets. */
    private final ScreenInput input;
    /** The widgets. */
    private final ScreenPage page;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** The skills. */
    private final SkillGrid grid;
    /** If the player went back. */
    private boolean closed;

    /**
     * Show the skills.
     * 
     * @param art What to draw with.
     * @param input The input of the widgets.
     * @param training The skills of the surfer.
     * @param kept <code>true</code> if the character keeps what it learns, <code>false</code> in a quick session.
     */
    PlaySkills(ScreenArt art, ScreenInput input, Training training, boolean kept)
    {
        super();
        this.input = input;
        texts = art.getTexts();
        canvas = new ScreenCanvas(art, ScreenCanvas.LAYERS);
        page = new ScreenPage(art);
        final Skills skills = training.getSkills();
        grid = new SkillGrid(texts, kept ? training.getLearned() : skills, skills, skills);
        SkillGrid.addTo(page, 0);
        page.addButton(SkillGrid.ROWS, BACK, BUTTON, texts.get("action." + BACK), true, () -> closed = true);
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
        canvas.clear();
        canvas.shade();
        canvas.panel(PANEL);
        canvas.frame(ScreenFrame.TITLE, TITLE);
        canvas.text(texts.get("pause.skills"), TITLE, TextAlign.CENTER, ScreenLayout.LIGHT);
        grid.compose(canvas, page.getFocus().orElse(""));
        page.compose(canvas);
    }

    /**
     * Draw the skills.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        page.render(commands, canvas.getWidgetsLayer());
        canvas.render(commands);
    }

    /**
     * Get the widgets.
     * 
     * @return The widgets.
     */
    ScreenPage getPage()
    {
        return page;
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
