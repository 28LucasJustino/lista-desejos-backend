package com.wishlist.dto;

import com.wishlist.model.Role;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class UserProfileResponse {
    private UUID id;
    private String name;
    private String email;
    private Role role;
    private LocalDateTime createdAt;
    private int totalItems;
    private BigDecimal totalEstimatedValue;
    private int purchasedItems;
    private int pendingItems;

    public UserProfileResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public BigDecimal getTotalEstimatedValue() {
        return totalEstimatedValue;
    }

    public void setTotalEstimatedValue(BigDecimal totalEstimatedValue) {
        this.totalEstimatedValue = totalEstimatedValue;
    }

    public int getPurchasedItems() {
        return purchasedItems;
    }

    public void setPurchasedItems(int purchasedItems) {
        this.purchasedItems = purchasedItems;
    }

    public int getPendingItems() {
        return pendingItems;
    }

    public void setPendingItems(int pendingItems) {
        this.pendingItems = pendingItems;
    }
}
