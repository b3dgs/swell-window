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
import java.util.function.BiFunction;
import java.util.function.Function;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;
import com.b3dgs.swellwindow.ui.OptionsLine;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The options: a line for each choice, then what the measures look like with the units chosen. Left and right change
 * the line that has the focus, so do the act and a press, backward on the arrow on the left. A change shows and is kept
 * at once, whatever closes the game after it. To add a line, add it to those of the constructor: the panel follows.
 */
final class OptionsScreen extends ScreenView
{
    /** Identifier of the button that goes back to the menu, and group of the names of the screens the menu opens. */
    static final String MENU = "menu";
    /** Start of the keys of the texts. */
    private static final String GROUP = "options.";

    /** Left of the panel. */
    private static final int PANEL_LEFT = 260;
    /** Space between the panel and what it holds. */
    private static final int MARGIN = 24;
    /** Left of what the panel holds. */
    private static final int LEFT = PANEL_LEFT + MARGIN;
    /** Width of what the panel holds. */
    private static final int WIDTH = Tuning.VIEW_WIDTH - 2 * LEFT;
    /** Height of a line. */
    private static final int LINE_HEIGHT = ChoiceRow.HEIGHT;
    /** Space under the title and between two parts, room for the cursor. */
    private static final int SPACE = 14;
    /** Space from a line to the next. */
    private static final int LINE_PITCH = LINE_HEIGHT + SPACE;
    /** Width of the button. */
    private static final int BUTTON_WIDTH = 240;
    /** Height of the button. */
    private static final int BUTTON_HEIGHT = 56;
    /** Width of the name of a line. */
    private static final int NAME_WIDTH = 260;
    /** Left of the arrow to the choice before. */
    private static final int PREVIOUS_LEFT = 640;

    /** Height of the swell of the example, in meters. */
    private static final double EXAMPLE_HEIGHT = 2.2;
    /** Period of the swell of the example, in seconds. */
    private static final double EXAMPLE_PERIOD = 15.0;
    /** Speed of the wind of the example, in knots. */
    private static final double EXAMPLE_WIND = 9.0;
    /** Temperature of the water of the example, in degrees Celsius. */
    private static final double EXAMPLE_WATER = 12.0;

    /** What the player chooses. */
    private final Settings settings;
    /** The lines, from the top. */
    private final List<OptionsLine> lines;

    /**
     * Create the options.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     */
    OptionsScreen(ScreenArt art, Flow flow)
    {
        super(art, flow);
        settings = flow.getSettings();
        lines = List.of(createLine("wind", "wind-moderate", WindUnit.values(), Units::wind, Units::with),
                        createLine("height", "swell-height", HeightUnit.values(), Units::height, Units::with),
                        createLine("temperature",
                                   "air-temperature",
                                   TemperatureUnit.values(),
                                   Units::temperature,
                                   Units::with),
                        createRideView(),
                        createDifficulty());
        for (int rank = 0; rank < lines.size(); rank++)
        {
            getRow(rank).add(page, rank, lines.get(rank));
        }
        page.addButton(lines.size(),
                       MENU,
                       new ScreenArea((Tuning.VIEW_WIDTH - BUTTON_WIDTH) / 2,
                                      getExampleTop() + ScreenLayout.STATUS_HEIGHT + SPACE,
                                      BUTTON_WIDTH,
                                      BUTTON_HEIGHT),
                       texts.get("action." + MENU),
                       true,
                       this::back);
    }

    /**
     * Create the line of a unit.
     * 
     * @param <E> The type of the unit.
     * @param id The identifier.
     * @param icon The name of the icon.
     * @param units The units to choose from.
     * @param getter Gets the unit from those of the player.
     * @param setter Changes the unit in those of the player.
     * @return The line.
     */
    private <E extends Enum<E>> OptionsLine createLine(String id,
                                                       String icon,
                                                       E[] units,
                                                       Function<Units, E> getter,
                                                       BiFunction<Units, E, Units> setter)
    {
        return new OptionsLine(id,
                               icon,
                               getNames("unit", units),
                               () -> getter.apply(settings.getUnits()).ordinal(),
                               rank ->
                               {
                                   settings.setUnits(setter.apply(settings.getUnits(), units[rank]));
                                   settings.save();
                               });
    }

    /**
     * Get the names of what a line chooses from.
     * 
     * @param group The start of the keys of the names.
     * @param choices The choices.
     * @return The names.
     */
    private List<String> getNames(String group, Enum<?>[] choices)
    {
        final List<String> names = new ArrayList<>();
        for (final Enum<?> choice : choices)
        {
            names.add(texts.get(group, choice));
        }
        return names;
    }

    /**
     * Create the line of the view of the ride.
     * 
     * @return The line.
     */
    private OptionsLine createRideView()
    {
        final String id = "ride-view";
        final FrontOption[] views = FrontOption.values();
        return new OptionsLine(id,
                               "waves",
                               getNames(id, views),
                               () -> settings.getRideView().ordinal(),
                               rank ->
                               {
                                   settings.setRideView(views[rank]);
                                   settings.save();
                               });
    }

    /**
     * Create the line of the difficulty.
     * 
     * @return The line.
     */
    private OptionsLine createDifficulty()
    {
        final String id = "difficulty";
        final Difficulty[] difficulties = Difficulty.values();
        return new OptionsLine(id,
                               "level",
                               getNames(id, difficulties),
                               () -> settings.getDifficulty().ordinal(),
                               rank ->
                               {
                                   settings.setDifficulty(difficulties[rank]);
                                   settings.save();
                               });
    }

    /**
     * Get the top of the title, for the panel to be in the middle of the frame.
     * 
     * @return The top.
     */
    private int getTop()
    {
        final int height = ScreenLayout.TITLE_HEIGHT
                           + SPACE
                           + lines.size() * LINE_PITCH
                           + ScreenLayout.STATUS_HEIGHT
                           + SPACE
                           + BUTTON_HEIGHT;
        return (Tuning.VIEW_HEIGHT - height) / 2;
    }

    /**
     * Get the place of a line.
     * 
     * @param rank The rank of the line, the number of lines for what is under them.
     * @return The place.
     */
    private ScreenArea getLineArea(int rank)
    {
        return new ScreenArea(LEFT,
                              getTop() + ScreenLayout.TITLE_HEIGHT + SPACE + rank * LINE_PITCH,
                              WIDTH,
                              LINE_HEIGHT);
    }

    /**
     * Get the row of a line.
     * 
     * @param rank The rank of the line.
     * @return The row.
     */
    private ChoiceRow getRow(int rank)
    {
        return new ChoiceRow(getLineArea(rank), NAME_WIDTH, PREVIOUS_LEFT);
    }

    /**
     * Get the top of the example.
     * 
     * @return The top.
     */
    private int getExampleTop()
    {
        return getLineArea(lines.size()).y();
    }

    @Override
    String getFirstFocus()
    {
        return lines.get(0).id();
    }

    @Override
    String getOtherFocus()
    {
        return MENU;
    }

    @Override
    void compose(ScreenCanvas target)
    {
        final int top = getTop();
        final ScreenArea title = new ScreenArea(LEFT, top, WIDTH, ScreenLayout.TITLE_HEIGHT);
        target.shade();
        target.panel(new ScreenArea(PANEL_LEFT,
                                    top - MARGIN,
                                    Tuning.VIEW_WIDTH - 2 * PANEL_LEFT,
                                    Tuning.VIEW_HEIGHT - 2 * (top - MARGIN)));
        target.frame(ScreenFrame.TITLE, title);
        target.text(texts.get(MENU, FlowMove.OPTIONS), title, TextAlign.CENTER, ScreenLayout.LIGHT);
        for (int rank = 0; rank < lines.size(); rank++)
        {
            final OptionsLine line = lines.get(rank);
            getRow(rank).compose(target, line.icon(), texts.get(GROUP + line.id()), line.getName());
        }
        composeExample(target);
    }

    /**
     * Compose the example: a swell, a wind and a water of the calendar in the units chosen.
     * 
     * @param target What is shown.
     */
    private void composeExample(ScreenCanvas target)
    {
        final ScreenArea area = new ScreenArea(LEFT, getExampleTop(), WIDTH, ScreenLayout.STATUS_HEIGHT);
        target.text(texts.get(GROUP + "example",
                              texts.height(EXAMPLE_HEIGHT),
                              texts.unit("seconds", EXAMPLE_PERIOD, 0),
                              texts.wind(EXAMPLE_WIND),
                              texts.temperature(EXAMPLE_WATER)),
                    area,
                    TextAlign.CENTER,
                    ScreenLayout.INK);
    }

    @Override
    void back()
    {
        flow.ask(FlowMove.MENU);
        // for a write refused before
        settings.save();
    }
}
