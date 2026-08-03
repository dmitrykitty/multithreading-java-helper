package com.dnikitin.tasks;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.Queue;

public class BackgroundProcessWorker {
    enum State {
        NEW, RUNNING, CLOSED
    }

    class BackgroundProcessor implements AutoCloseable {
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
                //it does not block lock for a long time because the worker thread is responsible for running runLoop()
                worker.start();
            }
        }

        public void submit(Runnable task) {
            Objects.requireNonNull(task, "Task must not be null");
            synchronized (lock) {
                if (state != State.RUNNING) {
                    throw new IllegalStateException("Worker wasn't started yet or already finished");
                }
                tasks.add(task);
                lock.notifyAll();
            }
        }

        @Override
        public void close() {
            synchronized (lock) {
                if (state == State.NEW) {
                    state = State.CLOSED;
                    return;
                }

                state = State.CLOSED;
            }

            if(worker != null) {
                worker.interrupt();

                boolean isInterrupted = false;
                boolean isFinished = false;

                while (!isFinished) {
                    try {
                        worker.join();
                        isFinished = true;
                    } catch (InterruptedException e) {
                        isInterrupted = true;
                    }
                }

                if (isInterrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        //WORKER THREAD
        private void runLoop() {
            Runnable task;
            try {
                while (true) {
                    synchronized (lock) {
                        while (tasks.isEmpty() && state == State.RUNNING) {
                            lock.wait();
                        }

                        if (state == State.CLOSED) {
                            System.out.println("Processor is closed, worker is stopping");
                            return;
                        }

                        task = tasks.remove();
                    }

                    //exception from task should't kill worker
                    try {
                        task.run();
                    } catch (RuntimeException e) {
                        System.err.println("Task failed: " + e.getMessage());
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("Was interrupted during waiting for a task");
                Thread.currentThread().interrupt();
            }
        }
    }
}

