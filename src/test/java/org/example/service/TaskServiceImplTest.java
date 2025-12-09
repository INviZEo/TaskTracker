package org.example.service;

import org.example.dto.Status;
import org.example.dto.Task;
import org.example.repository.TaskRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @InjectMocks
    private TaskServiceImpl taskServiceImpl;

    @Mock
    private TaskRepository taskRepository;

    @Test
    public void createTask() {
        String name = "test";
        String description = "desc";
        LocalDate date = LocalDate.now();

        taskServiceImpl.createTask(name, description, date);

        verify(taskRepository).save(argThat(task ->
                task.getName().equals(name) &&
                        task.getDescription().equals(description) &&
                        task.getDate().equals(date)));
    }

    @Test
    public void editTask() {
        Task task = new Task(1L, "test", "desc", LocalDate.now());

        when(taskRepository.existsById(task.getId())).thenReturn(true);

        Task newTask = new Task(1L, "test2", "desc2", LocalDate.now().plusDays(5));
        newTask.setStatus(Status.DONE);

        when(taskRepository.save(newTask)).thenReturn(newTask);

        Task result = taskServiceImpl.updateTask(newTask);

        Assertions.assertEquals("test2", result.getName());
        Assertions.assertEquals("desc2", result.getDescription());
        Assertions.assertEquals(LocalDate.now().plusDays(5), result.getDate());
        Assertions.assertEquals(Status.DONE, result.getStatus());
        Assertions.assertEquals(1L, result.getId());

        verify(taskRepository).save(newTask);
    }

    @Test
    public void deleteTask() {
        Task task = new Task(1L,"test", "desc", LocalDate.now());
        when(taskRepository.existsById(task.getId())).thenReturn(true);

        taskServiceImpl.deleteTaskById(task.getId());
        verify(taskRepository).deleteById(task.getId());
    }

    @Test
    public void filterTask() {
        Task task = new Task(1L, "test", "desc", LocalDate.now());
        task.setStatus(Status.DONE);

        Task task2 = new Task(2L, "test2", "desc2", LocalDate.now().plusDays(5));
        task2.setStatus(Status.DONE);

        Task task3 = new Task(3L, "test3", "desc3", LocalDate.now().plusDays(10));
        task3.setStatus(Status.TODO);

        when(taskRepository.findAll()).thenReturn(List.of(task, task2, task3));

        List<Task> result = taskServiceImpl.getTasksByStatus(Status.DONE);

        Assertions.assertEquals(2, result.size());
    }


    @Test
    public void sortByStatus() {
        Task task = new Task(1L, "test", "desc", LocalDate.now());
        Task task2 = new Task(2L, "test2", "desc2", LocalDate.now().plusDays(5));
        Task task3 = new Task(3L, "test3", "desc3", LocalDate.now().plusDays(10));
        Task task4 = new Task(4L, "test4", "desc4", LocalDate.now().plusDays(10));
        task.setStatus(Status.DONE);
        task2.setStatus(Status.DONE);
        task3.setStatus(Status.IN_PROGRESS);
        task4.setStatus(Status.TODO);

        when(taskRepository.findAll()).thenReturn(List.of(task, task2, task3, task4));

        List<Task> result = taskServiceImpl.getTasksSortedByStatus();

        Assertions.assertEquals(task4, result.getFirst());
        Assertions.assertEquals(task3, result.get(1));
    }

    @Test
    public void sortByDate() {
        Task task = new Task(1L, "test", "desc", LocalDate.now().plusDays(18));
        Task task2 = new Task(2L, "test2", "desc2", LocalDate.now());
        Task task3 = new Task(3L, "test3", "desc3", LocalDate.now().plusDays(28));
        Task task4 = new Task(4L, "test4", "desc4", LocalDate.now().plusDays(10));

        when(taskRepository.findAll()).thenReturn(List.of(task, task2, task3, task4));

        List<Task> result = taskServiceImpl.getTasksSortedByDueDate();
        Assertions.assertEquals(task2, result.getFirst());
        Assertions.assertEquals(task4, result.get(1));
        Assertions.assertEquals(task, result.get(2));
        Assertions.assertEquals(task3, result.get(3));
    }
}