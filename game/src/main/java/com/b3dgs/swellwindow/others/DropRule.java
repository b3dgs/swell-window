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
package com.b3dgs.swellwindow.others;

import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.crowd.Regular;

/**
 * Why a surfer would take a wave that belongs to another one: by revenge, because it does not see it, more for a poor
 * surfer and from farther, or because it does not care, by its temper.
 */
final class DropRule
{
    /**
     * Draw what a surfer does with a wave of another one, once for a wave.
     * 
     * @param regular The surfer.
     * @param way How far the other one is, in meters.
     * @param spoil The chance that it wants to spoil the wave, from 0 to 1.
     * @param often How often it forgets itself, over the usual chance, 0 for never.
     * @param random What draws it.
     * @return The reason to take the wave, empty when it lets it go.
     */
    static Optional<DropReason> draw(Regular regular, double way, double spoil, double often, RandomSource random)
    {
        final boolean spite = random.nextDouble() < spoil;
        final boolean blind = random.nextDouble() < often * getBlindChance(regular.skill(), way);
        final boolean rude = random.nextDouble() < often * getRudeChance(regular.temper());
        final DropReason reason;
        if (way > OthersTuning.DROP_WAY)
        {
            reason = null;
        }
        else if (spite)
        {
            reason = DropReason.SPITE;
        }
        else if (blind)
        {
            reason = DropReason.BLIND;
        }
        else
        {
            reason = rude ? DropReason.RUDE : null;
        }
        return Optional.ofNullable(reason);
    }

    /**
     * Get the chance that a surfer does not see another one.
     * 
     * @param skill Its skill, from 0 to 1.
     * @param way How far the other one is, in meters.
     * @return The chance, from 0 to 1.
     */
    static double getBlindChance(double skill, double way)
    {
        final double far = Curve.clamp(way / OthersTuning.DROP_WAY, 0.0, 1.0);
        return OthersTuning.DROP_BLIND * (1.0 - skill) * Values.lerp(OthersTuning.DROP_BESIDE, 1.0, far);
    }

    /**
     * Get the chance that a surfer does not care.
     * 
     * @param temper Its temper, from 0 to 1.
     * @return The chance, from 0 to 1: the kind ones never do it.
     */
    static double getRudeChance(double temper)
    {
        return OthersTuning.DROP_RUDE * temper * temper;
    }

    /**
     * Private constructor.
     */
    private DropRule()
    {
        throw new UnsupportedOperationException();
    }
}
