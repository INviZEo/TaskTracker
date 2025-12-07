package org.example.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class Task {
    @Setter
    @EqualsAndHashCode.Include
    private Long id;
    private final String name;
    private final String description;
    private final LocalDate date;
    private Status status = Status.TODO;

    public Task(Long id, String name, String description, LocalDate date) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.description = description;
    }

    public Task(String name, String description, LocalDate date) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.id = null;
    }


    public void setStatus(Status status) {
        this.status = Objects.requireNonNull(status);
    }
}