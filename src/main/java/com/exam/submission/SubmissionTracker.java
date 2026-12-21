package com.exam.submission;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Remembers which student has already submitted which exam.
 * The lock makes "check then record" one atomic step, so if the same student
 * submits twice at the same moment, only one submission is accepted.
 */
public class SubmissionTracker {

    private final Set<String> submitted = new HashSet<>();
    private final ReentrantLock lock = new ReentrantLock();

    /** Returns true for the first submission, false if it was already submitted. */
    public boolean markSubmitted(String studentId, String examId) {
        lock.lock();
        try {
            return submitted.add(key(studentId, examId));
        } finally {
            lock.unlock();
        }
    }

    public boolean hasSubmitted(String studentId, String examId) {
        lock.lock();
        try {
            return submitted.contains(key(studentId, examId));
        } finally {
            lock.unlock();
        }
    }

    private String key(String studentId, String examId) {
        return studentId + ":" + examId;
    }
}
