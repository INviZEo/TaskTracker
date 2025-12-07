package org.example.repository;

import org.example.dto.Task;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class TaskRepositoryImpl implements TaskRepository {
    private final Map<Long, Task> tasks = new HashMap<>();
    private static AtomicLong nextId = new AtomicLong(1L);

    @Override
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(nextId.getAndIncrement());
        }
        tasks.put(task.getId(), task);
        return task;
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public void deleteById(Long id) {
        tasks.remove(id);
    }

    @Override
    public boolean existsById(Long id) {
        return tasks.containsKey(id);
    }
}