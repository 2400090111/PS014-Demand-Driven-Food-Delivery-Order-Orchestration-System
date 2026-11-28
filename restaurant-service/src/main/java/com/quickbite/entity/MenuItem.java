package com.quickbite.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "menu_items")
public class MenuItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long restaurantId;
    @Column(nullable = false) private String name;
    private String description;
    @Column(nullable = false) private Double price;
    @Column(nullable = false) private boolean available = true;

    public Long getId() { return id; }
    public Long getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public void setId(Long id) { this.id = id; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(Double price) { this.price = price; }
    public void setAvailable(boolean available) { this.available = available; }
}
