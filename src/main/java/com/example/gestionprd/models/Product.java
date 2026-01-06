package com.example.gestionprd.models;

public class Product {
    private int id;
    private String name;
    private double price;
    private int stock;
    private String status;

    public Product() {}

    public Product(String name, double price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
        calculateStatus();
    }


    public void calculateStatus() {
        if (stock <= 0) {
            this.status = "rupture";
        } else if (stock < 10) {
            this.status = "limité";
        } else {
            this.status = "disponible";
        }
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        calculateStatus();
    }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        this.stock = stock;
        calculateStatus();
    }

    public String getStatus() {
        if (status == null) {
            calculateStatus();
        }
        return status;
    }

    public void setStatus(String status) { this.status = status; }


    @Override
    public String toString() {
        return name + " (" + price + "€)";
    }
}