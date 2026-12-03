package com.dynamicformbuilder.elements;

import java.util.Collection;
import java.util.List;

public class ChoiceElement extends FormElement {

    private final List<String> options;
    private final boolean multipleSelection;

    public ChoiceElement(String id, String label, boolean required, List<String> options, boolean multipleSelection) {

        super(id, label, required);
        this.options = options == null ? List.of() : List.copyOf(options);
        this.multipleSelection = multipleSelection;

    }

    public List<String> getOptions() { return options; }
    public boolean isMultipleSelection() { return multipleSelection; }

    @Override
    public boolean validate(Object value) {

        if (isEmpty(value)) return super.validate(value);
        if (value instanceof Collection<?> selected) {
            return multipleSelection && options.containsAll(selected);

        }

        return options.contains(value.toString());

    }

    @Override
    protected String invalidValueMessage() {

        return multipleSelection ? "Choose only from the listed options." : "Choose one of the listed options.";

    }

}