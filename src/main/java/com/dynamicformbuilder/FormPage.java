package com.dynamicformbuilder;

import com.dynamicformbuilder.elements.FormElement;

import java.util.List;

/** One page of a form: a title and an ordered list of elements. */
public class FormPage {

    private final String title;
    private final List<FormElement> elements;

    public FormPage(String title, List<FormElement> elements) {
        this.title = title == null ? "" : title;
        this.elements = elements == null ? List.of() : List.copyOf(elements);
    }

    public String getTitle() { return title; }
    public List<FormElement> getElements() { return elements; }
}
