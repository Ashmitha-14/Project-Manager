package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void findByStatus() {
        Task task = new Task();
        task.setTitle("Task 1");
        task.setStatus(TaskStatus.TODO);
        task.setCreatedAt(LocalDateTime.now());
        taskRepository.save(task);

        List<Task> tasks = taskRepository.findByStatus(TaskStatus.TODO);

        assertThat(tasks).isNotEmpty();
        assertThat(tasks.get(0).getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void findByTitleContainingIgnoreCase() {
        Task task = new Task();
        task.setTitle("Unique Search Keyword Here");
        task.setStatus(TaskStatus.TODO);
        task.setCreatedAt(LocalDateTime.now());
        taskRepository.save(task);

        List<Task> tasks = taskRepository.findByTitleContainingIgnoreCase("keyword");

        assertThat(tasks).isNotEmpty();
        assertThat(tasks.get(0).getTitle()).contains("Keyword");
    }
}
