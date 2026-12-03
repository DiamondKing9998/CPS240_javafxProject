package com.dynamicformbuilder.elements;

import javafx.scene.Node;
import javafx.scene.control.TextField;

public class TextControlFactory extends ElementControlFactory {

    @Override
    protected ElementControl createControl(FormElement element) {

        TextElement text = (TextElement) element;
        TextField field = new TextField();
        field.setPromptText(text.getPlaceholder());

        return new ElementControl() {

            @Override public Node getNode() { return field; }
            @Override public Object getValue() {

                String entered = field.getText();
                return (entered == null || entered.isBlank()) ? null : entered.trim();

            }

            @Override public void setValue(Object value) {

                field.setText(value == null ? "" : value.toString());

            }

        };

    }

}