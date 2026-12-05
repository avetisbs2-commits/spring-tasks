package com.example.weatherbuddy.exception;

/**
 * Thrown by the unfinished student TODOs.
 * The REST API answers 501 Not Implemented; the page shows "Not implemented yet".
 * It is never shown as real weather.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class TaskNotImplementedException extends RuntimeException {
    private final int taskNumber;

    public TaskNotImplementedException(int taskNumber, String task) {
        super("Not implemented yet: TODO " + taskNumber + " (" + task + ")");
        this.taskNumber = taskNumber;
    }

    public int getTaskNumber() {
        return taskNumber;
    }
}
