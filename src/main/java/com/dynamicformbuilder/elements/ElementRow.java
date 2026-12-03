package com.dynamicformbuilder.elements;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class ElementRow extends VBox {

    private static final String ERROR_BORDER = "-fx-border-color: #ff5252; -fx-border-width: 2;";

    private final FormElement element;
    private final ElementControl control;
    private final Label errorLabel = new Label();

    public ElementRow(FormElement element, ElementControl control) {

        super(4);
        this.element = element;
        this.control = control;

        Label label = new Label(element.getLabel() + (element.isRequired() ? " *" : ""));
        label.setFont(Font.font("Berlin Sans FB Bold", 18));
        label.setTextFill(Color.WHITE);

        errorLabel.setFont(Font.font("Berlin Sans FB Bold", 14));
        errorLabel.setStyle("-fx-text-fill: #ff8a80;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        getChildren().addAll(label, control.getNode(), errorLabel);
        setMaxWidth(600);

    }

    public FormElement getElement() { return element; }
    public Object getValue() { return control.getValue(); }
    public void setValue(Object value) { control.setValue(value); }

    public void showError(String message) {

        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        control.getNode().setStyle(ERROR_BORDER);

    }

    public void clearError() {

        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        control.getNode().setStyle("");

    }

}