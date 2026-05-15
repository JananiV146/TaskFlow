package com.taskflow.repository;

import com.taskflow.entity.Job;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends MongoRepository<Job, String> {
    List<Job> findByOrganizationId(String organizationId);
    List<Job> findByOrganizationIdAndActive(String organizationId, boolean active);
    List<Job> findByDepartmentId(String departmentId);
    List<Job> findByPostedBy(String postedBy);
    List<Job> findByActive(boolean active);
}
