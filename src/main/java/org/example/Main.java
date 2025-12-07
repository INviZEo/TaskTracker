package org.example;

import org.example.controller.TaskController;
import org.example.repository.TaskRepository;
import org.example.repository.TaskRepositoryImpl;
import org.example.service.TaskService;
import org.example.service.TaskServiceImpl;

public class Main {
    public static void main(String[] args) {
        TaskRepository taskRepository = new TaskRepositoryImpl();
        TaskService taskService = new TaskServiceImpl(taskRepository);
        TaskController taskController = new TaskController(taskService);

        taskController.start();
    }
}