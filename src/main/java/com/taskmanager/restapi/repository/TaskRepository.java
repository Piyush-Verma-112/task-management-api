package com.taskmanager.restapi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.taskmanager.restapi.model.Task;
import com.taskmanager.restapi.model.Task.Priority;
import com.taskmanager.restapi.model.Task.Status;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Specific user ki saari tasks — paginated
    Page<Task> findByUserId(Long userId, Pageable pageable);

    // Status se filter karo
    Page<Task> findByUserIdAndStatus(Long userId, Status status, Pageable pageable);

    // Priority se filter karo
    Page<Task> findByUserIdAndPriority(Long userId, Priority priority, Pageable pageable);

    // Dono se filter karo — ye woh query hai jisme composite index use hoga
    Page<Task> findByUserIdAndStatusAndPriority(
            Long userId, Status status, Priority priority, Pageable pageable);

    // Custom query — ADMIN ke liye saari tasks with filters
    @Query("SELECT t FROM Task t WHERE " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:priority IS NULL OR t.priority = :priority)")
    Page<Task> findAllWithFilters(
            @Param("status") Status status,
            @Param("priority") Priority priority,
            Pageable pageable);
}