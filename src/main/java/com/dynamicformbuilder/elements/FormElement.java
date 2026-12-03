package com.dynamicformbuilder.elements;

public abstract class FormElement {

    private final String id;
    private final String label;
    private final boolean required;

    protected FormElement(String id, String label, boolean required) {

        if (id == null || id.isBlank()) {

            throw new IllegalArgumentException("A form element needs a non-empty id");

        }

        this.id = id;
        this.label = label == null ? "" : label;
        this.required = required;

    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public boolean isRequired() { return required; }

    protected static boolean isEmpty(Object value) {

        if (value == null) return true;
        if (value instanceof CharSequence text) return text.toString().isBlank();
        if (value instanceof java.util.Collection<?> collection) return collection.isEmpty();
        return false;

    }

    public boolean validate(Object value) {

        return !(required && isEmpty(value));

    }

    public final String getErrorMessage(Object value) {

        if (validate(value)) return null;
        return isEmpty(value) ? "This field is required." : invalidValueMessage();

    }

    protected String invalidValueMessage() {

        return "Invalid value.";

    }

}