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

/**
 * Who is told what lives on the beach and where, one after the other ({@link Life#tell(LifeWatcher, double)}).
 */
@FunctionalInterface
public interface LifeWatcher
{
    /**
     * Take one of them.
     * 
     * @param kind What it is.
     * @param look The rank of its look, from 0, or 1 for one that goes to the left and 0 to the right.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param height How high it flies, from 0 on the ground to 1.
     * @param shown How much it shows, from 0 excluded to 1.
     */
    void see(LifeKind kind, int look, double x, double y, double height, double shown);
}
