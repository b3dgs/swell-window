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
package com.b3dgs.swellwindow.air;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.OutputFilter;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordedStage;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.light.LightFilter;
import com.b3dgs.swellwindow.light.LightTone;
import com.b3dgs.swellwindow.light.LightTuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.LightEffects;
import com.b3dgs.swellwindow.scene.SceneFrame;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.weather.Sky;
import com.b3dgs.swellwindow.weather.SkyKind;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;
import com.b3dgs.swellwindow.wind.WindBreeze;

/**
 * Test {@link AirScene}, {@link AirRain}, {@link AirSand}, {@link AirVeil} and {@link AirSheets} in the
 * {@link FirstScene}, on days that have each sky.
 */
final class AirSceneTest
{
    /** Width of the image of the rain and of the veil, in pixels. */
    private static final int RAIN = 288;
    /** Width of the image of the sand, in pixels. */
    private static final int SAND = 1152;
    /** Height of the image of the player, that is as wide as the one of the sand, in pixels. */
    private static final int PLAYER_HEIGHT = 432;
    /** First row of the marks of the drops in the image of the rain. */
    private static final int MARKS = 96;
    /** First row of the shoreline on a level sea, in pixels. */
    private static final int SHORE = Tuning.VIEW_HEIGHT - (int) Tuning.VIEW_LAND * Tuning.VIEW_SCALE;

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** What it does to the world. */
    private final LightEffects effects = LightEffects.of(backend);

    /**
     * Create a scene at the start of a slot.
     * 
     * @param day The day.
     * @param slot The slot.
     * @return The scene.
     */
    private FirstScene create(int day, Slot slot)
    {
        final FirstScene scene = new FirstScene(Tuning.VIEW_WIDTH,
                                                Tuning.VIEW_HEIGHT,
                                                Game.createResources(),
                                                backend,
                                                Controls.create(Game.createResources()),
                                                day,
                                                slot);
        scene.getLight().setEffects(effects);
        return scene;
    }

    /**
     * Find a slot of the first year with a sky.
     * 
     * @param kind The sky.
     * @param slot The slot.
     * @return The day.
     */
    private static int find(SkyKind kind, Slot slot)
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        int day = 0;
        while (weather.sky(day, slot).kind() != kind)
        {
            day++;
        }
        assertTrue(day < Calendar.DAYS_PER_YEAR);
        return day;
    }

    /**
     * Draw a scene.
     * 
     * @param scene The scene.
     * @return What the renderer does to the world, in order.
     */
    private List<OutputFilter> draw(FirstScene scene)
    {
        SceneFrame.present(backend, scene);
        final List<RecordedStage> stages = backend.getStages(backend.getFrameCount() - 1);
        assertTrue(stages.stream().allMatch(stage -> stage.layer() == LightEffects.WORLD));
        return stages.stream().map(RecordedStage::filter).toList();
    }

    /**
     * Get what is drawn from an image in the last frame.
     * 
     * @param width The width of the image, in pixels.
     * @return The pieces.
     */
    private List<RecordedCommand> getPieces(int width)
    {
        return backend.getLastFrame()
                      .stream()
                      .filter(piece -> backend.getTextureWidth(piece.getTexture()) == width)
                      .filter(piece -> backend.getTextureHeight(piece.getTexture()) != PLAYER_HEIGHT)
                      .toList();
    }

    /**
     * Get a value given to the renderer.
     * 
     * @param name The name.
     * @return The value.
     */
    private double get(String name)
    {
        return backend.getParameter(AirFilter.FILTER, name);
    }

    /**
     * Test that a clear sky draws nothing and does nothing to the colors, that of the menu among them.
     */
    @Test
    void testClear()
    {
        assertEquals(Sky.CLEAR, new Weather(Tuning.VIEW_SEED).sky(Tuning.VIEW_DAY, Tuning.VIEW_SLOT));
        try (FirstScene scene = create(Tuning.VIEW_DAY, Tuning.VIEW_SLOT))
        {
            assertFalse(draw(scene).contains(AirFilter.FILTER));
            assertTrue(getPieces(RAIN).isEmpty());
            assertTrue(getPieces(SAND).isEmpty());
        }
    }

    /**
     * Test that the fog is over the sea only, after the light, from the first frame on, and that the banks go with the
     * wind.
     */
    @Test
    void testFog()
    {
        try (FirstScene scene = create(find(SkyKind.FOG, Slot.DAWN), Slot.DAWN))
        {
            final List<OutputFilter> stages = draw(scene);
            assertEquals(AirFilter.FILTER, stages.get(stages.size() - 1));
            assertTrue(stages.contains(LightFilter.FILTER));
            assertTrue(get(AirVeil.SEA_BANK) > 0.0);
            assertEquals(0.0, get(AirVeil.LAND_BASE) + get(AirVeil.LAND_BANK) + get(AirVeil.DIM));
            assertTrue(getPieces(RAIN).isEmpty());
            final double x = get(AirVeil.ORIGIN_X);
            final double y = get(AirVeil.ORIGIN_Y);
            for (int step = 0; step < Game.RATE; step++)
            {
                scene.update(1.0 / Game.RATE);
            }
            draw(scene);
            // the banks are the same again after some of them, so a place goes back to the start
            final double along = Math.IEEEremainder(get(AirVeil.ORIGIN_X) - x,
                                                    (double) AirTuning.BANK_WIDTH * AirTuning.BANKS);
            final double across = Math.IEEEremainder(get(AirVeil.ORIGIN_Y) - y,
                                                     (double) AirTuning.BANK_HEIGHT * AirTuning.BANKS);
            final double way = Math.hypot(along, across);
            final double wind = scene.getLight().getBreeze().getSpeed();
            assertEquals(wind * LightTuning.WIND_DRIFT * Tuning.VIEW_SCALE * AirTuning.BANK_PACE, way, 0.3);
        }
    }

    /**
     * Test the rain of the scene: drops all over the view, that fall to rings on the water and flecks on the sand, and
     * a darker picture.
     */
    @Test
    void testRain()
    {
        try (FirstScene scene = create(find(SkyKind.RAIN_STEADY, Slot.AFTERNOON), Slot.AFTERNOON))
        {
            assertTrue(draw(scene).contains(AirFilter.FILTER));
            assertEquals(scene.getLight().getAir().getShown().rain(), get(AirVeil.DIM), 1.0e-6);
            final List<RecordedCommand> pieces = getPieces(RAIN);
            assertTrue(pieces.size() > 200 && pieces.size() < 700, "pieces " + pieces.size());
            assertTrue(pieces.stream().anyMatch(piece -> piece.getSourceY() < MARKS));
            assertTrue(pieces.stream().anyMatch(piece -> piece.getSourceY() >= MARKS));
            for (int band = 0; band < Tuning.VIEW_HEIGHT; band += Tuning.VIEW_HEIGHT / 6)
            {
                final int top = band;
                assertTrue(pieces.stream()
                                 .filter(piece -> piece.getY() >= top && piece.getY() < top + Tuning.VIEW_HEIGHT / 6)
                                 .count() > 20,
                           "band " + band);
            }
            assertTrue(getPieces(SAND).isEmpty());
        }
    }

    /**
     * Test how much rain there is, how it leans and how fast it falls with the wind.
     */
    @Test
    void testDrops()
    {
        assertEquals(0.0, AirRain.getShare(0.0));
        assertEquals(AirTuning.DROP_MOST, AirRain.getShare(1.0), 1.0e-9);
        double last = 0.0;
        for (double rain = 0.05; rain <= 1.0; rain += 0.05)
        {
            assertTrue(AirRain.getShare(rain) > last, "rain " + rain);
            last = AirRain.getShare(rain);
        }
        assertTrue(AirRain.getShare(0.9) > 2.0 * AirRain.getShare(0.4));
        final int straight = AirSheets.DROP_LEANS / 2;
        assertEquals(straight, AirRain.getLean(new WindBreeze(new Wind(0.0, 0.0))));
        assertEquals(straight, AirRain.getLean(new WindBreeze(new Wind(0.0, 30.0))));
        // from the positive side, so to the left of the picture
        assertTrue(AirRain.getLean(new WindBreeze(new Wind(90.0, 10.0))) < straight);
        assertEquals(0, AirRain.getLean(new WindBreeze(new Wind(90.0, 45.0))));
        assertEquals(AirSheets.DROP_LEANS - 1, AirRain.getLean(new WindBreeze(new Wind(-90.0, 45.0))));
        final double calm = AirRain.getWay(new WindBreeze(new Wind(0.0, 0.0)));
        assertEquals(AirTuning.DROP_WAY, calm);
        assertTrue(AirRain.getWay(new WindBreeze(new Wind(0.0, 25.0))) > calm);
        assertTrue(AirRain.getWay(new WindBreeze(new Wind(90.0, 25.0))) > calm);
        assertTrue(AirRain.getWay(new WindBreeze(new Wind(180.0, 25.0))) < calm);
        assertTrue(AirRain.getWay(new WindBreeze(new Wind(180.0, 45.0))) > 0.0);
    }

    /**
     * Test the sand that flies: with a fresh wind only, never under the rain, and on the dry beach only.
     */
    @Test
    void testSand()
    {
        assertEquals(0.0, AirSand.getForce(Tuning.WIND_MODERATE, 0.0));
        assertTrue(AirSand.getForce(Tuning.WIND_STRONG, 0.0) > 0.0);
        assertEquals(1.0, AirSand.getForce(40.0, 0.0));
        assertEquals(0.0, AirSand.getForce(40.0, AirTuning.SKY_LEAST));
        // a wind of 32 knots across the beach
        try (FirstScene scene = create(0, Slot.MORNING))
        {
            draw(scene);
            final List<RecordedCommand> wisps = getPieces(SAND);
            assertTrue(wisps.size() > 10 && wisps.size() < 200, "wisps " + wisps.size());
            final double edge = scene.getBeach().waterline(scene.getViewX(), scene.getTide());
            for (final RecordedCommand wisp : wisps)
            {
                final double middle = wisp.getY() + wisp.getSourceHeight() / 2.0;
                assertTrue(middle > SHORE - edge * Tuning.VIEW_SCALE, "wisp at " + middle);
                assertTrue(middle < Tuning.VIEW_HEIGHT, "wisp at " + middle);
            }
        }
    }

    /**
     * Test that a sky follows the one of the next slot without a jump.
     */
    @Test
    void testEase()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final int day = find(SkyKind.RAIN_LIGHT, Slot.EVENING);
        try (FirstScene scene = create(day, Slot.AFTERNOON))
        {
            final AirScene air = scene.getLight().getAir();
            assertEquals(weather.sky(day, Slot.AFTERNOON), air.getShown());
            Sky last = air.getShown();
            while (scene.getSlot() == Slot.AFTERNOON)
            {
                scene.update(1.0 / Game.RATE);
            }
            for (int step = 0; step < (AirTuning.AIR_SECONDS + 1.0) * Game.RATE; step++)
            {
                scene.update(1.0 / Game.RATE);
                assertEquals(last.rain(), air.getShown().rain(), 0.01);
                assertEquals(last.seaHaze(), air.getShown().seaHaze(), 0.01);
                last = air.getShown();
            }
            assertEquals(weather.sky(day, Slot.EVENING), air.getShown());
        }
    }

    /**
     * Test the veil behind the wave of a ride seen from the front: over the sky and the sea, whole at the horizon, and
     * nothing in a clear air.
     */
    @Test
    void testFront()
    {
        assertEquals(0.0, AirScene.getFar(Sky.CLEAR));
        assertTrue(AirScene.getFar(new Sky(1.0, 0.0, 0.0, 0.0)) > AirScene.getFar(new Sky(0.0, 1.0, 0.0, 0.0)));
        assertEquals(1.0, AirScene.getFar(new Sky(1.0, 1.0, 1.0, 1.0)));
        try (FirstScene scene = create(find(SkyKind.FOG, Slot.MORNING), Slot.MORNING))
        {
            final AirScene air = scene.getLight().getAir();
            final CommandBuffer frame = new CommandBuffer(FrontTuning.WIDTH, FrontTuning.HEIGHT, 64);
            air.renderFar(frame, FrontTuning.HORIZON);
            backend.present(frame);
            final List<RecordedCommand> rows = backend.getLastFrame();
            final RecordedCommand top = rows.get(0);
            final RecordedCommand bottom = rows.get(rows.size() - 1);
            assertEquals(0.0F, top.getY());
            assertEquals(AirScene.getFar(air.getShown()), bottom.getAlpha(), 1.0e-3);
            assertTrue(top.getAlpha() < bottom.getAlpha());
            assertTrue(bottom.getY() < FrontTuning.TROUGH);
            final AirVeil veil = air.lookFront(LightTone.NEUTRAL);
            assertSame(veil, air.lookFront(LightTone.NEUTRAL));
            assertTrue(veil.get(AirVeil.SEA_BASE) > 0.0);
            assertEquals(0.0, veil.get(AirVeil.SEA_BANK));
        }
        try (FirstScene scene = create(find(SkyKind.RAIN_STEADY, Slot.MORNING), Slot.MORNING))
        {
            final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 64);
            scene.getLight().getAir().renderFront(frame);
            backend.present(frame);
            final List<RecordedCommand> drops = getPieces(RAIN);
            assertTrue(drops.size() > 50, "drops " + drops.size());
            assertTrue(drops.stream().allMatch(drop -> drop.getSourceY() < MARKS));
        }
    }
}
