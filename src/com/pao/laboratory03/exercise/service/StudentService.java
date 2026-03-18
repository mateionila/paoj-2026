package com.pao.laboratory03.exercise.service;

import com.pao.laboratory03.exercise.exception.StudentNotFoundException;
import com.pao.laboratory03.exercise.model.Student;
import com.pao.laboratory03.exercise.model.Subject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentService {
    private static StudentService instance;

    private final List<Student> students;

    private StudentService() {
        this.students = new ArrayList<>();
    }

    public static StudentService getInstance() {
        if (instance == null) {
            instance = new StudentService();
        }
        return instance;
    }

    public void addStudent(String name, int age) {
        for (Student student : students) {
            if (student.getName().equals(name)) {
                throw new RuntimeException("Studentul '" + name + "' exista deja");
            }
        }
        students.add(new Student(name, age));
    }

    public Student findByName(String name) {
        for (Student student : students) {
            if (student.getName().equals(name)) {
                return student;
            }
        }
        throw new StudentNotFoundException("Studentul '" + name + "' nu a fost gasit");
    }

    public void addGrade(String studentName, Subject subject, double grade) {
        Student student = findByName(studentName);
        student.addGrade(subject, grade);
    }

    public void printAllStudents() {
        if (students.isEmpty()) {
            System.out.println("Nu exista studenti.");
            return;
        }
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            System.out.println((i + 1) + ". " + student);
            for (Subject subject : Subject.values()) {
                Double grade = student.getGrades().get(subject);
                if (grade != null) {
                    System.out.printf("   %s = %.2f%n", subject.name(), grade);
                }
            }
        }
    }

    public void printTopStudents() {
        System.out.println("Top studenti");
        List<Student> sortedStudents = new ArrayList<>(students);
        for (int i = 0; i < sortedStudents.size() - 1; i++) {
            for (int j = i + 1; j < sortedStudents.size(); j++) {
                if (sortedStudents.get(i).getAverage() < sortedStudents.get(j).getAverage()) {
                    Student aux = sortedStudents.get(i);
                    sortedStudents.set(i, sortedStudents.get(j));
                    sortedStudents.set(j, aux);
                }
            }
        }
        for (int i = 0; i < sortedStudents.size(); i++) {
            Student student = sortedStudents.get(i);
            System.out.printf("%d. %s - media: %.2f%n", i + 1, student.getName(), student.getAverage());
        }
    }

    public Map<Subject, Double> getAveragePerSubject() {
        Map<Subject, Double> averages = new HashMap<>();
        for (Subject subject : Subject.values()) {
            double sum = 0;
            int count = 0;
            for (Student student : students) {
                Double grade = student.getGrades().get(subject);
                if (grade != null) {
                    sum += grade;
                    count++;
                }
            }
            if (count > 0) {
                averages.put(subject, sum / count);
            }
        }
        return averages;
    }
}
