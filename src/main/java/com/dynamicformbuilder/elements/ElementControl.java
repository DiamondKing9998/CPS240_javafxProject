package com.dynamicformbuilder.elements;

import javafx.scene.Node;

public interface ElementControl {

    Node getNode();

    Object getValue();

    void setValue(Object value);
}