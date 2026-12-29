package org.example.task2;

public record Order(int id, String shoeType, int quantity) {

    @Override
    public String toString() {
        return "Заказ №" + id +
                ", обувь: " + shoeType +
                ", количество: " + quantity;
    }
}
