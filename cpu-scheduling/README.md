# CPU Scheduling Algorithms

A Java collection of CPU scheduling exercises covering AG scheduling, non-preemptive priority, round robin, and shortest-job-first scheduling. Console entry points accept process data interactively; JSON scenario files are included for the supplied harnesses.

## Requirements

- JDK 17 or newer
- Maven

## Build

```sh
mvn package
```

Run a scheduler from the project root after building, for example:

```sh
java -cp target/classes AG.AGScheduler
java -cp target/classes Priority.PriorityScheduling
java -cp target/classes RR.RRScheduler
java -cp target/classes SJF.SJFScheduler
```

The scenario harnesses are `AG.AGTest`, `Priority.PriorityTest`, `RR.RRTest`, and `SJF.SJFTest`. They read the JSON files in `AG/` or `Other_Schedulers/`, so run them with this project as the current directory.
