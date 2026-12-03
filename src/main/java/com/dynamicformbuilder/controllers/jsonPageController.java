package com.dynamicformbuilder.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.dynamicformbuilder.Form;
import com.dynamicformbuilder.FormPage;
import com.dynamicformbuilder.FormSession;
import com.dynamicformbuilder.PrimaryWindow;
import com.dynamicformbuilder.SampleForm;
import com.dynamicformbuilder.SceneDataStore;
import com.dynamicformbuilder.jsonParser;
import com.dynamicformbuilder.elements.ElementControlFactory;
import com.dynamicformbuilder.elements.ElementRow;
import com.dynamicformbuilder.elements.FormElement;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class jsonPageController {

    public static final String FORM_KEY = "currentForm";
    public static final String ANSWERS_KEY = "currentAnswers";
    public static final String SELECTED_JSON_KEY = "selectedJsonPath";

    @FXML private Label jsonFormName;
    @FXML private ScrollPane formScrollPane;
    @FXML private VBox formLayoutVBOX;
    @FXML private Label pageIndicatorLabel;
    @FXML private Button next_Button;
    @FXML private Button previous_Button;

    private FormSession session;
    private final List<ElementRow> rows = new ArrayList<>();

    @FXML
    public void initialize() {

        Form form = loadSelectedForm();

        session = new FormSession(form);
        jsonFormName.setText(form.getTitle());
        showPage();

    }

    /**
     * Loads the JSON config chosen on the setup page. Falls back to the sample form
     * when no file was chosen, the file is missing, or the file is empty.
     */
    private Form loadSelectedForm() {

        Object stored = SceneDataStore.getInstance().getValue(SELECTED_JSON_KEY);
        if (!(stored instanceof Path path) || !Files.isRegularFile(path)) {

            return SampleForm.create();

        }

        try {

            if (Files.readString(path).isBlank()) {

                return SampleForm.create();

            }

            return jsonParser.parse(path);

        }

        catch (IOException | IllegalArgumentException e) {

            System.err.println("Could not load " + path.getFileName() + ", showing sample form: " + e.getMessage());
            return SampleForm.create();

        }

    }

    //Navigation

    @FXML
void nextButtonClick(ActionEvent event) {
    
    saveCurrentAnswers();

    Map<String, String> errors = session.validateCurrentPage();
    if (!errors.isEmpty()) {

        showErrors(errors);
        return;

    }

    if (!session.isLastPage()) {

        session.goToNext();
        showPage();
        return;

    }

    int badPage = session.firstInvalidPage();
    if (badPage != -1) {

        session.goToPage(badPage);
        showPage();
        showErrors(session.validateCurrentPage());
        return;

    }

    SceneDataStore.getInstance().setValue(FORM_KEY, session.getForm());
    SceneDataStore.getInstance().setValue(ANSWERS_KEY, session.getAnswers());
    PrimaryWindow.switchScene("DataConfirmation.fxml");

}

    @FXML
    void previousButtonClick(ActionEvent event) {

        saveCurrentAnswers();
        session.goToPrevious();
        showPage();

    }

    //Page Build

    private void showPage() {

        FormPage page = session.getCurrentPage();

        formLayoutVBOX.getChildren().clear();
        rows.clear();

        Label pageTitle = new Label(page.getTitle());
        pageTitle.setFont(Font.font("Berlin Sans FB Bold", 30));
        pageTitle.setTextFill(Color.GOLD);
        formLayoutVBOX.getChildren().add(pageTitle);

        Form form = session.getForm();
        if (session.isFirstPage() && !form.getDescription().isBlank()) {

            Label description = new Label(form.getDescription());
            description.setFont(Font.font("Berlin Sans FB", 16));
            description.setTextFill(Color.WHITE);
            description.setWrapText(true);
            formLayoutVBOX.getChildren().add(description);

        }

        for (FormElement element : page.getElements()) {

            ElementRow row = ElementControlFactory.forElement(element).createRow(element);
            row.setValue(session.getAnswer(element.getId()));   // restore earlier answer
            rows.add(row);
            formLayoutVBOX.getChildren().add(row);

        }

        pageIndicatorLabel.setText("Page " + (session.getCurrentPageIndex() + 1) + " of " + session.getPageCount());
        previous_Button.setDisable(session.isFirstPage());
        next_Button.setText(session.isLastPage() ? "Finish" : "Next");
        formScrollPane.setVvalue(0);

    }

    private void saveCurrentAnswers() {

        for (ElementRow row : rows) {

            session.setAnswer(row.getElement().getId(), row.getValue());

        }

    }

    private void showErrors(Map<String, String> errors) {

        ElementRow firstBad = null;
        for (ElementRow row : rows) {

            String message = errors.get(row.getElement().getId());
            if (message == null) {

                row.clearError();

            }
            
            else {

                row.showError(message);
                if (firstBad == null) firstBad = row;

            }

        }

        if (firstBad != null) scrollTo(firstBad);

    }

    private void scrollTo(ElementRow row) {

        Platform.runLater(() -> {

            double scrollable = formLayoutVBOX.getHeight() - formScrollPane.getViewportBounds().getHeight();
            if (scrollable <= 0) return;
            double target = row.getBoundsInParent().getMinY() / scrollable;
            formScrollPane.setVvalue(Math.max(0, Math.min(1, target)));

        });

    }

}