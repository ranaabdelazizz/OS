# Car Wash Simulator

A console simulation of cars arriving at a bounded waiting area and being served by a configurable number of pumps. Cars act as producers, pumps act as consumers, and semaphores coordinate available queue slots and waiting cars.

## Requirements

- JDK 17 or newer
- Maven

## Run

```sh
mvn compile exec:java
```

Enter the waiting-area capacity, number of pumps, and car IDs in arrival order when prompted. The simulation waits for car arrival threads and pump service to complete before it shuts down.

## Build

```sh
mvn package
```
