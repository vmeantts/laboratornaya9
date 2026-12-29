// Лабораторная работа №9


package org.example;

import org.example.task1.Task1Main;
import org.example.task2.Task2Main;
import org.example.task3.Task3Main;

public class Main {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Укажите номер задания: 1, 2 или 3");
            return;
        }

        switch (args[0]) {

            case "1" -> Task1Main.main(new String[0]);

            case "2" -> Task2Main.main(new String[0]);

            case "3" -> Task3Main.main(new String[0]);

            default -> System.out.println("Неизвестное задание.");
        }
    }
}
