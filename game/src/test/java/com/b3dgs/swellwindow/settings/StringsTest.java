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
package com.b3dgs.swellwindow.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.StringTableBuilder;
import com.b3dgs.lionengine.graphics.PixelBuffer;
import com.b3dgs.lionengine.graphics.PngDecoder;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.resources.StringTableLoader;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link Strings} and the strings files of every language.
 */
final class StringsTest
{
    /** A sign of a French text beside a space that may break the line. */
    private static final Pattern FRENCH_SPACE = Pattern.compile(" [:;!?%»]|« ");
    /** A placeholder: an argument <code>{0}</code> to <code>{9}</code> or the count <code>{n}</code>. */
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{|\\}\\}|\\{([0-9n])\\}");
    /** Width of a cell of the font, in pixels. */
    private static final int FONT_WIDTH = 8;
    /** Height of a cell of the font, in pixels. */
    private static final int FONT_HEIGHT = 12;
    /** Counts that reach every plural form of the languages of the game. */
    private static final long[] COUNTS =
    {
        0L, 1L, 2L, 5L, 21L, 100L, 1_000_000L
    };

    /**
     * Load the file of a language alone, without fallback.
     * 
     * @param language The language.
     * @return The texts of the file.
     */
    private static StringTable loadFile(String language)
    {
        return new StringTableLoader(Game.createResources()).load(Strings.key(language));
    }

    /**
     * Get every form of a text: the text, or each plural form.
     * 
     * @param table The texts.
     * @param key The key.
     * @return The forms.
     */
    private static List<String> forms(StringTable table, String key)
    {
        final List<String> forms = new ArrayList<>();
        if (table.isPlural(key))
        {
            for (final long count : COUNTS)
            {
                forms.add(table.getPlural(key, count));
            }
        }
        else
        {
            forms.add(table.get(key));
        }
        return forms;
    }

    /**
     * Get the placeholders of every form of a text.
     * 
     * @param table The texts.
     * @param key The key.
     * @return The placeholders, without the escaped braces.
     */
    private static Set<String> placeholders(StringTable table, String key)
    {
        final Set<String> found = new TreeSet<>();
        for (final String form : forms(table, key))
        {
            final Matcher matcher = PLACEHOLDER.matcher(form);
            while (matcher.find())
            {
                if (matcher.group(1) != null)
                {
                    found.add(matcher.group());
                }
            }
        }
        return found;
    }

    /**
     * Get the problems of a translation against the reference: keys and placeholders.
     * 
     * @param reference The reference texts.
     * @param table The translated texts.
     * @return The problems, empty when the translation matches.
     */
    private static List<String> compare(StringTable reference, StringTable table)
    {
        final List<String> problems = new ArrayList<>();
        if (!new TreeSet<>(reference.getKeys()).equals(new TreeSet<>(table.getKeys())))
        {
            problems.add(table.getLanguage() + " keys " + table.getKeys() + " instead of " + reference.getKeys());
        }
        for (final String key : reference.getKeys())
        {
            if (table.has(key) && !placeholders(reference, key).equals(placeholders(table, key)))
            {
                problems.add(table.getLanguage() + " placeholders of " + key + " " + placeholders(table, key));
            }
        }
        return problems;
    }

    /**
     * Get the characters of a table the font lacks.
     * 
     * @param table The texts.
     * @return The missing characters, with their key.
     */
    private static List<String> missingCharacters(StringTable table)
    {
        final List<String> missing = new ArrayList<>();
        for (final String key : table.getKeys())
        {
            for (final String form : forms(table, key))
            {
                form.codePoints()
                    .filter(c -> (Strings.FONT_CHARACTERS + Strings.NO_BREAK).indexOf(c) < 0)
                    .forEach(c -> missing.add(table.getLanguage() + " " + key + " U+" + Integer.toHexString(c)));
            }
        }
        return missing;
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        final Constructor<Strings> constructor = Strings.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                                                                 constructor::newInstance);
        assertInstanceOf(UnsupportedOperationException.class, exception.getCause());
    }

    /**
     * Test that every language file has the keys and the placeholders of the reference, and its own language.
     */
    @Test
    void testSameKeysAndPlaceholders()
    {
        final StringTable reference = loadFile(Strings.REFERENCE);
        assertTrue(reference.has(Strings.TITLE));
        for (final String language : Strings.LANGUAGES)
        {
            final StringTable table = loadFile(language);

            assertEquals(language, table.getLanguage());
            assertEquals(List.of(), compare(reference, table));
        }
    }

    /**
     * Test that the comparison sees a missing key and a different placeholder.
     */
    @Test
    void testCompareDetectsDifferences()
    {
        final StringTable reference = new StringTableBuilder("en").put("a", "Score {0}").put("b", "B").build();
        final StringTable placeholder = new StringTableBuilder("fr").put("a", "Score {1} {{0}}").put("b", "B").build();
        final StringTable key = new StringTableBuilder("de").put("a", "Punkte {0}").build();

        assertEquals(1, compare(reference, placeholder).size());
        assertEquals(1, compare(reference, key).size());
    }

    /**
     * Test that the font has every character of every text, each character once.
     */
    @Test
    void testFontHasEveryCharacter()
    {
        for (final String language : Strings.LANGUAGES)
        {
            assertEquals(List.of(), missingCharacters(loadFile(language)));
        }
        assertEquals(Strings.FONT_CHARACTERS.length(), Strings.FONT_CHARACTERS.chars().distinct().count());
        final StringTable table = new StringTableBuilder("en").put("a", "\u4e2d").build();
        assertEquals(List.of("en a U+4e2d"), missingCharacters(table));
    }

    /**
     * Test the language choice and the fallback on the reference.
     */
    @Test
    void testLoad()
    {
        final Resources resources = Game.createResources();
        final String title = Strings.load(resources, Strings.REFERENCE).get(Strings.TITLE);

        assertEquals(title, Strings.load(resources, "fr").get(Strings.TITLE));
        assertEquals(Strings.REFERENCE, Strings.load(resources, "xx").getLanguage());
        assertNotEquals("", title);
    }

    /**
     * Test that the French never leaves alone, at the start of a line, a sign that takes a space before it.
     */
    @Test
    void testFrenchSpaces()
    {
        final StringTable table = loadFile("fr");
        for (final String key : table.getKeys())
        {
            for (final String form : forms(table, key))
            {
                assertFalse(FRENCH_SPACE.matcher(form).find(), key + ": " + form);
            }
        }
        assertEquals("{0}\u00a0: {1}", table.get("shop.price"));
    }

    /**
     * Test that the font sheet has one cell per character, drawn unless it is the space, and none beyond, where
     * the space no line breaks at has its cell.
     * 
     * @throws IOException If the font cannot be read.
     */
    @Test
    void testFontSheet() throws IOException
    {
        final PixelBuffer sheet;
        try (InputStream input = Game.createResources().open(new ResourceKey("fonts/font.png")))
        {
            sheet = new PngDecoder().decode(input);
        }
        final int columns = sheet.getWidth() / FONT_WIDTH;
        final int count = Strings.FONT_CHARACTERS.length();
        assertEquals(0, sheet.getWidth() % FONT_WIDTH);
        assertEquals((count + columns - 1) / columns * FONT_HEIGHT, sheet.getHeight());
        for (int cell = 0; cell < columns * (sheet.getHeight() / FONT_HEIGHT); cell++)
        {
            boolean drawn = false;
            for (int pixel = 0; pixel < FONT_WIDTH * FONT_HEIGHT; pixel++)
            {
                drawn |= sheet.getPixel(cell % columns * FONT_WIDTH + pixel % FONT_WIDTH,
                                        cell / columns * FONT_HEIGHT + pixel / FONT_WIDTH) >>> 24 != 0;
            }
            assertEquals(cell < count && Strings.FONT_CHARACTERS.charAt(cell) != ' ', drawn, "cell " + cell);
        }
        assertTrue(count % columns > 0, "no empty cell for the space no line breaks at");
    }
}
