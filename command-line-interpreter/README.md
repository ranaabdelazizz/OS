# Command Line Interpreter

A Java command-line interpreter for practicing operating-system shell concepts. It includes working-directory navigation, listing, file and directory operations, grep, ZIP creation/extraction, echo, and output redirection.

## Requirements

- JDK 11 or newer
- Maven

## Run

From this directory:

```sh
mvn compile exec:java
```

Type `help` to see the available commands, and `exit` to quit. Listing flags use familiar forms such as `ls -a`, `ls -r`, and `ls -ar`.

## Build

```sh
mvn package
```

The command interpreter operates on the process working directory. Use a temporary directory when trying commands that create, move, or remove files.
