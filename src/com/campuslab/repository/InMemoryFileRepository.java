package com.campuslab.repository;

import com.campuslab.model.Identifiable;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Pure-Java repository backed by an in-memory LinkedHashMap and Java Object Serialization (.dat files).
 * Requires no external database engine while persisting all domain objects cleanly across runs.
 */
public class InMemoryFileRepository<T extends Identifiable & Serializable> implements Repository<T, String> {
    private final Map<String, T> store = new LinkedHashMap<>();
    private final Path storageFile;

    public InMemoryFileRepository(Path storageFile) {
        this.storageFile = storageFile;
        loadFromDisk();
    }

    @Override
    public synchronized T save(T entity) {
        store.put(entity.getId(), entity);
        saveToDisk();
        return entity;
    }

    @Override
    public synchronized Optional<T> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized List<T> findWhere(Predicate<T> predicate) {
        return store.values().stream().filter(predicate).toList();
    }

    @Override
    public synchronized boolean deleteById(String id) {
        boolean removed = store.remove(id) != null;
        if (removed) {
            saveToDisk();
        }
        return removed;
    }

    @Override
    public synchronized boolean existsById(String id) {
        return id != null && store.containsKey(id);
    }

    @Override
    public synchronized void clear() {
        store.clear();
        saveToDisk();
    }

    @Override
    public synchronized int count() {
        return store.size();
    }

    public synchronized void saveAllSilently() {
        saveToDisk();
    }

    @SuppressWarnings("unchecked")
    private void loadFromDisk() {
        if (storageFile == null || !Files.exists(storageFile)) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(storageFile))) {
            Object obj = ois.readObject();
            if (obj instanceof Map<?, ?> loaded) {
                store.clear();
                for (Map.Entry<?, ?> entry : loaded.entrySet()) {
                    store.put((String) entry.getKey(), (T) entry.getValue());
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            // If file is unreadable or schema changed, keep empty store rather than crashing startup
            System.err.println("Warning: could not load " + storageFile + ": " + e.getMessage());
        }
    }

    private void saveToDisk() {
        if (storageFile == null) {
            return;
        }
        try {
            if (storageFile.getParent() != null) {
                Files.createDirectories(storageFile.getParent());
            }
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(storageFile))) {
                oos.writeObject(new LinkedHashMap<>(store));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to persist repository to " + storageFile, e);
        }
    }
}
