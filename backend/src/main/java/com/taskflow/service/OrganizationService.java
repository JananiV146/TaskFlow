package com.taskflow.service;

import com.taskflow.entity.Organization;
import com.taskflow.repository.OrganizationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrganizationService {

    @Autowired
    private OrganizationRepository organizationRepository;

    public Organization createOrganization(Organization organization) {
        if (organizationRepository.existsByName(organization.getName())) {
            throw new RuntimeException("Organization with this name already exists");
        }

        organization.setActive(true);
        organization.setSubscriptionPlan("FREE");
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        return organizationRepository.save(organization);
    }

    public Organization updateOrganization(String organizationId, Organization organizationDetails, String requesterRole, String requesterOrganizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot update organization");
        }

        if (organizationDetails.getName() != null) organization.setName(organizationDetails.getName());
        if (organizationDetails.getDescription() != null) organization.setDescription(organizationDetails.getDescription());
        if (organizationDetails.getWebsite() != null) organization.setWebsite(organizationDetails.getWebsite());
        if (organizationDetails.getIndustry() != null) organization.setIndustry(organizationDetails.getIndustry());
        if (organizationDetails.getSize() != null) organization.setSize(organizationDetails.getSize());
        if (organizationDetails.getAddress() != null) organization.setAddress(organizationDetails.getAddress());
        if (organizationDetails.getCity() != null) organization.setCity(organizationDetails.getCity());
        if (organizationDetails.getCountry() != null) organization.setCountry(organizationDetails.getCountry());
        if (organizationDetails.getPostalCode() != null) organization.setPostalCode(organizationDetails.getPostalCode());
        if (organizationDetails.getPhoneNumber() != null) organization.setPhoneNumber(organizationDetails.getPhoneNumber());
        if (organizationDetails.getEmail() != null) organization.setEmail(organizationDetails.getEmail());

        if (requesterRole.equals("SUPER_ADMIN")) {
            if (organizationDetails.getActive() != null) organization.setActive(organizationDetails.getActive());
            if (organizationDetails.getSubscriptionPlan() != null) organization.setSubscriptionPlan(organizationDetails.getSubscriptionPlan());
            if (organizationDetails.getSubscriptionExpiry() != null) organization.setSubscriptionExpiry(organizationDetails.getSubscriptionExpiry());
        }

        organization.setUpdatedAt(LocalDateTime.now());
        return organizationRepository.save(organization);
    }

    public void deleteOrganization(String organizationId, String requesterRole) {
        if (!requesterRole.equals("SUPER_ADMIN")) {
            throw new RuntimeException("Only SUPER_ADMIN can delete organizations");
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        organizationRepository.deleteById(organizationId);
    }

    public Optional<Organization> getOrganizationById(String organizationId) {
        return organizationRepository.findById(organizationId);
    }

    public List<Organization> getAllOrganizations(String requesterRole) {
        if (requesterRole.equals("SUPER_ADMIN")) {
            return organizationRepository.findAll();
        } else {
            throw new RuntimeException("Only SUPER_ADMIN can view all organizations");
        }
    }

    public List<Organization> getActiveOrganizations() {
        return organizationRepository.findByActive(true);
    }

    public boolean existsByName(String name) {
        return organizationRepository.existsByName(name);
    }
}
