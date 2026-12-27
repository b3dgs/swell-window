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
 * Draws the parts of the interface that stay at their place: the gauges of the energies, of the breath and of
 * the comfort, a hint or the summary of a ride, and the buttons of the touch screen.
 */
final class HudCornerPainter
{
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
    /** The drawing of the gauges. */
    private final HudRingPainter rings;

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
        rings = new HudRingPainter(canvas);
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
                rings.compose(corner);
            }
            if (corner.summary() != null)
            {
                composeSummary(corner.summary());
            }
            else if (corner.note() != null)
            {
                composeHint(corner.note(), corner.touch() != null || corner.note().hint().isTouch());
            }
            if (corner.touch() != null)
            {
                composeButtons(corner.touch());
            }
        }
    }

    /**
     * Get the place of a hint.
     * 
     * @param bottom <code>true</code> at the bottom of the frame, <code>false</code> at the top.
     * @return The place of its panel.
     */
    static ScreenArea getHintPanel(boolean bottom)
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
