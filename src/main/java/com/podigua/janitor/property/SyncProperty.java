package com.podigua.janitor.property;

import com.podigua.janitor.enums.SyncType;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class SyncProperty {
    private SimpleStringProperty id;
    private SimpleStringProperty name;
    private SimpleObjectProperty<SyncType> type;
    private SimpleStringProperty source;
    private SimpleStringProperty target;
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

    public final SyncType getType() {
        return typeProperty().get();
    }

    public final void setType(SyncType value) {
        typeProperty().set(value);
    }

    public final ObjectProperty<SyncType> typeProperty() {
        if (type == null) {
            type = new SimpleObjectProperty<>(SyncType.size_time);
        }
        return type;
    }

    public final String getSource() {
        return sourceProperty().get();
    }

    public final void setSource(String value) {
        sourceProperty().set(value);
    }

    public final StringProperty sourceProperty() {
        if (source == null) {
            source = new SimpleStringProperty();
        }
        return source;
    }

    public final String getTarget() {
        return targetProperty().get();
    }

    public final void setTarget(String value) {
        targetProperty().set(value);
    }

    public final StringProperty targetProperty() {
        if (target == null) {
            target = new SimpleStringProperty();
        }
        return target;
    }
}
