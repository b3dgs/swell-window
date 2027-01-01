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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetDefinition;
import com.b3dgs.lionengine.graphics.SheetGrid;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.front.FrontPieces;
import com.b3dgs.swellwindow.front.FrontSheet;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RidePilot;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.Rider;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.surfer.TakeOff;

/**
 * A scripted ride seen from the front, without a display, for the tests: a surfer takes off on a wave of a
 * {@link RideSea}, a pilot steers it, and the pieces of each frame are read back with their names.
 */
public final class FrontScript implements AutoCloseable
{
    /** Duration of a step, in seconds. */
    public static final double STEP = RideSea.STEP;
    /** The swell of a small wave, of about 0.9 meter. */
    static final Swell SMALL = new Swell(0.4, 8.0, 0.0);
    /** The swell of a typical wave, of about 1.7 meters. */
    public static final Swell TYPICAL = new Swell(1.1, 11.0, 0.0);
    /** The swell of a big wave, of about 3.5 meters. */
    public static final Swell BIG = new Swell(2.2, 14.0, 0.0);
    /** The swell of a hollow wave, of about 2.7 meters. */
    public static final Swell HOLLOW = new Swell(1.5, 16.0, 0.0);
    /** Way inside of the break where the foam of a typical wave is small enough, in meters. */
    private static final double FOAM = 30.0;
    /** Way beyond the right place where such a wave is still a swell, in meters. */
    private static final double SWELL = 90.0;
    /** Largest number of commands of the scene. */
    private static final int CAPACITY = 6144;

    /** The sea. */
    final RideSea sea;
    /** The ride. */
    public final Ride ride;
    /** The view. */
    public final FrontView view;
    /** The images, the same as those of the view. */
    public final FrontPieces pieces;
    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The images of all the sheets, to name the pieces. */
    private final SheetGroup group;
    /** The cells of the boards, the same for all. */
    private final SheetDefinition boards;
    /** The sheets, by their names. */
    private final List<SpriteSheet> sheets = new ArrayList<>();
    /** The frame. */
    private final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, CAPACITY);

    /**
     * Take off, and look at it from the front.
     * 
     * @param side The side of the banks.
     * @param swell The swell.
     * @param level The technical level of the surfer.
     */
    public FrontScript(PeelSide side, Swell swell, double level)
    {
        this(new RideSea(0.9, side, swell), level);
    }

    /**
     * Take off, and look at it from the front.
     * 
     * @param sea The sea.
     * @param level The technical level of the surfer.
     */
    public FrontScript(RideSea sea, double level)
    {
        this(sea, sea.takeOff(new Rider(level, Board.SHORTBOARD, 0.0)));
    }

    /**
     * Look at a ride from the front.
     * 
     * @param sea The sea.
     * @param ride The ride, just started.
     */
    private FrontScript(RideSea sea, Ride ride)
    {
        super();
        this.sea = sea;
        this.ride = ride;
        final Resources resources = Game.createResources();
        final ImageCache images = new ImageCache(resources, backend);
        view = new FrontView(resources, images);
        pieces = new FrontPieces(resources, images);
        // the packed images first, as in the game
        pieces.loadNext();
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        for (final FrontSheet sheet : FrontSheet.values())
        {
            sheets.add(loader.load(group, sheet.getKey()));
        }
        boards = loader.read(new ResourceKey("ride/front-board.json"));
        view.start(ride, RideSea.GLASSY);
    }

    /**
     * Take off in the foam of a typical wave already broken, and look at it from the front.
     * 
     * @param side The side of the banks.
     * @return The ride.
     */
    public static FrontScript foam(PeelSide side)
    {
        final RideSea sea = new RideSea(0.9, side, TYPICAL);
        return new FrontScript(sea, sea.takeFoam(new Rider(0.1, Board.FUNBOARD, 0.0), FOAM));
    }

    /**
     * Take off on the swell of a typical wave that does not break yet, and look at it from the front.
     * 
     * @param side The side of the banks.
     * @return The ride.
     */
    public static FrontScript swell(PeelSide side)
    {
        final RideSea sea = new RideSea(0.9, side, TYPICAL);
        final TakeOff takeOff = sea.paddle(new Rider(0.1, Board.LONGBOARD, 0.0), 0.0, SWELL);
        sea.play(takeOff, Tuning.SPRINT_RATE, 0.0);
        return new FrontScript(sea, takeOff.getRide(0.0).orElseThrow());
    }

    /**
     * Get a pilot that pumps to stay some time ahead of the foam, and goes to a height of the face when it is there.
     * 
     * @param seconds The time before the wave breaks to stay at, in seconds, under the one of the pocket to never pump.
     * @param height Gets the height to go to.
     * @param act <code>true</code> to press at the best moment of each manoeuvre offered.
     * @return The pilot.
     */
    public static Function<Ride, RideInput> pilot(double seconds, Function<Ride, Double> height, boolean act)
    {
        return ride ->
        {
            final boolean near = ride.getBreakIn() < seconds;
            return new RideInput(0.0,
                                 near ? RidePilot.pump(ride) : RidePilot.reach(ride, height.apply(ride).doubleValue()),
                                 act && ride.getGauge().filter(gauge -> gauge.getLeft() <= STEP).isPresent(),
                                 false);
        };
    }

    /**
     * Get a pilot that holds its line in the middle of the face.
     * 
     * @return The pilot.
     */
    public static Function<Ride, RideInput> trim()
    {
        return pilot(0.0, ride -> Double.valueOf(0.5), false);
    }

    /**
     * Get a pilot that goes down then up the face, and presses each manoeuvre.
     * 
     * @return The pilot.
     */
    public static Function<Ride, RideInput> surf()
    {
        return pilot(0.7, FrontScript::getLine, true);
    }

    /**
     * Get the line of a surfer that goes down then up the face.
     * 
     * @param ride The ride.
     * @return The height to go to.
     */
    public static Double getLine(Ride ride)
    {
        return Double.valueOf(ride.getTime() % 3.0 < 1.2 ? 0.2 : 1.0);
    }

    /**
     * Get the line of a surfer that goes down for a short time only, so that it is at the lip with speed.
     * 
     * @param ride The ride.
     * @return The height to go to.
     */
    public static Double getLip(Ride ride)
    {
        return Double.valueOf(ride.getTime() % 3.0 < 0.8 ? 0.2 : 1.0);
    }

    /**
     * Go on for a step.
     * 
     * @param input What the player asks.
     */
    void step(RideInput input)
    {
        sea.advance(STEP);
        ride.update(STEP, input);
        view.update(STEP);
    }

    /**
     * Go on for some time.
     * 
     * @param seconds The time, in seconds.
     * @param pilot What steers.
     */
    public void play(double seconds, Function<Ride, RideInput> pilot)
    {
        for (long step = Math.round(seconds / STEP); step > 0L; step--)
        {
            step(pilot.apply(ride));
        }
    }

    /**
     * Draw a frame.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The pieces.
     */
    public List<RecordedCommand> render(double alpha)
    {
        frame.clear();
        view.render(frame, alpha);
        backend.present(frame);
        return backend.getLastFrame();
    }

    /**
     * Count the drawings of the surfer in a frame: its cell, and the layer of its wetsuit.
     * 
     * @return The number of drawings.
     */
    long countSurfers()
    {
        return render(1.0).stream()
                          .filter(command -> PackedSprites.getImage(backend, command).startsWith("ride/front-surfer"))
                          .count();
    }

    /**
     * Get the empty rows cut from the top of the cell of the surfer.
     * 
     * @param command The surfer.
     * @return The rows, in pixels.
     */
    int getCut(RecordedCommand command)
    {
        final int rows = sheets.get(FrontSheet.SURFER.ordinal()).getCellHeight();
        return PackedSprites.getSourceY(backend, command) % rows;
    }

    /**
     * Get the colors of a piece in a frame.
     * 
     * @param command The piece.
     * @return Its opaque colors.
     */
    Set<Integer> getColors(RecordedCommand command)
    {
        final int[] pixels = backend.getPixels(command.getTexture());
        final int width = backend.getTextureWidth(command.getTexture());
        final Set<Integer> colors = new HashSet<>();
        for (int pixel = 0; pixel < command.getSourceWidth() * command.getSourceHeight(); pixel++)
        {
            final int row = command.getSourceY() + pixel / command.getSourceWidth();
            final int color = pixels[row * width + command.getSourceX() + pixel % command.getSourceWidth()];
            if (color >>> 24 == 0xFF)
            {
                colors.add(Integer.valueOf(color));
            }
        }
        return colors;
    }

    /**
     * Get the name of a piece.
     * 
     * @param command The piece.
     * @return The name of its sheet, <code>board</code> for any board, then the one of its animation, <code>tube</code>
     *         for those of a tube.
     */
    public String getName(RecordedCommand command)
    {
        for (int index = 0; index < sheets.size(); index++)
        {
            final SpriteSheet sheet = sheets.get(index);
            final int cell = sheet.getImage().getTexture() == command.getTexture() ? findCell(sheet, command) : -1;
            if (cell >= 0)
            {
                return ScreenTexts.id(FrontSheet.values()[index]) + " " + getAnimation(sheet, cell);
            }
        }
        final SheetGrid grid = boards.getGrid();
        if (PackedSprites.getImage(backend, command).startsWith("ride/front-board-"))
        {
            final int cell = PackedSprites.getSourceY(backend, command) / grid.cellHeight() * grid.columns()
                             + PackedSprites.getSourceX(backend, command) / grid.cellWidth();
            return "board " + getAnimation(boards.getAnimations().keySet(), boards.getAnimations()::get, cell);
        }
        return "tube";
    }

    /**
     * Find the cell a piece is a part of.
     * 
     * @param sheet The sheet.
     * @param command The piece, from the image of the sheet.
     * @return The cell, -1 if none of this sheet has it.
     */
    private static int findCell(SpriteSheet sheet, RecordedCommand command)
    {
        for (int cell = 0; cell < sheet.getCellCount(); cell++)
        {
            final int x = command.getSourceX() - sheet.getCellX(cell);
            final int y = command.getSourceY() - sheet.getCellY(cell);
            final boolean across = x >= 0 && x < sheet.getCellWidth(cell);
            if (across && y >= 0 && y < sheet.getCellHeight(cell))
            {
                return cell;
            }
        }
        return -1;
    }

    /**
     * Get the animation of a cell.
     * 
     * @param sheet The sheet.
     * @param cell The cell.
     * @return The name of the animation.
     */
    private static String getAnimation(SpriteSheet sheet, int cell)
    {
        return getAnimation(sheet.getAnimationNames(), sheet::getAnimation, cell);
    }

    /**
     * Get the animation of a cell.
     * 
     * @param names The names of the animations.
     * @param animations Gets an animation by its name.
     * @param cell The cell.
     * @return The name of the animation.
     */
    private static String getAnimation(Collection<String> names, Function<String, Animation> animations, int cell)
    {
        return names.stream()
                    .filter(name -> has(animations.apply(name), cell))
                    .findFirst()
                    .orElseThrow();
    }

    /**
     * Check if an animation has a cell.
     * 
     * @param animation The animation.
     * @param cell The cell.
     * @return <code>true</code> if so.
     */
    public static boolean has(Animation animation, int cell)
    {
        boolean found = false;
        for (int rank = 0; rank < animation.getFrameCount(); rank++)
        {
            found |= animation.getFrame(rank) == cell;
        }
        return found;
    }

    /**
     * Get the pieces of a frame that have a name.
     * 
     * @param commands The frame.
     * @param name The name.
     * @return The pieces.
     */
    public List<RecordedCommand> find(List<RecordedCommand> commands, String name)
    {
        return commands.stream().filter(command -> name.equals(getName(command))).toList();
    }

    @Override
    public void close()
    {
        view.close();
        pieces.close();
        group.release();
    }
}
