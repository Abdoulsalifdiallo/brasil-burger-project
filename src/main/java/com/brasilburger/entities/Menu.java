package com.brasilburger.entities;

public class Menu {
    private long id;
    private String name;
    private String imageUrl;
    private boolean isActive;

    public Menu() {}

    public Menu(long id, String name, String imageUrl, boolean isActive) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.isActive = isActive;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() {
        return String.format("#%d | %s | active=%s", id, name, isActive);
    }
}
