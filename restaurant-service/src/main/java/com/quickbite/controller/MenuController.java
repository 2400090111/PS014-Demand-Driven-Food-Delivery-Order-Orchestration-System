package com.quickbite.controller;

import com.quickbite.dto.MenuItemRequest;
import com.quickbite.entity.MenuItem;
import com.quickbite.entity.Restaurant;
import com.quickbite.repository.MenuItemRepository;
import com.quickbite.repository.RestaurantRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/menu")
public class MenuController {
    private final MenuItemRepository menuRepo;
    private final RestaurantRepository restaurantRepo;

    public MenuController(MenuItemRepository menuRepo, RestaurantRepository restaurantRepo) {
        this.menuRepo = menuRepo;
        this.restaurantRepo = restaurantRepo;
    }

    @GetMapping
    public List<MenuItem> list(@PathVariable Long restaurantId) {
        return menuRepo.findByRestaurantId(restaurantId);
    }

    @PostMapping
    public MenuItem add(@RequestHeader("X-User-Id") Long ownerId,
                        @PathVariable Long restaurantId,
                        @RequestBody MenuItemRequest request) {
        Restaurant restaurant = ownerRestaurant(restaurantId, ownerId);
        MenuItem item = new MenuItem();
        item.setRestaurantId(restaurant.getId());
        item.setName(request.name());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setAvailable(request.available() == null || request.available());
        return menuRepo.save(item);
    }

    @PutMapping("/{menuId}")
    public MenuItem update(@RequestHeader("X-User-Id") Long ownerId,
                           @PathVariable Long restaurantId,
                           @PathVariable Long menuId,
                           @RequestBody MenuItemRequest request) {
        ownerRestaurant(restaurantId, ownerId);
        MenuItem item = menuRepo.findById(menuId).orElseThrow(() -> new RuntimeException("Menu item not found"));
        if (!item.getRestaurantId().equals(restaurantId)) throw new RuntimeException("Menu item does not belong to restaurant");
        item.setName(request.name());
        item.setDescription(request.description());
        item.setPrice(request.price());
        if (request.available() != null) item.setAvailable(request.available());
        return menuRepo.save(item);
    }

    @DeleteMapping("/{menuId}")
    public void delete(@RequestHeader("X-User-Id") Long ownerId,
                       @PathVariable Long restaurantId,
                       @PathVariable Long menuId) {
        ownerRestaurant(restaurantId, ownerId);
        MenuItem item = menuRepo.findById(menuId).orElseThrow(() -> new RuntimeException("Menu item not found"));
        if (!item.getRestaurantId().equals(restaurantId)) throw new RuntimeException("Menu item does not belong to restaurant");
        menuRepo.delete(item);
    }

    private Restaurant ownerRestaurant(Long restaurantId, Long ownerId) {
        Restaurant r = restaurantRepo.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        if (!r.getOwnerId().equals(ownerId)) throw new RuntimeException("Not restaurant owner");
        return r;
    }
}
