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
package com.b3dgs.swellwindow.screen.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.career.CareerProgress;
import com.b3dgs.swellwindow.career.CareerReport;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.others.Manners;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCue;

/**
 * Test {@link SumUp}: complete within a few seconds or at a press, its score, and its texts in every language.
 */
final class SumUpTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Longest time until all is there, in seconds. */
    private static final double LONGEST = 4.0;

    /**
     * Create what draws the page.
     * 
     * @param language The language.
     * @return The texts and the pictures.
     */
    private static ScreenArt createArt(String language)
    {
        return new ScreenArt(Game.createResources(),
                             new RecordingBackend(),
                             new ScreenTexts(Strings.load(Game.createResources(), language), new Settings()));
    }

    /**
     * Create the fullest report: every skill rises, a manoeuvre is opened, all is a record and all manoeuvres are done.
     * 
     * @return The report.
     */
    private static CareerReport createFull()
    {
        final Map<Manoeuvre, Integer> moves = new EnumMap<>(Manoeuvre.class);
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            moves.put(manoeuvre, Integer.valueOf(12));
        }
        return new CareerReport(LogScript.count(7199.0, LogScript.ride(3.4, 432.0, 84)),
                                moves,
                                EnumSet.allOf(LogRecord.class),
                                new CareerProgress(Skills.of(0.195), Skills.of(0.31)),
                                false,
                                new Manners(12, 3, 4));
    }

    /**
     * Go on until all is there.
     * 
     * @param page The page.
     * @return The time it took, in seconds.
     */
    private static double complete(SumUp page)
    {
        int steps = 0;
        while (!page.isReady())
        {
            page.update(STEP);
            steps++;
            assertTrue(steps < LONGEST * Game.RATE, "too long");
        }
        return steps * STEP;
    }

    /**
     * Test that the fullest page is complete by itself in less than 4 seconds, that its score only goes up, to the sum
     * of what each skill gained, and that it waits for the player.
     */
    @Test
    void testTime()
    {
        try (ScreenArt art = createArt(Strings.REFERENCE))
        {
            final SumUp page = new SumUp(art, createFull());
            assertEquals(List.of("A session to remember!"), page.getCanvas().getTexts());
            int score = 0;
            while (!page.isReady())
            {
                page.update(STEP);
                assertTrue(page.getScore() >= score);
                score = page.getScore();
            }
            // 11.5 percent for each of the skills, but for the endurance, that is never under 30
            assertEquals(1150 * (Skill.values().length - 1) + 100, score);
            assertTrue(page.getCanvas().getTexts().contains("+" + score));
            assertTrue(page.getCanvas()
                           .getTexts()
                           .containsAll(List.of("Continue", "A new manoeuvre within your reach: Tube!")));
            for (int step = 0; step < 10 * Game.RATE; step++)
            {
                page.update(STEP);
            }
            assertFalse(page.isOver());
            assertEquals(score, page.getScore());
            assertTrue(complete(new SumUp(art, createFull())) > 1.0);
        }
    }

    /**
     * Test that the first press shows all at once, as the page alone does, and that the second one goes on.
     */
    @Test
    void testPress()
    {
        try (ScreenArt art = createArt(Strings.REFERENCE))
        {
            final SumUp whole = new SumUp(art, createFull());
            complete(whole);
            final SumUp page = new SumUp(art, createFull());
            page.update(STEP);
            page.press();
            assertTrue(page.isReady());
            assertFalse(page.isOver());
            assertEquals(whole.getCanvas().getTexts(), page.getCanvas().getTexts());
            page.press();
            assertTrue(page.isOver());
        }
    }

    /**
     * Let a page go on until all is there.
     * 
     * @param art What it is drawn with.
     * @param report The session.
     * @return What was told by a sound, in order.
     */
    private static List<ScreenCue> listen(ScreenArt art, CareerReport report)
    {
        final List<ScreenCue> told = new ArrayList<>();
        final SumUp page = new SumUp(art, report);
        while (!page.isReady())
        {
            page.update(STEP);
            art.takeCue().ifPresent(told::add);
        }
        return told;
    }

    /**
     * Test the sounds: one for each number that starts, one at the end, and that of a purchase for a best only.
     */
    @Test
    void testSounds()
    {
        try (ScreenArt art = createArt(Strings.REFERENCE))
        {
            final List<ScreenCue> best = listen(art, createFull());
            assertEquals(ScreenCue.BUY, best.get(best.size() - 1));
            assertEquals(ReportCards.COUNT + Skill.values().length + 1, best.size());
            assertEquals(List.of(ScreenCue.MOVE, ScreenCue.MOVE, ScreenCue.MOVE, ScreenCue.CHOOSE),
                         listen(art, CareerReport.ofQuick(LogScript.count(90.0), Map.of())));
        }
    }

    /**
     * Test a quick session and one too short: no experience, and a line that says why.
     */
    @Test
    void testNothingKept()
    {
        try (ScreenArt art = createArt(Strings.REFERENCE))
        {
            final LogCount count = LogScript.count(120.0, LogScript.ride(1.0, 50.0, 1));
            final SumUp quick = new SumUp(art, CareerReport.ofQuick(count, Map.of(Manoeuvre.CARVE, Integer.valueOf(1))));
            complete(quick);
            assertEquals(0, quick.getScore());
            final List<String> texts = quick.getCanvas().getTexts();
            assertTrue(texts.containsAll(List.of("Nice session!",
                                                 "5.0 s",
                                                 "Quick session: nothing is kept, it was just for fun!")),
                       texts::toString);
            assertFalse(texts.contains("Experience"));

            final SumUp brief = new SumUp(art,
                                          new CareerReport(LogScript.count(20.0), Map.of(), Set.of(), null, false, Manners.NONE));
            complete(brief);
            assertTrue(brief.getCanvas()
                            .getTexts()
                            .containsAll(List.of("Just a look at the water",
                                                 "-",
                                                 "Less than a minute in the water: the day stays yours.")));
        }
    }

    /**
     * Test that every text fits in its place in each language, on the fullest page and on those without experience.
     * 
     * @param language The language.
     */
    @ParameterizedTest
    @ValueSource(strings =
    {
        "en", "fr", "es", "de", "pt", "it"
    })
    void testLanguages(String language)
    {
        try (ScreenArt art = createArt(language))
        {
            for (final CareerReport report : List.of(createFull(),
                                                     CareerReport.ofQuick(LogScript.count(90.0), Map.of()),
                                                     new CareerReport(LogScript.count(20.0),
                                                                      Map.of(),
                                                                      Set.of(),
                                                                      null,
                                                                      false,
                                                                      Manners.NONE)))
            {
                final SumUp page = new SumUp(art, report);
                while (!page.isReady())
                {
                    page.update(STEP);
                    assertEquals(List.of(), page.getCanvas().getCut());
                }
            }
        }
    }
}
