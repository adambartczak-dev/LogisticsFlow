package com.logisticsflow;

public class ThreadDemo {

    public static void main(String[] args)
            throws InterruptedException {

        System.out.println(
                "Main thread: " +
                        Thread.currentThread().getName()
        );

        Runnable firstTask = () ->
                processOrder("ORD-001");

        Runnable secondTask = () ->
                processOrder("ORD-002");

        Thread firstThread = new Thread(
                firstTask,
                "Order-Worker-1"
        );

        Thread secondThread = new Thread(
                secondTask,
                "Order-Worker-2"
        );

        firstThread.start();
        secondThread.start();

        firstThread.join();
        secondThread.join();

        System.out.println("All orders processed.");
    }

    private static void processOrder(String orderNumber) {

        String threadName = Thread.currentThread().getName();

        System.out.println(
                threadName + " started: " + orderNumber
        );

        try {

            Thread.sleep(1000);

            System.out.println(
                    threadName + " completed: " + orderNumber
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            System.out.println(
                    threadName + " interrupted."
            );
        }
    }
}