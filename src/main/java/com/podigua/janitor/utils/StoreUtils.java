package com.podigua.janitor.utils;

import tools.jackson.core.type.TypeReference;

import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

public class StoreUtils {
    public static <T> List<T> readValues(Path path, TypeReference<T> reference) {
        if (!Files.exists(path)) {
            return Collections.emptyList();
        }
        try (FileInputStream stream = new FileInputStream(path.toFile())) {
            return BeanUtils.readValues(stream, reference);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public static <T> T readValue(Path path, TypeReference<T> reference) {
        if (!Files.exists(path)) {
            return null;
        }
        try (FileInputStream stream = new FileInputStream(path.toFile())) {
            return BeanUtils.readValue(stream, reference);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void save(Path path, Object value) {
        try (BufferedOutputStream stream = new BufferedOutputStream(new FileOutputStream(path.toFile()))) {
            String pretty = BeanUtils.pretty(value);
            stream.write(pretty.getBytes(StandardCharsets.UTF_8));
            stream.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
