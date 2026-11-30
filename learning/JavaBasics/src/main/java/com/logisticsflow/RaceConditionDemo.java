package com.logisticsflow;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class RaceConditionDemo {

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        Counter unsafeCounter = new Counter();
        Counter safeCounter = new Counter();

        CyclicBarrier barrier = new CyclicBarrier(2);

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(2)) {

            System.out.println("=== Without synchronization ===");

            Future<?> firstUnsafe = executor.submit(() -> {

                unsafeCounter.incrementUnsafe(barrier);

                return null;
            });

            Future<?> secondUnsafe = executor.submit(() -> {

                unsafeCounter.incrementUnsafe(barrier);

                return null;
            });

            firstUnsafe.get();
            secondUnsafe.get();

            System.out.println("Expected: 2");
            System.out.println(
                    "Actual: " + unsafeCounter.getValue()
            );

            System.out.println();
            System.out.println("=== With synchronization ===");

            Future<?> firstSafe = executor.submit(
                    safeCounter::incrementSafely
            );

            Future<?> secondSafe = executor.submit(
                    safeCounter::incrementSafely
            );

            firstSafe.get();
            secondSafe.get();

            System.out.println("Expected: 2");
            System.out.println(
                    "Actual: " + safeCounter.getValue()
            );
        }
    }

    private static class Counter {

        private int value;

        public void incrementUnsafe(CyclicBarrier barrier)
                throws InterruptedException,
                BrokenBarrierException {

            int previousValue = value;

            barrier.await();

            value = previousValue + 1;
        }

        public synchronized void incrementSafely() {

            value++;
        }

        public int getValue() {
            return value;
        }
    }
}