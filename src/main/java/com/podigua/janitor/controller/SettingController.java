package com.podigua.janitor.controller;

import com.podigua.janitor.enums.Themes;
import com.podigua.janitor.lang.StringUtils;
import com.podigua.janitor.property.SettingProperty;
import com.podigua.janitor.store.StoreFactory;
import javafx.application.Application;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;

import java.net.URL;
import java.util.ResourceBundle;

public class SettingController implements Initializable {
    public ChoiceBox<String> theme;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        themes();
    }

    private void themes() {
        SettingProperty property = StoreFactory.setting().get();
        theme.setValue(Themes.of(property.getTheme()).label());
        theme.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if(StringUtils.isNotEmpty(newValue)){
                Themes themes = Themes.of(newValue);

                property.setTheme(themes.name());
                Application.setUserAgentStylesheet(themes.theme().getUserAgentStylesheet());
                StoreFactory.setting().save(property);
            }
        });
    }
}
