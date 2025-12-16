package com.example.budgetease.models;

public class Category {
    private String id;          // Firebase'deki benzersiz kimlik (örn: "-Nzk123...")
    private String name;        // Kategori adı (örn: "Yemek")
    private String colorCode;

    public Category() {

    }

    public Category(String id, String name, String colorCode) {
        this.id = id;
        this.name = name;
        this.colorCode = colorCode;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getColorCode() {
        return colorCode;
    }
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }

}

