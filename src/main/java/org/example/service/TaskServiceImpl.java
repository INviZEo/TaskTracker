package org.example.service;

import org.example.dto.Status;
import org.example.dto.Task;
import org.example.exception.TaskNotFoundException;
import org.example.repository.TaskRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /** Созадёт новую задачу с указанными параметрами
     * Название обязательно, лишние пробелы обрезаются
     *
     * @param name название задачи (не может быть пустым)
     * @param description описание задачи (не может быть null)
     * @param dueDate срок выполнения задачи (не может быть null)
     * @return созданная и сохранённая задача
     * @throws IllegalArgumentException - если название пустое или null
     */
    @Override
    public Task createTask(String name, String description, LocalDate dueDate) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Task name are mandatory");
        }

        Task task = new Task(name.trim(), description, dueDate);

        return taskRepository.save(task);
    }

    /** Возвращает список со всеми существующими задачами */
    @Override
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    /** Возвращает задачу с выбранным id, если такая существует */
    @Override
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Задача с id = " + id + " не найдена"));
    }

    /** Обновляет существующую задачу */
    @Override
    public Task updateTask(Task task) {
        Objects.requireNonNull(task, "Task не может быть null");
        if (task.getId() == null) {
            throw new IllegalArgumentException("id задачи не может быть null");
        }
        if (!taskRepository.existsById(task.getId())) {
            throw new TaskNotFoundException("Задача c id = " + task.getId() + " не найдена");
        }
        return taskRepository.save(task);
    }

    /** Удаляет существующую задачу по id*/
    @Override
    public void deleteTaskById(Long id) {
        Objects.requireNonNull(id, "id задачи не может быть null");
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Задача c id = " + id + " не найдена");
        }
        taskRepository.deleteById(id);
    }


    /** Возвращает список существующих задач с выбранным статусом. */
    @Override
    public List<Task> getTasksByStatus(Status status) {
        return taskRepository.findAll().stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    /**
     * Возвращает все задачи сортированные по сроком выполнения dueDate
     * от ближайшего к дальнему. Задачи без срока выполнения - в конец списка.
     */
    @Override
    public List<Task> getTasksSortedByDueDate() {
        return taskRepository.findAll().stream()
                .sorted(Comparator.comparing(Task::getDate,
                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /**
     * Возвращает все задачи отсортированные по статусу в формате:
     * TODO -> IN_PROGRESS -> DONE (по значению поля order в enum Status).
     */
    @Override
    public List<Task> getTasksSortedByStatus() {
        return taskRepository.findAll().stream()
                .sorted(Comparator.comparingInt(task -> task.getStatus().getOrder()))
                .toList();
    }
}