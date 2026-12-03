package com.dynamicformbuilder.controllers;

import com.dynamicformbuilder.Form;
import com.dynamicformbuilder.FormPage;
import com.dynamicformbuilder.PrimaryWindow;
import com.dynamicformbuilder.SceneDataStore;
import com.dynamicformbuilder.elements.FormElement;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class DataConfirmationController {

    public static class tableDataTemplate {
        private final StringProperty dataName;
        private final StringProperty dataValue;

        public tableDataTemplate(String dataName, String dataValue) {
            this.dataName = new SimpleStringProperty(dataName);
            this.dataValue = new SimpleStringProperty(dataValue);
        }

        public StringProperty dataNameProperty() { return dataName; }
        public StringProperty dataValueProperty() { return dataValue; }

        public String getDataName() { return dataName.get(); }
        public String getDataValue() { return dataValue.get(); }
    }

    @FXML
    private TableView<tableDataTemplate> setup_TableView;
    @FXML
    private Button backToSetup_Button;
    @FXML
    private Button viewQRCode_Button;

    @FXML
public void initialize() {
    
    SceneDataStore store = SceneDataStore.getInstance();

    TableColumn<tableDataTemplate, String> setupNameColumn = new TableColumn<>("Description");
    setupNameColumn.setCellValueFactory(new PropertyValueFactory<>("dataName"));
    TableColumn<tableDataTemplate, String> setupValueColumn = new TableColumn<>("Value");
    setupValueColumn.setCellValueFactory(new PropertyValueFactory<>("dataValue"));
    setupNameColumn.setResizable(true);
    setupValueColumn.setResizable(true);

    ObservableList<tableDataTemplate> setupData = FXCollections.observableArrayList();
    Object storedForm = store.getValue(jsonPageController.FORM_KEY);
    Object storedAnswers = store.getValue(jsonPageController.ANSWERS_KEY);
    if (storedForm instanceof Form form && storedAnswers instanceof Map<?, ?> answers) {

        for (FormPage page : form.getPages()) {

            for (FormElement element : page.getElements()) {

                setupData.add(new tableDataTemplate(
                        element.getLabel(), displayValue(answers.get(element.getId()))));

            }

        }

    }

    setup_TableView.getColumns().clear();
    setup_TableView.getColumns().addAll(setupNameColumn, setupValueColumn);
    Platform.runLater(() -> {

        setup_TableView.setItems(setupData);
        setup_TableView.refresh();

    });

}

private static String displayValue(Object value) {

    if (value == null) return "";
    if (value instanceof Collection<?> items) {

        return items.stream().map(String::valueOf).collect(Collectors.joining(", "));

    }

    return value.toString();

}

    @FXML
    void backToSetupButtonClick(ActionEvent event) {
        PrimaryWindow.switchScene("Setup.fxml");
    }

    @FXML
    void viewQRCodeButtonClick(ActionEvent event) {
        SceneDataStore finalizationStore = SceneDataStore.getInstance();

        String matchNumber = stringValue(finalizationStore, "matchNumber");
        String startingColorAndPosition = stringValue(finalizationStore, "startingColorAndPosition");

        // One tab-separated row of the Setup fields, ready to paste into a spreadsheet
        String qrCodeScannedDataEntry = "\t" + String.join("\t",
                stringValue(finalizationStore, "scouterName"),
                stringValue(finalizationStore, "teamNumber"),
                matchNumber,
                startingColorAndPosition,
                yesNo(finalizationStore, "preloadedCoral"));

        String qrCodeFileName = "qrcode_M" + matchNumber + "_" + startingColorAndPosition + ".png";
        String qrCodeLocationDirectory = "dynamicformbuilder/qr_codes/" + qrCodeFileName;
        System.out.println("Your data reads: " + qrCodeScannedDataEntry);

        PrimaryWindow.generateQRcode(qrCodeScannedDataEntry, qrCodeFileName, qrCodeLocationDirectory, 505, 505);

        PrimaryWindow.switchScene("QRCode.fxml");
    }

    // Returns the stored value as a string, or "" if the field was never filled in
    private static String stringValue(SceneDataStore store, String key) {
        Object value = store.getValue(key);
        return value == null ? "" : value.toString();
    }

    // Returns "Yes" or "No" for a checkbox value (unset counts as "No")
    private static String yesNo(SceneDataStore store, String key) {
        return Boolean.TRUE.equals(store.getValue(key)) ? "Yes" : "No";
    }

}
