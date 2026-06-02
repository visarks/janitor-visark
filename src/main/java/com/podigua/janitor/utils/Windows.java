package com.podigua.janitor.utils;

import com.podigua.janitor.State;
import com.podigua.janitor.lang.Resources;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HeaderBar;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Windows {
    public static Stage stage(Parent parent) {
        Stage stage = new Stage();
        HeaderBar header = new HeaderBar();
        BorderPane border = new BorderPane();
        border.setTop(header);
        border.setCenter(parent);
        stage.setScene(new Scene(border));
        stage.setResizable(false);
        stage.setIconified(false);
        stage.setFullScreen(false);
        stage.initStyle(StageStyle.EXTENDED);
        stage.initOwner(State.stage());
        stage.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (KeyCode.ESCAPE == event.getCode()) {
                stage.close();
            }
        });
        parent.requestFocus();
        return stage;
    }

    public static Stage stage(String path) {
        Resources<Object, Parent> resources = Loaders.loader(path);
        return stage(resources.parent());
    }
}
