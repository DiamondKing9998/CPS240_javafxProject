package com.dynamicformbuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

        Object stored = SceneDataStore.getInstance().getValue(FORM_KEY);
        Form form = (stored instanceof Form f) ? f : SampleForm.create();

        session = new FormSession(form);
        jsonFormName.setText(form.getTitle());
        showPage();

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