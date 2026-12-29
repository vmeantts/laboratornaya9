package org.example.task3;

import org.example.task2.Order;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ExecutorShoeWarehouse {

    private final Queue<Order> orders = new LinkedList<>();
    private final int capacity;

    private final ExecutorService consumerExecutor =
            Executors.newFixedThreadPool(2);

    public ExecutorShoeWarehouse(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void receiveOrder(Order order)
            throws InterruptedException {

        while (orders.size() >= capacity) {
            wait();
        }

        orders.add(order);

        System.out.println("Получен заказ: " + order);
        System.out.println("Заказов на складе: " + orders.size());

        notifyAll();
    }

    public synchronized Order fulfillOrder()
            throws InterruptedException {

        while (orders.isEmpty()) {
            wait();
        }

        Order order = orders.poll();

        System.out.println(
                Thread.currentThread().getName() +
                        " обработал заказ: " + order
        );

        System.out.println("Заказов на складе: " + orders.size());

        notifyAll();

        return order;
    }

    public List<Future<?>> startConsumers(
            int consumerCount,
            int ordersPerConsumer) {

        List<Future<?>> futures = new java.util.ArrayList<>();

        for (int i = 0; i < consumerCount; i++) {

            int consumerNumber = i + 1;

            Future<?> future = consumerExecutor.submit(() -> {

                try {
                    for (int j = 0; j < ordersPerConsumer; j++) {
                        fulfillOrder();
                    }

                    System.out.println(
                            "Consumer-" + consumerNumber +
                                    " завершил работу."
                    );

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            futures.add(future);
        }

        return futures;
    }

    public void shutdown() {
        consumerExecutor.shutdown();

        try {
            if (!consumerExecutor.awaitTermination(
                    10, TimeUnit.SECONDS)) {
                consumerExecutor.shutdownNow();
            }

        } catch (InterruptedException e) {
            consumerExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
