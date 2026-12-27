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
package com.b3dgs.swellwindow.beach;

import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * A beach on a day, never changed: a row of bank units along {@code x}, the first from 0, each
 * {@link Tuning#BEACH_UNIT_WIDTH} wide. The row repeats on both sides, so every {@code x} has a bed. The bars of two
 * units join smoothly. Depths and levels are relative to mean sea level, {@code y} is the distance from the shoreline
 * of a straight beach, positive toward the ocean: the water at a point is {@code depth(x, y) + level} deep, and the
 * sand is dry when it is negative.
 * 
 * <p>
 * The shore follows the banks: a channel that pulls the water out cuts a bay in the beach, a formed shoal has a horn in
 * front of it, and a straight bar a straight shore, but for a small irregularity.
 * </p>
 */
public final class Beach
{
    /** Width of a unit, in meters. */
    private static final double WIDTH = Tuning.BEACH_UNIT_WIDTH;
    /** Bump from which a shoal or a channel is told from the even bar, and middle of a unit. */
    private static final double HALF = 0.5;

    /** The bank of each unit. */
    private final List<Bank> banks;
    /** Slope of the beach face, without unit. */
    private final double faceSlope;
    /** Irregularity of the shoreline. */
    private final Wander shoreline;
    /** Irregularity of the bar and of the bed beyond it. */
    private final Wander offshore;

    /**
     * Create a beach without any irregularity.
     * 
     * @param banks The bank of each unit, one at least.
     * @param faceSlope The slope of the beach face, over {@link Tuning#BEACH_OUTER_SLOPE}, without unit.
     * @throws IllegalArgumentException If there is no bank, or the slope is not finite or too small.
     */
    public Beach(List<Bank> banks, double faceSlope)
    {
        this(banks, faceSlope, Wander.NONE, Wander.NONE);
    }

    /**
     * Create a beach.
     * 
     * @param banks The bank of each unit, one at least.
     * @param faceSlope The slope of the beach face, over {@link Tuning#BEACH_OUTER_SLOPE}, without unit.
     * @param shoreline The irregularity of the shoreline.
     * @param offshore The irregularity of the bar and of the bed beyond it.
     * @throws IllegalArgumentException If there is no bank, or the slope is not finite or too small.
     */
    Beach(List<Bank> banks, double faceSlope, Wander shoreline, Wander offshore)
    {
        if (banks.isEmpty())
        {
            throw new IllegalArgumentException("no bank");
        }
        if (Check.finite(faceSlope, "faceSlope") <= Tuning.BEACH_OUTER_SLOPE)
        {
            throw new IllegalArgumentException("faceSlope is not over the outer slope: " + faceSlope);
        }
        this.banks = List.copyOf(banks);
        this.faceSlope = faceSlope;
        this.shoreline = shoreline;
        this.offshore = offshore;
    }

    /**
     * Draw the beach of day 0.
     * 
     * @param seed The seed of the beach.
     * @param units The number of units, one at least.
     * @param faceSlope The slope of the beach face, over {@link Tuning#BEACH_OUTER_SLOPE}, without unit.
     * @return The beach.
     * @throws IllegalArgumentException If there is no unit, or the slope is not finite or too small.
     */
    public static Beach first(long seed, int units, double faceSlope)
    {
        final RandomSource random = Randomness.stream(seed, Use.BANK, -1L);
        final Bank[] drawn = new Bank[Check.range(units, 0, Integer.MAX_VALUE, "units")];
        for (int rank = 0; rank < units; rank++)
        {
            final double distance = drawAround(random, Tuning.BANK_START_DISTANCE);
            final double crest = Math.min(Bank.bed(distance), drawAround(random, Tuning.BANK_START_CREST));
            final double shape = drawAround(random, Tuning.BANK_START_SHAPE);
            final double channel = Values.lerp(crest, Bank.bed(distance), shape);
            final double shoal = Tuning.BANK_DRIFT_MAX * Randomness.even(random);
            final int unit = Coast.getUnit(units, rank);
            drawn[unit] = Coast.keep(units, unit, new Bank(distance, crest, shape, drawSide(random), channel, shoal));
        }
        final int turns = units * Tuning.SHORE_WANDER_TURNS;
        return new Beach(List.of(drawn),
                         faceSlope,
                         Wander.first(seed, 0, turns),
                         Wander.first(seed, 1, turns));
    }

    /**
     * Draw a number around a mean of day 0.
     * 
     * @param random The stream.
     * @param mean The mean.
     * @return The number.
     */
    private static double drawAround(RandomSource random, double mean)
    {
        return mean * (1.0 + Tuning.BANK_START_SPREAD * Randomness.even(random));
    }

    /**
     * Draw the side of a bank.
     * 
     * @param random The stream.
     * @return The side.
     */
    private static PeelSide drawSide(RandomSource random)
    {
        final double part = random.nextDouble();
        final PeelSide side;
        if (part < Tuning.BANK_BOTH_SHARE)
        {
            side = PeelSide.BOTH;
        }
        else if (part < (1.0 + Tuning.BANK_BOTH_SHARE) / 2.0)
        {
            side = PeelSide.LEFT;
        }
        else
        {
            side = PeelSide.RIGHT;
        }
        return side;
    }

    /**
     * Get a bump: 1 in its middle, smoothly down to 0 at its half width.
     * 
     * @param offset The distance from the middle, in meters.
     * @param part The half width, as a part of a unit.
     * @return The bump, from 0 to 1.
     */
    private static double bump(double offset, double part)
    {
        return 1.0 - Curve.smooth(Math.abs(offset) / (part * WIDTH));
    }

    /**
     * Check a distance from the shoreline.
     * 
     * @param y The distance, in meters.
     * @return The distance.
     * @throws IllegalArgumentException If the distance is not finite.
     */
    private static double checkPlace(double y)
    {
        return Check.finite(y, "y");
    }

    /**
     * Check a level of the tide.
     * 
     * @param level The level, in meters.
     * @return The level.
     * @throws IllegalArgumentException If the level is not finite.
     */
    private static double checkLevel(double level)
    {
        return Check.finite(level, "level");
    }

    /**
     * Check a breaking depth.
     * 
     * @param breakingDepth The depth, in meters.
     * @return The depth.
     * @throws IllegalArgumentException If the depth is negative or not finite.
     */
    private static double checkDepth(double breakingDepth)
    {
        return Check.positive(breakingDepth, "breakingDepth");
    }

    /**
     * Get the beach after a day of waves.
     * 
     * @param seed The seed of the beach.
     * @param day The day index of the waves, from 0.
     * @param power The mean deep-water power of the day, in kilowatts per meter.
     * @return The beach of the next day.
     * @throws IllegalArgumentException If the power is negative or not finite.
     */
    Beach next(long seed, int day, double power)
    {
        final RandomSource random = Randomness.stream(seed, Use.BANK, day);
        final Bank[] moved = new Bank[banks.size()];
        for (int rank = 0; rank < moved.length; rank++)
        {
            final PeelSide side = drawSide(random);
            final int unit = Coast.getUnit(moved.length, rank);
            final Bank bank = banks.get(unit).next(power, Bank.Chance.draw(random, side));
            moved[unit] = Coast.keep(moved.length, unit, bank);
        }
        // the indices 0 and 1 are those of day 0
        final RandomSource shore = Randomness.stream(seed, Use.SHORE, day + 2L);
        final RandomSource added = Randomness.stream(seed, Use.SHORE, -1L - day);
        final int kept = SeaTuning.SEA_BANKS * Tuning.SHORE_WANDER_TURNS;
        final Wander nextShoreline = shoreline.next(shore, added, kept);
        return new Beach(List.of(moved), faceSlope, nextShoreline, offshore.next(shore, added, kept));
    }

    /**
     * Get the banks.
     * 
     * @return The bank of each unit, by growing {@code x}.
     */
    public List<Bank> getBanks()
    {
        return banks;
    }

    /**
     * Get the length of the row of units.
     * 
     * @return The length, in meters.
     */
    public double getLength()
    {
        return banks.size() * WIDTH;
    }

    /**
     * Get the place where a session starts: the spot of the town.
     * 
     * @return The place alongshore, in meters, the middle of a beach that is not the coast.
     */
    public double getStart()
    {
        return isCoast() ? Spot.TOWN.getStart() : getLength() / 2.0;
    }

    /**
     * Check if this beach is the whole coast, with its spots.
     * 
     * @return <code>true</code> if so, <code>false</code> for a row of banks without any {@link Spot}.
     */
    public boolean isCoast()
    {
        return Coast.isWhole(banks.size());
    }

    /**
     * Check if a bank has a peak: a place where its waves break first, and peel from.
     * 
     * @param unit The bank unit, from 0.
     * @return <code>true</code> if so, <code>false</code> on the straight bar of a {@link Landmark}: they close out.
     */
    public boolean hasPeak(int unit)
    {
        return !isCoast() || !Landmark.isAt(unit);
    }

    /**
     * Get how much of the town a place is in front of: the sea wall is there in place of the dune.
     * 
     * @param x The place alongshore, in meters.
     * @return The part, 1 in the town, down to 0 at {@link CoastTuning#WALL_WAY} from it, and 0 on a beach that is not
     *         the coast.
     */
    public double getTown(double x)
    {
        final double out = Math.max(Spot.TOWN.getLeft() - x, x - Spot.TOWN.getRight());
        return isCoast() ? 1.0 - Curve.smooth(out / CoastTuning.WALL_WAY) : 0.0;
    }

    /**
     * Get the unit of a point.
     * 
     * @param x The point alongshore, in meters.
     * @return The index of the unit, from 0.
     * @throws IllegalArgumentException If the point is not finite.
     */
    public int unit(double x)
    {
        return index((int) Math.floor(wrap(x) / WIDTH));
    }

    /**
     * Get the middle of the shoal of a unit.
     * 
     * @param unit The index of the unit, from 0.
     * @return The point alongshore, in meters.
     * @throws IllegalArgumentException If there is no such unit.
     */
    public double shoal(int unit)
    {
        return middle(Check.range(unit, 0, banks.size() - 1, "unit"));
    }

    /**
     * Get the part of the bar at a point.
     * 
     * @param x The point alongshore, in meters.
     * @return The part. A straight bar has its shoal and its channel too, without any relief.
     * @throws IllegalArgumentException If the point is not finite.
     */
    public Relief relief(double x)
    {
        final Relief relief;
        if (channel(x) >= HALF)
        {
            relief = Relief.CHANNEL;
        }
        else if (Math.abs(wrap(x) - middle((int) Math.floor(wrap(x) / WIDTH))) <= HALF
                                                                                    * Tuning.BANK_SHOAL_WIDTH
                                                                                    * WIDTH)
        {
            relief = Relief.SHOAL;
        }
        else
        {
            relief = Relief.BAR;
        }
        return relief;
    }

    /**
     * Get the depth of the bed at a point, continuous alongshore and across the shore.
     * 
     * @param x The point alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The depth under mean sea level, in meters, negative for the sand over it.
     * @throws IllegalArgumentException If the point is not finite.
     */
    public double depth(double x, double y)
    {
        return profile(x).depth(checkPlace(y));
    }

    /**
     * Get the slope of the bed across the shore at a point.
     * 
     * @param x The point alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The slope, positive where the bed goes down toward the ocean, without unit.
     * @throws IllegalArgumentException If the point is not finite.
     */
    public double slope(double x, double y)
    {
        return profile(x).slope(checkPlace(y));
    }

    /**
     * Get the waterline: the first water from the land. A bar can still dry beyond it: {@link #depth(double, double)}
     * tells.
     * 
     * @param x The point alongshore, in meters.
     * @param level The level of the tide, in meters.
     * @return The distance from the shoreline, in meters, negative when the tide is over mean sea level.
     * @throws IllegalArgumentException If a value is not finite.
     */
    public double waterline(double x, double level)
    {
        return profile(x).fromLand(-checkLevel(level));
    }

    /**
     * Get the break line: the first point from the ocean where the water is no deeper than a breaking depth. It follows
     * the shoals and the channels.
     * 
     * @param x The point alongshore, in meters.
     * @param breakingDepth The breaking depth, in meters, as {@link BreakReport#depth()}.
     * @param level The level of the tide, in meters.
     * @return The distance from the shoreline, in meters.
     * @throws IllegalArgumentException If the depth is negative or a value not finite.
     */
    public double breakLine(double x, double breakingDepth, double level)
    {
        return profile(x).fromOcean(checkDepth(breakingDepth) - checkLevel(level));
    }

    /**
     * Get the end of the foam of a broken wave, which lies between the {@link #breakLine(double, double, double) break
     * line} and there.
     * 
     * @param x The point alongshore, in meters.
     * @param breakingDepth The breaking depth, in meters.
     * @param level The level of the tide, in meters.
     * @return The distance from the shoreline, in meters: in the trough when the wave finds deep water again behind the
     *         bar, or else at the edge of the water.
     * @throws IllegalArgumentException If the depth is negative or a value not finite.
     */
    public double foamEnd(double x, double breakingDepth, double level)
    {
        return profile(x).foamEnd(checkDepth(breakingDepth) - checkLevel(level),
                                  -level);
    }

    /**
     * Get the time a wave takes to come from the outer line, {@link Tuning#BEACH_OUTER_LINE}, to a point.
     * 
     * @param x The point alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param level The level of the tide, in meters.
     * @return The time, in seconds, 0 from the outer line on.
     * @throws IllegalArgumentException If a value is not finite.
     */
    public double travel(double x, double y, double level)
    {
        return profile(x).travel(checkPlace(y), checkLevel(level));
    }

    /**
     * Get the times a wave takes from the outer line to places nearer and nearer to the land, the same as
     * {@link #travel(double, double, double)} at each, in one pass.
     * 
     * @param x The point alongshore, in meters.
     * @param level The level of the tide, in meters.
     * @param times The times to fill, in seconds, always growing: the first one at the outer line, then one every
     *            {@link Profile#TRAVEL_STEP}.
     * @throws IllegalArgumentException If a value is not finite.
     */
    void travels(double x, double level, double[] times)
    {
        profile(x).travels(checkLevel(level), times);
    }

    /**
     * Get the depth of the crest of the bar at a point, the shallowest water a wave crosses before the trough.
     * 
     * @param x The point alongshore, in meters.
     * @return The depth under mean sea level, in meters.
     * @throws IllegalArgumentException If the point is not finite.
     */
    public double barDepth(double x)
    {
        return profile(x).crest();
    }

    /**
     * Get how a wave breaks on the shoal of a unit.
     * 
     * @param unit The index of the unit, from 0.
     * @param wave The wave in deep water, of a height over zero.
     * @param level The level of the tide, in meters.
     * @param wind The local wind.
     * @param surferSpeed The speed the surfer can hold along the wave, in meters per second, as
     *            {@link Tuning#SURFER_SPEED}.
     * @return The report.
     * @throws IllegalArgumentException If there is no such unit, the height of the wave or the speed is not over zero,
     *             or a value not finite.
     */
    public BreakReport report(int unit, Swell wave, double level, Wind wind, double surferSpeed)
    {
        return BreakReport.of(profile(shoal(unit)), banks.get(unit), wave, level, wind, surferSpeed);
    }

    /**
     * Get the current at a point: the rips of the channels, and the drift alongshore of the swell and the wind.
     * 
     * @param x The point alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param time The time, in seconds, which gives the tide.
     * @param conditions The conditions at this time.
     * @return The current, none on the dry sand.
     * @throws IllegalArgumentException If the point is not finite, or the time not a time of the {@link Calendar}.
     */
    public Current current(double x, double y, double time, Conditions conditions)
    {
        final Profile profile = profile(x);
        final double level = Tide.level(time);
        Current current = Current.NONE;
        if (profile.depth(checkPlace(y)) + level > 0.0)
        {
            final Swell swell = conditions.primary();
            final double height = WaveMath.breakingHeight(swell.height(), swell.period());
            final double reach = Tuning.CURRENT_REACH * profile.distance();
            final double surf = Curve.smooth((y - profile.fromLand(-level)) / reach)
                                * (1.0 - Curve.smooth((y - profile.distance()) / reach));
            current = new Current(surf * Current.drift(swell.direction(), height)
                                  + WaveFace.of(conditions.wind()).drift(),
                                  surf * rip(x, height) * Current.ripStrength(time));
        }
        return current;
    }

    /**
     * Get the speed of the rip alongshore, at its strongest hours: the one of the closest channel.
     * 
     * @param x The point alongshore, in meters.
     * @param breakingHeight The breaking height of the surf, in meters.
     * @return The speed, in meters per second.
     */
    private double rip(double x, double breakingHeight)
    {
        final double place = wrap(x);
        final int near = (int) Math.floor(place / WIDTH);
        double rip = 0.0;
        for (int unit = near - 1; unit <= near + 1; unit++)
        {
            rip = Math.max(rip,
                           channel(place, unit, Tuning.BANK_CHANNEL_WIDTH)
                                * Current.rip(banks.get(index(unit)), breakingHeight));
        }
        return rip;
    }

    /**
     * Get the bed across the shore at a point: the banks of both sides mixed, with the shoals and the channels.
     * 
     * @param x The point alongshore, in meters.
     * @return The profile.
     * @throws IllegalArgumentException If the point is not finite.
     */
    public Profile profile(double x)
    {
        final double middle = wrap(x) / WIDTH - HALF;
        final int unit = (int) Math.floor(middle);
        final Bank before = banks.get(index(unit));
        final Bank after = banks.get(index(unit + 1));
        final double part = Curve.smooth(middle - unit);
        final double distance = Values.lerp(before.distance(), after.distance(), part);
        final double crest = Values.lerp(before.crest(), after.crest(), part);
        final double cut = Values.lerp(before.channel(), after.channel(), part);
        final double shape = Values.lerp(before.shape(), after.shape(), part);

        final double full = Curve.smooth((distance - Tuning.BANK_DISTANCE_MIN)
                                         / (Tuning.BANK_TROUGH_DISTANCE - Tuning.BANK_DISTANCE_MIN));
        final double lift = lift(x);
        final double curve = Tuning.SHORE_HORN * lift - Tuning.SHORE_BAY * pull(x);
        final double row = wrap(x) / getLength();
        final double away = Tuning.SHORE_WANDER_OUTER * offshore.at(row);
        final double place = distance + away;
        final double outer = Tuning.SHORE_OUTER * curve + away;
        final double top = crest * (1.0 - Tuning.BANK_SHOAL_LIFT * lift);
        // deeper in front of a bay, and filled behind a shoal
        final double open = Bank.bed(place - Tuning.SHORE_OUTER * curve);
        final double trough = Values.lerp(Values.lerp(crest, open, Tuning.BANK_TROUGH * full),
                                          top,
                                          Tuning.SHORE_TROUGH_FILL * lift);
        // half of the way from the trough to the crest stays, on any beach
        final double farthest = (place - trough / faceSlope - Tuning.SHORE_ROUND / 2.0) / 2.0;
        return new Profile(faceSlope,
                           trough,
                           place,
                           Math.min(Values.lerp(top, cut, channel(x)), Bank.bed(place - outer)),
                           Values.lerp(Tuning.BANK_SLOPE_STRAIGHT, Tuning.BANK_SLOPE_FORMED, shape),
                           Math.min(curve + Tuning.SHORE_WANDER * shoreline.at(row), farthest),
                           outer);
    }

    /**
     * Get how much of a formed shoal a point is on.
     * 
     * @param x The point alongshore, in meters.
     * @return The part, from 0 to 1: the shape in the middle of a shoal.
     */
    private double lift(double x)
    {
        final double place = wrap(x);
        final int near = (int) Math.floor(place / WIDTH);
        double left = 1.0;
        for (int unit = near - 1; unit <= near + 1; unit++)
        {
            left *= 1.0 - bump(place - middle(unit), Tuning.BANK_SHOAL_WIDTH) * banks.get(index(unit)).shape();
        }
        return 1.0 - left;
    }

    /**
     * Get how much the channels around a point cut the shoreline there.
     * 
     * @param x The point alongshore, in meters.
     * @return The part, from 0 to 1: the {@link Bank#pull()} of a channel in line with it.
     */
    private double pull(double x)
    {
        final double place = wrap(x);
        final int near = (int) Math.floor(place / WIDTH);
        double left = 1.0;
        for (int unit = near - 1; unit <= near + 1; unit++)
        {
            left *= 1.0 - channel(place, unit, Tuning.SHORE_BAY_WIDTH) * banks.get(index(unit)).pull();
        }
        return 1.0 - left;
    }

    /**
     * Get how much of a channel a point is in.
     * 
     * @param x The point alongshore, in meters.
     * @return The part, from 0 to 1 in the middle of a channel.
     */
    private double channel(double x)
    {
        final double place = wrap(x);
        final int near = (int) Math.floor(place / WIDTH);
        // two channels side by side join without any angle
        double left = 1.0;
        for (int unit = near - 1; unit <= near + 1; unit++)
        {
            left *= 1.0 - channel(place, unit, Tuning.BANK_CHANNEL_WIDTH);
        }
        return 1.0 - left;
    }

    /**
     * Get how close to the channel of a unit a point is.
     * 
     * @param place The point alongshore, in meters, in the row of units.
     * @param unit The number of the unit, which can be out of the row on both sides.
     * @param width The half width of the channel, or of its bay, as a part of a unit.
     * @return The part, from 0 to 1 in the middle of the channel.
     */
    private double channel(double place, int unit, double width)
    {
        final PeelSide side = banks.get(index(unit)).side();
        final double offset = place - middle(unit);
        final double away = Tuning.BANK_CHANNEL_PLACE * WIDTH;
        final double left = side == PeelSide.RIGHT ? 0.0 : bump(offset - away, width);
        final double right = side == PeelSide.LEFT ? 0.0 : bump(offset + away, width);
        return 1.0 - (1.0 - left) * (1.0 - right);
    }

    /**
     * Get the middle of the shoal of a unit.
     * 
     * @param unit The number of the unit, which can be out of the row on both sides.
     * @return The point alongshore, in meters.
     */
    private double middle(int unit)
    {
        return (unit + HALF) * WIDTH + banks.get(index(unit)).shoal();
    }

    /**
     * Get the index of the bank of a unit.
     * 
     * @param unit The number of the unit, which can be out of the row on both sides.
     * @return The index.
     */
    private int index(int unit)
    {
        return Math.floorMod(unit, banks.size());
    }

    /**
     * Bring a point in the row of units.
     * 
     * @param x The point alongshore, in meters.
     * @return The same point of the row, from 0 to its length, not included.
     * @throws IllegalArgumentException If the point is not finite.
     */
    private double wrap(double x)
    {
        return Values.wrap(Check.finite(x, "x"), getLength());
    }
}
