package com.podigua.janitor.utils;

import com.podigua.janitor.enums.DeletionMethod;
import com.podigua.janitor.property.SettingProperty;
import com.podigua.janitor.store.StoreFactory;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public class FileUtils {
    private final static Desktop DESKTOP = Desktop.getDesktop();
    private final static Boolean MOVE_TO_TRASH = DESKTOP.isSupported(Desktop.Action.MOVE_TO_TRASH);

    public static void delete(File file) {
        if (file.exists()) {
            SettingProperty property = StoreFactory.setting().get();
            DeletionMethod method = DeletionMethod.valueOf(property.getDeletion());
            if (MOVE_TO_TRASH && DeletionMethod.trash.equals(method)) {
                DESKTOP.moveToTrash(file);
            } else {
                try {
                    Files.walk(file.toPath()).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
