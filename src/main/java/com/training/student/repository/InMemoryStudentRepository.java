package com.training.student.repository;

import com.training.student.model.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * In-memory implementation of {@link StudentRepository} backed by an ArrayList.
 *
 * Responsibility:
 * Handles only data storage, unique ID generation, duplicate-ID prevention,
 * and CRUD operations. Business rules and validation belong in StudentService.
 */
public class InMemoryStudentRepository implements StudentRepository {

    private final List<Student> students = new ArrayList<>();
    private int nextId = 1;

    @Override
    public Student save(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student to save cannot be null.");
        }

        int assignedId = student.getId();
        if (assignedId <= 0) {
            assignedId = generateUniqueId();
            student.setId(assignedId);
        } else {
            if (existsById(assignedId)) {
                throw new IllegalArgumentException("Duplicate student ID is not allowed: " + assignedId);
            }
            if (assignedId >= nextId) {
                nextId = assignedId + 1;
            }
        }

        // Store a defensive copy so external mutations cannot bypass update().
        Student storedCopy = copyOf(student);
        students.add(storedCopy);
        return copyOf(storedCopy);
    }

    @Override
    public List<Student> findAll() {
        List<Student> result = new ArrayList<>(students.size());
        for (Student student : students) {
            result.add(copyOf(student));
        }
        return result;
    }

    @Override
    public Optional<Student> findById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return Optional.of(copyOf(student));
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean update(Student student) {
        if (student == null) {
            return false;
        }

        for (Student existing : students) {
            if (existing.getId() == student.getId()) {
                existing.setFullName(student.getFullName());
                existing.setEmail(student.getEmail());
                existing.setCourse(student.getCourse());
                existing.setAge(student.getAge());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deleteById(int id) {
        return students.removeIf(student -> student.getId() == id);
    }

    private int generateUniqueId() {
        while (existsById(nextId)) {
            nextId++;
        }
        return nextId++;
    }

    private boolean existsById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private Student copyOf(Student source) {
        return new Student(
                source.getId(),
                source.getFullName(),
                source.getEmail(),
                source.getCourse(),
                source.getAge()
        );
    }
}
