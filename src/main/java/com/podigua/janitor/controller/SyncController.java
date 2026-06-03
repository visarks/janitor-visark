package com.podigua.janitor.controller;

import atlantafx.base.theme.Styles;
import com.podigua.janitor.control.SyncPropertyCellFactory;
import com.podigua.janitor.lang.Resources;
import com.podigua.janitor.lang.StringUtils;
import com.podigua.janitor.property.SyncProperty;
import com.podigua.janitor.store.StoreFactory;
import com.podigua.janitor.utils.Loaders;
import com.podigua.janitor.utils.Windows;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.kordamp.ikonli.fluentui.FluentUiFilledAL;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class SyncController implements Initializable {
    public ListView<SyncProperty> properties;
    @FXML
    private TreeTableView treeTableView;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label log;
    private Resources<SyncFormController, Parent> formResource;
    private Stage formStage;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        List<SyncProperty> items = StoreFactory.sync().getAll();

        this.properties.getItems().addAll(items);
        ContextMenu menu = new ContextMenu();
        menu.getItems().addAll(edit(), deleteIcon());
        properties.getSelectionModel().selectFirst();
        properties.setCellFactory(new SyncPropertyCellFactory(menu));
    }
    private MenuItem edit() {
        FontIcon icon = new FontIcon(FluentUiFilledAL.DOCUMENT_EDIT_20);
        icon.getStyleClass().add(Styles.BUTTON_ICON);
        MenuItem item = new MenuItem("编辑", icon);
        item.setOnAction(event -> {
            SyncProperty property = properties.getSelectionModel().getSelectedItem();
            if (property != null) {
                showFormDialog(property);
            }
        });
        return item;
    }

    private MenuItem deleteIcon() {
        FontIcon deleteIcon = new FontIcon(FluentUiFilledAL.DELETE_48);
        deleteIcon.getStyleClass().addAll(Styles.DANGER, Styles.BUTTON_ICON);
        MenuItem result = new MenuItem("删除", deleteIcon);
        result.setOnAction(event -> {
            SyncProperty property = properties.getSelectionModel().getSelectedItem();
            if (property != null) {
                this.properties.getSelectionModel().selectPrevious();
                this.properties.getItems().remove(property);
                StoreFactory.sync().delete(property);
            }
        });
        return result;
    }
    public void addConfig(ActionEvent event) {
        showFormDialog(new SyncProperty());
    }

    private void showFormDialog(SyncProperty property) {
        if (formResource == null) {
            formResource = Loaders.loader("/fxml/sync/components/form.fxml");
            formStage = Windows.stage(formResource.parent());
        }
        SyncFormController controller = formResource.controller();
        controller.setProperty(property);
        controller.setOnChange(this::onPropertyChange);
        if (!formStage.isShowing()) {
            formStage.showAndWait();
        }
    }

    private void onPropertyChange(SyncProperty property) {
        if (StringUtils.isEmpty(property.getId())) {
            property.setId(StringUtils.uuid());
            this.properties.getItems().add(property);
        }
        this.properties.getSelectionModel().select(property);
        StoreFactory.sync().save(property);
    }

    public void start(ActionEvent event) {

    }

    public void stop(ActionEvent event) {

    }

    @FXML
    private void sync(ActionEvent event) {

    }
}
