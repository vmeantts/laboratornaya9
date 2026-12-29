package org.example.task3;

import org.example.task2.Order;
import org.example.task2.ShoeWarehouse;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Task3Main {

    private static final int TOTAL_ORDERS = 10;
    private static final int CONSUMERS = 2;
    private static final int ORDERS_PER_CONSUMER = 5;

    public static void main(String[] args) {

        ExecutorShoeWarehouse warehouse =
                new ExecutorShoeWarehouse(3);

        ExecutorService producerExecutor =
                Executors.newSingleThreadExecutor();

        Random random = new Random();

        List<Future<?>> consumerTasks = warehouse.startConsumers(
                CONSUMERS,
                ORDERS_PER_CONSUMER
        );

        Future<?> producerTask = producerExecutor.submit(() -> {

            try {
                for (int i = 1; i <= TOTAL_ORDERS; i++) {

                    String shoeType = ShoeWarehouse.SHOE_TYPES.get(
                            random.nextInt(ShoeWarehouse.SHOE_TYPES.size())
                    );

                    int quantity = random.nextInt(5) + 1;

                    Order order = new Order(i, shoeType, quantity);

                    warehouse.receiveOrder(order);
                }

                System.out.println("Производитель завершил работу.");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        try {

            producerTask.get();

            for (Future<?> consumerTask : consumerTasks) {
                consumerTask.get();
            }

            System.out.println("Все заказы обработаны.");

        } catch (Exception e) {
            e.printStackTrace();

        } finally {

            producerExecutor.shutdown();
            warehouse.shutdown();

            try {
                if (!producerExecutor.awaitTermination(
                        10, TimeUnit.SECONDS)) {
                    producerExecutor.shutdownNow();
                }

            } catch (InterruptedException e) {
                producerExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
