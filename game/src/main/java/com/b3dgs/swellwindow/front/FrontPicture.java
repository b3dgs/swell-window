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
package com.b3dgs.swellwindow.front;

import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.Viewport;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.ride.RideKind;

/**
 * Lays the layers of the ride seen from the front over the whole frame, from the sky to the lip that falls in front of
 * the surfer in a tube.
 */
public final class FrontPicture
{
    /** The part of the frame the picture is in: all of it. */
    private static final Viewport VIEWPORT = new Viewport(0,
                                                          0,
                                                          FrontTuning.WIDTH * FrontTuning.ZOOM,
                                                          FrontTuning.HEIGHT * FrontTuning.ZOOM,
                                                          FrontTuning.ZOOM);

    /** The images. */
    private final FrontPieces pieces;
    /** The wave. */
    private final FrontWave wave;
    /** The trail of the board. */
    private final FrontTrail trail;
    /** The surfer. */
    private final FrontSurfer surfer;
    /** What lays the pieces. */
    private final FrontPen pen = new FrontPen();
    /** The lines of the wave. */
    private final FrontShape shape = new FrontShape();
    /** The sky and the sea. */
    private final FrontBack back;
    /** The face. */
    private final FrontFace face;
    /** The foam. */
    private final FrontFoam foam;
    /** The tube. */
    private final FrontTube tube;
    /** The other surfers on the wave. */
    private final FrontOthers others;
    /** If the player goes to the left of the screen. */
    private boolean mirrored;
    /** How far down the picture is moved, in pixels. */
    private double moved;
    /** What draws what is between the wave and the horizon: nothing in a clear air. */
    private ObjIntConsumer<CommandBuffer> far = (commands, horizon) ->
    {
        // nothing hides the horizon
    };
    /** The row of the surfer in the last frame, in pixels. */
    private double row;

    /**
     * Create the drawing.
     * 
     * @param pieces The images.
     * @param wave The wave.
     * @param trail The trail of the board.
     * @param surfer The surfer.
     */
    public FrontPicture(FrontPieces pieces, FrontWave wave, FrontTrail trail, FrontSurfer surfer)
    {
        super();
        this.pieces = pieces;
        this.wave = wave;
        this.trail = trail;
        this.surfer = surfer;
        back = new FrontBack(pieces, pen);
        face = new FrontFace(pieces, pen, shape);
        foam = new FrontFoam(pieces, pen, shape);
        tube = new FrontTube(pieces, pen, shape);
        others = FrontOthers.of(pieces);
    }

    /**
     * Draw a frame.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @param time The time in the picture, in seconds.
     * @param clouds The way of the clouds with the wind, in pixels, positive the way of the surfer.
     * @param left <code>true</code> if the surfer goes to the left of the picture.
     */
    public void render(CommandBuffer commands, double alpha, double time, double clouds, boolean left)
    {
        shape.set(wave, alpha);
        final double scroll = wave.getScroll(alpha);
        final double board = surfer.getRow(shape, alpha);
        // a surfer in the air over a tall wave would leave the picture, and one on the flat water would hide the gauge
        final double down = Math.rint(Curve.clamp(FrontTuning.AIR_ROW - board, 0.0, FrontTuning.AIR_DOWN))
                            + Math.floor(Math.min(0.0, FrontTuning.DEEP_ROW - board));
        row = board + down;
        moved = down;
        mirrored = left;
        commands.setViewport(VIEWPORT);
        pen.start(commands, left, (int) down);

        back.render(time, scroll, clouds);
        far.accept(commands, FrontTuning.HORIZON + (int) down);
        if (surfer.isBehind())
        {
            surfer.render(pen, board);
        }
        // a swell is smooth down to its foot
        face.render(time, scroll, wave.getRidden() != RideKind.SWELL);
        tube.renderBack(time);
        if (wave.isOnFace())
        {
            renderLips(time, scroll);
        }
        if (!wave.isInFoam())
        {
            trail.render(pieces.get(FrontPart.TRAIL), pen, shape, time, scroll);
        }
        renderFoam(time, scroll);
        tube.renderBall(time, board);
        others.render(pen, shape, alpha);
        surfer.getSpray().render(pieces.get(FrontPart.SPRAY), pen, shape, scroll);
        if (!surfer.isBehind())
        {
            surfer.render(pen, board);
        }
        if (surfer.isInFoam())
        {
            foam.renderOver(time, board);
        }
        tube.renderCurtain(time);
        commands.resetViewport();
    }

    /**
     * Draw the foam behind the surfer and the one ahead of it. A swell has none.
     * 
     * @param time The time since the start of the ride, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    private void renderFoam(double time, double scroll)
    {
        if (wave.isOnFace() || wave.isInFoam())
        {
            foam.render(time, scroll);
        }
        if (isFoamAhead())
        {
            turn(true);
            foam.render(time, scroll);
            turn(false);
        }
    }

    /**
     * Draw the lip, from the foam behind the surfer and from the one ahead of it.
     * 
     * @param time The time in the picture, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    private void renderLips(double time, double scroll)
    {
        face.renderLip(time, scroll);
        if (isFoamAhead())
        {
            turn(true);
            face.renderLip(time, scroll);
            turn(false);
        }
    }

    /**
     * Set what is between the wave and the horizon.
     * 
     * @param veil What draws it, given the frame to fill and the row of the horizon in pixels of the picture.
     */
    public void setFar(ObjIntConsumer<CommandBuffer> veil)
    {
        far = veil;
    }

    /**
     * Draw a mist over the whole frame.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param part How much it covers the frame, from 0 to 1.
     */
    public void renderMist(CommandBuffer commands, double part)
    {
        commands.setViewport(VIEWPORT);
        pen.start(commands, false, 0);
        pen.setAlpha(part);
        back.renderMist();
        pen.setAlpha(1.0);
        commands.resetViewport();
    }

    /**
     * Get the other surfers on the wave.
     * 
     * @return The surfers.
     */
    public FrontOthers getOthers()
    {
        return others;
    }

    /**
     * Give the place of the head of each other surfer, as last drawn.
     * 
     * @param target What takes them.
     */
    public void placeOthers(Consumer<FrontOthers.Head> target)
    {
        others.place(shape, mirrored, moved, target);
    }

    /**
     * Check if a section already broken ahead of the surfer shows.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isFoamAhead()
    {
        return shape.getEdgeAhead() < FrontTuning.WIDTH + FrontRun.WIDTH;
    }

    /**
     * See the wave from its other side, to draw the foam ahead of the surfer as the one behind it.
     * 
     * @param other <code>true</code> for the other side, <code>false</code> for the one of the surfer.
     */
    private void turn(boolean other)
    {
        pen.setTurned(other);
        shape.setTurned(other);
    }

    /**
     * Get the row of the surfer in the last frame.
     * 
     * @return The row, in pixels.
     */
    public double getRow()
    {
        return row;
    }
}
