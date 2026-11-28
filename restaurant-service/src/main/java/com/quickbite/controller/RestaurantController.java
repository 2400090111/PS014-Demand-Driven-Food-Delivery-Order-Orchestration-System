package com.quickbite.controller;

import com.quickbite.dto.RestaurantRequest;
import com.quickbite.entity.Restaurant;
import com.quickbite.repository.RestaurantRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantRepository repo;

    public RestaurantController(RestaurantRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Restaurant> all() { return repo.findAll(); }

    @GetMapping("/{id}")
    public Restaurant get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Restaurant not found"));
    }

    @PostMapping
    public Restaurant create(@RequestHeader("X-User-Id") Long ownerId,
                              @RequestBody RestaurantRequest request) {
        Restaurant r = new Restaurant();
        r.setName(request.name());
        r.setAddress(request.address());
        r.setOwnerId(ownerId);
        return repo.save(r);
    }

    @PutMapping("/{id}")
    public Restaurant update(@RequestHeader("X-User-Id") Long ownerId,
                             @PathVariable Long id,
                             @RequestBody RestaurantRequest request) {
        Restaurant r = repo.findById(id).orElseThrow(() -> new RuntimeException("Restaurant not found"));
        if (!r.getOwnerId().equals(ownerId)) throw new RuntimeException("Not restaurant owner");
        r.setName(request.name());
        r.setAddress(request.address());
        return repo.save(r);
    }
}
