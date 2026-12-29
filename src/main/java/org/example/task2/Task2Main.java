package org.example.task2;

import java.util.Random;

public class Task2Main {

    private static final int TOTAL_ORDERS = 10;
    private static final int CONSUMERS = 2;
    private static final int ORDERS_PER_CONSUMER = 5;

    public static void main(String[] args) {

        ShoeWarehouse warehouse = new ShoeWarehouse(3);
        Random random = new Random();

        Thread producer = new Thread(() -> {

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

        }, "Producer");

        Thread[] consumers = new Thread[CONSUMERS];

        for (int i = 0; i < CONSUMERS; i++) {

            consumers[i] = new Thread(() -> {

                try {
                    for (int j = 0; j < ORDERS_PER_CONSUMER; j++) {
                        warehouse.fulfillOrder();
                    }

                    System.out.println(
                            Thread.currentThread().getName() +
                                    " завершил работу."
                    );

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

            }, "Consumer-" + (i + 1));
        }

        for (Thread consumer : consumers) {
            consumer.start();
        }

        producer.start();

        try {
            producer.join();

            for (Thread consumer : consumers) {
                consumer.join();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Все заказы обработаны.");
    }
}
