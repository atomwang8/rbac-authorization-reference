package com.example.rbac.service;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Append-only record of authorization decisions — allows and denials.
 * Denials matter as much as allows: repeated denied attempts are either
 * a training problem or probing, and both deserve visibility.
 * A real deployment persists this to tamper-evident storage.
 */
@Component
public class AuditLog {

    public record Entry(Instant at, String userId, String permission,
                        String resourceId, boolean allowed, List<String> reasons) {
    }

    private final List<Entry> entries = new CopyOnWriteArrayList<>();

    public void record(String userId, String permission, String resourceId,
                       boolean allowed, List<String> reasons) {
        entries.add(new Entry(Instant.now(), userId, permission, resourceId,
                allowed, List.copyOf(reasons)));
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }
}
