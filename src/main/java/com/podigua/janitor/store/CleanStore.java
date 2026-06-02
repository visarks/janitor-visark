package com.podigua.janitor.store;

import com.podigua.janitor.property.CleanProperty;
import com.podigua.janitor.utils.CollectionUtils;
import com.podigua.janitor.utils.StoreUtils;
import com.podigua.path.Paths;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CleanStore implements Stores<CleanProperty> {
    private final Path PATH = Path.of(Paths.appData(), "clean.json");
    private final Map<String, CleanProperty> items = new LinkedHashMap<>();

    @Override
    public void save(CleanProperty property) {
        this.items.put(property.getId(), property);
        StoreUtils.save(PATH, this.items.values());
    }

    @Override
    public CleanProperty get() {
        throw new IllegalArgumentException("not supported");
    }

    @Override
    public List<CleanProperty> getAll() {
        if (CollectionUtils.isEmpty(items)) {
            List<CleanProperty> list = StoreUtils.readValues(PATH, new TypeReference<>() {
            });
            for (CleanProperty property : list) {
                this.items.put(property.getId(), property);
            }
        }
        return new ArrayList<>(this.items.values());
    }

    @Override
    public void delete(CleanProperty value) {
        this.items.remove(value.getId());
        StoreUtils.save(PATH, this.items.values());
    }
}
