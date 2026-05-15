package com.taskflow.entity;

import com.taskflow.model.Priority;
import com.taskflow.model.TaskStatus;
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
@Document(collection = "tasks")
public class Task {
    
    @Id
    private String id;
    
    private String title;
    private String description;
    private String projectId;
    private String organizationId;
    private String assigneeId;
    private String reporterId;
    
    private TaskStatus status;
    private Priority priority;
    private LocalDateTime dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private List<String> labelIds;
    private List<String> attachmentIds;
    private List<String> commentIds;
    
    private Integer estimatedHours;
    private Integer actualHours;
    private Double progress;
}
