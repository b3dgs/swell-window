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
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * Draws what the interface tells of the sea and of the wind: the compass, and the panel of the conditions.
 */
final class HudSeaPainter
{
    /** Space from the middle of the dial to the one of a letter. */
    private static final int LETTER_AWAY = 34;
    /** Half of the size of the place of a letter. */
    private static final int LETTER = 12;
    /** Space from the middle of a letter as drawn to the left and to the top of its character. */
    private static final int LETTER_LEFT = 6;
    /** Same as {@link #LETTER_LEFT}, to the top. */
    private static final int LETTER_TOP = 11;
    /** Size of the cell of the dial, over its place by an edge. */
    private static final int DIAL_EDGE = 2;
    /** Half of the size of the cell of a mark. */
    private static final int MARK = 32;
    /** Opacity of the arrow of a wind too light to be felt. */
    private static final double CALM = 0.45;
    /** Name of the dial without any side lit. */
    private static final String GLASSY = "glassy";

    /** Space between the left of the panel and what it holds. */
    private static final int LEFT = 10;
    /** Space between what it holds and its right. */
    private static final int RIGHT = 8;
    /** Space over what it holds. */
    private static final int TOP = 7;
    /** Space from a line to the next one. */
    private static final int PITCH = 34;
    /** Space between an icon and its number. */
    private static final int GAP = 8;
    /** Space between both columns. */
    private static final int BETWEEN = 6;
    /** Characters of the narrowest column. */
    private static final int NARROWEST = 5;
    /** A wind of two digits in every unit, for the panel not to change its width with each one, in knots. */
    private static final double COMMON_WIND = 22.0;

    /** The texts. */
    private final ScreenTexts texts;
    /** The compass. */
    private final ScreenCanvas dial;
    /** The conditions. */
    private final ScreenCanvas panel;
    /** The place of the panel, <code>null</code> without it. */
    private ScreenArea place;

    /**
     * Create a painter of nothing yet.
     * 
     * @param art What to draw with.
     */
    HudSeaPainter(ScreenArt art)
    {
        super();
        texts = art.getTexts();
        dial = new ScreenCanvas(art);
        panel = new ScreenCanvas(art);
    }

    /**
     * Draw the compass and the conditions.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        dial.render(commands);
        panel.render(commands);
    }

    /**
     * Compose the compass: its dial with the side of the wind lit, the arrow of the wind in it, the crests of the waves
     * around it, then the four letters.
     * 
     * @param compass The compass, <code>null</code> for none.
     */
    void compose(HudCompass compass)
    {
        dial.clear();
        if (compass != null)
        {
            final ScreenArea area = ScreenPlaces.COMPASS.inset(-DIAL_EDGE);
            final boolean calm = compass.side() == null;
            dial.picture(ScreenSheet.COMPASS,
                         calm ? GLASSY : ScreenTexts.id(compass.side()),
                         area.x(),
                         area.y(),
                         1.0);
            dial.picture(ScreenSheet.COMPASS_MARKS,
                         "wind-" + compass.wind(),
                         HudCompass.getMiddleX() - MARK,
                         HudCompass.getMiddleY() - MARK,
                         calm ? CALM : 1.0);
            dial.picture(ScreenSheet.COMPASS_MARKS,
                         "waves-" + compass.waves(),
                         compass.getWavesX() - MARK,
                         compass.getWavesY() - MARK,
                         1.0);
            composeLetter("west", 0, -1, HudStyle.BRIGHT);
            composeLetter("north", 1, 0, HudStyle.BAD_TEXT);
            composeLetter("east", 0, 1, HudStyle.BRIGHT);
            composeLetter("south", -1, 0, HudStyle.BRIGHT);
        }
    }

    /**
     * Compose a letter of the dial.
     * 
     * @param name The end of the key of its text.
     * @param right 1 on the right of the middle, -1 on its left.
     * @param down 1 under the middle, -1 over it.
     * @param color Its color.
     */
    private void composeLetter(String name, int right, int down, int color)
    {
        final int x = HudCompass.getMiddleX() + right * LETTER_AWAY - LETTER_LEFT;
        final int y = HudCompass.getMiddleY() + down * LETTER_AWAY - LETTER_TOP;
        dial.text(texts.get("compass." + name),
                  new ScreenArea(x, y, 2 * LETTER, 2 * LETTER),
                  TextAlign.LEFT,
                  color);
    }

    /**
     * Compose the conditions: the wind over the tide, then the height of the waves over their period.
     * 
     * @param conditions The conditions, <code>null</code> for none.
     */
    void compose(HudConditions conditions)
    {
        panel.clear();
        place = null;
        if (conditions != null)
        {
            final String wind = texts.wind(conditions.wind());
            final String tide = texts.height(conditions.getTide());
            final String height = texts.height(conditions.height());
            final String period = texts.unit("seconds", conditions.period(), 0);
            final int first = getWidth(wind, tide, texts.wind(COMMON_WIND));
            final int second = getWidth(height, period);
            final int column = ScreenLayout.ICON + GAP;
            final int width = LEFT + column + first + BETWEEN + column + second + RIGHT;
            final ScreenArea most = ScreenPlaces.CONDITIONS;
            place = new ScreenArea(most.x() + most.width() - width, most.y(), width, most.height());
            panel.frame(ScreenFrame.TITLE, place);
            final int left = place.x() + LEFT;
            final int right = left + column + first + BETWEEN;
            composeValue("wind", wind, left, 0, first);
            composeValue(conditions.rising() ? "tide-rising" : "tide-falling", tide, left, 1, first);
            composeValue("wave", height, right, 0, second);
            composeValue("swell-period", period, right, 1, second);
        }
    }

    /**
     * Get the width of a column.
     * 
     * @param values The texts it has to hold.
     * @return The width of the longest one, in pixels.
     */
    private static int getWidth(String... values)
    {
        int longest = NARROWEST;
        for (final String value : values)
        {
            longest = Math.max(longest, value.length());
        }
        return longest * ScreenLayout.FONT_WIDTH * ScreenLayout.SCALE;
    }

    /**
     * Compose a value of the conditions.
     * 
     * @param icon The name of its icon.
     * @param value The value.
     * @param left The left of the icon.
     * @param line The line, from 0.
     * @param width The width of the text.
     */
    private void composeValue(String icon, String value, int left, int line, int width)
    {
        final int top = place.y() + TOP + line * PITCH;
        panel.icon(icon, left, top);
        panel.text(value,
                   new ScreenArea(left + ScreenLayout.ICON + GAP, top, width, ScreenLayout.ICON),
                   TextAlign.LEFT,
                   HudStyle.BRIGHT);
    }

    /**
     * Get the place of the panel of the conditions.
     * 
     * @return The place, <code>null</code> without it.
     */
    ScreenArea getPlace()
    {
        return place;
    }

    /**
     * Get the texts drawn.
     * 
     * @return The letters of the compass from the top and clockwise, then the wind, the tide, the height of the waves
     *         and their period.
     */
    List<String> getTexts()
    {
        final List<String> written = new ArrayList<>(dial.getTexts());
        written.addAll(panel.getTexts());
        return written;
    }

    /**
     * Get the texts too long for their place.
     * 
     * @return The texts, none when all fit.
     */
    List<String> getCut()
    {
        final List<String> cut = new ArrayList<>(dial.getCut());
        cut.addAll(panel.getCut());
        return cut;
    }
}
