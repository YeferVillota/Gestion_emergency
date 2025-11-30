package com.iudigital.emergency.model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class Emergency implements Comparable<Emergency> {
    private final UUID id = UUID.randomUUID();
    private final Severity severity;
    private final double distanceKm;
    private final Instant createdAt = Instant.now();


    private volatile Instant assignedAt = null;
    private volatile String assignedResourceId = null;


    public Emergency(Severity severity, double distanceKm) {
        this.severity = severity;
        this.distanceKm = distanceKm;
    }


    public UUID getId() { return id; }
    public Severity getSeverity() { return severity; }
    public double getDistanceKm() { return distanceKm; }
    public Instant getCreatedAt() { return createdAt; }


    public synchronized long getWaitingSeconds() {
        return Duration.between(createdAt, Instant.now()).getSeconds();
    }


    public synchronized void markAssigned(String resourceId) {
        this.assignedAt = Instant.now();
        this.assignedResourceId = resourceId;
    }


    public String getAssignedResourceId() { return assignedResourceId; }
    public Instant getAssignedAt() { return assignedAt; }


    private int severityScore() {
        switch (severity) {
            case CRITICO: return 100;
            case GRAVE: return 70;
            case MODERADO: return 40;
            default: return 10;
        }
    }


    // Higher logical score => should be ordered first in PriorityBlockingQueue
    @Override
    public int compareTo(Emergency other) {
        double k_wait = 0.5;
        double k_dist = 2.0;
        double myScore = severityScore() + k_wait * getWaitingSeconds() - k_dist * this.distanceKm;
        double otherScore = other.severityScore() + k_wait * other.getWaitingSeconds() - k_dist * other.distanceKm;
        // want higher score first => reverse compare
        return Double.compare(otherScore, myScore);
    }


    @Override
    public String toString() {
        String assigned = (assignedResourceId == null) ? "-" : assignedResourceId;
        return String.format("EMG[%s] sev=%s dist=%.1fkm wait=%ds assigned=%s",
            id.toString().substring(0,6), severity, distanceKm, getWaitingSeconds(), assigned);
    }
}

