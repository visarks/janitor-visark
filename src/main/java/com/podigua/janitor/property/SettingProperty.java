package com.podigua.janitor.property;

import com.podigua.janitor.enums.DeletionMethod;
import com.podigua.janitor.enums.Themes;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SettingProperty {
    private SimpleStringProperty theme;
    private SimpleStringProperty deletion;

    public SettingProperty() {
        this.setTheme(Themes.primer_light.name());
        this.setDeletion(DeletionMethod.direct.name());
    }

    public final String getTheme() {
        return themeProperty().get();
    }

    public final void setTheme(String value) {
        themeProperty().set(value);
    }

    public final StringProperty themeProperty() {
        if (theme == null) {
            theme = new SimpleStringProperty();
        }
        return theme;
    }

    public final String getDeletion() {
        return deletionProperty().get();
    }

    public final void setDeletion(String value) {
        deletionProperty().set(value);
    }

    public final StringProperty deletionProperty() {
        if (deletion == null) {
            deletion = new SimpleStringProperty();
        }
        return deletion;
    }
}
