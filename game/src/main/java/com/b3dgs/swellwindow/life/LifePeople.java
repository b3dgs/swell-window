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

import java.util.List;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The people of the beach who do not surf: the bathers of the town in summer, and the photographers of the best
 * sessions. They stop nobody and change nothing of the waves.
 */
final class LifePeople implements AutoCloseable
{
    /** The sheets. */
    private final LifePeopleSheets sheets;
    /** The drawing. */
    private final LifePeoplePainter painter;
    /** The place of the beach in the view. */
    private final LifeWindow window;
    /** Who comes. */
    private final LifeCrowd crowd;
    /** The lines of the shore. */
    private final LifeShoreline shoreline;
    /** The bathers. */
    private final LifeBathers bathers;
    /** The photographers. */
    private final LifePhotographers photographers;

    /**
     * Create without anybody, to give a slot.
     * 
     * @param sheets The sheets, closed with the people.
     * @param window The place of the beach in the view.
     * @param weather The weather of the game.
     * @param seed The seed of the game.
     * @param shoreline The lines of the shore.
     */
    private LifePeople(LifePeopleSheets sheets, LifeWindow window, Weather weather, long seed, LifeShoreline shoreline)
    {
        super();
        this.sheets = sheets;
        this.window = window;
        this.shoreline = shoreline;
        crowd = new LifeCrowd(seed, weather);
        painter = new LifePeoplePainter(sheets, window);
        bathers = new LifeBathers(seed, sheets, shoreline);
        photographers = new LifePhotographers(seed, sheets, shoreline);
    }

    /**
     * Create without anybody, to give a slot.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param window The place of the beach in the view.
     * @param weather The weather of the game.
     * @param seed The seed of the game.
     * @param shoreline The lines of the shore.
     * @return The people, to close.
     */
    static LifePeople of(Resources resources,
                         ImageCache images,
                         LifeWindow window,
                         Weather weather,
                         long seed,
                         LifeShoreline shoreline)
    {
        return new LifePeople(new LifePeopleSheets(resources, images), window, weather, seed, shoreline);
    }

    /**
     * Take the people of a slot, those of its start already there.
     * 
     * @param beach The beach of the day.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param shore The shore at the start of the slot, that the lines follow.
     */
    void enter(Beach beach, int day, Slot slot, Shore shore)
    {
        crowd.enter(beach, Calendar.time(day, slot));
        follow(shore);
        bathers.enter(day, slot, crowd.getBathers());
        photographers.enter(day, slot, crowd);
    }

    /**
     * Have no gull where the bathers are at the start of a slot.
     * 
     * @param gulls The gulls.
     */
    void clear(LifeGulls gulls)
    {
        for (int rank = 0; rank < gulls.getCount(); rank++)
        {
            final LifeFlock flock = gulls.getFlock(rank);
            for (final LifeBather bather : bathers.getBathers())
            {
                if (isClose(bather, flock, LifePeopleTuning.GULL_ROOM))
                {
                    flock.leave();
                }
            }
        }
    }

    /**
     * Check if a bather is close to a group of gulls.
     * 
     * @param bather The bather.
     * @param flock The gulls.
     * @param way The way under which it is, in meters.
     * @return <code>true</code> if so.
     */
    private static boolean isClose(LifeBather bather, LifeFlock flock, double way)
    {
        return bather.isThere() && flock.isDisturbed(bather.getBody().getX(), bather.getBody().getY(), way);
    }

    /**
     * Scare the gulls the bathers walk to.
     * 
     * @param gulls The gulls.
     */
    void scare(LifeGulls gulls)
    {
        final List<LifeBather> all = bathers.getBathers();
        for (int rank = 0; rank < all.size(); rank++)
        {
            for (int flock = 0; flock < gulls.getCount(); flock++)
            {
                scare(all.get(rank), gulls.getFlock(flock));
            }
        }
    }

    /**
     * Scare a group of gulls a bather walks to.
     * 
     * @param bather The bather.
     * @param flock The gulls.
     */
    private void scare(LifeBather bather, LifeFlock flock)
    {
        if (isClose(bather, flock, LifePeopleTuning.GULL_FLEE))
        {
            final LifeBody body = bather.getBody();
            flock.scare(shoreline, body.getX(), body.getY(), LifePeopleTuning.GULL_FLEE);
        }
    }

    /**
     * Follow the waves.
     * 
     * @param shore The shore, that the lines follow.
     */
    void follow(Shore shore)
    {
        bathers.follow(shore.breakingHeight());
    }

    /**
     * Follow the hour.
     * 
     * @param date The time of the {@link Calendar}, in seconds.
     */
    void follow(double date)
    {
        crowd.follow(date);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        bathers.update(stepSeconds, crowd.getBathers());
        photographers.update(stepSeconds, crowd);
    }

    /**
     * Take the room of all of them on the beach.
     * 
     * @param people The room of the people, to write again.
     */
    void stand(List<Solid> people)
    {
        people.clear();
        final List<LifeBather> all = bathers.getBathers();
        for (int rank = 0; rank < all.size(); rank++)
        {
            all.get(rank).stand(people);
        }
        final List<LifeFamily> families = bathers.getFamilies();
        for (int rank = 0; rank < families.size(); rank++)
        {
            families.get(rank).stand(people);
        }
        final List<LifePhotographer> cameras = photographers.getAll();
        for (int rank = 0; rank < cameras.size(); rank++)
        {
            cameras.get(rank).stand(people);
        }
    }

    /**
     * Tell where they are.
     * 
     * @param teller What tells it.
     */
    void tell(LifeTeller teller)
    {
        teller.tell(bathers);
        teller.tell(photographers);
    }

    /**
     * Draw them where the window looks.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        painter.renderBathers(commands, bathers);
        painter.renderPhotographers(commands, photographers);
    }

    /**
     * Get the number of bathers where the window looks.
     * 
     * @return The number.
     */
    int countBathers()
    {
        final List<LifeBather> all = bathers.getBathers();
        int count = 0;
        for (final LifeBather bather : all)
        {
            if (bather.isThere() && window.isIn(bather.getBody()))
            {
                count++;
            }
        }
        return count;
    }

    /**
     * Get the number of photographers where the window looks.
     * 
     * @return The number.
     */
    int countPhotographers()
    {
        int count = 0;
        for (final LifePhotographer photographer : photographers.getAll())
        {
            if (photographer.getState() != LifePhotographerState.AWAY && window.isIn(photographer.getBody()))
            {
                count++;
            }
        }
        return count;
    }

    /**
     * Get who comes.
     * 
     * @return The crowd, to read only.
     */
    LifeCrowd getCrowd()
    {
        return crowd;
    }

    /**
     * Get the bathers.
     * 
     * @return The bathers, to read only.
     */
    LifeBathers getBathers()
    {
        return bathers;
    }

    /**
     * Get the photographers.
     * 
     * @return The photographers, to read only.
     */
    LifePhotographers getPhotographers()
    {
        return photographers;
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        sheets.close();
    }
}
