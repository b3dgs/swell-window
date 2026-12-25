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

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Draws the parts of the interface that stay at their place: the energies, the breath and the comfort in the
 * corner, a hint or the summary of a ride, and the buttons of the touch screen.
 */
final class HudCornerPainter
{
    /** Color of the cold. */
    private static final int COLD = 0xFF5AA9F5;
    /** Color of the endurance. */
    private static final int FRESH = 0xFF8FE3D3;
    /** Color of the breath. */
    private static final int AIR = 0xFFA9C4FF;
    /** Color of the danger zone of the breath, empty. */
    private static final int DANGER = 0xFF6E2836;
    /** Color of the part of a bar over its mark, that nothing fills any more. */
    private static final int WORN = 0xFF5B4A5E;
    /** Icon of the endurance. */
    private static final String ENDURANCE = "endurance";
    /** Icon of the burst. */
    private static final String BURST = "energy";
    /** Icon of the breath. */
    private static final String BREATH = "breath";
    /** Icon of the comfort. */
    private static final String COMFORT = "water-temperature";
    /** Height of a panel with an icon. */
    private static final int PANEL_HEIGHT = 52;
    /** Height of the bar of the burst, thinner than the one of the endurance. */
    private static final int BURST_BAR = 12;
    /** Height of a mark of the sprint, under the burst. */
    private static final int MARK_HEIGHT = 6;
    /** Space from the endurance to the burst, and from the burst to the breath, in the same panel. */
    private static final int PITCH = 36;
    /** Height of the panel of the energies and of the breath. */
    private static final int BODY_HEIGHT = PANEL_HEIGHT + 2 * PITCH;
    /** Top of the panel of the comfort. */
    private static final int COMFORT_TOP = ScreenTuning.HUD_MARGIN + BODY_HEIGHT + HudStyle.TOP;
    /** Bottom of the panels of the corner. */
    static final int BOTTOM = COMFORT_TOP + PANEL_HEIGHT;
    /** Space between a mark of the sprint and the next one. */
    private static final int MARK_GAP = 4;
    /** Lines of text of a hint. */
    private static final int HINT_LINES = 3;
    /** Height of a hint. */
    static final int HINT_HEIGHT = HINT_LINES * ScreenLayout.LINE + HudStyle.TOP + HudStyle.PADDING;
    /** Height of a key. */
    private static final int KEY_HEIGHT = 44;
    /** Scale of the icon of a button. */
    private static final int BUTTON_SCALE = 3;

    /** The texts. */
    private final ScreenTexts texts;
    /** What is drawn. */
    private final ScreenCanvas canvas;

    /**
     * Create a painter of nothing yet.
     * 
     * @param art What to draw with.
     */
    HudCornerPainter(ScreenArt art)
    {
        super();
        texts = art.getTexts();
        canvas = new ScreenCanvas(art);
    }

    /**
     * Draw the parts.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        canvas.render(commands);
    }

    /**
     * Compose the parts that stay at their place.
     * 
     * @param corner The parts, <code>null</code> for none.
     */
    void compose(HudCorner corner)
    {
        canvas.clear();
        if (corner != null)
        {
            if (corner.bar() != null)
            {
                composeComfort(corner.warmth());
                composeEnergy(corner.bar(), corner.burst(), corner.air());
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
     * @param top The top of the panel.
     * @param height The height of the panel.
     * @param icon The name of the icon.
     * @return The place of the bar.
     */
    private ScreenArea composePanel(int top, int height, String icon)
    {
        final int left = ScreenTuning.HUD_MARGIN + HudStyle.PADDING;
        final int bar = left + ScreenLayout.ICON + ScreenLayout.GAP;
        canvas.frame(ScreenFrame.TITLE,
                     new ScreenArea(ScreenTuning.HUD_MARGIN,
                                    top,
                                    bar + ScreenTuning.HUD_ENERGY_WIDTH + HudStyle.PADDING - ScreenTuning.HUD_MARGIN,
                                    height));
        return composeBar(icon, bar, top + HudStyle.TOP);
    }

    /**
     * Compose an icon and an empty bar.
     * 
     * @param icon The name of the icon.
     * @param left The left of the bar.
     * @param top The top of the icon.
     * @return The place of the bar.
     */
    private ScreenArea composeBar(String icon, int left, int top)
    {
        canvas.icon(icon, ScreenTuning.HUD_MARGIN + HudStyle.PADDING, top);
        final ScreenArea whole = new ScreenArea(left,
                                                top + (ScreenLayout.ICON - HudStyle.BAR) / 2,
                                                ScreenTuning.HUD_ENERGY_WIDTH,
                                                HudStyle.BAR);
        canvas.fill(whole, HudStyle.EMPTY);
        return whole;
    }

    /**
     * Compose the comfort, under the energies: the cold and the heat at both ends, the band between them, and the
     * cursor.
     * 
     * @param warmth The comfort.
     */
    private void composeComfort(HudCorner.Warmth warmth)
    {
        final ScreenArea whole = composePanel(COMFORT_TOP, PANEL_HEIGHT, COMFORT);
        final int cold = HudCorner.Warmth.COLD;
        final int hot = HudCorner.Warmth.HOT;
        final boolean low = warmth.cursor() < cold;
        canvas.fill(new ScreenArea(whole.x(), whole.y(), cold, HudStyle.BAR),
                    warmth.lit() && low ? HudStyle.BRIGHT : COLD);
        canvas.fill(new ScreenArea(whole.x() + cold, whole.y(), hot - cold, HudStyle.BAR), HudStyle.GOOD);
        canvas.fill(new ScreenArea(whole.x() + hot, whole.y(), whole.width() - hot, HudStyle.BAR),
                    warmth.lit() && !low ? HudStyle.BRIGHT : HudStyle.STRONG);
        HudStyle.composeCursor(canvas, whole.x() + warmth.cursor(), whole.y());
    }

    /**
     * Compose the two energies and the breath in their panel: the endurance, then the burst and the breath under it.
     * 
     * @param endurance The endurance.
     * @param burst The burst.
     * @param air The breath.
     */
    private void composeEnergy(HudCorner.Bar endurance, HudCorner.Burst burst, HudCorner.Air air)
    {
        final ScreenArea whole = composePanel(ScreenTuning.HUD_MARGIN, BODY_HEIGHT, ENDURANCE);
        final int bar = whole.x();
        canvas.fill(new ScreenArea(bar, whole.y(), endurance.width(), HudStyle.BAR),
                    endurance.low() ? HudStyle.BAD : FRESH);
        if (endurance.cost() > 0)
        {
            canvas.fill(new ScreenArea(bar + endurance.width(), whole.y(), endurance.cost(), HudStyle.BAR),
                        endurance.lit() ? HudStyle.BRIGHT : HudStyle.BAD);
        }
        composeMark(whole, endurance.mark());
        composeBurst(burst, bar, ScreenTuning.HUD_MARGIN + HudStyle.TOP + PITCH);
        composeBreath(air, bar, ScreenTuning.HUD_MARGIN + HudStyle.TOP + 2 * PITCH);
    }

    /**
     * Compose the breath: its bar over its danger zone, whose end is marked.
     * 
     * @param air The breath.
     * @param left The left of the bar.
     * @param top The top of its icon.
     */
    private void composeBreath(HudCorner.Air air, int left, int top)
    {
        final ScreenArea whole = composeBar(BREATH, left, top);
        final int zone = HudCorner.Air.DANGER_END;
        final int warning = air.danger() ? HudStyle.BAD : HudStyle.STRONG;
        final int plain = air.low() ? warning : AIR;
        final boolean alarm = air.danger() && air.lit();
        canvas.fill(new ScreenArea(left, whole.y(), zone, HudStyle.BAR), alarm ? HudStyle.BAD : DANGER);
        canvas.fill(new ScreenArea(left, whole.y(), air.width(), HudStyle.BAR), air.lit() ? HudStyle.BRIGHT : plain);
        canvas.fill(HudStyle.getNotch(left + zone, whole.y(), HudStyle.BAR), HudStyle.BAD);
    }

    /**
     * Compose the burst: a thin bar, and under it the marks of the rate of the presses while the player paddles.
     * 
     * @param burst The burst.
     * @param left The left of the bar.
     * @param top The top of its icon.
     */
    private void composeBurst(HudCorner.Burst burst, int left, int top)
    {
        canvas.icon(BURST, ScreenTuning.HUD_MARGIN + HudStyle.PADDING, top);
        final ScreenArea whole = new ScreenArea(left,
                                                top + (ScreenLayout.ICON - BURST_BAR) / 2 - HudStyle.OVER / 2,
                                                ScreenTuning.HUD_ENERGY_WIDTH,
                                                BURST_BAR);
        canvas.fill(whole, HudStyle.EMPTY);
        canvas.fill(new ScreenArea(left, whole.y(), burst.width(), BURST_BAR),
                    burst.empty() ? HudStyle.BAD : HudStyle.BEST);
        composeMark(whole, burst.mark());
        if (burst.rate() != HudCorner.Burst.NO_SPRINT)
        {
            final int pitch = (ScreenTuning.HUD_ENERGY_WIDTH + MARK_GAP) / HudCorner.Burst.MARKS;
            for (int mark = 0; mark < HudCorner.Burst.MARKS; mark++)
            {
                canvas.fill(new ScreenArea(left + mark * pitch,
                                           whole.y() + BURST_BAR + HudStyle.OVER + 2,
                                           pitch - MARK_GAP,
                                           MARK_HEIGHT),
                            mark < burst.rate() ? HudStyle.BRIGHT : HudStyle.EMPTY);
            }
        }
    }

    /**
     * Compose the highest value of the moment of an energy: a notch over its bar, and the part beyond it out of use.
     * 
     * @param whole The place of the whole bar.
     * @param mark The place of the mark in it, in pixels.
     */
    private void composeMark(ScreenArea whole, int mark)
    {
        final int place = whole.x() + mark;
        canvas.fill(new ScreenArea(place, whole.y(), whole.width() - mark, whole.height()), WORN);
        canvas.fill(HudStyle.getNotch(place, whole.y(), whole.height()), HudStyle.BRIGHT);
    }

    /**
     * Get the place of a hint.
     * 
     * @param bottom <code>true</code> at the bottom of the frame, <code>false</code> at the top.
     * @return The place of its panel.
     */
    private static ScreenArea getHintPanel(boolean bottom)
    {
        final int low = Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN - HINT_HEIGHT;
        return new ScreenArea((Tuning.VIEW_WIDTH - ScreenTuning.HUD_HINT_WIDTH) / 2,
                              bottom ? low : ScreenTuning.HUD_MARGIN,
                              ScreenTuning.HUD_HINT_WIDTH,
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
        canvas.frame(ScreenFrame.TITLE, panel);
        final int left = panel.x() + HudStyle.PADDING;
        final HudAction icon = HudAction.TAKE_OFF;
        final int margin = (KEY_HEIGHT - ScreenLayout.ICON) / 2;
        canvas.picture(icon.getSheet(),
                       icon.getIcon(),
                       left + margin,
                       panel.y() + (HINT_HEIGHT - ScreenLayout.ICON) / 2,
                       1.0);
        final int text = left + KEY_HEIGHT + HudStyle.PADDING;
        final List<String> lines = new ArrayList<>();
        lines.add(texts.get("ride", ride.end()));
        lines.add(texts.get("ride.line",
                            texts.length(ride.length()),
                            texts.unit("seconds", ride.duration(), 0),
                            texts.height(ride.height())));
        if (!ride.manoeuvres().isEmpty())
        {
            lines.add(texts.plural("ride.moves", ride.manoeuvres().size()));
        }
        int row = panel.y() + HudStyle.TOP;
        for (final String line : lines)
        {
            canvas.text(line,
                        new ScreenArea(text,
                                       row,
                                       panel.x() + panel.width() - HudStyle.PADDING - text,
                                       ScreenLayout.LINE),
                        TextAlign.LEFT,
                        row == panel.y() + HudStyle.TOP ? getTint(ride.end()) : HudStyle.BRIGHT);
            row += ScreenLayout.LINE;
        }
    }

    /**
     * Get the color of the end of a ride.
     * 
     * @param end The end.
     * @return The color: a wave that closed out is neither a success nor a fault.
     */
    private static int getTint(RideEnd end)
    {
        final int good = end == RideEnd.CLOSED ? HudStyle.BRIGHT : HudStyle.GOOD;
        return end.isFall() ? HudStyle.BAD_TEXT : good;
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
        canvas.frame(ScreenFrame.TITLE, panel);
        final int left = panel.x() + HudStyle.PADDING;
        final int top = panel.y() + (HINT_HEIGHT - KEY_HEIGHT) / 2;
        final TouchButton button = hint.getButton().orElse(null);
        final int text;
        if (hint == HudHint.WALK || hint == HudHint.WALK_TOUCH)
        {
            text = composeArrows(hint == HudHint.WALK, left, top);
        }
        else if (button == null)
        {
            text = composeKey(hint, left, top);
        }
        else if (touch)
        {
            canvas.frame(ScreenFrame.BUTTON, new ScreenArea(left, top, KEY_HEIGHT, KEY_HEIGHT));
            text = composeKey(hint, left, top);
        }
        else
        {
            text = composeKey(hint.getKey(), left, top);
        }
        canvas.text(texts.hint(hint),
                    new ScreenArea(text,
                                   panel.y() + HudStyle.TOP,
                                   panel.x() + panel.width() - HudStyle.PADDING - text,
                                   HINT_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    isBad(hint) ? HudStyle.BAD_TEXT : HudStyle.BRIGHT);
    }

    /**
     * Check if a hint tells of what goes wrong as long as it shows.
     * 
     * @param hint The hint.
     * @return <code>true</code> if so.
     */
    private static boolean isBad(HudHint hint)
    {
        return hint == HudHint.EXHAUSTED || hint == HudHint.BROKEN || hint == HudHint.BREATHLESS;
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
        canvas.picture(hint.getSheet(), hint.getIcon(), left + margin, top + margin, 1.0);
        return left + KEY_HEIGHT + HudStyle.PADDING;
    }

    /**
     * Compose the four arrows that walk.
     * 
     * @param keys <code>true</code> for the keys, <code>false</code> for the ways a finger leads to.
     * @param left The left of their place.
     * @param top The top of their place.
     * @return The left of the text after them.
     */
    private int composeArrows(boolean keys, int left, int top)
    {
        if (keys)
        {
            canvas.frame(ScreenFrame.BUTTON, new ScreenArea(left, top, KEY_HEIGHT, KEY_HEIGHT));
        }
        final int near = ScreenLayout.ICON_SMALL / 4;
        final int middle = (KEY_HEIGHT - ScreenLayout.ICON_SMALL) / 2;
        final int far = KEY_HEIGHT - ScreenLayout.ICON_SMALL - near;
        composeArrow("arrow-north", left + middle, top + near);
        composeArrow("arrow-west", left + near, top + middle);
        composeArrow("arrow-east", left + far, top + middle);
        composeArrow("arrow-south", left + middle, top + far);
        return left + KEY_HEIGHT + HudStyle.PADDING;
    }

    /**
     * Compose a small arrow.
     * 
     * @param name The name of its icon.
     * @param left The left.
     * @param top The top.
     */
    private void composeArrow(String name, int left, int top)
    {
        canvas.picture(ScreenSheet.SMALL_ICONS, name, left, top, 1.0);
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
        final int width = key.length() * ScreenLayout.FONT_WIDTH * ScreenLayout.SCALE + 2 * HudStyle.PADDING;
        final ScreenArea area = new ScreenArea(left, top, width, KEY_HEIGHT);
        canvas.frame(ScreenFrame.BUTTON, area);
        canvas.text(key, area, TextAlign.CENTER, HudStyle.EDGE);
        return left + width + HudStyle.PADDING;
    }

    /**
     * Compose the buttons of the touch screen.
     * 
     * @param touch The buttons.
     */
    private void composeButtons(HudCorner.Touch touch)
    {
        final int margin = (ScreenTuning.HUD_BUTTON - ScreenLayout.ICON * BUTTON_SCALE) / 2;
        for (final TouchButton button : TouchButton.values())
        {
            final ScreenArea area = button.getArea();
            canvas.frame(touch.isHeld(button) ? ScreenFrame.BUTTON_PRESSED : ScreenFrame.BUTTON, area);
            final boolean act = button == TouchButton.ACT;
            final String other = touch.view() ? HudHint.VIEW.getIcon() : HudStyle.PADDLE;
            canvas.picture(act ? touch.action().getSheet() : ScreenSheet.ICONS,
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
     * @return The texts.
     */
    List<String> getTexts()
    {
        return canvas.getTexts();
    }

    /**
     * Get the texts too long for their place.
     * 
     * @return The texts, none when all fit.
     */
    List<String> getCut()
    {
        return canvas.getCut();
    }
}
