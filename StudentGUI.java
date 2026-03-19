import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;  // Add this line
public class StudentGUI {
    private StudentManagementSystem sms = new StudentManagementSystem();
    private JFrame frame;
    private JTabbedPane tabbedPane;
    private JTable studentTable, attendanceTable;
    private DefaultTableModel studentTableModel, attendanceTableModel;
    private int currentAttendanceIndex = 0;
    private JLabel attendanceSummaryLabel;

    public StudentGUI() {
        sms.loadStudentsFromFile();
        initializeGUI();
        refreshStudentTable();
        refreshAttendanceTable();
    }

    private void initializeGUI() {
        frame = new JFrame("GNNU STUDENT MANAGEMENT SYSTEM");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1300, 700);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(240, 245, 249));

        // ============ HEADER PANEL ============
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 204)); // GNNU Blue
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));

        JLabel titleLabel = new JLabel("GNNU STUDENT MANAGEMENT SYSTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Global Network University - Complete Student & Attendance System");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(200, 230, 255));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(new Color(0, 102, 204));
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        // Attendance summary in header
        attendanceSummaryLabel = new JLabel("📅 Loading attendance...");
        attendanceSummaryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        attendanceSummaryLabel.setForeground(Color.WHITE);
        headerPanel.add(attendanceSummaryLabel, BorderLayout.EAST);

        // ============ TABBED PANE ============
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        // Tab 1: Students Management
        tabbedPane.addTab("👥 STUDENTS", createStudentsTab());

        // Tab 2: Attendance Tracking
        tabbedPane.addTab("📝 ATTENDANCE", createAttendanceTab());

        // Tab 3: Attendance Records
        tabbedPane.addTab("📋 ATTENDANCE RECORDS", createRecordsTab());

        // ============ FOOTER ============
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(0, 51, 102));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel footerLabel = new JLabel("© 2024 GNNU - Student Management System v2.0 with Attendance Tracking");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(200, 200, 200));

        JLabel fileLabel = new JLabel("📁 Data Files: students.txt | attendance.txt");
        fileLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        fileLabel.setForeground(new Color(180, 180, 180));

        footerPanel.add(footerLabel, BorderLayout.WEST);
        footerPanel.add(fileLabel, BorderLayout.EAST);

        // ============ ASSEMBLE FRAME ============
        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.add(footerPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
        updateAttendanceSummary();
    }

    private JPanel createStudentsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Students table with attendance column
        String[] columns = {"ID", "Name", "Age", "Gender", "Grade", "Major", "Email", "Phone", "Today's Status"};
        studentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(studentTableModel);
        styleTable(studentTable);
        studentTable.getColumnModel().getColumn(8).setPreferredWidth(120); // Status column

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        // Buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 6, 10, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        buttonPanel.setBackground(Color.WHITE);

        buttonPanel.add(createStyledButton("➕ ADD STUDENT", new Color(0, 102, 204), "add"));
        buttonPanel.add(createStyledButton("🔄 REFRESH", new Color(255, 204, 0), "refresh"));
        buttonPanel.add(createStyledButton("✏️ UPDATE", new Color(0, 153, 153), "update"));
        buttonPanel.add(createStyledButton("🗑️ DELETE", new Color(204, 0, 0), "delete"));
        buttonPanel.add(createStyledButton("🔍 SEARCH", new Color(102, 0, 204), "search"));
        buttonPanel.add(createStyledButton("📝 MARK ATTENDANCE", new Color(0, 153, 76), "markAttendance"));

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAttendanceTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        panel.setBackground(new Color(245, 245, 245));

        // Current student display panel
        JPanel currentPanel = new JPanel(new BorderLayout());
        currentPanel.setBackground(Color.WHITE);
        currentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 102, 204), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("🎯 MARK ATTENDANCE - CURRENT STUDENT", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));

        JLabel studentLabel = new JLabel("Click 'Next Student' to begin", JLabel.CENTER);
        studentLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        studentLabel.setForeground(new Color(80, 80, 80));
        studentLabel.setName("studentLabel");

        currentPanel.add(titleLabel, BorderLayout.NORTH);
        currentPanel.add(studentLabel, BorderLayout.CENTER);

        // Attendance buttons panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        buttonPanel.setBackground(new Color(245, 245, 245));

        JButton presentBtn = createAttendanceButton("✅ MARK PRESENT", new Color(0, 200, 83), "Present");
        JButton absentBtn = createAttendanceButton("❌ MARK ABSENT", new Color(255, 61, 0), "Absent");
        JButton leaveBtn = createAttendanceButton("📝 MARK LEAVE", new Color(255, 193, 7), "Leave");

        buttonPanel.add(presentBtn);
        buttonPanel.add(absentBtn);
        buttonPanel.add(leaveBtn);

        // Navigation panel
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        navPanel.setBackground(new Color(245, 245, 245));
        navPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton prevBtn = createNavButton("⬅️ PREVIOUS", new Color(100, 100, 100), "prev");
        JButton nextBtn = createNavButton("NEXT ➡️", new Color(0, 102, 204), "next");
        JButton finishBtn = createNavButton("🏁 FINISH ATTENDANCE", new Color(255, 204, 0), "finish");

        navPanel.add(prevBtn);
        navPanel.add(nextBtn);
        navPanel.add(finishBtn);

        // Progress panel
        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBackground(new Color(245, 245, 245));
        progressPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JLabel progressLabel = new JLabel("Progress: 0/" + sms.getTotalStudents(), JLabel.CENTER);
        progressLabel.setFont(new Font("Arial", Font.BOLD, 16));
        progressLabel.setForeground(new Color(80, 80, 80));
        progressLabel.setName("progressLabel");

        JProgressBar progressBar = new JProgressBar();
        progressBar.setName("progressBar");
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(0, 102, 204));
        progressBar.setMaximum(sms.getTotalStudents());

        progressPanel.add(progressLabel, BorderLayout.NORTH);
        progressPanel.add(progressBar, BorderLayout.CENTER);

        panel.add(currentPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(navPanel, BorderLayout.SOUTH);
        panel.add(progressPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createRecordsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Attendance records table
        String[] columns = {"Date", "Time", "Student ID", "Student Name", "Status"};
        attendanceTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(attendanceTableModel);
        styleTable(attendanceTable);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        // Filter buttons panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JButton todayBtn = createSmallButton("📅 TODAY'S RECORDS", "today");
        JButton allBtn = createSmallButton("📋 ALL RECORDS", "all");
        JButton clearBtn = createSmallButton("🗑️ CLEAR OLD RECORDS", "clear");
        JButton exportBtn = createSmallButton("💾 EXPORT TO CSV", "export");

        filterPanel.add(todayBtn);
        filterPanel.add(allBtn);
        filterPanel.add(clearBtn);
        filterPanel.add(exportBtn);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ============ ATTENDANCE METHODS ============

    private JButton createAttendanceButton(String text, Color color, String status) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        button.addActionListener(e -> {
            if (sms.getTotalStudents() > 0 && currentAttendanceIndex < sms.getTotalStudents()) {
                Student student = sms.getStudentByIndex(currentAttendanceIndex);
                if (student != null) {
                    sms.markAttendance(student.getId(), status);

                    // Show confirmation IN GUI (not console)
                    JOptionPane.showMessageDialog(frame,
                            "✅ Attendance Marked Successfully!\n\n" +
                                    "Student: " + student.getName() + "\n" +
                                    "ID: " + student.getId() + "\n" +
                                    "Status: " + status + "\n" +
                                    "Date: " + java.time.LocalDate.now(),
                            "Attendance Confirmation",
                            JOptionPane.INFORMATION_MESSAGE);

                    nextStudent();
                }
            }
        });

        return button;
    }

    private JButton createNavButton(String text, Color color, String action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            switch(action) {
                case "prev": prevStudent(); break;
                case "next": nextStudent(); break;
                case "finish": finishAttendance(); break;
            }
        });

        return button;
    }

    private void nextStudent() {
        if (sms.getTotalStudents() > 0) {
            currentAttendanceIndex = (currentAttendanceIndex + 1) % sms.getTotalStudents();
            updateAttendanceDisplay();
        }
    }

    private void prevStudent() {
        if (sms.getTotalStudents() > 0) {
            currentAttendanceIndex = (currentAttendanceIndex - 1 + sms.getTotalStudents()) % sms.getTotalStudents();
            updateAttendanceDisplay();
        }
    }

    private void updateAttendanceDisplay() {
        if (sms.getTotalStudents() > 0) {
            Student student = sms.getStudentByIndex(currentAttendanceIndex);
            if (student != null) {
                // Update student label in attendance tab
                Component[] comps = ((JPanel)tabbedPane.getComponentAt(1)).getComponents();
                for (Component comp : comps) {
                    if (comp instanceof JPanel) {
                        Component[] subComps = ((JPanel)comp).getComponents();
                        for (Component subComp : subComps) {
                            if (subComp.getName() != null && subComp.getName().equals("studentLabel")) {
                                ((JLabel)subComp).setText(
                                        "<html><center>" +
                                                "<font size='+2' color='#0066cc'><b>" + student.getName() + "</b></font><br>" +
                                                "<font color='#666666'>ID: " + student.getId() +
                                                " | Age: " + student.getAge() +
                                                " | Major: " + student.getMajor() + "</font><br><br>" +
                                                "<font color='#009900' size='+1'>Today's Status: " +
                                                sms.getTodaysAttendance(student.getId()) + "</font>" +
                                                "</center></html>"
                                );
                            }
                            if (subComp.getName() != null && subComp.getName().equals("progressLabel")) {
                                ((JLabel)subComp).setText("Progress: " + (currentAttendanceIndex + 1) + "/" + sms.getTotalStudents());
                            }
                            if (subComp instanceof JProgressBar && subComp.getName() != null && subComp.getName().equals("progressBar")) {
                                ((JProgressBar)subComp).setValue(currentAttendanceIndex + 1);
                            }
                        }
                    }
                }
            }
        }
    }

    private void finishAttendance() {
        int markedToday = sms.getTodaysAttendanceRecords().size();
        int totalStudents = sms.getTotalStudents();

        JOptionPane.showMessageDialog(frame,
                "🏁 Attendance Session Complete!\n\n" +
                        "Marked today: " + markedToday + " students\n" +
                        "Total students: " + totalStudents + "\n" +
                        "Unmarked: " + (totalStudents - markedToday) + " students\n\n" +
                        "Check the Attendance Records tab to view all data.",
                "Attendance Complete",
                JOptionPane.INFORMATION_MESSAGE);

        refreshStudentTable();
        refreshAttendanceTable();
        updateAttendanceSummary();
    }

    private void refreshAttendanceTable() {
        attendanceTableModel.setRowCount(0);
        List<String[]> records = sms.getAllAttendanceRecords();

        for (String[] record : records) {
            String status = record[1];
            String statusWithIcon = status;
            switch(status) {
                case "Present": statusWithIcon = "✅ Present"; break;
                case "Absent": statusWithIcon = "❌ Absent"; break;
                case "Leave": statusWithIcon = "📝 Leave"; break;
            }

            // Get student name from ID
            String studentName = "Unknown";
            try {
                int studentId = Integer.parseInt(record[0]);
                Student student = sms.findStudentById(studentId);
                if (student != null) {
                    studentName = student.getName();
                }
            } catch (Exception e) {
                // Ignore
            }

            Object[] rowData = {
                    record[2], // Date
                    record[3], // Time
                    record[0], // Student ID
                    studentName, // Student Name
                    statusWithIcon // Status with icon
            };
            attendanceTableModel.addRow(rowData);
        }
    }

    private void showTodaysRecords() {
        attendanceTableModel.setRowCount(0);
        List<String[]> records = sms.getTodaysAttendanceRecords();

        for (String[] record : records) {
            String status = record[1];
            String statusWithIcon = status;
            switch(status) {
                case "Present": statusWithIcon = "✅ Present"; break;
                case "Absent": statusWithIcon = "❌ Absent"; break;
                case "Leave": statusWithIcon = "📝 Leave"; break;
            }

            // Get student name from ID
            String studentName = "Unknown";
            try {
                int studentId = Integer.parseInt(record[0]);
                Student student = sms.findStudentById(studentId);
                if (student != null) {
                    studentName = student.getName();
                }
            } catch (Exception e) {
                // Ignore
            }

            Object[] rowData = {
                    record[2], // Date
                    record[3], // Time
                    record[0], // Student ID
                    studentName, // Student Name
                    statusWithIcon // Status with icon
            };
            attendanceTableModel.addRow(rowData);
        }

        JOptionPane.showMessageDialog(frame,
                "📅 Today's Attendance Records\n\n" +
                        "Total records: " + records.size() + "\n" +
                        "Date: " + java.time.LocalDate.now(),
                "Today's Records",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateAttendanceSummary() {
        attendanceSummaryLabel.setText(sms.getTodaysAttendanceSummary());
    }

    // ============ OTHER METHODS ============

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(0, 102, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(230, 230, 230));
    }

    private JButton createStyledButton(String text, Color color, String action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            switch(action) {
                case "add": addStudent(); break;
                case "refresh": refreshStudentTable(); break;
                case "update": updateStudent(); break;
                case "delete": deleteStudent(); break;
                case "search": searchStudent(); break;
                case "markAttendance": startAttendance(); break;
            }
        });

        return button;
    }

    private JButton createSmallButton(String text, String action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(50, 50, 50));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            switch(action) {
                case "today": showTodaysRecords(); break;
                case "all": refreshAttendanceTable(); break;
                case "clear": clearOldRecords(); break;
                case "export": exportAttendance(); break;
            }
        });

        return button;
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        List<Student> allStudents = sms.getAllStudents();

        for (Student student : allStudents) {
            Object[] rowData = {
                    student.getId(),
                    student.getName(),
                    student.getAge(),
                    getGenderIcon(student.getGender()),
                    student.getGrade(),
                    student.getMajor(),
                    student.getEmail(),
                    student.getPhone(),
                    sms.getTodaysAttendance(student.getId())
            };
            studentTableModel.addRow(rowData);
        }

        frame.setTitle("GNNU STUDENT MANAGEMENT SYSTEM - Total Students: " + allStudents.size());
        updateAttendanceSummary();
    }

    private String getGenderIcon(String gender) {
        if (gender.equalsIgnoreCase("male")) return "👨 Male";
        else if (gender.equalsIgnoreCase("female")) return "👩 Female";
        else return "⚧ " + gender;
    }

    private void startAttendance() {
        if (sms.getTotalStudents() == 0) {
            JOptionPane.showMessageDialog(frame,
                    "❌ No Students Found\n\n" +
                            "Please add students first before marking attendance.",
                    "No Students",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentAttendanceIndex = 0;
        tabbedPane.setSelectedIndex(1); // Switch to attendance tab
        updateAttendanceDisplay();

        JOptionPane.showMessageDialog(frame,
                "📝 Attendance Tracking Started!\n\n" +
                        "Instructions:\n" +
                        "1. Use ✅ PRESENT, ❌ ABSENT, or 📝 LEAVE buttons\n" +
                        "2. Use ⬅️ PREVIOUS and NEXT ➡️ buttons to navigate\n" +
                        "3. Click 🏁 FINISH ATTENDANCE when done\n\n" +
                        "All data saves automatically to attendance.txt",
                "Start Attendance",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearOldRecords() {
        int confirm = JOptionPane.showConfirmDialog(frame,
                "⚠️ Clear Old Attendance Records\n\n" +
                        "This will delete all attendance records older than 30 days.\n" +
                        "Today's records will be kept.\n\n" +
                        "Are you sure?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(frame,
                    "🗑️ Clear Feature Coming Soon\n\n" +
                            "This feature will be available in the next update.",
                    "Feature Coming Soon",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportAttendance() {
        JOptionPane.showMessageDialog(frame,
                "💾 Export Feature Coming Soon\n\n" +
                        "Export attendance data to CSV file.",
                "Feature Coming Soon",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ============ STUDENT MANAGEMENT METHODS ============

    private void addStudent() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField gradeField = new JTextField();

        String[] majors = {"Computer Science", "Information Technology", "Engineering",
                "Business Administration", "Medicine", "Arts & Humanities",
                "Science", "Law", "Education", "Other"};
        JComboBox<String> majorCombo = new JComboBox<>(majors);

        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        panel.add(new JLabel("Student ID:"));
        panel.add(idField);
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Age:"));
        panel.add(ageField);
        panel.add(new JLabel("Gender:"));
        panel.add(genderCombo);
        panel.add(new JLabel("Grade:"));
        panel.add(gradeField);
        panel.add(new JLabel("Major:"));
        panel.add(majorCombo);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        int result = JOptionPane.showConfirmDialog(frame, panel, "➕ Add New Student",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                String gender = (String) genderCombo.getSelectedItem();
                String grade = gradeField.getText().trim();
                String major = (String) majorCombo.getSelectedItem();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();

                if (name.isEmpty() || grade.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "❌ Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                sms.addStudent(id, name, age, grade, email, major, gender, phone);
                refreshStudentTable();

                JOptionPane.showMessageDialog(frame,
                        "✅ Student added successfully!\n" +
                                "ID: " + id + "\n" +
                                "Name: " + name + "\n" +
                                "Data saved to students.txt");

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame,
                        "❌ Please enter valid numbers for ID and Age!",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteStudent() {
        String idStr = JOptionPane.showInputDialog(frame,
                "Enter Student ID to delete:");

        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(idStr.trim());
                sms.deleteStudent(id);
                refreshStudentTable();
                JOptionPane.showMessageDialog(frame, "✅ Student deleted successfully!");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "❌ Please enter a valid ID number!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateStudent() {
        // First, ask for student ID
        String idStr = JOptionPane.showInputDialog(frame,
                "✏️ UPDATE STUDENT INFORMATION\n\n" +
                        "Enter Student ID to update:",
                "Update Student",
                JOptionPane.QUESTION_MESSAGE);

        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }

        try {
            int studentId = Integer.parseInt(idStr.trim());
            Student student = sms.findStudentById(studentId);

            if (student == null) {
                JOptionPane.showMessageDialog(frame,
                        "❌ Student Not Found\n\n" +
                                "Student ID " + studentId + " does not exist.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Show update options
            String[] options = {"📝 Update Student Information",
                    "📅 Update Attendance Record",
                    "❌ Cancel"};

            int choice = JOptionPane.showOptionDialog(frame,
                    "✏️ What would you like to update for:\n\n" +
                            "Student: " + student.getName() + " (ID: " + student.getId() + ")\n" +
                            "Major: " + student.getMajor() + "\n" +
                            "Grade: " + student.getGrade(),
                    "Update Options",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 0) {
                // Update Student Information
                updateStudentInfo(student);
            } else if (choice == 1) {
                // Update Attendance Record
                updateAttendanceRecord(student);
            }
            // If choice == 2 or -1, cancel

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame,
                    "❌ Invalid ID\n\n" +
                            "Please enter a valid student ID number.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudentInfo(Student student) {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("✏️ Update Student: " + student.getName() + " (ID: " + student.getId() + ")");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(new Color(0, 102, 204));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        JPanel titlePanel = new JPanel();
        titlePanel.add(titleLabel);
        panel.add(titlePanel);
        panel.add(new JLabel()); // Empty cell

        JTextField nameField = new JTextField(student.getName());
        JTextField ageField = new JTextField(String.valueOf(student.getAge()));
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderCombo.setSelectedItem(student.getGender());
        JTextField gradeField = new JTextField(student.getGrade());

        String[] majors = {"Computer Science", "Information Technology", "Engineering",
                "Business Administration", "Medicine", "Arts & Humanities",
                "Science", "Law", "Education", "Other"};
        JComboBox<String> majorCombo = new JComboBox<>(majors);
        majorCombo.setSelectedItem(student.getMajor());

        JTextField emailField = new JTextField(student.getEmail());
        JTextField phoneField = new JTextField(student.getPhone());

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Age:"));
        panel.add(ageField);
        panel.add(new JLabel("Gender:"));
        panel.add(genderCombo);
        panel.add(new JLabel("Grade:"));
        panel.add(gradeField);
        panel.add(new JLabel("Major:"));
        panel.add(majorCombo);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        int result = JOptionPane.showConfirmDialog(frame, panel,
                "✏️ Update Student Information",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                String gender = (String) genderCombo.getSelectedItem();
                String grade = gradeField.getText().trim();
                String major = (String) majorCombo.getSelectedItem();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();

                if (name.isEmpty() || grade.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(frame,
                            "❌ Please fill all required fields!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update student
                sms.updateStudent(student.getId(), name, age, grade, email, major, gender, phone);
                refreshStudentTable();

                JOptionPane.showMessageDialog(frame,
                        "✅ Student Updated Successfully!\n\n" +
                                "Student: " + name + " (ID: " + student.getId() + ")\n" +
                                "All changes saved to students.txt",
                        "Update Complete",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame,
                        "❌ Please enter valid numbers for Age!",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateAttendanceRecord(Student student) {
        // Get student's attendance records
        List<String[]> attendanceRecords = sms.getStudentAttendanceRecords(student.getId());

        if (attendanceRecords.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "📅 No Attendance Records\n\n" +
                            "Student " + student.getName() + " (ID: " + student.getId() + ")\n" +
                            "has no attendance records to update.\n\n" +
                            "Please mark attendance first.",
                    "No Records",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Create list of dates for selection
        String[] dateOptions = new String[attendanceRecords.size()];
        for (int i = 0; i < attendanceRecords.size(); i++) {
            String[] record = attendanceRecords.get(i);
            String date = record[2];
            String time = record[3];
            String status = record[1];

            String statusIcon = "";
            switch(status) {
                case "Present": statusIcon = "✅ "; break;
                case "Absent": statusIcon = "❌ "; break;
                case "Leave": statusIcon = "📝 "; break;
            }

            dateOptions[i] = statusIcon + date + " " + time + " - " + status;
        }

        // Let user select which record to update
        String selectedRecord = (String) JOptionPane.showInputDialog(frame,
                "📅 Select Attendance Record to Update:\n\n" +
                        "Student: " + student.getName() + " (ID: " + student.getId() + ")\n" +
                        "Total records: " + attendanceRecords.size(),
                "Select Record",
                JOptionPane.QUESTION_MESSAGE,
                null,
                dateOptions,
                dateOptions[0]);

        if (selectedRecord == null) {
            return; // User cancelled
        }

        // Extract date from selected record
        int selectedIndex = -1;
        for (int i = 0; i < dateOptions.length; i++) {
            if (dateOptions[i].equals(selectedRecord)) {
                selectedIndex = i;
                break;
            }
        }

        if (selectedIndex == -1) {
            return;
        }

        String[] selectedAttendance = attendanceRecords.get(selectedIndex);
        String date = selectedAttendance[2];
        String currentStatus = selectedAttendance[1];

        // Ask for new status
        String[] statusOptions = {"✅ Present", "❌ Absent", "📝 Leave"};
        String newStatus = (String) JOptionPane.showInputDialog(frame,
                "✏️ Update Attendance Status\n\n" +
                        "Student: " + student.getName() + " (ID: " + student.getId() + ")\n" +
                        "Date: " + date + "\n" +
                        "Current Status: " + currentStatus + "\n\n" +
                        "Select new status:",
                "Update Attendance",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statusOptions,
                getStatusOption(currentStatus));

        if (newStatus == null) {
            return; // User cancelled
        }

        // Extract status text (remove emoji)
        String newStatusText = newStatus.substring(2); // Remove emoji and space

        // Update attendance
        boolean success = sms.updateAttendance(student.getId(), date, newStatusText);

        if (success) {
            JOptionPane.showMessageDialog(frame,
                    "✅ Attendance Updated Successfully!\n\n" +
                            "Student: " + student.getName() + " (ID: " + student.getId() + ")\n" +
                            "Date: " + date + "\n" +
                            "New Status: " + newStatusText + "\n\n" +
                            "Record updated in attendance.txt",
                    "Update Complete",
                    JOptionPane.INFORMATION_MESSAGE);

            refreshStudentTable();
            refreshAttendanceTable();
            updateAttendanceSummary();
        } else {
            JOptionPane.showMessageDialog(frame,
                    "❌ Update Failed\n\n" +
                            "Could not update attendance record.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getStatusOption(String currentStatus) {
        switch(currentStatus) {
            case "Present": return "✅ Present";
            case "Absent": return "❌ Absent";
            case "Leave": return "📝 Leave";
            default: return "✅ Present";
        }

    }

    private void searchStudent() {
        String name = JOptionPane.showInputDialog(frame, "Enter student name to search:");
        if (name != null && !name.trim().isEmpty()) {
            // Search and show results in GUI
            List<Student> results = new ArrayList<>();
            for (Student student : sms.getAllStudents()) {
                if (student.getName().toLowerCase().contains(name.toLowerCase())) {
                    results.add(student);
                }
            }

            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "🔍 Search Results\n\n" +
                                "No students found with name: " + name,
                        "Search Results",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder resultText = new StringBuilder();
                resultText.append("🔍 Search Results\n\n");
                resultText.append("Found ").append(results.size()).append(" student(s):\n\n");

                for (Student student : results) {
                    resultText.append("ID: ").append(student.getId())
                            .append(" | Name: ").append(student.getName())
                            .append(" | Major: ").append(student.getMajor())
                            .append("\n");
                }

                JOptionPane.showMessageDialog(frame,
                        resultText.toString(),
                        "Search Results",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new StudentGUI());
    }
}