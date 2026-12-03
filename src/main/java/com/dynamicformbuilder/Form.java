package com.dynamicformbuilder;

import java.util.List;

/** A whole form: a title, a description, and one or more pages. */
public class Form {

    private final String title;
    private final String description;
    private final List<FormPage> pages;

    public Form(String title, String description, List<FormPage> pages) {
        if (pages == null || pages.isEmpty()) {
            throw new IllegalArgumentException("A form needs at least one page");
        }
        this.title = title == null ? "" : title;
        this.description = description == null ? "" : description;
        this.pages = List.copyOf(pages);
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<FormPage> getPages() { return pages; }
}
