package com.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.TaskRequestDTO;
import com.taskmanager.dto.TaskResponseDTO;
import com.taskmanager.enums.TaskPriority;
import com.taskmanager.enums.TaskStatus;
import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private TaskResponseDTO responseDTO;
    private TaskRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        responseDTO = new TaskResponseDTO(
            1L, "Test Task", "Test Description",
            TaskStatus.PENDING, TaskPriority.MEDIUM,
            LocalDateTime.now().plusDays(1),
            LocalDateTime.now(), LocalDateTime.now(), null
        );

        requestDTO = new TaskRequestDTO(
            "New Task", "New Description",
            TaskPriority.HIGH, LocalDateTime.now().plusDays(2)
        );
    }

    @Test
    void shouldGetAllTasks() throws Exception {
        List<TaskResponseDTO> tasks = Arrays.asList(responseDTO);
        when(taskService.getAllTasks(any(), any(), any(), any(), any())).thenReturn(tasks);

        mockMvc.perform(get("/api/v1/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("Test Task"));
    }

    @Test
    void shouldGetTaskById() throws Exception {
        when(taskService.getTaskById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/v1/tasks/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    void shouldReturn404WhenTaskNotFound() throws Exception {
        when(taskService.getTaskById(999L)).thenThrow(new TaskNotFoundException(999L));

        mockMvc.perform(get("/api/v1/tasks/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldCreateTask() throws Exception {
        when(taskService.createTask(any(TaskRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    void shouldReturn400WhenCreatingInvalidTask() throws Exception {
        requestDTO.setTitle("");

        mockMvc.perform(post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateTask() throws Exception {
        when(taskService.updateTask(eq(1L), any(TaskRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/v1/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldUpdateTaskStatus() throws Exception {
        when(taskService.updateTaskStatus(eq(1L), any(TaskStatus.class))).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/v1/tasks/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"COMPLETED\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        doNothing().when(taskService).deleteTask(1L);

        mockMvc.perform(delete("/api/v1/tasks/1"))
            .andExpect(status().isNoContent());
    }

    @Test
    void shouldFilterTasksByPeriod() throws Exception {
        List<TaskResponseDTO> tasks = Arrays.asList(responseDTO);
        when(taskService.getAllTasks(eq("TODAY"), any(), any(), any(), any())).thenReturn(tasks);

        mockMvc.perform(get("/api/v1/tasks?period=TODAY"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldFilterTasksByStatus() throws Exception {
        List<TaskResponseDTO> tasks = Arrays.asList(responseDTO);
        when(taskService.getAllTasks(any(), eq(TaskStatus.PENDING), any(), any(), any()))
            .thenReturn(tasks);

        mockMvc.perform(get("/api/v1/tasks?status=PENDING"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }
}
