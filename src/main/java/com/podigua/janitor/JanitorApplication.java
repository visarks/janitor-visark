package com.podigua.janitor;

import com.podigua.janitor.enums.Themes;
import com.podigua.janitor.lang.Resources;
import com.podigua.janitor.property.SettingProperty;
import com.podigua.janitor.store.StoreFactory;
import com.podigua.janitor.utils.Loaders;
import com.podigua.path.Paths;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HeaderBar;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.io.IOException;

public class JanitorApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        State.stage(stage);
        SettingProperty property = StoreFactory.setting().get();
        Application.setUserAgentStylesheet(Themes.of(property.getTheme()).theme().getUserAgentStylesheet());
        HeaderBar header = new HeaderBar();
        Resources<Object, BorderPane> resources = Loaders.loader("/fxml/index.fxml");
        BorderPane border = resources.parent();
        border.setTop(header);
        Scene scene = new Scene(border);
        stage.setScene(scene);
        stage.initStyle(StageStyle.EXTENDED);
        stage.setMaximized(true);
        stage.show();
        new Thread(() -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setInitialDirectory(new File(Paths.desktop()));
        }).start();
    }
}
