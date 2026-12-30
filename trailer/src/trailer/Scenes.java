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
package trailer;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;

import javax.imageio.ImageIO;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SurfRobot;

/**
 * Plays the script of a take: words separated by spaces, played in order.
 * <ul>
 * <li><code>UP DOWN LEFT RIGHT ENTER ESCAPE SPACE V C X F</code>: a key pressed for a few steps.</li>
 * <li><code>w:N</code>: wait N steps, keys as they are.</li>
 * <li><code>h:KEY:N</code>: hold a key N steps.</li>
 * <li><code>c:id</code>: click the area of the page shown.</li>
 * <li><code>move:x:y:N</code>: the stick held N steps (x along the shore, y toward the ocean).</li>
 * <li><code>play:N</code>: the robot surfs N steps (out, mark, wave, manoeuvres).</li>
 * <li><code>foam:N:x</code>, <code>swell:N:x</code>: the robot rides foams, or swells, going to x on its feet.</li>
 * <li><code>until:what[:max]</code>: the robot surfs until <code>ride</code> (a ride starts), <code>rideend</code>,
 * <code>afloat</code>, <code>takeoff</code>, <code>spot</code> (waits at the mark), at most max steps.</li>
 * <li><code>view far near</code>: a press of the action with the next step of the robot.</li>
 * <li><code>snap:name</code>: a picture of a scouting run.</li>
 * <li><code>mark:name</code>: an event, to find a moment of the script.</li>
 * </ul>
 */
final class Scenes
{
    private static final Map<String, Integer> KEYS = Map.ofEntries(Map.entry("UP", Integer.valueOf(Key.UP)),
                                                                   Map.entry("DOWN", Integer.valueOf(Key.DOWN)),
                                                                   Map.entry("LEFT", Integer.valueOf(Key.LEFT)),
                                                                   Map.entry("RIGHT", Integer.valueOf(Key.RIGHT)),
                                                                   Map.entry("ENTER", Integer.valueOf(Key.ENTER)),
                                                                   Map.entry("ESCAPE", Integer.valueOf(Key.ESCAPE)),
                                                                   Map.entry("SPACE", Integer.valueOf(Key.SPACE)),
                                                                   Map.entry("V", Integer.valueOf(Key.V)),
                                                                   Map.entry("C", Integer.valueOf(Key.C)),
                                                                   Map.entry("X", Integer.valueOf(Key.X)),
                                                                   Map.entry("F", Integer.valueOf(Key.F)));

    /** Steps a key stays down. */
    private static final int DOWN = 4;

    private final Rig rig;
    private SurfRobot robot;
    private FirstScene robotScene;
    private boolean view;
    private boolean far;
    private boolean near;
    private boolean noHints;

    Scenes(Rig rig)
    {
        this.rig = rig;
        noHints = "off".equals(Shoot.arg("hints", "on"));
    }

    private SurfRobot robot()
    {
        if (robot == null || robotScene != rig.scene())
        {
            robotScene = rig.scene();
            robot = new SurfRobot(robotScene, this::drive);
        }
        return robot;
    }

    private void drive(double along, double out, boolean act, boolean paddle)
    {
        quiet();
        rig.surf(along, out, act, paddle, view, far, near);
        view = false;
        far = false;
        near = false;
    }

    /**
     * Spend the hints of the session shown, when the take is without them.
     */
    private void quiet()
    {
        if (!noHints || rig.flow.getSession().isEmpty())
        {
            return;
        }
        try
        {
            final Field overlay = FirstScene.class.getDeclaredField("overlay");
            overlay.setAccessible(true);
            final Object hud = overlay.get(rig.scene());
            final Field hints = hud.getClass().getDeclaredField("hints");
            hints.setAccessible(true);
            final Object all = hints.get(hud);
            final Field left = all.getClass().getDeclaredField("left");
            left.setAccessible(true);
            Arrays.fill((double[]) left.get(all), 0.0);
            // the lookout tells how to leave it during its first seconds: seen long ago
            final Field watched = all.getClass().getDeclaredField("watched");
            watched.setAccessible(true);
            watched.setDouble(all, 100.0);
        }
        catch (final ReflectiveOperationException | RuntimeException exception)
        {
            // an overlay without hints
        }
    }

    private void tick() throws IOException
    {
        quiet();
        rig.tick();
    }

    private void wait(int steps) throws IOException
    {
        for (int i = 0; i < steps && !rig.isDone(); i++)
        {
            tick();
        }
    }

    void play(String script) throws IOException
    {
        for (final String word : script.trim().split("[\\s]+"))
        {
            if (rig.isDone())
            {
                return;
            }
            word(word);
        }
    }

    private void word(String word) throws IOException
    {
        final String[] p = word.split(":");
        if (KEYS.containsKey(word))
        {
            rig.input.press(KEYS.get(word).intValue());
            wait(DOWN);
            rig.input.release(KEYS.get(word).intValue());
            wait(1);
            return;
        }
        switch (p[0])
        {
            case "w" -> wait(Integer.parseInt(p[1]));
            case "h" ->
            {
                rig.input.press(KEYS.get(p[1]).intValue());
                wait(Integer.parseInt(p[2]));
                rig.input.release(KEYS.get(p[1]).intValue());
                wait(1);
            }
            case "c" ->
            {
                quiet();
                rig.click(p[1]);
            }
            case "move" ->
            {
                final double x = Double.parseDouble(p[1]);
                final double y = Double.parseDouble(p[2]);
                for (int i = Integer.parseInt(p[3]); i > 0 && !rig.isDone(); i--)
                {
                    drive(x, y, false, false);
                }
            }
            case "play" ->
            {
                for (int i = Integer.parseInt(p[1]); i > 0 && !rig.isDone(); i--)
                {
                    robot().play();
                }
            }
            case "foam" ->
            {
                for (int i = Integer.parseInt(p[1]); i > 0 && !rig.isDone(); i--)
                {
                    robot().playFoam(Double.parseDouble(p[2]));
                }
            }
            case "swell" ->
            {
                for (int i = Integer.parseInt(p[1]); i > 0 && !rig.isDone(); i--)
                {
                    robot().playSwell(Double.parseDouble(p[2]));
                }
            }
            case "until" -> until(p[1], p.length > 2 ? Integer.parseInt(p[2]) : 60 * 240);
            case "view" -> view = true;
            case "far" -> far = true;
            case "near" -> near = true;
            case "snap" -> snap(p[1]);
            case "mark" -> rig.event("mark", p[1]);
            case "areas" -> rig.event("areas",
                                      rig.play.getScreens().getView() == null ? "no page"
                                                                              : "focus=" + rig.play.getScreens().getView().getPage().getFocus().orElse("-")
                                                                                + " "
                                                                                + rig.play.getScreens().getView().getPage().getEnabled());
            default -> throw new IllegalArgumentException(word);
        }
    }

    private void until(String what, int max)
    {
        final int rides = rig.scene().getSurfer().getRides().getRecords().size();
        for (int i = 0; i < max && !rig.isDone(); i++)
        {
            final var surfer = rig.scene().getSurfer();
            final boolean reached = switch (what)
            {
                case "ride" -> surfer.getRides().getRide().isPresent();
                case "rideend" -> surfer.getRides().getRecords().size() > rides;
                case "takeoff" -> surfer.getRides().getTakeOff().isPresent();
                case "afloat" -> surfer.getState().isAfloat();
                case "spot" -> surfer.getState().isAfloat() && rig.scene().getPlayer().getSpot().isOutside()
                               && !surfer.isMoving();
                case "called" -> rig.scene().getPlayer().getSpot().isCalled();
                default -> throw new IllegalArgumentException(what);
            };
            if (reached)
            {
                rig.event("reached", what);
                return;
            }
            robot().play();
        }
        rig.event("not_reached", what);
    }

    private void snap(String name) throws IOException
    {
        final int[] pixels = rig.snap();
        final BufferedImage image = new BufferedImage(Rig.WIDTH, Rig.HEIGHT, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, Rig.WIDTH, Rig.HEIGHT, pixels, 0, Rig.WIDTH);
        final File folder = new File(Shoot.arg("out", "trailer/scout"), Shoot.arg("name", "snap") + "-snaps");
        folder.mkdirs();
        ImageIO.write(image,
                      "png",
                      new File(folder, String.format(Locale.ROOT, "%s-%06d.png", name, Long.valueOf(rig.steps()))));
    }
}
