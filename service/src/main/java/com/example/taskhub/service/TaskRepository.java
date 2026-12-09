package com.example.taskhub.service;

import com.example.taskhub.common.TaskStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findAllByOrderByCreatedAtDesc();

    List<TaskEntity> findByStatusOrderByCreatedAtDesc(TaskStatus status);
}
