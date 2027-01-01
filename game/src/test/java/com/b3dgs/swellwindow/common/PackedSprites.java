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
package com.b3dgs.swellwindow.common;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonObject;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.graphics.ColorTransform;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGrid;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.settings.ScreenTexts;

/**
 * Finds the image a drawn piece comes from, once the images are packed in the atlases of the game.
 */
public final class PackedSprites
{
    /** The atlases. */
    private static final List<Atlas> ATLASES = List.of(Atlas.read("atlas/beach.json"),
                                                       Atlas.read("atlas/front.json"),
                                                       Atlas.read("atlas/ui.json"));
    /** The cells of the boards, cut when they are loaded. */
    private static final List<Atlas> BOARDS = Stream.of("sprites/board", "ride/front-board")
                                                    .flatMap(path -> Stream.of(Board.values())
                                                                           .map(board -> Atlas.cut(path, board)))
                                                    .toList();
    /** The numbers of a cell in an atlas. */
    private static final int CELL_NUMBERS = 6;

    /**
     * The place of a piece in the image it comes from.
     * 
     * @param image The key of the image.
     * @param x The first column, in pixels of the image.
     * @param y The first row, in pixels of the image.
     */
    private record Place(String image, int x, int y)
    {
        // A place
    }

    /**
     * Visible pixels in an atlas.
     * 
     * @param x The first column in the page.
     * @param y The first row in the page.
     * @param width The columns.
     * @param height The rows.
     * @param place Where they are in their image.
     */
    private record Part(int x, int y, int width, int height, Place place)
    {
        /**
         * Check if a piece is in this part.
         * 
         * @param command The piece.
         * @return <code>true</code> if it is.
         */
        private boolean contains(RecordedCommand command)
        {
            return command.getSourceX() >= x
                   && command.getSourceY() >= y
                   && command.getSourceX() + command.getSourceWidth() <= x + width
                   && command.getSourceY() + command.getSourceHeight() <= y + height;
        }
    }

    /**
     * An atlas of one page.
     * 
     * @param width The columns of its page.
     * @param height The rows of its page.
     * @param parts What it holds.
     */
    private record Atlas(int width, int height, List<Part> parts)
    {
        /**
         * Read an atlas.
         * 
         * @param key The key of its file.
         * @return The atlas.
         */
        private static Atlas read(String key)
        {
            final Configuration root = new Configuration(new JsonReader().read(load(key), key).asObject());
            final JsonArray images = root.getArray("images");
            final List<Part> parts = new ArrayList<>();
            for (int i = 0; i < images.size(); i++)
            {
                addParts(parts, images.get(i).asObject());
            }
            final byte[] page = load(root.getArray("pages").get(0).asString());
            return new Atlas(getInt(page, 16), getInt(page, 20), List.copyOf(parts));
        }

        /**
         * Cut the cells of a board as the game does.
         * 
         * @param path The path of the definition of its cells, without its extension.
         * @param board The board.
         * @return Its cells.
         */
        private static Atlas cut(String path, Board board)
        {
            final Resources resources = Game.createResources();
            final SheetGrid grid = new SheetLoader(resources).read(new ResourceKey(path + ".json")).getGrid();
            final String image = path + "-" + ScreenTexts.id(board) + ".png";
            final ImageCache images = new ImageCache(resources, new RecordingBackend());
            try (TrimmedSheet sheet = new TrimmedSheet(images, new ResourceKey(image), grid, ColorTransform.NONE))
            {
                final List<Part> parts = new ArrayList<>();
                for (int cell = 0; cell < grid.columns() * grid.rows(); cell++)
                {
                    parts.add(new Part(sheet.getX(cell),
                                       sheet.getY(cell),
                                       sheet.getWidth(cell),
                                       sheet.getHeight(cell),
                                       new Place(image,
                                                 cell % grid.columns() * grid.cellWidth() + sheet.getLeft(cell),
                                                 cell / grid.columns() * grid.cellHeight() + sheet.getTop(cell))));
                }
                return new Atlas(sheet.getImage().getWidth(), sheet.getImage().getHeight(), List.copyOf(parts));
            }
        }

        /**
         * Add what an image has in an atlas.
         * 
         * @param parts The parts, completed.
         * @param json The image.
         */
        private static void addParts(List<Part> parts, JsonObject json)
        {
            final Configuration image = new Configuration(json);
            final String key = image.getString("image");
            final int x = image.getInt("x");
            final int y = image.getInt("y");
            if (!json.has("trim"))
            {
                parts.add(new Part(x, y, image.getInt("width"), image.getInt("height"), new Place(key, 0, 0)));
                return;
            }
            final Configuration trim = image.getObject("trim");
            final int[] cells = toNumbers(trim.getArray("frames"));
            final int columns = trim.getInt("columns");
            for (int i = 0; i < cells.length; i += CELL_NUMBERS)
            {
                final int cell = i / CELL_NUMBERS;
                final int left = trim.getInt("margin")
                                 + cell % columns * (trim.getInt("cellWidth") + trim.getInt("spacing"));
                final int top = trim.getInt("margin")
                                + cell / columns * (trim.getInt("cellHeight") + trim.getInt("spacing"));
                parts.add(new Part(x + cells[i],
                                   y + cells[i + 1],
                                   cells[i + 2],
                                   cells[i + 3],
                                   new Place(key, left + cells[i + 4], top + cells[i + 5])));
            }
        }
    }

    /**
     * Read a file of the game.
     * 
     * @param key The key of the file.
     * @return Its bytes.
     */
    private static byte[] load(String key)
    {
        try (InputStream file = Game.class.getResourceAsStream(key))
        {
            return file.readAllBytes();
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(key, exception);
        }
    }

    /**
     * Read numbers.
     * 
     * @param values The numbers of a file.
     * @return The numbers.
     */
    private static int[] toNumbers(JsonArray values)
    {
        final int[] numbers = new int[values.size()];
        for (int i = 0; i < numbers.length; i++)
        {
            numbers[i] = values.get(i).asInt();
        }
        return numbers;
    }

    /**
     * Read a number of the header of a picture.
     * 
     * @param bytes The picture.
     * @param at The place of the number.
     * @return The number.
     */
    private static int getInt(byte[] bytes, int at)
    {
        return ByteBuffer.wrap(bytes).getInt(at);
    }

    /**
     * Check if a piece comes from an image.
     * 
     * @param backend The renderer.
     * @param command The piece.
     * @param image The key of the image.
     * @return <code>true</code> if it does.
     */
    public static boolean isFrom(RecordingBackend backend, RecordedCommand command, String image)
    {
        return getImage(backend, command).equals(image);
    }

    /**
     * Get the image a piece comes from.
     * 
     * @param backend The renderer.
     * @param command The piece.
     * @return The key of the image, empty if it is neither packed nor the one of a board.
     */
    public static String getImage(RecordingBackend backend, RecordedCommand command)
    {
        return find(backend, command).map(Place::image).orElse("");
    }

    /**
     * Get the first column of a piece in its image, as if it was not packed.
     * 
     * @param backend The renderer.
     * @param command The piece.
     * @return The column, in pixels.
     */
    public static int getSourceX(RecordingBackend backend, RecordedCommand command)
    {
        return find(backend, command).map(Place::x).orElse(command.getSourceX()).intValue();
    }

    /**
     * Get the first row of a piece in its image, as if it was not packed.
     * 
     * @param backend The renderer.
     * @param command The piece.
     * @return The row, in pixels.
     */
    public static int getSourceY(RecordingBackend backend, RecordedCommand command)
    {
        return find(backend, command).map(Place::y).orElse(command.getSourceY()).intValue();
    }

    /**
     * Find the image a piece comes from.
     * 
     * @param backend The renderer.
     * @param command The piece.
     * @return Its place there, empty if its image is not packed.
     */
    private static Optional<Place> find(RecordingBackend backend, RecordedCommand command)
    {
        final int width = backend.getTextureWidth(command.getTexture());
        final int height = backend.getTextureHeight(command.getTexture());
        return Stream.concat(ATLASES.stream(), BOARDS.stream())
                      .filter(atlas -> atlas.width() == width && atlas.height() == height)
                      .flatMap(atlas -> atlas.parts().stream())
                      .filter(part -> part.contains(command))
                      .findFirst()
                      .map(part -> new Place(part.place().image(),
                                             part.place().x() + command.getSourceX() - part.x(),
                                             part.place().y() + command.getSourceY() - part.y()));
    }

    /**
     * Private constructor.
     */
    private PackedSprites()
    {
        throw new UnsupportedOperationException();
    }
}
