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
package com.b3dgs.swellwindow.life;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.scenery.Scenery;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.solid.Solids;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The life of the beach: the wood and the seaweed the sea has left on the sand of the day, the gulls at the edge of the
 * water, the birds over the sea, the dolphins beyond the break, the bathers and the photographers. All of it comes from
 * the seed of the game, the day and the slot, and moves in the update step only. Nobody has to be on the beach. It
 * stops nothing and nobody.
 */
public final class Life implements AutoCloseable
{
    /** The place alongshore of the player when there is nobody: too far to scare anything. */
    public static final double NOBODY = Double.POSITIVE_INFINITY;

    /** The seed of the game. */
    private final long seed;
    /** The weather of the game. */
    private final Weather weather;
    /** The sheets. */
    private final LifeSheets sheets;
    /** The place of the beach in the view. */
    private final LifeWindow window;
    /** The drawing. */
    private final LifePainter painter;
    /** What stands on the coast. */
    private final Scenery scenery;
    /** The lines of the shore. */
    private final LifeShoreline shoreline;
    /** The gulls. */
    private final LifeGulls gulls;
    /** The birds over the sea. */
    private final LifeBirds birds;
    /** The dolphins. */
    private final LifeDolphins dolphins;
    /** The bathers and the photographers. */
    private final LifePeople people;
    /** What tells it to who looks from elsewhere. */
    private final LifeTeller teller = LifeTeller.create();
    /** What the sea has left on the sand, new each day. */
    private LifeSand sand;
    /** The day of the sand. */
    private int sandDay = -1;
    /** The shore followed. */
    private Shore shore;

    /**
     * Create without life, to give a slot.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param weather The weather of the game.
     * @param seed The seed of the game.
     * @param length The length of the beach, in meters.
     */
    private Life(Resources resources, ImageCache images, Weather weather, long seed, double length)
    {
        super();
        this.weather = weather;
        this.seed = seed;
        sheets = new LifeSheets(resources, images);
        window = new LifeWindow(SeaTuning.SEA_ROWS);
        painter = new LifePainter(sheets, window, SeaTuning.SEA_ROWS);
        scenery = Scenery.of(resources, images, SeaTuning.SEA_ROWS);
        shoreline = new LifeShoreline(length, seed);
        gulls = new LifeGulls(sheets);
        birds = new LifeBirds(sheets);
        dolphins = new LifeDolphins(sheets);
        people = LifePeople.of(resources, images, window, weather, seed, shoreline);
    }

    /**
     * Create without life, to give a slot.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param weather The weather of the game.
     * @param seed The seed of the game.
     * @param length The length of the beach, in meters.
     * @return The life, closed with the scene.
     */
    public static Life of(Resources resources, ImageCache images, Weather weather, long seed, double length)
    {
        return new Life(resources, images, weather, seed, length);
    }

    /**
     * Take the life of a slot, already there at its start.
     * 
     * @param beach The beach of the day.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param start The shore at the start of the slot.
     */
    public void enter(Beach beach, int day, Slot slot, Shore start)
    {
        if (day != sandDay)
        {
            sandDay = day;
            shoreline.enter(beach);
            scenery.enter(beach);
            sand = LifeSand.of(seed, weather, day, beach, shoreline);
        }
        shore = start;
        shoreline.follow(shore);
        scenery.follow(shore);
        final long rank = (long) day * Slot.values().length + slot.ordinal();
        gulls.enter(seed, rank, shoreline);
        birds.enter(seed, rank);
        dolphins.enter(seed, rank);
        people.enter(beach, day, slot, shore);
        people.stand(getSolids().getPeople());
        people.clear(gulls);
    }

    /**
     * Follow the tide.
     * 
     * @param current The shore.
     */
    public void follow(Shore current)
    {
        if (!current.equals(shore))
        {
            shore = current;
            shoreline.follow(shore);
            scenery.follow(shore);
            people.follow(shore);
        }
    }

    /**
     * Follow the hour: the bathers and the photographers come and leave with it. A life that is never told stays at the
     * hour its slot started.
     * 
     * @param date The time of the {@link com.b3dgs.swellwindow.common.Calendar}, in seconds.
     */
    public void follow(double date)
    {
        people.follow(date);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param viewX The place alongshore of the middle of the view, in meters.
     * @param playerX The place alongshore of the player, in meters, {@link #NOBODY} without any.
     * @param playerY The distance from the shoreline of the player, in meters.
     */
    public void update(double stepSeconds, double viewX, double playerX, double playerY)
    {
        scenery.update(stepSeconds);
        gulls.update(stepSeconds, shoreline, playerX, playerY);
        birds.update(stepSeconds, shoreline, viewX, playerY);
        dolphins.update(stepSeconds, shoreline, viewX, playerX, playerY);
        people.update(stepSeconds);
        people.stand(getSolids().getPeople());
        people.scare(gulls);
    }

    /**
     * Draw what the waves and the player are over: what lies on the sand and stands on it, and the dolphins.
     * 
     * @param commands The frame to fill.
     * @param view The part of the beach in view.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    public void renderUnder(CommandBuffer commands, ViewWindow view, double alpha)
    {
        window.look(view, alpha);
        painter.renderSand(commands, sand, shoreline, view.getTop());
        scenery.render(commands, view);
        painter.renderDolphins(commands, dolphins);
    }

    /**
     * Draw what is over the waves and under the player: the bathers, the photographers, then the gulls on the sand.
     * 
     * @param commands The frame to fill.
     * @param view The part of the beach in view.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    public void renderGround(CommandBuffer commands, ViewWindow view, double alpha)
    {
        window.look(view, alpha);
        people.render(commands);
        for (int flock = 0; flock < gulls.getCount(); flock++)
        {
            painter.renderGround(commands, gulls.getFlock(flock));
        }
    }

    /**
     * Tell what lives on the beach and where, for a picture of it that is not the one from above.
     * 
     * @param watcher Who is told.
     * @param alpha The part of the last step to tell, from 0 to 1.
     */
    public void tell(LifeWatcher watcher, double alpha)
    {
        teller.start(watcher, alpha);
        people.tell(teller);
        teller.tell(gulls);
        teller.tell(birds);
        teller.tell(dolphins);
    }

    /**
     * Draw what flies over all.
     * 
     * @param commands The frame to fill.
     * @param view The part of the beach in view.
     * @param alpha The part of the last step to draw, from 0 to 1.
     */
    public void renderSky(CommandBuffer commands, ViewWindow view, double alpha)
    {
        window.look(view, alpha);
        for (int flock = 0; flock < gulls.getCount(); flock++)
        {
            painter.renderShadows(commands, gulls.getFlock(flock));
            painter.renderSky(commands, gulls.getFlock(flock));
        }
        painter.renderBirds(commands, birds);
    }

    /**
     * Get the number of gulls in the view.
     * 
     * @param view The part of the beach in view.
     * @return The number, on the sand or in the air.
     */
    public int countGulls(ViewWindow view)
    {
        window.look(view, 1.0);
        int count = 0;
        for (int rank = 0; rank < gulls.getCount(); rank++)
        {
            final LifeFlock flock = gulls.getFlock(rank);
            for (int gull = 0; gull < flock.getSize(); gull++)
            {
                if (flock.getGull(gull).isThere() && window.isIn(flock.getGull(gull).getBody()))
                {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Get the number of birds of the sea in the view.
     * 
     * @param view The part of the beach in view.
     * @return The number.
     */
    public int countBirds(ViewWindow view)
    {
        window.look(view, 1.0);
        int count = 0;
        for (int rank = 0; rank < birds.getCount(); rank++)
        {
            if (window.isIn(birds.getBird(rank)))
            {
                count++;
            }
        }
        return count;
    }

    /**
     * Get the number of dolphins that show in the view.
     * 
     * @param view The part of the beach in view.
     * @return The number, those under water left out.
     */
    public int countDolphins(ViewWindow view)
    {
        window.look(view, 1.0);
        int count = 0;
        for (int rank = 0; rank < dolphins.getCount(); rank++)
        {
            final LifeDolphin dolphin = dolphins.getDolphin(rank);
            if (dolphin.getShown() > 0.0 && window.isIn(dolphin.getBody()))
            {
                count++;
            }
        }
        return count;
    }

    /**
     * Get the number of bathers in the view.
     * 
     * @param view The part of the beach in view.
     * @return The number, on the sand and in the water.
     */
    public int countBathers(ViewWindow view)
    {
        window.look(view, 1.0);
        return people.countBathers();
    }

    /**
     * Get the number of photographers in the view.
     * 
     * @param view The part of the beach in view.
     * @return The number.
     */
    public int countPhotographers(ViewWindow view)
    {
        window.look(view, 1.0);
        return people.countPhotographers();
    }

    /**
     * Get what stands in the way of the surfers: the things of the coast, and the people of the beach.
     * 
     * @return The room they take, followed at each step.
     */
    public Solids getSolids()
    {
        return scenery.getSolids();
    }

    /**
     * Get the bathers and the photographers.
     * 
     * @return The people, to read only.
     */
    LifePeople getPeople()
    {
        return people;
    }

    /**
     * Get what the sea has left on the sand.
     * 
     * @return The things of the day, to read only.
     */
    LifeSand getSand()
    {
        return sand;
    }

    /**
     * Get the lines of the shore.
     * 
     * @return The lines, to read only.
     */
    LifeShoreline getShoreline()
    {
        return shoreline;
    }

    /**
     * Get the gulls.
     * 
     * @return The gulls, to read only.
     */
    public LifeGulls getGulls()
    {
        return gulls;
    }

    /**
     * Get the birds over the sea.
     * 
     * @return The birds, to read only.
     */
    LifeBirds getBirds()
    {
        return birds;
    }

    /**
     * Get the dolphins.
     * 
     * @return The dolphins, to read only.
     */
    public LifeDolphins getDolphins()
    {
        return dolphins;
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        scenery.close();
        people.close();
        sheets.close();
    }
}
