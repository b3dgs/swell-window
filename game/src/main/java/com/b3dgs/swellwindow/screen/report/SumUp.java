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
package com.b3dgs.swellwindow.screen.report;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.career.CareerReport;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenCue;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The sum-up of a session just over (REQ-18), over the beach before the next screen: what was done in it, then what it
 * taught, in numbers that count up. All of it is there within a few seconds, or at the first press; the next press goes
 * on. The session is already saved.
 */
public final class SumUp
{
    /** Color of the scores and of the records, on the dark bands. */
    static final int GOLD = 0xFFFFCF4D;

    /** Space between the panel and what it holds. */
    private static final int MARGIN = 16;
    /** Space between two parts. */
    private static final int SPACE = 14;
    /** Height of the title. */
    private static final int TITLE_HEIGHT = 48;
    /** Scale of the title. */
    private static final int TITLE_SCALE = 3;
    /** Width of the button. */
    private static final int BUTTON_WIDTH = 300;
    /** Start of the keys of the titles. */
    private static final String TITLE = "sum-up.title-";

    /** The texts and the pictures. */
    private final ScreenArt art;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** The session. */
    private final CareerReport report;
    /** What was done. */
    private final ReportCards cards;
    /** What was learned. */
    private final ReportGains gains;
    /** The time. */
    private final ReportTime time;
    /** If the player went on. */
    private boolean over;

    /**
     * Create the page at its start.
     * 
     * @param art What to draw with.
     * @param report The session.
     */
    public SumUp(ScreenArt art, CareerReport report)
    {
        super();
        this.art = art;
        this.report = report;
        canvas = new ScreenCanvas(art);
        cards = new ReportCards(art.getTexts(), report);
        gains = new ReportGains(art.getTexts(), report);
        time = new ReportTime(gains.getCount(), report.isBest());
        compose();
    }

    /**
     * Go on, until nothing moves.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        time.update(stepSeconds);
        follow();
    }

    /**
     * Take a press of the player: it shows all at once, or goes on once all is there.
     */
    public void press()
    {
        if (time.isReady())
        {
            over = true;
            art.tell(ScreenCue.CHOOSE);
        }
        else
        {
            time.skip();
            follow();
        }
    }

    /**
     * Follow the time: the sounds of what starts, then what is shown.
     */
    private void follow()
    {
        tell();
        if (time.isMoving())
        {
            compose();
        }
    }

    /**
     * Tell what starts in the step by a sound, and the end of the counts.
     */
    private void tell()
    {
        boolean starts = false;
        for (int rank = 0; rank < ReportCards.COUNT; rank++)
        {
            starts = starts || time.isPassing(ReportTime.getCardStart(rank));
        }
        for (int rank = 0; rank < gains.getCount(); rank++)
        {
            starts = starts || time.isPassing(ReportTime.getGainStart(rank));
        }
        if (starts)
        {
            art.tell(ScreenCue.MOVE);
        }
        if (time.isCompleting())
        {
            art.tell(report.isBest() ? ScreenCue.BUY : ScreenCue.CHOOSE);
        }
    }

    /**
     * Compose what is there, in the middle of the frame.
     */
    private void compose()
    {
        final ScreenTexts texts = art.getTexts();
        final int height = TITLE_HEIGHT
                           + cards.getHeight()
                           + gains.getHeight()
                           + ScreenLayout.BUTTON_HEIGHT
                           + 3 * SPACE;
        final int top = (Tuning.VIEW_HEIGHT - height) / 2;
        final ScreenArea title = new ScreenArea(ScreenLayout.LEFT, top, ScreenLayout.WIDTH, TITLE_HEIGHT);
        canvas.clear();
        canvas.shade();
        canvas.panel(new ScreenArea(ScreenLayout.LEFT - MARGIN,
                                    top - MARGIN,
                                    ScreenLayout.WIDTH + 2 * MARGIN,
                                    height + 2 * MARGIN));
        canvas.frame(ScreenFrame.TITLE, title);
        canvas.text(texts.get(TITLE + getMood()), title, TextAlign.CENTER, ScreenLayout.LIGHT, TITLE_SCALE);
        final int first = top + TITLE_HEIGHT + SPACE;
        cards.compose(canvas, first, time);
        gains.compose(canvas, first + cards.getHeight() + SPACE, time);
        if (time.isReady())
        {
            final ScreenArea button = new ScreenArea((Tuning.VIEW_WIDTH - BUTTON_WIDTH) / 2,
                                                     top + height - ScreenLayout.BUTTON_HEIGHT,
                                                     BUTTON_WIDTH,
                                                     ScreenLayout.BUTTON_HEIGHT);
            canvas.frame(ScreenFrame.BUTTON_FOCUSED, button);
            canvas.text(texts.get("menu.continue"), button, TextAlign.CENTER, ScreenLayout.INK);
        }
        if (report.isBest() && time.isReady())
        {
            ReportSparks.compose(canvas, time.getAfter());
        }
    }

    /**
     * Get how the session went.
     * 
     * @return The end of the key of the title.
     */
    private String getMood()
    {
        final String waves = report.count().waves().count() == 0 ? "none" : "good";
        final String kept = report.isBest() ? "best" : waves;
        return report.count().isShort() ? "short" : kept;
    }

    /**
     * Check if all is there.
     * 
     * @return <code>true</code> if the next press goes on.
     */
    public boolean isReady()
    {
        return time.isReady();
    }

    /**
     * Check if the player went on.
     * 
     * @return <code>true</code> once nothing is left to show.
     */
    public boolean isOver()
    {
        return over;
    }

    /**
     * Get the score shown.
     * 
     * @return The points of experience.
     */
    public int getScore()
    {
        return gains.getScore(time);
    }

    /**
     * Get what is shown.
     * 
     * @return What is shown.
     */
    public ScreenCanvas getCanvas()
    {
        return canvas;
    }

    /**
     * Draw the page.
     * 
     * @param commands The frame to fill.
     */
    public void render(CommandBuffer commands)
    {
        canvas.render(commands);
    }
}
