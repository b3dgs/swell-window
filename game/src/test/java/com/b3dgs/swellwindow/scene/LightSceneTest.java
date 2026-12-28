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
package com.b3dgs.swellwindow.scene;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.render.OutputFilter;
import com.b3dgs.lionengine.render.StageKind;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordedStage;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.air.AirFilter;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.light.LightFilter;
import com.b3dgs.swellwindow.light.LightTone;
import com.b3dgs.swellwindow.light.LightTuning;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.weather.Wind;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindFilter;

/**
 * Test {@link LightScene} and {@link LightEffects} in the {@link FirstScene}, on a renderer that draws with shaders and
 * without any effect.
 */
final class LightSceneTest
{
    /** Day with a calm morning and light winds. */
    private static final int CALM_DAY = 140;
    /** Day with a strong wind from the ocean in the morning. */
    private static final int ONSHORE_DAY = 5;
    /** Day with a moderate wind from the land in the morning. */
    private static final int OFFSHORE_DAY = 19;
    /** Image of the streaks. */
    private static final String STREAKS = "sprites/wind-streaks.png";
    /** Image of the white caps. */
    private static final String CAPS = "sprites/wind-caps.png";
    /** Image of the spray. */
    private static final String SPRAYS = "sprites/wind-spray.png";

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** What it does to the world. */
    private final LightEffects effects = LightEffects.of(backend);

    /**
     * Create a scene, a second after the start of a slot.
     * 
     * @param day The day.
     * @param slot The slot.
     * @param given What the renderer does to the world.
     * @return The scene.
     */
    private FirstScene create(int day, Slot slot, LightEffects given)
    {
        final FirstScene scene = new FirstScene(Tuning.VIEW_WIDTH,
                                                Tuning.VIEW_HEIGHT,
                                                Game.createResources(),
                                                backend,
                                                Controls.create(Game.createResources()),
                                                day,
                                                slot);
        scene.getLight().setEffects(given);
        for (int step = 0; step < Game.RATE; step++)
        {
            scene.update(1.0 / Game.RATE);
        }
        return scene;
    }

    /**
     * Draw a scene.
     * 
     * @param scene The scene.
     * @return What the renderer does to the layers, in order.
     */
    private List<OutputFilter> draw(FirstScene scene)
    {
        SceneFrame.present(backend, scene);
        final List<RecordedStage> stages = backend.getStages(backend.getFrameCount() - 1);
        for (final RecordedStage stage : stages)
        {
            assertEquals(StageKind.EFFECT, stage.kind());
            assertEquals(LightEffects.WORLD, stage.layer());
            assertEquals(Tuning.VIEW_WIDTH, stage.viewport().width());
            assertEquals(Tuning.VIEW_HEIGHT, stage.viewport().height());
        }
        return stages.stream().map(RecordedStage::filter).toList();
    }

    /**
     * Count what is drawn from an image in the last frame.
     * 
     * @param image The key of the image.
     * @return The number of pieces.
     */
    private long count(String image)
    {
        return backend.getLastFrame()
                      .stream()
                      .filter(command -> PackedSprites.isFrom(backend, command, image))
                      .count();
    }

    /**
     * Describe the last frame.
     * 
     * @return Where each command draws which part of which image.
     */
    private List<List<Object>> describe()
    {
        return backend.getLastFrame()
                      .stream()
                      .map(LightSceneTest::describe)
                      .toList();
    }

    /**
     * Describe a command.
     * 
     * @param command The command.
     * @return Where it draws which part of an image, and how.
     */
    private static List<Object> describe(RecordedCommand command)
    {
        return List.of(command.getX(),
                       command.getY(),
                       command.getSourceX(),
                       command.getSourceY(),
                       command.getSourceWidth(),
                       command.getSourceHeight(),
                       command.getTint(),
                       command.getAlpha());
    }

    /**
     * Test that a calm morning is drawn as without any light nor wind: the same commands and nothing done to them.
     */
    @Test
    void testMorning()
    {
        try (FirstScene plain = create(CALM_DAY, Slot.MORNING, LightEffects.NONE);
             FirstScene scene = create(CALM_DAY, Slot.MORNING, effects))
        {
            assertEquals(List.of(), draw(plain));
            final List<List<Object>> drawn = describe();
            assertEquals(0, count(STREAKS));
            assertEquals(List.of(), draw(scene));
            assertEquals(drawn, describe());
        }
    }

    /**
     * Test that the renderer lights the world at dawn with the light of the hour, and nothing without its filter.
     */
    @Test
    void testDawn()
    {
        try (FirstScene scene = create(CALM_DAY, Slot.DAWN, effects))
        {
            final List<OutputFilter> stages = draw(scene);
            assertEquals(LightFilter.FILTER, stages.get(stages.size() - 1));
            final LightTone tone = scene.getLight().getLight().getTone();
            assertFalse(tone.isNeutral());
            for (int index = 0; index < LightTone.SIZE; index++)
            {
                assertEquals((float) tone.get(index),
                             backend.getParameter(LightFilter.FILTER, LightFilter.NAMES.get(index)));
            }
            assertEquals(stages, draw(scene));
            scene.getLight().setEffects(LightEffects.NONE);
            assertEquals(List.of(), draw(scene));
        }
    }

    /**
     * Test that a renderer with shaders draws the streaks itself with the wind of the rules, that pieces are laid when
     * asked and without it, and that the white caps are pieces on both.
     */
    @Test
    void testWind()
    {
        try (FirstScene scene = create(ONSHORE_DAY, Slot.MORNING, effects))
        {
            // such a wind comes with a haze of salt, over the streaks
            assertEquals(List.of(WindFilter.FILTER, AirFilter.FILTER), draw(scene));
            assertEquals(0, count(STREAKS));
            final long caps = count(CAPS);
            assertTrue(caps > 0);
            final Wind wind = scene.getWaves().getConditions().wind();
            final WindBreeze breeze = scene.getLight().getBreeze();
            assertEquals(wind.speed(), breeze.getSpeed(), 0.5);
            assertEquals(-wind.along() / wind.speed(), backend.getParameter(WindFilter.FILTER, "wayX"), 0.02);
            assertEquals(wind.onshore() / wind.speed(), backend.getParameter(WindFilter.FILTER, "wayY"), 0.02);
            assertEquals(1.0F, backend.getParameter(WindFilter.FILTER, "force"));

            effects.setWindPieces(true);
            assertFalse(effects.isWindDrawn());
            assertEquals(List.of(AirFilter.FILTER), draw(scene));
            assertTrue(count(STREAKS) > 100);
            assertEquals(caps, count(CAPS));
            effects.setWindPieces(false);
            scene.getLight().setEffects(LightEffects.NONE);
            assertEquals(List.of(), draw(scene));
            assertTrue(count(STREAKS) > 100);
        }
    }

    /**
     * Test that an effect the driver of the renderer refuses is left out once the effects are prepared, where its
     * first frame would end the game: the wind is laid in pieces and the veils of the sky are not drawn.
     */
    @Test
    void testRefused()
    {
        try (FirstScene scene = create(ONSHORE_DAY, Slot.MORNING, effects))
        {
            effects.prepare();
            assertTrue(effects.isWindDrawn());
            assertEquals(List.of(WindFilter.FILTER, AirFilter.FILTER), draw(scene));
            assertEquals(0, count(STREAKS));

            backend.refuse(WindFilter.FILTER);
            effects.prepare();
            assertFalse(effects.isWindDrawn());
            assertEquals(List.of(AirFilter.FILTER), draw(scene));
            assertTrue(count(STREAKS) > 100);

            backend.refuse(AirFilter.FILTER);
            effects.prepare();
            assertEquals(List.of(), draw(scene));
            assertTrue(count(STREAKS) > 100);
        }
    }

    /**
     * Test that the light of the hour is left out when the driver of the renderer refuses it, and that effects
     * without renderer have nothing to prepare.
     */
    @Test
    void testRefusedLight()
    {
        try (FirstScene scene = create(CALM_DAY, Slot.DAWN, effects))
        {
            effects.prepare();
            assertTrue(draw(scene).contains(LightFilter.FILTER));

            backend.refuse(LightFilter.FILTER);
            effects.prepare();
            assertFalse(draw(scene).contains(LightFilter.FILTER));

            LightEffects.NONE.prepare();
            assertFalse(LightEffects.NONE.isWindDrawn());
        }
    }

    /**
     * Test that the wind moves in the shader with the water and the time.
     */
    @Test
    void testWindMoves()
    {
        try (FirstScene scene = create(ONSHORE_DAY, Slot.MORNING, effects))
        {
            draw(scene);
            final float x = backend.getParameter(WindFilter.FILTER, "originX");
            final float lives = backend.getParameter(WindFilter.FILTER, "lives");
            for (int step = 0; step < Game.RATE; step++)
            {
                scene.update(1.0 / Game.RATE);
            }
            draw(scene);
            assertNotEquals(x, backend.getParameter(WindFilter.FILTER, "originX"));
            assertEquals(lives + 1.0 / LightTuning.STREAK_SECONDS,
                         backend.getParameter(WindFilter.FILTER, "lives"),
                         1.0e-3);
            assertEquals(1.0F, backend.getParameter(WindFilter.FILTER, "zoom"));
        }
    }

    /**
     * Test that a wind from the land blows spray off the waves of the scene, under the player.
     */
    @Test
    void testSpray()
    {
        try (FirstScene scene = create(OFFSHORE_DAY, Slot.MORNING, effects))
        {
            long spray = 0;
            for (int step = 0; step < 40 * Game.RATE; step++)
            {
                scene.update(1.0 / Game.RATE);
                if (step % Game.RATE == 0)
                {
                    draw(scene);
                    spray += count(SPRAYS);
                }
            }
            assertTrue(spray > 0);
        }
    }

    /**
     * Test that the interface is on the layers over the world, those no effect changes.
     */
    @Test
    void testInterface()
    {
        try (PaddleRobot robot = new PaddleRobot(CALM_DAY, Slot.EVENING, Strings.REFERENCE, () -> true))
        {
            robot.goUntil(SurferState.PADDLING);
            final List<RecordedCommand> drawn = robot.draw();
            final long world = drawn.stream().filter(command -> command.getLayer() == LightEffects.WORLD).count();
            robot.getScene().setOverlay(Overlay.NONE);
            final List<RecordedCommand> alone = robot.draw();
            assertEquals(world, alone.stream().filter(command -> command.getLayer() == LightEffects.WORLD).count());
            // the marks of the peaks, that no hour colors
            assertTrue(alone.stream().allMatch(command -> command.getLayer() <= LightEffects.WORLD + 1));
            assertTrue(world < drawn.size());
        }
    }
}
