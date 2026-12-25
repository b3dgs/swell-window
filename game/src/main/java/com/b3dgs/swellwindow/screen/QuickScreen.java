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

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.QuickSession;
import com.b3dgs.swellwindow.career.QuickSetting;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.OptionsLine;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.weather.SkyKind;

/**
 * What the player sets before a quick session (REQ-03): a line for each {@link QuickSetting}, in two columns, then the
 * buttons to go back to the first choices, to draw them all at random, and to go surfing, which has the focus when the
 * player comes. Up and down go along the first column then the second one. Under the lines, the suit of the water, or a
 * warning when the waves would break out of reach.
 */
final class QuickScreen extends ScreenView
{
    /** Identifier of the button that starts the session. */
    static final String START = "go-surfing";
    /** Identifier of the button that draws the session at random. */
    static final String RANDOM = "random";
    /** Identifier of the button that goes back to the first choices. */
    static final String DEFAULT = "default";

    /** Start of the keys of the texts. */
    private static final String GROUP = "quick.";
    /** Identifier of the button that goes back to the menu, and group of its texts. */
    private static final String MENU = "menu";
    /** Group of the texts of the buttons that other screens have too. */
    private static final String ACTION = "action.";
    /** Left of the panel. */
    private static final int PANEL_LEFT = 20;
    /** Space between the panel and what it holds. */
    private static final int MARGIN = 24;
    /** Space between two parts, room for the cursor. */
    private static final int SPACE = 14;
    /** Left of what the panel holds. */
    private static final int LEFT = PANEL_LEFT + MARGIN;
    /** Width of what the panel holds. */
    private static final int WIDTH = Tuning.VIEW_WIDTH - 2 * LEFT;
    /** Width of a line. */
    private static final int LINE_WIDTH = (WIDTH - SPACE) / 2;
    /** Lines of a column. */
    private static final int ROWS = (QuickSetting.values().length + 1) / 2;
    /** Space from a line to the next. */
    private static final int LINE_PITCH = ChoiceRow.HEIGHT + SPACE;
    /** Width of the name of a line. */
    private static final int NAME_WIDTH = 196;
    /** Left in a line of the arrow to the choice before. */
    private static final int PREVIOUS = 256;
    /** Height of the buttons. */
    private static final int BUTTON_HEIGHT = 56;
    /** Number of buttons. */
    private static final int BUTTONS = 4;
    /** Space from a button to the next. */
    private static final int BUTTON_PITCH = (WIDTH + SPACE) / BUTTONS;
    /** Height of all that the panel holds. */
    private static final int HEIGHT = ScreenLayout.TITLE_HEIGHT
                                      + SPACE
                                      + ROWS * LINE_PITCH
                                      + ScreenLayout.STATUS_HEIGHT
                                      + SPACE
                                      + BUTTON_HEIGHT;
    /** Top of the title. */
    private static final int TOP = (Tuning.VIEW_HEIGHT - HEIGHT) / 2;
    /** Top of the first line. */
    private static final int LINE_TOP = TOP + ScreenLayout.TITLE_HEIGHT + SPACE;
    /** What is said of the session. */
    private static final ScreenArea STATUS = new ScreenArea(LEFT,
                                                            LINE_TOP + ROWS * LINE_PITCH,
                                                            WIDTH,
                                                            ScreenLayout.STATUS_HEIGHT);

    /** What the player sets. */
    private final QuickSession quick;
    /** The lines, in the order of the settings. */
    private final List<OptionsLine> lines = new ArrayList<>();

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     */
    QuickScreen(ScreenArt art, Flow flow)
    {
        super(art, flow);
        quick = flow.getQuick();
        for (final QuickSetting setting : QuickSetting.values())
        {
            final int rank = setting.ordinal();
            final OptionsLine line = new OptionsLine(ScreenTexts.id(setting),
                                                     "",
                                                     getNames(setting),
                                                     () -> quick.getRank(setting),
                                                     choice -> quick.choose(setting, choice));
            lines.add(line);
            getRow(rank).add(page, rank, line);
        }
        addButton(0, MENU, ACTION + MENU, this::back);
        addButton(1, DEFAULT, GROUP + DEFAULT, quick::reset);
        addButton(2, RANDOM, GROUP + RANDOM, quick::draw);
        addButton(BUTTONS - 1, START, ACTION + START, () -> flow.ask(FlowMove.QUICK_START));
    }

    /**
     * Add a button of the last row.
     * 
     * @param rank Its rank.
     * @param id The identifier.
     * @param key The key of its text.
     * @param action What it does.
     */
    private void addButton(int rank, String id, String key, Runnable action)
    {
        page.addButton(lines.size(),
                       id,
                       new ScreenArea(LEFT + rank * BUTTON_PITCH,
                                      STATUS.y() + STATUS.height() + SPACE,
                                      BUTTON_PITCH - SPACE,
                                      BUTTON_HEIGHT),
                       texts.get(key),
                       true,
                       action);
    }

    /**
     * Get the row of a line.
     * 
     * @param rank The rank of the line.
     * @return The row.
     */
    private static ChoiceRow getRow(int rank)
    {
        final int left = LEFT + rank / ROWS * (LINE_WIDTH + SPACE);
        final ScreenArea area = new ScreenArea(left,
                                               LINE_TOP + rank % ROWS * LINE_PITCH,
                                               LINE_WIDTH,
                                               ChoiceRow.HEIGHT);
        return new ChoiceRow(area, NAME_WIDTH, left + PREVIOUS);
    }

    /**
     * Get the names of the choices of a setting.
     * 
     * @param setting The setting.
     * @return The names, by rank.
     */
    private List<String> getNames(QuickSetting setting)
    {
        final List<String> names = new ArrayList<>();
        for (int rank = 0; rank < setting.getCount(); rank++)
        {
            names.add(getName(setting, rank));
        }
        return names;
    }

    /**
     * Get the name of a choice.
     * 
     * @param setting The setting.
     * @param rank The rank of the choice.
     * @return The name, a measure being in the unit of the player.
     */
    private String getName(QuickSetting setting, int rank)
    {
        final double value = quick.getValue(setting, rank);
        return switch (setting)
        {
            case SLOT -> texts.get("slot", Slot.values()[rank]);
            case SKY -> texts.get(GROUP + ScreenTexts.id(setting), SkyKind.values()[rank]);
            case WATER -> texts.temperature(value);
            case BOARD -> texts.get("board", Board.values()[rank]);
            case LEVEL -> texts.percent(value);
            case SWELL_HEIGHT -> texts.height(value);
            case SWELL_PERIOD -> texts.unit("seconds", value, 0);
            case WIND_SPEED -> texts.wind(value);
            // a name each, counted from 1: the tides and the directions
            default -> texts.get(GROUP + ScreenTexts.id(setting) + "." + (rank + 1));
        };
    }

    /**
     * Get the icon of a line, some following the choice.
     * 
     * @param setting The setting.
     * @return The name of the icon.
     */
    private String getIcon(QuickSetting setting)
    {
        final int rank = quick.getRank(setting);
        return switch (setting)
        {
            case SLOT -> "slot-" + ScreenTexts.id(Slot.values()[rank]);
            case TIDE -> List.of("tide-high", "tide-falling", "tide-low", "tide-rising").get(rank);
            case WATER -> "water-temperature";
            case BOARD -> "equipment";
            case WIND_SPEED -> getWindIcon(quick.getWind().strength());
            case WIND_DIRECTION -> getWindIcon(quick.getWind().side());
            default -> ScreenTexts.id(setting);
        };
    }

    /**
     * Get the icon of a class of the wind.
     * 
     * @param kind The class of its strength, or its side.
     * @return The name of the icon.
     */
    private static String getWindIcon(Enum<?> kind)
    {
        return "wind-" + ScreenTexts.id(kind);
    }

    @Override
    String getFirstFocus()
    {
        return START;
    }

    @Override
    String getOtherFocus()
    {
        return MENU;
    }

    @Override
    void compose(ScreenCanvas target)
    {
        final ScreenArea title = new ScreenArea(LEFT, TOP, WIDTH, ScreenLayout.TITLE_HEIGHT);
        target.shade();
        target.panel(new ScreenArea(PANEL_LEFT, TOP - MARGIN, WIDTH + 2 * MARGIN, HEIGHT + 2 * MARGIN));
        target.frame(ScreenFrame.TITLE, title);
        target.text(texts.get(MENU, FlowMove.QUICK_SESSION), title, TextAlign.CENTER, ScreenLayout.LIGHT);
        for (final QuickSetting setting : QuickSetting.values())
        {
            final OptionsLine line = lines.get(setting.ordinal());
            getRow(setting.ordinal()).compose(target, getIcon(setting), texts.get(GROUP + line.id()), line.getName());
        }
        if (quick.isTooBig())
        {
            target.text(texts.get("hint.far"), STATUS, TextAlign.CENTER, ScreenLayout.WARNING);
        }
        else
        {
            target.text(texts.get(GROUP + "suit", texts.suit(quick.getSuit())),
                        STATUS,
                        TextAlign.CENTER,
                        ScreenLayout.INK);
        }
    }

    @Override
    void back()
    {
        flow.ask(FlowMove.MENU);
    }
}
