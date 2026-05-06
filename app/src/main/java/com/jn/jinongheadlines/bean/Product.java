package com.jn.jinongheadlines.bean;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int imageResId;
    private String name;
    private double price;
    private String description;
    private int quantity;

    public Product() {}

    public Product(int id, int imageResId, String name, double price, String description) {
        this.id = id;
        this.imageResId = imageResId;
        this.name = name;
        this.price = price;
        this.description = description;
        this.quantity = 1;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
