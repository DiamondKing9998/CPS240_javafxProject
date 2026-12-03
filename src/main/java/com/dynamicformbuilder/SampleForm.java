package com.dynamicformbuilder;

import com.dynamicformbuilder.elements.ChoiceElement;
import com.dynamicformbuilder.elements.NumberElement;
import com.dynamicformbuilder.elements.TextElement;

import java.util.List;

/**
 * Hand-built form used to test the page layout before the JSON parser exists.
 * Delete once FormParser can load real files.
 */
public final class SampleForm {

    private SampleForm() {}

    public static Form create() {
        FormPage info = new FormPage("Match Info", List.of(
                new TextElement("scouterName", "Scouter Name", true, "Your name"),
                new NumberElement("teamNumber", "Team Number", true, 1, 99999),
                new NumberElement("matchNumber", "Match Number", true, 1, 200)));

        FormPage auto = new FormPage("Autonomous", List.of(
                new ChoiceElement("startPos", "Starting Position",
                        true, List.of("Left", "Center", "Right"), false),
                new ChoiceElement("autoActions", "Autonomous Actions",
                        false, List.of("Left Starting Zone", "Scored Game Piece", "Picked Up Game Piece"), true)));

        FormPage notes = new FormPage("Notes", List.of(
                new TextElement("comments", "Comments", false, "Anything else worth noting?")));

        return new Form("Sample Scouting Form", "Layout test form", List.of(info, auto, notes));
    }
}
