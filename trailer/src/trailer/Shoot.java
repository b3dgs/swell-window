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

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.career.QuickSession;
import com.b3dgs.swellwindow.career.QuickSetting;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.weather.SkyKind;

/**
 * Plays a take of the trailer: <code>Shoot scenario key=value...</code>. Without <code>take</code> it is a scouting
 * run: nothing is recorded but the marks, and small pictures when <code>thumbs</code> is set.
 */
public final class Shoot
{
    /** The parameters of the run. */
    static final Map<String, String> ARGS = new LinkedHashMap<>();

    static String arg(String key, String or)
    {
        return ARGS.getOrDefault(key, or);
    }

    static int arg(String key, int or)
    {
        return ARGS.containsKey(key) ? Integer.parseInt(ARGS.get(key)) : or;
    }

    static double arg(String key, double or)
    {
        return ARGS.containsKey(key) ? Double.parseDouble(ARGS.get(key)) : or;
    }

    static boolean has(String key)
    {
        return ARGS.containsKey(key);
    }

    /**
     * Set the quick session from the parameters: only those given are changed.
     * 
     * @param flow The flow.
     */
    static void quick(Flow flow)
    {
        // a game with a session in its log: the hints of the very first session are not told again
        career(flow);
        final QuickSession quick = flow.getQuick();
        if (has("slot"))
        {
            quick.choose(QuickSetting.SLOT, Slot.valueOf(arg("slot", "")).ordinal());
        }
        if (has("sky"))
        {
            quick.choose(QuickSetting.SKY, SkyKind.valueOf(arg("sky", "")).ordinal());
        }
        if (has("tide"))
        {
            quick.choose(QuickSetting.TIDE, arg("tide", 0));
        }
        if (has("water"))
        {
            quick.choose(QuickSetting.WATER, (arg("water", 16) - 12) / 2);
        }
        if (has("board"))
        {
            quick.choose(QuickSetting.BOARD, Board.valueOf(arg("board", "")).ordinal());
        }
        if (has("level"))
        {
            quick.choose(QuickSetting.LEVEL, arg("level", 0));
        }
        if (has("height"))
        {
            quick.choose(QuickSetting.SWELL_HEIGHT, (int) Math.round((arg("height", 1.1) - 0.5) / 0.2));
        }
        if (has("period"))
        {
            quick.choose(QuickSetting.SWELL_PERIOD, arg("period", 10) - 6);
        }
        if (has("direction"))
        {
            quick.choose(QuickSetting.SWELL_DIRECTION, (arg("direction", 0) + 40) / 20);
        }
        if (has("wind"))
        {
            quick.choose(QuickSetting.WIND_SPEED, arg("wind", 0) / 3);
        }
        if (has("windfrom"))
        {
            quick.choose(QuickSetting.WIND_DIRECTION, arg("windfrom", 0) / 45);
        }
        flow.ask(FlowMove.QUICK_SESSION);
        flow.ask(FlowMove.QUICK_START);
    }

    /**
     * Start from the menu, with a game in progress when <code>career</code> gives the sessions it has in its log.
     * 
     * @param flow The flow.
     */
    static void career(Flow flow)
    {
        final int sessions = arg("career", 0);
        if (sessions <= 0)
        {
            return;
        }
        final RandomSource random = new RandomSource(arg("careerseed", sessions));
        flow.ask(FlowMove.NEW_GAME);
        for (int session = 0; session < sessions; session++)
        {
            while (flow.refusal(FlowMove.GO_SURFING).isPresent())
            {
                flow.ask(FlowMove.NEXT_DAY);
            }
            flow.setSlot(Slot.values()[random.nextInt(Slot.values().length)]);
            flow.ask(FlowMove.GO_SURFING);
            LogWaves waves = LogWaves.NONE;
            final int rides = 1 + random.nextInt(4 + session / 3);
            for (int ride = 0; ride < rides; ride++)
            {
                final double height = 0.7 + 1.5 * random.nextDouble();
                final double length = 15.0 + (30.0 + 5.0 * session) * random.nextDouble();
                waves = new LogWaves(waves.count() + 1,
                                     waves.heights() + height,
                                     Math.max(waves.largest(), height),
                                     Math.max(waves.longest(), length),
                                     Math.max(waves.lasting(), length / 7.0),
                                     7.0,
                                     waves.manoeuvres() + random.nextInt(3));
            }
            final LogCount count = new LogCount(240.0 + 700.0 * random.nextDouble(),
                                                waves,
                                                random.nextInt(9),
                                                random.nextInt(4),
                                                0.6 * random.nextDouble(),
                                                random.nextInt(3) == 0 ? LogEnd.EXHAUSTED : LogEnd.ASKED);
            flow.endSession(new CareerCost(count.seconds() + 60.0, 1.0 - count.energy()), count);
        }
        for (int day = arg("days", 0); day > 0; day--)
        {
            flow.ask(FlowMove.NEXT_DAY);
        }
        while (has("free") && flow.refusal(FlowMove.GO_SURFING).isPresent())
        {
            flow.ask(FlowMove.NEXT_DAY);
        }
        flow.ask(FlowMove.MENU);
    }

    /**
     * Move the clock of the session shown, for the light of another hour of its slot.
     * 
     * @param rig The rig.
     * @param hours The hours to add.
     */
    static void shift(Rig rig, double hours)
    {
        try
        {
            final SlotWaves waves = rig.scene().getWaves();
            final Field start = SlotWaves.class.getDeclaredField("start");
            start.setAccessible(true);
            start.setDouble(waves, start.getDouble(waves) + hours * 3600.0);
        }
        catch (final ReflectiveOperationException exception)
        {
            throw new IllegalStateException(exception);
        }
    }

    static Settings settings()
    {
        final Settings settings = new Settings();
        settings.setDifficulty(Difficulty.valueOf(arg("difficulty", "ARCADE")));
        settings.setRideView(FrontOption.valueOf(arg("rideview", "ABOVE")));
        settings.setTiming(TimingAid.valueOf(arg("timing", "NORMAL")));
        return settings;
    }

    /**
     * Main.
     * 
     * @param args The scenario, then its parameters.
     * @throws Exception If the take fails.
     */
    public static void main(String[] args) throws Exception
    {
        final String scenario = args[0];
        for (int i = 1; i < args.length; i++)
        {
            final int at = args[i].indexOf('=');
            ARGS.put(args[i].substring(0, at), args[i].substring(at + 1));
        }
        final String name = arg("name", scenario);
        final Path out = Path.of(arg("out", "trailer/scout"));
        Files.createDirectories(out);
        final Path take = has("take") ? Path.of(arg("take", "")) : null;
        if (take != null && take.getParent() != null)
        {
            Files.createDirectories(take.getParent());
        }
        final int thumbs = arg("thumbs", 0);
        if (thumbs > 0)
        {
            Thumbs.folder = new File(out.toFile(), name + "-thumbs");
            Thumbs.folder.mkdirs();
            Thumbs.divisor = arg("thumbdiv", 2);
        }
        final Path files = take != null ? take : out.resolve(name);
        final long started = System.nanoTime();
        final boolean session = "quick".equals(scenario);
        try (Rig rig = new Rig(settings(),
                               session ? Shoot::quick : Shoot::career,
                               take,
                               arg("from", 0),
                               arg("to", Integer.MAX_VALUE),
                               files,
                               thumbs))
        {
            if (session && has("hour"))
            {
                final double now = rig.scene().getDate() % 86_400.0 / 3600.0;
                shift(rig, arg("hour", now) - now);
            }
            rig.event("args", String.join(" ", args));
            new Scenes(rig).play(arg("script", "w:60"));
            System.out.printf(Locale.ROOT,
                              "%s: %d steps in %.1f s%n",
                              name,
                              Long.valueOf(rig.steps()),
                              Double.valueOf((System.nanoTime() - started) / 1e9));
        }
    }

    private Shoot()
    {
        throw new UnsupportedOperationException();
    }
}
