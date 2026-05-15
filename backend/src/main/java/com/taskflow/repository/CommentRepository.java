package com.taskflow.repository;

import com.taskflow.entity.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends MongoRepository<Comment, String> {
    List<Comment> findByTaskId(String taskId);
    List<Comment> findByProjectId(String projectId);
    List<Comment> findByOrganizationId(String organizationId);
    List<Comment> findByAuthorId(String authorId);
    List<Comment> findByTaskIdOrderByCreatedAtAsc(String taskId);
}
