
package com.iudigital.emergency.resource;


import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;


public class Resource {
    private final String id;
    private final String type; // e.g. "AMBULANCE", "MED_TEAM"
    private final AtomicReference<ResourceState> state = new AtomicReference<>(ResourceState.AVAILABLE);
    public final ReentrantLock lock = new ReentrantLock();


    public Resource(String id, String type) {
        this.id = id;
        this.type = type;
}


    public String getId() { return id; }
    public String getType() { return type; }
    public ResourceState getState() { return state.get(); }


    public boolean reserveIfAvailable() {
        if (lock.tryLock()) {
            try {
                if (state.get() == ResourceState.AVAILABLE) {
                    state.set(ResourceState.EN_ROUTE);
                    return true;
                }
                return false;
            } finally {
                lock.unlock();
            }
        }
        return false;
    }


    public void markBusy() { state.set(ResourceState.BUSY); }
    public void release() { state.set(ResourceState.AVAILABLE); }
    public void markUnavailable() { state.set(ResourceState.UNAVAILABLE); }


    @Override
    public String toString() {
        return String.format("%s[%s] %s", type, id, state.get());
    }
}

