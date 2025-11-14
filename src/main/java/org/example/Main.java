package org.example;



import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final StudentDAO dao;

    static {
        MongoDBConnection.connect();
        dao = new StudentDAO();
    }

    public static void main(String[] args) {
        try {
            while (true) {
                showMenu();
                String opt = scanner.nextLine().trim();
                switch (opt) {
                    case "1" -> addStudent();
                    case "2" -> updateStudent();
                    case "3" -> deleteStudent();
                    case "4" -> searchStudent();
                    case "5" -> listStudents();
                    case "0" -> {
                        exitApp();
                        return;
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            }
        } finally {
            MongoDBConnection.close();
            scanner.close();
        }
    }

    private static void showMenu() {
        System.out.println("\n=== Student Management System ===");
        System.out.println("1. Add student");
        System.out.println("2. Update student");
        System.out.println("3. Delete student");
        System.out.println("4. Search student (by ID or name)");
        System.out.println("5. Display all students");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private static void addStudent() {
        try {
            System.out.print("Student ID (int): ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Age: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            System.out.print("Course: ");
            String course = scanner.nextLine().trim();

            Student s = new Student(id, name, age, email, course);
            boolean ok = dao.addStudent(s);
            System.out.println(ok ? "Student added." : "StudentId already exists. Use a different ID or update.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Aborted.");
        }
    }

    private static void updateStudent() {
        try {
            System.out.print("Student ID to update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Student existing = dao.findById(id);
            if (existing == null) {
                System.out.println("No student with that ID.");
                return;
            }
            System.out.println("Current: " + existing);
            System.out.print("New name (leave blank to keep): ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) existing.setName(name);
            System.out.print("New age (leave blank to keep): ");
            String ageStr = scanner.nextLine().trim();
            if (!ageStr.isEmpty()) existing.setAge(Integer.parseInt(ageStr));
            System.out.print("New email (leave blank to keep): ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) existing.setEmail(email);
            System.out.print("New course (leave blank to keep): ");
            String course = scanner.nextLine().trim();
            if (!course.isEmpty()) existing.setCourse(course);

            boolean ok = dao.updateStudent(existing);
            System.out.println(ok ? "Student updated." : "Update failed.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Aborted.");
        }
    }

    private static void deleteStudent() {
        try {
            System.out.print("Student ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            boolean ok = dao.deleteStudent(id);
            System.out.println(ok ? "Deleted." : "No student with that ID.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Aborted.");
        }
    }

    private static void searchStudent() {
        System.out.print("Search by [1] ID or [2] Name? ");
        String c = scanner.nextLine().trim();
        if ("1".equals(c)) {
            try {
                System.out.print("Enter ID: ");
                int id = Integer.parseInt(scanner.nextLine().trim());
                Student s = dao.findById(id);
                System.out.println(s == null ? "Not found." : s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID.");
            }
        } else if ("2".equals(c)) {
            System.out.print("Enter name (partial allowed): ");
            String name = scanner.nextLine().trim();
            List<Student> list = dao.findByName(name);
            if (list.isEmpty()) System.out.println("No students found.");
            else list.forEach(System.out::println);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void listStudents() {
        List<Student> list = dao.listAll();
        if (list.isEmpty()) {
            System.out.println("No students stored.");
        } else {
            list.forEach(System.out::println);
        }
    }

    private static void exitApp() {
        System.out.println("Exiting. Goodbye!");
    }
}
