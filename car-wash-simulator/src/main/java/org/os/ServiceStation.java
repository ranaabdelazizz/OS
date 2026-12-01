package org.os;

import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ServiceStation (Main) class that initializes and manages the simulation
 */
public class ServiceStation {
    private Queue<String> waitingQueue;
    private Semaphore empty;      // Semaphore for empty slots in queue
    private Semaphore full;       // Semaphore for full slots in queue
    private Semaphore pumps;      // Semaphore for service bays (pumps)
    private Object mutex;         // Mutex for queue access
    private int numPumps;
    private Pump[] pumpThreads;
    private ExecutorService pumpExecutor;
    private final List<Car> carThreads = new ArrayList<>();
    
    public ServiceStation(int queueCapacity, int numPumps) {
        // Validate inputs
        if (queueCapacity < 1 || queueCapacity > 10) {
            throw new IllegalArgumentException("Queue size must be between 1 and 10");
        }
        if (numPumps < 1) {
            throw new IllegalArgumentException("Number of pumps must be at least 1");
        }
        
        this.numPumps = numPumps;
        
        // Initialize shared resources
        this.waitingQueue = new LinkedList<>();
        this.empty = new Semaphore(queueCapacity);  // Initially all slots are empty
        this.full = new Semaphore(0);               // Initially no items in queue
        this.pumps = new Semaphore(numPumps);       // Number of available service bays
        this.mutex = new Object();
        
        // Create pump threads
        this.pumpThreads = new Pump[numPumps];
        this.pumpExecutor = Executors.newFixedThreadPool(numPumps);
        
        // Initialize and start pump threads
        for (int i = 0; i < numPumps; i++) {
            pumpThreads[i] = new Pump(i + 1, waitingQueue, empty, full, pumps, mutex);
            pumpExecutor.submit(pumpThreads[i]);
        }
    }
    
    public void addCar(String carId) {
        Car car = new Car(carId, waitingQueue, empty, full, mutex, numPumps);
        carThreads.add(car);
        car.start();
    }

    public void awaitCars() throws InterruptedException {
        for (Car car : carThreads) {
            car.join();
        }
    }
    
    public void shutdown() {
        // Stop all pump threads
        for (Pump pump : pumpThreads) {
            pump.stopPump();
        }
        
        // Shutdown executor
        pumpExecutor.shutdown();
        try {
            if (!pumpExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                pumpExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            pumpExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    public boolean isQueueEmpty() {
        synchronized (mutex) {
            return waitingQueue.isEmpty();
        }
    }
    
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // Get waiting area capacity
        System.out.print("Waiting area capacity: ");
        int queueCapacity = scanner.nextInt();
        
        // Get number of service bays (pumps)
        System.out.print("Number of service bays (pumps): ");
        int numPumps = scanner.nextInt();
        
        // Get cars arriving order
        System.out.print("Cars arriving (order): ");
        scanner.nextLine(); // Consume the newline
        String carsInput = scanner.nextLine().trim();
        
        // Parse car list (format: C1, C2, C3, C4, C5)
        String[] carIds = carsInput.split(",\\s*");
        
        // Create service station
        ServiceStation station = new ServiceStation(queueCapacity, numPumps);
        
        // Create and start car threads - all arrive quickly but in sequence
        for (String carId : carIds) {
            carId = carId.trim();
            station.addCar(carId);
            // Small delay to allow arrival messages to print in order
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                e.printStackTrace();
            }
        }

        try {
            station.awaitCars();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            station.shutdown();
            System.err.println("Simulation interrupted while cars were arriving.");
            return;
        }
        
        // Wait for all cars to be processed
        try {
            // Wait until queue is empty and all pumps are done
            while (!station.isQueueEmpty() || station.pumps.availablePermits() < numPumps) {
                Thread.sleep(100);
            }
            
            // Additional wait to ensure all pumps finish their current service
            Thread.sleep(2000);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }
        
        // Shutdown the station
        station.shutdown();
        
        System.out.println("\n=== All cars processed; simulation ends ===");
        scanner.close();
    }
}

