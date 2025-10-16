package com.example.taskmanager.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.taskmanager.model.Task;

public interface TaskRepository extends MongoRepository<Task, String> {
    List<Task> findByNameContainingIgnoreCase(String namePart);
}
