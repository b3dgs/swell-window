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
package com.b3dgs.swellwindow.scenery;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Landmark;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.solid.Solids;

/**
 * Draws what stands on the coast, under the waves and the player: the sea front of the town, the stream that ends where
 * the sea starts, the rocks, the huts and the rest. Only what is in the view is drawn.
 */
public final class Scenery implements AutoCloseable
{
    /** Time a frame of the stream is shown, in seconds. */
    private static final double STREAM_SECONDS = 0.2;
    /** Start of the names of the frames of the stream. */
    private static final String STREAM_FRAME = "stream-";
    /** The frames of the stream. */
    private static final int STREAM_FRAMES = 4;
    /** Way of the foot of the mast of a flag under the middle of its cell, in pixels. */
    private static final int MAST = 16;

    /** Where the things are. */
    private final SceneryPlan plan = new SceneryPlan();
    /** The room they take. */
    private final Solids solids = SceneryGround.of(plan);
    /** What changes in them. */
    private final SceneryState state = new SceneryState();
    /** The images. */
    private final SheetGroup group;
    /** The lengths of the sea front. */
    private final SpriteSheet front;
    /** The things. */
    private final SpriteSheet things;
    /** The flags. */
    private final SpriteSheet flags;
    /** The stream. */
    private final SpriteSheet stream;
    /** The things, the farthest from the land first. */
    private final List<SceneryThing> laid;
    /** The cells of the things by name. */
    private final Map<String, Integer> cells = new HashMap<>();
    /** The cells of the sea front, from the left. */
    private final int[] lengths;
    /** The height of the beach, from the outer limit to the land, in pixels. */
    private final int beachHeight;

    /**
     * Load the drawings.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param beachHeight The height of the beach, from the outer limit to the land, in pixels.
     */
    private Scenery(Resources resources, ImageCache images, int beachHeight)
    {
        super();
        this.beachHeight = beachHeight;
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        front = loader.load(group, new ResourceKey("life/coast-town.json"));
        things = loader.load(group, new ResourceKey("life/coast-things.json"));
        flags = loader.load(group, new ResourceKey("life/coast-flag.json"));
        stream = loader.load(group, new ResourceKey("life/coast-stream.json"));
        laid = plan.getThings();
        for (final SceneryThing thing : laid)
        {
            put(thing.name());
            if (thing.isRock())
            {
                put(getWet(thing));
            }
        }
        lengths = plan.getFront().stream().mapToInt(this::findCell).toArray();
    }

    /**
     * Load the drawings.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param beachHeight The height of the beach, from the outer limit to the land, in pixels.
     * @return The coast, to close, that asks for a beach.
     */
    public static Scenery of(Resources resources, ImageCache images, int beachHeight)
    {
        return new Scenery(resources, images, beachHeight);
    }

    /**
     * Find the cell of a length of the sea front.
     * 
     * @param length The length.
     * @return The cell.
     */
    private int findCell(SceneryFront length)
    {
        return front.getAnimation(length.getAnimation()).getFrame(0);
    }

    /**
     * Get the name of a rock in the water.
     * 
     * @param rock The rock.
     * @return The name.
     */
    private static String getWet(SceneryThing rock)
    {
        return SceneryThing.WET + rock.name().substring(SceneryThing.ROCK.length());
    }

    /**
     * Find the cell of a thing.
     * 
     * @param name Its name.
     */
    private void put(String name)
    {
        cells.computeIfAbsent(name, key -> Integer.valueOf(things.getAnimation(key).getFrame(0)));
    }

    /**
     * Take the beach of a day.
     * 
     * @param beach The beach.
     */
    public void enter(Beach beach)
    {
        state.enter(beach);
    }

    /**
     * Follow the tide and the waves.
     * 
     * @param shore The shore.
     */
    public void follow(Shore shore)
    {
        state.follow(shore);
    }

    /**
     * Move the stream and the flags.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        state.update(stepSeconds);
    }

    /**
     * Draw what is in the view.
     * 
     * @param commands The frame to fill.
     * @param view The part of the beach in view.
     */
    public void render(CommandBuffer commands, ViewWindow view)
    {
        renderStream(commands, view);
        for (int length = 0; length < lengths.length; length++)
        {
            draw(commands,
                 view,
                 front,
                 lengths[length],
                 SceneryPlan.getFrontX(length),
                 CoastTuning.WALL - SceneryPlan.FRONT_TALL / 2.0);
        }
        for (final SceneryThing thing : laid)
        {
            final String name = thing.isRock() && state.isWet(thing) ? getWet(thing) : thing.name();
            draw(commands, view, things, cells.get(name).intValue(), thing.x(), thing.y());
        }
        final Animation beat = flags.getAnimation(state.getFlag());
        final int frame = (int) (state.getTime() / beat.getFrameDuration(0)) % beat.getFrameCount();
        for (final double x : SceneryPlan.getFlags())
        {
            draw(commands,
                 view,
                 flags,
                 beat.getFrame(frame),
                 x,
                 SceneryPlan.getFlagY() + MAST / (double) Tuning.VIEW_SCALE);
        }
    }

    /**
     * Draw the stream, from the land to the edge of the water: its last length is cut there.
     * 
     * @param commands The frame to fill.
     * @param view The part of the beach in view.
     */
    private void renderStream(CommandBuffer commands, ViewWindow view)
    {
        final int frame = (int) (state.getTime() / STREAM_SECONDS) % STREAM_FRAMES;
        final Animation water = stream.getAnimation(STREAM_FRAME + (frame + 1));
        final double tall = stream.getCellHeight() / (double) Tuning.VIEW_SCALE;
        int part = 0;
        for (double y = -Tuning.VIEW_LAND; y < state.getStream(); y += tall)
        {
            final double shown = Math.min(1.0, (state.getStream() - y) / tall);
            draw(commands,
                 view,
                 new Part(stream, water.getFrame(part % water.getFrameCount()), shown),
                 Landmark.STREAM.getX(),
                 y + tall / 2.0);
            part++;
        }
    }

    /**
     * Draw a whole cell.
     * 
     * @param commands The frame to fill.
     * @param view The part of the beach in view.
     * @param sheet The sheet.
     * @param cell The cell.
     * @param x The place of its middle alongshore, in meters.
     * @param y The distance of its middle from the shoreline, in meters.
     */
    private void draw(CommandBuffer commands, ViewWindow view, SpriteSheet sheet, int cell, double x, double y)
    {
        draw(commands, view, new Part(sheet, cell, 1.0), x, y);
    }

    /**
     * Draw a part of a cell, if it is in the view.
     * 
     * @param commands The frame to fill.
     * @param view The part of the beach in view.
     * @param part The part.
     * @param x The place of the middle of the cell alongshore, in meters.
     * @param y The distance of the middle of the cell from the shoreline, in meters.
     */
    private void draw(CommandBuffer commands, ViewWindow view, Part part, double x, double y)
    {
        final SpriteSheet sheet = part.sheet();
        final int width = sheet.getCellWidth();
        final int height = sheet.getCellHeight();
        final int hidden = height - (int) Math.round(height * part.shown());
        final long left = Math.round(x * Tuning.VIEW_SCALE) - width / 2 - view.getLeft();
        final long top = Math.round(ViewScale.toRow(y, beachHeight)) - height / 2 + hidden - view.getTop();
        if (hidden < height
            && left > -width
            && left < view.getWidth()
            && Math.abs(top + height / 2 - view.getHeight() / 2) < (view.getHeight() + height) / 2)
        {
            final Image image = sheet.getImage();
            commands.add(image.getTexture(),
                         image.getTextureX() + sheet.getCellX(part.cell()),
                         image.getTextureY() + sheet.getCellY(part.cell()) + hidden,
                         width,
                         height - hidden)
                    .position((float) left, (float) top);
        }
    }

    /**
     * Get the flag of the bathing for the waves of a slot.
     * 
     * @param height The breaking height, in meters.
     * @return The name of its animation.
     */
    public static String getFlag(double height)
    {
        return SceneryState.getFlag(height);
    }

    /**
     * Get what stands in the way on the coast.
     * 
     * @return The room of the things, the people to come.
     */
    public Solids getSolids()
    {
        return solids;
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        group.release();
    }

    /**
     * A part of a cell.
     * 
     * @param sheet The sheet.
     * @param cell The cell.
     * @param shown The part shown, from its bottom, from 0 to 1.
     */
    private record Part(SpriteSheet sheet, int cell, double shown)
    {
        // Values only.
    }
}
