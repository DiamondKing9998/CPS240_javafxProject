package com.dynamicformbuilder;

import com.dynamicformbuilder.elements.FormElement;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class FormSession {

    private final Form form;
    private final Map<String, Object> answers = new HashMap<>();
    private int currentPage = 0;

    public FormSession(Form form) {

        if (form == null) throw new IllegalArgumentException("form cannot be null");
        this.form = form;

    }

    //Pages

    public Form getForm() { return form; }
    public int getCurrentPageIndex() { return currentPage; }
    public FormPage getCurrentPage() { return form.getPages().get(currentPage); }
    public int getPageCount() { return form.getPages().size(); }
    public boolean isFirstPage() { return currentPage == 0; }
    public boolean isLastPage() { return currentPage == getPageCount() - 1; }

    public void goToNext() {

        if (!isLastPage()) currentPage++;

    }

    public void goToPrevious() {

        if (!isFirstPage()) currentPage--;

    }

    public void goToPage(int index) {

        if (index < 0 || index >= getPageCount()) {

            throw new IndexOutOfBoundsException("No page " + index + " (form has " + getPageCount() + ")");

        }

        currentPage = index;

    }

    //Ans

    public void setAnswer(String elementId, Object value) {

        if (value == null) answers.remove(elementId);
        else answers.put(elementId, value);

    }

    public Object getAnswer(String elementId) { return answers.get(elementId); }

    public Map<String, Object> getAnswers() {

        return Collections.unmodifiableMap(new HashMap<>(answers));

    }

    //Valid?

    public Map<String, String> validatePage(int index) {

        Map<String, String> errors = new LinkedHashMap<>();
        for (FormElement element : form.getPages().get(index).getElements()) {

            String message = element.getErrorMessage(answers.get(element.getId()));
            if (message != null) errors.put(element.getId(), message);

        }

        return errors;

    }

    public Map<String, String> validateCurrentPage() {

        return validatePage(currentPage);

    }

        public int firstInvalidPage() {

        for (int i = 0; i < getPageCount(); i++) {

            if (!validatePage(i).isEmpty()) return i;

        }

        return -1;

    }

}