# Concurrent Java Toolkit

A collection of small Java concurrency utilities and Swing demos focused on worker threads, synchronization, cancellation, and queue-based processing.

## Features

- **Bank transaction processor**: processes account transfers concurrently with worker threads and a blocking queue.
- **SHA hash cracker**: generates SHA hashes or searches short candidate strings in parallel.
- **Swing counter**: demonstrates cancellable background work without blocking the UI.
- **Concurrent web fetcher**: downloads a list of URLs with configurable concurrency and live progress updates.

## Project Structure

```text
.
|-- src/main/java/      # Application source files
|-- src/test/java/      # JUnit tests
|-- small.txt           # Small bank transaction sample
|-- 5k.txt              # Larger bank transaction sample
|-- links.txt           # URL list for the web fetcher
|-- links2.txt          # Alternate URL list
|-- pom.xml             # Maven build configuration
`-- README.md
```

## Requirements

- Java 17 or newer
- Maven 3.9 or newer

## Build and Test

```bash
mvn test
```

## Run Examples

Compile the project:

```bash
mvn package
```

Run the bank transaction processor:

```bash
java -cp target/classes Bank small.txt 4
```

Generate a SHA hash:

```bash
java -cp target/classes Cracker "a!"
```

Search for a short string matching a hash:

```bash
java -cp target/classes Cracker 34800e15707fae815d7c90d49de44aca97e2d759 2 4
```

Launch the counter demo:

```bash
java -cp target/classes JCount
```

Launch the concurrent web fetcher:

```bash
java -cp target/classes WebFrame
```

## Notes

The project intentionally keeps classes in the default package so the examples can be compiled and run directly with minimal setup.
