package com.taskflow.entity;

import com.taskflow.model.Priority;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "projects")
public class Project {
    
    @Id
    private String id;
    
    private String name;
    private String description;
    private String organizationId;
    private String departmentId;
    private String managerId;
    
    private Priority priority;
    private String status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private List<String> memberIds;
    private List<String> taskIds;
    
    private Double progress;
    private Boolean active;
}
