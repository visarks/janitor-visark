package com.podigua.janitor.control;

import atlantafx.base.controls.Tile;
import com.podigua.janitor.property.CleanProperty;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseEvent;
import javafx.util.Callback;

public class CleanPropertyCellFactory implements Callback<ListView<CleanProperty>, ListCell<CleanProperty>> {
    private final ContextMenu contextMenu;

    public CleanPropertyCellFactory(ContextMenu contextMenu) {
        this.contextMenu = contextMenu;
    }

    @Override
    public ListCell<CleanProperty> call(ListView<CleanProperty> param) {
        ListCell<CleanProperty> cell = new ListCell<>() {
            private Tile tile;

            @Override
            protected void updateItem(CleanProperty item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null && !empty) {
                    if (tile == null) {
                        tile = new Tile();
                        tile.setContextMenu(contextMenu);
                    }
                    tile.setTitle(item.getName());
                    tile.setDescription(item.getPath());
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
