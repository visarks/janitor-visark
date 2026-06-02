package com.podigua.janitor;

import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

public class State {
    private static final Map<String, Object> STATES = new LinkedHashMap<>();

    public static void stage(Stage stage) {
        STATES.put("stage", stage);
    }

    public static Stage stage() {
        return (Stage) STATES.get("stage");
    }

    public static void args(String[] args) {
        STATES.put("args", args);
    }

    public static String[] args() {
        return (String[]) STATES.get("args");
    }
}
