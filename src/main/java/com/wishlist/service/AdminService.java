package com.wishlist.service;

import com.wishlist.dto.AdminStatsResponse;
import com.wishlist.dto.AdminUserResponse;
import com.wishlist.exception.ResourceNotFoundException;
import com.wishlist.model.ItemStatus;
import com.wishlist.model.Priority;
import com.wishlist.model.Role;
import com.wishlist.model.User;
import com.wishlist.model.WishItem;
import com.wishlist.repository.UserRepository;
import com.wishlist.repository.WishItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final WishItemRepository wishItemRepository;

    public AdminService(UserRepository userRepository, WishItemRepository wishItemRepository) {
        this.userRepository = userRepository;
        this.wishItemRepository = wishItemRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse getPlatformStats() {
        long totalUsers = userRepository.count();
        List<WishItem> allItems = wishItemRepository.findAll();

        long totalItems = allItems.size();
        BigDecimal totalValue = allItems.stream()
                .map(WishItem::getEstimatedPrice)
                .filter(p -> p != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long highPriority = allItems.stream().filter(it -> it.getPriority() == Priority.HIGH).count();
        long purchased = allItems.stream().filter(it -> it.getStatus() == ItemStatus.PURCHASED).count();
        long pending = allItems.stream().filter(it -> it.getStatus() == ItemStatus.PENDING).count();
        long reserved = allItems.stream().filter(it -> it.getStatus() == ItemStatus.RESERVED).count();

        AdminStatsResponse stats = new AdminStatsResponse();
        stats.setTotalUsers(totalUsers);
        stats.setTotalItems(totalItems);
        stats.setTotalEstimatedValue(totalValue);
        stats.setHighPriorityCount(highPriority);
        stats.setPurchasedCount(purchased);
        stats.setPendingCount(pending);
        stats.setReservedCount(reserved);
        return stats;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(u -> {
            AdminUserResponse dto = new AdminUserResponse();
            dto.setId(u.getId());
            dto.setName(u.getName());
            dto.setEmail(u.getEmail());
            dto.setRole(u.getRole());
            dto.setCreatedAt(u.getCreatedAt());

            List<WishItem> items = u.getItems();
            dto.setItemsCount(items != null ? items.size() : 0);

            BigDecimal val = items != null ? items.stream()
                    .map(WishItem::getEstimatedPrice)
                    .filter(p -> p != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;
            dto.setTotalValue(val);

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public AdminUserResponse changeUserRole(UUID userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado com ID: " + userId));

        user.setRole(newRole);
        User saved = userRepository.save(user);

        AdminUserResponse dto = new AdminUserResponse();
        dto.setId(saved.getId());
        dto.setName(saved.getName());
        dto.setEmail(saved.getEmail());
        dto.setRole(saved.getRole());
        dto.setCreatedAt(saved.getCreatedAt());
        dto.setItemsCount(saved.getItems() != null ? saved.getItems().size() : 0);
        return dto;
    }

    @Transactional
    public void deleteUser(UUID userId, User executingAdmin) {
        if (executingAdmin.getId().equals(userId)) {
            throw new IllegalArgumentException("Um administrador não pode excluir a sua própria conta.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado com ID: " + userId));

        userRepository.delete(user);
    }
}
