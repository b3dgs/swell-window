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

/**
 * The numbers of the sum-up of a session (REQ-18). The page, its animated score and its few seconds were asked by the
 * owner on 2026-12-26; the numbers are PROPOSED.
 */
final class ReportTuning
{
    /** Time from the start of the page to its first number, in seconds: the picture comes back from the dark. */
    static final double CARD_START = 0.25;
    /** Time from a large number to the next one, in seconds. */
    static final double CARD_PITCH = 0.35;
    /** Time a large number takes to count up, in seconds. */
    static final double CARD_SECONDS = 0.55;
    /** Time a card takes to rise to its place, in seconds. */
    static final double RISE_SECONDS = 0.15;
    /** How far under its place a card starts, in pixels. */
    static final int RISE = 24;
    /** Time a large number stays larger once it is complete, in seconds. */
    static final double POP_SECONDS = 0.14;
    /** Time of the first of the other numbers, in seconds. */
    static final double FACT_START = 1.35;
    /** Time from a manoeuvre to the next one, in seconds. */
    static final double MOVE_PITCH = 0.06;
    /** Time of the first skill, in seconds. */
    static final double GAIN_START = 1.6;
    /** Time from a skill to the next one, in seconds. */
    static final double GAIN_PITCH = 0.08;
    /** Time a skill takes to count up and to fill, in seconds. */
    static final double GAIN_SECONDS = 0.45;
    /** Time the page waits once its last number is complete, before its button comes, in seconds. */
    static final double READY_SECONDS = 0.15;
    /** Time the pieces of a flourish fall, in seconds. */
    static final double SPARK_SECONDS = 1.8;
    /** Part of a skill that a point of experience is: a hundred of them for one percent. */
    static final double POINT = 0.0001;

    /**
     * Private constructor.
     */
    private ReportTuning()
    {
        throw new UnsupportedOperationException();
    }
}
