package org.example;

public class BoundedBlockingQueue<T> {
    private final Object lock = new Object();
    private final T[] buffer;
    private int head = 0;
    private int tail = 0;
    private int count = 0;
    private volatile boolean closed = false;

    @SuppressWarnings("unchecked")
    public BoundedBlockingQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        buffer = (T[]) new Object[capacity];
    }

    // insert an item, waits if the queue is full.
    // fails if the queue is closed
    public void put(T item) throws InterruptedException {
        synchronized (lock) {
            while (!closed && count == buffer.length) {
                lock.wait();
            }
            if (closed) throw new IllegalStateException("Queue is closed");
            buffer[tail] = item;
            tail = (tail + 1) % buffer.length;
            count++;
            lock.notifyAll();
        }
    }

    // Pulls an item, waits if the queue is empty.
    // Returns null if closed and the queue is empty.
    public T take() throws InterruptedException {
        synchronized (lock) {
            while (!closed && count == 0) {
                lock.wait();
            }
            if (count == 0 && closed) {
                return null; //(No more items) and it will close
            }
            T item = buffer[head];
            buffer[head] = null;
            head = (head + 1) % buffer.length;
            count--;
            lock.notifyAll();
            return item;
        }
    }

    // Queue closure
    // Notify all waiting items; take will return null if empty
    public void close() {
        synchronized (lock) {
            closed = true;
            lock.notifyAll();
        }
    }

    public boolean isClosed() {
        return closed;
    }

    public int size() {
        synchronized (lock) {
            return count;
        }
    }

    public int capacity() {
        return buffer.length;
    }
}