import java.io.*;
import java.util.*;

public class StudentManagementSystem {
    private List<Student> students = new ArrayList<>();
    private static final String FILE_NAME = "students.txt";
    private int nextId = 1;

    // Constructor
    public StudentManagementSystem() {
        loadStudentsFromFile();
    }

    // ==================== FILE HANDLING METHODS ====================

    /**
     * Load students from text file when program starts
     */
    public void loadStudentsFromFile() {
        try {
            File file = new File(FILE_NAME);

            if (!file.exists()) {
                System.out.println("No existing data found. Starting with empty database.");
                return;
            }

            BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
            String line;
            while ((line = reader.readLine()) != null) {
                Student student = Student.fromFileFormat(line);
                if (student != null) {
                    students.add(student);
                    if (student.getId() >= nextId) {
                        nextId = student.getId() + 1;
                    }
                }
            }
            reader.close();
            System.out.println("Student data loaded successfully from " + FILE_NAME);

        } catch (IOException e) {
            System.out.println("Error loading student data: " + e.getMessage());
        }
    }

    /**
     * Save all students to text file
     */
    public void saveStudentsToFile() {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME));

            for (Student student : students) {
                writer.println(student.toFileFormat());
            }

            writer.close();
            System.out.println("Student data saved successfully to " + FILE_NAME);

        } catch (IOException e) {
            System.out.println("Error saving student data: " + e.getMessage());
        }
    }

    // ==================== STUDENT MANAGEMENT METHODS ====================

    /**
     * Add a new student with all fields
     */
    public void addStudent(int id, String name, int age, String grade, String email,
                           String major, String gender, String phone) {
        // Check if ID already exists
        if (findStudentById(id) != null) {
            System.out.println("Error: Student ID " + id + " already exists!");
            return;
        }

        Student student = new Student(id, name, age, grade, email, major, gender, phone);
        students.add(student);

        // Update nextId if needed
        if (id >= nextId) {
            nextId = id + 1;
        }

        saveStudentsToFile();
        System.out.println("Student added successfully! ID: " + student.getId());
    }

    /**
     * View all students
     */
    public void viewAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found in the database.");
            return;
        }

        System.out.println("\n=== ALL STUDENTS ===");
        System.out.println("ID   | Name                  | Age | Gender | Grade | Major            | Email               | Phone");
        System.out.println("------------------------------------------------------------------------------------------------------");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    /**
     * Find student by ID
     */
    public Student findStudentById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }

    /**
     * Update student information
     */
    /**
     * Update student information
     */
    public void updateStudent(int id, String name, int age, String grade, String email,
                              String major, String gender, String phone) {
        Student student = findStudentById(id);
        if (student != null) {
            student.setName(name);
            student.setAge(age);
            student.setGrade(grade);
            student.setEmail(email);
            student.setMajor(major);
            student.setGender(gender);
            student.setPhone(phone);
            saveStudentsToFile();
            // No console output - everything in GUI
        }

    }

    /**
     * Delete a student
     */
    public void deleteStudent(int id) {
        Student student = findStudentById(id);
        if (student != null) {
            students.remove(student);
            saveStudentsToFile();
            System.out.println("Student deleted successfully!");
        } else {
            System.out.println("Error: Student with ID " + id + " not found.");
        }
    }

    /**
     * Search students by name
     */
    public void searchStudentsByName(String searchName) {
        List<Student> results = new ArrayList<>();
        for (Student student : students) {
            if (student.getName().toLowerCase().contains(searchName.toLowerCase())) {
                results.add(student);
            }
        }

        if (results.isEmpty()) {
            System.out.println("No students found with name containing: " + searchName);
        } else {
            System.out.println("\n=== SEARCH RESULTS ===");
            System.out.println("ID   | Name                  | Age | Gender | Grade | Major            | Email               | Phone");
            System.out.println("------------------------------------------------------------------------------------------------------");
            for (Student student : results) {
                System.out.println(student);
            }
        }
    }

    /**
     * Get student count
     */
    public int getStudentCount() {
        return students.size();
    }

    /**
     * Get student by index
     */
    public Student getStudentByIndex(int index) {
        if (index >= 0 && index < students.size()) {
            return students.get(index);
        }
        return null;
    }

    /**
     * Get total number of students
     */
    public int getTotalStudents() {
        return students.size();
    }

    /**
     * Get all students for GUI display
     */
    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }
    // ==================== ATTENDANCE METHODS ====================

    /**
     * Mark attendance for a student (NO CONSOLE OUTPUT)
     */
    public void markAttendance(int studentId, String status) {
        try {
            String date = java.time.LocalDate.now().toString();
            String time = java.time.LocalTime.now().toString().substring(0, 8);

            // Save to attendance file
            PrintWriter writer = new PrintWriter(new FileWriter("attendance.txt", true));
            writer.println(studentId + "," + status + "," + date + "," + time);
            writer.close();

        } catch (IOException e) {
            // No console output
        }
    }

    /**
     * Get today's attendance for a student (NO CONSOLE OUTPUT)
     */
    public String getTodaysAttendance(int studentId) {
        try {
            String today = java.time.LocalDate.now().toString();
            File file = new File("attendance.txt");

            if (!file.exists()) {
                return "📅 Not Marked";
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    int id = Integer.parseInt(parts[0]);
                    String date = parts[2];
                    if (id == studentId && date.equals(today)) {
                        reader.close();
                        String status = parts[1];
                        switch(status) {
                            case "Present": return "✅ Present";
                            case "Absent": return "❌ Absent";
                            case "Leave": return "📝 Leave";
                            default: return "📅 " + status;
                        }
                    }
                }
            }
            reader.close();
        } catch (Exception e) {
            // No console output
        }
        return "📅 Not Marked";
    }

    /**
     * Get all attendance records (NO CONSOLE OUTPUT)
     */
    public List<String[]> getAllAttendanceRecords() {
        List<String[]> records = new ArrayList<>();
        try {
            File file = new File("attendance.txt");
            if (!file.exists()) return records;

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    records.add(parts);
                }
            }
            reader.close();
        } catch (Exception e) {
            // No console output
        }
        return records;
    }

    /**
     * Get today's attendance records (NO CONSOLE OUTPUT)
     */
    public List<String[]> getTodaysAttendanceRecords() {
        List<String[]> todaysRecords = new ArrayList<>();
        String today = java.time.LocalDate.now().toString();

        try {
            File file = new File("attendance.txt");
            if (!file.exists()) return todaysRecords;

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[2].equals(today)) {
                    todaysRecords.add(parts);
                }
            }
            reader.close();
        } catch (Exception e) {
            // No console output
        }
        return todaysRecords;
    }

    /**
     * Get attendance summary for today (NO CONSOLE OUTPUT)
     */
    public String getTodaysAttendanceSummary() {
        List<String[]> todaysRecords = getTodaysAttendanceRecords();
        int present = 0, absent = 0, leave = 0;

        for (String[] record : todaysRecords) {
            String status = record[1];
            switch(status) {
                case "Present": present++; break;
                case "Absent": absent++; break;
                case "Leave": leave++; break;
            }
        }

        return String.format("📊 Today: ✅ Present: %d | ❌ Absent: %d | 📝 Leave: %d", present, absent, leave);
    }
    /**
     * Update attendance record for a student on specific date
     */
    public boolean updateAttendance(int studentId, String date, String newStatus) {
        try {
            File inputFile = new File("attendance.txt");
            File tempFile = new File("attendance_temp.txt");

            if (!inputFile.exists()) {
                return false;
            }

            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));

            boolean found = false;
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    int id = Integer.parseInt(parts[0]);
                    String recordDate = parts[2];

                    if (id == studentId && recordDate.equals(date)) {
                        // Update this record
                        writer.write(studentId + "," + newStatus + "," + date + "," + parts[3]);
                        writer.newLine();
                        found = true;
                    } else {
                        // Keep original record
                        writer.write(line);
                        writer.newLine();
                    }
                }
            }

            reader.close();
            writer.close();

            // Replace original file with updated file
            if (found) {
                inputFile.delete();
                tempFile.renameTo(inputFile);
                return true;
            } else {
                tempFile.delete();
                return false;
            }

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get student's attendance records
     */
    public List<String[]> getStudentAttendanceRecords(int studentId) {
        List<String[]> studentRecords = new ArrayList<>();
        try {
            File file = new File("attendance.txt");
            if (!file.exists()) return studentRecords;

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    int id = Integer.parseInt(parts[0]);
                    if (id == studentId) {
                        studentRecords.add(parts);
                    }
                }
            }
            reader.close();
        } catch (Exception e) {
            // No console output
        }
        return studentRecords;
    }

}