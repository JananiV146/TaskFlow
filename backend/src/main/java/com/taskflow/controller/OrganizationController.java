package com.taskflow.controller;

import com.taskflow.dto.CreateOrganizationRequest;
import com.taskflow.entity.Organization;
import com.taskflow.service.OrganizationService;
import com.taskflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
@CrossOrigin(origins = "http://localhost:3000")
public class OrganizationController {

    @Autowired
    private OrganizationService organizationService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Organization> createOrganization(@Valid @RequestBody CreateOrganizationRequest request) {
        Organization organization = Organization.builder()
                .name(request.getName())
                .description(request.getDescription())
                .website(request.getWebsite())
                .industry(request.getIndustry())
                .size(request.getSize())
                .address(request.getAddress())
                .city(request.getCity())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .build();

        Organization createdOrganization = organizationService.createOrganization(organization);
        return ResponseEntity.ok(createdOrganization);
    }

    @GetMapping("/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<Organization> getOrganizationById(@PathVariable String organizationId) {
        Organization organization = organizationService.getOrganizationById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));
        return ResponseEntity.ok(organization);
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<Organization>> getAllOrganizations() {
        List<Organization> organizations = organizationService.getAllOrganizations("SUPER_ADMIN");
        return ResponseEntity.ok(organizations);
    }

    @PutMapping("/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<Organization> updateOrganization(
            @PathVariable String organizationId,
            @RequestBody Organization organizationDetails,
            Authentication authentication) {

        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Organization updatedOrganization = organizationService.updateOrganization(
                organizationId, organizationDetails, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(updatedOrganization);
    }

    @DeleteMapping("/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> deleteOrganization(@PathVariable String organizationId) {
        organizationService.deleteOrganization(organizationId, "SUPER_ADMIN");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<Organization>> getActiveOrganizations() {
        List<Organization> organizations = organizationService.getActiveOrganizations();
        return ResponseEntity.ok(organizations);
    }

    @GetMapping("/check-name")
    public ResponseEntity<?> checkOrganizationNameAvailability(@RequestParam String name) {
        boolean available = !organizationService.existsByName(name);
        return ResponseEntity.ok(available);
    }
}
