package com.taskmanager.service;

import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;

import java.util.List;

public interface TaskService {

    List<TaskResponseDTO> getAllTasks(String period, TaskStatus status,
                                     TaskPriority priority, String sort, String order);

    TaskResponseDTO getTaskById(Long id);

    TaskResponseDTO createTask(TaskRequestDTO request);

    TaskResponseDTO updateTask(Long id, TaskRequestDTO request);

    TaskResponseDTO updateTaskStatus(Long id, TaskStatus status);

    void deleteTask(Long id);
}
