# Student Management System (Core Spring Framework)

A console-based **Student Management System** built using the **Core Spring Framework 5.x** (**without Spring Boot**), **Java 11**, and **Maven**. It demonstrates clean layered architecture and fundamental Spring concepts including **Inversion of Control (IoC)**, **Dependency Injection (DI)**, **Constructor Injection**, **Spring Beans**, and **Java-based configuration (`@Configuration` and `@Bean`)**.

---

## Project Objective

To design and implement a functional, maintainable Student Management System using traditional Core Spring Framework without relying on Spring Boot, Spring Data JPA, relational databases, or REST APIs. All student records are managed in memory using an `ArrayList`, with strict separation of concerns across model, repository, service, configuration, and presentation layers.

---

## Technologies Used

| Technology | Version / Details |
| :--- | :--- |
| Java | Java 11 (source, target, and `--release 11`) |
| Spring Framework | `spring-context` 5.3.39 (Core Spring, no Spring Boot) |
| Build Tool | Apache Maven 3.x |
| Plugins | `maven-compiler-plugin` 3.13.0, `exec-maven-plugin` 3.3.0 |
| Storage | In-memory `java.util.ArrayList` |
| Interface | Console menu using `java.util.Scanner` |

---

## Project Architecture

```text
+-------------------------------------------------------+
|              Main (Console UI Layer)                  |
|  Starts AnnotationConfigApplicationContext(AppConfig) |
|  Retrieves StudentService via context.getBean()       |
+--------------------------+----------------------------+
                           |
                           v
+-------------------------------------------------------+
|           StudentService (Service Layer)              |
|  Business logic, validation & duplicate email checks  |
|  Depends on StudentRepository interface               |
|  Injected via Constructor Injection                   |
+--------------------------+----------------------------+
                           |
                           v
+-------------------------------------------------------+
|        StudentRepository (Repository Interface)       |
+--------------------------+----------------------------+
                           ^
                           | implements
+-------------------------------------------------------+
|   InMemoryStudentRepository (Data Access Layer)       |
|  ArrayList<Student> storage, unique ID generation,    |
|  duplicate ID prevention & CRUD operations            |
+-------------------------------------------------------+

Managed & wired by:
  AppConfig (@Configuration + @Bean) inside Spring IoC Container
```

---

## Folder Structure

```text
StudentManagementSystem_Task2/
│
├── pom.xml
├── .gitignore
├── README.md
│
└── src/
    └── main/
        └── java/
            └── com/
                └── training/
                    └── student/
                        ├── Main.java
                        │
                        ├── model/
                        │   └── Student.java
                        │
                        ├── repository/
                        │   ├── StudentRepository.java
                        │   └── InMemoryStudentRepository.java
                        │
                        ├── service/
                        │   └── StudentService.java
                        │
                        └── config/
                            └── AppConfig.java
```

---

## Explanation of Every Java Class

### 1. `Student` (`com.training.student.model.Student`)
- Represents a single student domain object with private fields: `id`, `fullName`, `email`, `course`, and `age`.
- Provides a default constructor, a constructor without `id` (for new students before ID generation), and a full constructor including `id`.
- Exposes getters and setters for all fields.
- Overrides `toString()` for clear console display, and overrides `equals()` / `hashCode()` based on unique `id`.

### 2. `StudentRepository` (`com.training.student.repository.StudentRepository`)
- Defines the persistence contract with CRUD methods:
  - `save(Student student)`
  - `findAll()`
  - `findById(int id)`
  - `update(Student student)`
  - `deleteById(int id)`
- Decouples the service layer from the concrete storage implementation so storage can be swapped later without changing `StudentService`.

### 3. `InMemoryStudentRepository` (`com.training.student.repository.InMemoryStudentRepository`)
- Implements `StudentRepository` using `ArrayList<Student>`.
- Automatically generates sequential unique IDs starting at `1`.
- Rejects duplicate explicit IDs.
- Uses defensive copies when saving and returning records so external changes cannot corrupt stored data.
- Contains **no** business logic or validation rules.

### 4. `StudentService` (`com.training.student.service.StudentService`)
- Implements business rules and coordinates CRUD operations through the `StudentRepository` interface.
- Receives `StudentRepository` via **Constructor Injection** (`public StudentService(StudentRepository repository)`), never calling `new InMemoryStudentRepository()`.
- Implements:
  - `registerStudent(String fullName, String email, String course, int age)`
  - `getAllStudents()`
  - `getStudentById(int id)`
  - `searchStudentByName(String nameQuery)` (case-insensitive full/partial search)
  - `updateStudent(int id, String fullName, String email, String course, int age)`
  - `deleteStudent(int id)`
  - `validateStudent(Student student)`
- Enforces validation rules:
  - Full name cannot be empty and must be at least 2 characters long.
  - Email must match a valid email format.
  - Course cannot be empty.
  - Age must be between `16` and `100` (inclusive).
  - Duplicate email addresses (case-insensitive) are rejected.

### 5. `AppConfig` (`com.training.student.config.AppConfig`)
- Java-based Spring configuration class annotated with `@Configuration`.
- Explicitly declares `studentRepository()` and `studentService(StudentRepository repository)` with `@Bean`.
- Does **not** mix `@ComponentScan` with explicit `@Bean` declarations.

### 6. `Main` (`com.training.student.Main`)
- Boots Spring using `AnnotationConfigApplicationContext(AppConfig.class)`.
- Fetches `StudentService` using `context.getBean(StudentService.class)` instead of instantiating it manually.
- Runs an interactive console menu using `Scanner`, handles invalid input gracefully without crashing, asks for confirmation before deletion, and closes the Spring `ApplicationContext` cleanly when exiting.

---

## Core Spring Concepts Explained

### Inversion of Control (IoC)
In traditional Java code, a class creates its own dependencies using `new`. With **Inversion of Control**, object creation, wiring, and lifecycle management are transferred from application code to the **Spring IoC Container**. Instead of `StudentService` creating `InMemoryStudentRepository`, Spring creates both objects and supplies the dependency automatically.

### Dependency Injection (DI)
**Dependency Injection** is the technique Spring uses to implement IoC. Dependencies required by a class are passed into it from the outside rather than looked up or constructed internally. In this project, `StudentRepository` is injected into `StudentService`.

### Spring Beans
A **Spring Bean** is any Java object instantiated, assembled, and managed by the Spring IoC container. In `AppConfig.java`, both `studentRepository` (`InMemoryStudentRepository`) and `studentService` (`StudentService`) are Spring beans (singleton-scoped by default).

### `ApplicationContext`
`ApplicationContext` is Spring's central IoC container interface. This application uses `AnnotationConfigApplicationContext`, which reads Java-based configuration (`AppConfig.class`), registers bean definitions, resolves dependencies, manages bean lifecycles, and shuts down cleanly when `context.close()` is called.

### `@Configuration` and `@Bean`
- **`@Configuration`** marks `AppConfig` as a source of Spring bean definitions.
- **`@Bean`** marks a method whose return value is registered as a managed bean in the Spring container. When `studentService(StudentRepository repository)` declares `StudentRepository` as a parameter, Spring automatically supplies the `studentRepository` bean.

### Constructor Injection
**Constructor Injection** supplies required dependencies through a class's constructor:

```java
public StudentService(StudentRepository repository) {
    this.repository = repository;
}
```

Benefits include:
- Required dependencies are guaranteed to be non-null when the object is constructed.
- The dependency field can be declared `final` (immutable).
- Makes the class easy to test by passing a mock or alternative `StudentRepository`.

---

## How to Import into Eclipse or IntelliJ IDEA

### Eclipse
1. Open Eclipse and choose **File → Import...**
2. Expand **Maven** and select **Existing Maven Projects**, then click **Next**.
3. Click **Browse...** and select the `StudentManagementSystem_Task2` folder (containing `pom.xml`).
4. Ensure `pom.xml` is checked and click **Finish**.
5. Wait for Maven to download `spring-context` dependencies.
6. Right-click `Main.java` → **Run As → Java Application**.

### IntelliJ IDEA
1. Open IntelliJ IDEA and click **Open**.
2. Select the `StudentManagementSystem_Task2` folder (or its `pom.xml`) and open it as a **Maven Project**.
3. Wait for Maven sync to complete (confirm Project SDK is Java 11 or compatible).
4. Open `src/main/java/com/training/student/Main.java`.
5. Click the green **Run** icon next to `main(String[] args)`.

---

## How to Build Using Maven

Open a terminal inside `StudentManagementSystem_Task2`:

```bash
# Clean and compile the project
mvn clean compile

# Package the project into a JAR
mvn clean package
```

---

## How to Run the Application

Using the configured Maven Exec Plugin:

```bash
mvn exec:java
```

Or run the compiled main class directly with Maven dependency classpath:

```bash
mvn compile exec:java -Dexec.mainClass="com.training.student.Main"
```

---

## Sample Console Output

```text
========== STUDENT MANAGEMENT SYSTEM ==========
1. Register Student
2. View All Students
3. Search Student by ID
4. Search Student by Name
5. Update Student
6. Delete Student
7. Exit
Enter your choice: 1
Enter Full Name: Rahul Sharma
Enter Email: rahul@gmail.com
Enter Course: Java
Enter Age: 22

Student registered successfully!
Generated Student ID: 1

========== STUDENT MANAGEMENT SYSTEM ==========
1. Register Student
2. View All Students
3. Search Student by ID
4. Search Student by Name
5. Update Student
6. Delete Student
7. Exit
Enter your choice: 2

--- Registered Students (1) ---
Student { ID=1, Name='Rahul Sharma', Email='rahul@gmail.com', Course='Java', Age=22 }

========== STUDENT MANAGEMENT SYSTEM ==========
1. Register Student
2. View All Students
3. Search Student by ID
4. Search Student by Name
5. Update Student
6. Delete Student
7. Exit
Enter your choice: 7
Exiting Student Management System. Goodbye!
Spring ApplicationContext closed successfully.
```

---

## Limitations

- Data is stored **in memory** using `ArrayList`, so all student records are cleared when the application exits.
- No database persistence or REST API layer is included, per assignment requirements.
- Designed as a single-user interactive console application.
