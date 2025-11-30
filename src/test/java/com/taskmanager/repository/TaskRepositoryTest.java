package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.properties")
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    private Task task1;
    private Task task2;
    private Task task3;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();

        task1 = new Task("Task 1", "Description 1", TaskPriority.HIGH,
            LocalDateTime.now().plusDays(1));
        task1.setStatus(TaskStatus.PENDING);

        task2 = new Task("Task 2", "Description 2", TaskPriority.MEDIUM,
            LocalDateTime.now().plusDays(2));
        task2.setStatus(TaskStatus.COMPLETED);

        task3 = new Task("Task 3", "Description 3", TaskPriority.LOW,
            LocalDateTime.now().plusDays(3));
        task3.setStatus(TaskStatus.IN_PROGRESS);

        taskRepository.save(task1);
        taskRepository.save(task2);
        taskRepository.save(task3);
    }

    @Test
    void shouldSaveAndRetrieveTask() {
        Task task = new Task("New Task", "New Description", TaskPriority.MEDIUM,
            LocalDateTime.now().plusDays(1));

        Task saved = taskRepository.save(task);

        assertNotNull(saved.getId());
        assertEquals("New Task", saved.getTitle());
        assertEquals(TaskStatus.PENDING, saved.getStatus());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void shouldFindTasksByStatus() {
        List<Task> pendingTasks = taskRepository.findByStatus(TaskStatus.PENDING);

        assertEquals(1, pendingTasks.size());
        assertEquals("Task 1", pendingTasks.get(0).getTitle());
    }

    @Test
    void shouldFindTasksByPriority() {
        List<Task> highPriorityTasks = taskRepository.findByPriority(TaskPriority.HIGH);

        assertEquals(1, highPriorityTasks.size());
        assertEquals("Task 1", highPriorityTasks.get(0).getTitle());
    }

    @Test
    void shouldFindTasksByDateRange() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now().plusDays(2);

        List<Task> tasks = taskRepository.findByDueDateBetween(start, end);

        assertEquals(2, tasks.size());
    }

    @Test
    void shouldFindTasksByStatusAndDateRange() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now().plusDays(5);

        List<Task> tasks = taskRepository.findByStatusAndDueDateBetween(
            TaskStatus.PENDING, start, end
        );

        assertEquals(1, tasks.size());
        assertEquals("Task 1", tasks.get(0).getTitle());
    }

    @Test
    void shouldDeleteTask() {
        Long taskId = task1.getId();
        taskRepository.deleteById(taskId);

        assertFalse(taskRepository.existsById(taskId));
    }

    @Test
    void shouldUpdateTask() {
        task1.setTitle("Updated Title");
        task1.setStatus(TaskStatus.COMPLETED);

        Task updated = taskRepository.save(task1);

        assertEquals("Updated Title", updated.getTitle());
        assertEquals(TaskStatus.COMPLETED, updated.getStatus());
        assertNotNull(updated.getUpdatedAt());
    }
}
