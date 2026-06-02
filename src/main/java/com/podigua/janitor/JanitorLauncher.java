package com.podigua.janitor;

import com.podigua.path.Paths;
import javafx.application.Application;

public class JanitorLauncher {
    static void main(String[] args) {
        State.args(args);
        Paths.identifier("com.podigua.janitor");
        System.setProperty("LOG_PATH", Paths.appLog());
        Application.launch(JanitorApplication.class, args);
    }
}
