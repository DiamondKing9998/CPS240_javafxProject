package com.dynamicformbuilder;

import com.dynamicformbuilder.elements.ChoiceElement;
import com.dynamicformbuilder.elements.FormElement;
import com.dynamicformbuilder.elements.NumberElement;
import com.dynamicformbuilder.elements.TextElement;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a form config file (see json_configs/2025reefscape.json) into a {@link Form}.
 * Throws IOException for unreadable or malformed JSON and
 * IllegalArgumentException for JSON that does not describe a valid form.
 */
public final class jsonParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private jsonParser() {}

    public static Form parse(Path file) throws IOException {

        JsonNode root = MAPPER.readTree(file.toFile());
        if (root == null || !root.isObject()) {
            throw new IllegalArgumentException(file.getFileName() + ": top level must be a JSON object");
        }

        List<FormPage> pages = new ArrayList<>();
        JsonNode pageNodes = root.path("pages");
        for (int p = 0; p < pageNodes.size(); p++) {

            JsonNode pageNode = pageNodes.get(p);
            List<FormElement> elements = new ArrayList<>();
            JsonNode elementNodes = pageNode.path("elements");
            for (int e = 0; e < elementNodes.size(); e++) {

                try {
                    elements.add(parseElement(elementNodes.get(e)));
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException(
                            "Page " + (p + 1) + ", element " + (e + 1) + ": " + ex.getMessage(), ex);
                }

            }

            pages.add(new FormPage(pageNode.path("title").asText(""), elements));

        }

        return new Form(root.path("title").asText(""), root.path("description").asText(""), pages);

    }

    private static FormElement parseElement(JsonNode node) {

        String id = node.path("id").asText(null);
        String label = node.path("label").asText("");
        boolean required = node.path("required").asBoolean(false);
        String type = node.path("type").asText("");

        return switch (type) {

            case "text" -> new TextElement(id, label, required, node.path("placeholder").asText(""));

            case "number" -> new NumberElement(id, label, required,
                    readNumber(node, "min", Double.NEGATIVE_INFINITY),
                    readNumber(node, "max", Double.POSITIVE_INFINITY));

            case "choice" -> {
                List<String> options = new ArrayList<>();
                node.path("options").forEach(option -> options.add(option.asText()));
                yield new ChoiceElement(id, label, required, options, node.path("multiple").asBoolean(false));
            }

            default -> throw new IllegalArgumentException("Unknown element type \"" + type + "\"");

        };

    }

    private static double readNumber(JsonNode node, String key, double fallback) {

        JsonNode value = node.get(key);
        if (value == null || value.isNull()) return fallback;
        if (!value.isNumber()) {
            throw new IllegalArgumentException("\"" + key + "\" must be a number");
        }
        return value.asDouble();

    }

}
