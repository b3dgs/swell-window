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
package com.b3dgs.swellwindow.surfer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.ride.RideTuning;

/**
 * The places to wait at all the peaks of the beach whose waves open, one for each bank (REQ-14): the player chooses
 * where to go. A bank whose waves close out, or break out of reach, has none. A mark stays between two waves, since the
 * bank does not change, and is pale: the one of {@link LineupSpot} tells which wave comes to the player.
 */
public final class LineupMarks
{
    /** The marks, by bank. */
    private final List<LineupMark> marks = new ArrayList<>();
    /** The bank to look at next. */
    private int next;
    /** The played time of the last look, in seconds. */
    private double played;

    /**
     * Create without any mark.
     */
    LineupMarks()
    {
        super();
    }

    /**
     * Look at the waves of a bank, the next one at each call.
     * 
     * @param waves The waves of the slot.
     * @param fromX The place of the player alongshore, in meters.
     */
    void look(SlotWaves waves, double fromX)
    {
        final Beach beach = waves.getField().getBeach();
        while (marks.size() < beach.getBanks().size())
        {
            marks.add(new LineupMark());
        }
        if (waves.getPlayed() < played)
        {
            // another slot, with its own waves
            marks.forEach(LineupMark::clear);
        }
        played = waves.getPlayed();
        skip(waves);
        read(waves, beach.shoal(next), fromX, marks.get(next));
        next = (next + 1) % marks.size();
    }

    /**
     * Go to the next bank whose waves are followed. Those so far from the player that they are not have no mark.
     * 
     * @param waves The waves of the slot.
     */
    private void skip(SlotWaves waves)
    {
        final Beach beach = waves.getField().getBeach();
        for (int rank = 0; rank < marks.size() && !isFollowed(waves, beach.shoal(next)); rank++)
        {
            marks.get(next).clear();
            next = (next + 1) % marks.size();
        }
    }

    /**
     * Check if the waves of a bank are followed.
     * 
     * @param waves The waves of the slot.
     * @param shoal The middle of its shoal alongshore, in meters.
     * @return <code>true</code> if so, all around the place to wait.
     */
    private static boolean isFollowed(SlotWaves waves, double shoal)
    {
        return waves.getField().isFollowed(shoal, 2.0 * RideTuning.LINEUP_SHOAL);
    }

    /**
     * Read the next wave of a bank.
     * 
     * @param waves The waves of the slot.
     * @param shoal The middle of its shoal alongshore, in meters.
     * @param fromX The place of the player alongshore, in meters.
     * @param mark The mark of the bank.
     */
    private static void read(SlotWaves waves, double shoal, double fromX, LineupMark mark)
    {
        final double place = waves.getBreakLine(shoal) + RideTuning.LINEUP_RUN;
        if (waves.getConditions().isFlat() || place > SeaTuning.SEA_LIMIT)
        {
            mark.clear();
        }
        else
        {
            // a peak that opens to both sides is waited for on the side the player comes from
            final double x = shoal + Math.signum(fromX - shoal) * RideTuning.LINEUP_SHOAL;
            final Optional<LineupReading> wave = Lineup.look(waves.getField(),
                                                             waves.getConditions().wind(),
                                                             x,
                                                             place,
                                                             waves.getBreakingHeight());
            wave.filter(reading -> !reading.peak().open()).ifPresent(reading -> mark.clear());
            wave.filter(reading -> reading.peak().open())
                .ifPresent(reading -> mark.aim(reading.peak(), x + reading.moveX(), place + reading.moveY()));
        }
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shown <code>true</code> to show the marks, <code>false</code> to fade them.
     * @param main The mark of the wave that comes to the player, whose bank has no other one.
     * @param there <code>true</code> if the player is at the place of that wave.
     */
    void update(double stepSeconds, boolean shown, LineupMark main, boolean there)
    {
        final boolean led = there || main.isSeen();
        for (final LineupMark mark : marks)
        {
            final boolean same = led && Math.abs(mark.getX() - main.getX()) < RideTuning.LINEUP_SHOAL;
            mark.update(stepSeconds, shown && !same ? RideTuning.LINEUP_OTHER : 0.0);
        }
    }

    /**
     * Get the marks that are seen.
     * 
     * @return The marks, along the beach.
     */
    public List<LineupMark> getSeen()
    {
        final List<LineupMark> seen = new ArrayList<>();
        for (final LineupMark mark : marks)
        {
            if (mark.isSeen())
            {
                seen.add(mark);
            }
        }
        return Collections.unmodifiableList(seen);
    }
}
