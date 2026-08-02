package com.dnikitin.tasks;

public class InterruptMeIfYouCan {
    private static final class Worker implements Runnable {
        private final int sleepTime;
        private long counter = 0;

        public Worker(int a) {
            sleepTime = a;
        }

        @Override
        public void run() {
            System.out.println("Worker started");

            try {
                int chunkIdx = 1;
                while (!Thread.currentThread().isInterrupted()) {

                    if(!performCpuChunk()) {
                        System.out.println("Interrupted during chunk " + chunkIdx);
                        return;
                    }
                    System.out.println("Chunk " + chunkIdx + " : result " + counter);
                    System.out.println("Chunk " + chunkIdx + " completed");

                    System.out.println("Sleep for " + sleepTime + " ms");
                    chunkIdx++;
                    Thread.sleep(sleepTime);
                }
            } catch (InterruptedException e) {
                System.out.println("The interruption was observed by sleep()");
                Thread.currentThread().interrupt();
            } finally {
                resetCounterToZero();
            }
        }

        private boolean performCpuChunk() {
            for(int i = 0; i < 1_000_000; i++) {
                if(Thread.currentThread().isInterrupted()) {
                    return false;
                }
                counter++;
            }
            return true;
        }

        private void resetCounterToZero() {
            System.out.println("Cleanup completed");
            counter = 0;
        }
    }

    static void main() throws InterruptedException{
        Worker worker = new Worker(1);
        Thread thread = new Thread(worker);

        System.out.println("Before start state: " + thread.getState());
        thread.start();
        System.out.println("Before interrupt state: " + thread.getState());
        Thread.sleep(100);
        thread.interrupt();
        thread.join();
        System.out.println(worker.counter);
        System.out.println("After interrupt state: " + thread.getState());
    }
}
