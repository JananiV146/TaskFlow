package com.taskflow.controller;

import com.taskflow.entity.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.TaskService;
import com.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:3000")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD')")
    public ResponseEntity<Task> createTask(@RequestBody Task task, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Task createdTask = taskService.createTask(
                task, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(createdTask);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<Task>> getTasksByOrganization(@PathVariable String organizationId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Task> tasks = taskService.getTasksByOrganizationId(
                organizationId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @taskService.getTasksByProjectId(#projectId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get(0).get().organizationId) or (hasRole('MANAGER') or hasRole('TEAM_LEAD') or hasRole('EMPLOYEE'))")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable String projectId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Task> tasks = taskService.getTasksByProjectId(projectId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/project/{projectId}/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD') or hasRole('EMPLOYEE'))")
    public ResponseEntity<List<Task>> getTasksByProjectAndStatus(@PathVariable String projectId, @PathVariable TaskStatus status, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Task> tasks = taskService.getTasksByProjectIdAndStatus(projectId, status, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/assignee/{assigneeId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or authentication.name == @userService.getUserById(#assigneeId).get().username")
    public ResponseEntity<List<Task>> getTasksByAssignee(@PathVariable String assigneeId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Task> tasks = taskService.getTasksByAssigneeId(
                assigneeId, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/assignee/{assigneeId}/status/{status}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or authentication.name == @userService.getUserById(#assigneeId).get().username")
    public ResponseEntity<List<Task>> getTasksByAssigneeAndStatus(@PathVariable String assigneeId, @PathVariable TaskStatus status, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Task> tasks = taskService.getTasksByAssigneeIdAndStatus(
                assigneeId, status, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{taskId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD') or (hasRole('EMPLOYEE') and (@taskService.getTaskById(#taskId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId, @userService.findByUsername(authentication.name).get().id).get().assigneeId == @userService.findByUsername(authentication.name).get().id or @taskService.getTaskById(#taskId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId, @userService.findByUsername(authentication.name).get().id).get().reporterId == @userService.findByUsername(authentication.name).get().id))")
    public ResponseEntity<Task> getTaskById(@PathVariable String taskId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Task task = taskService.getTaskById(taskId, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));
        return ResponseEntity.ok(task);
    }

    @PutMapping("/{taskId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD') or (hasRole('EMPLOYEE') and @taskService.getTaskById(#taskId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId, @userService.findByUsername(authentication.name).get().id).get().assigneeId == @userService.findByUsername(authentication.name).get().id)")
    public ResponseEntity<Task> updateTask(@PathVariable String taskId, @RequestBody Task taskDetails, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Task updatedTask = taskService.updateTask(
                taskId, taskDetails, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD') or (hasRole('EMPLOYEE') and @taskService.getTaskById(#taskId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId, @userService.findByUsername(authentication.name).get().id).get().assigneeId == @userService.findByUsername(authentication.name).get().id)")
    public ResponseEntity<?> deleteTask(@PathVariable String taskId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        taskService.deleteTask(taskId, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok().build();
    }
}
