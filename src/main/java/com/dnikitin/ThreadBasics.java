package com.dnikitin;

public class ThreadBasics {

    /*
    Thread.State.NEW
    Thread.State.RUNNABLE - really running or ready to run
    Thread.State.BLOCKED
    Thread.State.WAITING
    Thread.State.TIMED_WAITING
    Thread.State.TERMINATED
     */
    private static void threadTest() {
        Thread thread = new Thread(() -> System.out.println(Thread.currentThread().getState()));
        System.out.println(thread.getState());

        thread.start();

        Thread thread2 = new Thread(new CalculationTask());
        thread2.start();

        Thread thread3 = new MyThread();
        thread3.setName("MyThread");
        thread3.start(); //Task on thread: MyThread
        thread3.run(); //Task on thread: main

        //========================================================
        //sleep do not free monitor of the object
        //wait free monitor of the object
        //that's why truly opens the door for other traits inside synchronized block only wait
        try {
            thread3.sleep(100);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        //========================================================
        //we can't call start two times for one thread -> IllegalThreadStateException
        try {
            thread3.start();
        } catch (IllegalThreadStateException e) {
            System.out.println("Double start call!!!!!!!");
        }
    }

    private static void interruptExample() throws InterruptedException {

        interruptDuringSleep();
        System.out.println("=================================");
        interruptWithoutSleep();
    }

    private static void interruptDuringSleep() throws InterruptedException {
        Thread thread = new Thread(() -> {
            System.out.println(
                    "Thread: " + Thread.currentThread().getName()
            );

            int counter = 1;

            try {
                while (true) {
                    Thread.sleep(1000);
                    System.out.println(counter++);
                }
            } catch (InterruptedException e) {
                System.out.println("Thread was interrupted during sleep");

                /*
                 * sleep() detected the interruption,
                 * stopped waiting, cleared the interrupt status
                 * and threw InterruptedException.
                 */
                System.out.println("Interrupted status in catch: " + Thread.currentThread().isInterrupted()); // false

                /*
                 * In production code we would usually restore
                 * the status if interruption is not propagated.
                 */
                Thread.currentThread().interrupt();
                System.out.println("Status after restoring: " + Thread.currentThread().isInterrupted()); // true
            }
        }, "sleeping-worker");

        thread.start();

        Thread.sleep(6000);

        thread.interrupt();
        thread.join();
    }

    private static void interruptWithoutSleep() throws InterruptedException {
        Thread thread = new Thread(() -> {
            System.out.println("Thread: " + Thread.currentThread().getName());

            long counter = 0;

            while (!Thread.currentThread().isInterrupted()) {
                counter++;
            }

            /*
             * The thread was interrupted during normal execution.
             * No interruptible blocking method consumed the status,
             * so it is still true.
             */
            System.out.println("Thread left the loop");
            System.out.println(Thread.currentThread().isInterrupted()); // true; does not clear the status
            System.out.println(Thread.interrupted()); // true; clears the status
            System.out.println(Thread.interrupted()); // false
            System.out.println("Counter: " + counter);
        }, "cpu-worker");

        thread.start();

        Thread.sleep(10);

        thread.interrupt();
        thread.join();
    }

    private static void daemonDemo() {
        Thread thread = new Thread(() -> System.out.println("I'm daemon thread: " + Thread.currentThread().getName()));
        thread.setDaemon(true);

        //will be finished as last after all worker threads and main thread
        //no join needed
        thread.start();
    }

    static void main() {
        threadTest();
        System.out.println("=======================");

        try {
            interruptExample();
        } catch (InterruptedException _) {
            throw new RuntimeException();
        }

        System.out.println("=======================");
        daemonDemo();
    }
}

class CalculationTask implements Runnable {

    @Override
    public void run() {
        System.out.println("Task on thread: " + Thread.currentThread().getName());
    }
}

class MyThread extends Thread {

    @Override
    public void run() {
        System.out.println("Task on thread: " + Thread.currentThread().getName());
    }
}

