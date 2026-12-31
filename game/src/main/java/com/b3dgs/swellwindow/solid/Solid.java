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
package com.b3dgs.swellwindow.solid;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The room something takes on the beach or on the water, seen from above: a box with round corners, turned or not, or a
 * disc. Somebody gives way a little when pushed, and comes back to its place.
 */
public final class Solid
{
    /** How it stands in the way. */
    private final SolidKind kind;
    /** Half of the width of the box in its round border, in meters. */
    private final double halfX;
    /** Half of the height of the box in its round border, in meters. */
    private final double halfY;
    /** The round border, in meters. */
    private double border;
    /** The cosine of its angle. */
    private final double cos;
    /** The sine of its angle. */
    private final double sin;
    /** The place alongshore of its middle, in meters. */
    private double x;
    /** The distance of its middle from the shoreline, in meters. */
    private double y;
    /** How far it is pushed alongshore, in meters. */
    private double giveX;
    /** How far it is pushed across the shore, in meters. */
    private double giveY;
    /** The same alongshore before the last step, in meters. */
    private double lastGiveX;
    /** The same across the shore before the last step, in meters. */
    private double lastGiveY;
    /** If it was pushed since the last step. */
    private boolean pushed;
    /** How far it can still be pushed in this step, in meters. */
    private double left;

    /**
     * Create a solid.
     * 
     * @param kind How it stands in the way.
     * @param x The place alongshore of its middle, in meters.
     * @param y The distance of its middle from the shoreline, in meters.
     * @param size Its size.
     */
    private Solid(SolidKind kind, double x, double y, Size size)
    {
        super();
        this.kind = kind;
        this.x = x;
        this.y = y;
        halfX = size.halfX - size.border;
        halfY = size.halfY - size.border;
        border = size.border;
        final double angle = StrictMath.toRadians(size.angle);
        cos = StrictMath.cos(angle);
        sin = StrictMath.sin(angle);
    }

    /**
     * Create a box.
     * 
     * @param kind How it stands in the way.
     * @param x The place alongshore of its middle, in meters.
     * @param y The distance of its middle from the shoreline, in meters.
     * @param size Its size.
     * @return The solid.
     */
    public static Solid box(SolidKind kind, double x, double y, Size size)
    {
        return new Solid(kind, x, y, size);
    }

    /**
     * Create a disc.
     * 
     * @param kind How it stands in the way.
     * @param x The place alongshore of its middle, in meters.
     * @param y The distance of its middle from the shoreline, in meters.
     * @param radius Its radius, in meters.
     * @return The solid.
     */
    public static Solid disc(SolidKind kind, double x, double y, double radius)
    {
        return new Solid(kind, x, y, new Size(radius, radius, radius, 0.0));
    }

    /**
     * Put it at a place.
     * 
     * @param newX The place alongshore of its middle, in meters.
     * @param newY The distance of its middle from the shoreline, in meters.
     */
    public void place(double newX, double newY)
    {
        x = newX;
        y = newY;
    }

    /**
     * Take another room, for a disc.
     * 
     * @param radius Its radius, in meters.
     */
    public void take(double radius)
    {
        border = radius;
    }

    /**
     * Look at a point.
     * 
     * @param pointX The place alongshore, in meters.
     * @param pointY The distance from the shoreline, in meters.
     * @param contact Where to write how the point is.
     */
    void look(double pointX, double pointY, SolidContact contact)
    {
        final double wayX = pointX - getX();
        final double wayY = pointY - getY();
        final double inX = wayX * cos + wayY * sin;
        final double inY = wayY * cos - wayX * sin;
        final double overX = inX - Curve.clamp(inX, -halfX, halfX);
        final double overY = inY - Curve.clamp(inY, -halfY, halfY);
        final double way = Math.sqrt(overX * overX + overY * overY);
        if (way > 0.0)
        {
            write(contact, way - border, overX / way, overY / way);
        }
        else if (halfX - Math.abs(inX) < halfY - Math.abs(inY))
        {
            write(contact, Math.abs(inX) - halfX - border, inX < 0.0 ? -1.0 : 1.0, 0.0);
        }
        else
        {
            write(contact, Math.abs(inY) - halfY - border, 0.0, inY < 0.0 ? -1.0 : 1.0);
        }
    }

    /**
     * Write how a point is, turned back to the beach.
     * 
     * @param contact Where to write.
     * @param gap The way to the edge, in meters.
     * @param outX The part of the way out along the width.
     * @param outY The part of the way out along the height.
     */
    private void write(SolidContact contact, double gap, double outX, double outY)
    {
        contact.set(gap, outX * cos - outY * sin, outX * sin + outY * cos);
    }

    /**
     * Push it out of the way, and a little aside so that it goes round who does not move. It is never thrown: who comes
     * over it at once pushes it aside over several steps.
     * 
     * @param wayX The way alongshore, in meters.
     * @param wayY The way across the shore, in meters.
     * @param most The farthest from its place, in meters.
     */
    void push(double wayX, double wayY, double most)
    {
        pushed = true;
        final double asideX = wayX - wayY;
        final double asideY = wayY + wayX;
        final double asked = Math.sqrt(asideX * asideX + asideY * asideY);
        final double given = Math.min(asked, left);
        if (given > 0.0)
        {
            giveX += asideX * given / asked;
            giveY += asideY * given / asked;
            left -= given;
        }
        final double way = Math.sqrt(giveX * giveX + giveY * giveY);
        if (way > most)
        {
            giveX *= most / way;
            giveY *= most / way;
        }
    }

    /**
     * Go on for a step: come back to its place if nobody pushes any more.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        lastGiveX = giveX;
        lastGiveY = giveY;
        final double way = Math.sqrt(giveX * giveX + giveY * giveY);
        if (!pushed && way > 0.0)
        {
            final double part = Math.max(0.0, 1.0 - SolidTuning.GIVE_BACK * stepSeconds / way);
            giveX *= part;
            giveY *= part;
        }
        pushed = false;
        left = SolidTuning.OUT_SPEED * stepSeconds;
    }

    /**
     * Stay where it was pushed: this is its place now.
     */
    public void settle()
    {
        x += giveX;
        y += giveY;
        giveX = 0.0;
        giveY = 0.0;
        lastGiveX = 0.0;
        lastGiveY = 0.0;
    }

    /**
     * Get how it stands in the way.
     * 
     * @return The kind.
     */
    public SolidKind getKind()
    {
        return kind;
    }

    /**
     * Get where it is alongshore, pushed or not.
     * 
     * @return The place of its middle, in meters.
     */
    public double getX()
    {
        return x + giveX;
    }

    /**
     * Get where it is across the shore, pushed or not.
     * 
     * @return The distance of its middle from the shoreline, in meters.
     */
    public double getY()
    {
        return y + giveY;
    }

    /**
     * Get how far it is pushed alongshore between two steps.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The way, in meters.
     */
    public double getGiveX(double alpha)
    {
        return Values.lerp(lastGiveX, giveX, alpha);
    }

    /**
     * Get how far it is pushed across the shore between two steps.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The way, in meters.
     */
    public double getGiveY(double alpha)
    {
        return Values.lerp(lastGiveY, giveY, alpha);
    }

    /**
     * Get the farthest place alongshore it takes from its middle, whatever its angle.
     * 
     * @return The way, in meters.
     */
    double getReach()
    {
        return Math.abs(halfX * cos) + Math.abs(halfY * sin) + border;
    }

    /**
     * Get the way from its edge to a point.
     * 
     * @param pointX The place alongshore, in meters.
     * @param pointY The distance from the shoreline, in meters.
     * @return The way, in meters, under 0 inside.
     */
    public double getGap(double pointX, double pointY)
    {
        final SolidContact contact = new SolidContact();
        look(pointX, pointY, contact);
        return contact.getGap();
    }

    /**
     * The size of a box.
     * 
     * @param halfX Half of its width alongshore, its border included, in meters.
     * @param halfY Half of its height across the shore, its border included, in meters.
     * @param border How round its corners are, in meters, up to the smallest half.
     * @param angle How much it is turned, in degrees counter-clockwise.
     */
    public record Size(double halfX, double halfY, double border, double angle)
    {
        /**
         * Create the size of a box that is not turned.
         * 
         * @param halfX Half of its width alongshore, its border included, in meters.
         * @param halfY Half of its height across the shore, its border included, in meters.
         * @param border How round its corners are, in meters.
         */
        public Size(double halfX, double halfY, double border)
        {
            this(halfX, halfY, border, 0.0);
        }
    }
}
