package com.taskflow.repository;

import com.taskflow.entity.Department;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends MongoRepository<Department, String> {
    List<Department> findByOrganizationId(String organizationId);
    List<Department> findByOrganizationIdAndActive(String organizationId, boolean active);
    Optional<Department> findByNameAndOrganizationId(String name, String organizationId);
    boolean existsByNameAndOrganizationId(String name, String organizationId);
}
