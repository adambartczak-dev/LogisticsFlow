package com.logisticsflow;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class VirtualThreadDemo {

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        long startTime = System.nanoTime();

        try (ExecutorService executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {

            List<Future<String>> results =
                    new ArrayList<>();

            for (int i = 1; i <= 5; i++) {

                int orderId = i;

                Future<String> result = executor.submit(() -> {

                    Thread thread = Thread.currentThread();

                    System.out.println(
                            "Processing order " + orderId +
                                    " | Virtual: " +
                                    thread.isVirtual()
                    );

                    Thread.sleep(1000);

                    return "Completed order " + orderId;
                });

                results.add(result);
            }

            for (Future<String> result : results) {

                System.out.println(result.get());
            }
        }

        long elapsedTime =
                (System.nanoTime() - startTime) / 1_000_000;

        System.out.println(
                "Total processing time: " +
                        elapsedTime + " ms"
        );
    }
}