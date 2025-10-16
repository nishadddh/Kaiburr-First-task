package com.example.taskmanager.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskExecution;
import com.example.taskmanager.repo.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository repo;

    private static final Pattern SAFE_CMD = Pattern.compile("^[a-zA-Z0-9_./\\-\\s]+$");

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> all() {
        return repo.findAll();
    }

    public Task get(String id) {
        return repo.findById(id).orElse(null);
    }

    public Task save(Task t) {
        if (t.getCommand() == null || !SAFE_CMD.matcher(t.getCommand()).matches()) {
            throw new IllegalArgumentException("Command contains unsafe characters. Allowed: letters, numbers, space, ., /, -, _");
        }
        return repo.save(t);
    }

    public void delete(String id) {
        repo.deleteById(id);
    }

    public List<Task> findByName(String namePart) {
        return repo.findByNameContainingIgnoreCase(namePart);
    }

    public TaskExecution runTask(String taskId) throws Exception {
        Task t = get(taskId);
        if (t == null) throw new IllegalArgumentException("Task not found: " + taskId);
        String cmd = t.getCommand();
        if (!SAFE_CMD.matcher(cmd).matches()) throw new IllegalArgumentException("Command unsafe");

        Instant start = Instant.now();

        ProcessBuilder pb = new ProcessBuilder();
        pb.command(cmd.split("\\s+"));
        pb.redirectErrorStream(true);
        Process p = pb.start();
        StringBuilder out = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                out.append(line).append("\n");
            }
        }
        int rc = p.waitFor();
        Instant end = Instant.now();

        TaskExecution exec = new TaskExecution(start, end, "exitCode=" + rc + "\n" + out.toString());
        t.getTaskExecutions().add(exec);
        repo.save(t);
        return exec;
    }
}
