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
package com.b3dgs.swellwindow.body;

import com.b3dgs.swellwindow.common.Check;

/**
 * The two energies of the surfer (REQ-17), in the difficulty of the session (REQ-16).
 * 
 * <p>
 * The burst is for the short hard efforts: the presses of the sprint, those for a wave, the jump on the feet, the
 * manoeuvres. It is empty after a few seconds of them and full again a few seconds later. Empty, a press does nothing
 * until some is back. The endurance is for all the rest: the slow paddling, the waves, the cold, the ride. It comes
 * back at rest. Empty, the surfer is exhausted, which ends the session ({@code PlaySession}), until
 * {@link EnergyTuning#ENERGY_BACK} of it is back.
 * </p>
 * 
 * <p>
 * Each has a mark, its highest value of the moment, that goes down with the time in the water and with what is spent.
 * </p>
 * 
 * <p>
 * The {@link Breath} is apart: in its danger zone the endurance falls fast, and its mark as in a tumble.
 * </p>
 */
public final class Energy
{
    /** Seconds in a minute. */
    private static final double SECONDS_PER_MINUTE = 60.0;

    /** The endurance. */
    private final EnergyTank endurance;
    /** The burst. */
    private final EnergyTank burst;
    /** The breath. */
    private final Breath breath;
    /** The difficulty. */
    private final Difficulty difficulty;
    /** The skills, that the efforts train. */
    private final Training training;
    /** The time since the last press that counted, in seconds. */
    private double calm = EnergyTuning.BURST_PAUSE_SECONDS;

    /**
     * Create the default energies, {@link EnergyTuning#ENERGY_TANK} filled at {@link EnergyTuning#ENERGY_FORM}, in the
     * real difficulty.
     */
    public Energy()
    {
        this(EnergyTuning.ENERGY_TANK, EnergyTuning.ENERGY_FORM);
    }

    /**
     * Create the energies in the real difficulty.
     * 
     * @param size The size of the endurance, in points.
     * @param form The part of both filled at the start, the form of the surfer, from over 0 to 1.
     * @throws IllegalArgumentException If the size is not over zero, or the form out of its range.
     */
    public Energy(double size, double form)
    {
        this(size, form, Difficulty.REAL);
    }

    /**
     * Create the energies of a surfer with the skills of a new game.
     * 
     * @param size The size of the endurance, in points.
     * @param form The part of both filled at the start, the form of the surfer, from over 0 to 1: their first mark.
     * @param difficulty The difficulty.
     * @throws IllegalArgumentException If the size is not over zero, or the form out of its range.
     */
    public Energy(double size, double form, Difficulty difficulty)
    {
        this(size, form, difficulty, new Training(Skills.INITIAL));
    }

    /**
     * Create the energies.
     * 
     * @param size The size of the endurance, in points.
     * @param form The part of both filled at the start, the form of the surfer, from over 0 to 1: their first mark.
     * @param difficulty The difficulty.
     * @param training The skills of the surfer: the size of its breath, what it pays, and what its efforts train.
     * @throws IllegalArgumentException If the size is not over zero, or the form out of its range.
     */
    public Energy(double size, double form, Difficulty difficulty, Training training)
    {
        super();
        this.difficulty = difficulty;
        this.training = training;
        endurance = new EnergyTank(size, form, 0.0, EnergyTuning.ENERGY_BACK);
        burst = new EnergyTank(EnergyTuning.BURST_TANK, form, EnergyTuning.BURST_FLOOR, EnergyTuning.BURST_BACK);
        breath = new Breath(training.getSkills().getBreath(),
                            difficulty,
                            training.getSkills().getEffort(Skill.DUCK_DIVE));
    }

    /**
     * Spend endurance for an effort, down to nothing. It trains the endurance, the same in both difficulties.
     * 
     * @param points The energy in the real difficulty, in points.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    public void spend(double points)
    {
        if (!isExhausted())
        {
            training.practice(Skill.ENDURANCE, points);
        }
        chill(points);
    }

    /**
     * Lose endurance to the cold, down to nothing: no effort, it trains nothing.
     * 
     * @param points The energy in the real difficulty, in points.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    public void chill(double points)
    {
        endurance.spend(difficulty.getCost() * points, EnergyTuning.ENERGY_WEAR);
    }

    /**
     * Spend the endurance of a tumble, which lowers its mark more.
     * 
     * @param points The energy in the real difficulty, in points.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    public void tumble(double points)
    {
        endurance.spend(difficulty.getCost() * points, EnergyTuning.ENERGY_WEAR_TUMBLE);
    }

    /**
     * Spend some burst for a press, if there is any.
     * 
     * @param points The energy in the real difficulty, in points.
     * @return <code>true</code> if the press counts, <code>false</code> with an empty burst or for an exhausted surfer.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    public boolean press(double points)
    {
        final boolean counted = !burst.isEmpty() && !isExhausted();
        if (counted)
        {
            burst.spend(difficulty.getCost() * points, EnergyTuning.BURST_WEAR);
            calm = 0.0;
        }
        return counted;
    }

    /**
     * Spend some burst for a manoeuvre, down to nothing.
     * 
     * @param points The energy in the real difficulty, in points, 0 for no manoeuvre.
     * @throws IllegalArgumentException If the energy is negative or not finite.
     */
    public void exert(double points)
    {
        if (Check.positive(points, "points") > 0.0)
        {
            burst.spend(difficulty.getCost() * points, EnergyTuning.BURST_WEAR);
            calm = 0.0;
        }
    }

    /**
     * Go on for a step: what the state gives back, then what the time in the water takes from the marks, then what the
     * danger zone of the breath takes.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param state The state of the surfer.
     * @param cold <code>true</code> if the surfer is too cold to get any endurance back.
     */
    public void update(double stepSeconds, SurferState state, boolean cold)
    {
        final double rest = stepSeconds * difficulty.getRest();
        if (!cold)
        {
            endurance.recover(rest * getEnduranceBack(state));
        }
        calm += stepSeconds;
        if (calm >= EnergyTuning.BURST_PAUSE_SECONDS)
        {
            burst.recover(rest * getBurstBack(state));
        }
        if (state.isInWater())
        {
            final double wear = difficulty.getCost() * stepSeconds / SECONDS_PER_MINUTE;
            endurance.wear(wear * EnergyTuning.ENERGY_WEAR_MINUTE * endurance.getSize());
            burst.wear(wear * EnergyTuning.BURST_WEAR_MINUTE * burst.getSize());
        }
        breath.update(stepSeconds, state);
        if (state.isPassing())
        {
            training.practice(Skill.BREATH, stepSeconds);
        }
        if (breath.isDanger())
        {
            tumble(stepSeconds * BreathTuning.BREATH_DRAIN);
        }
    }

    /**
     * Get the endurance that comes back in a state.
     * 
     * @param state The state.
     * @return The energy, in points per second, 0 without any rest.
     */
    private static double getEnduranceBack(SurferState state)
    {
        return switch (state)
        {
            case FLOATING -> EnergyTuning.ENERGY_FLOAT;
            case STANDING -> EnergyTuning.ENERGY_STAND;
            case WALKING -> EnergyTuning.ENERGY_WALK;
            default -> 0.0;
        };
    }

    /**
     * Get the burst that comes back in a state.
     * 
     * @param state The state.
     * @return The energy, in points per second, 0 in a broken wave.
     */
    private static double getBurstBack(SurferState state)
    {
        final double back;
        if (state.isPassing())
        {
            back = 0.0;
        }
        else if (state == SurferState.FLOATING || state.isOnFeet())
        {
            back = EnergyTuning.BURST_REST;
        }
        else if (state == SurferState.RIDING)
        {
            back = EnergyTuning.BURST_RIDE;
        }
        else
        {
            back = EnergyTuning.BURST_EASY;
        }
        return back;
    }

    /**
     * Get the endurance.
     * 
     * @return The endurance, to read only.
     */
    public EnergyTank getEndurance()
    {
        return endurance;
    }

    /**
     * Get the burst.
     * 
     * @return The burst, to read only.
     */
    public EnergyTank getBurst()
    {
        return burst;
    }

    /**
     * Get the burst left for the manoeuvres.
     * 
     * @return The energy in the real difficulty, in points: what {@link #exert(double)} can spend.
     */
    public double getReady()
    {
        return burst.getLevel() / difficulty.getCost();
    }

    /**
     * Get the breath.
     * 
     * @return The breath.
     */
    public Breath getBreath()
    {
        return breath;
    }

    /**
     * Get the skills of the surfer, and what they learn.
     * 
     * @return The training of the session.
     */
    public Training getTraining()
    {
        return training;
    }

    /**
     * Get the difficulty.
     * 
     * @return The difficulty.
     */
    public Difficulty getDifficulty()
    {
        return difficulty;
    }

    /**
     * Get how tired the surfer is: the empty part of its endurance.
     * 
     * @return The part, from 0 for a full tank to 1 for an empty one.
     */
    public double getFatigue()
    {
        return 1.0 - endurance.getLevel() / endurance.getSize();
    }

    /**
     * Check if the surfer is exhausted, from an empty endurance until {@link EnergyTuning#ENERGY_BACK} of it is back.
     * 
     * @return <code>true</code> if exhausted, <code>false</code> else.
     */
    public boolean isExhausted()
    {
        return endurance.isEmpty();
    }
}
