package com.dnikitin;

public class SynchronizedAndMultithreadingProblems {

    private static void raceConditionDemo()
            throws InterruptedException {

        final class Counter {
            int value;

            void increment() {
                /*
                 * Not atomic:
                 * 1. read value
                 * 2. calculate value + 1
                 * 3. write the result
                 */
                value++;
            }
        }

        Counter counter = new Counter();

        Runnable incrementer = () -> {
            for (int i = 0; i < 100_000; i++) {
                counter.increment();
            }
        };

        Thread thread1 = new Thread(incrementer, "race-worker-1");
        Thread thread2 = new Thread(incrementer, "race-worker-2");

        long start = System.nanoTime();

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        long elapsed = System.nanoTime() - start;

        /*
         * join() guarantees visibility for the main thread,
         * but it does not prevent lost updates between workers.
         */
        System.out.println("Race result: " + counter.value);
        System.out.println("Elapsed ns: " + elapsed);
    }

    private static void problems() {
        /*
         * Atomicity:
         * Does an operation appear indivisible with respect to other threads?
         */
        int value = 5;
        value++; // Not an atomic read-modify-write operation.

        /*
         * Visibility:
         * When is a write performed by one thread guaranteed to be observed by another thread?
         * A happens-before relationship is required for such a guarantee.
         */

        /*
         * Ordering:
         * In which order may operations be observed by another thread?
         *
         * The compiler, JIT and CPU may reorder operations
         * provided single-threaded semantics are preserved.
         * Synchronization constrains cross-thread observations.
         */
    }

    /*
     * Every Java object can be used as an intrinsic lock.
     *
     * A synchronized block acquires the monitor associated with
     * the exact object passed to synchronized.
     *
     * A thread waiting to acquire an owned intrinsic monitor is in Thread.State.BLOCKED.
     *
     * An unlock of monitor M happens-before every subsequent successful lock of the same monitor M.
     *
     * Synchronized provides both mutual exclusion and memory visibility / ordering guarantees.
     */
    private static void synchronizedDemo()
            throws InterruptedException {

        final class ClassWithLock {
            private final Object lock = new Object();
            private int value;

            public void increment() {
                synchronized (lock) {
                    value++;
                }
            }

            public int getValue() {
                synchronized (lock) {
                    return value;
                }
            }

            /*
             * Acquires this object's monitor.
             * This is not the same monitor as the private lock field.
             */
            public synchronized void synchronizedMethod() {
                // Critical section guarded by this.
            }

            /*
             * Semantically uses the same monitor as the synchronized
             * instance method above.
             */
            public void synchronizedWithThisMethod() {
                synchronized (this) {
                    // Critical section guarded by this.
                }
            }

            /*
             * Acquires the monitor associated with
             * ClassWithLock.class.
             */
            public static synchronized void staticSynchronizedMethod() {
                // Critical section guarded by ClassWithLock.class.
            }

            /*
             * Uses the same monitor as staticSynchronizedMethod().
             */
            public static void synchronizedOnClassObject() {
                synchronized (ClassWithLock.class) {
                    // Critical section guarded by ClassWithLock.class.
                }
            }
        }

        ClassWithLock counter = new ClassWithLock();

        Runnable incrementer = () -> {
            for (int i = 0; i < 100_000; i++) {
                counter.increment();
            }
        };

        Thread thread1 = new Thread(incrementer, "sync-worker-1");
        Thread thread2 = new Thread(incrementer, "sync-worker-2");

        long start = System.nanoTime();

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        long elapsed = System.nanoTime() - start;

        System.out.println("Synchronized result: " + counter.getValue());
        System.out.println("Elapsed ns: " + elapsed);
    }

    private static void reentrantDemo() throws InterruptedException {

        final class TestReentrantMonitor {

            public synchronized void first() {
                System.out.println(Thread.currentThread().getName() + ": inside first synchronized method");

                /*
                 * The current thread already owns this monitor.
                 * Java intrinsic monitors are reentrant, so the same
                 * thread can acquire the same monitor again.
                 */
                second();
            }

            public synchronized void second() {
                System.out.println(Thread.currentThread().getName() + ": inside second synchronized method");
                System.out.println("Owns this monitor: " + Thread.holdsLock(this));
            }
        }

        TestReentrantMonitor monitor = new TestReentrantMonitor();
        Thread thread = new Thread(monitor::first, "reentrant-worker");

        thread.start();
        thread.join();
    }

    /*
     * Volatile provides visibility and ordering guarantees.
     * It does not provide mutual exclusion and is therefore not
     * a lightweight replacement for synchronized.
     *
     * A volatile write happens-before a subsequent volatile read
     * of the same variable that observes that write.
     *
     * Volatile does not wake a sleeping or blocked thread.
     */
    private static void volatileDemo() throws InterruptedException {

        final class BooleanFlag {
            volatile boolean running = true;
        }

        final class Counter {
            long value;
        }

        BooleanFlag flag = new BooleanFlag();
        Counter counter = new Counter();

        Thread incrementer = new Thread(() -> {
            while (flag.running) {
                /*
                 * Only this thread modifies counter.value,
                 * so there is no lost-update race between writers.
                 */
                counter.value++;
            }
        }, "incrementer");

        Thread stopper = new Thread(() -> {
            /*
             * This volatile write will become visible to the
             * incrementer's subsequent volatile reads.
             */
            flag.running = false;
        }, "stopper");

        incrementer.start();

        /*
         * This delay is used only to let the worker perform some
         * work. sleep() is not a synchronization mechanism.
         */
        Thread.sleep(100);

        stopper.start();

        stopper.join();
        incrementer.join();

        /*
         * The main thread sees the final counter value because
         * incrementer's actions happen-before the successful
         * return from incrementer.join().
         */
        System.out.println("Final counter value: " + counter.value);
    }

    static void main() throws InterruptedException {

        raceConditionDemo();

        System.out.println("=====================");

        synchronizedDemo();

        System.out.println("=====================");

        reentrantDemo();

        System.out.println("=====================");

        volatileDemo();
    }
}