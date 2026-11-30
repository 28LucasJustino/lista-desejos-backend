package com.wishlist.service;

import com.wishlist.dto.UpdateProfileRequest;
import com.wishlist.dto.UserProfileResponse;
import com.wishlist.exception.ResourceNotFoundException;
import com.wishlist.model.ItemStatus;
import com.wishlist.model.User;
import com.wishlist.model.WishItem;
import com.wishlist.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(User user) {
        User freshUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado."));

        List<WishItem> items = freshUser.getItems();
        int totalItems = items.size();
        BigDecimal totalValue = items.stream()
                .map(WishItem::getEstimatedPrice)
                .filter(p -> p != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int purchased = (int) items.stream().filter(it -> it.getStatus() == ItemStatus.PURCHASED).count();
        int pending = (int) items.stream().filter(it -> it.getStatus() == ItemStatus.PENDING).count();

        UserProfileResponse res = new UserProfileResponse();
        res.setId(freshUser.getId());
        res.setName(freshUser.getName());
        res.setEmail(freshUser.getEmail());
        res.setRole(freshUser.getRole());
        res.setCreatedAt(freshUser.getCreatedAt());
        res.setTotalItems(totalItems);
        res.setTotalEstimatedValue(totalValue);
        res.setPurchasedItems(purchased);
        res.setPendingItems(pending);
        return res;
    }

    @Transactional
    public UserProfileResponse updateProfile(User user, UpdateProfileRequest request) {
        User freshUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizador não encontrado."));

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            freshUser.setName(request.getName().trim());
        }

        if (request.getNewPassword() != null && !request.getNewPassword().trim().isEmpty()) {
            if (request.getCurrentPassword() == null || !passwordEncoder.matches(request.getCurrentPassword(), freshUser.getPasswordHash())) {
                throw new IllegalArgumentException("A senha atual informada está incorreta.");
            }
            freshUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword().trim()));
        }

        User saved = userRepository.save(freshUser);
        return getProfile(saved);
    }
}
