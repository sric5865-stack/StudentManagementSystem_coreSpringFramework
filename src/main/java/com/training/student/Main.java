package com.training.student;

import com.training.student.config.AppConfig;
import com.training.student.model.Student;
import com.training.student.service.StudentService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Entry point for the console-based Student Management System.
 *
 * Spring IoC Container Usage:
 * 1. Boots Spring's AnnotationConfigApplicationContext with AppConfig.class.
 * 2. Retrieves the managed StudentService bean using context.getBean().
 *    Neither StudentService nor StudentRepository is manually instantiated with `new`.
 * 3. Closes the ApplicationContext cleanly in a finally block on exit.
 */
public class Main {

    public static void main(String[] args) {
        // Initialize the Spring IoC Container using Java-based configuration.
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);
        Scanner scanner = new Scanner(System.in);

        try {
            // Retrieve the StudentService bean managed by Spring (with StudentRepository already injected).
            StudentService studentService = context.getBean(StudentService.class);
            runMenu(studentService, scanner);
        } finally {
            scanner.close();
            // Properly shut down the Spring IoC container and release resources.
            context.close();
            System.out.println("Spring ApplicationContext closed successfully.");
        }
    }

    private static void runMenu(StudentService studentService, Scanner scanner) {
        boolean running = true;

        while (running) {
            printMenu();
            String input = readLine(scanner);
            if (input == null) {
                System.out.println("\nInput stream closed. Exiting Student Management System...");
                break;
            }

            int choice;
            try {
                choice = Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a menu number between 1 and 7.");
                continue;
            }

            switch (choice) {
                case 1:
                    handleRegisterStudent(studentService, scanner);
                    break;
                case 2:
                    handleViewAllStudents(studentService);
                    break;
                case 3:
                    handleSearchById(studentService, scanner);
                    break;
                case 4:
                    handleSearchByName(studentService, scanner);
                    break;
                case 5:
                    handleUpdateStudent(studentService, scanner);
                    break;
                case 6:
                    handleDeleteStudent(studentService, scanner);
                    break;
                case 7:
                    System.out.println("Exiting Student Management System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice! Please select an option from 1 to 7.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== STUDENT MANAGEMENT SYSTEM ==========");
        System.out.println("1. Register Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Search Student by Name");
        System.out.println("5. Update Student");
        System.out.println("6. Delete Student");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void handleRegisterStudent(StudentService studentService, Scanner scanner) {
        System.out.print("Enter Full Name: ");
        String fullName = readLine(scanner);
        if (fullName == null) {
            return;
        }

        System.out.print("Enter Email: ");
        String email = readLine(scanner);
        if (email == null) {
            return;
        }

        System.out.print("Enter Course: ");
        String course = readLine(scanner);
        if (course == null) {
            return;
        }

        Integer age = promptForInt(scanner, "Enter Age: ", "Invalid age! Please enter a valid integer.");
        if (age == null) {
            return;
        }

        try {
            Student saved = studentService.registerStudent(fullName, email, course, age);
            System.out.println("\nStudent registered successfully!");
            System.out.println("Generated Student ID: " + saved.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    private static void handleViewAllStudents(StudentService studentService) {
        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("\nNo student records found.");
            return;
        }

        System.out.println("\n--- Registered Students (" + students.size() + ") ---");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private static void handleSearchById(StudentService studentService, Scanner scanner) {
        Integer id = promptForInt(scanner, "Enter Student ID: ", "Invalid ID! Please enter a valid integer.");
        if (id == null) {
            return;
        }

        Optional<Student> studentOpt = studentService.getStudentById(id);
        if (studentOpt.isPresent()) {
            System.out.println("\nStudent found:");
            System.out.println(studentOpt.get());
        } else {
            System.out.println("\nError: No student found with ID: " + id);
        }
    }

    private static void handleSearchByName(StudentService studentService, Scanner scanner) {
        System.out.print("Enter Name (full or partial): ");
        String nameQuery = readLine(scanner);
        if (nameQuery == null) {
            return;
        }

        try {
            List<Student> matches = studentService.searchStudentByName(nameQuery);
            if (matches.isEmpty()) {
                System.out.println("\nNo students found matching '" + nameQuery.trim() + "'.");
            } else {
                System.out.println("\n--- Matching Students (" + matches.size() + ") ---");
                for (Student student : matches) {
                    System.out.println(student);
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    private static void handleUpdateStudent(StudentService studentService, Scanner scanner) {
        Integer id = promptForInt(
                scanner,
                "Enter Student ID to update: ",
                "Invalid ID! Please enter a valid integer."
        );
        if (id == null) {
            return;
        }

        Optional<Student> existingOpt = studentService.getStudentById(id);
        if (existingOpt.isEmpty()) {
            System.out.println("\nError: No student found with ID: " + id);
            return;
        }

        Student existing = existingOpt.get();
        System.out.println("\nCurrent details: " + existing);
        System.out.println("Press Enter to keep the current value.");

        System.out.print("Enter New Full Name [" + existing.getFullName() + "]: ");
        String nameInput = readLine(scanner);
        if (nameInput == null) {
            return;
        }
        String newName = nameInput.trim().isEmpty() ? existing.getFullName() : nameInput;

        System.out.print("Enter New Email [" + existing.getEmail() + "]: ");
        String emailInput = readLine(scanner);
        if (emailInput == null) {
            return;
        }
        String newEmail = emailInput.trim().isEmpty() ? existing.getEmail() : emailInput;

        System.out.print("Enter New Course [" + existing.getCourse() + "]: ");
        String courseInput = readLine(scanner);
        if (courseInput == null) {
            return;
        }
        String newCourse = courseInput.trim().isEmpty() ? existing.getCourse() : courseInput;

        System.out.print("Enter New Age [" + existing.getAge() + "]: ");
        String ageInput = readLine(scanner);
        if (ageInput == null) {
            return;
        }
        int newAge;
        if (ageInput.trim().isEmpty()) {
            newAge = existing.getAge();
        } else {
            try {
                newAge = Integer.parseInt(ageInput.trim());
            } catch (NumberFormatException e) {
                System.out.println("\nError: Invalid age! Please enter a valid integer. Update cancelled.");
                return;
            }
        }

        try {
            Student updated = studentService.updateStudent(id, newName, newEmail, newCourse, newAge);
            System.out.println("\nStudent updated successfully!");
            System.out.println("Updated details: " + updated);
        } catch (IllegalArgumentException e) {
            System.out.println("\nError: " + e.getMessage());
        }
    }

    private static void handleDeleteStudent(StudentService studentService, Scanner scanner) {
        Integer id = promptForInt(
                scanner,
                "Enter Student ID to delete: ",
                "Invalid ID! Please enter a valid integer."
        );
        if (id == null) {
            return;
        }

        Optional<Student> existingOpt = studentService.getStudentById(id);
        if (existingOpt.isEmpty()) {
            System.out.println("\nError: No student found with ID: " + id);
            return;
        }

        System.out.println("\nStudent to delete: " + existingOpt.get());
        System.out.print("Are you sure you want to delete this student? (Y/N): ");
        String confirmation = readLine(scanner);
        if (confirmation == null) {
            return;
        }

        String answer = confirmation.trim();
        if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("YES")) {
            boolean deleted = studentService.deleteStudent(id);
            if (deleted) {
                System.out.println("\nStudent with ID " + id + " deleted successfully.");
            } else {
                System.out.println("\nError: Could not delete student with ID: " + id);
            }
        } else {
            System.out.println("\nDeletion cancelled.");
        }
    }

    private static Integer promptForInt(Scanner scanner, String prompt, String errorMessage) {
        System.out.print(prompt);
        String input = readLine(scanner);
        if (input == null) {
            return null;
        }
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println("\nError: " + errorMessage);
            return null;
        }
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }
}
