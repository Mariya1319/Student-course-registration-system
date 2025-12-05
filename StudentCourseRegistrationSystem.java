import java.util.*;

public class StudentCourseRegistrationSystem {
    public static void main(String[] args) {
        RegistrationSystem system = new RegistrationSystem();
        system.seedSampleData();
        system.run();
    }
}


class Student {
    private final int id;
    private String name;
    private String department;
    private String email;
    private String password;

    public Student(int id, String name, String department, String email, String password) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.email = email;
        this.password = password;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', dept='" + department + "', email='" + email + "'}";
    }
}


class Course {
    private final int id;
    private String title;
    private String code;
    private double credit;

    public Course(int id, String title, String code, double credit) {
        this.id = id;
        this.title = title;
        this.code = code;
        this.credit = credit;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCode() { return code; }
    public double getCredit() { return credit; }

    public void setTitle(String title) { this.title = title; }
    public void setCode(String code) { this.code = code; }
    public void setCredit(double credit) { this.credit = credit; }

    @Override
    public String toString() {
        return "Course{id=" + id + ", code='" + code + "', title='" + title + "', credit=" + credit + "}";
    }
}


class RegistrationSystem {

    private final Map<Integer, Student> students = new HashMap<>();
    private final Map<Integer, Course> courses = new HashMap<>();
    private final Map<Integer, Set<Integer>> registrations = new HashMap<>();
      
    private int nextStudentId = 1;
    private int nextCourseId = 1;

    private String formatStudentId(int id) {
        String campusCode = "242"; 
        String batchCode = "15"; 
        String rollNumber = String.format("%03d", id); 
        
        return campusCode + "-" + batchCode + "-" + rollNumber;
    }
    
    private Course getCourseByCode(String courseCode) {
        for (Course c : courses.values()) {
            if (c.getCode().equalsIgnoreCase(courseCode)) {
                return c;
            }
        }
        return null;
    }
    
    

    // ⬇ CUSTOM ADVISOR CREDENTIALS (YOUR REQUEST)
    private final String ADVISOR_USERNAME = "Farabi";
    private final String ADVISOR_PASSWORD = "registration";

    private final Scanner sc = new Scanner(System.in);

    public void run() {
        while (true) {
            System.out.println("\n=== Student Course Registration System ===");
            System.out.println("1. Advisor Login");
            System.out.println("2. Student Login");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1": advisorFlow(); break;
                case "2": studentFlow(); break;
                case "0": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void advisorFlow() {
        System.out.print("Advisor Username: ");
        String user = sc.nextLine();
        System.out.print("Advisor Password: ");
        String pass = sc.nextLine();

        if (!ADVISOR_USERNAME.equals(user) || !ADVISOR_PASSWORD.equals(pass)) {
            System.out.println("Incorrect Advisor login.");
            return;
        }

        System.out.println("Advisor Login Successful!");

        while (true) {
            System.out.println("\n--- Advisor Menu ---");
            System.out.println("1. Add Student");
            System.out.println("2. Add Course");
            System.out.println("3. List Students");
            System.out.println("4. List Courses");
            System.out.println("5. Register Student to Course");
            System.out.println("6. Drop Course for Student");
            System.out.println("7. Edit Course");
            System.out.println("0. Logout");
            System.out.print("Choice: ");

            String ch = sc.nextLine();
            switch (ch) {
                case "1": addStudentAdvisor(); break;
                case "2": addCourseAdvisor(); break;
                case "3": listStudents(); break;
                case "4": listCourses(); break;
                case "5": advisorRegisterStudent(); break;
                case "6": advisorDropStudent(); break;
                case "7": advisorEditCourse(); break;
                case "0": System.out.println("Advisor logged out."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addStudentAdvisor() {
        System.out.print("Student Name: ");
        String name = sc.nextLine();
        System.out.print("Department: ");
        String dept = sc.nextLine();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        Student s = addStudent(name, dept, pass);
        System.out.println("✅ Student Added Successfully:\n");    
        System.out.println("ID = " + formatStudentId(s.getId()));
        System.out.println("Name = " + s.getName());
        System.out.println("Dept. = " + s.getDepartment());
    }

    private void addCourseAdvisor() {
        try{
        System.out.print("Course Name: ");
        String title = sc.nextLine();
        System.out.print("Course Code: ");
        String code = sc.nextLine();
        System.out.print("Credit Hours: ");
        double credit = Double.parseDouble(sc.nextLine());

        Course c = addCourse(title, code, credit);
        System.out.println("✅ Course Added Successfully!\n");
        System.out.println("Course Name = " + c.getTitle());
        System.out.println("Course Code = " + c.getCode());
        System.out.println("Credit = " + c.getCredit());
    }
    catch (NumberFormatException e) {
        System.out.println("Invalid credit format. Please enter a valid number.");
        }
}

    private void advisorRegisterStudent() {
    try{
        System.out.print("Student ID: ");
        String formattedIdInput = sc.nextLine();  
        
        String rollNumberStr = formattedIdInput.substring(formattedIdInput.lastIndexOf('-') + 1);
        int sid = Integer.parseInt(rollNumberStr);
        
        System.out.print("Course Code: ");
        String courseCodeInput = sc.nextLine();
        Student s = students.get(sid);
    if (s == null) { 
         System.out.println("Student not found.");              
         return; 
        }       
        Course c = getCourseByCode(courseCodeInput);
   if (c == null) { 
            System.out.println("Course not found."); 
            return; 
        }
        if (registerStudentToCourse(s.getId(), c.getId())) {
            System.out.println("successfully registered.");
        } else {
            System.out.println("Student is already registered. ");
        }
    }
    catch (NumberFormatException | StringIndexOutOfBoundsException e) {
        System.out.println("Invalid ID or Code format. Please check your inputs.");

    }
    }

    private void advisorDropStudent() {
        System.out.print("Student ID: ");
        String formattedIdInput = sc.nextLine();
        
        String rollNumberStr = formattedIdInput.substring(formattedIdInput.lastIndexOf('-') + 1);
        int sid = Integer.parseInt(rollNumberStr);
        
        System.out.print("Course Code to drop: ");
        String courseCodeInput = sc.nextLine();
        
        Student s = students.get(sid);

        if (s == null) { 

            System.out.println(" Student not found."); 

            return; 

        }

Course c = getCourseByCode(courseCodeInput);

        if (c == null) { 

            System.out.println("Course not found."); 

            return; 

        }

if (dropCourseForStudent(s.getId(), c.getId())) {

            System.out.println("✅ Successfully dropped for Student ");

        } else {

            System.out.println("Student  was not registered for this course.");

        }
    }

    private void advisorEditCourse() {
        System.out.print("Course Code: ");
        String courseCodeInput = sc.nextLine();  
        Course c = getCourseByCode(courseCodeInput);

    if (c == null) 
        { 
        System.out.println("Course not found."); 
        return; 
        }
        System.out.println("---- Editing Course: ----");

        System.out.print("New Course Name: ");
        String t = sc.nextLine();
        if (!t.isEmpty()) c.setTitle(t);

        System.out.print("New Course Code: ");
        String cd = sc.nextLine();
        if (!cd.isEmpty()) c.setCode(cd);

        System.out.print("New Credit: ");
        String cr = sc.nextLine();
        if (!cr.isEmpty()) {

            c.setCredit(Double.parseDouble(cr)); 

        }
        System.out.println("\n------- Course Updated --------");
        System.out.println("Course Name = " + c.getTitle());
        System.out.println("Course Code = " + c.getCode());
        System.out.println("Credit = " + c.getCredit());
    }

   
    private void studentFlow() 
    {
        try{
        System.out.print("Student ID: ");
        String formattedIdInput = sc.nextLine();
        String rollNumberStr = formattedIdInput.substring(formattedIdInput.lastIndexOf('-') + 1);
        int sid = Integer.parseInt(rollNumberStr);
        Student s = students.get(sid);
        if (s == null) 
        { System.out.println("Login failed, Student ID not found.."); 
        return; 
        }

        System.out.print("Password: ");
        String pass = sc.nextLine();

        if (!s.getPassword().equals(pass)) {
            System.out.println("Incorrect password.");
            return;
        }

        System.out.println("Welcome, " + s.getName() + "!");

        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. View Profile");
            System.out.println("2. Edit Profile");
            System.out.println("3. View Registered Courses");
            System.out.println("4. Change Password");
            System.out.println("0. Logout");
            System.out.print("Choice: ");

            String ch = sc.nextLine();
            switch (ch) {
                case "1": showStudentProfile(s); break;
                case "2": editStudentProfile(s); break;
                case "3": showStudentCourses(s.getId()); break;
                case "4": changePassword(s); break;
                case "0": System.out.println("Logged out."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }
    catch (NumberFormatException | StringIndexOutOfBoundsException e) {
         System.out.println("Invalid input or ID format. Please ensure you enter a valid ID.");
    }
    }

    private void showStudentProfile(Student s) {
        System.out.println("\n--- Your Profile ---");
        System.out.println("ID: " + formatStudentId(s.getId()));
        System.out.println("Name: " + s.getName());
        System.out.println("Department: " + s.getDepartment());
        System.out.println("Email: " + s.getEmail());
    }

    private void editStudentProfile(Student s) {
        String currentName = s.getName();
        String currentDept = s.getDepartment();
        
        System.out.println("\n--- Edit Your Profile ---");
        System.out.print("New name: ");
        String n = sc.nextLine();
        
        System.out.print("New department: ");
        String d = sc.nextLine();
        
        boolean nameChanged = !n.isEmpty();
        boolean deptChanged = !d.isEmpty();
        
    if (nameChanged) {
        s.setName(n);
    }
    if (deptChanged) {
        s.setDepartment(d);
    }
    if (nameChanged) {
        String formattedId = formatStudentId(s.getId());
        String newEmail = s.getName().toLowerCase().replaceAll("\\s+", "") + formattedId + "@diu.edu.bd";
        s.setEmail(newEmail);
    }
        System.out.println("\n✅ Profile updated successfully!\n");
        showStudentProfile(s);
    }

    private void changePassword(Student s) {
        System.out.print("Current password: ");
        String cur = sc.nextLine();

        if (!s.getPassword().equals(cur)) {
            System.out.println("Wrong password.");
            return;
        }

        System.out.print("New password: ");
        String nw = sc.nextLine();

        s.setPassword(nw);
        System.out.println("Password changed.");
    }

    private void showStudentCourses(int sid) {
        List<Course> list = getCoursesForStudent(sid);

        if (list.isEmpty()) {
            System.out.println("No courses registered.");
            return;
        }

        System.out.println("\n--- Your Registered Courses ---");
        for (Course c : list) {
        System.out.println("Course Name = " + c.getTitle());
        System.out.println("Course Code = " + c.getCode());
        System.out.println("Credit = " + c.getCredit());
        System.out.println();
    }
    }

    public Student addStudent(String name, String dept, String password) {
        int id = nextStudentId++;
        Student s = new Student(id, name, dept, " ", password);
        
        String formattedId = formatStudentId(id);
        String newEmail = name.toLowerCase().replaceAll("\\s+", "") + formattedId + "@diu.edu.bd";
        s.setEmail(newEmail);
        
        students.put(id, s);
        registrations.put(id, new HashSet<>());
        return s;
    }

    public Course addCourse(String title, String code, double credit) {
        int id = nextCourseId++;
        Course c = new Course(id, title, code, credit);
        courses.put(id, c);
        return c;
    }

    public boolean registerStudentToCourse(int sid, int cid) {
        return registrations.get(sid).add(cid);
    }

    public boolean dropCourseForStudent(int sid, int cid) {
        return registrations.get(sid).remove(cid);
    }

    public List<Course> getCoursesForStudent(int sid) {
        List<Course> list = new ArrayList<>();
        for (int cid : registrations.get(sid)) list.add(courses.get(cid));
        return list;
    }

    public void listStudents() {
        System.out.println("\n--- Students ---");
        for (Student s : students.values()) {
        System.out.println("ID = " + formatStudentId(s.getId()));
        System.out.println("Name = " + s.getName());
        System.out.println("Dept. = " + s.getDepartment());
        System.out.println("Email = " + s.getEmail());
        System.out.println();
    }
    }

    public void listCourses() {
        System.out.println("\n--- Courses ---");
    for (Course c : courses.values()) {
        System.out.println("Course Name = " + c.getTitle());
        System.out.println("Course Code = " + c.getCode());
        System.out.println("Credit = " + c.getCredit());
        System.out.println();
    }  
    }

 
    public void seedSampleData() {
        Student s1 = addStudent("Mariya", "CSE", "pass");
        Student s2 = addStudent("Manha", "EEE", "pass");

        Course c1 = addCourse("Data Structure", "CSE123", 3.0);
        Course c2 = addCourse("Algorithms", "CSE213", 3.0);
        Course c3 = addCourse("Programming & Problem solving", "CSE113", 3.0);
        Course c4 = addCourse("Object Oriented Programming Lab", "CSE221", 1.5);

        //System.out.println("\nSample data loaded.");
    }
}