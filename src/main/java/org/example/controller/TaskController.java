package org.example.controller;

import org.example.dto.Status;
import org.example.dto.Task;
import org.example.exception.TaskNotFoundException;
import org.example.service.TaskService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class TaskController {
    private final TaskService taskService;
    private final Scanner sc = new Scanner(System.in);

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    public void start() {
        while (true) {
            System.out.print("Введите команду: ");
            String input = sc.nextLine();

            switch (input) {
                case "add" -> addTask();
                case "list" -> listTasks();
                case "edit" -> editTask();
                case "delete" -> deleteTask();
                case "filter" -> filterByStatus();
                case "sort-date" -> sortByDueDate();
                case "sort-status" -> sortByStatus();
                case "help" -> printHelp();
                case "exit" -> {
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("Неизвестная команда: '"
                        + input.trim() + "'. Введите 'help' для справки.");
            }
        }
    }

    private void listTasks() {
        List<Task> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("Задач нет");
            return;
        }

        for (Task task : tasks) {
            String dateStr = task.getDate() == null ? "Без срока" : task.getDate().toString();
            String taskDescription = task.getDescription() == null ?
                    "Без описания" : task.getDescription().trim();

            System.out.println(task.getId()
                    + " "
                    + task.getName()
                    + " -("
                    + taskDescription
                    + ")- "
                    + " ["
                    + task.getStatus()
                    + "] "
                    + dateStr);
        }
    }

    private void addTask() {
        System.out.println(">>> Добавление новой задачи <<<");
        String name = readLine("Введите название задачи: ");
        while (name.isBlank()) {
            System.out.println("Название не может быть пустым");
            name = readLine("Ведите название задачи: ");
        }

        String description = readLine("Введите описание задачи (может быть пустым): ");

        LocalDate dueDate = null;
        String dateInput = readLine("Введите срок выполниения (дд.мм.гггг " +
                "или Enter = без срока): ");
        if (!dateInput.isBlank()) {
            try {
                dueDate = LocalDate.parse(dateInput, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                System.out.println("Дата установлена: "
                        + dueDate.format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат даты! Задача создана без срока.");
                dueDate = null;
            }
        }

        Task created = taskService.createTask(name.trim(),
                description.isBlank() ? null : description.trim(),
                dueDate);
        System.out.println("Задача добавлена успешно ID = " + created.getId());
    }

    private void deleteTask() {
        System.out.println("Введите айди задачи для удаления: ");
        String deleteId = sc.nextLine();

        long id;
        try {
            id = Long.parseLong(deleteId);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка id должен быть числом");
            return;
        }

        try {
            taskService.deleteTaskById(id);
            System.out.println("Задача с ID: " + id + " успешно удалена!");
        } catch (TaskNotFoundException e) {
            System.out.println("Задачи с ID = " + id + " не существует");
        }
    }

    private void editTask() {
        System.out.println("Введите id задачи: ");
        String searchId = sc.nextLine().trim();
        long id;

        try {
            id = Long.parseLong(searchId);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка id должен быть числом");
            return;
        }

        Task task;
        try {
            task = taskService.getTaskById(id);
        } catch (TaskNotFoundException e) {
            System.out.println("Задачи с выбранным id не существует");
            return;
        }

        System.out.println("Текущая задача: " + task);

        System.out.println("Оставьте поле пустым чтобы не менять: ");

        String updateName = readLine("Новое название: ");
        String updateDescription = readLine("Новое описание: ");
        String updateDate = readLine("Новый срок (дд.мм.гггг): ");
        String updateStatus = readLine("Новый статус (TODO/IN_PROGRESS/DONE): ");


        Task updatedTask = new Task(updateName.isBlank() ? task.getName() : updateName.trim(),
                updateDescription.isBlank() ? task.getDescription() : updateDescription.trim(),
                updateDate.isBlank() ? task.getDate()
                        : LocalDate.parse(updateDate, DateTimeFormatter.ofPattern("dd.MM.yyyy")));

        updatedTask.setId(task.getId());

        if (!updateStatus.isBlank()) {
            try {
                updatedTask.setStatus(Status.valueOf(updateStatus.toUpperCase()));
            } catch (IllegalArgumentException e) {
                System.out.println("Неверный статус, оставлено старое значение");
            }
        } else {
            updatedTask.setStatus(task.getStatus());
        }
        taskService.updateTask(updatedTask);
        System.out.println("Задача успешно обновлена");
    }

    private void filterByStatus() {
        System.out.println("Ведите статус (TODO/IN_PROGRESS/DONE): ");
        try {
            String status = sc.nextLine().toUpperCase();
            List<Task> tasks = taskService.getTasksByStatus(Status.valueOf(status));
            System.out.println(tasks);
        } catch (IllegalArgumentException e) {
            System.out.println("Несуществующий статус! Доступные: TODO, IN_PROGRESS, DONE");
        }
    }

    private void sortByDueDate() {
        List<Task> tasks = taskService.getTasksSortedByDueDate();
        printTasks(tasks, "Сортировка по дедлайну: ");
    }

    private void sortByStatus() {
        List<Task> tasks = taskService.getTasksSortedByStatus();
        printTasks(tasks, "Сортировка по статусу: ");
    }

    private void printHelp() {
        System.out.println("""
                ╔══════════════════════════════════════╗
                ║           СПИСОК КОМАНД              ║
                ╠══════════════════════════════════════╣
                ║ add          → добавить новую задачу ║
                ║ list         → показать все задачи   ║
                ║ edit         → редактировать задачу  ║
                ║ delete       → удалить задачу        ║
                ║ filter       → фильтр по статусу     ║
                ║ sort-date    → сортировка по сроку   ║
                ║ sort-status  → сортировка по статусу ║
                ║ help         → показать эту справку  ║
                ║ exit         → выйти из приложения   ║
                ╚══════════════════════════════════════╝
                """);
    }

    private String readLine(String prompt) {
        System.out.println(prompt);
        return sc.nextLine().trim();
    }

    private void printTasks(List<Task> tasks, String title) {
        if (tasks.isEmpty()) {
            System.out.println("Задач нет");
            return;
        }
        System.out.println(title);
        for (Task task : tasks) {
            System.out.println(task);
        }
    }
}
