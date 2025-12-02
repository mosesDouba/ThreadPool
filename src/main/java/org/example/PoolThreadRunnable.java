package org.example;

public class PoolThreadRunnable implements Runnable {
    private final BoundedBlockingQueue<Runnable> taskQueue;
    private volatile boolean running = true;

    public PoolThreadRunnable(BoundedBlockingQueue<Runnable> taskQueue) {
        this.taskQueue = taskQueue;
    }

    public void stopRunning() {
        running = false;
        // We didn't used interrupt here because we use close + notify
    }

    @Override
    public void run() {
        try {
            while (running) {
                Runnable task = taskQueue.take();
                if (task == null) {
                    // if the queue is closed and empty then it will exit the tassk
                    break;
                }
                try {
                    task.run();
                } catch (Throwable t) {
                    // Handling task exceptions avoiding terminating the thread
                    System.err.println("Task threw: " + t);
                }
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}