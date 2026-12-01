# Parking Lot Simulator

A multithreaded parking simulation that reads gate, car, arrival, and parking-duration records from `input.txt`. It reports arrivals, waiting, spot releases, and per-gate totals.

## Requirements

- JDK 17 or newer
- Maven

## Run

From this directory:

```sh
mvn compile exec:java
```

The sample input is included in `input.txt`. The simulation now joins every car thread before displaying final statistics, so the summary reflects completed cars.

## Build

```sh
mvn package
```
