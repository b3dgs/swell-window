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
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Language;
import com.b3dgs.swellwindow.settings.PaddleOption;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.SoundVolume;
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
 * The options, in two columns: a line for each choice, how the game is heard, read and played, then the units with what
 * the measures look like in them. Up and down go along the first column then the second one. Left and right change
 * the line that has the focus, so do the act and a press, backward on the arrow on the left. A change shows and is kept
 * at once, whatever closes the game after it. To add a line, add it to those of the constructor: the panel follows.
 */
final class OptionsScreen extends ScreenView
{
    /** Identifier of the button that goes back to the menu, and group of the names of the screens the menu opens. */
    static final String MENU = "menu";
    /** Identifier of the button that goes back to the session. */
    static final String BACK_BUTTON = "back";
    /** Start of the keys of the texts. */
    private static final String GROUP = "options.";
    /** Identifier of the line of the view of the ride. */
    private static final String RIDE_VIEW = "ride-view";
    /** Identifier of the line of the difficulty. */
    private static final String DIFFICULTY = "difficulty";

    /** Left of the panel. */
    private static final int PANEL_LEFT = 20;
    /** Space between the panel and what it holds. */
    private static final int MARGIN = 24;
    /** Left of what the panel holds. */
    private static final int LEFT = PANEL_LEFT + MARGIN;
    /** Width of what the panel holds. */
    private static final int WIDTH = Tuning.VIEW_WIDTH - 2 * LEFT;
    /** Space under the title and between two parts, room for the cursor. */
    private static final int SPACE = 14;
    /** Width of a line. */
    private static final int LINE_WIDTH = (WIDTH - SPACE) / 2;
    /** Lines of a column, the example taking the place of the last one. */
    private static final int ROWS = 5;
    /** Space from a line to the next. */
    private static final int LINE_PITCH = ChoiceRow.HEIGHT + SPACE;
    /** Width of the button. */
    private static final int BUTTON_WIDTH = 240;
    /** Height of the button. */
    private static final int BUTTON_HEIGHT = 56;
    /** Width of the name of a line. */
    private static final int NAME_WIDTH = 212;
    /** Left in a line of the arrow to the choice before. */
    private static final int PREVIOUS = 268;
    /** Height of all that the panel holds. */
    private static final int HEIGHT = ScreenLayout.TITLE_HEIGHT + SPACE + ROWS * LINE_PITCH + BUTTON_HEIGHT;
    /** Top of the title. */
    private static final int TOP = (Tuning.VIEW_HEIGHT - HEIGHT) / 2;
    /** Top of the first line. */
    private static final int LINE_TOP = TOP + ScreenLayout.TITLE_HEIGHT + SPACE;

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
    /** The lines, by rank. */
    private final List<OptionsLine> lines = new ArrayList<>();
    /** If the options are over a session, that waits for them. */
    private final boolean session;
    /** If the player went back to its session. */
    private boolean closed;

    /**
     * Create the options of the menu.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     */
    OptionsScreen(ScreenArt art, Flow flow)
    {
        this(art, flow, 0, false);
    }

    /**
     * Create the options. In a session, the difficulty is not there: it is the one of the start.
     * 
     * @param art What to draw with.
     * @param flow The flow.
     * @param base The first layer.
     * @param session <code>true</code> over a session, <code>false</code> from the menu.
     */
    OptionsScreen(ScreenArt art, Flow flow, int base, boolean session)
    {
        super(art, flow, base);
        this.session = session;
        settings = flow.getSettings();
        lines.add(createVolume());
        lines.add(createLine("language", Language.values(), settings::getLanguage, settings::setLanguage));
        lines.add(createLine(RIDE_VIEW, FrontOption.values(), settings::getRideView, settings::setRideView));
        lines.add(createLine("timing", TimingAid.values(), settings::getTiming, settings::setTiming));
        lines.add(createLine("paddle", PaddleOption.values(), settings::getPaddle, settings::setPaddle));
        if (!session)
        {
            lines.add(createLine(DIFFICULTY,
                                 Difficulty.values(),
                                 settings::getDifficulty,
                                 settings::setDifficulty));
        }
        lines.add(createUnit("wind", "wind-moderate", WindUnit.values(), Units::wind, Units::with));
        lines.add(createUnit("height", "swell-height", HeightUnit.values(), Units::height, Units::with));
        lines.add(createUnit("temperature",
                             "air-temperature",
                             TemperatureUnit.values(),
                             Units::temperature,
                             Units::with));
        for (int rank = 0; rank < lines.size(); rank++)
        {
            getRow(rank).add(page, rank, lines.get(rank));
        }
        page.addButton(lines.size(),
                       getButton(),
                       new ScreenArea((Tuning.VIEW_WIDTH - BUTTON_WIDTH) / 2,
                                      LINE_TOP + ROWS * LINE_PITCH,
                                      BUTTON_WIDTH,
                                      BUTTON_HEIGHT),
                       texts.get("action." + getButton()),
                       true,
                       this::back);
    }

    /**
     * Get the button that leaves the options.
     * 
     * @return Its identifier, and the end of the key of its text.
     */
    private String getButton()
    {
        return session ? BACK_BUTTON : MENU;
    }

    /**
     * Create the line of the volume, heard at once.
     * 
     * @return The line.
     */
    private OptionsLine createVolume()
    {
        final SoundVolume[] volumes = SoundVolume.values();
        final List<String> names = new ArrayList<>();
        for (final SoundVolume volume : volumes)
        {
            names.add(texts.volume(volume));
        }
        final String id = "sound";
        return new OptionsLine(id, id, names, () -> settings.getVolume().ordinal(), rank ->
        {
            settings.setVolume(volumes[rank]);
            settings.save();
        });
    }

    /**
     * Get the icon of a choice.
     * 
     * @param id The identifier of its line.
     * @return The name of the icon, the same but for the choices older than their line.
     */
    private static String getIcon(String id)
    {
        return switch (id)
        {
            case RIDE_VIEW -> "waves";
            case DIFFICULTY -> "level";
            default -> id;
        };
    }

    /**
     * Create the line of a choice.
     * 
     * @param <E> The type of the choice.
     * @param id The identifier, the start of the keys of the names and the name of the icon.
     * @param choices What to choose from.
     * @param getter Gets the choice.
     * @param setter Changes the choice.
     * @return The line.
     */
    private <E extends Enum<E>> OptionsLine createLine(String id,
                                                       E[] choices,
                                                       Supplier<E> getter,
                                                       Consumer<E> setter)
    {
        return new OptionsLine(id, getIcon(id), getNames(id, choices), () -> getter.get().ordinal(), rank ->
        {
            setter.accept(choices[rank]);
            settings.save();
        });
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
    private <E extends Enum<E>> OptionsLine createUnit(String id,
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
     * Get the place of a line.
     * 
     * @param rank The rank of the line, the number of lines for what is under them.
     * @return The place.
     */
    private static ScreenArea getLineArea(int rank)
    {
        return new ScreenArea(LEFT + rank / ROWS * (LINE_WIDTH + SPACE),
                              LINE_TOP + rank % ROWS * LINE_PITCH,
                              LINE_WIDTH,
                              ChoiceRow.HEIGHT);
    }

    /**
     * Get the row of a line.
     * 
     * @param rank The rank of the line.
     * @return The row.
     */
    private static ChoiceRow getRow(int rank)
    {
        final ScreenArea area = getLineArea(rank);
        return new ChoiceRow(area, NAME_WIDTH, area.x() + PREVIOUS);
    }

    /**
     * Check if the player went back to its session.
     * 
     * @return <code>true</code> once asked.
     */
    boolean isClosed()
    {
        return closed;
    }

    @Override
    String getFirstFocus()
    {
        return lines.get(0).id();
    }

    @Override
    String getOtherFocus()
    {
        return getButton();
    }

    @Override
    void compose(ScreenCanvas target)
    {
        final ScreenArea title = new ScreenArea(LEFT, TOP, WIDTH, ScreenLayout.TITLE_HEIGHT);
        target.shade();
        target.panel(new ScreenArea(PANEL_LEFT, TOP - MARGIN, WIDTH + 2 * MARGIN, HEIGHT + 2 * MARGIN));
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
        final ScreenArea area = getLineArea(lines.size());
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
        if (session)
        {
            closed = true;
        }
        else
        {
            flow.ask(FlowMove.MENU);
        }
        // for a write refused before
        settings.save();
    }
}
