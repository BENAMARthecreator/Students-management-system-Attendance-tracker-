public class Student {
    private int id;
    private String name;
    private int age;
    private String grade;
    private String email;
    private String major;
    private String gender;
    private String phone;

    // Updated Constructor
    public Student(int id, String name, int age, String grade, String email,
                   String major, String gender, String phone) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.grade = grade;
        this.email = email;
        this.major = major;
        this.gender = gender;
        this.phone = phone;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGrade() { return grade; }
    public String getEmail() { return email; }
    public String getMajor() { return major; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setEmail(String email) { this.email = email; }
    public void setMajor(String major) { this.major = major; }
    public void setGender(String gender) { this.gender = gender; }
    public void setPhone(String phone) { this.phone = phone; }

    // Display format for console
    @Override
    public String toString() {
        return String.format("ID: %-4d | Name: %-20s | Age: %-3d | Grade: %-6s | Email: %s | Major: %-15s | Gender: %-6s | Phone: %s",
                id, name, age, grade, email, major, gender, phone);
    }

    // Format for saving to text file (CSV format)
    public String toFileFormat() {
        return String.format("%d,%s,%d,%s,%s,%s,%s,%s",
                id, name, age, grade, email, major, gender, phone);
    }

    // Create Student object from text file line
    public static Student fromFileFormat(String fileLine) {
        try {
            String[] data = fileLine.split(",");
            if (data.length == 8) {
                int id = Integer.parseInt(data[0]);
                String name = data[1];
                int age = Integer.parseInt(data[2]);
                String grade = data[3];
                String email = data[4];
                String major = data[5];
                String gender = data[6];
                String phone = data[7];
                return new Student(id, name, age, grade, email, major, gender, phone);
            }
        } catch (Exception e) {
            System.out.println("Error reading student data: " + fileLine);
        }
        return null;
    }
}