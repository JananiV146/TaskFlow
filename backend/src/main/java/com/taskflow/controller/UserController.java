package com.taskflow.controller;

import com.taskflow.dto.CreateUserRequest;
import com.taskflow.entity.User;
import com.taskflow.model.Role;
import com.taskflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN')")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest createUserRequest, Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        User user = User.builder()
                .username(createUserRequest.getUsername())
                .email(createUserRequest.getEmail())
                .password(createUserRequest.getPassword())
                .firstName(createUserRequest.getFirstName())
                .lastName(createUserRequest.getLastName())
                .phoneNumber(createUserRequest.getPhoneNumber())
                .organizationId(createUserRequest.getOrganizationId())
                .departmentId(createUserRequest.getDepartmentId())
                .role(createUserRequest.getRole())
                .build();

        User createdUser = userService.createUser(user, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(createdUser);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<User>> getUsersByOrganization(@PathVariable String organizationId) {
        List<User> users = userService.findByOrganizationId(organizationId);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/organization/{organizationId}/role/{role}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<User>> getUsersByOrganizationAndRole(@PathVariable String organizationId, @PathVariable Role role) {
        List<User> users = userService.findByOrganizationIdAndRole(organizationId, role);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @userService.getUserById(#userId).get().organizationId) or authentication.name == @userService.getUserById(#userId).get().username")
    public ResponseEntity<User> getUserById(@PathVariable String userId) {
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @userService.getUserById(#userId).get().organizationId) or authentication.name == @userService.getUserById(#userId).get().username")
    public ResponseEntity<User> updateUser(@PathVariable String userId, @RequestBody User userDetails, Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        User updatedUser = userService.updateUser(userId, userDetails, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @userService.getUserById(#userId).get().organizationId)")
    public ResponseEntity<?> deleteUser(@PathVariable String userId, Authentication authentication) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        userService.deleteUser(userId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok().build();
    }
}
