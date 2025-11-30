package com.taskmanager.service;

import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.entity.Task;
import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.exception.InvalidTaskException;
import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.util.DateFilterUtil;
import com.taskmanager.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(String period, TaskStatus status,
                                            TaskPriority priority, String sort, String order) {
        List<Task> tasks;

        LocalDateTime[] dateRange = DateFilterUtil.getDateRange(period);

        if (dateRange != null && status != null && priority != null) {
            tasks = taskRepository.findByStatusAndPriorityAndDueDateBetween(
                status, priority, dateRange[0], dateRange[1]
            );
        } else if (dateRange != null && status != null) {
            tasks = taskRepository.findByStatusAndDueDateBetween(
                status, dateRange[0], dateRange[1]
            );
        } else if (dateRange != null && priority != null) {
            tasks = taskRepository.findByPriorityAndDueDateBetween(
                priority, dateRange[0], dateRange[1]
            );
        } else if (dateRange != null) {
            tasks = taskRepository.findByDueDateBetween(dateRange[0], dateRange[1]);
        } else if (status != null && priority != null) {
            tasks = taskRepository.findAll().stream()
                .filter(t -> t.getStatus() == status && t.getPriority() == priority)
                .collect(Collectors.toList());
        } else if (status != null) {
            tasks = taskRepository.findByStatus(status);
        } else if (priority != null) {
            tasks = taskRepository.findByPriority(priority);
        } else {
            tasks = taskRepository.findAll();
        }

        tasks = sortTasks(tasks, sort, order);

        return tasks.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));
        return convertToDTO(task);
    }

    @Override
    public TaskResponseDTO createTask(TaskRequestDTO request) {
        validateTaskRequest(request);

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setDueDate(request.getDueDate());
        task.setStatus(TaskStatus.PENDING);

        Task savedTask = taskRepository.save(task);

        return convertToDTO(savedTask);
    }

    @Override
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO request) {
        validateTaskRequest(request);

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setDueDate(request.getDueDate());

        Task updatedTask = taskRepository.save(task);

        return convertToDTO(updatedTask);
    }

    @Override
    public TaskResponseDTO updateTaskStatus(Long id, TaskStatus status) {
        if (status == null) {
            throw new InvalidTaskException("Status cannot be null");
        }

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));

        task.setStatus(status);

        Task updatedTask = taskRepository.save(task);

        return convertToDTO(updatedTask);
    }

    @Override
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }

        taskRepository.deleteById(id);
    }

    private void validateTaskRequest(TaskRequestDTO request) {
        try {
            ValidationUtil.validateString(request.getTitle(), "Title", 1, 200);
            if (request.getDescription() != null) {
                ValidationUtil.validateLength(request.getDescription(), "Description", 0, 1000);
            }
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskException(e.getMessage(), e);
        }
    }

    private TaskResponseDTO convertToDTO(Task task) {
        return new TaskResponseDTO(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getStatus(),
            task.getPriority(),
            task.getDueDate(),
            task.getCreatedAt(),
            task.getUpdatedAt(),
            task.getCompletedAt()
        );
    }

    private List<Task> sortTasks(List<Task> tasks, String sort, String order) {
        boolean ascending = "ASC".equalsIgnoreCase(order);

        Comparator<Task> comparator = switch (sort != null ? sort.toLowerCase() : "createdat") {
            case "duedate" -> {
                Comparator<LocalDateTime> dateComparator = ascending ?
                    Comparator.<LocalDateTime>naturalOrder() : Comparator.<LocalDateTime>reverseOrder();
                yield Comparator.comparing(Task::getDueDate, Comparator.nullsLast(dateComparator));
            }
            case "priority" -> Comparator.comparing(Task::getPriority);
            default -> Comparator.comparing(Task::getCreatedAt);
        };

        if (!ascending && !sort.equals("duedate")) {
            comparator = comparator.reversed();
        }

        return tasks.stream()
            .sorted(comparator)
            .collect(Collectors.toList());
    }
}
