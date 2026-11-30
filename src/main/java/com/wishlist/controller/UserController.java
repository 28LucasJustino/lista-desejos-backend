package com.wishlist.controller;

import com.wishlist.dto.UpdateProfileRequest;
import com.wishlist.dto.UserProfileResponse;
import com.wishlist.model.User;
import com.wishlist.service.AuthService;
import com.wishlist.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Profile", description = "Endpoints de perfil do utilizador autenticado")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping("/me")
    @Operation(summary = "Obter perfil do utilizador autenticado")
    public ResponseEntity<UserProfileResponse> getProfile(Authentication authentication) {
        User user = authService.getAuthenticatedUser(authentication);
        UserProfileResponse response = userService.getProfile(user);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    @Operation(summary = "Atualizar perfil ou senha do utilizador")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication
    ) {
        User user = authService.getAuthenticatedUser(authentication);
        UserProfileResponse response = userService.updateProfile(user, request);
        return ResponseEntity.ok(response);
    }
}
