package com.podigua.janitor.sync;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class FileCompareNode {
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty sourcePath = new SimpleStringProperty();
    private final StringProperty targetPath = new SimpleStringProperty();
    private final StringProperty sourceSize = new SimpleStringProperty();
    private final StringProperty targetSize = new SimpleStringProperty();
    private boolean directory;
    private int depth;
    private FileNodeStatus status = FileNodeStatus.SAME;
    private final ObservableList<FileCompareNode> children = FXCollections.observableArrayList();

    public FileCompareNode(String name, String sourcePath, String targetPath, boolean directory, int depth) {
        this.name.set(name);
        this.sourcePath.set(sourcePath);
        this.targetPath.set(targetPath);
        this.directory = directory;
        this.depth = depth;
    }

    public static FileCompareNode blank(int depth) {
        FileCompareNode node = new FileCompareNode("", "", "", false, depth);
        node.status = FileNodeStatus.BLANK;
        return node;
    }

    public boolean isBlank() { return status == FileNodeStatus.BLANK; }

    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    public String getSourcePath() { return sourcePath.get(); }
    public void setSourcePath(String value) { sourcePath.set(value); }
    public StringProperty sourcePathProperty() { return sourcePath; }

    public String getTargetPath() { return targetPath.get(); }
    public void setTargetPath(String value) { targetPath.set(value); }
    public StringProperty targetPathProperty() { return targetPath; }

    public String getSourceSize() { return sourceSize.get(); }
    public void setSourceSize(String value) { sourceSize.set(value); }
    public StringProperty sourceSizeProperty() { return sourceSize; }

    public String getTargetSize() { return targetSize.get(); }
    public void setTargetSize(String value) { targetSize.set(value); }
    public StringProperty targetSizeProperty() { return targetSize; }

    public boolean isDirectory() { return directory; }
    public int getDepth() { return depth; }

    public FileNodeStatus getStatus() { return status; }
    public void setStatus(FileNodeStatus value) { status = value; }

    public ObservableList<FileCompareNode> getChildren() { return children; }
}
