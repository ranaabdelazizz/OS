package org.os;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ParkingSystem {
    private final int totalSpots;
    private int occupiedSpots = 0;
    private int totalCarsServed = 0;
    private int[] carsServedAtGates = new int[3];  // For Gate 1, 2, and 3
    private List<Car> carList = new ArrayList<>();
    private final List<Thread> workers = new ArrayList<>();

    public ParkingSystem(int totalSpots) {
        this.totalSpots = totalSpots;
    }

    // Car class representing the car data
    class Car {
        private final String id;
        private final int gateId;
        private final int arrivalTime;
        private final int parkingDuration;
        private int waitTime = 0; // Time car waited before parking

        public Car(int gateId, int carId, int arrivalTime, int parkingDuration) {
            this.id = "Car " + carId;
            this.gateId = gateId;
            this.arrivalTime = arrivalTime;
            this.parkingDuration = parkingDuration;
        }

        public String getId() {
            return id;
        }

        public int getGateId() {
            return gateId;
        }

        public int getArrivalTime() {
            return arrivalTime;
        }

        public int getParkingDuration() {
            return parkingDuration;
        }

        public int getWaitTime() {
            return waitTime;
        }

        public void incrementWaitTime() {
            this.waitTime++;
        }

        @Override
        public String toString() {
            return id + " from Gate " + gateId;
        }
    }

    // Method to acquire a parking spot for a car
    public synchronized boolean acquireSpot(Car car) {
        if (occupiedSpots < totalSpots) {
            occupiedSpots++;
            System.out.println(car + " arrived at time " + car.getArrivalTime());
            return true;
        } else {
            return false;
        }
    }

    // Method to release a parking spot
    public synchronized void releaseSpot(Car car) {
        if (occupiedSpots > 0) {
            occupiedSpots--;
            System.out.println(car + " left after " + car.getParkingDuration() + " units of time. (Parking Status: " + occupiedSpots + " spots occupied)");
        } else {
            System.out.println("No cars are parked.");
        }
    }

    // Method to parse input file and create cars
    public List<Car> parseInputFile(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line.trim());
            }
        }

        // Creating Car objects from file data
        List<Car> cars = new ArrayList<>();
        for (String data : lines) {
            String[] parts = data.split(",\\s*");
            int gateId = Integer.parseInt(parts[0].split(" ")[1]);
            int carId = Integer.parseInt(parts[1].split(" ")[1]);
            int arrivalTime = Integer.parseInt(parts[2].split(" ")[1]);
            int parkingDuration = Integer.parseInt(parts[3].split(" ")[1]);

            cars.add(new Car(gateId, carId, arrivalTime, parkingDuration));
        }

        return cars;
    }

    // Method to simulate car arrivals and parking at a specific gate
    public void simulateGate(int gateId, List<Car> cars) {
        for (Car car : cars) {
            if (car.getGateId() == gateId) {
                Thread worker = new Thread(() -> {
                    try {
                        Thread.sleep(car.getArrivalTime() * 1000L); // Wait until the car arrives
                        boolean parked = false;
                        while (!parked) {
                            parked = acquireSpot(car);
                            if (!parked) {
                                car.incrementWaitTime(); // Increment waiting time while waiting
                                Thread.sleep(1000L); // Wait for a spot to become available
                            }
                        }

                        // Print the parking info with waiting time
                        if (car.getWaitTime() > 0) {
                            System.out.println(car + " parked after waiting for " + car.getWaitTime() + " units of time. (Parking Status: " + occupiedSpots + " spots occupied)");
                        } else {
                            System.out.println(car + " parked. (Parking Status: " + occupiedSpots + " spots occupied)");
                        }

                        // Increment car served at the gate
                        synchronized (ParkingSystem.this) {
                            carsServedAtGates[car.getGateId() - 1]++;
                            totalCarsServed++;
                        }

                        // Simulate parking duration
                        Thread.sleep(car.getParkingDuration() * 1000L);

                        // After parking duration, release the spot
                        releaseSpot(car);

                    } catch (InterruptedException e) {
                        System.err.println("Gate " + gateId + " was interrupted.");
                    }
                }, "gate-" + gateId + "-" + car.getId().replace(" ", "-"));
                workers.add(worker);
                worker.start();
            }
        }
    }

    public void awaitCompletion() throws InterruptedException {
        for (Thread worker : workers) {
            worker.join();
        }
    }

    // Print stats after processing all cars
    public synchronized void printStats() {
        System.out.println("\nTotal Cars Served: " + totalCarsServed);
        System.out.println("Current Cars in Parking: " + occupiedSpots);
        System.out.println("Details:");
        for (int i = 0; i < 3; i++) {
            System.out.println("- Gate " + (i + 1) + " served " + carsServedAtGates[i] + " cars.");
        }
    }

    public static void main(String[] args) {
        try {
            ParkingSystem parkingSystem = new ParkingSystem(4); // Example: 4 total parking spots
            String filePath = "input.txt"; // Change to your input file path
            List<Car> cars = parkingSystem.parseInputFile(filePath);
            parkingSystem.carList = cars; // Store cars in the system

            // Simulate Gate 1
            List<Car> gate1Cars = new ArrayList<>();
            for (Car car : cars) {
                if (car.getGateId() == 1) {
                    gate1Cars.add(car);
                }
            }
            parkingSystem.simulateGate(1, gate1Cars);

            // Simulate Gate 2
            List<Car> gate2Cars = new ArrayList<>();
            for (Car car : cars) {
                if (car.getGateId() == 2) {
                    gate2Cars.add(car);
                }
            }
            parkingSystem.simulateGate(2, gate2Cars);

            // Simulate Gate 3
            List<Car> gate3Cars = new ArrayList<>();
            for (Car car : cars) {
                if (car.getGateId() == 3) {
                    gate3Cars.add(car);
                }
            }
            parkingSystem.simulateGate(3, gate3Cars);

            parkingSystem.awaitCompletion();

            // Print the final stats only after every car has left.
            parkingSystem.printStats();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Simulation interrupted before all cars finished.");
        } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
        }
    }
}
