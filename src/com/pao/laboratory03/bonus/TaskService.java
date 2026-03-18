package com.pao.laboratory03.bonus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskService {
    private static TaskService instance;

    private final Map<String, Task> tasksById;
    private final Map<Priority, List<Task>> tasksByPriority;
    private final List<String> auditLog;
    private int nextId;

    private TaskService() {
        this.tasksById = new HashMap<>();
        this.tasksByPriority = new HashMap<>();
        this.auditLog = new ArrayList<>();
        this.nextId = 1;
        for (Priority priority : Priority.values()) {
            tasksByPriority.put(priority, new ArrayList<>());
        }
    }

    public static TaskService getInstance() {
        if (instance == null) {
            instance = new TaskService();
        }
        return instance;
    }

    public Task addTask(String title, Priority priority) {
        String id;
        if (nextId < 10) {
            id = "T00" + nextId;
        } else if (nextId < 100) {
            id = "T0" + nextId;
        } else {
            id = "T" + nextId;
        }
        nextId++;
        return addTaskWithId(id, title, priority);
    }

    public Task addTaskWithId(String id, String title, Priority priority) {
        if (tasksById.containsKey(id)) {
            throw new DuplicateTaskException("Task-ul '" + id + "' exista deja");
        }
        Task task = new Task(id, title, priority);
        tasksById.put(id, task);
        tasksByPriority.get(priority).add(task);
        auditLog.add("[ADD] " + task.getId() + ": '" + task.getTitle() + "' (" + task.getPriority() + ")");
        return task;
    }

    public void assignTask(String taskId, String assignee) {
        Task task = getTaskById(taskId);
        task.setAssignee(assignee);
        auditLog.add("[ASSIGN] " + task.getId() + " -> " + assignee);
    }

    public void changeStatus(String taskId, Status newStatus) {
        Task task = getTaskById(taskId);
        Status currentStatus = task.getStatus();
        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new InvalidTransitionException(currentStatus, newStatus);
        }
        task.setStatus(newStatus);
        auditLog.add("[STATUS] " + task.getId() + ": " + currentStatus + " -> " + newStatus);
    }

    public List<Task> getTasksByPriority(Priority priority) {
        return new ArrayList<>(tasksByPriority.getOrDefault(priority, new ArrayList<>()));
    }

    public Map<Status, Long> getStatusSummary() {
        Map<Status, Long> summary = new HashMap<>();
        for (Status status : Status.values()) {
            long count = 0;
            for (Task task : tasksById.values()) {
                if (task.getStatus() == status) {
                    count++;
                }
            }
            summary.put(status, count);
        }
        return summary;
    }

    public List<Task> getUnassignedTasks() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasksById.values()) {
            if (task.getAssignee() == null) {
                result.add(task);
            }
        }
        return result;
    }

    public void printAuditLog() {
        for (String entry : auditLog) {
            System.out.println(entry);
        }
    }

    public double getTotalUrgencyScore(int baseDays) {
        double total = 0;
        for (Task task : tasksById.values()) {
            if (task.getStatus() != Status.DONE && task.getStatus() != Status.CANCELLED) {
                total += task.getPriority().calculateScore(baseDays);
            }
        }
        return total;
    }

    public Task getTaskById(String taskId) {
        Task task = tasksById.get(taskId);
        if (task == null) {
            throw new TaskNotFoundException("Task-ul '" + taskId + "' nu a fost gasit");
        }
        return task;
    }
}
