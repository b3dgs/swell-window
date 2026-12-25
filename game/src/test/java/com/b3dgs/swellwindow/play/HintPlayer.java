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
package com.b3dgs.swellwindow.play;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.swellwindow.hud.Hud;
import com.b3dgs.swellwindow.hud.HudCorner;
import com.b3dgs.swellwindow.hud.HudCue;
import com.b3dgs.swellwindow.hud.HudHint;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.surfer.LineupSpot;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * A new player that knows nothing but what the interface shows: it walks where the hint says, goes to the ring, and
 * presses a key for an action only once a hint showed it, then each time that action comes back.
 */
final class HintPlayer
{
    /** The key of the timed press, as it is written. */
    static final String ACT = "Space";
    /** The repeated key, as it is written. */
    static final String PADDLE = "F";

    /** Way to the ring under which it waits, in meters. */
    private static final double NEAR = 3.0;
    /** Steps from a press of the repeated key to the next one: three in a second. */
    private static final int PRESS = 20;

    /** The game. */
    private final PlayRobot robot;
    /** The interface it reads. */
    private final Hud hud;
    /** The key a hint showed for each action, as it is written. */
    private final Map<HudAction, String> known = new EnumMap<>(HudAction.class);
    /** The steps played. */
    private int steps;
    /** If it was told where to walk. */
    private boolean told;
    /** If it paddled for a wave in the last step. */
    private boolean chasing;
    /** The waves it paddled for. */
    private int tries;

    /**
     * Create a player on the sand of its first session.
     * 
     * @param robot The game, in a session.
     */
    HintPlayer(PlayRobot robot)
    {
        super();
        this.robot = robot;
        hud = new Hud(robot.play.getScreens().getArt());
        hud.welcome();
        robot.getScene().setOverlay(hud);
        robot.step(1);
    }

    /**
     * Play until a time, or until the player cannot go on.
     * 
     * @param seconds The time, in seconds.
     */
    void play(double seconds)
    {
        final FirstScene scene = robot.getScene();
        while (scene.getTime() < seconds && !scene.isExhausted() && scene.getSurfer().getGear().hasBoard())
        {
            step();
        }
    }

    /**
     * Play a step.
     */
    private void step()
    {
        steps++;
        final Optional<HudHint> hint = hud.getCorner().map(HudCorner::note).map(HudCorner.Note::hint);
        told |= hint.filter(HudHint.WALK::equals).isPresent();
        final HudGauge gauge = hud.getGauge().filter(shown -> shown.result() == null).orElse(null);
        hint.ifPresent(shown -> learn(shown, gauge));
        final boolean cued = hud.getCue().filter(cue -> cue.kind() == HudCue.Kind.PADDLE).isPresent();
        final Surfer surfer = robot.getScene().getSurfer();
        final boolean paddling = surfer.getRides().getTakeOff().isPresent();
        tries += paddling && !chasing ? 1 : 0;
        chasing = paddling;
        final boolean beat = steps % PRESS == 0;
        // the cue and the hints tell to tap until the wave is there
        final boolean paddle = beat && (cued || paddling && PADDLE.equals(known.get(HudAction.PADDLE)));
        final boolean timed = gauge != null && ACT.equals(known.get(gauge.action()));
        final boolean act = timed && (gauge.cursor() == HudGauge.NOT_YET ? beat : gauge.cursor() >= gauge.best());
        if (told && !cued && !surfer.getState().isOnWave())
        {
            go(surfer, act);
        }
        else
        {
            robot.play(0.0, 0.0, act, paddle);
        }
    }

    /**
     * Remember the key a hint shows for what the gauge asks.
     * 
     * @param hint The hint shown.
     * @param gauge The gauge shown, <code>null</code> for none.
     */
    private void learn(HudHint hint, HudGauge gauge)
    {
        final boolean timed = switch (hint)
        {
            case TAP, TAKE_OFF, DIVE, BAIL, MANOEUVRE -> true;
            default -> false;
        };
        if (gauge != null && timed)
        {
            // the key is drawn before the words of its hint
            known.putIfAbsent(gauge.action(), hud.getPainter().getTexts().get(0));
        }
    }

    /**
     * Go to the ring, or to the ocean without one.
     * 
     * @param surfer The surfer.
     * @param act If the timed press is due.
     */
    private void go(Surfer surfer, boolean act)
    {
        final LineupSpot spot = robot.getScene().getPlayer().getSpot();
        double along = 0.0;
        double out = spot.isOutside() ? 0.0 : 1.0;
        if (spot.getPeak().isPresent())
        {
            final double wayX = spot.getX() - surfer.getX();
            final double wayY = spot.getY() - surfer.getY();
            final double way = StrictMath.hypot(wayX, wayY);
            along = way < NEAR ? 0.0 : wayX / way;
            out = way < NEAR ? 0.0 : wayY / way;
        }
        robot.play(along, out, act, false);
    }

    /**
     * Get the waves it paddled for.
     * 
     * @return The number of waves.
     */
    int getTries()
    {
        return tries;
    }

    /**
     * Get the key a hint showed for an action.
     * 
     * @param action The action.
     * @return The key, as it is written, empty if no hint showed it.
     */
    Optional<String> getKnown(HudAction action)
    {
        return Optional.ofNullable(known.get(action));
    }
}
