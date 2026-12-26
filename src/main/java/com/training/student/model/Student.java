package com.training.student.model;

import java.util.Objects;

/**
 * Domain model class representing a Student record.
 * Each student is uniquely identified by an auto-generated integer ID.
 */
public class Student {

    private int id;
    private String fullName;
    private String email;
    private String course;
    private int age;

    /**
     * Default no-argument constructor.
     */
    public Student() {
    }

    /**
     * Constructor for creating a new student before a unique ID is assigned.
     *
     * @param fullName student's full name
     * @param email    student's email address
     * @param course   enrolled course name
     * @param age      student's age
     */
    public Student(String fullName, String email, String course, int age) {
        this.fullName = fullName;
        this.email = email;
        this.course = course;
        this.age = age;
    }

    /**
     * Full parameterized constructor including a unique student ID.
     *
     * @param id       unique student identifier
     * @param fullName student's full name
     * @param email    student's email address
     * @param course   enrolled course name
     * @param age      student's age
     */
    public Student(int id, String fullName, String email, String course, int age) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.course = course;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return String.format(
                "Student { ID=%d, Name='%s', Email='%s', Course='%s', Age=%d }",
                id, fullName, email, course, age
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Student)) {
            return false;
        }
        Student student = (Student) o;
        return id == student.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
