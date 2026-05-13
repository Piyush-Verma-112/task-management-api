package com.taskmanager.restapi.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.taskmanager.restapi.dto.TaskRequest;
import com.taskmanager.restapi.dto.TaskResponse;
import com.taskmanager.restapi.exception.ApiException;
import com.taskmanager.restapi.model.Category;
import com.taskmanager.restapi.model.Task;
import com.taskmanager.restapi.model.User;
import com.taskmanager.restapi.repository.CategoryRepository;
import com.taskmanager.restapi.repository.TaskRepository;
import com.taskmanager.restapi.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder
                .getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(
                        "User not found: " + username,
                        HttpStatus.NOT_FOUND));
    }

    public TaskResponse createTask(TaskRequest request) {
        User user = getCurrentUser();

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setUser(user);

        if (request.getStatus() != null) {
            task.setStatus(Task.Status.valueOf(request.getStatus()));
        }
        if (request.getPriority() != null) {
            task.setPriority(Task.Priority.valueOf(request.getPriority()));
        }
        if (request.getCategoryId() != null) {
            Category cat = categoryRepository
                    .findById(request.getCategoryId())
                    .orElseThrow(() -> new ApiException(
                            "Category not found",
                            HttpStatus.NOT_FOUND));
            task.setCategory(cat);
        }

        return mapToResponse(taskRepository.save(task));
    }

    public Page<TaskResponse> getMyTasks(String status,
            String priority, Pageable pageable) {
        User user = getCurrentUser();
        Page<Task> tasks;

        if (status != null && priority != null) {
            tasks = taskRepository.findByUserIdAndStatusAndPriority(
                    user.getId(),
                    Task.Status.valueOf(status),
                    Task.Priority.valueOf(priority),
                    pageable);
        } else if (status != null) {
            tasks = taskRepository.findByUserIdAndStatus(
                    user.getId(),
                    Task.Status.valueOf(status),
                    pageable);
        } else if (priority != null) {
            tasks = taskRepository.findByUserIdAndPriority(
                    user.getId(),
                    Task.Priority.valueOf(priority),
                    pageable);
        } else {
            tasks = taskRepository.findByUserId(user.getId(), pageable);
        }

        return tasks.map(this::mapToResponse);
    }

    public TaskResponse getTaskById(Long id) {
        User user = getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        "Task not found: " + id,
                        HttpStatus.NOT_FOUND));

        if (!task.getUser().getId().equals(user.getId())
                && !user.getRole().equals(User.Role.ADMIN)) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        return mapToResponse(task);
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        User user = getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        "Task not found: " + id,
                        HttpStatus.NOT_FOUND));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        if (request.getStatus() != null) {
            task.setStatus(Task.Status.valueOf(request.getStatus()));
        }
        if (request.getPriority() != null) {
            task.setPriority(Task.Priority.valueOf(request.getPriority()));
        }

        return mapToResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        User user = getCurrentUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        "Task not found: " + id,
                        HttpStatus.NOT_FOUND));

        if (!task.getUser().getId().equals(user.getId())
                && !user.getRole().equals(User.Role.ADMIN)) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        taskRepository.delete(task);
    }

    private TaskResponse mapToResponse(Task task) {
        TaskResponse res = new TaskResponse();
        res.setId(task.getId());
        res.setTitle(task.getTitle());
        res.setDescription(task.getDescription());
        res.setStatus(task.getStatus() != null
                ? task.getStatus().name()
                : null);
        res.setPriority(task.getPriority() != null
                ? task.getPriority().name()
                : null);
        res.setDueDate(task.getDueDate());
        res.setUsername(task.getUser().getUsername());
        res.setCategoryName(task.getCategory() != null
                ? task.getCategory().getName()
                : null);
        res.setCreatedAt(task.getCreatedAt());
        return res;
    }
}