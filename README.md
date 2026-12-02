# TaskFlow

### Multithreaded Task Execution and Scheduling Engine

TaskFlow is a Java-based desktop application designed to
simulate, schedule, execute and monitor concurrent tasks
using a configurable multithreaded execution engine.

The application demonstrates concurrent programming,
priority-based scheduling, dependency management,
fault tolerance and real-time performance monitoring.

## Features

- Multithreaded task execution
- Configurable worker thread pool
- Priority-based task scheduling
- FIFO ordering for equal-priority tasks
- Dependency-aware task execution
- Circular dependency detection
- Missing dependency validation
- Automatic retry mechanism
- Configurable failure simulation
- Cascading dependency failure handling
- Thread-safe execution metrics
- Real-time task monitoring
- Interactive Java Swing dashboard
- Performance analytics
- Worker activity visualization
- Sequential and concurrent workload benchmarking
- Automated testing using JUnit 5

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Core application development |
| Java Swing | Graphical user interface |
| ExecutorService | Concurrent task execution |
| ThreadPoolExecutor | Worker thread management |
| PriorityBlockingQueue | Priority scheduling |
| CompletableFuture | Dependency-aware execution |
| AtomicInteger | Thread-safe counters |
| ConcurrentHashMap | Concurrent failure management |
| Graphics2D | Performance visualization |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Git | Version control |

## System Architecture

```mermaid
flowchart TD
    A[Java Swing Dashboard] --> B[Dependency Resolver]
    B --> C[Dependency Scheduler]
    C --> D[Task Execution Engine]
    D --> E[Priority Blocking Queue]
    E --> F[Thread Pool Executor]
    F --> G[Worker Threads]
    G --> H[Task Execution]
    H --> I{Execution Result}
    I -->|Success| J[Completed]
    I -->|Failure| K[Retry Handler]
    K -->|Retry available| H
    K -->|Limit reached| L[Failed]
    L --> M[Cancel Dependent Tasks]
    J --> N[Execution Metrics]
    L --> N
    M --> N
    N --> O[Performance Analytics]
    O --> A
```

## Task Lifecycle

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> WAITING
    WAITING --> PENDING
    PENDING --> RUNNING
    RUNNING --> COMPLETED
    RUNNING --> RETRYING
    RETRYING --> RUNNING
    RUNNING --> FAILED
    RUNNING --> CANCELLED
    RETRYING --> CANCELLED
    WAITING --> CANCELLED
    COMPLETED --> [*]
    FAILED --> [*]
    CANCELLED --> [*]
```

## Project Structure

```text
TaskFlow/
├── src/
│   ├── main/java/com/taskflow/
│   │   ├── Main.java
│   │   ├── model/
│   │   ├── engine/
│   │   ├── scheduler/
│   │   ├── monitor/
│   │   ├── util/
│   │   └── ui/
│   └── test/java/com/taskflow/
│       ├── model/
│       ├── engine/
│       └── scheduler/
├── pom.xml
├── TaskFlow.bat
├── README.md
└── .gitignore
```

## Prerequisites

- Java Development Kit 25 or newer
- Apache Maven
- Git

## Installation

Clone the repository:

```bash
git clone https://github.com/HARISHVA-GUNASEELAN/TaskFlow.git
```

Navigate to the project directory:

```bash
cd TaskFlow
```

Build the application:

```bash
mvn clean package
```

## Running the Application

```bash
java -jar target/taskflow-1.0.0.jar
```

Windows users can also double-click TaskFlow.bat
after building the project.

## Usage

1. Launch the application.
2. Enter the task name and priority.
3. Configure the simulated execution duration.
4. Specify task dependencies if required.
5. Configure retry limits and simulated failures.
6. Add the task to the execution queue.
7. Select the number of worker threads.
8. Start execution.
9. Monitor task status and execution logs.
10. View the Performance Analytics tab.

The application also provides predefined sample
tasks and a standardized benchmark workload.

## Performance Monitoring

TaskFlow provides the following performance metrics:

- Total elapsed execution time
- Estimated sequential execution time
- Estimated speedup
- Task throughput
- Worker thread utilization
- Task success rate
- Average execution time
- Total execution attempts

## Benchmarking

The benchmark consists of 12 independent tasks,
each with a simulated execution duration of 2000 ms.

### Theoretical Benchmark Results

| Workers | Execution Time | Speedup |
|---:|---:|---:|
| 1 | 24 seconds | 1x |
| 2 | 12 seconds | 2x |
| 3 | 8 seconds | 3x |
| 4 | 6 seconds | 4x |
| 6 | 4 seconds | 6x |
| 8 | 4 seconds | 6x |
| 12 | 2 seconds | 12x |

These are theoretical results excluding scheduling
overhead. Actual execution times may vary.

The benchmark demonstrates concurrent handling of
simulated waiting workloads, not CPU-bound performance.

## Automated Testing

The planned JUnit 5 test suite covers:

- Task creation and input validation
- Priority ordering
- Equal-priority FIFO ordering
- Dependency validation
- Circular dependency detection
- Concurrent worker execution
- Automatic retries
- Retry limit enforcement
- Dependency failure propagation

Run the tests:

```bash
mvn clean test
```

Test reports are generated in:

```text
target/surefire-reports/
```

## Engineering Concepts Demonstrated

- Object-oriented programming
- Multithreading and concurrency
- Thread synchronization
- Atomic operations
- Priority queues
- Directed acyclic graphs
- Topological sorting
- Asynchronous programming
- Exception handling
- Fault tolerance
- Event-driven programming
- Software validation
- Performance benchmarking

## Current Limitations

- Task execution uses simulated workloads.
- Scheduling is non-preemptive.
- Retry delays occupy worker threads.
- Worker utilization is estimated through sampling.
- Task configurations are not persisted between sessions.

## Future Enhancements

- Persistent task storage
- Real-world executable task integration
- Dynamic thread pool scaling
- Task cancellation and rescheduling
- Priority aging
- Scheduled task execution
- Performance report export
- REST API integration

## Author

Harishva Gunaseelan

GitHub: https://github.com/HARISHVA-GUNASEELAN
