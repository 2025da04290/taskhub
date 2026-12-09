package com.example.taskhub.service;

import com.example.taskhub.common.TaskRequest;
import com.example.taskhub.common.TaskResponse;
import com.example.taskhub.common.TaskStatus;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<TaskResponse> list(TaskStatus status) {
        List<TaskEntity> rows = status == null
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByStatusOrderByCreatedAtDesc(status);
        return rows.stream().map(TaskService::toResponse).toList();
    }

    public TaskResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        TaskEntity entity = new TaskEntity();
        entity.setTitle(request.title().trim());
        entity.setDescription(request.description());
        entity.setStatus(request.status() != null ? request.status() : TaskStatus.TODO);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        TaskEntity entity = find(id);
        entity.setTitle(request.title().trim());
        entity.setDescription(request.description());
        if (request.status() != null) {
            entity.setStatus(request.status());
        }
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private TaskEntity find(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    private static TaskResponse toResponse(TaskEntity e) {
        return new TaskResponse(e.getId(), e.getTitle(), e.getDescription(),
                e.getStatus(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
