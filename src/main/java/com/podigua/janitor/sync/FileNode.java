package com.podigua.janitor.sync;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class FileNode {
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty path = new SimpleStringProperty();
    private final StringProperty size = new SimpleStringProperty();
    private final boolean directory;
    private boolean expanded;
    private int depth;
    private FileNodeStatus status = FileNodeStatus.SAME;
    private final ObservableList<FileNode> children = FXCollections.observableArrayList();

    public FileNode(String name, String path, boolean directory, int depth) {
        this.name.set(name);
        this.path.set(path);
        this.directory = directory;
        this.depth = depth;
    }

    public static FileNode blank(int depth) {
        FileNode node = new FileNode("", "", false, depth);
        node.status = FileNodeStatus.BLANK;
        return node;
    }

    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    public String getPath() { return path.get(); }
    public void setPath(String value) { path.set(value); }
    public StringProperty pathProperty() { return path; }

    public String getSize() { return size.get(); }
    public void setSize(String value) { size.set(value); }
    public StringProperty sizeProperty() { return size; }

    public boolean isDirectory() { return directory; }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean value) { expanded = value; }
    public int getDepth() { return depth; }
    public void setDepth(int value) { depth = value; }

    public FileNodeStatus getStatus() { return status; }
    public void setStatus(FileNodeStatus value) { status = value; }

    public ObservableList<FileNode> getChildren() { return children; }

    public boolean isBlank() { return status == FileNodeStatus.BLANK; }
}
