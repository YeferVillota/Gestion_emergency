
package com.iudigital.emergency.monitor;


import com.iudigital.emergency.model.Emergency;
import com.iudigital.emergency.resource.Resource;


import java.util.Map;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class Monitor {
    private final PriorityBlockingQueue<Emergency> queue;
    private final Map<String, Resource> resources;
    private final ScheduledExecutorService scheduler;


    public Monitor(PriorityBlockingQueue<Emergency> queue, Map<String, Resource> resources,
                    ScheduledExecutorService scheduler) {
        this.queue = queue;
        this.resources = resources;
        this.scheduler = scheduler;
    }


    public void start() {
        scheduler.scheduleAtFixedRate(this::printStatus, 0, 2, TimeUnit.SECONDS);
    }


    private void printStatus() {
        try {
            System.out.println("\n======= MONITOR ================");
            System.out.println("Pendientes: " + queue.size());
            queue.stream().limit(10).forEach(em -> System.out.println(" " + em));
            System.out.println("Recursos:");
            resources.values().forEach(r -> System.out.println(" " + r));
            System.out.println("==================================================================================================\n");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    public void shutdown() {
        scheduler.shutdownNow();
    }   
}