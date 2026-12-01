package org.os;

/**
 * Custom Semaphore implementation for the Producer-Consumer problem
 */
public class Semaphore {
    private int permits;
    
    public Semaphore(int permits) {
        this.permits = permits;
    }
    
    public synchronized void acquire() throws InterruptedException {
        while (permits <= 0) {
            wait();
        }
        permits--;
    }
    
    public synchronized void release() {
        permits++;
        notify();
    }
    
    public synchronized int availablePermits() {
        return permits;
    }
}

