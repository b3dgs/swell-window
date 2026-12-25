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
import com.b3dgs.swellwindow.input.ScreenInput;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;

/**
 * The question asked before the player ends a session, over the beach and the interface of the session. The focus is on
 * the button that goes on with it, and going back does the same: only the other button ends it.
 */
final class PlayQuestion implements AutoCloseable
{
    /** Identifier of the button that goes on with the session. */
    static final String KEEP = "keep";
    /** Identifier of the button that ends the session. */
    static final String END = "end";

    /** The panel. */
    private static final ScreenArea PANEL = new ScreenArea(330, 240, 620, 232);
    /** The question. */
    private static final ScreenArea TITLE = new ScreenArea(354, 264, 572, ScreenLayout.TITLE_HEIGHT);
    /** Why it is asked. */
    private static final ScreenArea REASON_AREA = new ScreenArea(354, 310, 572, 56);
    /** Top of the buttons. */
    private static final int BUTTON_TOP = 388;
    /** Height of the buttons. */
    private static final int BUTTON_HEIGHT = 56;
    /** Width of the buttons. */
    private static final int BUTTON_WIDTH = 274;
    /** The button that goes on with the session. */
    private static final ScreenArea KEEP_AREA = new ScreenArea(354, BUTTON_TOP, BUTTON_WIDTH, BUTTON_HEIGHT);
    /** The button that ends the session. */
    private static final ScreenArea END_AREA = new ScreenArea(652, BUTTON_TOP, BUTTON_WIDTH, BUTTON_HEIGHT);

    /** The texts. */
    private final ScreenTexts texts;
    /** The input of the widgets. */
    private final ScreenInput input;
    /** The widgets. */
    private final ScreenPage page;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** The end of the key of the text that says why it is asked. */
    private final String reason;
    /** If the player answered. */
    private boolean answered;
    /** If the player ends the session. */
    private boolean ending;

    /**
     * Ask the question.
     * 
     * @param art What to draw with.
     * @param input The input of the widgets.
     * @param reason The end of the key of the text that says why it is asked.
     */
    PlayQuestion(ScreenArt art, ScreenInput input, String reason)
    {
        super();
        this.input = input;
        this.reason = reason;
        texts = art.getTexts();
        page = new ScreenPage(art);
        canvas = new ScreenCanvas(art, ScreenCanvas.LAYERS);
        page.addButton(0, KEEP, KEEP_AREA, texts.get("question.keep"), true, () -> answer(false));
        page.addButton(0, END, END_AREA, texts.get("question.end"), true, () -> answer(true));
        input.reset();
        page.open(KEEP);
        compose();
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
     * Read the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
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
     * Compose what is shown.
     */
    private void compose()
    {
        canvas.clear();
        canvas.shade();
        canvas.panel(PANEL);
        canvas.frame(ScreenFrame.TITLE, TITLE);
        canvas.text(texts.get("question.title"), TITLE, TextAlign.CENTER, ScreenLayout.LIGHT);
        canvas.text(texts.get("question." + reason), REASON_AREA, TextAlign.CENTER, ScreenLayout.INK);
        page.compose(canvas);
    }

    /**
     * Draw the question.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        page.render(commands, canvas.getWidgetsLayer());
        canvas.render(commands);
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

    @Override
    public void close()
    {
        page.close();
    }
}
