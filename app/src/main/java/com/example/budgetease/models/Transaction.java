package com.example.budgetease.models;

public class Transaction {
    private String id;
    private String title;
    private double amount;
    private String type;     // "Income" veya "Expense" olacak
    private String category; // Seçilen kategori (Örn: "Food")
    private String date;     // Örn: "15/12/2025"

    public Transaction() { } // Firebase için boş constructor şart

    public Transaction(String id, String title, double amount, String type, String category, String date) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
    }

    // Getter ve Setterlar
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}