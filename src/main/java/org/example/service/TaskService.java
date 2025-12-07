package org.example.service;

import org.example.dto.Status;
import org.example.dto.Task;

import java.time.LocalDate;
import java.util.List;

public interface TaskService {
    /** Создать новую задачу */
    Task createTask(String name, String description, LocalDate dueDate);

    /** Получить все задачи */
    List<Task> getAllTasks();

    /** Получить задачу по id */
    Task getTaskById(Long id);

    /** Обновить задачу, по id внутри объекта */
    Task updateTask(Task task);

    /** Удалить задачу */
    void deleteTaskById(Long id);

    /** Фильтрация по статусу */
    List<Task> getTasksByStatus(Status status);

    /** Сортировка задач по созданию (в порядке возрастания) */
    List<Task> getTasksSortedByDueDate();

    /** Сортировка задач по статусу TODO -> IN_PROGRESS -> DONE */
    List<Task> getTasksSortedByStatus();
}
