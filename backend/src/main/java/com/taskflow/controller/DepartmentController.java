package com.taskflow.controller;

import com.taskflow.entity.Department;
import com.taskflow.service.DepartmentService;
import com.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "http://localhost:3000")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORGANIZATION_ADMIN')")
    public ResponseEntity<Department> createDepartment(@RequestBody Department department, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Department createdDepartment = departmentService.createDepartment(
                department, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(createdDepartment);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<Department>> getDepartmentsByOrganization(@PathVariable String organizationId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Department> departments = departmentService.getDepartmentsByOrganizationId(
                organizationId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/organization/{organizationId}/active")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == #organizationId)")
    public ResponseEntity<List<Department>> getActiveDepartmentsByOrganization(@PathVariable String organizationId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        List<Department> departments = departmentService.getActiveDepartmentsByOrganizationId(
                organizationId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @departmentService.getDepartmentById(#departmentId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().organizationId)")
    public ResponseEntity<Department> getDepartmentById(@PathVariable String departmentId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Department department = departmentService.getDepartmentById(
                departmentId, currentUser.getRole().name(), currentUser.getOrganizationId())
                .orElseThrow(() -> new RuntimeException("Department not found"));
        return ResponseEntity.ok(department);
    }

    @PutMapping("/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @departmentService.getDepartmentById(#departmentId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().organizationId)")
    public ResponseEntity<Department> updateDepartment(@PathVariable String departmentId, @RequestBody Department departmentDetails, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Department updatedDepartment = departmentService.updateDepartment(
                departmentId, departmentDetails, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok(updatedDepartment);
    }

    @DeleteMapping("/{departmentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN') or (hasRole('ORGANIZATION_ADMIN') and @userService.findByUsername(authentication.name).get().organizationId == @departmentService.getDepartmentById(#departmentId, authentication.authorities[0].authority, @userService.findByUsername(authentication.name).get().organizationId).get().organizationId)")
    public ResponseEntity<?> deleteDepartment(@PathVariable String departmentId, Authentication authentication) {
        com.taskflow.entity.User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        departmentService.deleteDepartment(departmentId, currentUser.getRole().name(), currentUser.getOrganizationId());
        return ResponseEntity.ok().build();
    }
}
