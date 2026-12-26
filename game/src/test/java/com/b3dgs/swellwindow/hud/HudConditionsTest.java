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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenPlaces;

/**
 * Test the panel of the conditions of a session.
 */
final class HudConditionsTest
{
    /**
     * Create a painter.
     * 
     * @param language The language.
     * @param units The units.
     * @return The painter, of a renderer that needs no closing.
     */
    private static HudSeaPainter create(String language, Units units)
    {
        final Settings settings = new Settings();
        settings.setUnits(units);
        return new HudSeaPainter(new ScreenArt(Game.createResources(),
                                               new RecordingBackend(),
                                               new ScreenTexts(Strings.load(Game.createResources(), language), settings)));
    }

    /**
     * Test the numbers, in the units the player chose: the wind, the tide, the height of the waves and their period.
     */
    @Test
    void testUnits()
    {
        final HudConditions conditions = new HudConditions(10.0, 1.5, 304, true, 11.0);
        final HudSeaPainter plain = create(Strings.REFERENCE, Units.DEFAULT);
        assertNull(plain.getPlace());
        plain.compose(conditions);
        assertEquals(List.of("10 kn", "3.0 m", "1.5 m", "11 s"), plain.getTexts());

        final HudSeaPainter other = create(Strings.REFERENCE,
                                           new Units(WindUnit.KILOMETERS, HeightUnit.FEET, TemperatureUnit.CELSIUS));
        other.compose(conditions);
        assertEquals(List.of("19 km/h", "10 ft", "5 ft", "11 s"), other.getTexts());
        other.compose((HudConditions) null);
        assertEquals(List.of(), other.getTexts());
        assertNull(other.getPlace());
    }

    /**
     * Test that the largest values fit in every language and in every unit, the right of the panel always at the same
     * place, in the place the rest of the interface keeps clear.
     */
    @Test
    void testPlace()
    {
        final ScreenArea most = ScreenPlaces.CONDITIONS;
        for (final String language : Strings.LANGUAGES)
        {
            for (final WindUnit wind : WindUnit.values())
            {
                for (final HudConditions conditions : List.of(new HudConditions(0.0, 0.2, 0, false, 4.0),
                                                              new HudConditions(50.0,
                                                                                Tuning.SWELL_HEIGHT_MAX,
                                                                                610,
                                                                                true,
                                                                                Tuning.SWELL_PERIOD_MAX)))
                {
                    final HudSeaPainter painter = create(language,
                                                         new Units(wind, HeightUnit.METERS, TemperatureUnit.CELSIUS));
                    painter.compose(conditions);
                    assertEquals(List.of(), painter.getCut(), language);
                    final ScreenArea place = painter.getPlace();
                    assertTrue(place.x() >= most.x(), language + " " + painter.getTexts());
                    assertEquals(most.x() + most.width(), place.x() + place.width());
                }
            }
        }
    }

    /**
     * Test that the conditions of a session are those of its scene, on the sand as in the water, and that a touch screen
     * leaves their place to its buttons.
     */
    @Test
    void testScene()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            robot.step(0.0, false, false);
            final FirstScene scene = robot.getScene();
            final HudConditions conditions = robot.getHud().getConditions().orElseThrow();
            assertEquals(scene.getLight().getWind().speed(), conditions.wind());
            assertEquals(scene.getWaves().getConditions().primary().height(), conditions.height());
            assertEquals(scene.getWaves().getConditions().primary().period(), conditions.period());
            assertEquals(Tide.height(scene.getTide()), conditions.getTide(), 0.006);
            assertEquals(Boolean.valueOf(Tide.isRising(scene.getWaves().getTideDate())),
                         Boolean.valueOf(conditions.rising()));
        }
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> true))
        {
            robot.step(0.0, false, false);
            assertTrue(robot.getHud().getConditions().isEmpty());
            assertNull(robot.getHud().getPainter().getSea().getPlace());
        }
    }
}
