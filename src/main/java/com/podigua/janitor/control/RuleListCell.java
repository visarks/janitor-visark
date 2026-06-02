package com.podigua.janitor.control;

import com.podigua.janitor.utils.Icons;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import org.kordamp.ikonli.javafx.FontIcon;

public class RuleListCell extends ListCell<String> {
    private final ListView<String> listView;
    private final HBox box;
    private final Label label;
    private final FontIcon icon;
    private final TextField field;

    public RuleListCell(ListView<String> listView) {
        this.listView = listView;
        label = new Label();
        icon = Icons.delete(() -> {
            if (!isEmpty()) {
                listView.getItems().remove(getItem());
            }
        });
        field = new TextField();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        box = new HBox(label, spacer, icon);
        box.setAlignment(Pos.CENTER_LEFT);
        setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2 && !isEmpty()) {
                startEdit();
            }
        });
    }

    @Override
    protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setGraphic(null);
        } else {
            label.setText(item);
            field.setText(item);
            setGraphic(box);
        }
    }

    @Override
    public void startEdit() {
        if (!isEditable() || isEmpty()) {
            return;
        }
        super.startEdit();
        field.setOnAction(e -> commitEdit(field.getText()));
        field.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cancelEdit();
            }
        });
        setGraphic(field);
        field.requestFocus();
        field.selectAll();
    }

    @Override
    public void commitEdit(String newValue) {
        super.commitEdit(newValue);
        label.setText(newValue);
        setGraphic(box);
    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        setGraphic(box);
    }
}
