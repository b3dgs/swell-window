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
import java.util.List;
import java.util.function.Consumer;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.graphics.TextBox;
import com.b3dgs.lionengine.graphics.VerticalAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * What a screen shows, composed when it changes and drawn at each frame. A kind of drawing is always over the same
 * others: the shade, the panel, the widgets, the frames, the pictures, the texts, then the cursor. One canvas is over
 * another when it starts from a higher layer.
 */
public final class ScreenCanvas
{
    /** Number of layers of a canvas. The first one is left to the world, that the {@code LightEffects} change. */
    public static final int LAYERS = 10;

    /** Layer of the widgets, their texts on the next one. */
    private static final int LAYER_WIDGETS = 3;
    /** Layer of the shade. */
    private static final int LAYER_BACK = 1;
    /** Layer of the panel, under the widgets. */
    private static final int LAYER_PANEL = 2;
    /** Layer of the frames. */
    private static final int LAYER_FRAME = 5;
    /** Layer of the pictures. */
    private static final int LAYER_PICTURE = 7;
    /** Layer of the texts. */
    private static final int LAYER_TEXT = 8;
    /** Layer of the cursor. */
    private static final int LAYER_FOCUS = 9;

    /** What to draw with. */
    private final ScreenArt art;
    /** The first layer. */
    private final int base;
    /** The drawings, in order. */
    private final List<Consumer<CommandBuffer>> drawings = new ArrayList<>();
    /** The texts, in order. */
    private final List<String> written = new ArrayList<>();
    /** The texts too long for their place. */
    private final List<String> cut = new ArrayList<>();

    /**
     * Create an empty canvas, from the first layer.
     * 
     * @param art What to draw with.
     */
    public ScreenCanvas(ScreenArt art)
    {
        this(art, 0);
    }

    /**
     * Create an empty canvas.
     * 
     * @param art What to draw with.
     * @param base The first layer, over those of another canvas from {@link #LAYERS} more.
     */
    public ScreenCanvas(ScreenArt art, int base)
    {
        super();
        this.art = art;
        this.base = base;
    }

    /**
     * Get the layer of the widgets, between the panel and the frames.
     * 
     * @return The layer, their texts on the next one.
     */
    public int getWidgetsLayer()
    {
        return base + LAYER_WIDGETS;
    }

    /**
     * Remove everything.
     */
    public void clear()
    {
        drawings.clear();
        written.clear();
        cut.clear();
    }

    /**
     * Draw everything.
     * 
     * @param commands The frame to fill.
     */
    public void render(CommandBuffer commands)
    {
        for (final Consumer<CommandBuffer> drawing : drawings)
        {
            drawing.accept(commands);
        }
    }

    /**
     * Add a shade over what is behind the canvas, in the whole frame.
     */
    public void shade()
    {
        veil(ScreenLayout.SHADE, ScreenTuning.SCREEN_SHADE);
    }

    /**
     * Add a plain color over what is behind the canvas, in the whole frame.
     * 
     * @param color The color.
     * @param alpha The opacity, from 0 to 1.
     */
    void veil(int color, double alpha)
    {
        final float opacity = (float) alpha;
        drawings.add(commands -> commands.add(art.getPixel(), 0, 0, 1, 1)
                                         .scale(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT)
                                         .tint(color)
                                         .alpha(opacity)
                                         .layer(base + LAYER_BACK));
    }

    /**
     * Add the panel, under the widgets.
     * 
     * @param area Its place.
     */
    public void panel(ScreenArea area)
    {
        frame(LAYER_PANEL, ScreenFrame.PANEL, area);
    }

    /**
     * Add a frame, over the widgets.
     * 
     * @param frame The frame.
     * @param area Its place.
     */
    public void frame(ScreenFrame frame, ScreenArea area)
    {
        frame(LAYER_FRAME, frame, area);
    }

    /**
     * Add the cursor, over everything.
     * 
     * @param area The place of the widget that has the focus.
     */
    void focus(ScreenArea area)
    {
        frame(LAYER_FOCUS, ScreenFrame.FOCUS, area.inset(-ScreenLayout.FOCUS_MARGIN));
    }

    /**
     * Add a plain area under everything but the shade, that shows around a frame.
     * 
     * @param area Its place.
     * @param color Its color.
     */
    public void back(ScreenArea area, int color)
    {
        plain(area, LAYER_PANEL, color);
    }

    /**
     * Add a plain area, over the frames and the pictures added before it, under the texts.
     * 
     * @param area Its place.
     * @param color Its color.
     */
    public void fill(ScreenArea area, int color)
    {
        plain(area, LAYER_PICTURE, color);
    }

    /**
     * Add a gauge.
     * 
     * @param area Its place.
     * @param part The part filled, from 0 to 1.
     */
    public void gauge(ScreenArea area, double part)
    {
        final ScreenArea inside = area.inset(ScreenLayout.SCALE);
        plain(area, LAYER_PICTURE, ScreenLayout.GAUGE_EDGE);
        plain(inside, LAYER_PICTURE, ScreenLayout.GAUGE_EMPTY);
        plain(new ScreenArea(inside.x(), inside.y(), (int) Math.round(inside.width() * part), inside.height()),
              LAYER_PICTURE,
              ScreenLayout.GAUGE_FULL);
    }

    /**
     * Add an image.
     * 
     * @param image The image.
     * @param x The left.
     * @param y The top.
     */
    public void image(Image image, int x, int y)
    {
        drawings.add(commands -> commands.add(image.getTexture(),
                                              image.getTextureX(),
                                              image.getTextureY(),
                                              image.getWidth(),
                                              image.getHeight())
                                         .position((float) x, (float) y)
                                         .layer(base + LAYER_PICTURE));
    }

    /**
     * Add a picture of a sheet.
     * 
     * @param name The sheet.
     * @param cellName The name of the picture.
     * @param x The left.
     * @param y The top.
     * @param alpha The opacity, from 0 to 1.
     */
    public void picture(ScreenSheet name, String cellName, int x, int y, double alpha)
    {
        picture(name, cellName, x, y, alpha, 1.0F);
    }

    /**
     * Add a picture of a sheet at a scale.
     * 
     * @param name The sheet.
     * @param cellName The name of the picture.
     * @param x The left.
     * @param y The top.
     * @param alpha The opacity, from 0 to 1.
     * @param scale The scale.
     */
    public void picture(ScreenSheet name, String cellName, int x, int y, double alpha, float scale)
    {
        final float opacity = (float) alpha;
        final float left = (float) ScreenArea.toGrid(x, ScreenLayout.SCALE);
        final float top = (float) ScreenArea.toGrid(y, ScreenLayout.SCALE);
        final SpriteSheet sheet = art.getSheet(name.at(scale));
        final int cell = sheet.getAnimation(cellName).getFrame(0);
        final Image image = sheet.getImage();
        drawings.add(commands -> commands.add(image.getTexture(),
                                              image.getTextureX() + sheet.getCellX(cell),
                                              image.getTextureY() + sheet.getCellY(cell),
                                              sheet.getCellWidth(),
                                              sheet.getCellHeight())
                                         .position(left, top)
                                         .scale(scale, scale)
                                         .alpha(opacity)
                                         .layer(base + LAYER_PICTURE));
    }

    /**
     * Add a white picture of a sheet in a color.
     * 
     * @param name The sheet.
     * @param cellName The name of the picture.
     * @param x The left.
     * @param y The top.
     * @param color The color.
     */
    public void tinted(ScreenSheet name, String cellName, int x, int y, int color)
    {
        final float left = (float) ScreenArea.toGrid(x, ScreenLayout.SCALE);
        final float top = (float) ScreenArea.toGrid(y, ScreenLayout.SCALE);
        final SpriteSheet sheet = art.getSheet(name);
        final int cell = sheet.getAnimation(cellName).getFrame(0);
        final Image image = sheet.getImage();
        drawings.add(commands -> commands.add(image.getTexture(),
                                              image.getTextureX() + sheet.getCellX(cell),
                                              image.getTextureY() + sheet.getCellY(cell),
                                              sheet.getCellWidth(),
                                              sheet.getCellHeight())
                                         .position(left, top)
                                         .tint(color)
                                         .layer(base + LAYER_PICTURE));
    }

    /**
     * Add a picture of a sheet about a point, at the scale of the frames.
     * 
     * @param name The sheet.
     * @param cellName The name of the picture.
     * @param x The horizontal place of its middle.
     * @param y The vertical place of its middle.
     * @param alpha The opacity, from 0 to 1.
     */
    void around(ScreenSheet name, String cellName, int x, int y, double alpha)
    {
        final SpriteSheet sheet = art.getSheet(name);
        final int cell = sheet.getAnimation(cellName).getFrame(0);
        final Image image = sheet.getImage();
        final float pivotX = (float) (sheet.getCellWidth() / 2.0);
        final float pivotY = (float) (sheet.getCellHeight() / 2.0);
        final float middleX = (float) ScreenArea.toGrid(x, ScreenLayout.SCALE);
        final float middleY = (float) ScreenArea.toGrid(y, ScreenLayout.SCALE);
        drawings.add(commands -> commands.add(image.getTexture(),
                                              image.getTextureX() + sheet.getCellX(cell),
                                              image.getTextureY() + sheet.getCellY(cell),
                                              sheet.getCellWidth(),
                                              sheet.getCellHeight())
                                         .pivot(pivotX, pivotY)
                                         .position(middleX, middleY)
                                         .scale(ScreenLayout.SCALE, ScreenLayout.SCALE)
                                         .alpha((float) alpha)
                                         .layer(base + LAYER_PICTURE));
    }

    /**
     * Add a picture of a sheet without a part of its middle, narrower.
     * 
     * @param name The sheet.
     * @param cellName The name of the picture.
     * @param area The place, no wider than the picture. Its height is the one of the picture.
     * @param edge The width kept from the right end of the picture.
     */
    public void narrow(ScreenSheet name, String cellName, ScreenArea area, int edge)
    {
        final SpriteSheet sheet = art.getSheet(name);
        final int cell = sheet.getAnimation(cellName).getFrame(0);
        part(sheet, cell, 0, new ScreenArea(area.x(), area.y(), area.width() - edge, area.height()));
        part(sheet,
             cell,
             sheet.getCellWidth() - edge,
             new ScreenArea(area.x() + area.width() - edge, area.y(), edge, area.height()));
    }

    /**
     * Add a part of a picture of a sheet, from its top.
     * 
     * @param sheet The sheet.
     * @param cell The picture.
     * @param left The left of the part in the picture.
     * @param asked Its place, and its size.
     */
    private void part(SpriteSheet sheet, int cell, int left, ScreenArea asked)
    {
        final ScreenArea area = asked.onGrid();
        final Image image = sheet.getImage();
        drawings.add(commands -> commands.add(image.getTexture(),
                                              image.getTextureX() + sheet.getCellX(cell) + left,
                                              image.getTextureY() + sheet.getCellY(cell),
                                              area.width(),
                                              area.height())
                                         .position((float) area.x(), (float) area.y())
                                         .layer(base + LAYER_PICTURE));
    }

    /**
     * Add an icon.
     * 
     * @param name Its name.
     * @param x The left.
     * @param y The top.
     */
    public void icon(String name, int x, int y)
    {
        picture(ScreenSheet.ICONS, name, x, y, 1.0F);
    }

    /**
     * Add the pips of a rating.
     * 
     * @param sheet The icons.
     * @param rating The rating, from 0 to 1.
     * @param x The left.
     * @param y The top.
     * @param pitch The space from a pip to the next.
     */
    public void rating(ScreenSheet sheet, double rating, int x, int y, int pitch)
    {
        final long full = Math.round(rating * Tuning.RATING_PIPS);
        for (int pip = 0; pip < Tuning.RATING_PIPS; pip++)
        {
            picture(sheet, pip < full ? "rating-full" : "rating-empty", x + pip * pitch, y, 1.0F);
        }
    }

    /**
     * Add a text, in the middle of the height of its place, on several lines if there is room.
     * 
     * @param text The text.
     * @param area Its place, that it never leaves: what does not fit is not drawn.
     * @param align The side it starts from.
     * @param tint Its color.
     */
    public void text(String text, ScreenArea area, TextAlign align, int tint)
    {
        text(text, area, align, tint, ScreenLayout.SCALE);
    }

    /**
     * Add a text at a scale.
     * 
     * @param text The text.
     * @param area Its place, that it never leaves: what does not fit is not drawn.
     * @param align The side it starts from.
     * @param tint Its color.
     * @param scale The scale.
     */
    public void text(String text, ScreenArea area, TextAlign align, int tint, int scale)
    {
        final ScreenArea place = area.onGrid();
        // the box halves what is left around the text: a multiple of twice the grid keeps the text on the grid
        final int width = align == TextAlign.CENTER ? ScreenArea.toGrid(place.width(), 2 * ScreenLayout.SCALE)
                                                    : place.width();
        final int height = ScreenArea.toGrid(place.height(), 2 * ScreenLayout.SCALE);
        final TextBox box = new TextBox(art.getFont(), width, height, height / (ScreenLayout.FONT_HEIGHT * scale));
        box.setAlign(align);
        box.setVerticalAlign(VerticalAlign.MIDDLE);
        box.setScale(scale);
        box.setTint(tint);
        box.setLayer(base + LAYER_TEXT);
        box.measure(text, 0);
        written.add(text);
        if (box.getEnd() < text.length())
        {
            cut.add(text);
        }
        final double left = place.x();
        final double top = place.y();
        drawings.add(commands -> box.draw(commands, text, 0, left, top));
    }

    /**
     * Get the texts.
     * 
     * @return The texts, in the order they were added.
     */
    public List<String> getTexts()
    {
        return new ArrayList<>(written);
    }

    /**
     * Get the texts too long for their place, for the tests of the languages.
     * 
     * @return The texts, none when all fit.
     */
    public List<String> getCut()
    {
        return new ArrayList<>(cut);
    }

    /**
     * Add a frame on a layer.
     * 
     * @param layer The layer.
     * @param frame The frame.
     * @param area Its place.
     */
    private void frame(int layer, ScreenFrame frame, ScreenArea area)
    {
        final ScreenArea place = area.onGrid();
        drawings.add(commands -> art.getFrames().draw(commands, base + layer, frame, place));
    }

    /**
     * Add a plain area.
     * 
     * @param asked Its place.
     * @param layer The layer.
     * @param color The color.
     */
    private void plain(ScreenArea asked, int layer, int color)
    {
        final ScreenArea area = asked.onGrid();
        drawings.add(commands -> commands.add(art.getPixel(), 0, 0, 1, 1)
                                         .position((float) area.x(), (float) area.y())
                                         .scale((float) area.width(), (float) area.height())
                                         .tint(color)
                                         .layer(base + layer));
    }
}
