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
package com.b3dgs.swellwindow.common;

/**
 * The prices of the surf shop (REQ-11), beside the numbers of {@link Tuning}, whose file is full. All are in units of
 * the currency of the game and PROPOSED by the screens run of 2026-12-23: a new game has {@link Tuning#CAREER_MONEY}
 * and a day at work pays {@link Tuning#CAREER_PAY}, so that the cheapest pieces are there at once and the dearest take
 * a week of work more.
 */
public final class ShopTuning
{
    /** Price of the shortboard (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_SHORTBOARD = 550;
    /** Price of the fish (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_FISH = 480;
    /** Price of the hybrid (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_HYBRID = 520;
    /** Price of the funboard, that a new game has (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_FUNBOARD = 450;
    /** Price of the egg (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_EGG = 500;
    /** Price of the longboard (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_LONGBOARD = 800;
    /** Price of the gun (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_GUN = 700;
    /** Price of the soft top, the board of the beginners (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_SOFT_TOP = 250;
    /** Price of the retro (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_RETRO = 600;

    /** Price of the 2/2 mm suit (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_SUIT_2_2 = 120;
    /** Price of the 3/2 mm suit (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_SUIT_3_2 = 180;
    /** Price of the 4/3 mm suit (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_SUIT_4_3 = 240;
    /** Price of the 5/4 mm suit (REQ-11; added by the screens run, PROPOSED). */
    static final int PRICE_SUIT_5_4 = 320;

    /**
     * Private constructor.
     */
    private ShopTuning()
    {
        throw new UnsupportedOperationException();
    }
}
