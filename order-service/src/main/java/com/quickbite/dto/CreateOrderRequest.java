package com.quickbite.dto;
public record CreateOrderRequest(Long restaurantId, Double amount, String deliveryAddress) {}
