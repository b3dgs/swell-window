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
package com.b3dgs.swellwindow.lookout;

import java.util.List;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * A picture of the lookout over a session of its own, whose parts can be read.
 */
final class LookoutScript implements AutoCloseable
{
    /** The commands a frame has room for, those of the renderer of the game. */
    private static final int ROOM = 6144;
    /** The most steps to load and paint. */
    private static final int LOADING = 60;

    /** The player of the session. */
    private final PaddleRobot robot;
    /** The images. */
    private final ImageCache images;
    /** The picture. */
    private final LookoutPicture picture;
    /** The frame. */
    private final CommandBuffer commands = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, ROOM);

    /**
     * Open the picture where the player of a session stands.
     * 
     * @param day The day.
     * @param slot The slot.
     */
    LookoutScript(int day, Slot slot)
    {
        super();
        robot = new PaddleRobot(CareerSession.plain(day, slot).with(Grudges.NONE), Strings.REFERENCE, () -> false);
        images = new ImageCache(Game.createResources(), robot.getBackend());
        final FirstScene scene = robot.getScene();
        picture = new LookoutPicture(Game.createResources(),
                                     robot.getBackend(),
                                     images,
                                     new LookoutWorld(scene.getWaves(),
                                                      scene.getSurfer(),
                                                      scene.getPlayer().getOthers(),
                                                      scene.getLife(),
                                                      scene.getLight().getAir()));
        picture.open(scene.getSurfer().getX());
        for (int step = 0; step < LOADING && !picture.isReady(); step++)
        {
            step(1);
        }
    }

    /**
     * Go on.
     * 
     * @param steps The number of steps.
     */
    void step(int steps)
    {
        for (int step = 0; step < steps; step++)
        {
            robot.step(0.0, false, false);
            final FirstScene scene = robot.getScene();
            picture.update(PaddleRobot.STEP, scene.getBeach(), scene.getShore());
        }
    }

    /**
     * Draw the picture as it is after the last step.
     * 
     * @return The commands.
     */
    List<RecordedCommand> draw()
    {
        commands.clear();
        picture.render(commands, 1.0, 0.0);
        robot.getBackend().present(commands);
        return robot.getBackend().getLastFrame();
    }

    /**
     * Get what is drawn from an image.
     * 
     * @param frame The commands.
     * @param part The image.
     * @return Its commands.
     */
    List<RecordedCommand> filter(List<RecordedCommand> frame, LookoutPart part)
    {
        final Image image = images.load(part.getKey());
        final int texture = image.getTexture();
        image.release();
        return frame.stream().filter(command -> command.getTexture() == texture).toList();
    }

    /**
     * Get the session.
     * 
     * @return The scene.
     */
    FirstScene getScene()
    {
        return robot.getScene();
    }

    /**
     * Get the picture.
     * 
     * @return The picture.
     */
    LookoutPicture getPicture()
    {
        return picture;
    }

    @Override
    public void close()
    {
        picture.close();
        robot.close();
    }
}
