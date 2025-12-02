package org.example;

public class Demo {
    public static void main(String[] args) throws InterruptedException {
        ThreadPool pool = new ThreadPool(4, 10);

        // adding 20 task to execute
        for (int i = 0; i < 20; i++) {
            final int id = i;
            pool.execute(() -> {
                System.out.println("Task " + id + " running on " + Thread.currentThread().getName());
                try {
                    Thread.sleep(100); //simulating a proccess
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("Task " + id + " done");
            });
        }

        // Waiting until all tasks are completed in 5 second
        boolean finished = pool.waitUntilAllTaskFinished(5000);
        System.out.println("All finished within timeout? " + finished);

        // stopping the pool
        pool.stop();
    }
}