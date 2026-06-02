package com.podigua.janitor.lang;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public record Resources<C,P extends Parent>(FXMLLoader loader, C controller, P parent) {
}
