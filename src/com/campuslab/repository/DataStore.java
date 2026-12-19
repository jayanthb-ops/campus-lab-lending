package com.campuslab.repository;

import com.campuslab.model.*;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central DataStore coordinating all repositories and notifying UI/domain observers on changes.
 */
public class DataStore {
    private final Path dataDirectory;
    private final InMemoryFileRepository<User> users;
    private final InMemoryFileRepository<Laboratory> laboratories;
    private final InMemoryFileRepository<Equipment> equipment;
    private final InMemoryFileRepository<EquipmentRequest> requests;
    private final InMemoryFileRepository<LendingTransaction> transactions;
    private final InMemoryFileRepository<LabSession> sessions;
    private final InMemoryFileRepository<SessionReport> reports;

    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();

    public DataStore(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.users = new InMemoryFileRepository<>(dataDirectory.resolve("users.dat"));
        this.laboratories = new InMemoryFileRepository<>(dataDirectory.resolve("laboratories.dat"));
        this.equipment = new InMemoryFileRepository<>(dataDirectory.resolve("equipment.dat"));
        this.requests = new InMemoryFileRepository<>(dataDirectory.resolve("requests.dat"));
        this.transactions = new InMemoryFileRepository<>(dataDirectory.resolve("transactions.dat"));
        this.sessions = new InMemoryFileRepository<>(dataDirectory.resolve("sessions.dat"));
        this.reports = new InMemoryFileRepository<>(dataDirectory.resolve("reports.dat"));
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public InMemoryFileRepository<User> users() {
        return users;
    }

    public InMemoryFileRepository<Laboratory> laboratories() {
        return laboratories;
    }

    public InMemoryFileRepository<Equipment> equipment() {
        return equipment;
    }

    public InMemoryFileRepository<EquipmentRequest> requests() {
        return requests;
    }

    public InMemoryFileRepository<LendingTransaction> transactions() {
        return transactions;
    }

    public InMemoryFileRepository<LabSession> sessions() {
        return sessions;
    }

    public InMemoryFileRepository<SessionReport> reports() {
        return reports;
    }

    public void addChangeListener(DataChangeListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeChangeListener(DataChangeListener listener) {
        listeners.remove(listener);
    }

    public void notifyChanged(String eventSource) {
        for (DataChangeListener listener : listeners) {
            listener.onDataChanged(eventSource);
        }
    }

    public void clearAll() {
        users.clear();
        laboratories.clear();
        equipment.clear();
        requests.clear();
        transactions.clear();
        sessions.clear();
        reports.clear();
        notifyChanged("CLEAR_ALL");
    }
}
