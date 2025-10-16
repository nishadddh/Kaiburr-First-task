package com.example.taskmanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.service.TaskService;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<Task> all() {
        return taskService.all();
    }

    @GetMapping("/{id}")
    public Task get(@PathVariable String id) {
        return taskService.get(id);
    }

    @PostMapping
    public Task create(@RequestBody Task task) {
        return taskService.save(task);
    }
}
