package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.model.Grade;
import com.chuka.gradesystem.model.Student;
import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.service.GradeService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ReportPanel extends JPanel implements ActionListener {

    private DataManager dataManager;
    private GradeService gradeService;

    private JComboBox<Student> studentCombo;
    private JTextArea reportArea;
    private JButton generateButton, exportButton;

    public ReportPanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initializeComponents();
        refreshData();
    }

    private void initializeComponents() {
        // Top panel for student selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Select Student"));
        studentCombo = new JComboBox<>();
        generateButton = new JButton("Generate Transcript");
        generateButton.addActionListener(this);
        topPanel.add(new JLabel("Student:"));
        topPanel.add(studentCombo);
        topPanel.add(generateButton);

        // Center panel for the report
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Student Transcript"));

        // Bottom panel for export button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        exportButton = new JButton("Export to File");
        exportButton.addActionListener(this);
        bottomPanel.add(exportButton);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        studentCombo.removeAllItems();
        List<Student> students = dataManager.loadAllStudents();
        for (Student student : students) {
            studentCombo.addItem(student);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == generateButton) {
            generateReport();
        } else if (e.getSource() == exportButton) {
            exportReport();
        }
    }

    private void generateReport() {
        Student student = (Student) studentCombo.getSelectedItem();
        if (student == null) {
            reportArea.setText("Please select a student.");
            return;
        }

        StringBuilder report = new StringBuilder();
        List<Grade> grades = dataManager.getGradesByStudent(student.getStudentId());
        double cgpa = gradeService.calculateCGPA(student);

        report.append("**********************************************\n");
        report.append("            STUDENT TRANSCRIPT\n");
        report.append("**********************************************\n\n");
        report.append(student.getDetails());
        report.append("\n----------------------------------------------\n");
        report.append("COURSES AND GRADES\n");
        report.append("----------------------------------------------\n");

        for (Grade grade : grades) {
            report.append(String.format("%-10s %-30s Score: %-5.1f Grade: %s\n",
                    grade.getCourse().getCourseCode(),
                    grade.getCourse().getCourseName(),
                    grade.getScore(),
                    grade.getLetterGrade()));
        }

        report.append("\n----------------------------------------------\n");
        report.append("SUMMARY\n");
        report.append("----------------------------------------------\n");
        report.append(String.format("Cumulative GPA (CGPA): %.2f\n", cgpa));
        report.append(String.format("Class Standing: %s\n", gradeService.getClassStanding(cgpa)));
        report.append("\n--- Grade Statistics ---\n");
        report.append(gradeService.getGradeStatistics(grades));

        reportArea.setText(report.toString());
        reportArea.setCaretPosition(0); // Scroll to top
    }

    private void exportReport() {
        String reportText = reportArea.getText();
        if (reportText.isEmpty() || reportText.equals("Please select a student.")) {
            JOptionPane.showMessageDialog(this, "Please generate a report first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report");
        Student student = (Student) studentCombo.getSelectedItem();
        if (student != null) {
            fileChooser.setSelectedFile(new File(student.getStudentId() + "_transcript.txt"));
        }

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (FileWriter writer = new FileWriter(fileToSave)) {
                writer.write(reportText);
                JOptionPane.showMessageDialog(this, "Report saved successfully to:\n" + fileToSave.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}