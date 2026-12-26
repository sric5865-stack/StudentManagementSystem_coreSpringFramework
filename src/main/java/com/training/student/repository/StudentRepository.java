package com.training.student.repository;

import com.training.student.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface defining CRUD operations for Student persistence.
 *
 * Spring Architecture Note:
 * Programming to an interface allows the Service layer (StudentService) to remain
 * loosely coupled from the storage implementation (InMemoryStudentRepository).
 * In the future, this implementation could be swapped without modifying StudentService.
 */
public interface StudentRepository {

    /**
     * Saves a student record and assigns a unique ID if one is not already set.
     *
     * @param student student entity to save
     * @return the saved student with its unique ID
     */
    Student save(Student student);

    /**
     * Retrieves all stored students.
     *
     * @return list of all students (empty list if none exist)
     */
    List<Student> findAll();

    /**
     * Finds a student by unique ID.
     *
     * @param id unique student ID
     * @return Optional containing the matching student, or empty if not found
     */
    Optional<Student> findById(int id);

    /**
     * Updates an existing student record matched by ID.
     *
     * @param student student object containing the existing ID and updated values
     * @return true if the student was found and updated, false otherwise
     */
    boolean update(Student student);

    /**
     * Deletes a student record by unique ID.
     *
     * @param id unique student ID
     * @return true if the student existed and was deleted, false otherwise
     */
    boolean deleteById(int id);
}
