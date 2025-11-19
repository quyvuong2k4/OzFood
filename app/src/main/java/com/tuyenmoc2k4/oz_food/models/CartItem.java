package com.tuyenmoc2k4.oz_food.models;

public class CartItem {
    private String foodId;
    private String name;
    private String image;
    private double price;
    private int quantity;
    private int discount;

    public CartItem() {
    }

    public CartItem(String foodId, String name, String image, double price, int quantity, int discount) {
        this.foodId = foodId;
        this.name = name;
        this.image = image;
        this.price = price;
        this.quantity = quantity;
        this.discount = discount;
    }

    public String getFoodId() {
        return foodId;
    }

    public void setFoodId(String foodId) {
        this.foodId = foodId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }

    public double getTotalPrice() {
        return price * quantity;
    }
}
