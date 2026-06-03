package com.podigua.janitor.store;

import com.podigua.janitor.property.SyncProperty;
import com.podigua.janitor.utils.CollectionUtils;
import com.podigua.janitor.utils.StoreUtils;
import com.podigua.path.Paths;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SyncStore implements Stores<SyncProperty> {
    private final Path PATH = Path.of(Paths.appData(), "sync.json");
    private final Map<String, SyncProperty> items = new LinkedHashMap<>();

    @Override
    public void save(SyncProperty property) {
        this.items.put(property.getId(), property);
        StoreUtils.save(PATH, this.items.values());
    }

    @Override
    public SyncProperty get() {
        throw new IllegalArgumentException("not supported");
    }

    @Override
    public List<SyncProperty> getAll() {
        if (CollectionUtils.isEmpty(items)) {
            List<SyncProperty> list = StoreUtils.readValues(PATH, new TypeReference<>() {
            });
            for (SyncProperty property : list) {
                this.items.put(property.getId(), property);
            }
        }
        return new ArrayList<>(this.items.values());
    }

    @Override
    public void delete(SyncProperty value) {
        this.items.remove(value.getId());
        StoreUtils.save(PATH, this.items.values());
    }
}
