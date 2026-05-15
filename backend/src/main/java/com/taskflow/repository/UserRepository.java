package com.taskflow.repository;

import com.taskflow.entity.User;
import com.taskflow.model.Role;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByOrganizationId(String organizationId);
    List<User> findByOrganizationIdAndRole(String organizationId, Role role);
    List<User> findByDepartmentId(String departmentId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
