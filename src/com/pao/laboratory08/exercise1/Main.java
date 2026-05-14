package com.pao.laboratory08.exercise1;

import java.io.*;
import java.util.*;

public class Main {
    private static final String FILE_PATH = "src/com/pao/laboratory08/tests/studenti.txt";

    public static void main(String[] args) throws Exception {
        List<Student> studenti = readStudents();
        Scanner scanner = new Scanner(System.in);
        String command = scanner.nextLine().trim();

        if (command.equals("PRINT")) {
            for (Student student : studenti) {
                System.out.println(student);
            }
            return;
        }

        String[] parts = command.split(" ", 2);
        String type = parts[0];
        String nume = parts[1];
        Student original = findStudent(studenti, nume);
        Student clona;

        if (type.equals("SHALLOW")) {
            clona = original.shallowClone();
        } else {
            clona = original.deepClone();
        }

        clona.getAdresa().setOras("MODIFICAT");
        System.out.println("Original: " + original);
        System.out.println("Clona: " + clona);
    }

    public static List<Student> readStudents() throws IOException {
        List<Student> studenti = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(",");
            String nume = parts[0].trim();
            int varsta = Integer.parseInt(parts[1].trim());
            String oras = parts[2].trim();
            String strada = parts[3].trim();
            studenti.add(new Student(nume, varsta, new Adresa(oras, strada)));
        }
        reader.close();
        return studenti;
    }

    private static Student findStudent(List<Student> studenti, String nume) {
        for (Student student : studenti) {
            if (student.getNume().equals(nume)) {
                return student;
            }
        }
        return null;
    }
}
