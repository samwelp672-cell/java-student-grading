package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.model.Course;
import com.chuka.gradesystem.model.Grade;
import com.chuka.gradesystem.model.Student;
import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.service.GradeService;
import com.chuka.gradesystem.util.Constants;
import com.chuka.gradesystem.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class GradePanel extends JPanel implements ActionListener {

    private DataManager dataManager;
    private GradeService gradeService;

    // Table components
    private JTable gradeTable;
    private DefaultTableModel tableModel;

    // Form components
    private JComboBox<Student> studentCombo;
    private JComboBox<Course> courseCombo;
    private JTextField scoreField;
    private JComboBox<String> semesterCombo;
    private JLabel letterGradeLabel;
    private JLabel gradePointLabel;

    // Buttons
    private JButton addButton, updateButton, deleteButton, calculateGpaButton;
    
    public GradePanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initializeComponents();
        refreshData();
    }

    private void initializeComponents() {
        // Table
        tableModel = new DefaultTableModel(new String[]{"Student ID", "Student Name", "Course", "Score", "Grade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        gradeTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(gradeTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Grades"));

        // Form
        JPanel formPanel = createFormPanel();

        // Buttons
        JPanel buttonPanel = createButtonPanel();

        add(tableScrollPane, BorderLayout.CENTER);
        add(formPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Grade Information"));

        // Row 1
        panel.add(new JLabel("Student:"));
        studentCombo = new JComboBox<>();
        panel.add(studentCombo);

        panel.add(new JLabel("Course:"));
        courseCombo = new JComboBox<>();
        panel.add(courseCombo);

        // Row 2
        panel.add(new JLabel("Score (0-100):"));
        scoreField = new JTextField();
        scoreField.addActionListener(this);
        panel.add(scoreField);

        panel.add(new JLabel("Semester:"));
        semesterCombo = new JComboBox<>(new String[]{"Fall 2023", "Spring 2024", "Fall 2024", "Spring 2025"});
        panel.add(semesterCombo);
        
        // Row 3
        panel.add(new JLabel("Letter Grade:"));
        letterGradeLabel = new JLabel("N/A");
        panel.add(letterGradeLabel);

        panel.add(new JLabel("Grade Point:"));
        gradePointLabel = new JLabel("N/A");
        panel.add(gradePointLabel);


        // Add a listener to the score field to auto-calculate grade
        scoreField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateGradeInfo();
            }
        });


        return panel;
    }
    
    private void updateGradeInfo() {
        try {
            double score = Double.parseDouble(scoreField.getText());
            if (ValidationUtil.isValidScore(score)) {
                String letterGrade = gradeService.getLetterGrade(score);
                double gradePoint = gradeService.getGradePoint(letterGrade);
                letterGradeLabel.setText(letterGrade);
                gradePointLabel.setText(String.format("%.1f", gradePoint));
            } else {
                letterGradeLabel.setText("N/A");
                gradePointLabel.setText("N/A");
            }
        } catch (NumberFormatException e) {
            letterGradeLabel.setText("N/A");
            gradePointLabel.setText("N/A");
        }
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        addButton = new JButton("Add Grade");
        addButton.addActionListener(this);
        updateButton = new JButton("Update");
        updateButton.addActionListener(this);
        deleteButton = new JButton("Delete");
        deleteButton.addActionListener(this);
        calculateGpaButton = new JButton("Calculate GPA");
        calculateGpaButton.addActionListener(this);

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(calculateGpaButton);
        return panel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            addGrade();
        } else if (e.getSource() == updateButton) {
            updateGrade();
        } else if (e.getSource() == deleteButton) {
            deleteGrade();
        } else if (e.getSource() == calculateGpaButton) {
            calculateGpa();
        }
    }

    private void addGrade() {
        if (!validateInput()) {
            return;
        }

        Student student = (Student) studentCombo.getSelectedItem();
        Course course = (Course) courseCombo.getSelectedItem();
        double score = Double.parseDouble(scoreField.getText());
        String semester = (String) semesterCombo.getSelectedItem();

        Grade grade = new Grade(student, course, score, semester);

        if (dataManager.saveGrade(grade)) {
            JOptionPane.showMessageDialog(this, "Grade added successfully!");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add grade!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateGrade() {
        int selectedRow = gradeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a grade to update.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateInput()) {
            return;
        }

        Student student = (Student) studentCombo.getSelectedItem();
        Course course = (Course) courseCombo.getSelectedItem();
        double score = Double.parseDouble(scoreField.getText());
        String semester = (String) semesterCombo.getSelectedItem();

        Grade grade = new Grade(student, course, score, semester);
        
        if (dataManager.saveGrade(grade)) {
            JOptionPane.showMessageDialog(this, "Grade updated successfully!");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update grade!", "Error", JOptionPane.ERROR_MESSAGE);
        }

    }

    private void deleteGrade() {
        int selectedRow = gradeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, Constants.MSG_NO_SELECTION, "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        String courseName = (String) tableModel.getValueAt(selectedRow, 2);
        
        Student student = dataManager.findStudentById(studentId);
        Course course = dataManager.loadAllCourses().stream()
                .filter(c -> c.toString().equals(courseName))
                .findFirst()
                .orElse(null);


        if (student != null && course != null) {
            int confirm = JOptionPane.showConfirmDialog(this, Constants.MSG_DELETE_CONFIRM, "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (dataManager.deleteGrade(student, course)) {
                    JOptionPane.showMessageDialog(this, "Grade deleted successfully!");
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete grade!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void calculateGpa() {
        Student student = (Student) studentCombo.getSelectedItem();
        if (student == null) {
            JOptionPane.showMessageDialog(this, "Please select a student.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Grade> studentGrades = dataManager.getGradesByStudent(student.getStudentId());
        double gpa = gradeService.calculateGPA(studentGrades);

        JOptionPane.showMessageDialog(this, String.format("GPA for %s is: %.2f", student.getName(), gpa), "Student GPA", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean validateInput() {
        if (studentCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a student.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (courseCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a course.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            double score = Double.parseDouble(scoreField.getText());
            if (!ValidationUtil.isValidScore(score)) {
                JOptionPane.showMessageDialog(this, "Score must be between 0 and 100.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for the score.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    public void refreshData() {
        // Refresh table
        tableModel.setRowCount(0);
        List<Grade> grades = dataManager.loadAllGrades();
        for (Grade grade : grades) {
            Object[] row = {
                    grade.getStudent().getStudentId(),
                    grade.getStudent().getName(),
                    grade.getCourse().toString(),
                    grade.getScore(),
                    grade.getLetterGrade()
            };
            tableModel.addRow(row);
        }

        // Refresh combos
        studentCombo.removeAllItems();
        List<Student> students = dataManager.loadAllStudents();
        for (Student student : students) {
            studentCombo.addItem(student);
        }

        courseCombo.removeAllItems();
        List<Course> courses = dataManager.loadAllCourses();
        for (Course course : courses) {
            courseCombo.addItem(course);
        }
    }
}