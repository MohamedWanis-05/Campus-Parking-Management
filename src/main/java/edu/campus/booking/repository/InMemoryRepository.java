package edu.campus.booking.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/** Simple in-memory store keyed by id (no database is required by the project). */
public class InMemoryRepository<T> {
    private final Map<String, T> items = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public InMemoryRepository(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    public void save(T item) {
        items.put(idOf.apply(item), item);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    public boolean exists(String id) {
        return items.containsKey(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public int size() {
        return items.size();
    }
}
