package org.example;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPool {
    private final BoundedBlockingQueue<Runnable> taskQueue;
    private final List<Thread> workers = new ArrayList<>();
    private final List<PoolThreadRunnable> workerRunnables = new ArrayList<>();
    private final AtomicInteger submittedTasks = new AtomicInteger(0);
    private final AtomicInteger completedTasks = new AtomicInteger(0);
    private volatile boolean acceptingTasks = true;

    public ThreadPool(int numThreads, int queueCapacity) {
        if (numThreads <= 0) throw new IllegalArgumentException("numThreads must be > 0");
        taskQueue = new BoundedBlockingQueue<>(queueCapacity);
        for (int i = 0; i < numThreads; i++) {
            PoolThreadRunnable ptr = new PoolThreadRunnable(taskQueue);
            Thread t = new Thread(ptr, "PoolWorker-" + i);
            workers.add(t);
            workerRunnables.add(ptr);
            t.start();
        }
    }

    // insert task in the queue
    public void execute(Runnable task) throws InterruptedException {
        if (task == null) throw new NullPointerException("task is null");
        if (!acceptingTasks) throw new IllegalStateException("ThreadPool is not accepting tasks");
        submittedTasks.incrementAndGet();
        boolean putSucceeded = false;
        try {
            taskQueue.put(() -> {
                try {
                    task.run();
                } finally {
                    completedTasks.incrementAndGet();
                }
            });
            putSucceeded = true;
        } finally {
            //If the put fails because of queue closure, adjust the counter.
            if (!putSucceeded) {
                submittedTasks.decrementAndGet();
            }
        }
    }

    // Wait until all tasks are completed within a maximum time limit, then stop the pool if the time limit ended.
    public boolean waitUntilAllTaskFinished(long timeoutMillis) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < deadline) {
            if (completedTasks.get() >= submittedTasks.get()) {
                return true;
            }
            Thread.sleep(10);
        }
        // time limit ended
        stop();
        return false;
    }

    //Stop: Prevent tasks from being accepted, close the queue, and pause threads, then wait for them.
    public void stop() {
        acceptingTasks = false;
        taskQueue.close(); // It wakes up those waiting and makes take return null when the queue is empty
        // Inform all threads to stop
        for (PoolThreadRunnable ptr : workerRunnables) {
            ptr.stopRunning();
        }
        // Interruption is possible if one of the threads is stuck
        for (Thread t : workers) {
            t.interrupt();
        }
        for (Thread t : workers) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public int getSubmittedTaskCount() {
        return submittedTasks.get();
    }

    public int getCompletedTaskCount() {
        return completedTasks.get();
    }

    public boolean isAcceptingTasks() {
        return acceptingTasks;
    }
}