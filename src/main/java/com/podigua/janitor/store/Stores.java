package com.podigua.janitor.store;

import java.util.List;

public interface Stores<T> {
    void save(T t);

    T get();

    List<T> getAll();

    void delete(T value);
}
