package com.iudigital.emergency;


import com.iudigital.emergency.dispatcher.Dispatcher;
import com.iudigital.emergency.monitor.Monitor;
import com.iudigital.emergency.model.Emergency;
import com.iudigital.emergency.operator.Operator;
import com.iudigital.emergency.resource.Resource;
import java.util.Map;
import java.util.concurrent.*;


public class Main {
    public static void main(String[] args) throws Exception {
        PriorityBlockingQueue<Emergency> queue = new PriorityBlockingQueue<>();
        Map<String, Resource> resources = new ConcurrentHashMap<>();


        // Crear recursos
        for (int i = 1; i <= 5; i++) resources.put("AMB-" + i, new Resource("AMB-1", "AMBULANCE"));
        for (int i = 1; i <= 3; i++) resources.put("TEAM-" + i, new Resource("MED-1", "MED_TEAM"));


        // Operadores
        ExecutorService operatorPool = Executors.newFixedThreadPool(3);
        operatorPool.submit(new Operator("A", queue));
        operatorPool.submit(new Operator("B", queue));
        operatorPool.submit(new Operator("C", queue));


        // Despachador
        Dispatcher dispatcher = new Dispatcher(queue, resources);
        ExecutorService dispatcherExec = Executors.newSingleThreadExecutor();
        dispatcherExec.submit(dispatcher);


        // Monitor
        ScheduledExecutorService monitorSched = Executors.newScheduledThreadPool(1);
        Monitor monitor = new Monitor(queue, resources, monitorSched);
        monitor.start();


        // Ejecutar simulación por 60 segundos (ajustable)
        int runSeconds = 60;
        if (args.length > 0) {
            try { runSeconds = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }


        System.out.println("Simulación iniciada por " + runSeconds + " segundos...");
        Thread.sleep(runSeconds * 1000L);


        System.out.println("Iniciando shutdown...\n");
        operatorPool.shutdownNow();
        dispatcher.shutdown();
        dispatcherExec.shutdownNow();
        monitor.shutdown();


        System.out.println("Sistema detenido.");
    }
}