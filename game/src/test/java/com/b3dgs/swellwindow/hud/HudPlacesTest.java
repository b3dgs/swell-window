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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenPlaces;

/**
 * Test that the parts of the interface have their own places, on a computer and on a phone.
 */
final class HudPlacesTest
{
    /** Longest time to surf, in seconds. */
    private static final double LONGEST = 400.0;
    /** Time to go out to the open sea after the way is told, in seconds. */
    private static final int WAY_SECONDS = 40;
    /** How far from the line of the place to wait the surfer goes, in meters. */
    private static final double SIDE = 4.0;
    /** Size of a surfer on the screen, in pixels. */
    private static final int SURFER = 28;

    /**
     * Get the places of what is always there.
     * 
     * @param touch <code>true</code> for a phone.
     * @return The places, in the water.
     */
    private static List<ScreenArea> getAlways(boolean touch)
    {
        final List<ScreenArea> places = new ArrayList<>(List.of(HudClock.PANEL,
                                                                ScreenPlaces.COMPASS,
                                                                TouchButtons.PAUSE,
                                                                ScreenPlaces.RINGS_AREA));
        if (touch)
        {
            places.add(TouchButton.ACT.getArea());
            places.add(TouchButton.PADDLE.getArea());
        }
        else
        {
            places.add(ScreenPlaces.CONDITIONS);
        }
        return places;
    }

    /**
     * Test that what is always there is in the frame, each part clear of the others.
     */
    @Test
    void testAlways()
    {
        for (final boolean touch : new boolean[] {false, true})
        {
            final List<ScreenArea> places = getAlways(touch);
            for (int rank = 0; rank < places.size(); rank++)
            {
                final ScreenArea place = places.get(rank);
                assertTrue(place.x() >= 0 && place.x() + place.width() <= Tuning.VIEW_WIDTH);
                assertTrue(place.y() >= 0 && place.y() + place.height() <= Tuning.VIEW_HEIGHT);
                assertTrue(places.subList(rank + 1, places.size()).stream().noneMatch(place::overlaps), "part " + rank);
            }
        }
    }

    /**
     * Test that nothing that comes and goes covers what is always there, from the sand to the end of a ride: the timed
     * action, the ways and the words, the peaks, the hints and the summary of the ride.
     * 
     * @param touch <code>true</code> for a phone.
     * @param view The view of a ride.
     */
    @ParameterizedTest
    @CsvSource(
    {
        "false, ABOVE", "false, FRONT", "true, ABOVE", "true, FRONT"
    })
    void testSurf(boolean touch, FrontOption view)
    {
        final Set<String> seen = new TreeSet<>();
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> touch);
             SurfRobot surf = new SurfRobot(robot))
        {
            final Settings settings = new Settings();
            settings.setRideView(view);
            robot.getScene().getPlayer().follow(settings);
            final List<ScreenArea> always = getAlways(touch);
            boolean over = false;
            while (!over)
            {
                surf.play();
                assertPlaces(robot.getHud(), always, seen);
                over = !robot.getSurfer().getRides().getRecords().isEmpty() && seen.contains("summary");
                assertTrue(robot.getScene().getTime() < LONGEST, seen.toString());
            }
        }
        assertEquals(Set.of("cue", "gauge", "note", "summary"), seen);
    }

    /**
     * Test that the way to the lineup never covers a surfer that goes straight through it, out to the open sea and back,
     * on a computer and on a phone.
     * 
     * @param touch <code>true</code> for a phone.
     */
    @ParameterizedTest
    @ValueSource(booleans =
    {
        false, true
    })
    void testWay(boolean touch)
    {
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> touch))
        {
            int told = 0;
            double out = 1.0;
            while (robot.getScene().getTime() < LONGEST)
            {
                final double side = robot.getScene().getPlayer().getSpot().getX() - robot.getSurfer().getX();
                robot.step(Math.abs(side) > SIDE ? Math.signum(side) / 2.0 : 0.0, out, false, false);
                final BeachView view = robot.getScene().getView();
                final ScreenArea surfer =
                        new ScreenArea((int) Math.round(view.toScreenX(robot.getSurfer().getX())) - SURFER / 2,
                                       (int) Math.round(view.toScreenY(robot.getSurfer().getY())) - SURFER / 2,
                                       SURFER,
                                       SURFER);
                final Optional<ScreenArea> way =
                        robot.getHud().getCue().filter(cue -> cue.kind() == HudCue.Kind.WAY).map(HudCue::panel);
                way.ifPresent(panel -> assertFalse(panel.overlaps(surfer), () -> panel + " on " + surfer));
                told += way.isPresent() ? 1 : 0;
                out = told > Game.RATE * WAY_SECONDS ? -1.0 : 1.0;
            }
            assertTrue(told > Game.RATE * WAY_SECONDS, "told " + told);
        }
    }

    /**
     * Assert the places of the parts shown.
     * 
     * @param hud The interface.
     * @param always The places of what is always there.
     * @param seen The parts seen, filled.
     */
    private static void assertPlaces(Hud hud, List<ScreenArea> always, Set<String> seen)
    {
        hud.getGauge().ifPresent(gauge -> assertClear("gauge", gauge.panel(), always, seen));
        hud.getCue()
           .filter(cue -> cue.kind() != HudCue.Kind.HERE)
           .ifPresent(cue -> assertClear("cue", cue.panel(), always, seen));
        hud.getPeaks().forEach(peak -> assertClear("cue", peak.panel(), always, seen));
        hud.getCorner().ifPresent(corner ->
        {
            if (corner.summary() != null)
            {
                assertClear("summary", HudCornerPainter.getHintPanel(corner.summary().bottom()), always, seen);
            }
            else if (corner.note() != null)
            {
                assertClear("note", HudCornerPainter.getHintPanel(corner.note().bottom()), always, seen);
            }
        });
    }

    /**
     * Assert that a part covers nothing of what is always there.
     * 
     * @param name The name of the part.
     * @param panel Its place.
     * @param always The places of what is always there.
     * @param seen The parts seen, filled.
     */
    private static void assertClear(String name, ScreenArea panel, List<ScreenArea> always, Set<String> seen)
    {
        seen.add(name);
        for (final ScreenArea place : always)
        {
            assertFalse(panel.overlaps(place), () -> name + " " + panel + " on " + place);
        }
    }

    /**
     * Test that a finger on the gauges leads the player as anywhere on the sea: they take no touch.
     */
    @Test
    void testFinger()
    {
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> true))
        {
            final ScreenArea rings = ScreenPlaces.RINGS_AREA;
            final TouchScreen screen = new TouchScreen(robot.getInput());
            screen.touch(0, rings.x() + rings.width() / 2.0, rings.y() + rings.height() / 2.0);
            robot.advance();
            assertEquals(0, robot.getScene().getButtons().getLeader());
        }
    }
}
