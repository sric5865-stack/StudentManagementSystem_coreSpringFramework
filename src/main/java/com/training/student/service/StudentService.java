package com.training.student.service;

import com.training.student.model.Student;
import com.training.student.repository.StudentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service layer containing business logic and validation rules for managing students.
 *
 * Spring Dependency Injection Note:
 * StudentService depends only on the StudentRepository interface, NOT on
 * InMemoryStudentRepository directly. Spring injects the repository bean via
 * the constructor (Constructor Injection), so `new` is never used here.
 */
public class StudentService {

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final StudentRepository repository;

    /**
     * Constructor used by Spring's IoC container for Constructor Injection.
     *
     * @param repository StudentRepository bean provided by Spring configuration
     */
    public StudentService(StudentRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("StudentRepository dependency must not be null.");
        }
        this.repository = repository;
    }

    /**
     * Validates and registers a new student record.
     *
     * @param fullName student's full name
     * @param email    student's email address
     * @param course   enrolled course
     * @param age      student's age
     * @return the newly registered student with its generated unique ID
     * @throws IllegalArgumentException if validation fails or email already exists
     */
    public Student registerStudent(String fullName, String email, String course, int age) {
        Student student = new Student(
                normalize(fullName),
                normalize(email),
                normalize(course),
                age
        );
        validateStudent(student);
        return repository.save(student);
    }

    /**
     * Returns all registered students.
     *
     * @return list of students
     */
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    /**
     * Finds a student by unique ID.
     *
     * @param id student ID
     * @return Optional containing the student if found, otherwise empty
     */
    public Optional<Student> getStudentById(int id) {
        return repository.findById(id);
    }

    /**
     * Searches students using a case-insensitive full or partial name match.
     *
     * @param nameQuery full or partial student name
     * @return list of matching students
     * @throws IllegalArgumentException if the search query is empty
     */
    public List<Student> searchStudentByName(String nameQuery) {
        String normalizedQuery = normalize(nameQuery);
        if (normalizedQuery.isEmpty()) {
            throw new IllegalArgumentException("Search name cannot be empty.");
        }

        String lowerQuery = normalizedQuery.toLowerCase(Locale.ROOT);
        List<Student> matches = new ArrayList<>();
        for (Student student : repository.findAll()) {
            if (student.getFullName() != null
                    && student.getFullName().toLowerCase(Locale.ROOT).contains(lowerQuery)) {
                matches.add(student);
            }
        }
        return matches;
    }

    /**
     * Updates an existing student after verifying existence and validating new data.
     *
     * @param id       ID of the student to update
     * @param fullName updated full name
     * @param email    updated email address
     * @param course   updated course name
     * @param age      updated age
     * @return the updated student record
     * @throws IllegalArgumentException if the student does not exist or validation fails
     */
    public Student updateStudent(int id, String fullName, String email, String course, int age) {
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("No student found with ID: " + id);
        }

        Student updatedStudent = new Student(
                id,
                normalize(fullName),
                normalize(email),
                normalize(course),
                age
        );
        validateStudent(updatedStudent, id);

        boolean updated = repository.update(updatedStudent);
        if (!updated) {
            throw new IllegalArgumentException("Failed to update student with ID: " + id);
        }
        return updatedStudent;
    }

    /**
     * Deletes a student by unique ID.
     *
     * @param id student ID to delete
     * @return true if deleted, false if no student with that ID exists
     */
    public boolean deleteStudent(int id) {
        return repository.deleteById(id);
    }

    /**
     * Validates a student record against all business rules, including duplicate email checks.
     *
     * @param student student to validate
     * @throws IllegalArgumentException if any validation rule fails
     */
    public void validateStudent(Student student) {
        Integer excludeStudentId = (student != null && student.getId() > 0) ? student.getId() : null;
        validateStudent(student, excludeStudentId);
    }

    private void validateStudent(Student student, Integer excludeStudentId) {
        if (student == null) {
            throw new IllegalArgumentException("Student details cannot be null.");
        }

        String fullName = normalize(student.getFullName());
        String email = normalize(student.getEmail());
        String course = normalize(student.getCourse());
        int age = student.getAge();

        if (fullName.isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (fullName.length() < MIN_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Full name must contain at least " + MIN_NAME_LENGTH + " characters."
            );
        }

        if (email.isEmpty()) {
            throw new IllegalArgumentException("Email address cannot be empty.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(
                    "Invalid email format. Please enter a valid email (e.g., student@example.com)."
            );
        }

        if (course.isEmpty()) {
            throw new IllegalArgumentException("Course cannot be empty.");
        }

        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Age must be between " + MIN_AGE + " and " + MAX_AGE + "."
            );
        }

        for (Student existing : repository.findAll()) {
            if (excludeStudentId != null && existing.getId() == excludeStudentId) {
                continue;
            }
            if (existing.getEmail() != null && existing.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException(
                        "A student with email '" + email + "' is already registered."
                );
            }
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
