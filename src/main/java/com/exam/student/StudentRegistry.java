package com.exam.student;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Student management module: keeps all registered students.
 */
public class StudentRegistry {

    private final Map<String, Student> students = new ConcurrentHashMap<>();

    public void register(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        students.put(student.getId(), student);
    }

    public Optional<Student> findById(String studentId) {
        if (studentId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(students.get(studentId));
    }

    public int count() {
        return students.size();
    }
}
