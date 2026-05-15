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
@Document(collection = "jobs")
public class Job {
    
    @Id
    private String id;
    
    private String title;
    private String description;
    private String requirements;
    private String organizationId;
    private String departmentId;
    private String postedBy;
    
    private String employmentType;
    private String location;
    private String salary;
    private Priority priority;
    
    private Boolean active;
    private LocalDateTime postedDate;
    private LocalDateTime applicationDeadline;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private List<String> applicantIds;
    private List<String> skillIds;
}
