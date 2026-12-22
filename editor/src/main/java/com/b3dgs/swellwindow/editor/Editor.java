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
package com.b3dgs.swellwindow.editor;

import com.b3dgs.lionengine.editor.EditorExtension;
import com.b3dgs.lionengine.editor.EditorRegistry;
import com.b3dgs.lionengine.editor.EngineExtension;
import com.b3dgs.lionengine.editor.swing.SwingLauncher;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.Controls;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.Tuning;

/**
 * The editor launcher of the game: the desktop editor of the engine, its window or its command line, with the
 * extension of the engine and this one, which gives the resource root of the game ({@link Game#RESOURCES}), its
 * actions ({@link Controls#ACTIONS}) and its playtest hook ({@link FirstScenePlaytest}). Register here what the game
 * adds: its actions, trait factories and formats.
 */
public final class Editor implements EditorExtension
{
    /** The auto-tiling rules of the beach terrains, in the game resources. */
    private static final ResourceKey BEACH_RULES = new ResourceKey("tiles/beach-terrains.json");
    /** Number of tiles of the beach tileset the rules name: 64 columns by 44 rows of the generated sheet. */
    private static final int BEACH_TILES = 64 * 44;

    /**
     * Open the editor window on the data folders given, or on none, when a display is there; otherwise run a command
     * of the editor with the extension of the game, then exit with its code.
     * 
     * @param args The data folders of the window, or the command ({@code validate}, {@code serve}, {@code playtest},
     *            {@code help}...) and its arguments.
     */
    public static void main(String[] args) // CHECKSTYLE IGNORE LINE: TrailingComment|UncommentedMain
    {
        SwingLauncher.run(args, new EngineExtension(), new Editor());
    }

    /**
     * Create the extension of the game.
     */
    public Editor()
    {
        super();
    }

    @Override
    public void register(EditorRegistry registry)
    {
        registry.addRoot(Game.RESOURCES);
        registry.addTileCount(BEACH_RULES, BEACH_TILES);
        Controls.ACTIONS.forEach(registry::addAction);
        registry.setLogicalFrame(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);
        registry.setPlaytest(new FirstScenePlaytest());
    }
}
