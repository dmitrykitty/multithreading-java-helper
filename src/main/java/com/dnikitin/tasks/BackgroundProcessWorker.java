package com.dnikitin.tasks;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;

public class BackgroundProcessWorker {
    enum State {
        NEW, RUNNING, CLOSED
    }

    class BackgroundProcessor implements AutoCloseable {
        private static final short MAX_TASKS = 256;
        private State state = State.NEW;
        private final Queue<Runnable> tasks = new ArrayDeque<>();
        private final Object lock = new Object();
        private Thread worker;

        public void start() {
            synchronized (lock) {
                if (state != State.NEW) {
                    throw new IllegalStateException("Process was already started or finished");
                }
                state = State.RUNNING;
                worker = new Thread(this::runLoop);
                worker.start();
            }
        }

        public void submit(Runnable task) {
            try {
                synchronized (lock) {
                    if(state.equals(State.NEW) || state.equals(State.CLOSED)) {
                        throw new IllegalStateException("Worker wasn't started yet or already finished");
                    }
                    while (tasks.size() >= MAX_TASKS && state.equals(State.RUNNING)) {
                        lock.wait();
                    }
                    if(state != State.RUNNING) {
                        throw new IllegalStateException();
                    }
                    tasks.add(task);
                    lock.notifyAll();
                }
            } catch (InterruptedException e) {
                //...
            }
        }

        @Override
        public void close() {
            worker.interrupt();
        }

        //WORKER LOOP
        private void runLoop() {
            Runnable task;
            try {
                while (true) {
                    synchronized (lock) {
                        while (tasks.isEmpty() && !Thread.currentThread().isInterrupted()) {
                            lock.wait();
                        }

                        if (Thread.currentThread().isInterrupted()) {
                            return;
                        }

                        task = tasks.remove();
                        lock.notifyAll();
                    }
                    task.run();
                }
            } catch (InterruptedException e) {
                System.out.println("Was interrupted during waiting for a task");
                //to set interrupt state to true
                Thread.currentThread().interrupt();
            } finally {
                state = State.CLOSED;
            }
        }
    }
}

