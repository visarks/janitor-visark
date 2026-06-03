package com.podigua.janitor.control;

import atlantafx.base.controls.Tile;
import com.podigua.janitor.property.SyncProperty;
import com.podigua.path.Paths;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;

import java.io.File;
import java.nio.file.Path;

public class SyncPropertyCellFactory implements Callback<ListView<SyncProperty>, ListCell<SyncProperty>> {
    private final ContextMenu contextMenu;
    private final Path home;
    public SyncPropertyCellFactory(ContextMenu contextMenu) {
        this.contextMenu = contextMenu;
        this.home= new File(Paths.home()).toPath();;
    }

    @Override
    public ListCell<SyncProperty> call(ListView<SyncProperty> param) {
        ListCell<SyncProperty> cell = new ListCell<>() {
            private Tile tile;

            @Override
            protected void updateItem(SyncProperty item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null && !empty) {
                    if (tile == null) {
                        tile = new Tile();
                        tile.setContextMenu(contextMenu);
                    }
                    tile.setTitle(item.getName());
                    String source = home.relativize(new File(item.getSource()).toPath()).toString();
                    String target = home.relativize(new File(item.getTarget()).toPath()).toString();
                    tile.setDescription(source + "<>" + target);
                    setGraphic(tile);
                } else {
                    setGraphic(null);
                    setContextMenu(null);
                }
            }
        };
        cell.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (!cell.isEmpty()) {
                param.getSelectionModel().select(cell.getItem());
            }
        });
        return cell;
    }
}
