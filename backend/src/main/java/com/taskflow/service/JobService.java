package com.taskflow.service;

import com.taskflow.entity.Job;
import com.taskflow.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    public Job createJob(Job job, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!canCreateJob(requesterRole)) {
            throw new RuntimeException("Only SUPER_ADMIN, ORGANIZATION_ADMIN, MANAGER, and TEAM_LEAD can create jobs");
        }

        if (!requesterRole.equals("SUPER_ADMIN") && !job.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("You can only create jobs in your own organization");
        }

        job.setActive(true);
        job.setPostedDate(LocalDateTime.now());
        job.setCreatedAt(LocalDateTime.now());
        job.setUpdatedAt(LocalDateTime.now());
        job.setPostedBy(requesterUserId);

        return jobRepository.save(job);
    }

    public Job updateJob(String jobId, Job jobDetails, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !job.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot update job from different organization");
        }

        if (!canUpdateJob(job, requesterRole, requesterUserId)) {
            throw new RuntimeException("Access denied: You don't have permission to update this job");
        }

        if (jobDetails.getTitle() != null) job.setTitle(jobDetails.getTitle());
        if (jobDetails.getDescription() != null) job.setDescription(jobDetails.getDescription());
        if (jobDetails.getRequirements() != null) job.setRequirements(jobDetails.getRequirements());
        if (jobDetails.getEmploymentType() != null) job.setEmploymentType(jobDetails.getEmploymentType());
        if (jobDetails.getLocation() != null) job.setLocation(jobDetails.getLocation());
        if (jobDetails.getSalary() != null) job.setSalary(jobDetails.getSalary());
        if (jobDetails.getPriority() != null) job.setPriority(jobDetails.getPriority());
        if (jobDetails.getApplicationDeadline() != null) job.setApplicationDeadline(jobDetails.getApplicationDeadline());

        if (requesterRole.equals("SUPER_ADMIN") || requesterRole.equals("ORGANIZATION_ADMIN") || 
            requesterRole.equals("MANAGER") || requesterRole.equals("TEAM_LEAD")) {
            if (jobDetails.getActive() != null) job.setActive(jobDetails.getActive());
        }

        job.setUpdatedAt(LocalDateTime.now());
        return jobRepository.save(job);
    }

    public void deleteJob(String jobId, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !job.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot delete job from different organization");
        }

        if (!canDeleteJob(job, requesterRole, requesterUserId)) {
            throw new RuntimeException("Access denied: You don't have permission to delete this job");
        }

        jobRepository.deleteById(jobId);
    }

    public List<Job> getJobsByOrganizationId(String organizationId, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view jobs from different organization");
        }

        return jobRepository.findByOrganizationId(organizationId);
    }

    public List<Job> getActiveJobsByOrganizationId(String organizationId, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view jobs from different organization");
        }

        return jobRepository.findByOrganizationIdAndActive(organizationId, true);
    }

    public List<Job> getJobsByDepartmentId(String departmentId, String requesterRole, String requesterOrganizationId) {
        List<Job> jobs = jobRepository.findByDepartmentId(departmentId);
        if (!requesterRole.equals("SUPER_ADMIN")) {
            jobs = jobs.stream()
                    .filter(job -> job.getOrganizationId().equals(requesterOrganizationId))
                    .toList();
        }
        return jobs;
    }

    public List<Job> getJobsPostedBy(String postedBy, String requesterRole, String requesterOrganizationId, String requesterUserId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !postedBy.equals(requesterUserId)) {
            throw new RuntimeException("Access denied: You can only view your own posted jobs");
        }

        return jobRepository.findByPostedBy(postedBy);
    }

    public List<Job> getAllActiveJobs(String requesterRole, String requesterOrganizationId) {
        List<Job> jobs = jobRepository.findByActive(true);
        if (!requesterRole.equals("SUPER_ADMIN")) {
            jobs = jobs.stream()
                    .filter(job -> job.getOrganizationId().equals(requesterOrganizationId))
                    .toList();
        }
        return jobs;
    }

    public Optional<Job> getJobById(String jobId, String requesterRole, String requesterOrganizationId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !job.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view job from different organization");
        }

        return Optional.of(job);
    }

    private boolean canCreateJob(String role) {
        return role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN") || 
               role.equals("MANAGER") || role.equals("TEAM_LEAD");
    }

    private boolean canUpdateJob(Job job, String role, String userId) {
        if (role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN")) {
            return true;
        }
        return (role.equals("MANAGER") || role.equals("TEAM_LEAD")) && job.getPostedBy().equals(userId);
    }

    private boolean canDeleteJob(Job job, String role, String userId) {
        if (role.equals("SUPER_ADMIN") || role.equals("ORGANIZATION_ADMIN")) {
            return true;
        }
        return (role.equals("MANAGER") || role.equals("TEAM_LEAD")) && job.getPostedBy().equals(userId);
    }
}
