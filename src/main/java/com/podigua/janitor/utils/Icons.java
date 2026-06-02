package com.podigua.janitor.utils;

import atlantafx.base.theme.Styles;
import org.kordamp.ikonli.javafx.FontIcon;

public class Icons {
    public static FontIcon delete(Runnable runnable) {
        FontIcon result = new FontIcon("fltfal-delete-24");
        result.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.DANGER);
        result.setOnMouseClicked(e -> {
            if (runnable != null) {
                runnable.run();
            }
        });
        return result;
    }

    public static FontIcon play() {
        FontIcon result = new FontIcon("fltfmz-play-24");
        return result;
    }

    public static FontIcon stop() {
        FontIcon result = new FontIcon("fltfmz-stop-24");
        return result;
    }
}
