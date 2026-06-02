package com.podigua.janitor.property;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class CleanProperty {
    private SimpleStringProperty id;
    private SimpleStringProperty name;
    private SimpleStringProperty path;
    private ObservableList<String> includes;
    private ObservableList<String> excludes;

    public SimpleStringProperty idProperty() {
        if (this.id == null) {
            this.id = new SimpleStringProperty();
        }
        return this.id;
    }

    public SimpleStringProperty nameProperty() {
        if (this.name == null) {
            this.name = new SimpleStringProperty();
        }
        return this.name;
    }

    public SimpleStringProperty pathProperty() {
        if (this.path == null) {
            this.path = new SimpleStringProperty();
        }
        return this.path;
    }

    public void setId(String id) {
        this.idProperty().set(id);
    }

    public String getId() {
        return this.idProperty().get();
    }

    public void setName(String name) {
        this.nameProperty().set(name);
    }

    public String getName() {
        return this.nameProperty().get();
    }

    public void setPath(String path) {
        this.pathProperty().set(path);
    }

    public String getPath() {
        return this.pathProperty().get();
    }

    public final ObservableList<String> getIncludes() {
        return includesProperty();
    }

    public final void setIncludes(List<String> includes) {
        this.includesProperty().clear();
        this.includesProperty().addAll(includes);
    }

    public final ObservableList<String> includesProperty() {
        if (includes == null) {
            includes = FXCollections.observableArrayList();
        }
        return includes;
    }

    public final ObservableList<String> getExcludes() {
        return excludesProperty();
    }

    public final void setExcludes(List<String> excludes) {
        this.excludesProperty().clear();
        this.excludesProperty().addAll(excludes);
    }

    public final ObservableList<String> excludesProperty() {
        if (excludes == null) {
            excludes = FXCollections.observableArrayList();
        }
        return excludes;
    }
}
