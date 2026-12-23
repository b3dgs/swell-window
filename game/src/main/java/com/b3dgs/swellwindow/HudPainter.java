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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * Draws the interface of the session with the font, the frames and the icons of the screens, on dark panels that stand
 * out on the water and on the foam. A wave to dive under is green; one too strong is orange, with another icon and an
 * edge around the panel, as a section that closes on a ride.
 */
final class HudPainter
{
    /** Color of a bar without anything. */
    private static final int EMPTY = 0xFF0F2C50;
    /** Color of the edges. */
    private static final int EDGE = ScreenLayout.INK;
    /** Color of the texts, of the cursor and of the flashes. */
    private static final int BRIGHT = ScreenLayout.LIGHT;
    /** Color of what goes well: a window, a good result. */
    private static final int GOOD = 0xFF7BE08A;
    /** Color of the best moment, and of the energy. */
    private static final int BEST = 0xFFFFCF4D;
    /** Color of a wave too strong. */
    private static final int STRONG = 0xFFF0943F;
    /** Color of what goes wrong: a wave missed, little energy. */
    private static final int BAD = 0xFFF26158;
    /** Color of the cold. */
    private static final int COLD = 0xFF5AA9F5;
    /** Color of the marks of the sprint. */
    private static final int RATE = 0xFF8FE3D3;

    /** Icon of the energy. */
    private static final String ENERGY = "energy";
    /** Icon of the comfort. */
    private static final String COMFORT = "water-temperature";
    /** Icon of the sprint. */
    private static final String PADDLE = "paddle";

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

    /** Space between a panel and what it holds. */
    private static final int PADDING = HudGauge.PADDING;
    /** Space over what a panel holds. Its lower edge is larger. */
    private static final int TOP = 8;
    /** Height of a panel with an icon. */
    private static final int PANEL_HEIGHT = 52;
    /** Height of a bar. */
    private static final int BAR = 20;
    /** Height of the cursor and of the best moment over a bar, and under it. */
    private static final int OVER = 4;
    /** Half of the width of the cursor. */
    private static final int CURSOR = 5;
    /** Width of a mark of the sprint. */
    private static final int MARK = 14;
    /** Space between a mark of the sprint and the next one. */
    private static final int MARK_GAP = 4;
    /** Lines of text of a hint. */
    private static final int HINT_LINES = 3;
    /** Height of a hint. */
    private static final int HINT_HEIGHT = HINT_LINES * ScreenLayout.LINE + TOP + PADDING;
    /** Height of a key. */
    private static final int KEY_HEIGHT = 44;
    /** Space between the bar of a gauge and the one of the pace under it. */
    private static final int PACE_GAP = 10;
    /** Height of the bar of the pace. */
    private static final int PACE = 10;
    /** Scale of the icon of a button. */
    private static final int BUTTON_SCALE = 3;

    /** The texts. */
    private final ScreenTexts texts;
    /** The gauge. */
    private final ScreenCanvas timed;
    /** What is told beside the player or at an edge. */
    private final ScreenCanvas told;
    /** The other parts. */
    private final ScreenCanvas fixed;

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
        fixed = new ScreenCanvas(art);
    }

    /**
     * Draw the interface.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        fixed.render(commands);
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
            final int left = panel.x() + PADDING;
            final int top = panel.y() + TOP;
            if (gauge.action().isStrong())
            {
                timed.back(panel.inset(-OVER), STRONG);
            }
            timed.frame(ScreenFrame.TITLE, panel);
            timed.picture(gauge.action().getSheet(), gauge.action().getIcon(), left, top, 1.0);
            final int label = ScreenLayout.ICON + ScreenLayout.GAP;
            final ScreenArea place = new ScreenArea(left + label,
                                                    top,
                                                    Tuning.HUD_GAUGE_WIDTH - label,
                                                    ScreenLayout.ICON);
            timed.text(getLabel(gauge), place, TextAlign.LEFT, getTint(gauge));
            final int bar = top + ScreenLayout.ICON + TOP;
            composeBar(gauge, left, bar);
            if (!gauge.pace().equals(HudGauge.Pace.NONE))
            {
                composePace(gauge.pace(), left, bar + BAR + PACE_GAP);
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
            tint = gauge.action().isStrong() ? STRONG : BRIGHT;
        }
        else
        {
            tint = gauge.result().isPassed() ? GOOD : BAD;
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
        timed.fill(new ScreenArea(left, top, Tuning.HUD_GAUGE_WIDTH, BAR), EMPTY);
        if (gauge.cursor() != HudGauge.NOT_YET)
        {
            final boolean lost = gauge.result() != null && !gauge.result().isPassed();
            final int open = gauge.action().isStrong() ? STRONG : GOOD;
            final int width = gauge.end() - gauge.start();
            timed.fill(new ScreenArea(left + gauge.start(), top, width, BAR), lost ? BAD : open);
            timed.fill(new ScreenArea(left + gauge.best() - OVER / 2, top - OVER, OVER, BAR + 2 * OVER), BEST);
            composeCursor(timed, left + gauge.cursor(), top);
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
        timed.fill(new ScreenArea(left, top, Tuning.HUD_GAUGE_WIDTH, PACE), EMPTY);
        timed.fill(new ScreenArea(left, top, pace.width(), PACE), pace.isEnough() ? GOOD : STRONG);
        timed.fill(new ScreenArea(left + pace.asked() - OVER / 2, top - OVER, OVER, PACE + 2 * OVER), BRIGHT);
    }

    /**
     * Compose what is told beside the player or at an edge.
     * 
     * @param cue What to tell, <code>null</code> for nothing.
     */
    void compose(HudCue cue)
    {
        told.clear();
        if (cue != null)
        {
            final ScreenArea panel = cue.panel();
            final boolean closing = cue.kind() == HudCue.Kind.CLOSING;
            if (closing)
            {
                told.back(panel.inset(-OVER), STRONG);
            }
            told.frame(ScreenFrame.TITLE, panel);
            final int left = panel.x() + PADDING;
            final int top = panel.y() + TOP;
            final int label = ScreenLayout.ICON + ScreenLayout.GAP;
            told.icon(switch (cue.kind())
            {
                case WAY -> ARROWS.get(cue.way());
                case PADDLE -> PADDLE;
                case CLOSING -> "warning";
            }, left, top);
            final String text = cue.kind() == HudCue.Kind.WAY ? texts.length(cue.meters())
                                                              : texts.get("cue", cue.kind());
            told.text(text,
                      new ScreenArea(left + label, top, panel.width() - 2 * PADDING - label, ScreenLayout.ICON),
                      TextAlign.LEFT,
                      closing ? STRONG : BRIGHT);
        }
    }

    /**
     * Compose the cursor of a bar.
     * 
     * @param target What is drawn.
     * @param place The middle of the cursor, in the frame.
     * @param top The top of the bar.
     */
    private static void composeCursor(ScreenCanvas target, int place, int top)
    {
        final ScreenArea cursor = new ScreenArea(place - CURSOR, top - OVER, 2 * CURSOR, BAR + 2 * OVER);
        target.fill(cursor, EDGE);
        target.fill(cursor.inset(2), BRIGHT);
    }

    /**
     * Compose the parts that stay at their place.
     * 
     * @param corner The parts, <code>null</code> for none.
     */
    void compose(HudCorner corner)
    {
        fixed.clear();
        if (corner != null)
        {
            composeEnergy(corner.bar());
            composeComfort(corner.warmth());
            if (corner.rate() != HudCorner.NO_SPRINT)
            {
                composeSprint(corner.rate());
            }
            if (corner.summary() != null)
            {
                composeSummary(corner.summary());
            }
            else if (corner.note() != null)
            {
                composeHint(corner.note(), corner.touch() != null);
            }
            if (corner.touch() != null)
            {
                composeButtons(corner.touch());
            }
        }
    }

    /**
     * Compose a panel of the corner: its frame, its icon and an empty bar.
     * 
     * @param rank The rank of the panel, from 0 at the top.
     * @param icon The name of the icon.
     * @return The place of the bar.
     */
    private ScreenArea composePanel(int rank, String icon)
    {
        final int left = Tuning.HUD_MARGIN + PADDING;
        final int bar = left + ScreenLayout.ICON + ScreenLayout.GAP;
        final int panel = getPanel(rank);
        fixed.frame(ScreenFrame.TITLE,
                    new ScreenArea(Tuning.HUD_MARGIN,
                                   panel,
                                   bar + Tuning.HUD_ENERGY_WIDTH + PADDING - Tuning.HUD_MARGIN,
                                   PANEL_HEIGHT));
        fixed.icon(icon, left, panel + TOP);
        final ScreenArea whole = new ScreenArea(bar,
                                                panel + TOP + (ScreenLayout.ICON - BAR) / 2,
                                                Tuning.HUD_ENERGY_WIDTH,
                                                BAR);
        fixed.fill(whole, EMPTY);
        return whole;
    }

    /**
     * Get the top of a panel of the corner.
     * 
     * @param rank The rank of the panel, from 0 at the top.
     * @return The top, in pixels.
     */
    private static int getPanel(int rank)
    {
        return Tuning.HUD_MARGIN + rank * (PANEL_HEIGHT + TOP);
    }

    /**
     * Compose the comfort, under the energy: the cold and the heat at both ends, the band between them, and the cursor.
     * 
     * @param warmth The comfort.
     */
    private void composeComfort(HudCorner.Warmth warmth)
    {
        final ScreenArea whole = composePanel(1, COMFORT);
        final int cold = HudCorner.Warmth.COLD;
        final int hot = HudCorner.Warmth.HOT;
        final boolean low = warmth.cursor() < cold;
        fixed.fill(new ScreenArea(whole.x(), whole.y(), cold, BAR), warmth.lit() && low ? BRIGHT : COLD);
        fixed.fill(new ScreenArea(whole.x() + cold, whole.y(), hot - cold, BAR), GOOD);
        fixed.fill(new ScreenArea(whole.x() + hot, whole.y(), whole.width() - hot, BAR),
                   warmth.lit() && !low ? BRIGHT : STRONG);
        composeCursor(fixed, whole.x() + warmth.cursor(), whole.y());
    }

    /**
     * Compose the energy.
     * 
     * @param energy The energy.
     */
    private void composeEnergy(HudCorner.Bar energy)
    {
        final ScreenArea whole = composePanel(0, ENERGY);
        final int bar = whole.x();
        fixed.fill(new ScreenArea(bar, whole.y(), energy.width(), BAR), energy.low() ? BAD : BEST);
        if (energy.cost() > 0)
        {
            fixed.fill(new ScreenArea(bar + energy.width(), whole.y(), energy.cost(), BAR),
                       energy.lit() ? BRIGHT : BAD);
        }
    }

    /**
     * Compose the rate of the sprint, under the comfort.
     * 
     * @param rate The marks lit.
     */
    private void composeSprint(int rate)
    {
        final int left = Tuning.HUD_MARGIN + PADDING;
        final int first = left + ScreenLayout.ICON + ScreenLayout.GAP;
        final int panel = getPanel(2);
        final int width = HudCorner.MARKS * (MARK + MARK_GAP) - MARK_GAP;
        fixed.frame(ScreenFrame.TITLE,
                    new ScreenArea(Tuning.HUD_MARGIN,
                                   panel,
                                   first + width + PADDING - Tuning.HUD_MARGIN,
                                   PANEL_HEIGHT));
        fixed.icon(PADDLE, left, panel + TOP);
        for (int mark = 0; mark < HudCorner.MARKS; mark++)
        {
            fixed.fill(new ScreenArea(first + mark * (MARK + MARK_GAP),
                                      panel + TOP + (ScreenLayout.ICON - BAR) / 2,
                                      MARK,
                                      BAR),
                       mark < rate ? RATE : EMPTY);
        }
    }

    /**
     * Get the place of a hint.
     * 
     * @param bottom <code>true</code> at the bottom of the frame, <code>false</code> at the top.
     * @return The place of its panel.
     */
    private static ScreenArea getHintPanel(boolean bottom)
    {
        final int low = Tuning.VIEW_HEIGHT - Tuning.HUD_MARGIN - HINT_HEIGHT;
        return new ScreenArea((Tuning.VIEW_WIDTH - Tuning.HUD_HINT_WIDTH) / 2,
                              bottom ? low : Tuning.HUD_MARGIN,
                              Tuning.HUD_HINT_WIDTH,
                              HINT_HEIGHT);
    }

    /**
     * Compose the summary of a ride: how it ended, its way, its time and its wave, then its manoeuvres.
     * 
     * @param summary The ride.
     */
    private void composeSummary(HudCorner.Summary summary)
    {
        final RideRecord ride = summary.ride();
        final ScreenArea panel = getHintPanel(summary.bottom());
        fixed.frame(ScreenFrame.TITLE, panel);
        final int left = panel.x() + PADDING;
        final HudAction icon = HudAction.TAKE_OFF;
        final int margin = (KEY_HEIGHT - ScreenLayout.ICON) / 2;
        fixed.picture(icon.getSheet(),
                      icon.getIcon(),
                      left + margin,
                      panel.y() + (HINT_HEIGHT - ScreenLayout.ICON) / 2,
                      1.0);
        final int text = left + KEY_HEIGHT + PADDING;
        final List<String> lines = List.of(texts.get("ride", ride.end()),
                                           texts.get("ride.line",
                                                     texts.length(ride.length()),
                                                     texts.unit("seconds", ride.duration(), 0),
                                                     texts.height(ride.height())),
                                           texts.plural("ride.moves", ride.manoeuvres().size()));
        int row = panel.y() + TOP;
        for (final String line : lines)
        {
            fixed.text(line,
                       new ScreenArea(text, row, panel.x() + panel.width() - PADDING - text, ScreenLayout.LINE),
                       TextAlign.LEFT,
                       row == panel.y() + TOP ? getTint(ride.end()) : BRIGHT);
            row += ScreenLayout.LINE;
        }
    }

    /**
     * Get the color of the end of a ride.
     * 
     * @param end The end.
     * @return The color.
     */
    private static int getTint(RideEnd end)
    {
        return end.isFall() ? BAD : GOOD;
    }

    /**
     * Compose a hint: the key or the button, then what it does.
     * 
     * @param note The hint.
     * @param touch <code>true</code> for the button of the touch screen, <code>false</code> for the key.
     */
    private void composeHint(HudCorner.Note note, boolean touch)
    {
        final HudHint hint = note.hint();
        final ScreenArea panel = getHintPanel(note.bottom());
        fixed.frame(ScreenFrame.TITLE, panel);
        final int left = panel.x() + PADDING;
        final int top = panel.y() + (HINT_HEIGHT - KEY_HEIGHT) / 2;
        final TouchButton button = hint.getButton().orElse(null);
        final int text;
        if (button == null)
        {
            text = composeKey(hint, left, top);
        }
        else if (touch)
        {
            fixed.frame(ScreenFrame.BUTTON, new ScreenArea(left, top, KEY_HEIGHT, KEY_HEIGHT));
            text = composeKey(hint, left, top);
        }
        else
        {
            text = composeKey(hint.getKey(), left, top);
        }
        fixed.text(texts.get("hint", hint),
                   new ScreenArea(text,
                                  panel.y() + TOP,
                                  panel.x() + panel.width() - PADDING - text,
                                  HINT_LINES * ScreenLayout.LINE),
                   TextAlign.LEFT,
                   hint == HudHint.EXHAUSTED ? BAD : BRIGHT);
    }

    /**
     * Compose the icon of a hint.
     * 
     * @param hint The hint.
     * @param left The left of its place.
     * @param top The top of its place.
     * @return The left of the text after it.
     */
    private int composeKey(HudHint hint, int left, int top)
    {
        final int margin = (KEY_HEIGHT - ScreenLayout.ICON) / 2;
        fixed.picture(hint.getSheet(), hint.getIcon(), left + margin, top + margin, 1.0);
        return left + KEY_HEIGHT + PADDING;
    }

    /**
     * Compose the key of a hint.
     * 
     * @param id The end of the key of its text.
     * @param left The left of its place.
     * @param top The top of its place.
     * @return The left of the text after it.
     */
    private int composeKey(String id, int left, int top)
    {
        final String key = texts.get("key." + id);
        final int width = key.length() * ScreenLayout.FONT_WIDTH * ScreenLayout.SCALE + 2 * PADDING;
        final ScreenArea area = new ScreenArea(left, top, width, KEY_HEIGHT);
        fixed.frame(ScreenFrame.BUTTON, area);
        fixed.text(key, area, TextAlign.CENTER, EDGE);
        return left + width + PADDING;
    }

    /**
     * Compose the buttons of the touch screen.
     * 
     * @param touch The buttons.
     */
    private void composeButtons(HudCorner.Touch touch)
    {
        final int margin = (Tuning.HUD_BUTTON - ScreenLayout.ICON * BUTTON_SCALE) / 2;
        for (final TouchButton button : TouchButton.values())
        {
            final ScreenArea area = button.getArea();
            fixed.frame(touch.isHeld(button) ? ScreenFrame.BUTTON_PRESSED : ScreenFrame.BUTTON, area);
            final boolean act = button == TouchButton.ACT;
            final String other = touch.view() ? HudHint.VIEW.getIcon() : PADDLE;
            fixed.picture(act ? touch.action().getSheet() : ScreenSheet.ICONS,
                          act ? touch.action().getIcon() : other,
                          area.x() + margin,
                          area.y() + margin,
                          1.0F,
                          BUTTON_SCALE);
        }
    }

    /**
     * Get the texts drawn.
     * 
     * @return The texts, those of the gauge last.
     */
    List<String> getTexts()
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
        return cut;
    }
}
