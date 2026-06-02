package com.podigua.janitor.sync;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.UUID;

public class SyncConfig {
    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty sourcePath = new SimpleStringProperty();
    private final StringProperty targetPath = new SimpleStringProperty();
    private final StringProperty syncType = new SimpleStringProperty("size_and_time");
    private final ObservableList<String> excludeRules = FXCollections.observableArrayList();

    public SyncConfig() {
        this.id.set(UUID.randomUUID().toString());
    }

    public SyncConfig(String name, String sourcePath, String targetPath) {
        this();
        this.name.set(name);
        this.sourcePath.set(sourcePath);
        this.targetPath.set(targetPath);
    }

    public String getId() { return id.get(); }
    public void setId(String value) { id.set(value); }
    public StringProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    public String getSourcePath() { return sourcePath.get(); }
    public void setSourcePath(String value) { sourcePath.set(value); }
    public StringProperty sourcePathProperty() { return sourcePath; }

    public String getTargetPath() { return targetPath.get(); }
    public void setTargetPath(String value) { targetPath.set(value); }
    public StringProperty targetPathProperty() { return targetPath; }

    public String getSyncType() { return syncType.get(); }
    public void setSyncType(String value) { syncType.set(value); }
    public StringProperty syncTypeProperty() { return syncType; }

    public ObservableList<String> getExcludeRules() { return excludeRules; }
}
