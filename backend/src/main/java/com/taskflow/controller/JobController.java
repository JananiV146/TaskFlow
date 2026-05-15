package com.taskflow.controller;

import com.taskflow.entity.Job;
import com.taskflow.service.JobService;
import com.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "http://localhost:3000")
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD')")
    public ResponseEntity<Job> createJob(@RequestBody Job job, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Job createdJob = jobService.createJob(
                job, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(createdJob);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<Job>> getJobsByOrganization(@PathVariable String organizationId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Job> jobs = jobService.getJobsByOrganizationId(
                organizationId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/organization/{organizationId}/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<Job>> getActiveJobsByOrganization(@PathVariable String organizationId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Job> jobs = jobService.getActiveJobsByOrganizationId(
                organizationId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD') or hasRole('EMPLOYEE')")
    public ResponseEntity<List<Job>> getJobsByDepartment(@PathVariable String departmentId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Job> jobs = jobService.getJobsByDepartmentId(
                departmentId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/posted-by/{postedBy}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or authentication.name == @userService.getUserById(#postedBy).get().username")
    public ResponseEntity<List<Job>> getJobsPostedBy(@PathVariable String postedBy, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Job> jobs = jobService.getJobsPostedBy(
                postedBy, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD') or hasRole('EMPLOYEE')")
    public ResponseEntity<List<Job>> getAllActiveJobs(Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Job> jobs = jobService.getAllActiveJobs(currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/{jobId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @jobService.getJobById(#jobId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().organizationId) or (hasRole('MANAGER') or hasRole('TEAM_LEAD') or hasRole('EMPLOYEE'))")
    public ResponseEntity<Job> getJobById(@PathVariable String jobId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Job job = jobService.getJobById(jobId, currentUser.getRole().name(), currentUser.getOrganizationId())
                .orElseThrow(() -> new RuntimeException("Job not found"));
        return ResponseEntity.ok(job);
    }

    @PutMapping("/{jobId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD')")
    public ResponseEntity<Job> updateJob(@PathVariable String jobId, @RequestBody Job jobDetails, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Job updatedJob = jobService.updateJob(
                jobId, jobDetails, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok(updatedJob);
    }

    @DeleteMapping("/{jobId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN') or hasRole('MANAGER') or hasRole('TEAM_LEAD')")
    public ResponseEntity<?> deleteJob(@PathVariable String jobId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        jobService.deleteJob(jobId, currentUser.getRole().name(), currentUser.getOrganizationId(), currentUser.getId());
        return ResponseEntity.ok().build();
    }
}
