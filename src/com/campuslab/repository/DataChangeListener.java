package com.campuslab.repository;

/**
 * Observer interface notified whenever domain state changes so Swing views stay synchronized.
 */
@FunctionalInterface
public interface DataChangeListener {
    void onDataChanged(String eventSource);
}
