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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenCue;

/**
 * Test what the interface tells by a sound in the whole game, from the menu to the pause of a session.
 */
final class PlayCuesTest
{
    /** The game. */
    private final PlayRobot robot = new PlayRobot();
    /** What was told. */
    private final List<ScreenCue> told = new ArrayList<>();

    /**
     * Listen to the interface.
     */
    @BeforeEach
    void listen()
    {
        robot.play.setCues(told::add);
    }

    /**
     * Release the game.
     */
    @AfterEach
    void close()
    {
        robot.close();
    }

    /**
     * Take what was told since the last time.
     * 
     * @return What was told, in order.
     */
    private List<ScreenCue> take()
    {
        final List<ScreenCue> taken = List.copyOf(told);
        told.clear();
        return taken;
    }

    /**
     * Test that a move, a choice, a value changed and the way back are told once each, that a button that is off
     * refuses, and that nothing is told without the player.
     */
    @Test
    void testScreens()
    {
        robot.step(Game.RATE);
        assertEquals(List.of(), take());
        robot.press(Key.DOWN);
        assertEquals(List.of(ScreenCue.MOVE), take());
        robot.press(Key.ENTER);
        assertEquals(List.of(ScreenCue.CHOOSE), take());
        robot.press(Key.UP);
        assertEquals(List.of(ScreenCue.MOVE), take());
        robot.press(Key.RIGHT);
        assertEquals(List.of(ScreenCue.CHOOSE), take());
        robot.press(Key.ESCAPE);
        assertEquals(List.of(ScreenCue.CHOOSE), take());
        robot.click("continue");
        assertEquals(List.of(ScreenCue.REFUSE), take());
    }

    /**
     * Test the shop: a price over the money refuses, a purchase has its own sound, and buying again refuses.
     */
    @Test
    void testShop()
    {
        robot.click("new-game");
        robot.flow.ask(FlowMove.SHOP);
        robot.step(1);
        take();
        robot.click(ScreenTexts.kindId(Board.LONGBOARD));
        assertEquals(ScreenCue.REFUSE, take().get(0));
        robot.click("shelf-leash");
        robot.click(ScreenTexts.kindId(Leash.BASIC));
        take();
        robot.point("buy");
        robot.step(1);
        take();
        robot.click("buy");
        assertEquals(List.of(ScreenCue.BUY), take());
        robot.click("buy");
        assertEquals(List.of(ScreenCue.REFUSE), take());
    }

    /**
     * Test the pause of a session: asked by the player it is told, asked by the system it is not.
     */
    @Test
    void testPause()
    {
        robot.surf(Slot.DAWN);
        robot.step(10);
        take();
        robot.press(Key.ESCAPE);
        assertEquals(List.of(ScreenCue.CHOOSE), take());
        robot.press(Key.DOWN);
        assertEquals(List.of(ScreenCue.MOVE), take());
        robot.press(Key.ESCAPE);
        assertEquals(List.of(ScreenCue.CHOOSE), take());
        robot.play.pause();
        robot.step(5);
        assertEquals(List.of(), take());
    }
}
