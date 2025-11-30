
package com.iudigital.emergency.operator;


import com.iudigital.emergency.model.Emergency;
import com.iudigital.emergency.model.Severity;


import java.util.Random;
import java.util.concurrent.PriorityBlockingQueue;


public class Operator implements Runnable {
    private final PriorityBlockingQueue<Emergency> queue;
    private final Random rnd = new Random();
    private volatile boolean running = true;
    private final String name;


    public Operator(String name, PriorityBlockingQueue<Emergency> queue) {
        this.name = name;
        this.queue = queue;
    }


    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(400 + rnd.nextInt(1300));
                Severity s = Severity.values()[rnd.nextInt(Severity.values().length)];
                double dist = 0.5 + rnd.nextDouble() * 15.0;
                Emergency e = new Emergency(s, dist);
                queue.put(e);
                System.out.println("[OPERATOR-" + name + "] Nueva emergencia: " + e);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }


    public void shutdown() { running = false; }
}

