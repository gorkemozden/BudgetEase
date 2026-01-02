package com.example.budgetease.models;

public class Home {
    private String categoryName;
    private double totalAmount;
    private String colorCode;

    public Home(String categoryName, double totalAmount, String colorCode) {
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.colorCode = colorCode;
    }

    public String getCategoryName() { return categoryName; }
    public double getTotalAmount() { return totalAmount; }
    public String getColorCode() { return colorCode; }
}