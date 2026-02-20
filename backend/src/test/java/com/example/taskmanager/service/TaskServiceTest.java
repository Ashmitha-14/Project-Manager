package com.example.taskmanager.service;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setStatus(TaskStatus.TODO);
    }

    @Test
    void createTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task createdTask = taskService.createTask(task);

        assertNotNull(createdTask);
        assertEquals("Test Task", createdTask.getTitle());
    }

    @Test
    void getAllTasks() {
        Page<Task> page = new PageImpl<>(List.of(task));
        when(taskRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<Task> result = taskService.getAllTasks(PageRequest.of(0, 5));

        assertFalse(result.isEmpty());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void getTasksByStatus() {
        when(taskRepository.findByStatus(TaskStatus.TODO)).thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByStatus(TaskStatus.TODO);

        assertFalse(result.isEmpty());
        assertEquals(TaskStatus.TODO, result.get(0).getStatus());
    }

    @Test
    void searchTasksByTitle() {
        when(taskRepository.findByTitleContainingIgnoreCase("Test")).thenReturn(List.of(task));

        List<Task> result = taskService.searchTasksByTitle("Test");

        assertFalse(result.isEmpty());
        assertEquals("Test Task", result.get(0).getTitle());
    }

    @Test
    void updateTaskStatus() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task updatedTask = taskService.updateTaskStatus(1L, TaskStatus.IN_PROGRESS);

        assertNotNull(updatedTask);
        assertEquals(TaskStatus.IN_PROGRESS, updatedTask.getStatus());
    }

    @Test
    void updateTaskStatus_NotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.updateTaskStatus(1L, TaskStatus.IN_PROGRESS));
    }

    @Test
    void deleteTask() {
        when(taskRepository.existsById(1L)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(1L);

        assertDoesNotThrow(() -> taskService.deleteTask(1L));
        verify(taskRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteTask_NotFound() {
        when(taskRepository.existsById(1L)).thenReturn(false);

        assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(1L));
    }
}
