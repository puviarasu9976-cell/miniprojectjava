import java.io.*;
import java.nio.file.*;
import java.util.*;

public class StudentManagement {
    private static final Scanner sc = new Scanner(System.in);

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty() && !value.contains("|")) {
                return value;
            }
            System.out.println("Enter non-empty text without the | character.");
        }
    }

    private static String readRollNumber() {
        while (true) {
            String roll = readText("Enter roll number: ");
            if (roll.matches("[A-Za-z0-9-]+")) {
                return roll.toUpperCase(Locale.ROOT);
            }
            System.out.println("Use letters, numbers or hyphens only.");
        }
    }

    private static int readYear() {
        while (true) {
            try {
                int year = Integer.parseInt(readText("Enter year (1-4): "));
                if (year >= 1 && year <= 4) {
                    return year;
                }
            } catch (NumberFormatException e) {
                // Ask again when input is not an integer.
            }
            System.out.println("Enter a year between 1 and 4.");
        }
    }

    private static double readMarks() {
        while (true) {
            try {
                double marks = Double.parseDouble(readText("Enter marks (0-100): "));
                if (marks >= 0 && marks <= 100) {
                    return marks;
                }
            } catch (NumberFormatException e) {
                // Ask again when input is not a number.
            }
            System.out.println("Enter marks between 0 and 100.");
        }
    }

    private static void displayStudents(Collection<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        // Polymorphism: access a Student through its parent type.
        for (Person person : students) {
            person.displayDetails();
        }
    }

    public static void main(String[] args) {
        StudentManager manager = new StudentManager();

        try {
            manager.load();

            while (true) {
                System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
                System.out.println("1. Add student");
                System.out.println("2. Display all students");
                System.out.println("3. Search students");
                System.out.println("4. Update student");
                System.out.println("5. Delete student");
                System.out.println("6. Sort by marks (highest first)");
                System.out.println("7. Display average marks");
                System.out.println("8. Exit");

                String choice = readText("Enter choice: ");

                switch (choice) {
                    case "1": {
                        String roll = readRollNumber();

                        if (manager.find(roll) != null) {
                            System.out.println("Roll number already exists.");
                            break;
                        }

                        String name = readText("Enter student name: ");
                        String department = readText("Enter department: ");
                        int year = readYear();
                        double marks = readMarks();

                        manager.add(new Student(roll, name, department, year, marks));
                        manager.save();
                        System.out.println("Student added successfully.");
                        break;
                    }

                    case "2":
                        displayStudents(manager.getAllStudents());
                        break;

                    case "3": {
                        String keyword = readText("Search by roll number, name or department: ");
                        displayStudents(manager.search(keyword));
                        break;
                    }

                    case "4": {
                        Student student = manager.find(readRollNumber());

                        if (student == null) {
                            System.out.println("Student not found.");
                            break;
                        }

                        student.displayDetails();
                        String name = readText("Enter new name: ");
                        String department = readText("Enter new department: ");
                        int year = readYear();
                        double marks = readMarks();

                        student.update(name, department, year, marks);
                        manager.save();
                        System.out.println("Student updated successfully.");
                        break;
                    }

                    case "5": {
                        String roll = readRollNumber();
                        Student student = manager.find(roll);
                        if (student == null) {
                            System.out.println("Student not found.");
                            break;
                        }

                        student.displayDetails();
                        String confirm = readText("Delete this student? (y/n): ");
                        if (!confirm.equalsIgnoreCase("y")) {
                            System.out.println("Deletion cancelled.");
                            break;
                        }

                        manager.remove(roll);
                        manager.save();
                        System.out.println("Student deleted successfully.");
                        break;
                    }

                    case "6":
                        displayStudents(manager.sortByMarks());
                        break;

                    case "7":
                        if (manager.getAllStudents().isEmpty()) {
                            System.out.println("No students found.");
                        } else {
                            System.out.printf(Locale.ROOT, "Average marks: %.2f%n",
                                    manager.averageMarks());
                        }
                        break;

                    case "8":
                        System.out.println("Thank you!");
                        return;

                    default:
                        System.out.println("Invalid choice. Enter 1 to 8.");
                }
            }
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
            System.out.println("Program stopped. Check the data file and permissions.");
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Program stopped.");
        } finally {
            sc.close();
        }
    }
}

// Abstraction: a common parent for people.
abstract class Person {
    private String name;

    public Person(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    protected void setName(String name) {
        this.name = name;
    }

    public abstract void displayDetails();
}

// Inheritance and encapsulation.
class Student extends Person {
    private final String rollNumber;
    private String department;
    private int year;
    private double marks;

    public Student(String rollNumber, String name, String department, int year, double marks) {
        super(name);
        this.rollNumber = rollNumber;
        this.department = department;
        this.year = year;
        this.marks = marks;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getDepartment() {
        return department;
    }

    public int getYear() {
        return year;
    }

    public double getMarks() {
        return marks;
    }

    public void update(String name, String department, int year, double marks) {
        setName(name);
        this.department = department;
        this.year = year;
        this.marks = marks;
    }

    // Polymorphism: method overriding.
    @Override
    public void displayDetails() {
        System.out.printf(Locale.ROOT,
                "Roll: %s | Name: %s | Department: %s | Year: %d | Marks: %.2f%n",
                rollNumber, getName(), department, year, marks);
    }

    public String toFileRecord() {
        return rollNumber + "|" + getName() + "|" + department + "|" + year + "|" + marks;
    }
}

// Handles student operations, collections and file storage.
class StudentManager {
    private final LinkedHashMap<String, Student> students = new LinkedHashMap<>();
    private final Path file = Paths.get("students.txt");

    public boolean add(Student student) {
        if (students.containsKey(student.getRollNumber())) {
            return false;
        }
        students.put(student.getRollNumber(), student);
        return true;
    }

    public Student find(String roll) {
        return students.get(roll.toUpperCase(Locale.ROOT));
    }

    public void remove(String roll) {
        students.remove(roll.toUpperCase(Locale.ROOT));
    }

    public Collection<Student> getAllStudents() {
        return Collections.unmodifiableCollection(students.values());
    }

    public ArrayList<Student> search(String keyword) {
        ArrayList<Student> result = new ArrayList<>();
        String query = keyword.toLowerCase(Locale.ROOT);

        for (Student student : students.values()) {
            if (student.getRollNumber().toLowerCase(Locale.ROOT).contains(query)
                    || student.getName().toLowerCase(Locale.ROOT).contains(query)
                    || student.getDepartment().toLowerCase(Locale.ROOT).contains(query)) {
                result.add(student);
            }
        }
        return result;
    }

    public ArrayList<Student> sortByMarks() {
        ArrayList<Student> list = new ArrayList<>(students.values());

        // Comparator: highest marks first; roll number breaks ties.
        list.sort(Comparator.comparingDouble(Student::getMarks)
                .reversed().thenComparing(Student::getRollNumber));

        return list;
    }

    public double averageMarks() {
        double total = 0;

        for (Student student : students.values()) {
            total += student.getMarks();
        }

        return students.isEmpty() ? 0 : total / students.size();
    }

    public void load() throws IOException {
        if (Files.notExists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                try {
                    if (data.length != 5) {
                        throw new IllegalArgumentException();
                    }

                    String roll = data[0].toUpperCase(Locale.ROOT);
                    int year = Integer.parseInt(data[3]);
                    double marks = Double.parseDouble(data[4]);

                    if (!roll.matches("[A-Za-z0-9-]+")
                            || students.containsKey(roll)
                            || data[1].trim().isEmpty()
                            || data[2].trim().isEmpty()
                            || year < 1 || year > 4
                            || !(marks >= 0 && marks <= 100)) {
                        throw new IllegalArgumentException();
                    }

                    add(new Student(roll, data[1], data[2], year, marks));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid record in students.txt at line "
                            + lineNumber + ". Fix the file before continuing.", e);
                }
            }
        }
    }

    public void save() throws IOException {
        // Save to a temporary file before replacing existing records.
        Path temp = Files.createTempFile(file.toAbsolutePath().getParent(),
                "students-", ".tmp");

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
                for (Student student : students.values()) {
                    writer.write(student.toFileRecord());
                    writer.newLine();
                }
            }

            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
