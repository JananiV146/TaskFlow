package com.taskflow.repository;

import com.taskflow.entity.Organization;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends MongoRepository<Organization, String> {
    Optional<Organization> findByName(String name);
    List<Organization> findByActive(boolean active);
    boolean existsByName(String name);
}
