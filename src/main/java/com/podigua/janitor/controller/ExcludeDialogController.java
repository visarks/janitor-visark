package com.podigua.janitor.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.ResourceBundle;

public class ExcludeDialogController implements Initializable {

    @FXML
    private TextField inputField;
    @FXML
    private ListView<String> ruleList;

    private ObservableList<String> rules;
    private ObservableList<String> originalRules;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ruleList.setCellFactory(l -> new RuleCell());
    }

    public void setRules(ObservableList<String> rules) {
        this.originalRules = rules;
        this.rules = FXCollections.observableArrayList(rules);
        ruleList.setItems(this.rules);
    }

    @FXML
    private void addRule(ActionEvent event) {
        String rule = inputField.getText().trim();
        if (!rule.isEmpty() && !rules.contains(rule)) {
            rules.add(rule);
            inputField.clear();
            inputField.requestFocus();
        }
    }

    public ObservableList<String> getRules() {
        return rules;
    }

    private class RuleCell extends ListCell<String> {
        private final HBox root = new HBox(8);
        private final Label label = new Label();
        private final TextField editField = new TextField();
        private final Button deleteBtn = new Button();

        public RuleCell() {
            super();
            deleteBtn.setGraphic(new FontIcon(Feather.TRASH_2));
            deleteBtn.setStyle("-fx-background-color: transparent;");
            deleteBtn.setPrefSize(24, 24);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox.setHgrow(editField, Priority.ALWAYS);
            editField.setVisible(false);
            editField.setManaged(false);
            root.getChildren().addAll(label, editField, spacer, deleteBtn);
            root.setAlignment(Pos.CENTER_LEFT);
            root.setPadding(new javafx.geometry.Insets(4, 8, 4, 8));

            // 双击编辑
            root.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && getItem() != null) {
                    startEdit();
                }
            });

            editField.setOnAction(e -> commitEdit(editField.getText()));
            editField.focusedProperty().addListener((obs, old, focused) -> {
                if (!focused && isEditing()) {
                    commitEdit(editField.getText());
                }
            });

            deleteBtn.setOnAction(e -> {
                if (getItem() != null) {
                    rules.remove(getItem());
                }
            });
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                label.setText(item);
                editField.setText(item);
                label.setVisible(!isEditing());
                label.setManaged(!isEditing());
                editField.setVisible(isEditing());
                editField.setManaged(isEditing());
                setText(null);
                setGraphic(root);
            }
        }

        @Override
        public void startEdit() {
            super.startEdit();
            label.setVisible(false);
            label.setManaged(false);
            editField.setVisible(true);
            editField.setManaged(true);
            editField.requestFocus();
            editField.selectAll();
        }

        @Override
        public void commitEdit(String newValue) {
            super.commitEdit(newValue);
            int index = getIndex();
            if (index >= 0 && index < rules.size() && newValue != null && !newValue.trim().isEmpty()) {
                rules.set(index, newValue.trim());
            }
            label.setVisible(true);
            label.setManaged(true);
            editField.setVisible(false);
            editField.setManaged(false);
        }

        @Override
        public void cancelEdit() {
            super.cancelEdit();
            label.setVisible(true);
            label.setManaged(true);
            editField.setVisible(false);
            editField.setManaged(false);
        }
    }
}
