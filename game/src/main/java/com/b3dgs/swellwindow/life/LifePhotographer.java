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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;
import com.b3dgs.swellwindow.solid.SolidTuning;

/**
 * A photographer on the sand, behind a long lens on its tripod: it follows the surfers slowly, takes a few pictures in
 * a row, and looks over its camera now and then. It goes back when the water comes. Just there: nothing in the game
 * asks it anything.
 */
final class LifePhotographer
{
    /** Way at which one is seen little by little when it comes on the beach, in meters. */
    private static final double ENTRY_WAY = 6.0;
    /** Time of the glint of a picture, in seconds. */
    private static final double SHOT_SECONDS = 0.1;
    /** Time the camera is back after a picture, in seconds. */
    private static final double JUMP_SECONDS = 0.14;
    /** Time between two pictures of a row, in seconds. */
    private static final double ROW_SECONDS = 0.3;
    /** Shortest look over the camera, in seconds. */
    private static final double LOOK_MIN = 1.5;
    /** Longest look over the camera, in seconds. */
    private static final double LOOK_MAX = 4.0;
    /** Chance of a look over the camera after a row of pictures, from 0 to 1. */
    private static final double LOOK_CHANCE = 0.35;

    /** Its place, its way and its walk. */
    private final LifeBody body = new LifeBody();
    /** The room it takes on its way. */
    private final Solid room = Solid.disc(SolidKind.PERSON, 0.0, 0.0, SolidTuning.PERSON);
    /** The room it takes at work, with its tripod. */
    private final Solid tripod = Solid.disc(SolidKind.THING, 0.0, 0.0, SolidTuning.TRIPOD);
    /** Its look, from 0. */
    private final int look;
    /** The place alongshore where it works, in meters. */
    private final double x;
    /** The place alongshore where it comes on the beach, in meters. */
    private final double entryX;
    /** The distance from the shoreline where it does, in meters. */
    private double entryY;
    /** The place where it works, in meters from the shoreline. */
    private double y;
    /** What it does. */
    private LifePhotographerState state = LifePhotographerState.AWAY;
    /** The time left of what it does, in seconds. */
    private double timer;
    /** The time left before the camera turns again, in seconds. */
    private double turning;
    /** The way the camera looks at, from 0 at the left. */
    private int turn = LifePeopleSheets.TURNS / 2;
    /** The way it goes to. */
    private int goal = LifePeopleSheets.TURNS / 2;
    /** The pictures left in the row. */
    private int row;
    /** The pictures taken. */
    private int pictures;
    /** How much of its bag is shown, from 0 to 1. */
    private double bag;

    /**
     * Create a photographer that is away.
     * 
     * @param look Its look, from 0.
     * @param x The place alongshore where it works, in meters.
     * @param entryX The place alongshore where it comes on the beach, in meters.
     * @param walk Its walk, by rank of the direction.
     */
    LifePhotographer(int look, double x, double entryX, Animation[] walk)
    {
        super();
        this.look = look;
        this.x = x;
        this.entryX = entryX;
        body.play(walk);
    }

    /**
     * Find a place on the sand close to the water.
     * 
     * @param shoreline The edge of the water.
     * @return <code>true</code> if there is one.
     */
    private boolean findPlace(LifeShoreline shoreline)
    {
        final double water = shoreline.getWater(x);
        y = Math.max(LifePeopleTuning.PHOTO_LOW, water - LifePeopleTuning.PHOTO_WATER);
        return water - y >= LifePeopleTuning.PHOTO_NEAR + 1.0;
    }

    /**
     * Start a slot out of the beach.
     * 
     * @param shoreline The lines of the shore.
     */
    void enterAway(LifeShoreline shoreline)
    {
        entryY = Math.max(LifeBather.ENTRY_Y - ENTRY_WAY, shoreline.getDune(entryX));
        state = LifePhotographerState.AWAY;
        bag = 0.0;
    }

    /**
     * Start a slot at work, if there is sand for it.
     * 
     * @param random The stream of the slot.
     * @param shoreline The lines of the shore.
     */
    void enterThere(RandomSource random, LifeShoreline shoreline)
    {
        enterAway(shoreline);
        if (findPlace(shoreline))
        {
            body.place(x, y);
            bag = 1.0;
            aim(random);
        }
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param asked If the session is worth pictures.
     * @param random The stream of the slot.
     * @param shoreline The edge of the water.
     */
    void update(double stepSeconds, boolean asked, RandomSource random, LifeShoreline shoreline)
    {
        body.capture();
        if (state == LifePhotographerState.WALKING)
        {
            walk(stepSeconds, random, shoreline);
        }
        else if (state.isAtWork())
        {
            work(stepSeconds, random);
            final double gap = shoreline.getWater(x) - y;
            if (gap < LifePeopleTuning.PHOTO_NEAR || gap > LifePeopleTuning.PHOTO_FAR)
            {
                state = LifePhotographerState.WALKING;
            }
        }
        else if (asked && findPlace(shoreline))
        {
            body.place(entryX, entryY);
            state = LifePhotographerState.WALKING;
        }
        bag = LifeFamily.follow(bag, state.isAtWork(), stepSeconds);
        room.update(stepSeconds);
    }

    /**
     * Take its room on the beach.
     * 
     * @param people The room of the people, to add to.
     */
    void stand(List<Solid> people)
    {
        if (state.isAtWork())
        {
            room.settle();
            tripod.place(body.getX(), body.getY());
            people.add(tripod);
        }
        else if (state == LifePhotographerState.WALKING)
        {
            room.place(body.getX(), body.getY());
            people.add(room);
        }
    }

    /**
     * Get the room it takes on its way, pushed a little out of the way of a surfer.
     * 
     * @return The room.
     */
    Solid getRoom()
    {
        return room;
    }

    /**
     * Walk to its place, or out of the beach when there is no sand left for it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream.
     * @param shoreline The edge of the water.
     */
    private void walk(double stepSeconds, RandomSource random, LifeShoreline shoreline)
    {
        final boolean placed = findPlace(shoreline);
        final double toX = placed ? x : entryX;
        final double toY = placed ? y : entryY;
        final double most = LifePeopleTuning.WALK * stepSeconds;
        if (body.getDistance(toX, toY) > most)
        {
            body.aim(toX, toY);
            body.move(most);
            body.animate(stepSeconds);
        }
        else if (placed)
        {
            body.moveTo(toX, toY);
            aim(random);
        }
        else
        {
            state = LifePhotographerState.AWAY;
        }
    }

    /**
     * Follow the surfers and take pictures of them.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream.
     */
    private void work(double stepSeconds, RandomSource random)
    {
        timer -= stepSeconds;
        if (state == LifePhotographerState.AIMING)
        {
            pan(stepSeconds);
        }
        if (timer <= 0.0)
        {
            next(random);
        }
    }

    /**
     * Turn the camera slowly toward where it goes.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void pan(double stepSeconds)
    {
        turning -= stepSeconds;
        if (turning <= 0.0 && turn != goal)
        {
            turn += Integer.signum(goal - turn);
            turning = LifePeopleTuning.PHOTO_TURN;
        }
    }

    /**
     * Go on to what follows: the picture, the camera that jumps, the next one of the row, then a look or another aim.
     * 
     * @param random The stream.
     */
    private void next(RandomSource random)
    {
        switch (state)
        {
            case AIMING ->
            {
                state = LifePhotographerState.SHOOTING;
                timer = SHOT_SECONDS;
                pictures++;
            }
            case SHOOTING ->
            {
                state = LifePhotographerState.JUMPING;
                timer = JUMP_SECONDS;
            }
            case JUMPING -> follow(random);
            default -> aim(random);
        }
    }

    /**
     * Go on after a picture.
     * 
     * @param random The stream.
     */
    private void follow(RandomSource random)
    {
        row--;
        if (row > 0)
        {
            state = LifePhotographerState.AIMING;
            timer = ROW_SECONDS;
        }
        else if (random.nextDouble() < LOOK_CHANCE)
        {
            state = LifePhotographerState.LOOKING;
            timer = Values.lerp(LOOK_MIN, LOOK_MAX, random.nextDouble());
        }
        else
        {
            aim(random);
        }
    }

    /**
     * Aim at a part of the sea for a while.
     * 
     * @param random The stream.
     */
    private void aim(RandomSource random)
    {
        state = LifePhotographerState.AIMING;
        timer = Values.lerp(LifePeopleTuning.PHOTO_WAIT_MIN, LifePeopleTuning.PHOTO_WAIT_MAX, random.nextDouble());
        goal = random.nextInt(LifePeopleSheets.TURNS);
        row = 1 + random.nextInt(LifePeopleTuning.PHOTO_ROW);
    }

    /**
     * Get what it does.
     * 
     * @return The state.
     */
    LifePhotographerState getState()
    {
        return state;
    }

    /**
     * Get its look.
     * 
     * @return The look, from 0.
     */
    int getLook()
    {
        return look;
    }

    /**
     * Get the way the camera looks at.
     * 
     * @return The way, from 0 at the left of the sea.
     */
    int getTurn()
    {
        return turn;
    }

    /**
     * Get the number of pictures taken.
     * 
     * @return The number, only growing.
     */
    int getPictures()
    {
        return pictures;
    }

    /**
     * Get its place and its walk.
     * 
     * @return The body, to read only.
     */
    LifeBody getBody()
    {
        return body;
    }

    /**
     * Get how much of it is seen.
     * 
     * @return The part, from 0 where it comes on the beach to 1.
     */
    double getShown()
    {
        return Curve.clamp(body.getDistance(entryX, entryY) / ENTRY_WAY, 0.0, 1.0);
    }

    /**
     * Get how much of its bag is shown.
     * 
     * @return The part, from 0 to 1.
     */
    double getBag()
    {
        return bag;
    }
}
