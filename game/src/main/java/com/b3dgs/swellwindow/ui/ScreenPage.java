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
package com.b3dgs.swellwindow.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.ui.Button;
import com.b3dgs.lionengine.ui.Choice;
import com.b3dgs.lionengine.ui.Direction;
import com.b3dgs.lionengine.ui.ListBox;
import com.b3dgs.lionengine.ui.Page;
import com.b3dgs.lionengine.ui.UiInput;
import com.b3dgs.lionengine.ui.UiListener;
import com.b3dgs.lionengine.ui.UiScreen;
import com.b3dgs.lionengine.ui.Widget;

/**
 * The widgets of a screen, in rows: the buttons, drawn with their text, and the cells and the choices, that the screen
 * draws itself. Left and right go along a row, or change a choice, alone in its row; up and down go from a row to the
 * nearest widget of the next one. In a list, alone in its row, up and down go along its entries first, and left and
 * right leave it at once for the ends of the row below. A disabled widget is never reached.
 */
public final class ScreenPage implements UiListener, AutoCloseable
{
    /** Margin of a cell around its widget, whose own frame is hidden under what the screen draws. */
    private static final int CELL_MARGIN = 2;

    /** What the page is drawn with, that takes what it tells by a sound. */
    private final ScreenArt art;
    /** The widgets of the engine. */
    private final UiScreen screen;
    /** Their page. */
    private final Page page;
    /** The items by identifier, in the order they were added. */
    private final Map<String, ScreenItem> items = new LinkedHashMap<>();
    /** The items that can have the focus, by row. */
    private final NavigableMap<Integer, List<ScreenItem>> rows = new TreeMap<>();
    /** The places that go back in the choices, by identifier. */
    private final Map<String, ScreenArea> previous = new HashMap<>();
    /** The action asked, <code>null</code> if none. */
    private Runnable asked;
    /** The item held down by the pointer, <code>null</code> if none. */
    private ScreenItem pressed;
    /** The input of the step if the pointer was pressed or released in it, else <code>null</code>. */
    private UiInput clicked;
    /** <code>true</code> if what is shown changed. */
    private boolean changed;
    /** <code>true</code> if the player asked to go back. */
    private boolean back;
    /** <code>true</code> once open: the focus given before is no move of the player. */
    private boolean opened;

    /**
     * Create a page without widget.
     * 
     * @param art What to draw with.
     */
    public ScreenPage(ScreenArt art)
    {
        super();
        this.art = art;
        screen = art.getFrames().createWidgets();
        page = new Page(screen);
        page.setWrap(false);
    }

    /**
     * Add a button.
     * 
     * @param row The rank of its row.
     * @param id The identifier.
     * @param area The place.
     * @param text The text.
     * @param enabled <code>true</code> if it can be used.
     * @param action What it does.
     */
    public void addButton(int row, String id, ScreenArea area, String text, boolean enabled, Runnable action)
    {
        add(row, new ScreenItem(create(id, area, enabled), area, text, action));
    }

    /**
     * Add a cell, a widget that the screen draws.
     * 
     * @param row The rank of its row.
     * @param id The identifier.
     * @param area The place.
     * @param enabled <code>true</code> if it can be used.
     * @param action What it does.
     */
    public void addCell(int row, String id, ScreenArea area, boolean enabled, Runnable action)
    {
        add(row, new ScreenItem(create(id, area.inset(CELL_MARGIN), enabled), area, "", action));
    }

    /**
     * Add a choice, a widget that the screen draws, alone in its row. A change is applied at once, without any action
     * to take: only what is shown changes.
     * 
     * @param row The rank of its row.
     * @param line What to choose.
     * @param area The place, where a press goes to the next choice.
     * @param backward The part of the place where a press goes to the one before.
     */
    public void addChoice(int row, OptionsLine line, ScreenArea area, ScreenArea backward)
    {
        final Choice choice = new Choice(line.id(), "", line.names().toArray(String[]::new));
        final ScreenArea inside = area.inset(CELL_MARGIN);
        choice.setBounds(inside.x(), inside.y(), inside.width(), inside.height());
        choice.setIndex(line.chosen().getAsInt());
        previous.put(line.id(), backward);
        add(row, new ScreenItem(choice, area, "", () -> line.choose().accept(choice.getIndex())));
    }

    /**
     * Add a list, a widget that the screen draws, alone in its row. Its selection is told as a change of what is shown.
     * 
     * @param row The rank of its row.
     * @param list The list.
     * @param area The place, a whole number of its entries high.
     */
    public void addList(int row, ListBox list, ScreenArea area)
    {
        list.setBounds(area.x(), area.y(), area.width(), area.height());
        add(row, new ScreenItem(list, area, "", null));
    }

    /**
     * Show the widgets, once all are added.
     * 
     * @param wanted The identifiers of the widget that takes the focus, by preference: the first that can.
     */
    public void open(String... wanted)
    {
        // here and not in the constructor, so that the page is not given away before it is built
        screen.setListener(this);
        ScreenItem first = null;
        for (final String id : wanted)
        {
            final ScreenItem item = items.get(id);
            if (first == null && item != null && item.isEnabled())
            {
                first = item;
            }
        }
        // the first widget of a page takes the focus
        if (first != null)
        {
            page.add(first.widget());
        }
        for (final ScreenItem item : items.values())
        {
            if (item != first)
            {
                page.add(item.widget());
            }
        }
        rows.values().forEach(row -> row.sort(Comparator.comparingInt(item -> item.area().x())));
        rows.keySet().forEach(this::link);
        screen.open(page);
        opened = true;
    }

    /**
     * Give the input of a step to the widgets.
     * 
     * @param input The input.
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(UiInput input, double stepSeconds)
    {
        final ScreenItem last = pressed;
        if (input.isPrimaryPressed() && input.isPointerInside())
        {
            pressed = find(input.getPointerX(), input.getPointerY());
            if (pressed == null && isRefused(input.getPointerX(), input.getPointerY()))
            {
                art.tell(ScreenCue.REFUSE);
            }
        }
        else if (!input.isPrimaryHeld())
        {
            pressed = null;
        }
        changed = changed || pressed != last;
        clicked = input.isPrimaryPressed() || input.isPrimaryReleased() ? input : null;
        screen.update(input, stepSeconds);
    }

    /**
     * Add the texts of the buttons and the cursor to what is shown.
     * 
     * @param canvas What is shown.
     */
    public void compose(ScreenCanvas canvas)
    {
        for (final ScreenItem item : items.values())
        {
            if (!item.text().isEmpty())
            {
                canvas.text(item.text(), item.area().inset(ScreenLayout.PADDING), TextAlign.CENTER, getTint(item));
            }
        }
        getFocus().map(items::get).ifPresent(item -> canvas.focus(getFocusArea(item)));
    }

    /**
     * Get the place of the cursor.
     * 
     * @param item The item that has the focus.
     * @return Its place, or the one of the entry selected in a list when it is visible.
     */
    private static ScreenArea getFocusArea(ScreenItem item)
    {
        ScreenArea area = item.area();
        if (item.widget() instanceof final ListBox list)
        {
            final int rank = list.getSelected() - list.getFirstVisible();
            if (rank >= 0 && rank < list.getVisibleRows())
            {
                area = new ScreenArea(area.x(),
                                      area.y() + rank * list.getRowHeight(),
                                      area.width(),
                                      list.getRowHeight());
            }
        }
        return area;
    }

    /**
     * Draw the widgets.
     * 
     * @param commands The frame to fill.
     * @param layer The layer.
     */
    public void render(CommandBuffer commands, int layer)
    {
        screen.render(commands, layer);
    }

    /**
     * Take the action asked, once.
     * 
     * @return The action, or empty if none was asked.
     */
    public Optional<Runnable> takeAction()
    {
        final Optional<Runnable> action = Optional.ofNullable(asked);
        asked = null;
        return action;
    }

    /**
     * Take the change of what is shown, once.
     * 
     * @return <code>true</code> if the focus moved or a button changed.
     */
    public boolean takeChange()
    {
        final boolean taken = changed;
        changed = false;
        return taken;
    }

    /**
     * Take the wish to go back, once.
     * 
     * @return <code>true</code> if the player asked it.
     */
    public boolean takeBack()
    {
        final boolean taken = back;
        back = false;
        return taken;
    }

    /**
     * Get the widget that has the focus.
     * 
     * @return Its identifier, or empty if none can have it.
     */
    public Optional<String> getFocus()
    {
        return Optional.ofNullable(page.getFocus()).map(Widget::getId);
    }

    /**
     * Get the identifiers of the widgets that can be used.
     * 
     * @return The identifiers.
     */
    public List<String> getEnabled()
    {
        final List<String> ids = new ArrayList<>();
        for (final List<ScreenItem> row : rows.values())
        {
            row.forEach(item -> ids.add(item.id()));
        }
        return ids;
    }

    /**
     * Get the place of a widget.
     * 
     * @param id The identifier.
     * @return The place, or empty if the screen has no such widget.
     */
    public Optional<ScreenArea> getArea(String id)
    {
        return Optional.ofNullable(items.get(id)).map(ScreenItem::area);
    }

    @Override
    public void onFocused(Widget widget)
    {
        if (opened)
        {
            art.tell(ScreenCue.MOVE);
        }
        changed = true;
    }

    @Override
    public void onActivated(Widget widget)
    {
        art.tell(ScreenCue.CHOOSE);
        asked = items.get(widget.getId()).action();
    }

    @Override
    public void onChanged(Widget widget)
    {
        if (widget instanceof final Choice choice)
        {
            art.tell(ScreenCue.CHOOSE);
            choose(choice);
        }
        else
        {
            art.tell(ScreenCue.MOVE);
        }
        changed = true;
    }

    /**
     * Apply a choice changed by the player.
     * 
     * @param choice The choice.
     */
    private void choose(Choice choice)
    {
        if (clicked != null && previous.get(choice.getId()).contains(clicked.getPointerX(), clicked.getPointerY()))
        {
            // the engine always goes to the next one
            choice.setIndex(Math.floorMod(choice.getIndex() - 2, choice.getCount()));
        }
        items.get(choice.getId()).action().run();
    }

    @Override
    public void onBack(Page from)
    {
        art.tell(ScreenCue.CHOOSE);
        back = true;
    }

    @Override
    public void close()
    {
        screen.close();
    }

    /**
     * Create a widget of the engine. Its text is not given to it: the engine writes it on the left.
     * 
     * @param id The identifier.
     * @param area The place.
     * @param enabled <code>true</code> if it can be used.
     * @return The widget.
     */
    private static Button create(String id, ScreenArea area, boolean enabled)
    {
        final Button button = new Button(id, "");
        button.setBounds(area.x(), area.y(), area.width(), area.height());
        button.setEnabled(enabled);
        return button;
    }

    /**
     * Add an item.
     * 
     * @param row The rank of its row.
     * @param item The item.
     */
    private void add(int row, ScreenItem item)
    {
        items.put(item.id(), item);
        if (item.isEnabled())
        {
            rows.computeIfAbsent(row, key -> new ArrayList<>()).add(item);
        }
    }

    /**
     * Link the items of a row to their neighbors, and to themselves where there is none.
     * 
     * @param rank The rank of the row.
     */
    private void link(int rank)
    {
        final List<ScreenItem> row = rows.get(rank);
        final List<ScreenItem> above = rows.lowerKey(rank) == null ? row : rows.lowerEntry(rank).getValue();
        final List<ScreenItem> below = rows.higherKey(rank) == null ? row : rows.higherEntry(rank).getValue();
        for (int index = 0; index < row.size(); index++)
        {
            final ScreenItem item = row.get(index);
            if (item.widget() instanceof ListBox)
            {
                // a long list would keep the player away from the buttons
                link(item, Direction.LEFT, below.get(0));
                link(item, Direction.RIGHT, below.get(below.size() - 1));
            }
            // left and right change a choice
            else if (!previous.containsKey(item.id()))
            {
                link(item, Direction.LEFT, row.get(Math.max(0, index - 1)));
                link(item, Direction.RIGHT, row.get(Math.min(row.size() - 1, index + 1)));
            }
            link(item, Direction.UP, nearest(item, row, above));
            link(item, Direction.DOWN, nearest(item, row, below));
        }
    }

    /**
     * Link two items.
     * 
     * @param from The item to leave.
     * @param direction The direction asked.
     * @param target The item to reach.
     */
    private void link(ScreenItem from, Direction direction, ScreenItem target)
    {
        page.link(from.widget(), direction, target.widget());
    }

    /**
     * Get the item to reach in another row.
     * 
     * @param from The item to leave.
     * @param row Its row.
     * @param target The row to reach.
     * @return The nearest item, or the first when the item is alone in its row, as wide as the others together.
     */
    private static ScreenItem nearest(ScreenItem from, List<ScreenItem> row, List<ScreenItem> target)
    {
        if (target.equals(row))
        {
            return from;
        }
        ScreenItem best = target.get(0);
        for (final ScreenItem item : target)
        {
            if (row.size() > 1 && item.distance(from) < best.distance(from))
            {
                best = item;
            }
        }
        return best;
    }

    /**
     * Find the item that can be used under a point.
     * 
     * @param x The horizontal place.
     * @param y The vertical place.
     * @return The item, <code>null</code> if none.
     */
    private ScreenItem find(double x, double y)
    {
        ScreenItem found = null;
        for (final ScreenItem item : items.values())
        {
            if (item.isEnabled() && item.area().contains(x, y))
            {
                found = item;
            }
        }
        return found;
    }

    /**
     * Check if there is an item that cannot be used under a point.
     * 
     * @param x The horizontal position.
     * @param y The vertical position.
     * @return <code>true</code> if so.
     */
    private boolean isRefused(double x, double y)
    {
        return items.values().stream().anyMatch(item -> !item.isEnabled() && item.area().contains(x, y));
    }

    /**
     * Get the color of the text of a button.
     * 
     * @param item The button.
     * @return The color.
     */
    private int getTint(ScreenItem item)
    {
        final int tint;
        if (!item.isEnabled())
        {
            tint = ScreenLayout.FAINT;
        }
        else if (item.equals(pressed))
        {
            tint = ScreenLayout.LIGHT;
        }
        else
        {
            tint = ScreenLayout.INK;
        }
        return tint;
    }
}
