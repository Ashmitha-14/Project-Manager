package com.example.taskmanager.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void testPrePersist() {
        Task task = new Task();
        assertNull(task.getCreatedAt());

        task.onCreate();

        assertNotNull(task.getCreatedAt());
        assertEquals(TaskStatus.TODO, task.getStatus());
    }
}
