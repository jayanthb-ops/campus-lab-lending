package com.campuslab.util;

import com.campuslab.model.Identifiable;
import com.campuslab.repository.Repository;

import java.util.List;

/**
 * Generates readable, unique, collision-free IDs (e.g., EQ-ELK-0001, REQ-0005, SES-0003).
 */
public final class IdGenerator {
    private IdGenerator() {
    }

    public static synchronized <T extends Identifiable> String nextId(String prefix, Repository<T, String> repository) {
        List<T> all = repository.findAll();
        int maxNum = 0;
        String fullPrefix = prefix + "-";
        for (T item : all) {
            String id = item.getId();
            if (id != null && id.startsWith(fullPrefix)) {
                String suffix = id.substring(fullPrefix.length());
                try {
                    int n = Integer.parseInt(suffix);
                    if (n > maxNum) {
                        maxNum = n;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        String candidate;
        do {
            maxNum++;
            candidate = String.format("%s-%04d", prefix, maxNum);
        } while (repository.existsById(candidate));
        return candidate;
    }
}
