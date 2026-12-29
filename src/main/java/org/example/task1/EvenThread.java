package org.example.task1;

public class EvenThread extends Thread {

    @Override
    public void run() {
        System.out.println("Чётные числа:");

        for (int i = 2; i <= 10; i += 2) {
            System.out.println("Even: " + i);
        }
    }
}
