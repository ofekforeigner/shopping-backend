package com.shoppingApp.shoppingApp.DTO;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String country,
        String city
) {}
