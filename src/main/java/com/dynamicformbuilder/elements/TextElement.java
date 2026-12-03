package com.dynamicformbuilder.elements;

/** A free-text entry field. */
public class TextElement extends FormElement {

    private final String placeholder;

    public TextElement(String id, String label, boolean required, String placeholder) {
        super(id, label, required);
        this.placeholder = placeholder == null ? "" : placeholder;
    }

    public String getPlaceholder() { return placeholder; }
}
