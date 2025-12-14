package com.brasilburger.entities;

public class Product {
    private long id;
    private String type;      // BURGER, DRINK, FRIES, COMPLEMENT
    private String name;
    private double price;
    private String imageUrl;
    private boolean isActive;

    public Product() {}

    public Product(long id, String type, String name, double price, String imageUrl, boolean isActive) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.isActive = isActive;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s | %.2f | active=%s",
                id, type, name, price, isActive);
    }
}
