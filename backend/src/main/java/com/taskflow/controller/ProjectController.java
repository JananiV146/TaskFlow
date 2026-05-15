package com.taskflow.controller;

import com.taskflow.entity.Project;
import com.taskflow.service.ProjectService;
import com.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "http://localhost:3000")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD')")
    public ResponseEntity<Project> createProject(@RequestBody Project project, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Project createdProject = projectService.createProject(
                project, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(createdProject);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<Project>> getProjectsByOrganization(@PathVariable String organizationId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Project> projects = projectService.getProjectsByOrganizationId(
                organizationId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/organization/{organizationId}/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<Project>> getActiveProjectsByOrganization(@PathVariable String organizationId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Project> projects = projectService.getActiveProjectsByOrganizationId(
                organizationId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/manager/{managerId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('MANAGER') and authentication.name == @userService.getUserById(#managerId).get().username) or (hasRole('TEAM_LEAD') and authentication.name == @userService.getUserById(#managerId).get().username)")
    public ResponseEntity<List<Project>> getProjectsByManager(@PathVariable String managerId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Project> projects = projectService.getProjectsByManager(
                managerId, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or authentication.name == @userService.getUserById(#memberId).get().username")
    public ResponseEntity<List<Project>> getProjectsByMember(@PathVariable String memberId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Project> projects = projectService.getProjectsByMember(
                memberId, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{projectId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @projectService.getProjectById(#projectId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().organizationId) or (hasRole('MANAGER') and @projectService.getProjectById(#projectId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().memberIds.contains(@userService.findByUsername(authentication.name).get().id)) or (hasRole('TEAM_LEAD') and @projectService.getProjectById(#projectId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().memberIds.contains(@userService.findByUsername(authentication.name).get().id)) or (hasRole('EMPLOYEE') and @projectService.getProjectById(#projectId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().memberIds.contains(@userService.findByUsername(authentication.name).get().id))")
    public ResponseEntity<Project> getProjectById(@PathVariable String projectId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Project project = projectService.getProjectById(projectId, currentUser.getRole().name(), currentUser.getOrganizationId())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return ResponseEntity.ok(project);
    }

    @PutMapping("/{projectId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD')")
    public ResponseEntity<Project> updateProject(@PathVariable String projectId, @RequestBody Project projectDetails, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Project updatedProject = projectService.updateProject(
                projectId, projectDetails, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(updatedProject);
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD')")
    public ResponseEntity<?> deleteProject(@PathVariable String projectId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        projectService.deleteProject(projectId, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok().build();
    }
}
