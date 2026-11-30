package com.wishlist.controller;

import com.wishlist.dto.AdminStatsResponse;
import com.wishlist.dto.AdminUserResponse;
import com.wishlist.dto.ChangeRoleRequest;
import com.wishlist.model.Role;
import com.wishlist.model.User;
import com.wishlist.service.AdminService;
import com.wishlist.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin Management", description = "Endpoints de administração da plataforma (exclusivo para administradores)")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;
    private final AuthService authService;

    public AdminController(AdminService adminService, AuthService authService) {
        this.adminService = adminService;
        this.authService = authService;
    }

    private void checkAdminAccess(Authentication authentication) {
        User user = authService.getAuthenticatedUser(authentication);
        if (user.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Acesso negado: apenas administradores podem aceder a esta funcionalidade.");
        }
    }

    @GetMapping("/stats")
    @Operation(summary = "Estatísticas globais da plataforma")
    public ResponseEntity<AdminStatsResponse> getStats(Authentication authentication) {
        checkAdminAccess(authentication);
        return ResponseEntity.ok(adminService.getPlatformStats());
    }

    @GetMapping("/users")
    @Operation(summary = "Listar todos os utilizadores registados")
    public ResponseEntity<List<AdminUserResponse>> getUsers(Authentication authentication) {
        checkAdminAccess(authentication);
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PatchMapping("/users/{id}/role")
    @Operation(summary = "Alterar papel do utilizador (promover a ADMIN ou rebaixar a USER)")
    public ResponseEntity<AdminUserResponse> changeRole(
            @PathVariable UUID id,
            @Valid @RequestBody ChangeRoleRequest request,
            Authentication authentication
    ) {
        checkAdminAccess(authentication);
        return ResponseEntity.ok(adminService.changeUserRole(id, request.getRole()));
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Eliminar conta de utilizador do sistema")
    public ResponseEntity<Void> deleteUser(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User executingAdmin = authService.getAuthenticatedUser(authentication);
        if (executingAdmin.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Acesso negado.");
        }
        adminService.deleteUser(id, executingAdmin);
        return ResponseEntity.noContent().build();
    }
}
