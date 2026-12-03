module com.dynamicformbuilder {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires com.google.zxing;
    requires com.google.zxing.javase;
    requires com.fasterxml.jackson.databind;

    opens com.dynamicformbuilder to javafx.fxml;
    opens com.dynamicformbuilder.controllers to javafx.fxml;

    exports com.dynamicformbuilder;
    exports com.dynamicformbuilder.controllers;
    exports com.dynamicformbuilder.elements;
}