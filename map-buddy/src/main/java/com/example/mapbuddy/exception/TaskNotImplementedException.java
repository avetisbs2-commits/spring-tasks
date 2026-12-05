package com.example.mapbuddy.exception;

/**
 * Thrown by the unfinished student TODOs.
 * The REST API answers 501 Not Implemented with the title "Integration not implemented yet".
 * It is never shown as a real address.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class TaskNotImplementedException extends RuntimeException {
    private final int taskNumber;

    public TaskNotImplementedException(int taskNumber, String task) {
        super("Integration not implemented yet: TODO " + taskNumber + " (" + task + ")");
        this.taskNumber = taskNumber;
    }

    public int getTaskNumber() {
        return taskNumber;
    }
}
