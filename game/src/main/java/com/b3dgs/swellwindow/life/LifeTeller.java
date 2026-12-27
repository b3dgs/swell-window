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

/**
 * Tells what lives on the beach and where, for a picture of it that is not the one from above. It reads only.
 */
final class LifeTeller
{
    /** Way of the parasol of a single towel to the right of the middle of its group, in meters. */
    private static final double BESIDE = 7.0;
    /** Way of a parasol behind the towels, in meters. */
    private static final double BEHIND = 5.0;
    /** The height of a bird over the sea. */
    private static final double BIRD_HEIGHT = 0.6;

    /** Who is told. */
    private LifeWatcher watcher;
    /** The part of the last step to tell, from 0 to 1. */
    private double alpha;

    /**
     * Create one that tells nobody yet.
     */
    private LifeTeller()
    {
        super();
    }

    /**
     * Create one that tells nobody yet.
     * 
     * @return What tells.
     */
    static LifeTeller create()
    {
        return new LifeTeller();
    }

    /**
     * Start to tell.
     * 
     * @param who Who is told.
     * @param part The part of the last step to tell, from 0 to 1.
     */
    void start(LifeWatcher who, double part)
    {
        watcher = who;
        alpha = part;
    }

    /**
     * Tell of a body.
     * 
     * @param kind What it is.
     * @param look The rank of its look.
     * @param body The body.
     * @param height How high it flies, from 0 to 1.
     * @param shown How much it shows, from 0 to 1.
     */
    private void tell(LifeKind kind, int look, LifeBody body, double height, double shown)
    {
        if (shown > 0.0)
        {
            watcher.see(kind, look, body.getX(alpha), body.getY(alpha), height, shown);
        }
    }

    /**
     * Tell of the gulls.
     * 
     * @param gulls The gulls.
     */
    void tell(LifeGulls gulls)
    {
        for (int rank = 0; rank < gulls.getCount(); rank++)
        {
            tell(gulls.getFlock(rank));
        }
    }

    /**
     * Tell of a group of gulls.
     * 
     * @param flock The group.
     */
    private void tell(LifeFlock flock)
    {
        for (int rank = 0; rank < flock.getSize(); rank++)
        {
            final LifeGull gull = flock.getGull(rank);
            if (gull.isThere())
            {
                final boolean feet = gull.getMove().isOnFeet();
                tell(feet ? LifeKind.GULL_STANDING : LifeKind.GULL_FLYING,
                     rank,
                     gull.getBody(),
                     gull.getHeight() / LifeTuning.GULL_HIGH,
                     1.0);
            }
        }
    }

    /**
     * Tell of the birds over the sea.
     * 
     * @param birds The birds.
     */
    void tell(LifeBirds birds)
    {
        for (int rank = 0; rank < birds.getCount(); rank++)
        {
            tell(LifeKind.BIRD, rank, birds.getBird(rank), BIRD_HEIGHT, 1.0);
        }
    }

    /**
     * Tell of the dolphins that show.
     * 
     * @param dolphins The dolphins.
     */
    void tell(LifeDolphins dolphins)
    {
        for (int rank = 0; rank < dolphins.getCount(); rank++)
        {
            final LifeDolphin dolphin = dolphins.getDolphin(rank);
            final LifeBody body = dolphin.getBody();
            tell(LifeKind.DOLPHIN, body.getX() < body.getX(0.0) ? 1 : 0, body, 0.0, dolphin.getShown());
        }
    }

    /**
     * Tell of the bathers and of their parasols.
     * 
     * @param bathers The bathers.
     */
    void tell(LifeBathers bathers)
    {
        final List<LifeBather> all = bathers.getBathers();
        for (int rank = 0; rank < all.size(); rank++)
        {
            tell(all.get(rank), rank);
        }
        final List<LifeFamily> families = bathers.getFamilies();
        for (int rank = 0; rank < families.size(); rank++)
        {
            final LifeFamily family = families.get(rank);
            if (family.getKind().parasol() >= 0 && family.getShown() > 0.0)
            {
                final double beside = family.getKind().adults() > 1 ? 0.0 : BESIDE;
                watcher.see(LifeKind.PARASOL,
                            rank,
                            family.getX() + beside,
                            family.getLaidY() - BEHIND,
                            0.0,
                            family.getShown());
            }
        }
    }

    /**
     * Tell of a bather.
     * 
     * @param bather The bather.
     * @param look The rank of its look.
     */
    private void tell(LifeBather bather, int look)
    {
        if (bather.isThere())
        {
            final LifeKind kind = switch (bather.getPose())
            {
                case WALK -> LifeKind.BATHER;
                case WADE, SWIM -> LifeKind.WADER;
                default -> LifeKind.LYING;
            };
            tell(kind, look, bather.getBody(), 0.0, bather.getShown());
        }
    }

    /**
     * Tell of the photographers.
     * 
     * @param photographers The photographers.
     */
    void tell(LifePhotographers photographers)
    {
        final List<LifePhotographer> all = photographers.getAll();
        for (int rank = 0; rank < all.size(); rank++)
        {
            final LifePhotographer each = all.get(rank);
            if (each.getState() != LifePhotographerState.AWAY)
            {
                tell(LifeKind.PHOTOGRAPHER, each.getLook(), each.getBody(), 0.0, each.getShown());
            }
        }
    }
}
