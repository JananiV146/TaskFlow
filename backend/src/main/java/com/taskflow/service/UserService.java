package com.taskflow.service;

import com.taskflow.entity.User;
import com.taskflow.model.Role;
import com.taskflow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getActive() != null && user.getActive(),
                true, true, true,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    public User createUser(User user, String creatorRole, String creatorOrganizationId) {
        validateUserCreation(user, creatorRole, creatorOrganizationId);
        
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(true);
        user.setEmailVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    private void validateUserCreation(User user, String creatorRole, String creatorOrganizationId) {
        if (creatorRole.equals("SUPER_ADMIN")) {
            if (user.getRole() != Role.ORGANIZATION_ADMIN) {
                throw new RuntimeException("SUPER_ADMIN can only create ORGANIZATION_ADMIN users");
            }
        } else if (creatorRole.equals("ORGANIZATION_ADMIN")) {
            if (user.getRole() == Role.ORGANIZATION_ADMIN || user.getRole() == Role.SUPER_ADMIN) {
                throw new RuntimeException("ORGANIZATION_ADMIN cannot create ORGANIZATION_ADMIN or SUPER_ADMIN users");
            }
            if (!user.getOrganizationId().equals(creatorOrganizationId)) {
                throw new RuntimeException("ORGANIZATION_ADMIN can only create users in their own organization");
            }
        } else {
            throw new RuntimeException("Only SUPER_ADMIN and ORGANIZATION_ADMIN can create users");
        }
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> findByOrganizationId(String organizationId) {
        return userRepository.findByOrganizationId(organizationId);
    }

    public List<User> findByOrganizationIdAndRole(String organizationId, Role role) {
        return userRepository.findByOrganizationIdAndRole(organizationId, role);
    }

    public User updateUser(String userId, User userDetails, String requesterRole, String requesterOrganizationId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !user.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot update user from different organization");
        }

        if (userDetails.getFirstName() != null) user.setFirstName(userDetails.getFirstName());
        if (userDetails.getLastName() != null) user.setLastName(userDetails.getLastName());
        if (userDetails.getPhoneNumber() != null) user.setPhoneNumber(userDetails.getPhoneNumber());
        if (userDetails.getDepartmentId() != null) user.setDepartmentId(userDetails.getDepartmentId());
        
        if (requesterRole.equals("SUPER_ADMIN") || requesterRole.equals("ORGANIZATION_ADMIN")) {
            if (userDetails.getRole() != null) {
                validateRoleUpdate(user.getRole(), userDetails.getRole(), requesterRole);
                user.setRole(userDetails.getRole());
            }
            if (userDetails.getActive() != null) user.setActive(userDetails.getActive());
        }

        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private void validateRoleUpdate(Role currentRole, Role newRole, String requesterRole) {
        if (requesterRole.equals("ORGANIZATION_ADMIN")) {
            if (newRole == Role.SUPER_ADMIN || newRole == Role.ORGANIZATION_ADMIN) {
                throw new RuntimeException("ORGANIZATION_ADMIN cannot assign SUPER_ADMIN or ORGANIZATION_ADMIN roles");
            }
        }
    }

    public void deleteUser(String userId, String requesterRole, String requesterOrganizationId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !user.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot delete user from different organization");
        }

        userRepository.deleteById(userId);
    }

    public User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
