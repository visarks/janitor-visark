package com.podigua.janitor.store;

import com.podigua.janitor.property.SettingProperty;
import com.podigua.janitor.utils.StoreUtils;
import com.podigua.path.Paths;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class SettingStore implements Stores<SettingProperty> {
    private final Path PATH = Path.of(Paths.appData(), "setting.json");
    private final AtomicReference<SettingProperty> settings = new AtomicReference<>();

    @Override
    public void save(SettingProperty property) {
        StoreUtils.save(PATH, property);
    }

    @Override
    public SettingProperty get() {
        SettingProperty property = settings.get();
        if (property == null) {
            property = StoreUtils.readValue(PATH, new TypeReference<>() {
            });
            if (property == null) {
                property = new SettingProperty();
            }
            settings.set(property);
        }
        return property;
    }

    @Override
    public List<SettingProperty> getAll() {
        throw new IllegalArgumentException("not supported");
    }

    @Override
    public void delete(SettingProperty value) {
        throw new IllegalArgumentException("not supported");
    }
}
