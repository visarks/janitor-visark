package com.podigua.janitor.utils;

import com.podigua.janitor.lang.Resources;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class Loaders {
    private final static Map<Class<?>, Object> CACHE = new ConcurrentHashMap<>();

    public static URL resource(String name) {
        return Loaders.class.getResource(name);
    }

    /**
     * 装载 机
     *
     * @param path 路径
     * @return {@link FXMLLoader}
     */
    public static <C, P extends Parent> Resources<C, P> loader(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(Loaders.resource(path));
            AtomicReference<C> controller = new AtomicReference<>();
            loader.setControllerFactory(clazz -> {
                Object o = CACHE.get(clazz);
                if (o == null) {
                    try {
                        o = clazz.getDeclaredConstructor().newInstance();
                        CACHE.put(clazz, o);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
                controller.set((C) o);
                return o;
            });
            P parent = loader.load();
            return new Resources<>(loader, controller.get(), parent);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
