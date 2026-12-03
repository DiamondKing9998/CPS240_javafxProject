package com.dynamicformbuilder;

import com.dynamicformbuilder.elements.ChoiceElement;
import com.dynamicformbuilder.elements.NumberElement;
import com.dynamicformbuilder.elements.TextElement;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class FormModelTest {

    @Test
    void requiredTextRejectsBlank() {
        TextElement e = new TextElement("n", "Name", true, "");
        assertFalse(e.validate(null));
        assertFalse(e.validate("  "));
        assertTrue(e.validate("Bob"));
    }

    @Test
    void optionalElementAllowsEmpty() {
        assertTrue(new TextElement("n", "Name", false, "").validate(""));
    }

    @Test
    void numberChecksRangeAndFormat() {
        NumberElement e = new NumberElement("t", "Team", true, 1, 99999);
        assertTrue(e.validate("254"));
        assertTrue(e.validate(3.0));
        assertFalse(e.validate("0"));
        assertFalse(e.validate("abc"));
        assertFalse(e.validate(""));
    }

    @Test
    void choiceChecksOptions() {
        ChoiceElement single = new ChoiceElement("c", "C", true, List.of("A", "B"), false);
        assertTrue(single.validate("A"));
        assertFalse(single.validate("Z"));
        assertFalse(single.validate(List.of("A")));

        ChoiceElement multi = new ChoiceElement("c", "C", false, List.of("A", "B"), true);
        assertTrue(multi.validate(List.of("A", "B")));
        assertTrue(multi.validate(List.of()));
        assertFalse(multi.validate(List.of("A", "Q")));
    }

    @Test
    void invalidConstructionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Form("t", "d", List.of()));
        assertThrows(IllegalArgumentException.class, () -> new TextElement("", "l", false, ""));
        assertThrows(IllegalArgumentException.class, () -> new NumberElement("i", "l", false, 5, 1));
    }

    @Test
    void sampleFormHasThreePages() {
        assertEquals(3, SampleForm.create().getPages().size());
    }
}
