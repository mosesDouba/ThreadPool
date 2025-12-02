# Custom Thread Pool in Java

This project implements a **manual thread pool** in Java without using the built-in concurrent queues from the Java Concurrency API.  
It demonstrates how to build a bounded blocking queue, worker threads, and a pool manager that executes tasks concurrently.

---

## Project Structure
custom-threadpool/
├── pom.xml
├── README.md
└── src/
├── main/
│   ├── java/
│   │   └── org/
│   │       └── example/
│   │           ├── ThreadPool.java          # Main pool manager class
│   │           ├── PoolThreadRunnable.java  # Worker thread implementation
│   │           └── BoundedBlockingQueue.java# blocking queue for synchronization
│   └── resources/                              
└── test/
    └── java/


---

## Code Components

### 1. `BoundedBlockingQueue`
- A custom blocking queue implemented with `synchronized`, `wait`, and `notifyAll`.
- Stores tasks with limited capacity.
- `put()` waits if the queue is full.
- `take()` waits if the queue is empty.
- `close()` stops the queue and wakes up waiting threads.

### 2. `PoolThreadRunnable`
- Represents a worker thread.
- Continuously pulls tasks from the queue and executes them.
- Stops when the queue is closed or when `stopRunning()` is called.

### 3. `ThreadPool`
- Manages the queue and worker threads.
- `execute(Runnable task)`: submits tasks to the queue.
- `waitUntilAllTaskFinished(timeoutMillis)`: waits until all submitted tasks are completed or timeout occurs.
- `stop()`: shuts down the pool, closes the queue, and stops all worker threads.

### 4. `Demo`
- A simple `main` class to demonstrate usage.
- Submits multiple tasks to the pool and waits for completion.

---

## How to Run

### Run Demo
```bash
mvn compile
run Demo