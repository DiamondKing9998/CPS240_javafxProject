package com.dynamicformbuilder;

import com.dynamicformbuilder.elements.ChoiceElement;
import com.dynamicformbuilder.elements.NumberElement;
import com.dynamicformbuilder.elements.TextElement;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class jsonParserTest {

    private static final Path REEFSCAPE = Path.of("dynamicformbuilder/json_configs/2025reefscape.json");

    @Test
    void parsesReefscapeConfig() throws Exception {
        Form form = jsonParser.parse(REEFSCAPE);

        assertEquals("2025 Reefscape Scouting", form.getTitle());
        assertEquals(4, form.getPages().size());
        assertEquals(5, form.getPages().get(0).getElements().size());
        assertEquals(11, form.getPages().get(1).getElements().size());
        assertEquals(10, form.getPages().get(2).getElements().size());
        assertEquals(4, form.getPages().get(3).getElements().size());

        NumberElement team = (NumberElement) form.getPages().get(0).getElements().get(1);
        assertEquals("teamNumber", team.getId());
        assertEquals(1, team.getMin());
        assertEquals(99999, team.getMax());

        ChoiceElement start = (ChoiceElement) form.getPages().get(0).getElements().get(3);
        assertEquals(6, start.getOptions().size());
        assertFalse(start.isMultipleSelection());

        TextElement comments = (TextElement) form.getPages().get(3).getElements().get(3);
        assertEquals("Any comments of note?", comments.getPlaceholder());
    }

    @Test
    void rejectsUnknownElementType(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("bad.json");
        Files.writeString(file, """
                {"title":"t","pages":[{"title":"p","elements":[{"type":"slider","id":"x"}]}]}
                """);
        assertThrows(IllegalArgumentException.class, () -> jsonParser.parse(file));
    }

    @Test
    void rejectsMinGreaterThanMax(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("bad.json");
        Files.writeString(file, """
                {"title":"t","pages":[{"title":"p","elements":[{"type":"number","id":"x","min":5,"max":1}]}]}
                """);
        assertThrows(IllegalArgumentException.class, () -> jsonParser.parse(file));
    }
}
