package com.podigua.janitor.controller;

import com.podigua.janitor.control.RuleCellFactory;
import com.podigua.janitor.enums.SyncType;
import com.podigua.janitor.lang.StringUtils;
import com.podigua.janitor.property.SyncProperty;
import com.podigua.path.Paths;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class SyncFormController implements Initializable {

    @FXML
    private TextField name;
    @FXML
    private ListView<String> excludes;
    @FXML
    private TextField exclude;
    @FXML
    private ChoiceBox<SyncType> type;
    @FXML
    private TextField source;
    @FXML
    private TextField target;
    private SyncProperty property;
    private DirectoryChooser chooser;

    private Consumer<SyncProperty> consumer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.type.getItems().addAll(SyncType.values());
        excludes.setCellFactory(new RuleCellFactory());
    }


    public void onSelectSourceFolder(MouseEvent event) {
        selectFolder(source);
    }

    public void onSelectTargetFolder(MouseEvent event) {
        selectFolder(target);
    }

    private void selectFolder(TextField field) {
        if (chooser == null) {
            chooser = new DirectoryChooser();
            chooser.setTitle("选择");
        }

        if (StringUtils.isNotEmpty(field.getText())) {
            chooser.setInitialDirectory(new File(field.getText()));
        } else {
            chooser.setInitialDirectory(new File(Paths.desktop()));
        }
        File selected = chooser.showDialog(field.getScene().getWindow());
        if (selected != null) {
            field.setText(selected.getAbsolutePath());
            if (StringUtils.isEmpty(name.getText()) && StringUtils.isNotEmpty(this.source.getText()) && StringUtils.isNotEmpty(this.target.getText())) {
                name.setText(new File(this.source.getText()).getName() + "<->" + new File(this.target.getText()).getName());
            }
        }
    }

    public void setProperty(SyncProperty property) {
        this.property = property;
        this.name.setText(property.getName());
        this.type.setValue(property.getType());
        this.source.setText(property.getSource());
        this.target.setText(property.getTarget());
        this.excludes.getItems().clear();
        this.excludes.getItems().addAll(property.getExcludes());
    }

    public void setOnChange(Consumer<SyncProperty> consumer) {
        this.consumer = consumer;
    }

    public void onExcludeKeyReleased(KeyEvent event) {
        if (KeyCode.ENTER.equals(event.getCode())) {
            if (StringUtils.isNotEmpty(exclude.getText())) {
                this.excludes.getItems().add(exclude.getText());
            }
            this.exclude.clear();
        }
    }

    public void onCancel(ActionEvent event) {
        close();
    }

    public void onSave(ActionEvent event) {
        if (StringUtils.isEmpty(name.getText())) {
            return;
        }
        if (StringUtils.isEmpty(source.getText())) {
            return;
        }
        if (type.getValue() == null) {
            return;
        }
        if (StringUtils.isEmpty(target.getText())) {
            return;
        }
        if (property != null && consumer != null) {
            property.setName(name.getText());
            property.setSource(source.getText());
            property.setTarget(target.getText());
            property.getExcludes().clear();
            property.getExcludes().addAll(excludes.getItems());
            consumer.accept(property);
        }
        close();
    }

    private void close() {
        Stage window = (Stage) this.source.getScene().getWindow();
        window.close();
    }
}
