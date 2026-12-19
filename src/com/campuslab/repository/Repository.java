package com.campuslab.repository;

import com.campuslab.model.Identifiable;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Generic persistence contract demonstrating Java Generics and Repository abstraction.
 */
public interface Repository<T extends Identifiable, ID> {
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    List<T> findWhere(Predicate<T> predicate);

    boolean deleteById(ID id);

    boolean existsById(ID id);

    void clear();

    int count();
}
