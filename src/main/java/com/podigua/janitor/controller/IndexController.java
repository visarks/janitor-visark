package com.podigua.janitor.controller;

import com.podigua.janitor.enums.Themes;
import com.podigua.janitor.lang.Resources;
import com.podigua.janitor.property.SettingProperty;
import com.podigua.janitor.store.StoreFactory;
import com.podigua.janitor.utils.Loaders;
import com.podigua.janitor.utils.Windows;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import java.net.URL;
import java.util.ResourceBundle;

public class IndexController implements Initializable {
    public Button themeButton;
    @FXML
    private BorderPane rootPane;
    private static final FontIcon MOON = new FontIcon(Feather.MOON);
    private static final FontIcon SUN = new FontIcon(Feather.SUN);
    @FXML
    private ToggleGroup group;
    private Stage settings;
    private Parent syncView;
    private Parent cleanView;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        group.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null && oldVal != null) {
                oldVal.setSelected(true);
            }
            if (newVal != null) {
                ToggleButton selected = (ToggleButton) newVal;
                String text = selected.getTooltip().getText();
                switch (text) {
                    case "文件清理" -> showClean();
                    case "文件同步" -> showSync();
                    case "文件监控" -> showMonitor();
                }
            }
        });
        this.settings = Windows.stage("/fxml/setting.fxml");
        SettingProperty property = StoreFactory.setting().get();
        Themes themes = Themes.of(property.getTheme());
         if (themes.light()) {
            themeButton.setGraphic(SUN);
        } else {
            themeButton.setGraphic(MOON);
        }
        showClean();
    }

    private void showClean() {
        if (cleanView == null) {
            Resources<Object, Parent> resources = Loaders.loader("/fxml/clean/index.fxml");
            cleanView = resources.parent();
        }
        rootPane.setCenter(cleanView);
    }

    private void showSync() {
        if (syncView == null) {
            Resources<Object, Parent> resources = Loaders.loader("/fxml/sync/index.fxml");
            syncView = resources.parent();
        }
        rootPane.setCenter(syncView);
    }

    private void showMonitor() {
        rootPane.setCenter(null);
    }

    public void changeTheme(ActionEvent event) {
        SettingProperty property = StoreFactory.setting().get();
        Themes themes = Themes.of(property.getTheme());
        if (themes.light()) {
            themes = Themes.primer_dark;
            themeButton.setGraphic(MOON);
        } else {
            themes = Themes.primer_light;
            themeButton.setGraphic(SUN);
        }
        property.setTheme(themes.name());
        StoreFactory.setting().save(property);
        Application.setUserAgentStylesheet(themes.theme().getUserAgentStylesheet());
    }

    public void showSetting(ActionEvent event) {
        if (!settings.isShowing()) {
            settings.showAndWait();
        }
    }
}
