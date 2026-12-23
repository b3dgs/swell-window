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
package com.b3dgs.swellwindow.shore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link Terrain}.
 */
final class TerrainTest
{
    /** The largest rules file read, in bytes. */
    private static final int LIMIT = 1 << 20;

    /**
     * Test that the ordinals of the terrains are their numbers in the rules of the tiles.
     */
    @Test
    void testRulesOrder()
    {
        final String name = "tiles/beach-terrains.json";
        final byte[] bytes = Game.createResources().readBytes(new ResourceKey(name), LIMIT);
        final JsonArray terrains = new Configuration(new JsonReader().read(bytes, name).asObject()).getArray("terrains");
        final List<String> expected = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        for (final Terrain terrain : Terrain.values())
        {
            expected.add(new Configuration(terrains.get(terrain.ordinal()).asObject()).getString("name"));
            names.add(terrain.name().toLowerCase(Locale.ROOT).replace('_', '-'));
        }

        assertEquals(expected, names);
    }
}
