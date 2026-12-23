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
package com.b3dgs.swellwindow.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;

/**
 * Test {@link Sky}, {@link SkyRule} and {@link Weather#sky(int, Slot)}.
 */
final class SkyTest
{
    /** Years of the shares. */
    private static final int YEARS = 4;
    /** A warm sea. */
    private static final double WATER = 15.0;

    /**
     * A slot with its sky.
     * 
     * @param day The day.
     * @param slot The slot.
     * @param conditions The conditions.
     * @param sky The sky.
     */
    private record Seen(int day, Slot slot, Conditions conditions, Sky sky)
    {
        // Values only
    }

    /**
     * Get the skies of some years.
     * 
     * @param seed The seed.
     * @param years The number of years.
     * @return The slots, in order.
     */
    private static List<Seen> look(long seed, int years)
    {
        final Weather weather = new Weather(seed);
        final List<Seen> seen = new ArrayList<>();
        for (int day = 0; day < years * Calendar.DAYS_PER_YEAR; day++)
        {
            for (final Slot slot : Slot.values())
            {
                seen.add(new Seen(day, slot, weather.at(day, slot), weather.sky(day, slot)));
            }
        }
        return seen;
    }

    /**
     * Get the share of the slots of a season that have a part of a sky.
     * 
     * @param seen The slots.
     * @param season The season, <code>null</code> for the whole year.
     * @param part The part of the sky.
     * @return The share, from 0 to 1.
     */
    private static double share(List<Seen> seen, Season season, ToDoubleFunction<Sky> part)
    {
        int all = 0;
        int with = 0;
        for (final Seen slot : seen)
        {
            if (season == null || Calendar.season(slot.day()) == season)
            {
                all++;
                with += part.applyAsDouble(slot.sky()) > 0.0 ? 1 : 0;
            }
        }
        return with / (double) all;
    }

    /**
     * Create conditions with a swell of a meter.
     * 
     * @param wind The wind.
     * @param air The air.
     * @return The conditions.
     */
    private static Conditions create(Wind wind, double air)
    {
        return create(wind, air, 1.0);
    }

    /**
     * Create conditions.
     * 
     * @param wind The wind.
     * @param air The air.
     * @param height The height of the swell.
     * @return The conditions.
     */
    private static Conditions create(Wind wind, double air, double height)
    {
        return new Conditions(new Swell(height, 12.0, 0.0), List.of(), new Swell(0.0, 4.0, 0.0), wind, air, WATER);
    }

    /**
     * Assert that a share is within its bounds.
     * 
     * @param least The least share.
     * @param most The largest share.
     * @param share The share.
     */
    private static void assertShare(double least, double most, double share)
    {
        assertTrue(share >= least && share <= most, share + " is not from " + least + " to " + most);
    }

    /**
     * Test that the same seed gives the same skies, whatever is asked before, and that another seed gives others.
     */
    @Test
    void testSame()
    {
        final List<Seen> seen = look(Tuning.CAREER_SEED, 1);
        assertEquals(seen, look(Tuning.CAREER_SEED, 1));
        final Seen last = seen.get(seen.size() - 1);
        assertEquals(last.sky(), new Weather(Tuning.CAREER_SEED).sky(last.day(), last.slot()));
        assertNotEquals(seen.stream().map(Seen::sky).toList(),
                        look(Tuning.CAREER_SEED + 1L, 1).stream().map(Seen::sky).toList());
    }

    /**
     * Test the shares of the skies by season, over some years of a few seeds, the one of a new game among them.
     * 
     * @param seed The seed.
     */
    @ParameterizedTest
    @ValueSource(longs =
    {
        Tuning.CAREER_SEED, 1L, 2L, 77L
    })
    void testShares(long seed)
    {
        final List<Seen> seen = look(seed, YEARS);
        assertShare(0.10, 0.20, share(seen, null, Sky::rain));
        assertShare(0.03, 0.10, share(seen, null, Sky::fog));
        assertShare(0.10, 0.22, share(seen, null, Sky::seaHaze));
        assertShare(0.05, 0.16, share(seen, null, Sky::landHaze));
        final double clear = seen.stream().filter(slot -> slot.sky().equals(Sky.CLEAR)).count() / (double) seen.size();
        assertShare(0.45, 0.70, clear);
        assertTrue(share(seen, Season.WINTER, Sky::rain) > 2.0 * share(seen, Season.SUMMER, Sky::rain));
        assertShare(0.0, 0.10, share(seen, Season.SUMMER, Sky::rain));
        assertShare(0.0, 0.02, share(seen, Season.WINTER, Sky::fog));
        assertShare(0.05, 0.20, share(seen, Season.SPRING, Sky::fog));
        assertEquals(0.0, share(seen, Season.WINTER, Sky::landHaze));
        assertShare(0.08, 0.30, share(seen, Season.SUMMER, Sky::landHaze));
        assertTrue(share(seen, Season.WINTER, Sky::seaHaze) > share(seen, Season.SUMMER, Sky::seaHaze));
    }

    /**
     * Test that each sky of the years is bound to the conditions of its slot.
     */
    @Test
    void testBound()
    {
        for (final Seen slot : look(Tuning.CAREER_SEED, YEARS))
        {
            final Sky sky = slot.sky();
            final Conditions conditions = slot.conditions();
            final String name = slot.toString();
            if (sky.fog() > 0.0)
            {
                assertTrue(slot.slot() == Slot.DAWN || slot.slot() == Slot.MORNING, name);
                assertTrue(conditions.air() > conditions.water(), name);
                assertTrue(conditions.wind().speed() < AirTuning.FOG_WIND_MOST, name);
                assertEquals(0.0, sky.seaHaze() + sky.landHaze() + sky.rain(), name);
            }
            if (sky.landHaze() > 0.0)
            {
                assertTrue(conditions.air() > AirTuning.LAND_AIR_LEAST, name);
                assertTrue(conditions.wind().onshore() < AirTuning.LAND_ONSHORE_MOST, name);
            }
            if (sky.rain() > 0.0)
            {
                assertEquals(0.0, sky.seaHaze() + sky.landHaze(), name);
            }
        }
    }

    /**
     * Test that the rain lasts a few slots, and that both hazes meet.
     */
    @Test
    void testSpells()
    {
        final List<Seen> seen = look(Tuning.CAREER_SEED, YEARS);
        int spells = 0;
        int wet = 0;
        boolean before = false;
        for (final Seen slot : seen)
        {
            final boolean rain = slot.sky().rain() > 0.0;
            wet += rain ? 1 : 0;
            spells += rain && !before ? 1 : 0;
            before = rain;
        }
        final double mean = wet / (double) spells;
        assertTrue(mean > 2.0 && mean < 8.0, "mean of " + mean + " slots");
        assertTrue(seen.stream().anyMatch(slot -> slot.sky().kind() == SkyKind.HAZE_BOTH));
    }

    /**
     * Test the rain: with a wind from the ocean only, more in winter and in a stronger low.
     */
    @Test
    void testRain()
    {
        final double winter = Weather.middle(15, Slot.MORNING);
        final double summer = Weather.middle(195, Slot.MORNING);
        final Wind low = new Wind(-10.0, 20.0);
        assertTrue(SkyRule.getRain(low, winter, 0.1) > 0.0);
        assertTrue(SkyRule.getRain(low, winter, 0.1) > SkyRule.getRain(low, summer, 0.1));
        assertTrue(SkyRule.getRain(low, winter, 0.1) > SkyRule.getRain(new Wind(-10.0, 13.0), winter, 0.1));
        assertEquals(0.0, SkyRule.getRain(low, winter, 0.9));
        assertEquals(0.0, SkyRule.getRain(new Wind(-10.0, Tuning.WIND_LIGHT), winter, 0.0));
        assertEquals(0.0, SkyRule.getRain(new Wind(170.0, 20.0), winter, 0.0));
        assertEquals(1.0, SkyRule.getRain(new Wind(0.0, 40.0), winter, 0.0));
    }

    /**
     * Test the fog: gone when the wind rises, when the air is colder than the sea or dry, and from the afternoon on.
     */
    @Test
    void testFog()
    {
        final Wind calm = new Wind(180.0, 2.0);
        final Conditions warm = create(calm, WATER + 4.0);
        assertEquals(1.0, SkyRule.getFog(warm, Slot.MORNING, 1.0));
        assertTrue(SkyRule.getFog(warm, Slot.DAWN, 0.7) < 1.0);
        assertEquals(0.0, SkyRule.getFog(warm, Slot.AFTERNOON, 1.0));
        assertEquals(0.0, SkyRule.getFog(warm, Slot.EVENING, 1.0));
        assertEquals(0.0, SkyRule.getFog(warm, Slot.MORNING, AirTuning.FOG_DAMP));
        assertEquals(0.0, SkyRule.getFog(create(calm, WATER), Slot.MORNING, 1.0));
        assertEquals(0.0, SkyRule.getFog(create(new Wind(0.0, 12.0), WATER + 4.0), Slot.MORNING, 1.0));
        final double breeze = SkyRule.getFog(create(new Wind(0.0, 6.5), WATER + 4.0), Slot.MORNING, 1.0);
        assertTrue(breeze > 0.0 && breeze < 1.0, "fog " + breeze);
    }

    /**
     * Test the hazes: salt with a fresh wind from the ocean or with a big swell, warm air on a warm calm afternoon.
     */
    @Test
    void testHazes()
    {
        assertEquals(0.0, SkyRule.getSeaHaze(create(new Wind(0.0, 10.0), 18.0)));
        assertEquals(0.0, SkyRule.getSeaHaze(create(new Wind(180.0, 30.0), 18.0)));
        assertEquals(1.0, SkyRule.getSeaHaze(create(new Wind(0.0, 30.0), 18.0)));
        assertTrue(SkyRule.getSeaHaze(create(new Wind(180.0, 5.0), 18.0, 3.5)) > AirTuning.SKY_LEAST);
        final Wind land = new Wind(180.0, 5.0);
        assertTrue(SkyRule.getLandHaze(create(land, 22.0), Slot.AFTERNOON) > AirTuning.SKY_LEAST);
        assertEquals(1.0, SkyRule.getLandHaze(create(land, 30.0), Slot.EVENING));
        assertEquals(0.0, SkyRule.getLandHaze(create(land, 22.0), Slot.MORNING));
        assertEquals(0.0, SkyRule.getLandHaze(create(land, 15.0), Slot.AFTERNOON));
        assertEquals(0.0, SkyRule.getLandHaze(create(new Wind(0.0, 8.0), 22.0), Slot.AFTERNOON));
        assertEquals(0.0, SkyRule.getLandHaze(create(new Wind(180.0, 14.0), 22.0), Slot.AFTERNOON));
    }

    /**
     * Test the names of the skies and the way from one to another.
     */
    @Test
    void testKinds()
    {
        assertEquals(SkyKind.CLEAR, Sky.CLEAR.kind());
        assertEquals(SkyKind.FOG, new Sky(0.4, 0.0, 0.0, 0.0).kind());
        assertEquals(SkyKind.HAZE_SEA, new Sky(0.0, 0.4, 0.0, 0.0).kind());
        assertEquals(SkyKind.HAZE_LAND, new Sky(0.0, 0.0, 0.4, 0.0).kind());
        assertEquals(SkyKind.HAZE_BOTH, new Sky(0.0, 0.4, 0.4, 0.0).kind());
        assertEquals(SkyKind.RAIN_LIGHT, new Sky(0.0, 0.0, 0.0, 0.4).kind());
        final Sky rain = new Sky(0.2, 0.0, 0.0, 0.8);
        assertEquals(SkyKind.RAIN_STEADY, rain.kind());
        assertEquals(new Sky(0.1, 0.0, 0.0, 0.4), Sky.CLEAR.mix(rain, 0.5));
        assertThrows(IllegalArgumentException.class, () -> new Sky(1.1, 0.0, 0.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Sky(0.0, 0.0, 0.0, -0.1));
    }
}
