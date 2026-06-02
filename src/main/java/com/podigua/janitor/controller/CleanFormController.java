package com.podigua.janitor.controller;

import com.podigua.janitor.control.RuleCellFactory;
import com.podigua.janitor.lang.StringUtils;
import com.podigua.janitor.property.CleanProperty;
import com.podigua.path.Paths;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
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

public class CleanFormController implements Initializable {
    @FXML
    private TextField exclude;
    @FXML
    private ListView<String> excludes;
    @FXML
    private TextField include;
    @FXML
    private ListView<String> includes;
    @FXML
    private TextField folder;
    @FXML
    private TextField name;
    private Consumer<CleanProperty> consumer;
    private CleanProperty property;
    private DirectoryChooser chooser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        includes.setCellFactory(new RuleCellFactory());
        excludes.setCellFactory(new RuleCellFactory());
    }

    public void setProperty(CleanProperty property) {
        this.property = property;
        this.folder.setText(property.getPath());
        this.name.setText(property.getName());
        this.includes.getItems().clear();
        this.includes.getItems().addAll(property.getIncludes());
        this.excludes.getItems().clear();
        this.excludes.getItems().addAll(property.getExcludes());
    }

    public void onSelectFolder(MouseEvent event) {
        if (chooser == null) {
            chooser = new DirectoryChooser();
            chooser.setTitle("选择");
        }

        if (StringUtils.isNotEmpty(folder.getText())) {
            chooser.setInitialDirectory(new File(folder.getText()));
        } else {
            chooser.setInitialDirectory(new File(Paths.desktop()));
        }
        File selected = chooser.showDialog(folder.getScene().getWindow());
        if (selected != null) {
            if (StringUtils.isEmpty(name.getText())) {
                name.setText(selected.getName());
            }
            folder.setText(selected.getAbsolutePath());
        }
    }

    public void onCancel(ActionEvent event) {
        close();
    }

    private void close() {
        Stage window = (Stage) this.folder.getScene().getWindow();
        window.close();
    }

    public void onSave(ActionEvent event) {
        if (StringUtils.isEmpty(folder.getText())) {
            return;
        }
        if (StringUtils.isEmpty(name.getText())) {
            return;
        }
        if (property != null && consumer != null) {
            property.setName(name.getText());
            property.setPath(folder.getText());
            property.getIncludes().clear();
            property.getIncludes().addAll(includes.getItems());
            property.getExcludes().clear();
            property.getExcludes().addAll(excludes.getItems());
            consumer.accept(property);
        }
        close();
    }

    public void setOnChange(Consumer<CleanProperty> consumer) {
        this.consumer = consumer;
    }

    public void onIncludeKeyReleased(KeyEvent event) {
        if (KeyCode.ENTER.equals(event.getCode())) {
            if (StringUtils.isNotEmpty(include.getText())) {
                this.includes.getItems().add(include.getText());
            }
            this.include.clear();
        }
    }

    public void onExcludeKeyReleased(KeyEvent event) {
        if (KeyCode.ENTER.equals(event.getCode())) {
            if (StringUtils.isNotEmpty(exclude.getText())) {
                this.excludes.getItems().add(exclude.getText());
            }
            this.exclude.clear();
        }
    }
}
