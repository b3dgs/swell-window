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
package com.b3dgs.swellwindow.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.input.ThumbStick;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Draws the interface of the session with the font, the frames and the icons of the screens, on dark panels that stand
 * out on the water and on the foam. A wave to dive under is green; one too strong is orange, with another icon and an
 * edge around the panel, as a section that closes on a ride.
 */
public final class HudPainter
{

    /** Icon of each way to go. */
    private static final Map<Facing, String> ARROWS = Map.of(Facing.RIGHT,
                                                             "arrow-east",
                                                             Facing.UP_RIGHT,
                                                             "arrow-north-east",
                                                             Facing.UP,
                                                             "arrow-north",
                                                             Facing.UP_LEFT,
                                                             "arrow-north-west",
                                                             Facing.LEFT,
                                                             "arrow-west",
                                                             Facing.DOWN_LEFT,
                                                             "arrow-south-west",
                                                             Facing.DOWN,
                                                             "arrow-south",
                                                             Facing.DOWN_RIGHT,
                                                             "arrow-south-east");

    /** Space between the bar of a gauge and the one of the pace under it. */
    private static final int PACE_GAP = 10;
    /** Height of the bar of the pace. */
    private static final int PACE = 10;
    /** Space between a key and the place of the icon it takes, around it. */
    private static final int KEY_MARGIN = 2;
    /** Side of a key of one character. */
    private static final int KEY = ScreenLayout.ICON + 2 * KEY_MARGIN;

    /** The stick under a thumb: the ground of a gauge. */
    private static final String DISC = "ground";
    /** How much larger than a gauge it is drawn. */
    private static final float STICK_SCALE = 2.0F;
    /** How much of it is seen. */
    private static final double STICK_ALPHA = 0.4;

    /** The texts. */
    private final ScreenTexts texts;
    /** The gauge. */
    private final ScreenCanvas timed;
    /** What is told beside the player or at an edge. */
    private final ScreenCanvas told;
    /** The other parts. */
    private final HudCornerPainter fixed;
    /** The stick under a thumb. */
    private final ScreenCanvas stick;
    /** The times of the session. */
    private final ScreenCanvas clock;
    /** The compass and the conditions. */
    private final HudSeaPainter sea;

    /**
     * Create a painter of nothing yet.
     * 
     * @param art What to draw with.
     */
    HudPainter(ScreenArt art)
    {
        super();
        texts = art.getTexts();
        timed = new ScreenCanvas(art);
        told = new ScreenCanvas(art);
        fixed = new HudCornerPainter(art);
        stick = new ScreenCanvas(art);
        clock = new ScreenCanvas(art);
        sea = new HudSeaPainter(art);
    }

    /**
     * Compose the stick under the thumb that leads.
     * 
     * @param held If there is one.
     * @param x The column of its middle, in pixels.
     * @param y The row of its middle, in pixels.
     */
    void compose(boolean held, int x, int y)
    {
        stick.clear();
        if (held)
        {
            final int radius = (int) ThumbStick.RADIUS;
            stick.picture(ScreenSheet.RINGS, DISC, x - radius, y - radius, STICK_ALPHA, STICK_SCALE);
        }
    }

    /**
     * Draw the interface.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        stick.render(commands);
        fixed.render(commands);
        clock.render(commands);
        sea.render(commands);
        told.render(commands);
        timed.render(commands);
    }

    /**
     * Compose the gauge.
     * 
     * @param gauge The gauge, <code>null</code> for none.
     */
    void compose(HudGauge gauge)
    {
        timed.clear();
        if (gauge != null)
        {
            final ScreenArea panel = gauge.panel();
            final int left = panel.x() + HudStyle.PADDING;
            final int top = panel.y() + HudStyle.TOP;
            if (gauge.action().isStrong())
            {
                timed.back(panel.inset(-HudStyle.OVER), HudStyle.STRONG);
            }
            timed.frame(ScreenFrame.TITLE, panel);
            timed.picture(gauge.action().getSheet(), gauge.action().getIcon(), left, top, 1.0);
            final int label = ScreenLayout.ICON + ScreenLayout.GAP;
            final ScreenArea place = new ScreenArea(left + label,
                                                    top,
                                                    ScreenTuning.HUD_GAUGE_WIDTH - label,
                                                    ScreenLayout.ICON);
            timed.text(getLabel(gauge), place, TextAlign.LEFT, getTint(gauge));
            final int bar = top + ScreenLayout.ICON + HudStyle.TOP;
            composeBar(gauge, left, bar);
            if (!gauge.pace().equals(HudGauge.Pace.NONE))
            {
                composePace(gauge.pace(), left, bar + HudStyle.BAR + PACE_GAP);
            }
        }
    }

    /**
     * Get the text of a gauge: what to do, then how it went.
     * 
     * @param gauge The gauge.
     * @return The text.
     */
    private String getLabel(HudGauge gauge)
    {
        final String label;
        if (gauge.result() == null)
        {
            label = texts.get(gauge.action().getKey());
        }
        else
        {
            label = texts.get("result", gauge.result());
        }
        return label;
    }

    /**
     * Get the color of the text of a gauge.
     * 
     * @param gauge The gauge.
     * @return The color.
     */
    private static int getTint(HudGauge gauge)
    {
        final int tint;
        if (gauge.result() == null)
        {
            tint = gauge.action().isStrong() ? HudStyle.STRONG_TEXT : HudStyle.BRIGHT;
        }
        else
        {
            tint = gauge.result().isPassed() ? HudStyle.GOOD : HudStyle.BAD_TEXT;
        }
        return tint;
    }

    /**
     * Compose the bar of a gauge: its window, the best moment and the cursor. The window of an action failed is out.
     * 
     * @param gauge The gauge.
     * @param left The left of the bar.
     * @param top The top of the bar.
     */
    private void composeBar(HudGauge gauge, int left, int top)
    {
        timed.fill(new ScreenArea(left, top, ScreenTuning.HUD_GAUGE_WIDTH, HudStyle.BAR), HudStyle.EMPTY);
        if (gauge.cursor() != HudGauge.NOT_YET)
        {
            final boolean lost = gauge.result() != null && !gauge.result().isPassed();
            final int open = gauge.action().isStrong() ? HudStyle.STRONG : HudStyle.GOOD;
            final int width = gauge.end() - gauge.start();
            timed.fill(new ScreenArea(left + gauge.start(), top, width, HudStyle.BAR), lost ? HudStyle.BAD : open);
            timed.fill(HudStyle.getNotch(left + gauge.best(), top, HudStyle.BAR), HudStyle.BEST);
            HudStyle.composeCursor(timed, left + gauge.cursor(), top);
        }
    }

    /**
     * Compose the bar of the pace: how fast the player paddles, and the mark of what the wave asks.
     * 
     * @param pace The pace.
     * @param left The left of the bar.
     * @param top The top of the bar.
     */
    private void composePace(HudGauge.Pace pace, int left, int top)
    {
        timed.fill(new ScreenArea(left, top, ScreenTuning.HUD_GAUGE_WIDTH, PACE), HudStyle.EMPTY);
        timed.fill(new ScreenArea(left, top, pace.width(), PACE), pace.isEnough() ? HudStyle.GOOD : HudStyle.STRONG);
        timed.fill(HudStyle.getNotch(left + pace.asked(), top, PACE), HudStyle.BRIGHT);
    }

    /**
     * Compose what is told beside the player or at an edge.
     * 
     * @param cue What to tell, <code>null</code> for nothing.
     * @param peaks The ways to other peaks.
     */
    void compose(HudCue cue, List<HudCue> peaks)
    {
        told.clear();
        peaks.forEach(this::composePanel);
        if (cue != null && cue.kind() == HudCue.Kind.HERE)
        {
            told.picture(ScreenSheet.ICONS,
                         ARROWS.get(Facing.DOWN),
                         cue.panel().x(),
                         cue.panel().y(),
                         1.0,
                         (float) (cue.panel().width() / (double) ScreenLayout.ICON));
        }
        else if (cue != null)
        {
            composePanel(cue);
        }
    }

    /**
     * Compose what is told in a panel.
     * 
     * @param cue What to tell.
     */
    private void composePanel(HudCue cue)
    {
        final ScreenArea panel = cue.panel();
        final boolean warning = switch (cue.kind())
        {
            case CLOSING, BIG_FOAM, TAKEN -> true;
            default -> false;
        };
        if (warning)
        {
            told.back(panel.inset(-HudStyle.OVER), HudStyle.STRONG);
        }
        told.frame(ScreenFrame.TITLE, panel);
        final int left = panel.x() + HudStyle.PADDING;
        final int top = panel.y() + HudStyle.TOP;
        final int label = ScreenLayout.ICON + ScreenLayout.GAP;
        if (cue.keyed())
        {
            final ScreenArea key = new ScreenArea(left - KEY_MARGIN, top - KEY_MARGIN, KEY, KEY);
            told.frame(ScreenFrame.BUTTON, key);
            told.text(texts.get("key.paddle"), key, TextAlign.CENTER, HudStyle.EDGE);
        }
        else
        {
            told.icon(getIcon(cue), left, top);
        }
        final String text = cue.way() == null ? texts.get("cue", cue.kind()) : texts.way(cue.meters());
        told.text(text,
                  new ScreenArea(left + label,
                                 top,
                                 panel.width() - 2 * HudStyle.PADDING - label,
                                 ScreenLayout.ICON),
                  TextAlign.LEFT,
                  warning ? HudStyle.STRONG_TEXT : HudStyle.BRIGHT);
    }

    /**
     * Get the icon of what is told in a panel.
     * 
     * @param cue What to tell.
     * @return The name of the icon.
     */
    private static String getIcon(HudCue cue)
    {
        return switch (cue.kind())
        {
            case WAY, PEAK -> ARROWS.get(cue.way());
            case PADDLE -> HudStyle.PADDLE;
            default -> "warning";
        };
    }

    /**
     * Compose the parts that stay at their place.
     * 
     * @param corner The parts, <code>null</code> for none.
     */
    void compose(HudCorner corner)
    {
        fixed.compose(corner);
    }

    /**
     * Compose the times of the session.
     * 
     * @param times The times.
     */
    void compose(HudClock times)
    {
        clock.clear();
        clock.frame(ScreenFrame.TITLE, HudClock.PANEL);
        composeTime("clock", times.getNow(), HudClock.PANEL.y() + HudStyle.TOP);
        composeTime("stopwatch", times.getSpent(), HudClock.PANEL.y() + HudStyle.TOP + HudClock.PITCH);
    }

    /**
     * Get the drawing of the compass and of the conditions.
     * 
     * @return The drawing.
     */
    HudSeaPainter getSea()
    {
        return sea;
    }

    /**
     * Compose a time of the session.
     * 
     * @param icon The name of its icon.
     * @param time The time.
     * @param top The top of its line.
     */
    private void composeTime(String icon, String time, int top)
    {
        final int left = HudClock.PANEL.x() + HudStyle.PADDING;
        final int text = left + ScreenLayout.ICON + ScreenLayout.GAP;
        final int right = HudClock.PANEL.x() + HudClock.PANEL.width() - HudStyle.PADDING;
        clock.icon(icon, left, top);
        clock.text(time,
                   new ScreenArea(text, top, right - text, ScreenLayout.ICON),
                   TextAlign.RIGHT,
                   HudStyle.BRIGHT);
    }

    /**
     * Get the times drawn.
     * 
     * @return That of the device, then the time spent in the session.
     */
    List<String> getTimes()
    {
        return clock.getTexts();
    }

    /**
     * Get the texts drawn, but for the times of the session, the compass and the conditions.
     * 
     * @return The texts, those of the gauge last.
     */
    public List<String> getTexts()
    {
        final List<String> written = new ArrayList<>(fixed.getTexts());
        written.addAll(told.getTexts());
        written.addAll(timed.getTexts());
        return written;
    }

    /**
     * Get the texts too long for their place, for the tests of the languages.
     * 
     * @return The texts, none when all fit.
     */
    List<String> getCut()
    {
        final List<String> cut = new ArrayList<>(fixed.getCut());
        cut.addAll(told.getCut());
        cut.addAll(timed.getCut());
        cut.addAll(clock.getCut());
        cut.addAll(sea.getCut());
        return cut;
    }
}
