package com.taskflow.service;

import com.taskflow.entity.Department;
import com.taskflow.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    public Department createDepartment(Department department, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !requesterRole.equals("ORGANIZATION_ADMIN")) {
            throw new RuntimeException("Only SUPER_ADMIN and ORGANIZATION_ADMIN can create departments");
        }

        if (!requesterRole.equals("SUPER_ADMIN") && !department.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("You can only create departments in your own organization");
        }

        if (departmentRepository.existsByNameAndOrganizationId(department.getName(), department.getOrganizationId())) {
            throw new RuntimeException("Department with this name already exists in the organization");
        }

        department.setActive(true);
        department.setCreatedAt(LocalDateTime.now());
        department.setUpdatedAt(LocalDateTime.now());

        return departmentRepository.save(department);
    }

    public Department updateDepartment(String departmentId, Department departmentDetails, String requesterRole, String requesterOrganizationId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !department.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot update department from different organization");
        }

        if (departmentDetails.getName() != null) department.setName(departmentDetails.getName());
        if (departmentDetails.getDescription() != null) department.setDescription(departmentDetails.getDescription());
        if (departmentDetails.getManagerId() != null) department.setManagerId(departmentDetails.getManagerId());

        if (requesterRole.equals("SUPER_ADMIN") || requesterRole.equals("ORGANIZATION_ADMIN")) {
            if (departmentDetails.getActive() != null) department.setActive(departmentDetails.getActive());
        }

        department.setUpdatedAt(LocalDateTime.now());
        return departmentRepository.save(department);
    }

    public void deleteDepartment(String departmentId, String requesterRole, String requesterOrganizationId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !department.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot delete department from different organization");
        }

        departmentRepository.deleteById(departmentId);
    }

    public List<Department> getDepartmentsByOrganizationId(String organizationId, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view departments from different organization");
        }

        return departmentRepository.findByOrganizationId(organizationId);
    }

    public List<Department> getActiveDepartmentsByOrganizationId(String organizationId, String requesterRole, String requesterOrganizationId) {
        if (!requesterRole.equals("SUPER_ADMIN") && !organizationId.equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view departments from different organization");
        }

        return departmentRepository.findByOrganizationIdAndActive(organizationId, true);
    }

    public Optional<Department> getDepartmentById(String departmentId, String requesterRole, String requesterOrganizationId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        if (!requesterRole.equals("SUPER_ADMIN") && !department.getOrganizationId().equals(requesterOrganizationId)) {
            throw new RuntimeException("Access denied: Cannot view department from different organization");
        }

        return Optional.of(department);
    }
}
