package rescue.service;

import rescue.model.RescueIncident;
import java.util.List;

public class ConcurrentProcessor {

    // This method takes a list of incidents and calculates their priority using threads
    public void processBatch(List<RescueIncident> incidents) {
        System.out.println("\n--- STARTING CONCURRENT PROCESSING ---");

        // Create a list to hold all our threads
        Thread[] threads = new Thread[incidents.size()];

        for (int i = 0; i < incidents.size(); i++) {
            RescueIncident inc = incidents.get(i);

            // Create a new thread for EACH incident
            threads[i] = new Thread(() -> {
                // This code runs inside the thread
                PriorityCalculator calc = new PriorityCalculator();
                String priority = calc.calculate(inc);
                inc.setPriority(priority);
                System.out.println("Thread [" + Thread.currentThread().getName() +
                        "] calculated priority " + priority + " for " + inc.getIncidentId());
            });

            threads[i].setName("Worker-" + inc.getIncidentId());
            threads[i].start(); // Starts the thread
        }

        // Wait for all threads to finish before moving on
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                System.out.println("Thread interrupted.");
            }
        }

        System.out.println("--- ALL CONCURRENT PROCESSING FINISHED ---\n");
    }
}