package com.taskflow.service;

import com.taskflow.entity.Project;
import com.taskflow.model.Priority;
import com.taskflow.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    public Project createProject(Project project, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!canCreateProject(requesterRole)) {
            throw new RuntimeException("Only SUPER_ADMIN, ORGANIZATION_ADMIN, MANAGER, and TEAM_LEAD can create projects");
        }

        if (!requesterRole.equals("SUPER_ADMIN") && !project.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("You can only create projects in your own organization");
        }

        if (projectRepository.existsByNameAndOrganizationId(project.getName(), project.getOrganizationId())) {
            throw new RuntimeException("Project with this name already exists in the organization");
        }

        project.setActive(true);
        project.setProgress(0.0);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());

        return projectRepository.save(project);
    }

    public Project updateProject(String projectId, Project projectDetails, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !project.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot update project from different organization");
        }

        if (!canUpdateProject(project, requesterRole, requesterUserId)) {
            throw new RuntimeException("Access denied: You don't have permission to update this project");
        }

        if (projectDetails.getName() != null) project.setName(projectDetails.getName());
        if (projectDetails.getDescription() != null) project.setDescription(projectDetails.getDescription());
        if (projectDetails.getPriority() != null) project.setPriority(projectDetails.getPriority());
        if (projectDetails.getStatus() != null) project.setStatus(projectDetails.getStatus());
        if (projectDetails.getStartDate() != null) project.setStartDate(projectDetails.getStartDate());
        if (projectDetails.getEndDate() != null) project.setEndDate(projectDetails.getEndDate());
        if (projectDetails.getProgress() != null) project.setProgress(projectDetails.getProgress());

        if (requesterRole.equals("SUPER_ADMIN") || requesterRole.equals("ORGANIZATION_ADMIN")) {
            if (projectDetails.getManagerId() != null) project.setManagerId(projectDetails.getManagerId());
            if (projectDetails.getActive() != null) project.setActive(projectDetails.getActive());
        }

        project.setUpdatedAt(LocalDateTime.now());
        return projectRepository.save(project);
    }

    public void deleteProject(String projectId, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !project.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot delete project from different organization");
        }

        if (!canDeleteProject(project, requesterRole, requesterUserId)) {
            throw new RuntimeException("Access denied: You don't have permission to delete this project");
        }

        projectRepository.deleteById(projectId);
    }

    public List<Project> getProjectsByOrganizationId(String organizationId, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view projects from different organization");
        }

        return projectRepository.findByOrganizationId(organizationId);
    }

    public List<Project> getActiveProjectsByOrganizationId(String organizationId, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view projects from different organization");
        }

        return projectRepository.findByOrganizationIdAndActive(organizationId, true);
    }

    public List<Project> getProjectsByManager(String managerId, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !managerId.equals(requesterUserId)) {
            throw new RuntimeException("Access denied: You can only view your own projects");
        }

        return projectRepository.findByManagerId(managerId);
    }

    public List<Project> getProjectsByMember(String memberId, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !memberId.equals(requesterUserId)) {
            throw new RuntimeException("Access denied: You can only view your own projects");
        }

        return projectRepository.findByMemberIdsContaining(memberId);
    }

    public Optional<Project> getProjectById(String projectId, String requesterRole, String requesterOrganizationId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !project.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view project from different organization");
        }

        return Optional.of(project);
    }

    private boolean canCreateProject(String role) {
        return role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN") || 
               role.equals("MANAGER") || role.equals("TEAM_LEAD");
    }

    private boolean canUpdateProject(Project project, String role, String userId) {
        if (role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN")) {
            return true;
        }
        return (role.equals("MANAGER") || role.equals("TEAM_LEAD")) && 
               (project.getManagerId().equals(userId) || project.getMemberIds().contains(userId));
    }

    private boolean canDeleteProject(Project project, String role, String userId) {
        if (role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN")) {
            return true;
        }
        return (role.equals("MANAGER") || role.equals("TEAM_LEAD")) && project.getManagerId().equals(userId);
    }
}
