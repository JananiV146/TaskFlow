package com.taskflow.entity;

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
@Document(collection = "comments")
public class Comment {
    
    @Id
    private String id;
    
    private String content;
    private String taskId;
    private String projectId;
    private String organizationId;
    private String authorId;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private List<String> mentionIds;
    private List<String> attachmentIds;
    
    private boolean edited;
}
