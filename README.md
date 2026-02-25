# Java Concurrency Examples

Practical examples demonstrating Java concurrency patterns, from basic thread pools to reactive composition.

## Examples

### ConcurrencyBasics.java
Comparison between sequential and concurrent execution using `ExecutorService`. Demonstrates how a fixed thread pool can overlap I/O waiting times to achieve better throughput.

- **Problem**: Sequential execution blocks until each task completes (cumulative time).
- **Solution**: Thread pool allows tasks to progress concurrently during blocking operations.
- **Expected output**: ~3x faster execution with concurrency compared to sequential approach.

### IoBoundExecutorExample.java
Simulates multiple I/O-bound operations (e.g., HTTP calls, database queries) to illustrate when concurrency provides real benefits.

- **Scenario**: 6 simulated API calls, each taking 300ms.
- **Sequential**: ~1800ms (6 × 300ms).
- **Concurrent (pool size 3)**: ~600ms (tasks overlap).
- **Key insight**: Concurrency excels at I/O-bound workloads; CPU-bound operations see limited benefit.

### CompletableFutureExample.java
Demonstrates composing asynchronous operations using `CompletableFuture` with timeout handling and fallback mechanisms.

- **Problem**: Coordinating results from multiple async services without blocking.
- **Solution**: Fluent API for combining futures, setting timeouts, and handling exceptions.
- **Pattern**: Modern Java approach (8+) for async pipelines and microservice communication.

### ComparingApproaches.java
Solves the same business case with two implementations: `ExecutorService + Future` and `CompletableFuture`.

- **Problem**: Aggregate profile, balance, and risk from independent services.
- **Approach A**: Manual orchestration with `ExecutorService` and per-future timeout handling.
- **Approach B**: Declarative composition with `CompletableFuture`, timeout, and fallback.

### CombinedExample.java
Demonstrates using both abstractions together.

- **ExecutorService role**: Dedicated pools for I/O-bound and CPU-bound work.
- **CompletableFuture role**: Compose and transform async stages cleanly.
- **Outcome**: Better resource isolation with readable orchestration.

### Spring Boot Async API (Maven Project)
Production-style async examples are available under `src/main/java/com/example/concurrency`.

- `SpringBootAsyncApp`: Enables async execution and configures `appExecutor`.
- `AsyncService`: Provides sync and async service methods.
- `DemoController`: Exposes three endpoints to compare execution styles.

## Running the Examples

```bash
javac ConcurrencyBasics.java
java ConcurrencyBasics

javac IoBoundExecutorExample.java
java IoBoundExecutorExample

javac CompletableFutureExample.java
java CompletableFutureExample

javac ComparingApproaches.java
java ComparingApproaches

javac CombinedExample.java
java CombinedExample
```

## Running Spring Boot

```bash
mvn spring-boot:run
```

Then test:

```bash
curl "http://localhost:8080/demo/sync?id=42"
curl "http://localhost:8080/demo/async?id=42"
curl "http://localhost:8080/demo/combined?id=42"
```

## Key Concepts

**Concurrency vs Parallelism**
- *Concurrency*: Multiple tasks make progress within overlapping time intervals (may share a single CPU).
- *Parallelism*: Tasks execute simultaneously on multiple processors/cores.

**When to Use Concurrency**
- **I/O-bound operations**: Network calls, database queries, file I/O—always beneficial.
- **CPU-bound operations**: Limit to available processor cores; excessive threads increase context-switching overhead.

**ExecutorService vs CompletableFuture**
- `ExecutorService`: Low-level abstraction; direct control over thread pool management.
- `CompletableFuture`: Higher-level abstraction; composable async operations with exception handling and timeouts.

## Requirements

- Java 8+ for standalone `.java` examples
- Java 17+ and Maven 3.9+ for Spring Boot examples