package com.dynamicformbuilder.elements;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class ChoiceControlFactory extends ElementControlFactory {

    @Override
    protected ElementControl createControl(FormElement element) {

        ChoiceElement choice = (ChoiceElement) element;
        return choice.isMultipleSelection() ? checkboxes(choice) : dropdown(choice);

    }

    private ElementControl dropdown(ChoiceElement choice) {

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(choice.getOptions());
        combo.setMaxWidth(Double.MAX_VALUE);

        return new ElementControl() {

            @Override public Node getNode() { return combo; }
            @Override public Object getValue() { return combo.getValue(); }
            @Override public void setValue(Object value) {
                combo.setValue(value == null ? null : value.toString());

            }

        };

    }

    private ElementControl checkboxes(ChoiceElement choice) {

        VBox box = new VBox(4);
        List<CheckBox> boxes = new ArrayList<>();

        for (String option : choice.getOptions()) {

            CheckBox checkBox = new CheckBox(option);
            checkBox.setTextFill(Color.WHITE);
            boxes.add(checkBox);
            box.getChildren().add(checkBox);

        }

        return new ElementControl() {

            @Override public Node getNode() { return box; }
            @Override public Object getValue() {
                List<String> selected = new ArrayList<>();

                for (CheckBox checkBox : boxes) {

                    if (checkBox.isSelected()) selected.add(checkBox.getText());

                }

                return selected.isEmpty() ? null : selected;

            }

            @Override public void setValue(Object value) {

                Collection<?> selected = (value instanceof Collection<?> c) ? c : List.of();

                for (CheckBox checkBox : boxes) {

                    checkBox.setSelected(selected.contains(checkBox.getText()));

                }

            }

        };

    }

}