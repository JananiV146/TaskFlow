package com.taskflow.service;

import com.taskflow.entity.Task;
import com.taskflow.model.Priority;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    public Task createTask(Task task, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!canCreateTask(requesterRole)) {
            throw new RuntimeException("Only SUPER_ADMIN, ORGANIZATION_ADMIN, MANAGER, and TEAM_LEAD can create tasks");
        }

        if (!requesterRole.equals("SUPER_ADMIN") && !task.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("You can only create tasks in your own organization");
        }

        task.setStatus(TaskStatus.TODO);
        task.setProgress(0.0);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        return taskRepository.save(task);
    }

    public Task updateTask(String taskId, Task taskDetails, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !task.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot update task from different organization");
        }

        if (!canUpdateTask(task, requesterRole, requesterUserId)) {
            throw new RuntimeException("Access denied: You don't have permission to update this task");
        }

        if (taskDetails.getTitle() != null) task.setTitle(taskDetails.getTitle());
        if (taskDetails.getDescription() != null) task.setDescription(taskDetails.getDescription());
        if (taskDetails.getPriority() != null) task.setPriority(taskDetails.getPriority());
        if (taskDetails.getDueDate() != null) task.setDueDate(taskDetails.getDueDate());
        if (taskDetails.getEstimatedHours() != null && taskDetails.getEstimatedHours() != 0) task.setEstimatedHours(taskDetails.getEstimatedHours());
        if (taskDetails.getActualHours() != null && taskDetails.getActualHours() != 0) task.setActualHours(taskDetails.getActualHours());
        if (taskDetails.getProgress() != null && taskDetails.getProgress() != 0.0) task.setProgress(taskDetails.getProgress());

        if (requesterRole.equals("SUPER_ADMIN") || requesterRole.equals("ORGANIZATION_ADMIN") || 
            requesterRole.equals("MANAGER") || requesterRole.equals("TEAM_LEAD")) {
            if (taskDetails.getAssigneeId() != null) task.setAssigneeId(taskDetails.getAssigneeId());
            if (taskDetails.getStatus() != null) task.setStatus(taskDetails.getStatus());
        } else if (requesterRole.equals("EMPLOYEE")) {
            if (task.getAssigneeId().equals(requesterUserId)) {
                if (taskDetails.getStatus() != null) task.setStatus(taskDetails.getStatus());
            }
        }

        task.setUpdatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }

    public void deleteTask(String taskId, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !task.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot delete task from different organization");
        }

        if (!canDeleteTask(task, requesterRole, requesterUserId)) {
            throw new RuntimeException("Access denied: You don't have permission to delete this task");
        }

        taskRepository.deleteById(taskId);
    }

    public List<Task> getTasksByOrganizationId(String organizationId, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view tasks from different organization");
        }

        return taskRepository.findByOrganizationId(organizationId);
    }

    public List<Task> getTasksByProjectId(String projectId, String requesterRole, String requesterOrganizationId) {
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        if (!requesterRole.equals("SUPER_ADMIN")) {
            tasks = tasks.stream()
                    .filter(task -> task.getOrganizationId().equals(requesterOrganizationId))
                    .toList();
        }
        return tasks;
    }

    public List<Task> getTasksByAssigneeId(String assigneeId, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !assigneeId.equals(requesterUserId)) {
            throw new RuntimeException("Access denied: You can only view your own tasks");
        }

        return taskRepository.findByAssigneeId(assigneeId);
    }

    public List<Task> getTasksByAssigneeIdAndStatus(String assigneeId, TaskStatus status, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !assigneeId.equals(requesterUserId)) {
            throw new RuntimeException("Access denied: You can only view your own tasks");
        }

        return taskRepository.findByAssigneeIdAndStatus(assigneeId, status);
    }

    public List<Task> getTasksByProjectIdAndStatus(String projectId, TaskStatus status, String requesterRole, String requesterOrganizationId) {
        List<Task> tasks = taskRepository.findByProjectIdAndStatus(projectId, status);
        if (!requesterRole.equals("SUPER_ADMIN")) {
            tasks = tasks.stream()
                    .filter(task -> task.getOrganizationId().equals(requesterOrganizationId))
                    .toList();
        }
        return tasks;
    }

    public Optional<Task> getTaskById(String taskId, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !task.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view task from different organization");
        }

        if (!requesterRole.equals("SUPER_ADMIN") && !requesterRole.equals("ORGANIZATION_ADMIN") && 
            !requesterRole.equals("MANAGER") && !requesterRole.equals("TEAM_LEAD")) {
            if (!task.getAssigneeId().equals(requesterUserId) && !task.getReporterId().equals(requesterUserId)) {
                throw new RuntimeException("Access denied: You can only view tasks assigned to you or reported by you");
            }
        }

        return Optional.of(task);
    }

    private boolean canCreateTask(String role) {
        return role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN") || 
               role.equals("MANAGER") || role.equals("TEAM_LEAD");
    }

    private boolean canUpdateTask(Task task, String role, String userId) {
        if (role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN") || 
            role.equals("MANAGER") || role.equals("TEAM_LEAD")) {
            return true;
        }
        return role.equals("EMPLOYEE") && task.getAssigneeId().equals(userId);
    }

    private boolean canDeleteTask(Task task, String role, String userId) {
        if (role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN") || 
            role.equals("MANAGER") || role.equals("TEAM_LEAD")) {
            return true;
        }
        return role.equals("EMPLOYEE") && task.getAssigneeId().equals(userId);
    }
}
