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

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.others.OtherCry;
import com.b3dgs.swellwindow.others.OtherEvent;
import com.b3dgs.swellwindow.others.OtherState;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOff;

/**
 * Follows a run and writes what happens as events, to choose what to record and where to cut.
 */
final class Watch
{
    private final Rig rig;
    private FlowScreen screen;
    private FirstScene scene;
    private SurferState state;
    private boolean takeOff;
    private boolean riding;
    private Optional<Manoeuvre> offer = Optional.empty();
    private Optional<Manoeuvre> move = Optional.empty();
    private int records;
    private Optional<PaddleResult> pass = Optional.empty();
    private boolean front;
    private boolean lookout;
    private double zoom = -1.0;
    private int dolphins;
    private int gulls;
    private boolean gauge;
    private Optional<OtherEvent> lastEvent = Optional.empty();
    private final Map<Other, OtherCry> cries = new IdentityHashMap<>();
    private final Map<Other, OtherState> states = new IdentityHashMap<>();
    private boolean paused;
    private boolean sumUp;
    private boolean clock;

    Watch(Rig rig)
    {
        this.rig = rig;
    }

    private static String f(double value)
    {
        return String.format(Locale.ROOT, "%.1f", Double.valueOf(value));
    }

    void follow()
    {
        final FlowScreen shown = rig.flow.getScreen();
        if (shown != screen)
        {
            screen = shown;
            rig.event("screen", shown.name());
        }
        final boolean nowPaused = rig.play.isPaused();
        if (nowPaused != paused)
        {
            paused = nowPaused;
            rig.event("paused", String.valueOf(paused));
        }
        final boolean nowSum = rig.play.getScreens().getSumUp().isPresent();
        if (nowSum != sumUp)
        {
            sumUp = nowSum;
            rig.event("sum_up", String.valueOf(sumUp));
        }
        final boolean nowClock = rig.play.getScreens().getClock().isPresent();
        if (nowClock != clock)
        {
            clock = nowClock;
            rig.event("clock", String.valueOf(clock));
        }
        final FirstScene current = rig.scene();
        if (current != scene)
        {
            scene = current;
            state = null;
            records = 0;
            cries.clear();
            states.clear();
            rig.event("scene",
                      "day=" + current.getDay()
                               + " slot="
                               + current.getSlot()
                               + " hour="
                               + f(current.getDate() % 86400.0 / 3600.0)
                               + " tide="
                               + f(current.getTide())
                               + " others="
                               + current.getPlayer().getOthers().getAll().size()
                               + " session="
                               + rig.flow.getSession().isPresent());
        }
        if (rig.flow.getSession().isEmpty())
        {
            return;
        }
        final Surfer surfer = current.getSurfer();
        if (surfer.getState() != state)
        {
            state = surfer.getState();
            rig.event("state", state + " x=" + f(surfer.getX()) + " y=" + f(surfer.getY()));
        }
        final boolean nowGauge = surfer.getGauge().isPresent();
        if (nowGauge != gauge)
        {
            gauge = nowGauge;
            rig.event("gauge", nowGauge ? "on strong=" + surfer.isWaveTooStrong() : "off");
        }
        final Optional<PaddleResult> nowPass = surfer.getLastPass();
        if (!nowPass.equals(pass))
        {
            pass = nowPass;
            nowPass.ifPresent(result -> rig.event("pass",
                                                  result.state() + " passed="
                                                          + result.isPassed()
                                                          + " quality="
                                                          + f(result.quality())
                                                          + " height="
                                                          + f(result.wave().height())));
        }
        followRide(current, surfer);
        if (current.isFront() != front)
        {
            front = current.isFront();
            rig.event("view", front ? "front" : "above");
        }
        if (current.getLookout().isShown() != lookout)
        {
            lookout = current.getLookout().isShown();
            rig.event("lookout", String.valueOf(lookout));
        }
        final double nowZoom = current.getZoom();
        if (Math.abs(nowZoom - zoom) > 0.999 || nowZoom != zoom && (nowZoom == 1.0 || nowZoom == 2.0))
        {
            zoom = nowZoom;
            rig.event("zoom", f(zoom));
        }
        if (current.getDolphins() != dolphins)
        {
            dolphins = current.getDolphins();
            rig.event("dolphins", String.valueOf(dolphins));
        }
        if (Math.abs(current.getGulls() - gulls) >= 3)
        {
            gulls = current.getGulls();
            rig.event("gulls", String.valueOf(gulls));
        }
        followOthers(current);
        if (rig.steps() % 600 == 0)
        {
            rig.event("status",
                      "x=" + f(surfer.getX())
                                + " y="
                                + f(surfer.getY())
                                + " hour="
                                + String.format(Locale.ROOT, "%.2f", Double.valueOf(current.getDate() % 86400.0 / 3600.0))
                                + " tide="
                                + f(current.getTide())
                                + " energy="
                                + f(surfer.getEnergy().getEndurance().getLevel())
                                + " burst="
                                + f(surfer.getEnergy().getBurst().getLevel())
                                + " lines="
                                + current.getSwellLines()
                                + " breaking="
                                + current.getBreaking()
                                + " viewx="
                                + f(current.getViewX()));
        }
    }

    private void followRide(FirstScene current, Surfer surfer)
    {
        final SurferRides rides = surfer.getRides();
        final Optional<TakeOff> take = rides.getTakeOff();
        if (take.isPresent() != takeOff)
        {
            takeOff = take.isPresent();
            if (takeOff)
            {
                final TakeOff t = take.get();
                rig.event("takeoff",
                          "start foam=" + t.isFoam() + " swell=" + t.isSwell() + " height=" + f(t.getWave().getHeight()));
            }
            else
            {
                rig.event("takeoff",
                          "end " + rides.getLastTakeOff().map(Enum::name).orElse("?")
                                     + " miss="
                                     + rides.getLastMiss().map(Enum::name).orElse("-"));
            }
        }
        final Optional<Ride> ride = rides.getRide();
        if (ride.isPresent() != riding)
        {
            riding = ride.isPresent();
            if (riding)
            {
                final Ride r = ride.get();
                rig.event("ride",
                          "start kind=" + r.getKind()
                                  + " side="
                                  + r.getSide()
                                  + " height="
                                  + f(r.getWave().getHeight())
                                  + " x="
                                  + f(r.getX()));
            }
        }
        if (ride.isPresent())
        {
            final Ride r = ride.get();
            if (!r.getOffer().equals(offer))
            {
                offer = r.getOffer();
                offer.ifPresent(o -> rig.event("offer", o.name()));
            }
            if (!r.getManoeuvre().equals(move))
            {
                move = r.getManoeuvre();
                move.ifPresent(m -> rig.event("move", m.name()));
            }
        }
        else
        {
            offer = Optional.empty();
            move = Optional.empty();
        }
        final List<RideRecord> all = rides.getRecords();
        if (all.size() != records)
        {
            records = all.size();
            if (!all.isEmpty())
            {
                final RideRecord done = all.getLast();
                final StringBuilder moves = new StringBuilder();
                done.manoeuvres().forEach(m -> moves.append(m.manoeuvre()).append(':').append(f(m.quality())).append(' '));
                rig.event("ride",
                          "end " + done.end()
                                  + " seconds="
                                  + f(done.duration())
                                  + " length="
                                  + f(done.length())
                                  + " top="
                                  + f(done.topSpeed())
                                  + " height="
                                  + f(done.height())
                                  + " side="
                                  + done.side()
                                  + " moves="
                                  + moves.toString().trim());
            }
        }
    }

    private void followOthers(FirstScene current)
    {
        final List<Other> others = current.getPlayer().getOthers().getAll();
        for (final Other other : others)
        {
            final OtherCry cry = other.getBubble().getCry().orElse(null);
            if (cry != cries.get(other))
            {
                cries.put(other, cry);
                if (cry != null)
                {
                    rig.event("cry", cry + " x=" + f(other.getX()) + " y=" + f(other.getY()));
                }
            }
            final OtherState otherState = other.getState();
            if (otherState != states.get(other))
            {
                states.put(other, otherState);
                if (otherState == OtherState.RIDING || otherState == OtherState.FALLEN)
                {
                    rig.event("other", otherState + " x=" + f(other.getX()) + " y=" + f(other.getY()));
                }
            }
        }
        final Optional<OtherEvent> event = current.getPlayer().getOthers().getMemory().getLast(3.0);
        if (!event.equals(lastEvent))
        {
            lastEvent = event;
            event.ifPresent(e -> rig.event("others", e.name()));
        }
        final OtherCry mine = current.getPlayer().getOthers().getBubble().getCry().orElse(null);
        if (mine != cries.get(null))
        {
            cries.put(null, mine);
            if (mine != null)
            {
                rig.event("cry", "PLAYER " + mine);
            }
        }
    }
}
