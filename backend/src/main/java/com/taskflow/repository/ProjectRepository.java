package com.taskflow.repository;

import com.taskflow.entity.Project;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends MongoRepository<Project, String> {
    List<Project> findByOrganizationId(String organizationId);
    List<Project> findByOrganizationIdAndActive(String organizationId, boolean active);
    List<Project> findByDepartmentId(String departmentId);
    List<Project> findByManagerId(String managerId);
    List<Project> findByMemberIdsContaining(String memberId);
    Optional<Project> findByNameAndOrganizationId(String name, String organizationId);
    boolean existsByNameAndOrganizationId(String name, String organizationId);
}
