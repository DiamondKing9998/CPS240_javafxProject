package com.dynamicformbuilder.elements;

import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

public class NumberControlFactory extends ElementControlFactory {

    private static final Pattern NUMBER_TYPING = Pattern.compile("-?\\d*\\.?\\d*");

    @Override
    protected ElementControl createControl(FormElement element) {

        TextField field = new TextField();

        UnaryOperator<TextFormatter.Change> filter =
                change -> NUMBER_TYPING.matcher(change.getControlNewText()).matches() ? change : null;
        field.setTextFormatter(new TextFormatter<String>(filter));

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