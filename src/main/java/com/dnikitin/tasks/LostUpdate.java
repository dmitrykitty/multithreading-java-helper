package com.dnikitin.tasks;


public class LostUpdate {
    private static final int THREAD_COUNT = 10;
    private static final int INCREMENT_PER_THREAD = 100_000;
    private static final int EXPECTED_RESULT = THREAD_COUNT * INCREMENT_PER_THREAD;

    private static void withLostUpdate() throws InterruptedException {
        class Counter {
            private long val;

            public void increment() {
                val++;
            }

            public long getVal() {
                return val;
            }
        }
        Counter counter = new Counter();
        Thread[] threads = new Thread[THREAD_COUNT];

        for (int i = 0; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100_000; j++) {
                    counter.increment();
                }
                System.out.println(Thread.currentThread().getName() + " finished");
            }, "thread" + i);
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Result: " + counter.getVal() + " | Expected: " + EXPECTED_RESULT);
    }

    private static void synchronizedCounter() throws InterruptedException {
        final class SynchronizedCounter {
            private long val;
            private final Object lock = new Object();

            public void increment() {
                synchronized (lock) {
                    val++;
                }
            }

            public long getVal() {
                synchronized (lock) {
                    return val;
                }
            }
        }

        SynchronizedCounter counter = new SynchronizedCounter();
        Thread[] threads = new Thread[THREAD_COUNT];

        for (int i = 0; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < INCREMENT_PER_THREAD; j++) {
                    counter.increment();
                }
                System.out.println(Thread.currentThread().getName() + " finished");
            }, "thread" + i);

            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Result: " + counter.getVal() + " | Expected: " + EXPECTED_RESULT);
    }

    static void main() throws InterruptedException {
        withLostUpdate();
        System.out.println("========================");
        synchronizedCounter();
    }
}
