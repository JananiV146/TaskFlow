package com.taskflow.repository;

import com.taskflow.entity.Task;
import com.taskflow.model.TaskStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByOrganizationId(String organizationId);
    List<Task> findByProjectId(String projectId);
    List<Task> findByAssigneeId(String assigneeId);
    List<Task> findByReporterId(String reporterId);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByProjectIdAndStatus(String projectId, TaskStatus status);
    List<Task> findByAssigneeIdAndStatus(String assigneeId, TaskStatus status);
    List<Task> findByOrganizationIdAndAssigneeId(String organizationId, String assigneeId);
}
