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
import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearStack;
import com.b3dgs.swellwindow.gear.GearWarning;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.screen.gear.GearBox;
import com.b3dgs.swellwindow.screen.gear.GearOptions;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.OptionsLine;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * What is taken to the next session (REQ-11): a line for each kind of equipment, to choose among the pieces owned, the
 * ones of the last session first. Beside, what the piece of the line changes, then what is missing or does not fit the
 * water of the day.
 */
final class EquipmentScreen extends GearScreen
{
    /** Width of a line. */
    private static final int LINE_WIDTH = 604;
    /** Height of a line. */
    private static final int LINE_HEIGHT = 72;
    /** Space from a line to the next. */
    private static final int LINE_PITCH = 75;
    /** Space between the edge of a line and what is at its ends. */
    private static final int LINE_MARGIN = 4;
    /** Space between the top of a line and the gauge of the state. */
    private static final int GAUGE_TOP = 46;
    /** Icon of what is missing or does not fit. */
    private static final String WARNING = "warning";
    /** Width of the picture of a line. */
    private static final int PICTURE = 68;
    /** Left of the arrow to the choice before. */
    private static final int PREVIOUS = ScreenLayout.LEFT + PICTURE + LINE_MARGIN;
    /** Width of the name of a piece. */
    private static final int NAME_WIDTH = 356;
    /** Width of the state of a piece. */
    private static final int STATE_WIDTH = 84;
    /** Left of the state of a piece. */
    private static final int STATE_LEFT = PREVIOUS + ScreenLayout.ICON + NAME_WIDTH + LINE_MARGIN;
    /** Left of what is said of the choices. */
    private static final int SIDE_LEFT = ScreenLayout.LEFT + LINE_WIDTH + 12;
    /** Width of what is said of the choices. */
    private static final int SIDE_WIDTH = ScreenLayout.RIGHT - SIDE_LEFT;
    /** What is said of the piece of a line. */
    private static final ScreenArea PIECE = new ScreenArea(SIDE_LEFT, GEAR_TOP, SIDE_WIDTH, 240);
    /** Width of its picture. */
    private static final int PIECE_PICTURE = 140;
    /** Lines of its name. */
    private static final int NAME_LINES = 2;
    /** What is said of the whole equipment. */
    private static final ScreenArea WHOLE = new ScreenArea(SIDE_LEFT, 376, SIDE_WIDTH, 202);
    /** Number of warnings shown. */
    private static final int WARNINGS = 3;
    /** Height of a warning, of two lines. */
    private static final int WARNING_HEIGHT = 50;

    /** The lines, in the order of the kinds. */
    private final List<GearOptions> options = new ArrayList<>();

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    EquipmentScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.EQUIPMENT);
        for (final GearKind kind : GearKind.values())
        {
            final GearOptions line = new GearOptions(kind, career);
            options.add(line);
            final List<String> names = new ArrayList<>();
            line.getAll().forEach(choice -> names.add(getName(kind, choice)));
            new ChoiceRow(area(kind), NAME_WIDTH, PREVIOUS).add(page,
                                                                ROW_GEAR + kind.ordinal(),
                                                                new OptionsLine(id(kind),
                                                                                "",
                                                                                names,
                                                                                line::getRank,
                                                                                rank -> choose(line, rank)));
        }
    }

    /**
     * Get the identifier of a line.
     * 
     * @param kind The kind.
     * @return The identifier.
     */
    static String id(GearKind kind)
    {
        return "take-" + ScreenTexts.id(kind);
    }

    /**
     * Get the place of a line.
     * 
     * @param kind The kind.
     * @return The place.
     */
    private static ScreenArea area(GearKind kind)
    {
        return new ScreenArea(ScreenLayout.LEFT, GEAR_TOP + kind.ordinal() * LINE_PITCH, LINE_WIDTH, LINE_HEIGHT);
    }

    /**
     * Get the name of a choice.
     * 
     * @param kind The kind.
     * @param choice The pieces, empty for none.
     * @return The text.
     */
    private String getName(GearKind kind, Optional<GearStack> choice)
    {
        return choice.map(stack -> pieces.getName(stack.item().piece())).orElseGet(() -> pieces.getNone(kind));
    }

    /**
     * Choose for the next sessions, saved at once: a change of a line is not a move of the flow.
     * 
     * @param line The line.
     * @param rank The rank of the choice.
     */
    private void choose(GearOptions line, int rank)
    {
        line.choose(rank);
        flow.save();
    }

    @Override
    String getFirstFocus()
    {
        return id(GearKind.BOARD);
    }

    @Override
    void composeGear(ScreenCanvas target)
    {
        final List<GearWarning> warnings = GearWarning.of(career.getGear().getSet(), career.getWater());
        for (final GearOptions line : options)
        {
            composeOption(target,
                          line,
                          warnings.stream().anyMatch(warning -> warning.getKind() == line.getKind()));
        }
        final GearOptions named = getNamed();
        composePiece(target, named);
        composeWhole(target, warnings, named.getKind());
    }

    /**
     * Get the line to speak of: the one that has the focus, else the first one.
     * 
     * @return The line.
     */
    private GearOptions getNamed()
    {
        final String focus = page.getFocus().orElse("");
        return options.stream()
                      .filter(line -> id(line.getKind()).equals(focus))
                      .findFirst()
                      .orElse(options.get(0));
    }

    /**
     * Compose a line: the picture of the piece, its name between two arrows, its state.
     * 
     * @param target What is shown.
     * @param line The line.
     * @param warned <code>true</code> if the choice has something wrong.
     */
    private void composeOption(ScreenCanvas target, GearOptions line, boolean warned)
    {
        final ScreenArea area = area(line.getKind());
        final int top = area.y() + (area.height() - ScreenLayout.ICON) / 2;
        final Optional<GearStack> chosen = line.getChosen();
        target.frame(ScreenFrame.INSET, area);
        target.icon("previous", PREVIOUS, top);
        target.icon("next", area.x() + area.width() - ScreenLayout.ICON - LINE_MARGIN, top);
        target.text(getName(line.getKind(), chosen),
                    new ScreenArea(PREVIOUS + ScreenLayout.ICON, area.y(), NAME_WIDTH, area.height()),
                    TextAlign.CENTER,
                    chosen.isEmpty() && warned ? ScreenLayout.WARNING : ScreenLayout.INK);
        final ScreenArea picture = new ScreenArea(area.x() + LINE_MARGIN / 2, area.y(), PICTURE, area.height());
        chosen.ifPresentOrElse(stack -> composeStack(target, stack, picture),
                               () -> new GearBox(art, target).missing(GearPiece.of(line.getUsual()), picture));
        if (warned)
        {
            target.icon(WARNING, STATE_LEFT, area.y() + LINE_MARGIN);
        }
    }

    /**
     * Compose the picture, the number and the state of the pieces of a line.
     * 
     * @param target What is shown.
     * @param stack The pieces.
     * @param picture The place of the picture.
     */
    private void composeStack(ScreenCanvas target, GearStack stack, ScreenArea picture)
    {
        final GearBox box = new GearBox(art, target);
        final GearItem item = stack.item();
        box.picture(item.piece(), picture, 1);
        box.count(new ScreenArea(STATE_LEFT, picture.y() + LINE_MARGIN, STATE_WIDTH, picture.height()), stack.count());
        box.state(new ScreenArea(STATE_LEFT, picture.y() + GAUGE_TOP, STATE_WIDTH, GearBox.GAUGE_HEIGHT), item);
    }

    /**
     * Compose what the piece of a line is and what it changes.
     * 
     * @param target What is shown.
     * @param line The line.
     */
    private void composePiece(ScreenCanvas target, GearOptions line)
    {
        target.frame(ScreenFrame.INSET, PIECE);
        final int left = PIECE.x() + PIECE_PICTURE;
        final int top = PIECE.y() + ScreenLayout.PADDING;
        final int width = PIECE.width() - PIECE_PICTURE - ScreenLayout.PADDING;
        final ScreenArea picture = new ScreenArea(PIECE.x(), PIECE.y(), PIECE_PICTURE, PIECE.height());
        final Optional<GearItem> chosen = line.getChosen().map(GearStack::item);
        final List<String> lines = new ArrayList<>();
        chosen.ifPresent(item ->
        {
            new GearBox(art, target).large(item.piece(), picture);
            if (item.getKind() != GearKind.COVER)
            {
                lines.add(texts.get("gear.state", texts.percent(item.state())));
            }
            lines.addAll(pieces.getLines(item));
        });
        target.text(chosen.map(item -> texts.gear(item.getModel())).orElseGet(() -> pieces.getNone(line.getKind())),
                    new ScreenArea(left, top, width, NAME_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(String.join("\n", lines),
                    new ScreenArea(left,
                                   top + NAME_LINES * ScreenLayout.LINE,
                                   width,
                                   PIECE.height() - 2 * ScreenLayout.PADDING - NAME_LINES * ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
    }

    /**
     * Compose the water of the day, then what is missing or does not fit, that of the line first.
     * 
     * @param target What is shown.
     * @param warnings What is missing or does not fit, the worst first.
     * @param kind The kind of the line.
     */
    private void composeWhole(ScreenCanvas target, List<GearWarning> warnings, GearKind kind)
    {
        target.frame(ScreenFrame.INSET, WHOLE);
        final double water = career.getWater();
        composeNote(target,
                    0,
                    "water-temperature",
                    texts.get("equipment.water", texts.temperature(water), texts.suit(Wetsuit.forWater(water))),
                    ScreenLayout.INK);
        if (warnings.isEmpty())
        {
            composeNote(target, 1, "chosen", texts.get("equipment.right"), ScreenLayout.INK);
        }
        final List<GearWarning> sorted = new ArrayList<>(warnings);
        sorted.sort((first, second) -> Boolean.compare(second.getKind() == kind, first.getKind() == kind));
        for (int rank = 0; rank < Math.min(WARNINGS, sorted.size()); rank++)
        {
            composeNote(target,
                        rank + 1,
                        WARNING,
                        texts.get("gear-warning", sorted.get(rank)),
                        ScreenLayout.WARNING);
        }
    }

    /**
     * Compose a note on the whole equipment.
     * 
     * @param target What is shown.
     * @param rank Its rank.
     * @param icon The name of its icon.
     * @param text The text, on two lines at most.
     * @param tint The color of the text.
     */
    private static void composeNote(ScreenCanvas target, int rank, String icon, String text, int tint)
    {
        final int left = WHOLE.x() + ScreenLayout.PADDING;
        final int top = WHOLE.y() + (WHOLE.height() - (WARNINGS + 1) * WARNING_HEIGHT) / 2 + rank * WARNING_HEIGHT;
        final int start = left + ScreenLayout.ICON + ScreenLayout.GAP;
        target.icon(icon, left, top + (WARNING_HEIGHT - ScreenLayout.ICON) / 2);
        target.text(text,
                    new ScreenArea(start,
                                   top,
                                   WHOLE.x() + WHOLE.width() - ScreenLayout.PADDING - start,
                                   WARNING_HEIGHT),
                    TextAlign.LEFT,
                    tint);
    }
}
