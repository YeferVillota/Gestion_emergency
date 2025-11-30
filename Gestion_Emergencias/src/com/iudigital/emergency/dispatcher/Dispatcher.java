
package com.iudigital.emergency.dispatcher;


import com.iudigital.emergency.model.Emergency;
import com.iudigital.emergency.resource.Resource;
import com.iudigital.emergency.resource.ResourceState;


import java.time.Instant;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;


public class Dispatcher implements Runnable {
    private final PriorityBlockingQueue<Emergency> queue;
    private final Map<String, Resource> resources;
    private final ExecutorService responderPool = Executors.newCachedThreadPool();
    private volatile boolean running = true;

    public Dispatcher(PriorityBlockingQueue<Emergency> queue, Map<String, Resource> resources) {
        this.queue = queue;
        this.resources = resources;
    }


    @Override
    public void run() {
        while (running) {
            try {
                Emergency e = queue.take();
                System.out.println("[DISPATCH] Procesando: " + e);


                Resource amb = findAndReserve("AMBULANCE", 500);
                Resource team = findAndReserve("MED_TEAM", 500);


                if (amb == null || team == null) {
                    System.out.println("[DISPATCH] Recursos insuficientes para " + e + ". Reencolando.");
                    // Reencolar con ligero retardo para evitar busy-loop
                    Thread.sleep(300);
                    queue.put(e);
                    continue;
                }


                String assignedIds = amb.getId() + "," + team.getId();
                e.markAssigned(assignedIds);
                System.out.println("[DISPATCH] Asignado " + assignedIds + " a " + e);


                // Simula respuesta en hilo separado
                responderPool.submit(() -> simulateResponse(amb, team, e));


            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void shutdown() {
        running = false;
        responderPool.shutdownNow();
    }


    private Resource findAndReserve(String type, long timeoutMillis) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < deadline) {
            for (Resource r : resources.values()) {
                if (r.getType().equals(type) && r.getState() == ResourceState.AVAILABLE) {
                    if (r.lock.tryLock()) {
                        try {
                            if (r.getState() == ResourceState.AVAILABLE) {
                                r.reserveIfAvailable();
                                return r;
                            }
                        } finally {
                            r.lock.unlock();
                        }
                    }
                }
            }
            Thread.sleep(20);
        }
        return null;
    }

    private void simulateResponse(Resource amb, Resource team, Emergency e) {
        Random rnd = new Random();
        try {
            long travelMs = (long) (e.getDistanceKm() * 200); // tunable
            Thread.sleep(travelMs);


            // mark busy
            amb.lock.lock();
            team.lock.lock();
            try {
                amb.markBusy();
                team.markBusy();
            } finally {
                team.lock.unlock();
                amb.lock.unlock();
            }


            System.out.println("[TEAM] Llegaron a escena para " + e + " at " + Instant.now());


            Thread.sleep(1000 + rnd.nextInt(3000)); // manejo en escena


// liberar
            amb.lock.lock();
            team.lock.lock();
            try {
                amb.release();
                team.release();
            } finally {
                team.lock.unlock();
                amb.lock.unlock();
            }


            System.out.println("[TEAM] Caso atendido y recursos liberados: " + e);


        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            amb.markUnavailable();
            team.markUnavailable();
            System.out.println("[TEAM] Responder interrumpido para " + e);
        }
    }
}