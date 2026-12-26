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
package com.b3dgs.swellwindow.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.sea.WaveMath.WindSide;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test the compass of a session: the beach faces west, at the top of the dial.
 */
final class HudCompassTest
{
    /** A wind that is felt, in knots. */
    private static final double FELT = 12.0;

    /**
     * Test the side of the ring a wind lights: the land for the wind that comes from it, the ocean for the other one,
     * both sides for a wind along the beach, and none without any wind to feel.
     */
    @Test
    void testRing()
    {
        assertSame(WindSide.OFFSHORE, HudCompass.of(new Wind(180.0, FELT), 0.0).side());
        assertSame(WindSide.OFFSHORE, HudCompass.of(new Wind(-130.0, FELT), 0.0).side());
        assertSame(WindSide.CROSS_SHORE, HudCompass.of(new Wind(90.0, FELT), 0.0).side());
        assertSame(WindSide.CROSS_SHORE, HudCompass.of(new Wind(-90.0, FELT), 0.0).side());
        assertSame(WindSide.ONSHORE, HudCompass.of(new Wind(0.0, FELT), 0.0).side());
        assertNull(HudCompass.of(new Wind(180.0, Tuning.WIND_LIGHT - 0.1), 0.0).side());
    }

    /**
     * Test the step of a mark: the direction it comes from, clockwise from the ocean at the top.
     * 
     * @param direction The direction, in degrees from the ocean, positive from the right.
     * @param step The step expected.
     */
    @ParameterizedTest
    @CsvSource(
    {
        "0, 0", "90, 16", "180, 32", "-180, 32", "-90, 48", "2.7, 0", "2.9, 1", "-2.7, 0", "-2.9, 63", "450, 16"
    })
    void testStep(double direction, int step)
    {
        final HudCompass compass = HudCompass.of(new Wind(direction, FELT), -direction);
        assertEquals(step, compass.wind());
        assertEquals(Math.floorMod(-step, HudCompass.STEPS), compass.waves());
    }

    /**
     * Test the place of the mark of the waves: outside the dial on the side they come from, always in the frame and
     * clear of the button that pauses.
     */
    @Test
    void testWaves()
    {
        final Wind wind = new Wind(0.0, FELT);
        final HudCompass straight = HudCompass.of(wind, 0.0);
        assertEquals(HudCompass.getMiddleX(), straight.getWavesX());
        assertTrue(straight.getWavesY() < ScreenPlaces.COMPASS.y());
        for (int swell = -(int) Tuning.SWELL_DIRECTION_MAX; swell <= Tuning.SWELL_DIRECTION_MAX; swell++)
        {
            final HudCompass compass = HudCompass.of(wind, swell);
            final int aside = compass.getWavesX() - HudCompass.getMiddleX();
            // on the side the swell comes from
            assertEquals(StrictMath.sin(StrictMath.toRadians(swell)), aside / 82.0, 0.15);
            assertTrue(compass.getWavesX() + 20 <= Tuning.VIEW_WIDTH);
            assertTrue(compass.getWavesX() - 20 >= ScreenPlaces.PAUSE.x() + ScreenPlaces.PAUSE.width());
            assertTrue(compass.getWavesY() - 20 >= 0);
            final double away = Math.hypot(aside, compass.getWavesY() - (double) HudCompass.getMiddleY());
            assertTrue(away > ScreenPlaces.COMPASS.width() / 2.0);
        }
    }

    /**
     * Test that every compass is drawn, with its four letters in each language, then nothing without it.
     */
    @Test
    void testDrawn()
    {
        for (final String language : Strings.LANGUAGES)
        {
            final ScreenArt art = new ScreenArt(Game.createResources(),
                                                new RecordingBackend(),
                                                new ScreenTexts(Strings.load(Game.createResources(), language),
                                                                new Settings()));
            final HudSeaPainter painter = new HudSeaPainter(art);
            for (int step = 0; step < HudCompass.STEPS; step++)
            {
                final double direction = 360.0 * step / HudCompass.STEPS;
                painter.compose(HudCompass.of(new Wind(direction, step), direction));
                assertEquals(4, painter.getTexts().stream().filter(letter -> letter.length() == 1).count(), language);
                assertEquals(List.of(), painter.getCut(), language);
            }
            if (Strings.REFERENCE.equals(language))
            {
                // from the top and clockwise
                assertEquals(List.of("W", "N", "E", "S"), painter.getTexts());
            }
            painter.compose((HudCompass) null);
            assertEquals(List.of(), painter.getTexts());
            art.close();
        }
    }

    /**
     * Test that the compass of a session is there from the first step, on the sand, with a keyboard and with fingers,
     * and that it is the one of the wind of the moment and of the swell.
     */
    @Test
    void testScene()
    {
        for (final boolean touch : new boolean[] {false, true})
        {
            try (PaddleRobot robot = new PaddleRobot(PaddleRobot.BIG_DAY,
                                                     PaddleRobot.BIG_SLOT,
                                                     Strings.REFERENCE,
                                                     () -> touch))
            {
                assertTrue(robot.getHud().getCompass().isEmpty());
                robot.step(0.0, false, false);
                assertFalse(robot.getScene().isInWater());
                final FirstScene scene = robot.getScene();
                final double swell = scene.getWaves().getConditions().primary().direction();
                assertEquals(HudCompass.of(scene.getLight().getWind(), swell), robot.getHud().getCompass().orElseThrow());
            }
        }
    }
}
