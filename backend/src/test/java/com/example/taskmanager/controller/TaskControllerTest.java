package com.example.taskmanager.controller;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setDescription("Test Description");
        task.setStatus(TaskStatus.TODO);
        task.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void createTask() throws Exception {
        given(taskService.createTask(any(Task.class))).willReturn(task);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.title").value(task.getTitle()));
    }

    @Test
    void getAllTasks() throws Exception {
        Page<Task> tasks = new PageImpl<>(List.of(task));
        given(taskService.getAllTasks(any(Pageable.class))).willReturn(tasks);

        mockMvc.perform(get("/api/tasks?page=0&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(task.getId()));
    }

    @Test
    void getTasksByStatus() throws Exception {
        given(taskService.getTasksByStatus(TaskStatus.TODO)).willReturn(List.of(task));

        mockMvc.perform(get("/api/tasks/status?value=TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(task.getId()));
    }

    @Test
    void searchTasksByTitle() throws Exception {
        given(taskService.searchTasksByTitle("Test")).willReturn(List.of(task));

        mockMvc.perform(get("/api/tasks/search?title=Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value(task.getTitle()));
    }

    @Test
    void updateTaskStatus() throws Exception {
        task.setStatus(TaskStatus.IN_PROGRESS);
        given(taskService.updateTaskStatus(eq(1L), eq(TaskStatus.IN_PROGRESS))).willReturn(task);

        mockMvc.perform(patch("/api/tasks/{id}/status", 1L)
                .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void deleteTask() throws Exception {
        doNothing().when(taskService).deleteTask(1L);

        mockMvc.perform(delete("/api/tasks/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}
