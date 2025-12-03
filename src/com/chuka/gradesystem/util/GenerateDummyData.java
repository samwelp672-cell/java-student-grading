package com.chuka.gradesystem.util;

import com.chuka.gradesystem.model.Course;
import com.chuka.gradesystem.model.Grade;
import com.chuka.gradesystem.model.Student;
import com.chuka.gradesystem.service.FileDataManager;

import java.util.ArrayList;
import java.util.List;

public class GenerateDummyData {

    public static void main(String[] args) {
        FileDataManager dataManager = new FileDataManager();

        // Clear existing data
        dataManager.clearAllData();
        System.out.println("Cleared existing data.");

        List<Student> students = new ArrayList<>();
        List<Course> courses = new ArrayList<>();
        List<Grade> grades = new ArrayList<>();

        // Create Students
        Student s1 = new Student("P001", "Alice Smith", "alice.s@example.com", "111-222-3333", "S001", "Computer Science", 2);
        Student s2 = new Student("P002", "Bob Johnson", "bob.j@example.com", "444-555-6666", "S002", "Software Engineering", 3);
        Student s3 = new Student("P003", "Charlie Brown", "charlie.b@example.com", "777-888-9999", "S003", "Computer Science", 1);
        Student s4 = new Student("P004", "Diana Prince", "diana.p@example.com", "123-456-7890", "S004", "Information Technology", 4);
        Student s5 = new Student("P005", "Eve Adams", "eve.a@example.com", "987-654-3210", "S005", "Computer Science", 2);

        students.add(s1);
        students.add(s2);
        students.add(s3);
        students.add(s4);
        students.add(s5);

        // Create Courses
        Course c1 = new Course("CS101", "Intro to Programming", 3, "Dr. Lee");
        Course c2 = new Course("SE201", "Data Structures", 4, "Prof. Kim");
        Course c3 = new Course("CS301", "Algorithms", 3, "Dr. Brown");
        Course c4 = new Course("IT401", "Database Systems", 3, "Prof. Green");
        Course c5 = new Course("CS202", "Object-Oriented Design", 4, "Dr. Evans");

        courses.add(c1);
        courses.add(c2);
        courses.add(c3);
        courses.add(c4);
        courses.add(c5);

        // Assign Grades
        // Alice Smith (S001) - High GPA (Honor Roll candidate)
        grades.add(new Grade(s1, c1, 85.0, "Fall 2023")); // A
        grades.add(new Grade(s1, c2, 92.0, "Fall 2023")); // A
        grades.add(new Grade(s1, c5, 88.0, "Spring 2024")); // A

        // Bob Johnson (S002) - Medium GPA
        grades.add(new Grade(s2, c1, 70.0, "Fall 2023")); // A
        grades.add(new Grade(s2, c2, 65.0, "Fall 2023")); // B
        grades.add(new Grade(s2, c3, 72.0, "Spring 2024")); // A

        // Charlie Brown (S003) - Low GPA
        grades.add(new Grade(s3, c1, 55.0, "Fall 2023")); // C
        grades.add(new Grade(s3, c2, 45.0, "Fall 2023")); // D
        grades.add(new Grade(s3, c4, 60.0, "Spring 2024")); // B

        // Diana Prince (S004) - Medium GPA (Another Honor Roll candidate)
        grades.add(new Grade(s4, c1, 90.0, "Fall 2023")); // A
        grades.add(new Grade(s4, c2, 80.0, "Fall 2023")); // A
        grades.add(new Grade(s4, c3, 95.0, "Spring 2024")); // A

        // Eve Adams (S005) - Very Low GPA
        grades.add(new Grade(s5, c1, 30.0, "Fall 2023")); // F
        grades.add(new Grade(s5, c5, 50.0, "Spring 2024")); // C

        // Save all data
        for (Student student : students) {
            dataManager.saveStudent(student);
        }
        for (Course course : courses) {
            dataManager.saveCourse(course);
        }
        for (Grade grade : grades) {
            // Add grade to student's internal list as well for CGPA calculation
            // The saveGrade method in FileDataManager already handles this for the in-memory list
            // However, if we were creating students manually, we'd add grades to them
            Student student = dataManager.findStudentById(grade.getStudent().getStudentId());
            if (student != null) {
                student.addGrade(grade);
                dataManager.updateStudent(student); // Update student to reflect new grades
            }
            dataManager.saveGrade(grade);
        }

        System.out.println("Dummy data generated and saved successfully!");
        System.out.println("Total Students: " + dataManager.loadAllStudents().size());
        System.out.println("Total Courses: " + dataManager.loadAllCourses().size());
        System.out.println("Total Grades: " + dataManager.loadAllGrades().size());
    }
}
